package com.smart.platform.member.dto;

import com.smart.platform.system.dto.PageDTO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 会员列表查询 DTO
 * <p>
 * 继承 {@link PageDTO} 获取分页参数，添加会员业务相关的查询条件。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class MemberQueryDTO extends PageDTO {

    /**
     * 会员编号（模糊查询）
     */
    private String memberNo;

    /**
     * 姓名（模糊查询）
     */
    private String name;

    /**
     * 手机号（精确查询）
     */
    private String phone;

    /**
     * 会员等级：1-普通，2-银卡，3-金卡
     */
    private Integer level;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;
}
