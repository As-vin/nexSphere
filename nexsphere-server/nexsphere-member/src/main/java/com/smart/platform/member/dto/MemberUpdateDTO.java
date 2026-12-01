package com.smart.platform.member.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.time.LocalDate;

/**
 * 更新会员请求 DTO
 * <p>
 * 用于会员编辑接口的入参封装，严格限制可编辑字段，
 * 禁止直接使用 {@link com.smart.platform.member.domain.entity.Member} 实体作为 Controller 参数。
 * </p>
 * <p>
 * <b>不可编辑字段（由前端传入也会被清空）：</b>
 * 会员编号、等级、余额、积分、累计充值、累计消费。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class MemberUpdateDTO {

    /**
     * 会员ID
     */
    @NotNull(message = "会员ID不能为空")
    private Long id;

    /**
     * 会员姓名
     */
    private String name;

    /**
     * 手机号（登录账号，唯一）
     */
    @Pattern(regexp = "^1\\d{10}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 状态：0-注销，1-在用
     * <p>改为注销时后端会校验余额是否为0</p>
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
