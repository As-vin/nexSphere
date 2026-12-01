package com.smart.platform.member.domain.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.smart.platform.system.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * 会员实体
 * <p>
 * 存储会员的基础信息、账户余额、积分及关联的微信OpenID。
 * 余额字段使用 {@link BigDecimal} 类型，确保金额计算精度。
 * </p>
 * <p><b>数据库表：</b>{@code sp_member}</p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sp_member")
public class Member extends BaseEntity {

    private static final long serialVersionUID = 1L;

    /**
     * 会员编号（业务唯一标识，对外展示）
     * <p>格式示例：MEM1234567890，由 SnowflakeIdUtil 生成</p>
     */
    private String memberNo;

    /**
     * 会员姓名
     */
    private String name;

    /**
     * 手机号（登录账号，唯一）
     */
    private String phone;

    /**
     * 头像URL
     */
    private String avatar;

    /**
     * 生日
     */
    private LocalDate birthday;

    /**
     * 性别：0-未知，1-男，2-女
     * @see com.smart.platform.system.constant.CommonConstant.Member
     */
    private Integer gender;

    /**
     * 当前余额（单位：元）
     * <p>必须使用数据库事务操作，禁止在内存中做加减后整行更新</p>
     */
    private BigDecimal balance;

    /**
     * 累计充值金额
     */
    private BigDecimal totalRecharge;

    /**
     * 累计消费金额
     */
    private BigDecimal totalConsume;

    /**
     * 当前积分
     */
    private Integer points;

    /**
     * 会员等级：1-普通，2-银卡，3-金卡
     */
    private Integer level;

    /**
     * 状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 备注
     */
    private String remark;

    /**
     * 微信OpenID（小程序/公众号用户标识）
     */
    private String wxOpenId;

    /**
     * 微信UnionID（跨应用统一标识）
     */
    private String wxUnionId;
}
