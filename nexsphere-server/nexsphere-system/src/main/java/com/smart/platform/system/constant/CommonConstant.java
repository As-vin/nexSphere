package com.smart.platform.system.constant;

/**
 * 系统通用常量定义
 * <p>
 * 集中管理全局常量，避免魔法值分散在业务代码中。
 * 按模块组织内部类，保持命名空间清晰。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public final class CommonConstant {

    private CommonConstant() {
        // 工具类禁止实例化
    }

    /**
     * 会员模块常量
     */
    public static final class Member {
        /** 会员状态：正常 */
        public static final int STATUS_NORMAL = 1;
        /** 会员状态：禁用 */
        public static final int STATUS_DISABLED = 0;
        /** 会员等级：普通会员 */
        public static final int LEVEL_NORMAL = 1;
        /** 会员等级：银卡会员 */
        public static final int LEVEL_SILVER = 2;
        /** 会员等级：金卡会员 */
        public static final int LEVEL_GOLD = 3;
        /** 性别：未知 */
        public static final int GENDER_UNKNOWN = 0;
        /** 性别：男 */
        public static final int GENDER_MALE = 1;
        /** 性别：女 */
        public static final int GENDER_FEMALE = 2;
    }

    /**
     * 支付模块常量
     */
    public static final class Payment {
        /** 支付渠道：微信支付 */
        public static final String CHANNEL_WECHAT = "WECHAT";
        /** 支付渠道：支付宝 */
        public static final String CHANNEL_ALIPAY = "ALIPAY";
        /** 支付渠道：数字人民币 */
        public static final String CHANNEL_DCEP = "DCEP";
        /** 支付渠道：碰一碰 */
        public static final String CHANNEL_NFC = "NFC";
        /** 支付渠道：人脸支付 */
        public static final String CHANNEL_FACE = "FACE";
        /** 支付渠道：会员余额 */
        public static final String CHANNEL_BALANCE = "BALANCE";
        /** 支付状态：待支付 */
        public static final int STATUS_PENDING = 0;
        /** 支付状态：已支付 */
        public static final int STATUS_PAID = 1;
        /** 支付状态：已关闭 */
        public static final int STATUS_CLOSED = 2;
        /** 支付状态：已退款 */
        public static final int STATUS_REFUNDED = 3;
    }

}
