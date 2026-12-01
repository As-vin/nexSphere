package com.smart.platform.system.service.dict.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.smart.platform.system.domain.entity.dict.Dict;
import com.smart.platform.system.domain.entity.dict.DictItem;
import com.smart.platform.system.mapper.dict.DictItemMapper;
import com.smart.platform.system.mapper.dict.DictMapper;
import com.smart.platform.system.service.dict.DictService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 字典 Service 实现类
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Service
@RequiredArgsConstructor
public class DictServiceImpl extends ServiceImpl<DictMapper, Dict> implements DictService {

    private final DictItemMapper dictItemMapper;

    @Override
    public List<DictItem> getItemsByCode(String dictCode) {
        return dictItemMapper.selectByDictCode(dictCode);
    }
}
