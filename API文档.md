# NexSphere API 文档

> **文档定位**: 项目所有对外、对内接口的标准化说明文档
> **生成方式**: 100% 自动化生成，禁止手动编辑
> **数据源**: 代码标准注释
> **更新机制**: 每次代码提交自动刷新，保证绝对一致

---

## 自动化生成说明

本文档由代码注释自动解析生成，**禁止任何手动改动**。

### 生成命令

```bash
# 自动生成最新 API 文档（Node.js 脚本）
node scripts/generate-api-doc.js
# 或一键生成全部文档
node scripts/generate-docs.js
```

### 接口注释规范

所有对外接口必须按以下格式编写注释，方可被解析生成文档：

```java
/**
 * 接口功能描述
 *
 * @param paramName 参数说明
 * @return 返回值说明
 */
```

### 接口模块清单

| 模块 | 前缀 | 接口数 |
|------|------|--------|
| / | `/api/v1/device` | 8 |
| / | `/api/v1/attachment` | 4 |
| / | `/api/v1/dispatch/project` | 13 |
| / | `/api/v1/knowledge` | 13 |
| 会员管理 Controller | `/api/v1/member` | 9 |
| AI厂商配置 Controller | `/api/v1/ai-vendor` | 2 |
| ASR 语音识别 Controller | `/api/v1/asr` | 2 |
| 智能对话记录 Controller | `/api/v1/chat` | 3 |
| 字典管理 Controller | `/api/v1/dict` | 6 |
| 策略配置 Controller | `/api/v1/strategy` | 6 |
| 敏感密钥存储 Controller | `/api/v1/secret` | 4 |

---

## /

- **Controller**: `DeviceController`
- **前缀**: `/api/v1/device`

### getDevicePage

- **请求方式**: `GET`
- **请求路径**: `/api/v1/device/page`
- **方法名**: `getDevicePage`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| query | `DeviceQueryDTO` | 否 | 查询条件（deviceName/deviceType/subType/status/pageNum/pageSize） |

**返回说明**: 分页设备列表

---

### getDeviceDetail

- **请求方式**: `GET`
- **请求路径**: `/api/v1/device/detail/{id}`
- **方法名**: `getDeviceDetail`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 设备ID |

**返回说明**: 设备详情

---

### saveDevice

- **请求方式**: `POST`
- **请求路径**: `/api/v1/device/save`
- **方法名**: `saveDevice`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `DeviceSaveDTO` | 是 | 设备信息 |

**返回说明**: 成功提示

---

### updateDevice

- **请求方式**: `POST`
- **请求路径**: `/api/v1/device/update`
- **方法名**: `updateDevice`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `DeviceSaveDTO` | 是 | 设备信息（必须包含 id） |

**返回说明**: 成功提示

---

### deleteDevice

- **请求方式**: `POST`
- **请求路径**: `/api/v1/device/delete/{id}`
- **方法名**: `deleteDevice`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 设备ID |

**返回说明**: 成功提示

---

### updateDeviceStatus

- **请求方式**: `POST`
- **请求路径**: `/api/v1/device/updateStatus`
- **方法名**: `updateDeviceStatus`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 否 | 设备ID |
| status | `Integer` | 否 | 目标状态（0-离线, 1-在线, 2-忙碌, 3-异常） |

**返回说明**: 成功提示

---

### getDeviceStatistics

- **请求方式**: `GET`
- **请求路径**: `/api/v1/device/statistics`
- **方法名**: `getDeviceStatistics`

**返回说明**: 统计结果 key=onlineCount/offlineCount/errorCount/totalCount, value=数量

---

### testDeviceConnection

- **请求方式**: `POST`
- **请求路径**: `/api/v1/device/testConnection`
- **方法名**: `testDeviceConnection`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 否 | 设备ID |

**返回说明**: 测试结果 success=true/false, message=测试详情

---

## /

- **Controller**: `AttachmentController`
- **前缀**: `/api/v1/attachment`

### listAttachments

- **请求方式**: `GET`
- **请求路径**: `/api/v1/attachment/list/{bizType}/{bizId}`
- **方法名**: `listAttachments`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bizType | `String` | 是 | 业务类型（如 project/member/device） |
| bizId | `Long` | 是 | 业务ID |

**返回说明**: 附件列表

---

### uploadAttachment

- **请求方式**: `POST`
- **请求路径**: `/api/v1/attachment/upload`
- **方法名**: `uploadAttachment`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| bizId | `Long` | 否 | 业务ID |
| bizType | `String` | 否 | 业务类型 |
| ("file" | `` | 否 |  |

**返回说明**: 成功提示

---

### downloadAttachment

- **请求方式**: `GET`
- **请求路径**: `/api/v1/attachment/download/{id}`
- **方法名**: `downloadAttachment`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 附件ID |
| response | `HttpServletResponse` | 否 | HTTP响应 |

**返回说明**: void

---

### deleteAttachment

- **请求方式**: `POST`
- **请求路径**: `/api/v1/attachment/delete/{id}`
- **方法名**: `deleteAttachment`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 附件ID |

**返回说明**: 成功提示

---

## /

- **Controller**: `ProjectController`
- **前缀**: `/api/v1/dispatch/project`

### getProjectPage

- **请求方式**: `GET`
- **请求路径**: `/api/v1/dispatch/project/page`
- **方法名**: `getProjectPage`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| query | `ProjectQueryDTO` | 否 | 查询条件 |

**返回说明**: 分页项目列表

---

### getProjectDetail

- **请求方式**: `GET`
- **请求路径**: `/api/v1/dispatch/project/detail/{id}`
- **方法名**: `getProjectDetail`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 项目详情

---

### saveProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/save`
- **方法名**: `saveProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `ProjectSaveDTO` | 是 | 项目信息 |

**返回说明**: 成功提示

---

### updateProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/update`
- **方法名**: `updateProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `ProjectSaveDTO` | 是 | 项目信息（必须包含 id） |

**返回说明**: 成功提示

---

### deleteProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/delete/{id}`
- **方法名**: `deleteProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 成功提示

---

### verifyProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/verify/{id}`
- **方法名**: `verifyProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 验证结果（含每项进度与失败原因）

---

### verifyProjectWithConfig

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/verify-with-config/{id}`
- **方法名**: `verifyProjectWithConfig`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |
| startupStepsJson | `String` | 否 | 启动步骤JSON |
| stopStepsJson | `String` | 否 | 停止步骤JSON |

**返回说明**: 验证结果（含每项进度与失败原因）

---

### confirmVerify

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/verify/confirm/{id}`
- **方法名**: `confirmVerify`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 成功提示

---

### startProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/start/{id}`
- **方法名**: `startProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 启动结果

---

### stopProject

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/stop/{id}`
- **方法名**: `stopProject`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 停止结果

---

### getProjectLogs

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/log/{id}`
- **方法名**: `getProjectLogs`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |
| false | `(required =` | 否 |  |
| "500" | `defaultValue =` | 否 |  |

**返回说明**: 日志内容列表

---

### downloadProjectLog

- **请求方式**: `GET`
- **请求路径**: `/api/v1/dispatch/project/log/download/{id}`
- **方法名**: `downloadProjectLog`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |
| response | `HttpServletResponse` | 否 | HTTP响应 |

**返回说明**: void

---

### clearProjectLog

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dispatch/project/log/clear/{id}`
- **方法名**: `clearProjectLog`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 项目ID |

**返回说明**: 成功提示

---

## /

- **Controller**: `KnowledgeController`
- **前缀**: `/api/v1/knowledge`

### 查询全部分类 获取所有知识分类，按 sort 升序排列

- **请求方式**: `GET`
- **请求路径**: `/api/v1/knowledge/category/list`
- **方法名**: `listCategories`

**返回说明**: 分类列表

---

### 查询分类树 获取树形结构的知识分类

- **请求方式**: `GET`
- **请求路径**: `/api/v1/knowledge/category/tree`
- **方法名**: `listCategoryTree`

**返回说明**: 树形分类列表

---

### 查询子分类 获取指定父分类下的直接子分类

- **请求方式**: `GET`
- **请求路径**: `/api/v1/knowledge/category/children`
- **方法名**: `listChildren`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| false | `(required =` | 否 |  |

**返回说明**: 子分类列表

---

### 新增分类 新增知识分类，自动校验 categoryCode 唯一性

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/category/save`
- **方法名**: `saveCategory`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `KnowledgeCategoryDTO` | 是 | 分类信息 |

**返回说明**: 成功提示

---

### 更新分类 更新知识分类，若修改 categoryCode 需重新校验唯一性

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/category/update`
- **方法名**: `updateCategory`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `KnowledgeCategoryDTO` | 是 | 分类信息（必须包含 id） |

**返回说明**: 成功提示

---

### 删除分类 逻辑删除分类

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/category/delete/{id}`
- **方法名**: `deleteCategory`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 分类ID |

**返回说明**: 成功提示

---

### 查询条目列表 按分类、关键词、类型、状态、收藏等条件查询条目列表

- **请求方式**: `GET`
- **请求路径**: `/api/v1/knowledge/item/list`
- **方法名**: `listItems`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| query | `KnowledgeQueryDTO` | 否 | 查询条件 |

**返回说明**: 条目列表

---

### 查询条目详情 根据条目ID查询详情

- **请求方式**: `GET`
- **请求路径**: `/api/v1/knowledge/item/detail/{id}`
- **方法名**: `getItemDetail`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 条目ID |

**返回说明**: 条目详情

---

### 新增条目 新增知识条目

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/item/save`
- **方法名**: `saveItem`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `KnowledgeItemDTO` | 是 | 条目信息 |

**返回说明**: 成功提示

---

### 更新条目 更新知识条目

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/item/update`
- **方法名**: `updateItem`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `KnowledgeItemDTO` | 是 | 条目信息（必须包含 id） |

**返回说明**: 成功提示

---

### 删除条目 逻辑删除知识条目

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/item/delete/{id}`
- **方法名**: `deleteItem`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 条目ID |

**返回说明**: 成功提示

---

### 切换收藏状态 切换条目的收藏状态

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/item/favorite/{id}`
- **方法名**: `toggleFavorite`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 条目ID |
| isFavorite | `Integer` | 否 | 是否收藏（0-否, 1-是） |

**返回说明**: 成功提示

---

### 归档/还原条目 归档或还原知识条目

- **请求方式**: `POST`
- **请求路径**: `/api/v1/knowledge/item/archive/{id}`
- **方法名**: `toggleArchive`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 条目ID |
| status | `Integer` | 否 | 状态（0-归档, 1-正常） |

**返回说明**: 成功提示

---

## 会员管理 Controller

- **Controller**: `MemberController`
- **前缀**: `/api/v1/member`

### 分页查询会员列表

- **请求方式**: `GET`
- **请求路径**: `/api/v1/member/page`
- **方法名**: `page`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| queryDTO | `MemberQueryDTO` | 否 | 查询条件（包含分页参数） |

**返回说明**: 分页会员列表

---

### 查询全部会员（不分页，适用于下拉选择等场景）

- **请求方式**: `GET`
- **请求路径**: `/api/v1/member/list`
- **方法名**: `list`

**返回说明**: 会员列表

---

### 根据ID查询会员详情（含交易记录）

- **请求方式**: `GET`
- **请求路径**: `/api/v1/member/detail/{id}`
- **方法名**: `getMemberDetail`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 会员ID |

**返回说明**: 会员详情 + 交易记录

---

### 生成会员编号

- **请求方式**: `GET`
- **请求路径**: `/api/v1/member/member-no`
- **方法名**: `generateMemberNo`

**返回说明**: 新生成的会员编号

---

### 新增会员

- **请求方式**: `POST`
- **请求路径**: `/api/v1/member`
- **方法名**: `save`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `MemberSaveDTO` | 是 | 会员信息 |

**返回说明**: 新增后的会员

---

### 更新会员信息

- **请求方式**: `POST`
- **请求路径**: `/api/v1/member/update`
- **方法名**: `update`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `MemberUpdateDTO` | 是 | 会员信息 |

**返回说明**: 操作结果

---

### 删除会员（逻辑删除）

- **请求方式**: `POST`
- **请求路径**: `/api/v1/member/delete/{id}`
- **方法名**: `delete`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 | 会员ID |

**返回说明**: 操作结果

---

### 会员余额充值 幂等性要求：请求头必须携带 ， 同一Token在30秒内重复提交将被拒绝。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/member/recharge`
- **方法名**: `recharge`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `MemberRechargeDTO` | 是 | 充值参数 |

**返回说明**: 操作结果

---

### 会员余额消费扣费 幂等性要求：请求头必须携带 。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/member/consume`
- **方法名**: `consume`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `MemberConsumeDTO` | 是 | 消费参数 |

**返回说明**: 操作结果

---

## AI厂商配置 Controller

- **Controller**: `AiVendorController`
- **前缀**: `/api/v1/ai-vendor`

### 测试厂商API连接

- **请求方式**: `POST`
- **请求路径**: `/api/v1/ai-vendor/test`
- **方法名**: `testConnection`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `AiVendorTestDTO` | 是 | 测试参数 |

**返回说明**: 是否连接成功

---

### 厂商AI对话代理 从 sp_secret_storage 读取真实密钥调用厂商API，策略配置 JSON 中不再包含密钥。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/ai-vendor/chat`
- **方法名**: `chat`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `AiChatDTO` | 是 | 对话参数（仅包含 messages 和 vendorId） |

**返回说明**: 厂商回复内容

---

## ASR 语音识别 Controller

- **Controller**: `AsrController`
- **前缀**: `/api/v1/asr`

### 测试 ASR 厂商 API 连通性

- **请求方式**: `POST`
- **请求路径**: `/api/v1/asr/test`
- **方法名**: `testProvider`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| request | `AsrTestRequest` | 是 | 测试请求参数 |

**返回说明**: 测试结果

---

### 执行语音识别 从 sp_secret_storage 读取真实密钥填充后调用 ASR 服务。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/asr/recognize`
- **方法名**: `recognize`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| request | `AsrRecognizeRequest` | 是 | 识别请求（含音频 Base64 和厂商类型） |

**返回说明**: 识别结果

---

## 智能对话记录 Controller

- **Controller**: `ChatController`
- **前缀**: `/api/v1/chat`

### 查询当前用户的历史会话列表

- **请求方式**: `GET`
- **请求路径**: `/api/v1/chat/sessions`
- **方法名**: `getSessions`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | `Long` | 否 | 用户ID |
| "20" | `(defaultValue =` | 否 |  |

**返回说明**: 会话列表

---

### 根据会话ID查询对话记录

- **请求方式**: `GET`
- **请求路径**: `/api/v1/chat/history`
- **方法名**: `getHistory`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| sessionId | `String` | 否 | 会话ID |

**返回说明**: 对话记录列表

---

### 批量保存对话记录（退出登录时调用） 同时会保存/更新会话维度信息（sp_chat_session）。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/chat/batch-save`
- **方法名**: `batchSave`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| records | `List<ChatRecord>` | 是 | 对话记录列表 |

**返回说明**: 操作结果

---

## 字典管理 Controller

- **Controller**: `DictController`
- **前缀**: `/api/v1/dict`

### 查询全部字典

- **请求方式**: `GET`
- **请求路径**: `/api/v1/dict/list`
- **方法名**: `list`

**返回说明**: Result<List<Dict>>

---

### 根据字典编码查询字典项

- **请求方式**: `GET`
- **请求路径**: `/api/v1/dict/items/{dictCode}`
- **方法名**: `getItemsByCode`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dictCode | `String` | 是 |  |

**返回说明**: Result<List<DictItem>>

---

### 新增字典

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dict`
- **方法名**: `save`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dict | `Dict` | 是 |  |

**返回说明**: Result<Dict>

---

### 更新字典

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dict/update`
- **方法名**: `update`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dict | `Dict` | 是 |  |

**返回说明**: Result<Void>

---

### 批量更新字典项（根据 dictCode 和 itemCode 匹配更新或插入） 用于策略配置变更时同步更新字典项名称等字段。

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dict/items/batch/{dictCode}`
- **方法名**: `batchUpdateItems`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dictCode | `String` | 是 | 字典编码 |
| items | `List<DictItem>` | 是 | 字典项列表 |

**返回说明**: 操作结果

---

### 删除字典（逻辑删除）

- **请求方式**: `POST`
- **请求路径**: `/api/v1/dict/delete/{id}`
- **方法名**: `delete`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 |  |

**返回说明**: Result<Void>

---

## 策略配置 Controller

- **Controller**: `StrategyConfigController`
- **前缀**: `/api/v1/strategy`

### 查询全部策略配置（按分类和排序权重排序）

- **请求方式**: `GET`
- **请求路径**: `/api/v1/strategy/list`
- **方法名**: `list`

**返回说明**: Result<List<StrategyConfig>>

---

### 根据策略键查询配置

- **请求方式**: `GET`
- **请求路径**: `/api/v1/strategy/{strategyKey}`
- **方法名**: `getByKey`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| strategyKey | `String` | 是 |  |

**返回说明**: Result<StrategyConfig>

---

### 新增策略配置

- **请求方式**: `POST`
- **请求路径**: `/api/v1/strategy`
- **方法名**: `save`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| config | `StrategyConfig` | 是 |  |

**返回说明**: Result<StrategyConfig>

---

### 更新策略配置

- **请求方式**: `POST`
- **请求路径**: `/api/v1/strategy/update`
- **方法名**: `update`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| config | `StrategyConfig` | 是 |  |

**返回说明**: Result<Void>

---

### 批量更新策略配置（仅保存变更项）

- **请求方式**: `POST`
- **请求路径**: `/api/v1/strategy/batch-update`
- **方法名**: `batchUpdate`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| configs | `List<StrategyConfig>` | 是 |  |

**返回说明**: Result<Void>

---

### 删除策略配置（逻辑删除）

- **请求方式**: `POST`
- **请求路径**: `/api/v1/strategy/delete/{id}`
- **方法名**: `delete`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | `Long` | 是 |  |

**返回说明**: Result<Void>

---

## 敏感密钥存储 Controller

- **Controller**: `SecretStorageController`
- **前缀**: `/api/v1/secret`

### 查询某业务标识下所有密钥的配置状态（不返回明文值）

- **请求方式**: `GET`
- **请求路径**: `/api/v1/secret/status`
- **方法名**: `getSecretStatus`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| refType | `String` | 否 | 关联业务类型 |
| refId | `String` | 否 | 业务内唯一标识 |

**返回说明**: 密钥类型 -> 是否已配置的映射

---

### 保存或更新密钥

- **请求方式**: `POST`
- **请求路径**: `/api/v1/secret/save`
- **方法名**: `saveSecret`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `SaveSecretDTO` | 是 | 密钥保存参数 |

**返回说明**: 操作结果

---

### 批量保存密钥

- **请求方式**: `POST`
- **请求路径**: `/api/v1/secret/save-batch`
- **方法名**: `saveSecretsBatch`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| dto | `SaveSecretsBatchDTO` | 是 | 批量保存参数 |

**返回说明**: 操作结果

---

### 删除某业务标识下的所有密钥

- **请求方式**: `POST`
- **请求路径**: `/api/v1/secret/delete`
- **方法名**: `deleteSecrets`

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| refType | `String` | 否 | 关联业务类型 |
| refId | `String` | 否 | 业务内唯一标识 |

**返回说明**: 操作结果

---


> **生成时间**: 2026/6/26 09:30:40
> **脚本路径**: `scripts/generate-api-doc.js`
