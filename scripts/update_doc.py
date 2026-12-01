import re

path = r'F:\Java_Project\vin_mainCode\nexSphere\业务设计.md'
with open(path, 'r', encoding='utf-8') as f:
    content = f.read()

# 替换1: 顶部工具栏 -> 页签切换
old1 = """- **顶部工具栏（统一一行布局）**：搜索框（最左侧）+ 分段控制器（全部/空间智控/监控安防/外设接入）+ 新增设备按钮（最右侧）
  - 工具栏高度、padding、margin-bottom 通过 CSS 变量统一控制（`--toolbar-height`、`--toolbar-padding`、`--toolbar-margin-bottom`）
  - 新增按钮高度通过 `--add-btn-height` 统一控制"""
new1 = """- **页签切换**：`el-tabs` 容器置于顶部，包含「全部」「空间智控」「监控安防」「外设接入」四个页签
  - 页签样式：透明 header，仅 1px 底部分隔线（`--border-color`），激活态为 2px 主色底部指示线（`--color-primary`），文字颜色跟随主题变量实时切换
  - 工具栏（搜索框 + 新增设备按钮）仅在「全部」页签内显示"""

if old1 in content:
    content = content.replace(old1, new1)
    print('替换1成功: 顶部工具栏 -> 页签切换')
else:
    print('替换1失败: 未找到目标文本')

# 替换2: 空间智控模式
old2 = """- **空间智控模式（IOT）**：1行4列横向网格布局，可上下滚动
  - 四列对应四类：照明、新风空调、智能门窗、传感器
  - 使用 `grid-template-columns: repeat(4, 1fr)` 实现1行4列
  - 设备卡片恢复原始大小，每列内部纵向排列，超出时列内可上下滑动
  - 列与列之间带 16px 间距，整体区域可上下滚动"""
new2 = """- **空间智控模式（IOT）**：1行4列横向网格布局，四列内部独立滚动
  - 四列对应四类：照明、新风空调、智能门窗、传感器
  - 使用 `grid-template-columns: repeat(4, 1fr)` 实现1行4列，`grid-template-rows: minmax(0, 1fr)` 限制行高不被内容撑开
  - 每列内部纵向排列，设备卡片保持原始大小（`flex-shrink: 0`），超出时**列内**可上下滑动，不触发整页滚动
  - 列与列之间带 16px 间距，整体区域固定高度，通过 `overflow: hidden` 链拦截溢出"""

if old2 in content:
    content = content.replace(old2, new2)
    print('替换2成功: 空间智控模式更新')
else:
    print('替换2失败: 未找到目标文本')

# 替换3: 外设模式
old3 = """- **外设模式（PERIPHERAL）**：按子类型分组卡片布局，可上下滚动
  - 按子类型（打印机/语音播报/一体机/读卡器/扫码枪/收银机/小票机/考勤机）分组展示
  - 每组独立卡片区域，显示分类名称和设备数量
  - 支持模块内上下排序调整
  - 无分页栏，全部分组卡片纵向滚动展示
  - 每张卡片展示设备名称、状态、最后在线时间"""
new3 = """- **外设模式（PERIPHERAL）**：分组卡片化布局，可上下滚动
  - 按子类型（打印机/语音播报/一体机/读卡器/扫码枪/收银机/小票机）分组展示
  - 每个分组独立卡片容器（`var(--bg-card)` 背景 + `var(--radius-card)` 圆角 + `var(--border-color)` 边框），层次分明
  - 分组标题栏吸顶（`position: sticky; top: 0`），滚动时始终可见；支持点击展开/折叠分组内容
  - 标题栏右侧显示设备数量标签，支持上移/下移排序调整
  - 卡片 hover 动效：主色边框高亮 + 微阴影抬升（`translateY(-2px)`），0.25s 平滑过渡
  - 无分页栏，全部分组卡片纵向滚动展示
  - 每张卡片展示设备名称、状态、最后在线时间"""

if old3 in content:
    content = content.replace(old3, new3)
    print('替换3成功: 外设模式更新')
else:
    print('替换3失败: 未找到目标文本')

# 替换4: 项目总控页签样式
old4 = """- **双页签布局**：`el-tabs` 容器，包含「项目台账」和「调度中心」两个页签
  - 页签样式覆盖 `border-card` 默认深色背景，跟随主题变量确保文字清晰可见"""
new4 = """- **双页签布局**：`el-tabs` 容器置于顶部，包含「项目台账」和「调度中心」两个页签
  - 页签样式：透明 header，仅 1px 底部分隔线（`--border-color`），激活态为 2px 主色底部指示线（`--color-primary`），文字颜色跟随主题变量实时切换，无 `border-card` 默认灰色背景块"""

if old4 in content:
    content = content.replace(old4, new4)
    print('替换4成功: 项目总控页签样式更新')
else:
    print('替换4失败: 未找到目标文本')

with open(path, 'w', encoding='utf-8', newline='\r\n') as f:
    f.write(content)

print('文件已保存')
