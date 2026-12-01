package com.smart.platform.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 新增会员请求 DTO
 * <p>
 * 用于会员新增接口的入参封装，严格限制可传入字段，
 * 禁止直接使用 {@link com.smart.platform.member.domain.entity.Member} 实体作为 Controller 参数。
 * </p>
 * <p>
 * 等级和积分由系统根据余额自动计算，不可编辑。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
public class MemberSaveDTO {

    /**
     * 会员编号（可选，为空时系统自动生成）
     */
    private String memberNo;

    /**
     * 会员姓名
     */
    @NotBlank(message = "姓名不能为空")
    private String name;

    /**
     * 手机号（登录账号，唯一）
     */
    @NotBlank(message = "手机号不能为空")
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
     * 卡内余额（单位：元）
     * <p>填写后系统根据策略自动计算等级</p>
     */
    private BigDecimal balance;

    /**
     * 状态：0-注销，1-在用
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;
}
