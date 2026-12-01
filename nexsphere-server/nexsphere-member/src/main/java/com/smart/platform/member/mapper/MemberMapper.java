package com.smart.platform.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.member.domain.entity.Member;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.math.BigDecimal;

/**
 * 会员 Mapper 接口
 * <p>
 * 继承 MyBatis Plus 的 {@link BaseMapper}，获得基础的 CRUD 能力。
 * 自定义 SQL 通过注解方式编写，便于维护与数据库切换。
 * </p>
 * <p><b>国产数据库兼容性：</b></p>
 * <p>
 * 所有自定义 SQL 使用标准 ANSI SQL，避免数据库特有函数。
 * 金额计算使用 Java {@link BigDecimal} 处理，不依赖数据库浮点运算。
 * </p>
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface MemberMapper extends BaseMapper<Member> {

    /**
     * 查询最大会员编号（用于自动生成编号）
     * <p>
     * 按字典序查询最大的 member_no，便于在此基础上递增生成新编号。
     * </p>
     *
     * @return 最大会员编号，无记录时返回 null
     */
    @Select("SELECT MAX(member_no) FROM sp_member")
    String selectMaxMemberNo();

    /**
     * 原子性扣减余额并更新积分和等级（用于消费场景）
     * <p>
     * 在扣减余额的同时，累加累计消费金额、更新积分和会员等级。
     * </p>
     *
     * @param memberId 会员ID
     * @param amount   扣减金额（正数）
     * @param points   积分变动（正数增加）
     * @param level    新的会员等级
     * @return 影响行数，0表示余额不足或会员不存在
     */
    @Update("UPDATE sp_member SET balance = balance - #{amount}, " +
            "total_consume = total_consume + #{amount}, " +
            "points = points + #{points}, " +
            "level = #{level}, " +
            "update_time = NOW() " +
            "WHERE id = #{memberId} AND deleted = 0 AND balance >= #{amount}")
    int decreaseBalanceAndUpdateLevel(@Param("memberId") Long memberId,
                                       @Param("amount") BigDecimal amount,
                                       @Param("points") Integer points,
                                       @Param("level") Integer level);

    /**
     * 原子性增加余额（用于充值场景）
     * <p>
     * 使用数据库层原子操作 {@code balance = balance + #{amount}}，
     * 避免并发环境下的读取-修改-写入（RMW）竞态条件。
     * </p>
     *
     * @param memberId 会员ID
     * @param amount   增加金额（正数）
     * @param totalRechargeAmount 累计充值增加金额
     * @return 影响行数，0表示会员不存在
     */
    @Update("UPDATE sp_member SET balance = balance + #{amount}, " +
            "total_recharge = total_recharge + #{totalRechargeAmount}, " +
            "update_time = NOW() " +
            "WHERE id = #{memberId} AND deleted = 0 AND status = 1")
    int increaseBalance(@Param("memberId") Long memberId,
                        @Param("amount") BigDecimal amount,
                        @Param("totalRechargeAmount") BigDecimal totalRechargeAmount);

    /**
     * 原子性扣减余额（用于消费场景）
     * <p>
     * 通过 {@code balance >= #{amount}} 条件实现乐观锁效果，
     * 若余额不足则更新失败（返回0），由业务层转换为 {@link com.smart.platform.system.exception.BalanceNotEnoughException}。
     * </p>
     *
     * @param memberId 会员ID
     * @param amount   扣减金额（正数）
     * @return 影响行数，0表示余额不足或会员不存在
     */
    @Update("UPDATE sp_member SET balance = balance - #{amount}, " +
            "total_consume = total_consume + #{amount}, " +
            "update_time = NOW() " +
            "WHERE id = #{memberId} AND deleted = 0 AND status = 1 AND balance >= #{amount}")
    int decreaseBalance(@Param("memberId") Long memberId,
                        @Param("amount") BigDecimal amount);
}
