/**
 * @module 调度中心模块
 * @fileName ProjectVerifyResultDTO
 * @desc 项目验证结果传输对象
 * @author Smart Platform Team
 * @createTime 2026-06-21
 */
package com.smart.platform.dispatch.dto;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 项目验证结果
 * <p>
 * 返回每项验证的进度、状态、失败原因及修复建议。
 * </p>
 */
@Data
public class ProjectVerifyResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 总体验证状态：0-进行中 1-全部通过 2-存在失败
     */
    private Integer overallStatus;

    /**
     * 验证项列表
     */
    private List<VerifyItem> items;

    /**
     * 单条验证项
     */
    @Data
    public static class VerifyItem implements Serializable {
        private static final long serialVersionUID = 1L;

        /**
         * 验证项名称
         */
        private String name;

        /**
         * 验证项标识
         */
        private String key;

        /**
         * 进度百分比 0-100
         */
        private Integer progress;

        /**
         * 状态：0-等待中 1-进行中 2-通过 3-失败
         */
        private Integer status;

        /**
         * 失败原因（状态为失败时必填）
         */
        private String failReason;

        /**
         * 修复建议或跳转提示
         */
        private String fixHint;

        /**
         * 关联字段名（用于前端快速定位）
         */
        private String relatedField;
    }
}
