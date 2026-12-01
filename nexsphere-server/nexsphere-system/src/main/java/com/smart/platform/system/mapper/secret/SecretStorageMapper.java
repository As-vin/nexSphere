package com.smart.platform.system.mapper.secret;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.secret.SecretStorage;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 敏感密钥存储 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface SecretStorageMapper extends BaseMapper<SecretStorage> {

    /**
     * 根据业务标识查询密钥列表
     *
     * @param refType 关联业务类型
     * @param refId   业务内唯一标识
     * @return 密钥列表
     */
    @Select("SELECT * FROM sp_secret_storage " +
            "WHERE ref_type = #{refType} AND ref_id = #{refId} AND deleted = 0")
    List<SecretStorage> selectByRef(@Param("refType") String refType, @Param("refId") String refId);

    /**
     * 根据业务标识和密钥类型查询单条密钥
     *
     * @param refType    关联业务类型
     * @param refId      业务内唯一标识
     * @param secretType 密钥类型
     * @return 密钥记录
     */
    @Select("SELECT * FROM sp_secret_storage " +
            "WHERE ref_type = #{refType} AND ref_id = #{refId} AND secret_type = #{secretType} AND deleted = 0 " +
            "LIMIT 1")
    SecretStorage selectByRefAndType(@Param("refType") String refType,
                                      @Param("refId") String refId,
                                      @Param("secretType") String secretType);
}
