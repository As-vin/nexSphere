/**
 * @module 知识宝库模块
 * @fileName KnowledgeController
 * @desc 知识宝库 REST API 控制器
 * @author Smart Platform Team
 * @createTime 2026-06-25
 */
package com.smart.platform.knowledge.controller;

import com.smart.platform.knowledge.domain.entity.KnowledgeCategory;
import com.smart.platform.knowledge.domain.entity.KnowledgeFavoriteCategory;
import com.smart.platform.knowledge.domain.entity.KnowledgeItem;
import com.smart.platform.knowledge.dto.KnowledgeCategoryDTO;
import com.smart.platform.knowledge.dto.KnowledgeFavoriteCategoryDTO;
import com.smart.platform.knowledge.dto.KnowledgeItemDTO;
import com.smart.platform.knowledge.dto.KnowledgeQueryDTO;
import com.smart.platform.knowledge.service.KnowledgeCategoryService;
import com.smart.platform.knowledge.service.KnowledgeFavoriteCategoryService;
import com.smart.platform.knowledge.service.KnowledgeItemService;
import com.smart.platform.system.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 知识宝库接口控制器
 *
 * 所有接口统一返回 Result 包装对象，仅使用 GET/POST 两种请求方式。
 * 分类管理：/api/v1/knowledge/category/**
 * 条目管理：/api/v1/knowledge/item/**
 */
@RestController
@RequestMapping("/api/v1/knowledge")
@RequiredArgsConstructor
public class KnowledgeController {

    private final KnowledgeCategoryService categoryService;
    private final KnowledgeFavoriteCategoryService favoriteCategoryService;
    private final KnowledgeItemService itemService;

    // ==================== 分类管理 ====================

    /**
     * 查询全部分类
     *
     * 获取所有知识分类，按 sort 升序排列
     *
     * @return 分类列表
     */
    @GetMapping("/category/list")
    public Result<List<KnowledgeCategory>> listCategories() {
        return Result.success(categoryService.listAll());
    }

    /**
     * 查询分类树
     *
     * 获取树形结构的知识分类
     *
     * @return 树形分类列表
     */
    @GetMapping("/category/tree")
    public Result<List<KnowledgeCategory>> listCategoryTree() {
        return Result.success(categoryService.listTree());
    }

    /**
     * 查询子分类
     *
     * 获取指定父分类下的直接子分类
     *
     * @param parentId 父分类ID（不传则查顶级）
     * @return 子分类列表
     */
    @GetMapping("/category/children")
    public Result<List<KnowledgeCategory>> listChildren(@RequestParam(required = false) Long parentId) {
        return Result.success(categoryService.listChildren(parentId));
    }

    /**
     * 新增分类
     *
     * 新增知识分类，自动校验 categoryCode 唯一性
     *
     * @param dto 分类信息
     * @return 成功提示
     */
    @PostMapping("/category/save")
    public Result<Void> saveCategory(@RequestBody KnowledgeCategoryDTO dto) {
        categoryService.saveCategory(dto);
        return Result.success();
    }

    /**
     * 更新分类
     *
     * 更新知识分类，若修改 categoryCode 需重新校验唯一性
     *
     * @param dto 分类信息（必须包含 id）
     * @return 成功提示
     */
    @PostMapping("/category/update")
    public Result<Void> updateCategory(@RequestBody KnowledgeCategoryDTO dto) {
        categoryService.updateCategory(dto);
        return Result.success();
    }

    /**
     * 删除分类
     *
     * 逻辑删除分类
     *
     * @param id 分类ID
     * @return 成功提示
     */
    @PostMapping("/category/delete/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 批量更新分类排序
     *
     * 拖动排序后批量更新同级分类的排序值
     *
     * @param list 分类排序列表
     * @return 成功提示
     */
    @PostMapping("/category/sort")
    public Result<Void> batchUpdateCategorySort(@RequestBody List<KnowledgeCategoryDTO> list) {
        categoryService.batchUpdateSort(list);
        return Result.success();
    }

    // ==================== 收藏分类管理 ====================

    /**
     * 查询全部收藏分类
     *
     * 获取所有收藏分类，按 sort 升序排列
     *
     * @return 收藏分类列表
     */
    @GetMapping("/favorite-category/list")
    public Result<List<KnowledgeFavoriteCategory>> listFavoriteCategories() {
        return Result.success(favoriteCategoryService.listAll());
    }

    /**
     * 新增收藏分类
     *
     * 新增知识收藏分类
     *
     * @param dto 分类信息
     * @return 成功提示
     */
    @PostMapping("/favorite-category/save")
    public Result<Void> saveFavoriteCategory(@RequestBody KnowledgeFavoriteCategoryDTO dto) {
        favoriteCategoryService.saveCategory(dto);
        return Result.success();
    }

    /**
     * 更新收藏分类
     *
     * 更新知识收藏分类，系统默认分类不可编辑
     *
     * @param dto 分类信息（必须包含 id）
     * @return 成功提示
     */
    @PostMapping("/favorite-category/update")
    public Result<Void> updateFavoriteCategory(@RequestBody KnowledgeFavoriteCategoryDTO dto) {
        favoriteCategoryService.updateCategory(dto);
        return Result.success();
    }

    /**
     * 删除收藏分类
     *
     * 逻辑删除收藏分类，系统默认分类不可删除
     *
     * @param id 分类ID
     * @return 成功提示
     */
    @PostMapping("/favorite-category/delete/{id}")
    public Result<Void> deleteFavoriteCategory(@PathVariable Long id) {
        favoriteCategoryService.deleteCategory(id);
        return Result.success();
    }

    /**
     * 批量更新收藏分类排序
     *
     * 拖动排序后批量更新收藏分类的排序值
     *
     * @param list 收藏分类排序列表
     * @return 成功提示
     */
    @PostMapping("/favorite-category/sort")
    public Result<Void> batchUpdateFavoriteCategorySort(@RequestBody List<KnowledgeFavoriteCategoryDTO> list) {
        favoriteCategoryService.batchUpdateSort(list);
        return Result.success();
    }

    // ==================== 条目管理 ====================

    /**
     * 查询条目列表
     *
     * 按分类、关键词、类型、状态、收藏等条件查询条目列表
     *
     * @param query 查询条件
     * @return 条目列表
     */
    @GetMapping("/item/list")
    public Result<List<KnowledgeItem>> listItems(KnowledgeQueryDTO query) {
        return Result.success(itemService.listByQuery(query));
    }

    /**
     * 查询条目详情
     *
     * 根据条目ID查询详情
     *
     * @param id 条目ID
     * @return 条目详情
     */
    @GetMapping("/item/detail/{id}")
    public Result<KnowledgeItem> getItemDetail(@PathVariable Long id) {
        return Result.success(itemService.getById(id));
    }

    /**
     * 新增条目
     *
     * 新增知识条目
     *
     * @param dto 条目信息
     * @return 创建的条目 ID
     */
    @PostMapping("/item/save")
    public Result<Long> saveItem(@RequestBody KnowledgeItemDTO dto) {
        Long id = itemService.saveItem(dto);
        return Result.success(id);
    }

    /**
     * 更新条目
     *
     * 更新知识条目
     *
     * @param dto 条目信息（必须包含 id）
     * @return 成功提示
     */
    @PostMapping("/item/update")
    public Result<Void> updateItem(@RequestBody KnowledgeItemDTO dto) {
        itemService.updateItem(dto);
        return Result.success();
    }

    /**
     * 删除条目
     *
     * 逻辑删除知识条目
     *
     * @param id 条目ID
     * @return 成功提示
     */
    @PostMapping("/item/delete/{id}")
    public Result<Void> deleteItem(@PathVariable Long id) {
        itemService.deleteItem(id);
        return Result.success();
    }

    /**
     * 切换收藏状态
     *
     * 切换条目的收藏状态，收藏时可指定收藏分类
     *
     * @param id 条目ID
     * @param isFavorite 是否收藏（0-否, 1-是）
     * @param favoriteCategoryId 收藏分类ID（可选，默认全部收藏）
     * @return 成功提示
     */
    @PostMapping("/item/favorite/{id}")
    public Result<Void> toggleFavorite(@PathVariable Long id,
                                       @RequestParam Integer isFavorite,
                                       @RequestParam(required = false) Long favoriteCategoryId) {
        itemService.toggleFavorite(id, isFavorite, favoriteCategoryId);
        return Result.success();
    }

    /**
     * 切换置顶状态
     *
     * 切换条目的置顶状态
     *
     * @param id 条目ID
     * @param isPinned 是否置顶（0-否, 1-是）
     * @return 成功提示
     */
    @PostMapping("/item/pin/{id}")
    public Result<Void> togglePin(@PathVariable Long id,
                                  @RequestParam Integer isPinned) {
        itemService.togglePin(id, isPinned);
        return Result.success();
    }

    /**
     * 归档/还原条目
     *
     * 归档或还原知识条目
     *
     * @param id 条目ID
     * @param status 状态（0-归档, 1-正常）
     * @return 成功提示
     */
    @PostMapping("/item/archive/{id}")
    public Result<Void> toggleArchive(@PathVariable Long id,
                                      @RequestParam Integer status) {
        itemService.toggleArchive(id, status);
        return Result.success();
    }
}
