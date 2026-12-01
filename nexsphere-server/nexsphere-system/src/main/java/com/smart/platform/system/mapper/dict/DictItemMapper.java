package com.smart.platform.system.mapper.dict;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.smart.platform.system.domain.entity.dict.DictItem;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 字典项 Mapper 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Mapper
public interface DictItemMapper extends BaseMapper<DictItem> {

    /**
     * 根据字典编码查询启用的字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    @Select("SELECT i.* FROM sp_dict_item i " +
            "INNER JOIN sp_dict d ON i.dict_id = d.id " +
            "WHERE d.dict_code = #{dictCode} AND i.status = 1 AND i.deleted = 0 " +
            "ORDER BY i.sort ASC")
    List<DictItem> selectByDictCode(@Param("dictCode") String dictCode);
}
