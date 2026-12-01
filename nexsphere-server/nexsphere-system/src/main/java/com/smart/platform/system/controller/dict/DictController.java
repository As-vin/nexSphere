package com.smart.platform.system.controller.dict;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.smart.platform.system.domain.entity.dict.Dict;
import com.smart.platform.system.domain.entity.dict.DictItem;
import com.smart.platform.system.mapper.dict.DictItemMapper;
import com.smart.platform.system.result.Result;
import com.smart.platform.system.service.dict.DictService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 字典管理 Controller
 *
 * @author Smart Platform Team
 * @since 1.0.0
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/dict")
@RequiredArgsConstructor
public class DictController {

    private final DictService dictService;
    private final DictItemMapper dictItemMapper;

    /**
     * 查询全部字典
     */
    @GetMapping("/list")
    public Result<List<Dict>> list() {
        return Result.success(dictService.list());
    }

    /**
     * 根据字典编码查询字典项
     */
    @GetMapping("/items/{dictCode}")
    public Result<List<DictItem>> getItemsByCode(@PathVariable String dictCode) {
        return Result.success(dictService.getItemsByCode(dictCode));
    }

    /**
     * 新增字典
     */
    @PostMapping
    public Result<Dict> save(@RequestBody Dict dict) {
        dictService.save(dict);
        return Result.success(dict);
    }

    /**
     * 更新字典
     */
    @PostMapping("/update")
    public Result<Void> update(@RequestBody Dict dict) {
        dictService.updateById(dict);
        return Result.success();
    }

    /**
     * 批量更新字典项（根据 dictCode 和 itemCode 匹配更新或插入）
     * <p>
     * 用于策略配置变更时同步更新字典项名称等字段。
     * </p>
     *
     * @param dictCode 字典编码
     * @param items    字典项列表
     * @return 操作结果
     */
    @PostMapping("/items/batch/{dictCode}")
    @Transactional(rollbackFor = Exception.class)
    public Result<Void> batchUpdateItems(@PathVariable String dictCode, @RequestBody List<DictItem> items) {
        log.info("[字典批量更新] dictCode={}, itemsCount={}", dictCode, items.size());
        Dict dict = dictService.getOne(new LambdaQueryWrapper<Dict>().eq(Dict::getDictCode, dictCode));
        if (dict == null) {
            // 字典不存在时自动创建，避免策略保存失败
            log.warn("[字典批量更新] 字典不存在，自动创建 dictCode={}", dictCode);
            dict = new Dict();
            dict.setDictCode(dictCode);
            dict.setDictName(dictCode);
            dict.setDescription("系统自动创建");
            dict.setStatus(1);
            dict.setSort(0);
            dictService.save(dict);
        }
        Long dictId = dict.getId();
        for (DictItem item : items) {
            DictItem existing = dictItemMapper.selectOne(
                    new LambdaQueryWrapper<DictItem>()
                            .eq(DictItem::getDictId, dictId)
                            .eq(DictItem::getItemCode, item.getItemCode())
            );
            if (existing != null) {
                existing.setItemName(item.getItemName());
                if (item.getItemValue() != null) {
                    existing.setItemValue(item.getItemValue());
                }
                if (item.getSort() != null) {
                    existing.setSort(item.getSort());
                }
                dictItemMapper.updateById(existing);
            } else {
                item.setDictId(dictId);
                item.setStatus(1);
                dictItemMapper.insert(item);
            }
        }
        return Result.success();
    }

    /**
     * 删除字典（逻辑删除）
     */
    @PostMapping("/delete/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        dictService.removeById(id);
        return Result.success();
    }
}
