package com.smart.platform.common.util;

import cn.hutool.core.util.IdUtil;

/**
 * 雪花ID生成工具类
 * <p>
 * 封装 Hutool 的 Snowflake 实现，提供全局唯一ID生成能力。
 * 雪花ID优势：
 * <ul>
 *   <li>趋势递增，对数据库索引友好</li>
 *   <li>不依赖数据库自增，便于分库分表</li>
 *   <li>本地生成，高性能低延迟</li>
 *   <li>包含时间戳，可反解生成时间</li>
 * </ul>
 * </p>
 * <p><b>国产数据库兼容性：</b></p>
 * <p>
 * 金仓、达梦等国产数据库均支持 BIGINT 类型，雪花ID可直接使用。
 * 相比数据库自增序列，迁移时无需处理序列同步问题。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public class SnowflakeIdUtil {

    private SnowflakeIdUtil() {
        // 工具类禁止实例化
    }

    /**
     * 获取下一个雪花ID（Long类型）
     *
     * @return 全局唯一ID
     */
    public static long nextId() {
        return IdUtil.getSnowflakeNextId();
    }

    /**
     * 获取下一个雪花ID（String类型）
     * <p>适用于需要字符串ID的场景（如订单号前缀拼接前的原始ID）</p>
     *
     * @return 全局唯一ID的字符串形式
     */
    public static String nextIdStr() {
        return IdUtil.getSnowflakeNextIdStr();
    }

    /**
     * 生成带前缀的业务编号
     * <p>示例：MEM202406051234567890（会员编号）</p>
     *
     * @param prefix 业务前缀，如 "MEM"、"ORD"、"PAY"
     * @return 带前缀的唯一编号
     */
    public static String generateNo(String prefix) {
        return prefix + nextId();
    }
}
