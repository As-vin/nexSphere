package com.smart.platform.member.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.smart.platform.system.result.Result;
import com.smart.platform.member.domain.entity.Member;
import com.smart.platform.member.dto.MemberConsumeDTO;
import com.smart.platform.member.dto.MemberQueryDTO;
import com.smart.platform.member.dto.MemberRechargeDTO;
import com.smart.platform.member.dto.MemberSaveDTO;
import com.smart.platform.member.dto.MemberUpdateDTO;
import com.smart.platform.member.service.MemberService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 会员管理 Controller
 * <p>
 * 提供会员信息的增删改查及余额操作接口。
 * 所有接口返回统一格式 {@link Result}，路径前缀 {@code /api/v1/member}。
 * </p>
 * <p><b>幂等性控制：</b></p>
 * <p>
 * 充值（{@code POST /recharge}）和消费（{@code POST /consume}）接口在 Service 层
 * 已标记 {@link com.smart.platform.system.annotation.Idempotent} 注解，
 * 前端需在请求头中携带 {@code Idempotent-Token} 确保同一操作不被重复处理。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/member")
@RequiredArgsConstructor
public class MemberController {

    private final MemberService memberService;

    /**
     * 分页查询会员列表
     *
     * @param queryDTO 查询条件（包含分页参数）
     * @return 分页会员列表
     */
    @GetMapping("/page")
    public Result<Page<Member>> page(MemberQueryDTO queryDTO) {
        log.info("[MemberController] 分页查询会员列表，参数：{}", queryDTO);
        Page<Member> pageResult = memberService.queryPage(queryDTO);
        return Result.success(pageResult);
    }

    /**
     * 查询全部会员（不分页，适用于下拉选择等场景）
     *
     * @return 会员列表
     */
    @GetMapping("/list")
    public Result<List<Member>> list() {
        log.info("[MemberController] 查询全部会员列表");
        List<Member> list = memberService.list();
        return Result.success(list);
    }

    /**
     * 根据ID查询会员详情（含交易记录）
     *
     * @param id 会员ID
     * @return 会员详情 + 交易记录
     */
    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> getMemberDetail(@PathVariable Long id) {
        log.info("[MemberController] 查询会员详情（含交易记录），id={}", id);
        Map<String, Object> detail = memberService.getMemberDetail(id);
        return Result.success(detail);
    }

    /**
     * 生成会员编号
     *
     * @return 新生成的会员编号
     */
    @GetMapping("/member-no")
    public Result<String> generateMemberNo() {
        log.info("[MemberController] 生成会员编号");
        String memberNo = memberService.generateMemberNo();
        return Result.success(memberNo);
    }

    /**
     * 新增会员
     *
     * @param dto 会员信息
     * @return 新增后的会员
     */
    @PostMapping
    public Result<Long> save(@Valid @RequestBody MemberSaveDTO dto) {
        log.info("[MemberController] 新增会员，手机号：{}", dto.getPhone());
        Long id = memberService.saveMember(dto);
        return Result.success(id);
    }

    /**
     * 更新会员信息
     *
     * @param dto 会员信息
     * @return 操作结果
     */
    @PostMapping("/update")
    public Result<Void> update(@Valid @RequestBody MemberUpdateDTO dto) {
        log.info("[MemberController] 更新会员，id={}", dto.getId());
        memberService.updateMember(dto);
        return Result.success();
    }

    /**
     * 删除会员（逻辑删除）
     *
     * @param id 会员ID
     * @return 操作结果
     */
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        log.info("[MemberController] 删除会员，id={}", id);
        memberService.removeById(id);
        return Result.success();
    }

    /**
     * 会员余额充值
     * <p>
     * <b>幂等性要求：</b>请求头必须携带 {@code Idempotent-Token}，
     * 同一Token在30秒内重复提交将被拒绝。
     * </p>
     *
     * @param dto 充值参数
     * @return 操作结果
     */
    @PostMapping("/recharge")
    public Result<Void> recharge(@Valid @RequestBody MemberRechargeDTO dto) {
        log.info("[MemberController] 会员充值请求，memberId={}，amount={}", dto.getMemberId(), dto.getAmount());
        memberService.recharge(dto);
        return Result.success();
    }

    /**
     * 会员余额消费扣费
     * <p>
     * <b>幂等性要求：</b>请求头必须携带 {@code Idempotent-Token}。
     * </p>
     *
     * @param dto 消费参数
     * @return 操作结果
     */
    @PostMapping("/consume")
    public Result<Void> consume(@Valid @RequestBody MemberConsumeDTO dto) {
        log.info("[MemberController] 会员消费请求，memberId={}，amount={}", dto.getMemberId(), dto.getAmount());
        memberService.consume(dto);
        return Result.success();
    }
}
