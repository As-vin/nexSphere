package com.smart.platform.member.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.annotation.Idempotent;
import com.smart.platform.system.exception.BalanceNotEnoughException;
import com.smart.platform.system.exception.BusinessException;
import com.smart.platform.member.domain.entity.Member;
import com.smart.platform.member.domain.entity.MemberTransaction;
import com.smart.platform.system.domain.entity.strategy.StrategyConfig;
import com.smart.platform.member.dto.MemberConsumeDTO;
import com.smart.platform.member.dto.MemberQueryDTO;
import com.smart.platform.member.dto.MemberRechargeDTO;
import com.smart.platform.member.dto.MemberSaveDTO;
import com.smart.platform.member.dto.MemberUpdateDTO;
import com.smart.platform.member.mapper.MemberMapper;
import com.smart.platform.member.mapper.MemberTransactionMapper;
import com.smart.platform.system.mapper.dict.StrategyConfigMapper;
import com.smart.platform.member.service.MemberService;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.transaction.annotation.Transactional;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 会员 Service 实现类
 * <p>
 * 核心设计要点：
 * <ul>
 *   <li><b>事务一致性：</b>余额变动与流水记录必须在同一事务中完成，使用 {@link Transactional}</li>
 *   <li><b>并发安全：</b>通过数据库原子操作避免竞态条件，不使用先查后更新的模式</li>
 *   <li><b>幂等性：</b>充值/消费接口标记 {@link Idempotent} 注解，防止网络重试导致重复处理</li>
 *   <li><b>策略驱动：</b>会员编号、等级、积分、颜色展示等规则通过策略配置表动态控制</li>
 * </ul>
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MemberServiceImpl extends ServiceImpl<MemberMapper, Member> implements MemberService {

    private final MemberMapper memberMapper;
    private final MemberTransactionMapper transactionMapper;
    private final StrategyConfigMapper strategyConfigMapper;
    private final ObjectMapper objectMapper;

    /**
     * 充值类型标识
     */
    private static final int TX_TYPE_RECHARGE = 1;
    /**
     * 消费类型标识
     */
    private static final int TX_TYPE_CONSUME = 2;
    /**
     * 会员状态：注销
     */
    private static final int STATUS_CANCELLED = 0;
    /**
     * 会员状态：在用
     */
    private static final int STATUS_ACTIVE = 1;

    // ==================== 会员基础操作 ====================

    /**
     * 新增会员
     * <p>
     * 自动生成会员编号，等级和积分初始化为默认值。
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean save(Member member) {
        // 自动生成会员编号
        if (member.getMemberNo() == null || member.getMemberNo().isBlank()) {
            member.setMemberNo(generateMemberNo());
        }
        // 根据余额自动计算等级（兜底逻辑：前端已计算，此处作为校验和兜底）
        if (member.getBalance() != null && member.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            Integer calculatedLevel = calculateLevelByBalance(member.getBalance());
            if (calculatedLevel != null) {
                member.setLevel(calculatedLevel);
            }
        }
        // 初始化等级和积分（不可编辑）
        if (member.getLevel() == null) {
            member.setLevel(1);
        }
        if (member.getPoints() == null) {
            member.setPoints(0);
        }
        if (member.getStatus() == null) {
            member.setStatus(STATUS_ACTIVE);
        }
        if (member.getBalance() == null) {
            member.setBalance(BigDecimal.ZERO);
        }
        if (member.getTotalRecharge() == null) {
            member.setTotalRecharge(BigDecimal.ZERO);
        }
        if (member.getTotalConsume() == null) {
            member.setTotalConsume(BigDecimal.ZERO);
        }
        log.info("[会员新增] memberNo={}，name={}，phone={}，level={}，balance={}",
                member.getMemberNo(), member.getName(), member.getPhone(), member.getLevel(), member.getBalance());

        // 捕获会员编号唯一键冲突，自动重试生成新编号
        int maxRetries = 3;
        for (int i = 0; i < maxRetries; i++) {
            try {
                return super.save(member);
            } catch (DuplicateKeyException e) {
                String msg = e.getMessage() != null ? e.getMessage() : "";
                if (msg.contains("uk_member_no") || msg.contains("member_no")) {
                    log.warn("[会员新增] 会员编号冲突，重试第{}次，原编号={}", i + 1, member.getMemberNo());
                    if (i == maxRetries - 1) {
                        throw new BusinessException(1006, "会员编号生成冲突，请稍后重试");
                    }
                    member.setMemberNo(generateMemberNo());
                } else {
                    throw e;
                }
            }
        }
        return false;
    }

    /**
     * 根据余额计算会员等级
     * <p>
     * 读取策略配置表中的 member_level_strategy，按余额匹配对应的等级区间。
     * </p>
     *
     * @param balance 会员余额
     * @return 匹配到的等级 code，未匹配或策略不存在时返回 null
     */
    private Integer calculateLevelByBalance(BigDecimal balance) {
        try {
            StrategyConfig strategy = strategyConfigMapper.selectOne(
                    new LambdaQueryWrapper<StrategyConfig>()
                            .eq(StrategyConfig::getStrategyKey, "member_level_strategy")
            );
            if (strategy == null || strategy.getConfigValue() == null) {
                return null;
            }
            JsonNode node = objectMapper.readTree(strategy.getConfigValue());
            JsonNode levelsNode = node.get("levels");
            if (levelsNode == null || !levelsNode.isArray()) {
                return null;
            }
            java.util.List<JsonNode> levels = new java.util.ArrayList<>();
            levelsNode.forEach(levels::add);
            levels.sort((a, b) -> new BigDecimal(a.get("minAmount").asText("0"))
                    .compareTo(new BigDecimal(b.get("minAmount").asText("0"))));
            for (int i = 0; i < levels.size(); i++) {
                JsonNode level = levels.get(i);
                BigDecimal currMin = new BigDecimal(level.get("minAmount").asText("0"));
                BigDecimal nextMin = i + 1 < levels.size()
                        ? new BigDecimal(levels.get(i + 1).get("minAmount").asText("0"))
                        : null;
                if (i == 0) {
                    if (nextMin != null) {
                        if (balance.compareTo(BigDecimal.ZERO) >= 0 && balance.compareTo(nextMin) < 0) {
                            return level.get("code").asInt();
                        }
                    } else {
                        if (balance.compareTo(BigDecimal.ZERO) >= 0) {
                            return level.get("code").asInt();
                        }
                    }
                } else if (nextMin != null) {
                    if (balance.compareTo(currMin) >= 0 && balance.compareTo(nextMin) < 0) {
                        return level.get("code").asInt();
                    }
                } else {
                    if (balance.compareTo(currMin) >= 0) {
                        return level.get("code").asInt();
                    }
                }
            }
        } catch (Exception e) {
            log.warn("[会员等级计算] 根据余额计算等级失败，balance={}", balance, e);
        }
        return null;
    }

    /**
     * 更新会员
     * <p>
     * 禁止更新余额、积分、等级字段（由系统自动计算）。
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateById(Member member) {
        // 清空不允许编辑的字段，防止前端传入
        member.setBalance(null);
        member.setPoints(null);
        member.setLevel(null);
        member.setTotalRecharge(null);
        member.setTotalConsume(null);
        member.setMemberNo(null);

        // 如果状态改为注销，校验余额
        if (member.getStatus() != null && member.getStatus() == STATUS_CANCELLED) {
            Member existing = memberMapper.selectById(member.getId());
            if (existing != null && existing.getBalance().compareTo(BigDecimal.ZERO) > 0) {
                throw new BusinessException(1004, "会员余额大于0不可注销");
            }
        }

        log.info("[会员更新] id={}", member.getId());
        return super.updateById(member);
    }

    /**
     * 删除会员（逻辑删除）
     * <p>
     * 余额大于0时不可删除。所有删除均为逻辑删除。
     * </p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeById(Serializable id) {
        Member member = memberMapper.selectById(id);
        if (member == null || Objects.equals(member.getDeleted(), 1)) {
            throw new BusinessException(1002, "会员不存在");
        }
        if (member.getBalance().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException(1004, "会员余额大于0不可删除");
        }
        log.info("[会员删除] id={}，memberNo={}，逻辑删除", id, member.getMemberNo());
        return super.removeById(id);
    }

    /**
     * 新增会员
     * <p>
     * 根据 DTO 创建会员实体，自动生成编号、计算等级、初始化积分。
     * </p>
     *
     * @param dto 新增会员请求参数
     * @return 新会员ID
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMember(MemberSaveDTO dto) {
        Member member = new Member();
        member.setMemberNo(dto.getMemberNo());
        member.setName(dto.getName());
        member.setPhone(dto.getPhone());
        member.setBirthday(dto.getBirthday());
        member.setGender(dto.getGender());
        member.setBalance(dto.getBalance());
        member.setStatus(dto.getStatus());
        member.setRemark(dto.getRemark());
        save(member);
        return member.getId();
    }

    /**
     * 更新会员信息
     * <p>
     * 仅更新允许编辑的字段，禁止更新余额、积分、等级、编号等系统计算字段。
     * </p>
     *
     * @param dto 更新会员请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMember(MemberUpdateDTO dto) {
        Member member = new Member();
        member.setId(dto.getId());
        member.setName(dto.getName());
        member.setPhone(dto.getPhone());
        member.setBirthday(dto.getBirthday());
        member.setGender(dto.getGender());
        member.setStatus(dto.getStatus());
        member.setRemark(dto.getRemark());
        updateById(member);
    }

    // ==================== 充值与消费 ====================

    /**
     * 会员余额充值
     *
     * @param dto 充值请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Idempotent(key = "member:recharge", expireSeconds = 30, message = "充值处理中请勿重复提交")
    public void recharge(MemberRechargeDTO dto) {
        log.info("[会员充值] 开始处理，memberId={}，amount={}，giftAmount={}，payType={}",
                dto.getMemberId(), dto.getAmount(), dto.getGiftAmount(), dto.getPayType());

        Member member = checkMemberValid(dto.getMemberId());

        BigDecimal giftAmount = dto.getGiftAmount() != null ? dto.getGiftAmount() : BigDecimal.ZERO;
        BigDecimal actualAddAmount = dto.getAmount().add(giftAmount);

        int affectedRows = memberMapper.increaseBalance(
                dto.getMemberId(), actualAddAmount, dto.getAmount());
        if (affectedRows == 0) {
            log.error("[会员充值] 余额更新失败，memberId={}", dto.getMemberId());
            throw new BusinessException(1005, "充值失败");
        }

        MemberTransaction transaction = new MemberTransaction();
        transaction.setMemberId(dto.getMemberId());
        transaction.setType(TX_TYPE_RECHARGE);
        transaction.setAmount(actualAddAmount);
        transaction.setBalanceBefore(member.getBalance());
        transaction.setBalanceAfter(member.getBalance().add(actualAddAmount));
        transaction.setPointsChange(0); // 充值不算积分
        transaction.setPayChannel(dto.getPayType());
        transaction.setRemark(dto.getRemark());
        transactionMapper.insert(transaction);

        log.info("[会员充值] 处理完成，memberId={}，到账金额={}，流水ID={}",
                dto.getMemberId(), actualAddAmount, transaction.getId());
    }

    /**
     * 会员余额消费扣费
     *
     * @param dto 消费请求参数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    @Idempotent(key = "member:consume", expireSeconds = 30, message = "消费处理中请勿重复提交")
    public void consume(MemberConsumeDTO dto) {
        log.info("[会员消费] 开始处理，memberId={}，amount={}，orderNo={}",
                dto.getMemberId(), dto.getAmount(), dto.getOrderNo());

        Member member = checkMemberValid(dto.getMemberId());

        if (member.getBalance().compareTo(dto.getAmount()) < 0) {
            throw new BalanceNotEnoughException(
                    "余额不足当前余额" + member.getBalance() + "元");
        }

        // 计算积分：每消费 N 元积 1 分
        int points = calculatePoints(dto.getAmount());
        // 计算新的会员等级
        BigDecimal newTotalConsume = member.getTotalConsume().add(dto.getAmount());
        int newLevel = calculateLevel(newTotalConsume);

        int affectedRows = memberMapper.decreaseBalanceAndUpdateLevel(
                dto.getMemberId(), dto.getAmount(), points, newLevel);
        if (affectedRows == 0) {
            throw new BalanceNotEnoughException("余额不足并发扣减请刷新后重试");
        }

        MemberTransaction transaction = new MemberTransaction();
        transaction.setMemberId(dto.getMemberId());
        transaction.setType(TX_TYPE_CONSUME);
        transaction.setAmount(dto.getAmount().negate());
        transaction.setBalanceBefore(member.getBalance());
        transaction.setBalanceAfter(member.getBalance().subtract(dto.getAmount()));
        transaction.setPointsChange(points);
        transaction.setOrderNo(dto.getOrderNo());
        transaction.setPayChannel("BALANCE");
        transaction.setRemark(dto.getRemark());
        transactionMapper.insert(transaction);

        log.info("[会员消费] 处理完成，memberId={}，消费金额={}，积分+{}，等级→{}，流水ID={}",
                dto.getMemberId(), dto.getAmount(), points, newLevel, transaction.getId());
    }

    /**
     * 分页查询会员列表
     */
    @Override
    public Page<Member> queryPage(MemberQueryDTO queryDTO) {
        LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(queryDTO.getLevel() != null, Member::getLevel, queryDTO.getLevel())
               .eq(queryDTO.getStatus() != null, Member::getStatus, queryDTO.getStatus())
               .like(queryDTO.getMemberNo() != null && !queryDTO.getMemberNo().isBlank(),
                     Member::getMemberNo, queryDTO.getMemberNo())
               .like(queryDTO.getName() != null && !queryDTO.getName().isBlank(),
                     Member::getName, queryDTO.getName())
               .eq(queryDTO.getPhone() != null && !queryDTO.getPhone().isBlank(),
                   Member::getPhone, queryDTO.getPhone())
               .orderByDesc(Member::getCreateTime);

        Page<Member> page = new Page<>(queryDTO.getPageNum(), queryDTO.getPageSize());
        return memberMapper.selectPage(page, wrapper);
    }

    /**
     * 查询会员详情（含交易记录）
     */
    @Override
    public Map<String, Object> getMemberDetail(Long id) {
        Member member = memberMapper.selectById(id);
        if (member == null || Objects.equals(member.getDeleted(), 1)) {
            throw new BusinessException(1002, "会员不存在");
        }

        LambdaQueryWrapper<MemberTransaction> txWrapper = new LambdaQueryWrapper<>();
        txWrapper.eq(MemberTransaction::getMemberId, id)
                 .orderByDesc(MemberTransaction::getCreateTime);
        List<MemberTransaction> transactions = transactionMapper.selectList(txWrapper);

        Map<String, Object> result = new HashMap<>();
        result.put("member", member);
        result.put("transactions", transactions);
        return result;
    }

    /**
     * 生成会员编号
     * <p>
     * 根据策略配置 member_no_rule 自动生成。
     * 规则格式：{"prefix":"HY","startNum":1,"length":4,"allowDuplicate":false}
     * </p>
     */
    @Override
    public String generateMemberNo() {
        StrategyConfig config = strategyConfigMapper.selectByKey("member_no_rule");
        String prefix = "HY";
        int startNum = 1;
        int length = 4;
        boolean allowDuplicate = false;

        if (config != null && config.getConfigValue() != null) {
            try {
                JsonNode node = objectMapper.readTree(config.getConfigValue());
                if (node.has("prefix")) prefix = node.get("prefix").asText("HY");
                if (node.has("startNum")) startNum = node.get("startNum").asInt(1);
                if (node.has("length")) length = node.get("length").asInt(4);
                if (node.has("allowDuplicate")) allowDuplicate = node.get("allowDuplicate").asBoolean(false);
            } catch (Exception e) {
                log.warn("[会员编号] 解析策略配置失败，使用默认值", e);
            }
        }

        String maxNo = memberMapper.selectMaxMemberNo();
        int nextNum = startNum;

        if (maxNo != null && maxNo.startsWith(prefix)) {
            try {
                String numPart = maxNo.substring(prefix.length());
                nextNum = Integer.parseInt(numPart) + 1;
            } catch (NumberFormatException e) {
                log.warn("[会员编号] 解析最大编号失败，maxNo={}", maxNo);
            }
        }

        String newNo = prefix + String.format("%0" + length + "d", nextNum);

        // 如果不允许重复，循环校验并跳过已存在的编号
        if (!allowDuplicate) {
            int maxAttempts = 10;
            for (int i = 0; i < maxAttempts; i++) {
                LambdaQueryWrapper<Member> wrapper = new LambdaQueryWrapper<>();
                wrapper.eq(Member::getMemberNo, newNo);
                if (memberMapper.selectCount(wrapper) == 0) {
                    break;
                }
                nextNum++;
                newNo = prefix + String.format("%0" + length + "d", nextNum);
                if (i == maxAttempts - 1) {
                    log.error("[会员编号] 连续{}次生成编号均存在冲突，请检查编号规则或数据", maxAttempts);
                }
            }
        }

        log.info("[会员编号] 生成新编号：{}", newNo);
        return newNo;
    }

    // ==================== 私有方法 ====================

    /**
     * 校验会员是否存在且状态正常
     */
    private Member checkMemberValid(Long memberId) {
        Member member = memberMapper.selectById(memberId);
        if (member == null || Objects.equals(member.getDeleted(), 1)) {
            throw new BusinessException(1002, "会员不存在");
        }
        if (Objects.equals(member.getStatus(), STATUS_CANCELLED)) {
            throw new BusinessException(1003, "会员已注销无法进行操作");
        }
        return member;
    }

    /**
     * 计算消费积分
     * <p>
     * 根据策略配置 points_rule，每消费 N 元积 1 分，不足部分不计。
     * 默认 rate = 10。
     * </p>
     */
    private int calculatePoints(BigDecimal amount) {
        int rate = 10;
        StrategyConfig config = strategyConfigMapper.selectByKey("points_rule");
        if (config != null && config.getConfigValue() != null) {
            try {
                JsonNode node = objectMapper.readTree(config.getConfigValue());
                if (node.has("rate")) rate = node.get("rate").asInt(10);
            } catch (Exception e) {
                log.warn("[积分计算] 解析策略配置失败，使用默认 rate=10", e);
            }
        }
        return amount.divide(new BigDecimal(rate), 0, RoundingMode.DOWN).intValue();
    }

    /**
     * 计算会员等级
     * <p>
     * 根据累计消费金额和策略配置 member_level_strategy 计算等级。
     * 默认：0-500 普通会员，500-1000 银卡，1000+ 金卡。
     * </p>
     */
    private int calculateLevel(BigDecimal totalConsume) {
        // 先尝试从策略配置读取等级规则
        StrategyConfig config = strategyConfigMapper.selectByKey("member_level_strategy");
        if (config != null && config.getConfigValue() != null) {
            try {
                JsonNode node = objectMapper.readTree(config.getConfigValue());
                if (node.has("levels")) {
                    java.util.List<JsonNode> levels = new java.util.ArrayList<>();
                    node.get("levels").forEach(levels::add);
                    levels.sort((a, b) -> new BigDecimal(a.get("minAmount").asText("0"))
                            .compareTo(new BigDecimal(b.get("minAmount").asText("0"))));
                    for (int i = 0; i < levels.size(); i++) {
                        JsonNode levelNode = levels.get(i);
                        BigDecimal currMin = new BigDecimal(levelNode.get("minAmount").asText("0"));
                        BigDecimal nextMin = i + 1 < levels.size()
                                ? new BigDecimal(levels.get(i + 1).get("minAmount").asText("0"))
                                : null;
                        if (i == 0) {
                            if (nextMin != null) {
                                if (totalConsume.compareTo(BigDecimal.ZERO) >= 0 && totalConsume.compareTo(nextMin) < 0) {
                                    return levelNode.get("code").asInt(1);
                                }
                            } else {
                                if (totalConsume.compareTo(BigDecimal.ZERO) >= 0) {
                                    return levelNode.get("code").asInt(1);
                                }
                            }
                        } else if (nextMin != null) {
                            if (totalConsume.compareTo(currMin) >= 0 && totalConsume.compareTo(nextMin) < 0) {
                                return levelNode.get("code").asInt(1);
                            }
                        } else {
                            if (totalConsume.compareTo(currMin) >= 0) {
                                return levelNode.get("code").asInt(1);
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.warn("[等级计算] 解析策略配置失败，使用默认规则", e);
            }
        }

        // 默认规则
        if (totalConsume.compareTo(new BigDecimal("1000")) >= 0) return 3;
        if (totalConsume.compareTo(new BigDecimal("500")) >= 0) return 2;
        return 1;
    }
}
