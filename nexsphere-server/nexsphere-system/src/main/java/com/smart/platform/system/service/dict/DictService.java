package com.smart.platform.system.service.dict;

import com.baomidou.mybatisplus.extension.service.IService;
import com.smart.platform.system.domain.entity.dict.Dict;
import com.smart.platform.system.domain.entity.dict.DictItem;

import java.util.List;

/**
 * 字典 Service 接口
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
public interface DictService extends IService<Dict> {

    /**
     * 根据字典编码查询字典项列表
     *
     * @param dictCode 字典编码
     * @return 字典项列表
     */
    List<DictItem> getItemsByCode(String dictCode);
}
