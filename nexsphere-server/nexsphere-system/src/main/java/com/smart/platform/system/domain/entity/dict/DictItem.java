package com.smart.platform.system.domain.entity.dict;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典项实体
 * <p>
 * 存储字典的具体项（如会员等级中的普通会员、银卡会员等）。
 * 通过 dictId 关联 {@link Dict}。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_dict_item")
public class DictItem extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 字典ID（关联 sp_dict.id）
     */
    private Long dictId;

    /**
     * 项编码（字典内唯一）
     */
    private String itemCode;

    /**
     * 项名称（展示用）
     */
    private String itemName;

    /**
     * 项值（如金额阈值、颜色值等）
     */
    private String itemValue;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 排序权重（越小越靠前）
     */
    private Integer sort;
}
