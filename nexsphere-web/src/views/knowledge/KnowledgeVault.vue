<template>
  <div class="knowledge-vault fade-in">
    <!-- 列表视图 -->
    <template v-if="pageView === 'list'">
      <!-- 筛选栏 -->
      <div class="filter-bar">
        <div class="filter-left">
          <el-input v-model="query.keyword" placeholder="搜索知识..." clearable style="width: 220px" @input="debounceLoadItems">
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="query.itemType" placeholder="类型" clearable style="width: 110px" @change="loadItems" :popper-options="{ placement: 'bottom' }">
            <el-option label="笔记" value="NOTE" />
            <el-option label="文档" value="DOC" />
            <el-option label="图片" value="IMAGE" />
            <el-option label="音频" value="AUDIO" />
            <el-option label="视频" value="VIDEO" />
          </el-select>
          <el-button @click="resetQuery">重置</el-button>
        </div>
        <div class="filter-right">
          <el-button type="primary" @click="openEdit()">
            <el-icon><Plus /></el-icon>新增知识
          </el-button>
          <el-button @click="favCategoryManageVisible = true">
            <el-icon><Star /></el-icon>收藏分类
          </el-button>
          <el-button @click="categoryManageVisible = true">
            <el-icon><FolderOpened /></el-icon>目录分类
          </el-button>
        </div>
      </div>

      <!-- 面包屑 -->
      <div class="breadcrumb-wrap">
        <span class="breadcrumb-item" :class="{ active: !currentCategoryId }" @click="goRoot">
          <el-icon><HomeFilled /></el-icon> 全部
        </span>
        <template v-for="(crumb, idx) in breadcrumb" :key="crumb.id">
          <el-icon class="breadcrumb-sep"><ArrowRight /></el-icon>
          <span class="breadcrumb-item" :class="{ active: idx === breadcrumb.length - 1 }" @click="goBreadcrumb(idx)">{{ crumb.categoryName }}</span>
        </template>
      </div>

      <!-- 主体 -->
      <div class="vault-body">
        <!-- 左侧分类树 -->
        <div class="vault-sidebar">
          <div class="sidebar-title">
            <span>知识分类</span>
            <el-icon
              class="saction"
              :title="expandedKeys.size > 0 ? '收起全部' : '展开全部'"
              @click="expandedKeys.size > 0 ? collapseAllTree() : expandAllTree()"
            >
              <ChevronsDownUp v-if="expandedKeys.size > 0" />
              <ChevronsUpDown v-else />
            </el-icon>
          </div>
          <div class="tree-all-item" :class="{ active: !currentCategoryId }" @click="goRoot">
            <el-icon size="16"><HomeFilled /></el-icon>
            <span class="node-label">全部</span>
          </div>
          <el-tree
            ref="treeRef"
            :data="categoryTree"
            node-key="id"
            :props="{ label: 'categoryName', children: 'children' }"
            highlight-current
            :expand-on-click-node="false"
            @node-click="onTreeNodeClick"
            @node-expand="onTreeNodeExpand"
            @node-collapse="onTreeNodeCollapse"
          >
            <template #default="{ node, data }">
              <span class="tree-node" :class="{ active: currentCategoryId === data.id, matched: searchMatchedCategoryIds.has(data.id) }">
                <el-icon size="16"><component :is="resolveIcon(data.icon)" /></el-icon>
                <span class="node-label">{{ node.label }}</span>
                <span class="node-count">{{ itemCountByCategory[data.id] || 0 }}</span>
              </span>
            </template>
          </el-tree>
        </div>

        <!-- 右侧内容 -->
        <div class="vault-content">
          <!-- 选择具体分类时：显示文件夹 + 知识条目 -->
          <template v-if="currentCategoryId">
            <div v-if="subCategories.length" class="folder-section">
              <div class="section-title">文件夹</div>
              <div class="folder-grid">
                <div v-for="cat in subCategories" :key="cat.id" class="folder-card glass-card" @click="enterCategory(cat)">
                  <el-icon size="42" color="var(--color-primary)"><Folder /></el-icon>
                  <span class="folder-name">{{ cat.categoryName }}</span>
                  <span class="folder-count">{{ itemCountByCategory[cat.id] || 0 }} 项</span>
                </div>
              </div>
            </div>
            <div class="item-section">
              <div class="section-title">
                {{ categoryMap[currentCategoryId]?.categoryName || '知识' }}
                <span class="section-count">{{ currentItems.length }} 项</span>
              </div>
              <div v-if="currentItems.length === 0" class="empty-state">
                <el-icon size="48" color="var(--text-muted)"><Document /></el-icon>
                <p>暂无知识内容</p>
                <el-button type="primary" text @click="openEdit()">立即创建</el-button>
              </div>
              <div v-else class="knowledge-grid">
                <div v-for="item in currentItems" :key="item.id" class="knowledge-card glass-card" :class="{ pinned: item.isPinned === 1 }" @click="viewItem(item)">
                  <div v-if="item.isPinned === 1" class="pin-badge"><el-icon><Top /></el-icon></div>
                  <div class="card-visual">
                    <template v-if="item.coverId">
                      <img :src="downloadAttachmentUrl(item.coverId)" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'IMAGE' && item.fileUrl">
                      <img :src="item.fileUrl" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'VIDEO' && item.fileUrl">
                      <video :src="item.fileUrl" class="visual-video" muted />
                      <div class="video-mask"><el-icon size="28"><VideoPlay /></el-icon></div>
                    </template>
                    <template v-else>
                      <div class="visual-icon" :style="{ background: typeBg(item.itemType) }">
                        <el-icon size="32" color="#fff"><component :is="typeIcon(item.itemType)" /></el-icon>
                      </div>
                    </template>
                  </div>
                  <div class="card-info">
                    <div class="info-title">{{ item.title }}</div>
                    <div class="info-meta">
                      <el-tag size="small" :type="itemTypeTag(item.itemType)">{{ itemTypeName(item.itemType) }}</el-tag>
                      <span class="info-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                  </div>
                  <div class="card-hover-actions" @click.stop>
                    <el-icon class="haction" :class="{ active: item.isPinned === 1 }" @click="togglePinItem(item)">
                      <Top />
                    </el-icon>
                    <el-icon class="haction" @click="toggleFav(item)">
                      <StarFilled v-if="item.isFavorite === 1" class="active" />
                      <Star v-else />
                    </el-icon>
                    <el-icon class="haction" @click="openEdit(item)"><Edit /></el-icon>
                    <el-icon class="haction danger" @click="confirmDelete(item)"><Delete /></el-icon>
                  </div>
                </div>
              </div>
            </div>
          </template>

          <!-- 选择全部时：上半部分已收藏，下半部分全部知识，不展示文件夹 -->
          <template v-else>
            <!-- 已收藏区域 -->
            <div class="item-section favorite-section">
              <div class="section-title">
                <span>已收藏</span>
                <div class="fav-tabs">
                  <span
                    v-for="fc in favoriteCategories"
                    :key="fc.id"
                    class="fav-tab"
                    :class="{ active: currentFavoriteCategoryId === fc.id || (fc.id === '0' && !currentFavoriteCategoryId) }"
                    @click="currentFavoriteCategoryId = fc.id === '0' ? null : fc.id"
                  >
                    {{ fc.categoryName }}
                  </span>
                </div>
              </div>
              <div v-if="favoriteItems.length === 0" class="empty-state">
                <el-icon size="48" color="var(--text-muted)"><Star /></el-icon>
                <p>暂无收藏内容</p>
              </div>
              <div v-else class="knowledge-grid">
                <div v-for="item in favoriteItems" :key="item.id" class="knowledge-card glass-card" :class="{ pinned: item.isPinned === 1 }" @click="viewItem(item)">
                  <div v-if="item.isPinned === 1" class="pin-badge"><el-icon><Top /></el-icon></div>
                  <div class="card-visual">
                    <template v-if="item.coverId">
                      <img :src="downloadAttachmentUrl(item.coverId)" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'IMAGE' && item.fileUrl">
                      <img :src="item.fileUrl" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'VIDEO' && item.fileUrl">
                      <video :src="item.fileUrl" class="visual-video" muted />
                      <div class="video-mask"><el-icon size="28"><VideoPlay /></el-icon></div>
                    </template>
                    <template v-else>
                      <div class="visual-icon" :style="{ background: typeBg(item.itemType) }">
                        <el-icon size="32" color="#fff"><component :is="typeIcon(item.itemType)" /></el-icon>
                      </div>
                    </template>
                  </div>
                  <div class="card-info">
                    <div class="info-title">{{ item.title }}</div>
                    <div class="info-meta">
                      <el-tag size="small" :type="itemTypeTag(item.itemType)">{{ itemTypeName(item.itemType) }}</el-tag>
                      <span class="info-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                  </div>
                  <div class="card-hover-actions" @click.stop>
                    <el-icon class="haction" :class="{ active: item.isPinned === 1 }" @click="togglePinItem(item)">
                      <Top />
                    </el-icon>
                    <el-icon class="haction" @click="toggleFav(item)">
                      <StarFilled v-if="item.isFavorite === 1" class="active" />
                      <Star v-else />
                    </el-icon>
                    <el-icon class="haction" @click="openEdit(item)"><Edit /></el-icon>
                    <el-icon class="haction danger" @click="confirmDelete(item)"><Delete /></el-icon>
                  </div>
                </div>
              </div>
            </div>

            <!-- 全部知识区域 -->
            <div class="item-section all-section">
              <div class="section-title">
                全部知识
                <span class="section-count">{{ currentItems.length }} 项</span>
              </div>
              <div v-if="currentItems.length === 0" class="empty-state">
                <el-icon size="48" color="var(--text-muted)"><Document /></el-icon>
                <p>暂无知识内容</p>
                <el-button type="primary" text @click="openEdit()">立即创建</el-button>
              </div>
              <div v-else class="knowledge-grid">
                <div v-for="item in currentItems" :key="item.id" class="knowledge-card glass-card" :class="{ pinned: item.isPinned === 1 }" @click="viewItem(item)">
                  <div v-if="item.isPinned === 1" class="pin-badge"><el-icon><Top /></el-icon></div>
                  <div class="card-visual">
                    <template v-if="item.coverId">
                      <img :src="downloadAttachmentUrl(item.coverId)" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'IMAGE' && item.fileUrl">
                      <img :src="item.fileUrl" class="visual-img" />
                    </template>
                    <template v-else-if="item.itemType === 'VIDEO' && item.fileUrl">
                      <video :src="item.fileUrl" class="visual-video" muted />
                      <div class="video-mask"><el-icon size="28"><VideoPlay /></el-icon></div>
                    </template>
                    <template v-else>
                      <div class="visual-icon" :style="{ background: typeBg(item.itemType) }">
                        <el-icon size="32" color="#fff"><component :is="typeIcon(item.itemType)" /></el-icon>
                      </div>
                    </template>
                  </div>
                  <div class="card-info">
                    <div class="info-title">{{ item.title }}</div>
                    <div class="info-meta">
                      <el-tag size="small" :type="itemTypeTag(item.itemType)">{{ itemTypeName(item.itemType) }}</el-tag>
                      <span class="info-time">{{ formatTime(item.createTime) }}</span>
                    </div>
                  </div>
                  <div class="card-hover-actions" @click.stop>
                    <el-icon class="haction" :class="{ active: item.isPinned === 1 }" @click="togglePinItem(item)">
                      <Top />
                    </el-icon>
                    <el-icon class="haction" @click="toggleFav(item)">
                      <StarFilled v-if="item.isFavorite === 1" class="active" />
                      <Star v-else />
                    </el-icon>
                    <el-icon class="haction" @click="openEdit(item)"><Edit /></el-icon>
                    <el-icon class="haction danger" @click="confirmDelete(item)"><Delete /></el-icon>
                  </div>
                </div>
              </div>
            </div>
          </template>
        </div>
      </div>
    </template>

    <!-- 详情页 -->
    <template v-if="pageView === 'detail' && detailItem">
      <div class="page-view">
        <div class="page-header-bar">
          <el-button @click="pageView = 'list'"><el-icon><ArrowLeft /></el-icon>返回</el-button>
          <div class="page-title">{{ detailItem.title }}</div>
          <div class="page-actions">
            <el-button text @click="toggleFav(detailItem)">
              <el-icon size="18"><component :is="detailItem.isFavorite === 1 ? StarFilled : Star" /></el-icon>
              {{ detailItem.isFavorite === 1 ? '已收藏' : '收藏' }}
            </el-button>
            <el-button type="primary" text @click="editFromDetail"><el-icon><Edit /></el-icon>编辑</el-button>
            <el-button type="danger" text @click="confirmDeleteFromDetail"><el-icon><Delete /></el-icon>删除</el-button>
          </div>
        </div>
        <div class="page-body detail-body">
          <div class="detail-meta">
            <el-tag :type="itemTypeTag(detailItem.itemType)">{{ itemTypeName(detailItem.itemType) }}</el-tag>
            <span v-if="detailItem.tags" class="tag-list">
              <el-tag v-for="tag in parseTags(detailItem.tags)" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
            </span>
            <span class="detail-time">{{ formatTime(detailItem.createTime) }}</span>
          </div>
          <div v-if="detailItem.coverId" class="detail-cover">
            <img :src="downloadAttachmentUrl(detailItem.coverId)" />
          </div>
          <div class="detail-media">
            <template v-if="detailItem.itemType === 'IMAGE' && detailItem.fileUrl">
              <ImagePreview :src="detailItem.fileUrl" />
            </template>
            <template v-else-if="detailItem.itemType === 'VIDEO' && detailItem.fileUrl">
              <VideoPlayer :src="detailItem.fileUrl" />
            </template>
            <template v-else-if="detailItem.itemType === 'AUDIO' && detailItem.fileUrl">
              <AudioPlayer :src="detailItem.fileUrl" :file-name="detailItem.title" />
            </template>
          </div>
          <div class="detail-md-content" v-html="md2html(detailItem.content || '')" />
          <div v-if="detailAttachments.length" class="detail-attachments">
            <div class="attach-title">附件</div>
            <div class="attach-grid">
              <div v-for="att in detailAttachments" :key="att.id" class="attach-card glass-card">
                <template v-if="isImageFile(att.fileName)">
                  <el-image :src="downloadAttachmentUrl(att.id)" fit="cover" style="width:100%;height:120px;border-radius:6px;" preview-teleported />
                  <span class="attach-name">{{ att.fileName }}</span>
                </template>
                <template v-else-if="getFileCategory(att.fileName) === 'audio'">
                  <AudioPlayer :src="downloadAttachmentUrl(att.id)" :file-name="att.fileName" />
                </template>
                <template v-else-if="getFileCategory(att.fileName) === 'video'">
                  <VideoPlayer :src="downloadAttachmentUrl(att.id)" />
                </template>
                <template v-else>
                  <div class="attach-file">
                    <el-icon size="32"><component :is="resolveFileIcon(att.fileName)" /></el-icon>
                    <span class="attach-name">{{ att.fileName }}</span>
                    <el-link :href="downloadAttachmentUrl(att.id)" target="_blank" type="primary">下载</el-link>
                  </div>
                </template>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>

    <!-- 编辑页 -->
    <template v-if="pageView === 'edit'">
      <div class="page-view">
        <div class="page-header-bar">
          <el-button @click="goBackFromEdit"><el-icon><ArrowLeft /></el-icon>返回</el-button>
          <div class="page-title">{{ editForm.id ? '编辑知识' : '新增知识' }}</div>
          <div class="page-actions">
            <el-button type="primary" @click="saveEditForm">保存</el-button>
          </div>
        </div>
        <div class="page-body edit-body">
          <el-form :model="editForm" label-width="80px">
            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="标题" required ref="titleRef">
                  <el-input v-model="editForm.title" placeholder="知识标题" />
                </el-form-item>
              </el-col>
              <el-col :span="6">
                <FormTreeSelect
                  v-model="editForm.categoryId"
                  label="分类"
                  :data="categoryTree"
                  :props="{ label: 'categoryName', children: 'children', value: 'id' }"
                  check-strictly
                  clearable
                  placeholder="选择分类"
                  :popper-options="{ placement: 'bottom' }"
                />
              </el-col>
              <el-col :span="6">
                <FormSelect v-model="editForm.itemType" label="类型" placeholder="类型" :popper-options="{ placement: 'bottom' }">
                  <el-option label="笔记" value="NOTE" />
                  <el-option label="文档" value="DOC" />
                  <el-option label="图片" value="IMAGE" />
                  <el-option label="音频" value="AUDIO" />
                  <el-option label="视频" value="VIDEO" />
                </FormSelect>
              </el-col>
            </el-row>
            <FormSelect
              v-model="editFormTags"
              label="标签"
              multiple
              filterable
              allow-create
              default-first-option
              placeholder="输入标签，按回车确认"
              :popper-options="{ placement: 'bottom' }"
            >
              <el-option v-for="tag in tagHistory" :key="tag" :label="tag" :value="tag" />
            </FormSelect>
            <el-form-item label="封面">
              <div class="cover-upload-wrap">
                <el-upload
                  v-if="!editForm.coverId && !coverPreview"
                  :auto-upload="false"
                  :show-file-list="false"
                  accept=".jpg,.jpeg,.png,.gif,.webp,.bmp"
                  :on-change="onCoverChange"
                >
                  <div class="cover-placeholder">
                    <el-icon size="24"><Picture /></el-icon>
                    <span>点击上传封面</span>
                  </div>
                </el-upload>
                <div v-else class="cover-preview-box">
                  <img :src="coverPreview || (editForm.coverId ? downloadAttachmentUrl(editForm.coverId) : '')" />
                  <div class="cover-mask">
                    <el-button link type="danger" size="small" @click="removeCover">删除</el-button>
                  </div>
                </div>
              </div>
            </el-form-item>
            <el-form-item label="正文">
              <MarkdownEditor v-model="editForm.content" style="width: 100%; height: calc(100vh - 400px);" />
            </el-form-item>
            <el-form-item label="附件">
              <div class="attachment-area">
                <el-upload ref="uploadRef" v-model:file-list="fileList" :auto-upload="false" :show-file-list="false" multiple class="upload-trigger">
                  <el-button type="primary" text><el-icon><Upload /></el-icon>选择文件</el-button>
                </el-upload>
                <div v-if="existingAttachments.length" class="file-list">
                  <div v-for="att in existingAttachments" :key="att.id" class="file-item">
                    <div class="file-info">
                      <el-icon size="18"><component :is="resolveFileIcon(att.fileName)" /></el-icon>
                      <span class="file-name">{{ att.fileName }}</span>
                    </div>
                    <el-button link type="danger" size="small" @click="removeExistingAttachment(att)">删除</el-button>
                  </div>
                </div>
                <div v-if="fileList.length" class="file-list">
                  <div v-for="file in fileList" :key="file.uid" class="file-item">
                    <div class="file-info">
                      <el-icon size="18"><component :is="resolveFileIcon(file.name)" /></el-icon>
                      <span class="file-name">{{ file.name }}</span>
                      <span class="file-size">{{ formatFileSize(file.size) }}</span>
                    </div>
                    <el-button link type="danger" size="small" @click="removeNewFile(file)">删除</el-button>
                  </div>
                </div>
              </div>
            </el-form-item>
          </el-form>
        </div>
      </div>
    </template>

    <!-- 分类管理抽屉 -->
    <el-drawer v-model="categoryManageVisible" title="目录分类" size="420px">
      <div class="cat-manage-toolbar">
        <el-button type="primary" @click="openCategoryForm()"><el-icon><Plus /></el-icon>新增分类</el-button>
      </div>
      <el-tree :data="categoryTree" node-key="id" default-expand-all :expand-on-click-node="false" class="manage-tree" draggable :allow-drop="allowCategoryDrop" @node-drop="handleCategoryDrop">
        <template #default="{ data }">
          <div class="manage-tree-node">
            <span class="node-label">
              <el-icon size="16"><component :is="resolveIcon(data.icon)" /></el-icon>
              {{ data.categoryName }}
            </span>
            <span class="node-actions">
              <el-button link type="primary" @click="openCategoryForm(data)">编辑</el-button>
              <el-button link type="danger" @click="confirmDeleteCategory(data)">删除</el-button>
            </span>
          </div>
        </template>
      </el-tree>
    </el-drawer>

    <!-- 分类表单弹窗 -->
    <el-dialog v-model="categoryFormVisible" :title="categoryForm.id ? '编辑分类' : '新增分类'" width="560px" :close-on-click-modal="false">
      <el-form :model="categoryForm" label-width="80px">
        <el-form-item label="名称" required ref="catNameRef">
          <el-input v-model="categoryForm.categoryName" placeholder="分类名称" />
        </el-form-item>
        <FormTreeSelect
          v-model="categoryForm.parentId"
          label="父级"
          :data="categoryTree"
          :props="{ label: 'categoryName', children: 'children', value: 'id' }"
          check-strictly
          clearable
          placeholder="不选则为顶级分类"
          :popper-options="{ placement: 'bottom' }"
        />
        <el-form-item label="图标">
          <div class="icon-picker">
            <div v-for="icon in categoryIcons" :key="icon.name" class="icon-option" :class="{ active: categoryForm.icon === icon.name }" @click="categoryForm.icon = icon.name">
              <el-icon size="20"><component :is="icon.component" /></el-icon>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="categoryForm.sort" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input v-model="categoryForm.description" type="textarea" :rows="2" placeholder="分类描述" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="categoryFormVisible = false">取消</el-button>
        <el-button type="primary" @click="saveCategoryForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 收藏分类管理抽屉 -->
    <el-drawer v-model="favCategoryManageVisible" title="收藏分类" size="420px">
      <div class="cat-manage-toolbar">
        <el-button type="primary" @click="openFavCategoryForm()"><el-icon><Plus /></el-icon>新增分类</el-button>
      </div>
      <div ref="favCategoryListRef" class="fav-category-list">
        <div
          v-for="fc in favoriteCategories"
          :key="fc.id"
          class="fav-category-item"
          :class="{ system: fc.id === '0' }"
        >
          <span class="fav-cat-name">
            <el-icon size="16"><Star /></el-icon>
            {{ fc.categoryName }}
          </span>
          <span v-if="fc.id !== '0'" class="node-actions">
            <el-button link type="primary" @click="openFavCategoryForm(fc)">编辑</el-button>
            <el-button link type="danger" @click="confirmDeleteFavCategory(fc)">删除</el-button>
          </span>
          <span v-else class="node-actions">
            <el-tag size="small" type="info">系统默认</el-tag>
          </span>
        </div>
      </div>
    </el-drawer>

    <!-- 收藏分类表单弹窗 -->
    <el-dialog v-model="favCategoryFormVisible" :title="favCategoryForm.id ? '编辑收藏分类' : '新增收藏分类'" width="400px" :close-on-click-modal="false">
      <el-form :model="favCategoryForm" label-width="80px">
        <el-form-item ref="favCategoryNameRef" label="名称" required :class="{ 'field-shake': favCategoryShake }">
          <el-input v-model="favCategoryForm.categoryName" placeholder="分类名称" />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="favCategoryForm.sort" :min="0" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="favCategoryFormVisible = false">取消</el-button>
        <el-button type="primary" @click="saveFavCategoryForm">保存</el-button>
      </template>
    </el-dialog>

    <!-- 收藏选择弹窗 -->
    <el-dialog v-model="favSelectVisible" title="选择收藏分类" width="360px" :close-on-click-modal="false">
      <div class="fav-select-list">
        <div
          v-for="fc in favoriteCategories"
          :key="fc.id"
          class="fav-select-item"
          :class="{ active: favSelectCategoryId === fc.id }"
          @click="favSelectCategoryId = fc.id"
        >
          <el-icon size="18"><Star /></el-icon>
          <span>{{ fc.categoryName }}</span>
          <el-icon v-if="favSelectCategoryId === fc.id" class="check-icon"><Check /></el-icon>
        </div>
      </div>
      <template #footer>
        <el-button @click="favSelectVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmFavSelect">确认收藏</el-button>
      </template>
    </el-dialog>

    <!-- 封面裁剪弹窗 -->
    <ImageCropper
      :visible="cropperVisible"
      :image-file="cropperFile"
      @confirm="onCropperConfirm"
      @cancel="onCropperCancel"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Search, Plus, FolderOpened, Collection, Star, StarFilled, Edit, Delete,
  Document, Link, Folder, HomeFilled, Picture, VideoPlay, Headset,
  Upload, ArrowRight, ArrowLeft, ChatDotRound, View, MostlyCloudy, Grid,
  User, Setting, Monitor, Cpu, Management, Wallet, ShoppingCart,
  OfficeBuilding, Top, Check
} from '@element-plus/icons-vue'
import { ChevronsDownUp, ChevronsUpDown } from 'lucide-vue-next'
import {
  getCategoryTree, getCategoryChildren,
  saveCategory, updateCategory, deleteCategory, updateCategorySort,
  getItemList, saveItem, updateItem, deleteItem, toggleFavorite, togglePin,
  getFavoriteCategoryList, saveFavoriteCategory, updateFavoriteCategory, deleteFavoriteCategory, updateFavoriteCategorySort,
  type KnowledgeCategory, type KnowledgeItem, type KnowledgeQuery, type KnowledgeFavoriteCategory
} from '@/api/knowledge'
import {
  getAttachmentList, uploadAttachment, deleteAttachment, downloadAttachmentUrl,
  type Attachment
} from '@/api/dispatch'
import { getFileCategory, formatFileSize, isImageFile, getFileIcon } from '@/utils/file'
import { md2html } from '@/utils/markdown'
import MarkdownEditor from '@/components/MarkdownEditor.vue'
import FormSelect from '@/components/FormSelect.vue'
import FormTreeSelect from '@/components/FormTreeSelect.vue'
import ImagePreview from '@/components/media/ImagePreview.vue'
import AudioPlayer from '@/components/media/AudioPlayer.vue'
import VideoPlayer from '@/components/media/VideoPlayer.vue'
import ImageCropper from '@/components/ImageCropper.vue'
import Sortable from 'sortablejs'

// ==================== 视图状态 ====================
const pageView = ref<'list' | 'detail' | 'edit'>('list')

// ==================== 分类树 ====================
const categoryTree = ref<KnowledgeCategory[]>([])
const currentCategoryId = ref<string | null>(null)
const breadcrumb = ref<KnowledgeCategory[]>([])
const subCategories = ref<KnowledgeCategory[]>([])
const treeRef = ref<any>(null)
const expandedKeys = ref<Set<string>>(new Set())
const searchMatchedCategoryIds = ref<Set<string>>(new Set())

// ==================== 收藏分类 ====================
const favoriteCategories = ref<KnowledgeFavoriteCategory[]>([])
const currentFavoriteCategoryId = ref<string | null>(null)
const favCategoryManageVisible = ref(false)
const favCategoryFormVisible = ref(false)
const favCategoryForm = reactive<Partial<KnowledgeFavoriteCategory>>({
  id: '', categoryName: '', sort: 0
})
const favCategoryListRef = ref<HTMLElement | null>(null)
const favCategoryNameRef = ref<any>(null)
const favCategoryShake = ref(false)
let favSortable: Sortable | null = null

function initFavCategorySortable() {
  if (favSortable) {
    favSortable.destroy()
    favSortable = null
  }
  const el = favCategoryListRef.value
  if (!el) return
  favSortable = new Sortable(el, {
    animation: 150,
    handle: '.fav-category-item',
    filter: '.system',
    onMove: (evt) => {
      // 禁止把任何项拖到 system 项（全部收藏）之前
      if (evt.related.classList.contains('system') && !evt.willInsertAfter) {
        return false
      }
      return true
    },
    onEnd: async (evt) => {
      const items = [...favoriteCategories.value]
      const [moved] = items.splice(evt.oldIndex!, 1)
      items.splice(evt.newIndex!, 0, moved)
      // 全部收藏（系统默认）永远固定在最上面
      const sysIndex = items.findIndex(c => c.id === '0')
      if (sysIndex > 0) {
        const [sysItem] = items.splice(sysIndex, 1)
        items.unshift(sysItem)
      }
      favoriteCategories.value = items
      const updates = items.map((cat, index) => ({ id: cat.id, sort: index }))
      try {
        await updateFavoriteCategorySort(updates)
      } catch {
        await loadFavoriteCategories()
      }
    }
  })
}

watch(favCategoryManageVisible, (val) => {
  if (val) {
    nextTick(() => initFavCategorySortable())
  } else if (favSortable) {
    favSortable.destroy()
    favSortable = null
  }
})

async function loadFavoriteCategories() {
  favoriteCategories.value = await getFavoriteCategoryList() || []
}

function openFavCategoryForm(row?: KnowledgeFavoriteCategory) {
  if (row) {
    Object.assign(favCategoryForm, { ...row })
  } else {
    Object.assign(favCategoryForm, { id: '', categoryName: '', sort: 0 })
  }
  favCategoryFormVisible.value = true
}

async function saveFavCategoryForm() {
  if (!favCategoryForm.categoryName?.trim()) {
    favCategoryShake.value = true
    if (favCategoryNameRef.value) shakeField(favCategoryNameRef.value)
    setTimeout(() => { favCategoryShake.value = false }, 400)
    return
  }
  const payload: any = { ...favCategoryForm }
  if (!payload.id) delete payload.id
  if (payload.id) {
    await updateFavoriteCategory(payload)
    ElMessage.success('更新成功')
  } else {
    await saveFavoriteCategory(payload)
    ElMessage.success('创建成功')
  }
  favCategoryFormVisible.value = false
  await loadFavoriteCategories()
}

async function confirmDeleteFavCategory(row: KnowledgeFavoriteCategory) {
  await ElMessageBox.confirm(`确定删除收藏分类「${row.categoryName}」？`, '提示', { type: 'warning' })
  await deleteFavoriteCategory(row.id)
  ElMessage.success('删除成功')
  await loadFavoriteCategories()
}

const categoryMap = computed(() => {
  const map: Record<string, KnowledgeCategory> = {}
  function dfs(list: KnowledgeCategory[]) {
    for (const c of list) {
      map[c.id] = c
      if (c.children) dfs(c.children)
    }
  }
  dfs(categoryTree.value)
  return map
})

async function loadCategoryTree() {
  categoryTree.value = await getCategoryTree()
  await nextTick()
  // 恢复排序/刷新前的展开状态
  if (treeRef.value && expandedKeys.value.size > 0) {
    expandedKeys.value.forEach(key => {
      const node = treeRef.value.getNode(key)
      if (node) node.expand()
    })
  }
}

async function loadSubCategories() {
  subCategories.value = await getCategoryChildren(currentCategoryId.value || undefined)
}

function onTreeNodeClick(data: KnowledgeCategory) {
  enterCategory(data)
}

function enterCategory(cat: KnowledgeCategory) {
  currentCategoryId.value = cat.id
  updateBreadcrumb(cat.id)
  loadSubCategories()
  loadItems()
  treeRef.value?.setCurrentKey(cat.id)
}

function goRoot() {
  currentCategoryId.value = null
  breadcrumb.value = []
  loadSubCategories()
  loadItems()
  treeRef.value?.setCurrentKey(null)
}

function goBreadcrumb(index: number) {
  const cat = breadcrumb.value[index]
  currentCategoryId.value = cat.id
  breadcrumb.value = breadcrumb.value.slice(0, index + 1)
  loadSubCategories()
  loadItems()
  treeRef.value?.setCurrentKey(cat.id)
}

function updateBreadcrumb(targetId: string) {
  const path: KnowledgeCategory[] = []
  function dfs(nodes: KnowledgeCategory[]): boolean {
    for (const n of nodes) {
      path.push(n)
      if (n.id === targetId) return true
      if (n.children && dfs(n.children)) return true
      path.pop()
    }
    return false
  }
  dfs(categoryTree.value)
  breadcrumb.value = path
}

function onTreeNodeExpand(data: KnowledgeCategory) {
  expandedKeys.value.add(data.id)
}

function onTreeNodeCollapse(data: KnowledgeCategory) {
  expandedKeys.value.delete(data.id)
}

function expandAllTree() {
  const collect = (nodes: KnowledgeCategory[]) => {
    for (const node of nodes) {
      if (node.children && node.children.length > 0) {
        expandedKeys.value.add(node.id)
        collect(node.children)
      }
    }
  }
  collect(categoryTree.value)
  if (treeRef.value) {
    expandedKeys.value.forEach(key => {
      const node = treeRef.value.getNode(key)
      if (node) node.expand()
    })
  }
}

function collapseAllTree() {
  expandedKeys.value.clear()
  if (treeRef.value) {
    const collapseNode = (nodes: KnowledgeCategory[]) => {
      for (const node of nodes) {
        const treeNode = treeRef.value?.getNode(node.id)
        if (treeNode) treeNode.collapse()
        if (node.children) collapseNode(node.children)
      }
    }
    collapseNode(categoryTree.value)
  }
}

function findCategoryPathKeys(targetId: string, nodes: KnowledgeCategory[]): string[] {
  function dfs(list: KnowledgeCategory[], path: string[]): string[] | null {
    for (const node of list) {
      if (node.id === targetId) return [...path, node.id]
      if (node.children) {
        const result = dfs(node.children, [...path, node.id])
        if (result) return result
      }
    }
    return null
  }
  const path = dfs(nodes, [])
  return path || []
}

// ==================== 知识条目 ====================
const currentItems = ref<KnowledgeItem[]>([])
const allItems = ref<KnowledgeItem[]>([])
const query = reactive<KnowledgeQuery>({ keyword: '', itemType: '', status: 1 })

const itemCountByCategory = computed(() => {
  // 1. 先统计每个分类的直接条目数
  const directMap: Record<string, number> = {}
  for (const item of allItems.value) {
    if (item.categoryId) {
      directMap[item.categoryId] = (directMap[item.categoryId] || 0) + 1
    }
  }
  // 2. 递归累加：父级数量 = 自己直接数量 + 所有子级（递归）数量总和
  const totalMap: Record<string, number> = {}
  function calcTotal(categories: KnowledgeCategory[]) {
    for (const cat of categories) {
      let total = directMap[cat.id] || 0
      if (cat.children && cat.children.length > 0) {
        calcTotal(cat.children)
        for (const child of cat.children) {
          total += totalMap[child.id] || 0
        }
      }
      totalMap[cat.id] = total
    }
  }
  calcTotal(categoryTree.value)
  return totalMap
})

const tagHistory = computed(() => {
  const set = new Set<string>()
  for (const item of allItems.value) {
    if (item.tags) {
      parseTags(item.tags).forEach(t => set.add(t))
    }
  }
  return Array.from(set)
})

const favoriteItems = computed(() => {
  let items = allItems.value.filter(item => item.isFavorite === 1)
  if (currentFavoriteCategoryId.value) {
    // 分类收藏：只展示选中分类下的收藏
    items = items.filter(item => String(item.favoriteCategoryId || '0') === String(currentFavoriteCategoryId.value))
  }
  // 搜索关键词过滤：匹配标题、内容、标签
  if (query.keyword) {
    const kw = query.keyword.toLowerCase()
    items = items.filter(item =>
      (item.title && item.title.toLowerCase().includes(kw)) ||
      (item.content && item.content.toLowerCase().includes(kw)) ||
      (item.tags && item.tags.toLowerCase().includes(kw))
    )
  }
  return items.sort((a, b) => (b.isPinned || 0) - (a.isPinned || 0))
})

async function loadItems() {
  const params: KnowledgeQuery = { ...query }
  if (currentCategoryId.value) params.categoryId = currentCategoryId.value
  const res = await getItemList(params)
  currentItems.value = res || []

  // 搜索模式下自动展开并高亮包含搜索结果的目录层级
  if (query.keyword && !currentCategoryId.value && treeRef.value && res && res.length > 0) {
    const categoryIds = new Set<string>()
    for (const item of res) {
      if (item.categoryId) categoryIds.add(item.categoryId)
    }
    if (categoryIds.size > 0) {
      await nextTick()
      const keysToExpand = new Set<string>()
      const matchedIds = new Set<string>()
      for (const catId of categoryIds) {
        const path = findCategoryPathKeys(catId, categoryTree.value)
        path.forEach(k => keysToExpand.add(k))
        if (path.length > 0) matchedIds.add(path[path.length - 1])
      }
      // 展开路径上的所有父级节点
      for (const key of keysToExpand) {
        expandedKeys.value.add(key)
        const node = treeRef.value.getNode(key)
        if (node) node.expand()
      }
      // 高亮叶子节点（实际包含搜索结果的最深层目录）
      searchMatchedCategoryIds.value = matchedIds
    }
  } else if (!query.keyword) {
    searchMatchedCategoryIds.value.clear()
  }
}

async function loadAllItems() {
  allItems.value = await getItemList({ status: 1 }) || []
}

function resetQuery() {
  query.keyword = ''
  query.itemType = ''
  searchMatchedCategoryIds.value.clear()
  loadItems()
}

let searchTimer: any = null
function debounceLoadItems() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => loadItems(), 300)
}

// ==================== 分类管理 ====================
const categoryManageVisible = ref(false)
const categoryFormVisible = ref(false)
const categoryForm = reactive<Partial<KnowledgeCategory>>({
  id: '', categoryName: '', categoryCode: '', parentId: '', icon: 'Folder', sort: 0, description: ''
})

const categoryIcons = [
  { name: 'Folder', component: Folder },
  { name: 'Document', component: Document },
  { name: 'Picture', component: Picture },
  { name: 'VideoPlay', component: VideoPlay },
  { name: 'Headset', component: Headset },
  { name: 'User', component: User },
  { name: 'Setting', component: Setting },
  { name: 'Monitor', component: Monitor },
  { name: 'Cpu', component: Cpu },
  { name: 'Management', component: Management },
  { name: 'Wallet', component: Wallet },
  { name: 'ShoppingCart', component: ShoppingCart },
  { name: 'OfficeBuilding', component: OfficeBuilding },
  { name: 'ChatDotRound', component: ChatDotRound },
  { name: 'Grid', component: Grid },
  { name: 'Star', component: Star },
]

function openCategoryForm(row?: KnowledgeCategory) {
  if (row) {
    Object.assign(categoryForm, { ...row })
  } else {
    Object.assign(categoryForm, { id: '', categoryName: '', categoryCode: '', parentId: '', icon: 'Folder', sort: 0, description: '' })
  }
  categoryFormVisible.value = true
}

async function saveCategoryForm() {
  let hasError = false
  if (!categoryForm.categoryName) { shakeField(catNameRef.value); hasError = true }
  if (hasError) return
  const payload: any = { ...categoryForm }
  if (!payload.categoryCode) payload.categoryCode = 'cat_' + Date.now()
  if (!payload.id) delete payload.id
  if (payload.id) {
    await updateCategory(payload)
    ElMessage.success('更新成功')
  } else {
    await saveCategory(payload)
    ElMessage.success('创建成功')
  }
  categoryFormVisible.value = false
  await loadCategoryTree()
  await loadSubCategories()
}

async function confirmDeleteCategory(row: KnowledgeCategory) {
  await ElMessageBox.confirm(`确定删除分类「${row.categoryName}」？`, '提示', { type: 'warning' })
  await deleteCategory(row.id)
  ElMessage.success('删除成功')
  await loadCategoryTree()
  await loadSubCategories()
}

function allowCategoryDrop(draggingNode: any, dropNode: any, type: string) {
  if (type === 'inner') return false
  return draggingNode.parent === dropNode.parent
}

async function handleCategoryDrop(draggingNode: any, dropNode: any, dropType: string) {
  if (dropType === 'inner') return
  // 等待 el-tree 内部节点数据更新完成后再读取新顺序
  await nextTick()
  const parent = dropNode.parent
  if (!parent || !parent.childNodes) return
  const updates = parent.childNodes
    .filter((n: any) => n.data && n.data.id)
    .map((n: any, index: number) => ({ id: String(n.data.id), sort: index }))
  if (updates.length > 0) {
    try {
      await updateCategorySort(updates)
      await loadCategoryTree()
    } catch {
      await loadCategoryTree()
    }
  }
}

// ==================== 知识详情 ====================
const detailItem = ref<KnowledgeItem | null>(null)
const detailAttachments = ref<Attachment[]>([])

async function viewItem(item: KnowledgeItem) {
  detailItem.value = item
  detailAttachments.value = []
  if (item.id) {
    try {
      const allAtts = await getAttachmentList('knowledge', item.id) || []
      detailAttachments.value = allAtts.filter((att: Attachment) => String(att.id) !== String(item.coverId))
    } catch { }
  }
  pageView.value = 'detail'
}

function editFromDetail() {
  if (!detailItem.value) return
  openEdit(detailItem.value)
}

async function confirmDeleteFromDetail() {
  if (!detailItem.value) return
  await confirmDelete(detailItem.value)
  pageView.value = 'list'
}

// ==================== 知识编辑 ====================
const editForm = reactive<Partial<KnowledgeItem>>({
  id: '', categoryId: '', title: '', content: '', itemType: 'NOTE',
  fileUrl: '', thumbnailUrl: '', coverId: '', tags: '', isFavorite: 0, status: 1
})
const editFormOriginal = ref('')
const fileList = ref<any[]>([])
const existingAttachments = ref<Attachment[]>([])
const uploadRef = ref<any>(null)
const coverFile = ref<File | null>(null)
const coverPreview = computed(() => coverFile.value ? URL.createObjectURL(coverFile.value) : '')
const originalCoverId = ref<string>('')

const editFormTags = computed({
  get: () => parseTags(editForm.tags),
  set: (val: string[]) => { editForm.tags = val.join(',') }
})

const cropperVisible = ref(false)
const cropperFile = ref<File | null>(null)

function onCoverChange(file: any) {
  if (file && file.raw) {
    cropperFile.value = file.raw
    cropperVisible.value = true
  }
}

function onCropperConfirm(croppedFile: File) {
  coverFile.value = croppedFile
  cropperVisible.value = false
  cropperFile.value = null
}

function onCropperCancel() {
  cropperVisible.value = false
  cropperFile.value = null
}
function removeCover() {
  coverFile.value = null
  editForm.coverId = null as any
}

function openEdit(row?: KnowledgeItem) {
  if (row) {
    Object.assign(editForm, { ...row, categoryId: String(row.categoryId || '') })
    existingAttachments.value = []
    fileList.value = []
    coverFile.value = null
    originalCoverId.value = row?.coverId || ''
    if (row.id) {
      getAttachmentList('knowledge', row.id).then(res => {
        existingAttachments.value = (res || []).filter((att: Attachment) => String(att.id) !== String(row.coverId))
      }).catch(() => {})
    }
  } else {
    Object.assign(editForm, {
      id: '', categoryId: currentCategoryId.value || '', title: '', content: '', itemType: 'NOTE',
      fileUrl: '', thumbnailUrl: '', coverId: '', tags: '', isFavorite: 0, favoriteCategoryId: '', status: 1
    })
    existingAttachments.value = []
    fileList.value = []
    coverFile.value = null
    originalCoverId.value = ''
  }
  editFormOriginal.value = JSON.stringify({ ...editForm })
  pageView.value = 'edit'
}

function hasUnsavedChanges() {
  return JSON.stringify({ ...editForm }) !== editFormOriginal.value
}

function goBackFromEdit() {
  if (hasUnsavedChanges()) {
    ElMessageBox.confirm('有未保存的更改，确定要返回吗？', '提示', { type: 'warning' })
      .then(() => { pageView.value = 'list' })
      .catch(() => {})
  } else {
    pageView.value = 'list'
  }
}

async function saveEditForm() {
  let hasError = false
  if (!editForm.title) { shakeField(titleRef.value); hasError = true }
  if (hasError) return

  const isCreate = !editForm.id
  let itemId = editForm.id

  // 准备 payload
  const payload: any = { ...editForm }
  if (!payload.categoryId) payload.categoryId = undefined
  if (!payload.id) delete payload.id
  delete payload.thumbnailUrl

  // 新增时先保存基础信息（封面由后续流程单独处理）
  if (isCreate) {
    delete payload.coverId
    itemId = await saveItem(payload)
  }

  // 上传普通附件
  const pending = fileList.value.filter((f: any) => f.raw)
  if (itemId && pending.length) {
    for (const file of pending) {
      await uploadAttachment('knowledge', itemId, file.raw)
    }
    fileList.value = []
  }

  // 处理封面变更：先删旧封面，再上传新封面，最后统一更新 coverId
  let finalCoverId: string | null = editForm.coverId || null

  if (coverFile.value) {
    // 用户选择了新封面：如有旧封面则先删除旧附件
    if (originalCoverId.value) {
      try { await deleteAttachment(originalCoverId.value) } catch { }
    }
    try {
      finalCoverId = await uploadAttachment('knowledge', itemId, coverFile.value)
    } catch { }
    coverFile.value = null
  } else if (!editForm.coverId && originalCoverId.value) {
    // 用户删除了封面且未上传新封面：删除旧封面附件
    try { await deleteAttachment(originalCoverId.value) } catch { }
    finalCoverId = null
  }

  // 统一更新知识条目的 coverId
  payload.coverId = finalCoverId

  if (!isCreate) {
    // 修改：一次性更新所有字段（含最终 coverId）
    await updateItem(payload)
  } else if (finalCoverId) {
    // 新增：如有封面则更新 coverId
    await updateItem({ id: itemId, coverId: finalCoverId })
  }

  originalCoverId.value = ''
  ElMessage.success(isCreate ? '创建成功' : '更新成功')
  pageView.value = 'list'
  await loadItems()
  await loadAllItems()
}

async function confirmDelete(row: KnowledgeItem) {
  await ElMessageBox.confirm(`确定删除「${row.title}」？`, '提示', { type: 'warning' })
  await deleteItem(row.id)
  ElMessage.success('删除成功')
  await loadItems()
  await loadAllItems()
}

// ==================== 收藏选择弹窗 ====================
const favSelectVisible = ref(false)
const favSelectItem = ref<KnowledgeItem | null>(null)
const favSelectCategoryId = ref<string>('0')

function openFavSelect(row: KnowledgeItem) {
  favSelectItem.value = row
  favSelectCategoryId.value = row.favoriteCategoryId || '0'
  favSelectVisible.value = true
}

async function confirmFavSelect() {
  if (!favSelectItem.value) return
  const row = favSelectItem.value
  const next = row.isFavorite === 1 ? 0 : 1
  if (next === 1) {
    await toggleFavorite(row.id, 1, favSelectCategoryId.value === '0' ? undefined : favSelectCategoryId.value)
    row.isFavorite = 1
    row.favoriteCategoryId = favSelectCategoryId.value === '0' ? '' : favSelectCategoryId.value
    ElMessage.success('已收藏')
  } else {
    await toggleFavorite(row.id, 0)
    row.isFavorite = 0
    row.favoriteCategoryId = ''
    ElMessage.success('已取消收藏')
  }
  favSelectVisible.value = false
  await loadAllItems()
  await loadItems()
}

async function toggleFav(row: KnowledgeItem) {
  if (row.isFavorite === 1) {
    // 已收藏则直接取消
    await toggleFavorite(row.id, 0)
    row.isFavorite = 0
    row.favoriteCategoryId = ''
    ElMessage.success('已取消收藏')
    await loadAllItems()
    await loadItems()
  } else {
    // 未收藏：如果没有自定义收藏分类（只有系统默认「全部收藏」），直接归入全部收藏
    const hasCustomCategory = favoriteCategories.value.some(fc => fc.id !== '0')
    if (!hasCustomCategory) {
      await toggleFavorite(row.id, 1)
      row.isFavorite = 1
      row.favoriteCategoryId = ''
      ElMessage.success('已收藏')
      await loadAllItems()
      await loadItems()
    } else {
      openFavSelect(row)
    }
  }
}

async function togglePinItem(row: KnowledgeItem) {
  const next = row.isPinned === 1 ? 0 : 1
  await togglePin(row.id, next)
  row.isPinned = next
  ElMessage.success(next === 1 ? '已置顶' : '已取消置顶')
  await loadItems()
  await loadAllItems()
}

// 附件处理
function removeExistingAttachment(att: Attachment) {
  deleteAttachment(att.id)
  existingAttachments.value = existingAttachments.value.filter(a => a.id !== att.id)
}

function removeNewFile(file: any) {
  const idx = fileList.value.indexOf(file)
  if (idx > -1) fileList.value.splice(idx, 1)
}

// ==================== 表单校验抖动 ====================
const titleRef = ref<any>(null)
const catNameRef = ref<any>(null)

function shakeField(refObj: any) {
  if (!refObj?.$el) return
  const el = refObj.$el
  el.classList.add('field-shake')
  setTimeout(() => el.classList.remove('field-shake'), 400)
}

// ==================== 工具函数 ====================
const iconMap: Record<string, any> = {
  Collection, Folder, HomeFilled, User, Setting, Grid, Monitor, Cpu,
  Management, ChatDotRound, Wallet, ShoppingCart, OfficeBuilding, Star,
  Document, Link, Edit, Delete, Top, Search, Plus, FolderOpened, Picture,
  VideoPlay, Headset, Upload, ArrowRight, View, MostlyCloudy, StarFilled
}

function resolveIcon(name?: string) {
  return iconMap[name || ''] || Folder
}

function resolveFileIcon(filename: string) {
  const name = getFileIcon(filename)
  return iconMap[name] || Document
}

const typeMap: Record<string, { name: string; tag: any; icon: any; bg: string }> = {
  NOTE: { name: '笔记', tag: '', icon: Document, bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)' },
  DOC: { name: '文档', tag: 'info', icon: Document, bg: 'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)' },
  IMAGE: { name: '图片', tag: 'success', icon: Picture, bg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)' },
  AUDIO: { name: '音频', tag: 'warning', icon: Headset, bg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)' },
  VIDEO: { name: '视频', tag: 'primary', icon: VideoPlay, bg: 'linear-gradient(135deg, #fa709a 0%, #fee140 100%)' }
}

function itemTypeName(type?: string) { return typeMap[type || 'NOTE']?.name || '笔记' }
function itemTypeTag(type?: string) { return typeMap[type || 'NOTE']?.tag || '' }
function typeIcon(type?: string) { return typeMap[type || 'NOTE']?.icon || Document }
function typeBg(type?: string) { return typeMap[type || 'NOTE']?.bg || '#999' }

function parseTags(tags?: string) {
  if (!tags) return []
  try { const arr = JSON.parse(tags); if (Array.isArray(arr)) return arr } catch { }
  return tags.split(/[,，]/).map(t => t.trim()).filter(Boolean)
}

function formatTime(time?: string) {
  if (!time) return ''
  const d = new Date(time)
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`
}

// ==================== 初始化 ====================
onMounted(() => {
  loadCategoryTree()
  loadItems()
  loadAllItems()
  loadFavoriteCategories()
})
</script>

<style scoped lang="scss">
.knowledge-vault {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 14px;
  overflow-x: hidden;
}

.breadcrumb-wrap {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  flex-shrink: 0;
  overflow: hidden;
}

.breadcrumb-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: color 0.2s;
  white-space: nowrap;
  &:hover { color: var(--color-primary); }
  &.active { color: var(--color-primary); font-weight: 600; }
}

.breadcrumb-sep { color: var(--text-muted); font-size: 12px; flex-shrink: 0; }

.filter-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-shrink: 0;
  .filter-left { display: flex; align-items: center; gap: 10px; }
  .filter-right { display: flex; align-items: center; gap: 10px; }
}

.vault-body {
  display: flex;
  flex: 1;
  min-height: 0;
  gap: 14px;
  overflow: hidden;
}

.vault-sidebar {
  width: 230px;
  flex-shrink: 0;
  padding: 10px 6px;
  overflow-y: auto;
  overflow-x: hidden;
  .sidebar-title { font-size: 14px; font-weight: 600; color: var(--text-primary); margin-bottom: 8px; padding: 0 8px; display: flex; align-items: center; justify-content: space-between; }
  .saction { font-size: 14px; color: var(--text-muted); cursor: pointer; transition: color 0.2s;
    &:hover { color: var(--color-primary); }
  }
  :deep(.el-tree) {
    background: transparent !important;
    .el-tree-node__content {
      border-radius: 6px;
      margin-bottom: 2px;
      transition: background 0.2s;
      &:hover { background: var(--bg-hover); }
    }
    .el-tree-node.is-current > .el-tree-node__content {
      background: oklch(from var(--color-primary) l c h / 0.08);
    }
  }
}

.tree-all-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 10px;
  font-size: 13px;
  cursor: pointer;
  border-radius: 6px;
  margin-bottom: 4px;
  color: var(--text-secondary);
  transition: all 0.2s;
  &:hover { background: var(--bg-hover); color: var(--color-primary); }
  &.active { color: var(--color-primary); font-weight: 600; background: oklch(from var(--color-primary) l c h / 0.08); }
}

.tree-node {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  width: 100%;
  .node-label { flex: 1; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .node-count { font-size: 11px; color: var(--text-muted); flex-shrink: 0; }
  &.active { color: var(--color-primary); font-weight: 600; }
  &.matched {
    color: var(--color-primary);
    font-weight: 600;
    background: oklch(from var(--color-primary) l c h / 0.08);
    border-radius: 6px;
    padding: 0 4px;
    margin: 0 -4px;
  }
}

.vault-content {
  flex: 1;
  min-width: 0;
  overflow-y: auto;
  padding-right: 4px;
}

.folder-section { margin-bottom: 20px; }
.section-title { font-size: 13px; font-weight: 600; color: var(--text-secondary); margin-bottom: 10px; display: flex; align-items: center; gap: 8px; }
.section-count { font-size: 12px; color: var(--text-muted); font-weight: 400; }

.folder-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(140px, 1fr));
  gap: 14px;
}

.folder-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 18px 10px;
  border-radius: 10px;
  cursor: pointer;
  transition: var(--transition-base);
  &:hover { transform: translateY(-2px); box-shadow: var(--shadow-glow); }
  .folder-name { font-size: 13px; color: var(--text-primary); font-weight: 500; text-align: center; }
  .folder-count { font-size: 11px; color: var(--text-muted); }
}

.empty-state {
  height: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: var(--text-secondary);
  p { margin: 0; font-size: 15px; }
}

.knowledge-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 14px;
}

.knowledge-card {
  display: flex;
  flex-direction: column;
  border-radius: 10px;
  overflow: hidden;
  cursor: pointer;
  transition: var(--transition-base);
  position: relative;
  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-glow);
    .card-hover-actions { opacity: 1; }
  }
}

.card-visual {
  width: 100%;
  height: 130px;
  overflow: hidden;
  flex-shrink: 0;
  position: relative;
  background: var(--bg-secondary);
  .visual-img { width: 100%; height: 100%; object-fit: cover; }
  .visual-video { width: 100%; height: 100%; object-fit: cover; }
  .video-mask { position: absolute; inset: 0; display: flex; align-items: center; justify-content: center; background: rgba(0,0,0,0.25); color: #fff; }
  .visual-icon { width: 100%; height: 100%; display: flex; align-items: center; justify-content: center; }
}

.card-info {
  padding: 10px 12px;
  display: flex;
  flex-direction: column;
  gap: 6px;
  .info-title { margin: 0; font-size: 14px; font-weight: 600; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
  .info-meta { display: flex; align-items: center; justify-content: space-between; }
  .info-time { font-size: 11px; color: var(--text-muted); }
}

.card-hover-actions {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  align-items: center;
  gap: 6px;
  opacity: 0;
  transition: opacity 0.2s;
  background: rgba(0,0,0,0.45);
  padding: 4px 8px;
  border-radius: 6px;
}

.haction {
  font-size: 16px;
  color: #fff;
  cursor: pointer;
  transition: color 0.2s;
  &:hover { color: var(--color-primary); }
  &.active { color: #ffd700; }
  &.danger:hover { color: #ff4d4f; }
}

.cat-manage-toolbar { margin-bottom: 12px; text-align: right; padding-bottom: 12px; border-bottom: 1px solid var(--border-color); }

.manage-tree {
  background: transparent !important;
  .el-tree-node__content {
    border-radius: 6px;
    margin-bottom: 2px;
    transition: background 0.2s;
    padding: 4px 0;
    &:hover { background: var(--bg-hover); }
  }
  .el-tree-node.is-current > .el-tree-node__content {
    background: oklch(from var(--color-primary) l c h / 0.08);
  }
}

.manage-tree-node {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex: 1;
  font-size: 14px;
  .node-label { display: flex; align-items: center; gap: 6px; }
  .node-actions { display: flex; gap: 4px; flex-shrink: 0; margin-left: 8px; }
}

:deep(.el-select-dropdown .el-tree) {
  background: transparent !important;
  .el-tree-node__content {
    background: transparent !important;
    color: var(--text-primary);
    border-radius: 4px;
    &:hover {
      background-color: var(--bg-hover) !important;
      color: var(--color-primary) !important;
    }
  }
  .el-tree-node:focus > .el-tree-node__content {
    background-color: transparent !important;
  }
}

:deep(.el-select-dropdown) {
  background: var(--bg-container) !important;
  border: 1px solid var(--border-color) !important;
  .el-select-dropdown__wrap { background: transparent !important; }
  .el-select-dropdown__list { background: transparent !important; }
}

.icon-picker { display: flex; gap: 10px; flex-wrap: wrap; }
.icon-option {
  width: 40px; height: 40px; display: flex; align-items: center; justify-content: center;
  border-radius: 8px; border: 1px solid var(--border-color); cursor: pointer;
  transition: var(--transition-base); color: var(--text-secondary);
  &:hover { border-color: var(--color-primary); color: var(--color-primary); }
  &.active { border-color: var(--color-primary); background: oklch(from var(--color-primary) l c h / 0.12); color: var(--color-primary); }
}

.attachment-area { display: flex; flex-direction: column; gap: 8px; }
.file-list { display: flex; flex-direction: column; gap: 6px; }
.file-item {
  display: flex; align-items: center; justify-content: space-between;
  padding: 8px 10px; border-radius: 6px; background: var(--bg-container); border: 1px solid var(--border-color);
}
.file-info { display: flex; align-items: center; gap: 8px; flex: 1; min-width: 0; }
.file-name { font-size: 13px; color: var(--text-primary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.file-size { font-size: 12px; color: var(--text-muted); flex-shrink: 0; }

.page-view {
  display: flex;
  flex-direction: column;
  height: 100%;
  gap: 14px;
}

.page-header-bar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  flex-shrink: 0;
  .page-title { font-size: 16px; font-weight: 600; color: var(--text-primary); flex: 1; text-align: center; }
  .page-actions { display: flex; gap: 10px; }
}

.page-body {
  flex: 1;
  min-height: 0;
  overflow-y: auto;
  overflow-x: hidden;
  padding-right: 4px;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 8px;
  flex-wrap: wrap;
  margin-bottom: 14px;
  .tag-list { display: flex; gap: 6px; }
  .detail-time { font-size: 12px; color: var(--text-muted); margin-left: auto; }
}

.detail-media { margin-bottom: 16px; }
.detail-cover {
  margin-bottom: 16px;
  width: 100%;
  max-height: 260px;
  border-radius: 10px;
  overflow: hidden;
  img { width: 100%; height: 100%; object-fit: cover; }
}

.detail-md-content {
  font-size: 14px;
  line-height: 1.8;
  color: var(--text-primary);
  :deep(h1) { font-size: 22px; margin: 16px 0 10px; font-weight: 600; }
  :deep(h2) { font-size: 19px; margin: 14px 0 8px; font-weight: 600; }
  :deep(h3) { font-size: 16px; margin: 12px 0 6px; font-weight: 600; }
  :deep(p) { margin: 10px 0; }
  :deep(ul, ol) { margin: 10px 0; padding-left: 24px; }
  :deep(li) { margin: 4px 0; }
  :deep(blockquote) { margin: 12px 0; padding: 10px 14px; border-left: 3px solid var(--color-primary); background: var(--bg-secondary); border-radius: 0 6px 6px 0; color: var(--text-secondary); }
  :deep(pre) { margin: 12px 0; padding: 12px 14px; background: var(--bg-secondary); border-radius: 6px; overflow-x: auto; }
  :deep(code) { font-family: 'Fira Code', 'Consolas', monospace; font-size: 13px; background: var(--bg-secondary); padding: 2px 5px; border-radius: 4px; }
  :deep(pre code) { background: none; padding: 0; }
  :deep(img) { max-width: 100%; border-radius: 8px; margin: 10px 0; }
  :deep(a) { color: var(--color-primary); text-decoration: none; }
  :deep(hr) { border: none; border-top: 1px solid var(--border-color); margin: 14px 0; }
  :deep(del) { color: var(--text-muted); }
}

.detail-attachments { margin-top: 20px; }
.attach-title { font-size: 14px; font-weight: 600; color: var(--text-secondary); margin-bottom: 10px; }
.attach-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 12px; }
.attach-card { padding: 10px; border-radius: 8px; display: flex; flex-direction: column; align-items: center; gap: 8px; }
.attach-name { font-size: 12px; color: var(--text-secondary); overflow: hidden; text-overflow: ellipsis; white-space: nowrap; max-width: 100%; }
.attach-file { display: flex; flex-direction: column; align-items: center; gap: 8px; padding: 12px 0; }

.edit-body { padding-bottom: 20px; }

.page-view { overflow-x: hidden; }

.cover-upload-wrap {
  .cover-placeholder {
    width: 247px;
    height: 130px;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 6px;
    border: 2px dashed var(--border-color);
    border-radius: 8px;
    cursor: pointer;
    color: var(--text-muted);
    transition: var(--transition-base);
    &:hover { border-color: var(--color-primary); color: var(--color-primary); }
  }
  .cover-preview-box {
    width: 247px;
    height: 130px;
    border-radius: 8px;
    overflow: hidden;
    position: relative;
    img { width: 100%; height: 100%; object-fit: cover; }
    .cover-mask {
      position: absolute;
      inset: 0;
      display: flex;
      align-items: center;
      justify-content: center;
      background: rgba(0,0,0,0.35);
      opacity: 0;
      transition: opacity 0.2s;
    }
    &:hover .cover-mask { opacity: 1; }
  }
}

@keyframes field-shake {
  0%, 100% { transform: translateX(0); }
  20% { transform: translateX(-6px); }
  40% { transform: translateX(6px); }
  60% { transform: translateX(-4px); }
  80% { transform: translateX(4px); }
}
:deep(.field-shake) { animation: field-shake 0.4s ease-in-out; }

/* 置顶标记 */
.pin-badge {
  position: absolute;
  top: 6px;
  left: 6px;
  width: 22px;
  height: 22px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-primary);
  color: #fff;
  border-radius: 4px;
  font-size: 12px;
  z-index: 2;
}

/* 收藏页签 */
.fav-tabs {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: 12px;
}
.fav-tab {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  color: var(--text-secondary);
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  &:hover { color: var(--color-primary); background: var(--bg-hover); }
  &.active { color: var(--color-primary); background: oklch(from var(--color-primary) l c h / 0.12); font-weight: 600; }
}

/* 收藏分类列表（抽屉） */
.fav-category-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.fav-category-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border-radius: 6px;
  transition: background 0.2s;
  cursor: move;
  &:hover { background: var(--bg-hover); }
  &.system { opacity: 0.7; cursor: default; }
  &.sortable-ghost { opacity: 0.4; background: var(--bg-hover); }
  &.sortable-drag { background: var(--bg-secondary); box-shadow: var(--shadow-glow); }
  .fav-cat-name {
    display: flex;
    align-items: center;
    gap: 8px;
    font-size: 14px;
    color: var(--text-primary);
  }
}

/* 收藏选择弹窗 */
.fav-select-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
.fav-select-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: var(--text-primary);
  border: 1px solid transparent;
  &:hover { background: var(--bg-hover); }
  &.active { border-color: var(--color-primary); background: oklch(from var(--color-primary) l c h / 0.08); color: var(--color-primary); }
  .check-icon { margin-left: auto; }
}
</style>