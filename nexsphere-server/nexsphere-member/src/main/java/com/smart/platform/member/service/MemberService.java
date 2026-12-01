package com.smart.platform.member.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.member.domain.entity.Member;
import com.smart.platform.member.dto.MemberConsumeDTO;
import com.smart.platform.member.dto.MemberQueryDTO;
import com.smart.platform.member.dto.MemberRechargeDTO;
import com.smart.platform.member.dto.MemberSaveDTO;
import com.smart.platform.member.dto.MemberUpdateDTO;

import java.util.Map;

/**
 * 会员 Service 接口
 * <p>
 * 定义会员模块核心业务逻辑契约：
 * <ul>
 *   <li>会员信息的增删改查</li>
 *   <li>余额充值（含赠送规则）</li>
 *   <li>消费扣费（含余额校验）</li>
 *   <li>交易流水记录</li>
 * </ul>
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface MemberService extends IService<Member> {

    /**
     * 会员余额充值
     * <p>
     * 业务逻辑：
     * <ol>
     *   <li>校验会员是否存在且状态正常</li>
     *   <li>计算实际到账金额（充值金额 + 赠送金额）</li>
     *   <li>原子性更新会员余额（数据库层操作）</li>
     *   <li>记录交易流水（同一事务）</li>
     * </ol>
     * </p>
     *
     * @param dto 充值请求参数
     */
    void recharge(MemberRechargeDTO dto);

    /**
     * 会员余额消费扣费
     * <p>
     * 业务逻辑：
     * <ol>
     *   <li>校验会员是否存在且状态正常</li>
     *   <li>校验余额是否充足（数据库层乐观锁）</li>
     *   <li>原子性扣减余额</li>
     *   <li>记录交易流水（同一事务）</li>
     * </ol>
     * </p>
     *
     * @param dto 消费请求参数
     * @throws com.smart.platform.system.exception.BalanceNotEnoughException 余额不足时抛出
     */
    void consume(MemberConsumeDTO dto);

    /**
     * 分页查询会员列表
     *
     * @param queryDTO 查询条件
     * @return 分页结果
     */
    Page<Member> queryPage(MemberQueryDTO queryDTO);

    /**
     * 查询会员详情（含交易记录）
     *
     * @param id 会员ID
     * @return 会员详情 + 交易记录列表
     */
    Map<String, Object> getMemberDetail(Long id);

    /**
     * 生成会员编号
     * <p>
     * 根据策略配置中的编号规则自动生成唯一会员编号。
     * </p>
     *
     * @return 新生成的会员编号
     */
    String generateMemberNo();

    /**
     * 新增会员
     * <p>
     * 根据 DTO 创建会员实体，自动生成编号、计算等级、初始化积分。
     * </p>
     *
     * @param dto 新增会员请求参数
     * @return 新会员ID
     */
    Long saveMember(MemberSaveDTO dto);

    /**
     * 更新会员信息
     * <p>
     * 仅更新允许编辑的字段，禁止更新余额、积分、等级、编号等系统计算字段。
     * </p>
     *
     * @param dto 更新会员请求参数
     */
    void updateMember(MemberUpdateDTO dto);
}
