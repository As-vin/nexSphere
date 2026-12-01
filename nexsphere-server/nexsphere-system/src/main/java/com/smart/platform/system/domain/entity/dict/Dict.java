package com.smart.platform.system.domain.entity.dict;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 字典实体
 * <p>
 * 存储业务字典分类（如会员等级、订单状态等）。
 * 字典项通过 {@link DictItem} 关联。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_dict")
public class Dict extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 字典编码（全局唯一，如 member_level）
     */
    private String dictCode;

    /**
     * 字典名称（展示用）
     */
    private String dictName;

    /**
     * 字典说明
     */
    private String description;

    /**
     * 状态：0-禁用，1-启用
     */
    private Integer status;

    /**
     * 排序权重
     */
    private Integer sort;
}
