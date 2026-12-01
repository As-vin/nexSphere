package com.smart.platform.member.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.member.domain.entity.MemberTransaction;
import org.apache.ibatis.annotations.Mapper;

/**
 * 会员交易流水 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface MemberTransactionMapper extends BaseMapper<MemberTransaction> {
}
