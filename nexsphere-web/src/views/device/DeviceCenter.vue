 <template>
  <div class="device-center">
    <el-tabs v-model="activeCategory" class="device-tabs">
      <el-tab-pane label="全部" name="ALL">
        <div class="all-tab-content">
          <div class="device-toolbar glass-card">
            <el-input v-model="searchKeyword" placeholder="请输入设备名称" clearable style="width: 220px" />
            <el-button type="primary" :icon="Plus" @click="handleAdd">新增设备</el-button>
          </div>
          <DataTable
      v-model:page-num="pageNum"
      v-model:page-size="pageSize"
      :total="total"
      :data="deviceList"
      row-key="id"
      @change="loadDeviceList()"
    >
      <el-table-column type="index" min-width="50" />
      <el-table-column prop="deviceName" label="设备名称" min-width="140" show-overflow-tooltip />
      <el-table-column prop="deviceCode" label="设备编码" min-width="140" show-overflow-tooltip />
      <el-table-column prop="deviceType" label="主类型" width="110">
        <template #default="{ row }">
          <el-tag size="small" :type="getTypeTagType(row.deviceType)">{{ getTypeLabel(row.deviceType) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="subType" label="子类型" width="110">
        <template #default="{ row }">
          {{ getSubTypeLabel(row.subType) }}
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag size="small" :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="lastOnlineTime" label="最后在线" width="160">
        <template #default="{ row }">{{ formatTime(row.lastOnlineTime) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleEdit(row)">编辑</el-button>
          <el-button link type="primary" @click="handleTestConnection(row)">测试</el-button>
          <el-button link :type="row.status === 1 ? 'warning' : 'success'" @click="toggleStatus(row)">
            {{ row.status === 1 ? '下线' : '上线' }}
          </el-button>
          <el-button link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>
        </div>
      </el-tab-pane>
      <el-tab-pane label="空间智控" name="IOT">
        <div class="iot-layout-wrapper">
      <div class="iot-horizontal-layout">
        <div v-for="group in iotGroups" :key="group.subType" class="iot-column">
          <div class="iot-column-header">
            <div class="iot-column-title">
              <el-icon size="18"><component :is="group.icon" /></el-icon>
              <span>{{ group.label }}</span>
              <el-tag size="small" type="info">{{ group.devices.length }}个</el-tag>
            </div>
          </div>
          <div class="iot-column-body">
            <div v-for="d in group.devices" :key="d.id" class="iot-card glass-card">
              <div class="iot-header">
                <el-icon size="20"><component :is="group.icon" /></el-icon>
                <span class="iot-name">{{ d.deviceName }}</span>
                <el-tag size="small" :type="getStatusType(d.status)">{{ getStatusLabel(d.status) }}</el-tag>
              </div>
              <div class="iot-body">
                <div v-if="d.subType === 'LIGHT'" class="iot-control">
                  <span>亮度</span><el-slider :model-value="50" show-stops />
                  <span>色温</span><el-slider :model-value="30" show-stops />
                </div>
                <div v-else-if="d.subType === 'FRESH_AC'" class="iot-control">
                  <div class="ac-temp">
                    <el-button circle :icon="Minus" />
                    <span class="temp-display">24°C</span>
                    <el-button circle :icon="Plus" />
                  </div>
                  <el-radio-group model-value="cool" size="small">
                    <el-radio-button label="制冷" value="cool" />
                    <el-radio-button label="制热" value="heat" />
                    <el-radio-button label="送风" value="fan" />
                  </el-radio-group>
                </div>
                <div v-else-if="d.subType === 'SMART_DOOR'" class="iot-control">
                  <el-button type="primary" size="large" :icon="Unlock" style="width: 100%">开锁</el-button>
                </div>
                <div v-else-if="d.subType === 'SENSOR'" class="iot-control sensor-info">
                  <span>温度: 26°C</span><span>湿度: 58%</span><span>PM2.5: 35</span>
                </div>
                <div v-else class="iot-placeholder">该设备类型暂无可视化控制面板</div>
              </div>
            </div>
            <div v-if="group.devices.length === 0" class="iot-empty">暂无{{ group.label }}设备</div>
          </div>
        </div>
      </div>
    </div>
      </el-tab-pane>
      <el-tab-pane label="监控安防" name="MONITOR">
        <div class="monitor-layout-v4">
      <div class="monitor-sidebar narrow">
        <div class="sidebar-header">监控设备</div>
        <div
          v-for="d in monitorDevices" :key="d.id"
          class="device-card"
          :class="{ active: selectedDevice?.id === d.id }"
          @click="selectedDevice = d"
        >
          <div class="card-top">
            <el-icon size="16"><VideoCamera /></el-icon>
            <span class="card-title">{{ d.deviceName }}</span>
            <span class="status-dot" :class="'s-' + d.status"></span>
          </div>
          <div class="card-meta">{{ d.deviceCode }}</div>
        </div>
      </div>
      <div class="monitor-center-v4">
        <div class="monitor-canvas-area">
          <div v-if="selectedDevice" class="canvas-inner">
            <div class="canvas-toolbar">
              <span>{{ selectedDevice.deviceName }}<span class="toolbar-date">{{ selectedMonitorDate }}</span></span>
              <div class="canvas-actions">
                <el-button size="small" :icon="RefreshRight">刷新</el-button>
                <el-button size="small" :icon="FullScreen">全屏</el-button>
                <el-button size="small" :icon="Crop">截图</el-button>
              </div>
            </div>
            <div class="screen-canvas">
              <div class="monitor-placeholder">
                <el-icon size="48" color="var(--text-placeholder)"><VideoCamera /></el-icon>
                <p>监控画面区域</p>
                <p class="sub">{{ selectedDevice.ipAddress ? selectedDevice.ipAddress : '暂无画面源' }}</p>
              </div>
            </div>
            <div class="monitor-timeline-overlay">
              <el-button circle size="small" :icon="timelinePlaying ? VideoPause : VideoPlay" @click="toggleTimelinePlay" />
              <el-slider v-model="monitorTimeline" :max="monitorTimelineMax" style="flex:1" />
              <span class="live-time">{{ currentLiveTime }}</span>
            </div>
          </div>
          <div v-else class="empty-state">
            <el-icon size="48" color="var(--text-placeholder)"><VideoCamera /></el-icon>
            <p>暂无监控设备</p>
          </div>
        </div>
      </div>
      <div class="monitor-right-panel-v4">
        <div class="history-calendar-area">
          <div class="panel-title">历史记录</div>
          <el-calendar v-model="monitorCalendarDate" class="compact-calendar" @pick="handleCalendarPick">
            <template #header="{ date }">
              <span class="calendar-month">{{ date }}</span>
            </template>
            <template #date-cell="{ data }">
              <div
                class="calendar-cell"
                :class="{ 'is-today': data.isSelected, 'is-future': isFutureDate(data.day) }"
                @click="!isFutureDate(data.day) && handleCalendarPick(data.day)"
              >
                {{ data.day.split('-')[2] }}
              </div>
            </template>
          </el-calendar>
        </div>
        <div v-if="selectedDevice" class="ptz-panel-v4">
          <div class="ptz-pad">
            <el-button circle :icon="ArrowUp" />
            <div class="ptz-mid">
              <el-button circle :icon="ArrowLeft" />
              <el-button circle :icon="VideoCamera" />
              <el-button circle :icon="ArrowRight" />
            </div>
            <el-button circle :icon="ArrowDown" />
          </div>
          <div class="ptz-zoom">
            <el-button size="small"><el-icon><ZoomOut /></el-icon> 缩小</el-button>
            <el-button size="small"><el-icon><ZoomIn /></el-icon> 放大</el-button>
          </div>
        </div>
      </div>
    </div>
      </el-tab-pane>
      <el-tab-pane label="外设接入" name="PERIPHERAL">
        <div class="peripheral-category-layout">
      <div v-for="(group, index) in peripheralGroups" :key="group.subType" class="peripheral-section">
        <div class="section-title" @click="toggleGroup(group.subType)">
          <div class="section-title-left">
            <el-icon size="14" class="expand-icon" :class="{ collapsed: !isExpanded(group.subType) }"><ArrowDown /></el-icon>
            <el-icon size="18"><component :is="group.icon" /></el-icon>
            <span>{{ group.label }}</span>
            <el-tag size="small" type="info">{{ group.devices.length }}个</el-tag>
          </div>
          <div class="section-sort-actions" @click.stop>
            <el-button link :disabled="index === 0" @click="movePeripheralGroupUp(index)" title="上移">
              <el-icon><CaretTop /></el-icon>
            </el-button>
            <el-button link :disabled="index === peripheralGroups.length - 1" @click="movePeripheralGroupDown(index)" title="下移">
              <el-icon><CaretBottom /></el-icon>
            </el-button>
          </div>
        </div>
        <div v-show="isExpanded(group.subType)" class="peripheral-grid">
          <div v-for="d in group.devices" :key="d.id" class="peripheral-card glass-card">
            <div class="peripheral-header">
              <el-icon size="22"><component :is="group.icon" /></el-icon>
              <span class="peripheral-name">{{ d.deviceName }}</span>
              <el-tag size="small" :type="getStatusType(d.status)">{{ getStatusLabel(d.status) }}</el-tag>
            </div>
            <div class="peripheral-info">
              <div class="info-row"><span class="info-label">编码</span><span>{{ d.deviceCode }}</span></div>
              <div class="info-row"><span class="info-label">类型</span><span>{{ getSubTypeLabel(d.subType) }}</span></div>
              <div class="info-row"><span class="info-label">最后使用</span><span>{{ formatTime(d.lastOnlineTime) }}</span></div>
            </div>
            <div class="peripheral-actions">
              <el-button size="small" type="primary" @click="handleTestConnection(d)">测试</el-button>
              <el-button size="small" @click="handleConfig(d)">配置</el-button>
              <el-button size="small" type="danger" @click="handleDisconnect(d)">断开</el-button>
            </div>
          </div>
          <div v-if="group.devices.length === 0" class="peripheral-empty">暂无{{ group.label }}设备</div>
        </div>
      </div>
    </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 新增/编辑弹窗：六排表单 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑设备' : '新增设备'"
      width="860px"
      top="6vh"
      align-center
      draggable
      destroy-on-close
      :close-on-click-modal="false"
      class="device-dialog"
    >
      <el-form ref="formRef" :model="formData" label-width="86px">
        <!-- 第一排：设备名称，设备唯一编码 -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item
              label="设备名称"
              required
              class="input-focus-flow"
              :class="{ 'field-shake': formShakeFields.includes('deviceName') }"
            >
              <el-input v-model="formData.deviceName" placeholder="请输入设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item
              label="设备编码"
              required
              class="input-focus-flow"
              :class="{ 'field-shake': formShakeFields.includes('deviceCode') }"
            >
              <el-input v-model="formData.deviceCode" placeholder="请输入设备唯一编码" />
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 第二排：主类型，子类型 -->
        <el-row :gutter="24">
          <el-col :span="12">
            <FormSelect
              v-model="formData.deviceType"
              label="主类型"
              required
              placeholder="请选择"
              :form-item-class="['input-focus-flow', { 'field-shake': formShakeFields.includes('deviceType') }]"
              @change="handleTypeChange"
            >
              <el-option label="空间智控" value="IOT" />
              <el-option label="监控安防" value="MONITOR" />
              <el-option label="外设接入" value="PERIPHERAL" />
            </FormSelect>
          </el-col>
          <el-col :span="12">
            <FormSelect
              v-model="formData.subType"
              label="子类型"
              placeholder="请先选择主类型"
              :disabled="!formData.deviceType"
            >
              <el-option
                v-for="opt in subTypeOptions"
                :key="opt.value"
                :label="opt.label"
                :value="opt.value"
              />
            </FormSelect>
          </el-col>
        </el-row>
        <!-- 第三排：连接方式（独占一行，选项较多） -->
        <el-row :gutter="24">
          <el-col :span="24">
            <FormSelect
              v-model="formData.connectionType"
              label="连接方式"
              placeholder="请选择连接方式"
            >
              <el-option label="USB" value="USB" />
              <el-option label="WiFi" value="WIFI" />
              <el-option label="蓝牙" value="BT" />
              <el-option label="网络" value="NETWORK" />
              <el-option label="串口" value="Serial" />
              <el-option label="WebSocket" value="WebSocket" />
              <el-option label="HTTP" value="HTTP" />
              <el-option label="MQTT" value="MQTT" />
              <el-option label="ONVIF" value="ONVIF" />
              <el-option label="RTSP" value="RTSP" />
            </FormSelect>
          </el-col>
        </el-row>
        <!-- 第四排：IP地址，端口号 -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="IP地址">
              <el-input v-model="formData.ipAddress" placeholder="请输入IP地址" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="端口号">
              <el-input-number v-model="formData.port" :min="1" :max="65535" placeholder="请输入端口号" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 第五排：序列号 -->
        <el-row :gutter="24">
          <el-col :span="12">
            <el-form-item label="序列号">
              <el-input v-model="formData.serialNo" placeholder="请输入序列号" />
            </el-form-item>
          </el-col>
        </el-row>
        <!-- 第六排：配置参数 -->
        <el-row :gutter="24">
          <el-col :span="24">
            <el-form-item label="配置参数">
              <el-input
                v-model="formData.configJson"
                type="textarea"
                :rows="4"
                placeholder="更多配置信息"
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': isDirty }" @click="handleSubmit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, onMounted, onUnmounted, nextTick } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Plus, VideoCamera, Unlock,
  RefreshRight, FullScreen, Crop,
  Minus, ArrowUp, ArrowDown, ArrowLeft, ArrowRight, ZoomIn, ZoomOut,
  CaretTop, CaretBottom, VideoPlay, VideoPause
} from '@element-plus/icons-vue'
import type { FormInstance } from 'element-plus'
import {
  getDevicePage, saveDevice, updateDevice, deleteDevice, updateDeviceStatus, testDeviceConnection,
  type DeviceRecord, type DeviceSaveParams
} from '@/api/device'
import { getDictItems } from '@/api/dict'
import DataTable from '@/components/DataTable.vue'
import FormSelect from '@/components/FormSelect.vue'
import type { DictItem } from '@/api/dict'

// ==================== 分类与状态 ====================
const activeCategory = ref('ALL')


// ==================== 列表数据 ====================
const deviceList = ref<DeviceRecord[]>([])
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)
const searchKeyword = ref('')
const selectedDevice = ref<DeviceRecord | null>(null)

async function loadDeviceList(newPage?: number) {
  if (newPage) pageNum.value = newPage
  try {
    const res: any = await getDevicePage({
      deviceName: searchKeyword.value || undefined,
      deviceType: activeCategory.value === 'ALL' ? undefined : activeCategory.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })
    deviceList.value = res.records || []
    total.value = Number(res.total) || 0
  } catch (e) {
    console.warn('加载设备列表失败', e)
  }
}

watch([activeCategory, searchKeyword], () => {
  pageNum.value = 1
  loadDeviceList()
}, { immediate: true })

// ==================== 字典数据 ====================
const dictSubTypes = ref<DictItem[]>([])

async function loadDictSubTypes() {
  try {
    const items = await getDictItems('device_sub_type') as unknown as DictItem[]
    dictSubTypes.value = items
  } catch (e) { /* ignore */ }
}

// ==================== 时间格式化 ====================
function formatTime(time?: string) {
  if (!time) return '-'
  const d = new Date(time)
  if (isNaN(d.getTime())) return time
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

// ==================== 字典映射 ====================
function getTypeLabel(type: string) {
  const map: Record<string, string> = { IOT: '空间智控', MONITOR: '监控安防', PERIPHERAL: '外设接入' }
  return map[type] || type
}
function getTypeTagType(type: string) {
  const map: Record<string, any> = { IOT: 'success', MONITOR: 'warning', PERIPHERAL: 'info' }
  return map[type] || ''
}
function getSubTypeLabel(sub: string) {
  const item = dictSubTypes.value.find(i => i.itemCode === sub)
  if (item) return item.itemName
  return sub
}
function getStatusLabel(status: number) {
  const map = ['离线', '在线', '异常']
  return map[status] || '未知'
}
function getStatusType(status: number) {
  const map: Record<number, any> = { 0: 'info', 1: 'success', 2: 'danger' }
  return map[status] || 'info'
}
function getIoTIcon(subType: string) {
  const map: Record<string, string> = { LIGHT: 'Lightning', FRESH_AC: 'WindPower', SMART_DOOR: 'Lock', SENSOR: 'ScaleToOriginal' }
  return map[subType] || 'Cpu'
}
function getPeriphIcon(subType: string) {
  const map: Record<string, string> = { SCANNER: 'FullScreen', PRINTER: 'Printer', SPEAKER: 'Microphone', CARD_READER: 'CreditCard', AIO: 'Monitor', CASHIER: 'Wallet', TICKET_PRINTER: 'Printer', ATTENDANCE: 'User' }
  return map[subType] || 'Cpu'
}

// ==================== 空间智控按类型分组（四排竖向）====================
const iotGroups = computed(() => {
  const groups: { subType: string; label: string; icon: string; devices: DeviceRecord[] }[] = []
  const iotDevices = deviceList.value.filter(d => d.deviceType === 'IOT')
  const typeMap: Record<string, { label: string; icon: string }> = {
    LIGHT: { label: '照明', icon: 'Lightning' },
    FRESH_AC: { label: '新风空调', icon: 'WindPower' },
    SMART_DOOR: { label: '智能门窗', icon: 'Lock' },
    SENSOR: { label: '传感器', icon: 'ScaleToOriginal' }
  }
  Object.entries(typeMap).forEach(([subType, cfg]) => {
    const devices = iotDevices.filter(d => d.subType === subType)
    groups.push({ subType, label: cfg.label, icon: cfg.icon, devices })
  })
  return groups
})

// ==================== 监控安防 ====================
const monitorDevices = computed(() => deviceList.value.filter(d => d.deviceType === 'MONITOR'))

const monitorDate = ref('')
const monitorCalendarDate = ref(new Date())
const monitorTimeline = ref(0)
const monitorTimelineMax = ref(0)
const currentLiveTime = ref('')
const timelinePlaying = ref(true)

const selectedMonitorDate = computed(() => {
  const d = monitorCalendarDate.value
  const pad = (n: number) => String(n).padStart(2, '0')
  return ` (${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())})`
})

function updateLiveTime() {
  const now = new Date()
  const pad = (n: number) => String(n).padStart(2, '0')
  currentLiveTime.value = `${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
  // 时间轴：从 0点0分0秒 到当前时间的秒数
  const startOfDay = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  monitorTimelineMax.value = Math.floor((now.getTime() - startOfDay.getTime()) / 1000)
  // 仅在播放状态下自动更新时间轴，拖动后暂停不会回弹
  if (timelinePlaying.value) {
    monitorTimeline.value = monitorTimelineMax.value
  }
}

function toggleTimelinePlay() {
  timelinePlaying.value = !timelinePlaying.value
}

let liveTimeTimer: ReturnType<typeof setInterval> | null = null

function isFutureDate(dayStr: string): boolean {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  const d = new Date(dayStr)
  d.setHours(0, 0, 0, 0)
  return d.getTime() > today.getTime()
}

function handleCalendarPick(dayStr: string) {
  if (isFutureDate(dayStr)) return
  monitorCalendarDate.value = new Date(dayStr)
  monitorDate.value = dayStr
}

// ==================== 外设接入按类型分组（支持排序）====================
const peripheralGroupOrder = ref<string[]>(['PRINTER', 'SPEAKER', 'AIO', 'CARD_READER', 'SCANNER', 'CASHIER', 'TICKET_PRINTER', 'ATTENDANCE'])

const peripheralGroups = computed(() => {
  const groups: { subType: string; label: string; icon: string; devices: DeviceRecord[] }[] = []
  const periDevices = deviceList.value.filter(d => d.deviceType === 'PERIPHERAL')
  const typeMap: Record<string, { label: string; icon: string }> = {
    PRINTER: { label: '打印机', icon: 'Printer' },
    SPEAKER: { label: '语音播报', icon: 'Microphone' },
    AIO: { label: '一体机', icon: 'Monitor' },
    CARD_READER: { label: '读卡器', icon: 'CreditCard' },
    SCANNER: { label: '扫码枪', icon: 'FullScreen' },
    CASHIER: { label: '收银机', icon: 'Wallet' },
    TICKET_PRINTER: { label: '小票机', icon: 'Printer' },
    ATTENDANCE: { label: '考勤机', icon: 'User' }
  }
  Object.entries(typeMap).forEach(([subType, cfg]) => {
    const devices = periDevices.filter(d => d.subType === subType)
    if (devices.length > 0) {
      groups.push({ subType, label: cfg.label, icon: cfg.icon, devices })
    }
  })
  // 按用户自定义顺序排列
  const ordered = peripheralGroupOrder.value
    .map(subType => groups.find(g => g.subType === subType))
    .filter(Boolean) as typeof groups
  const rest = groups.filter(g => !peripheralGroupOrder.value.includes(g.subType))
  return [...ordered, ...rest]
})

function movePeripheralGroupUp(index: number) {
  const arr = peripheralGroups.value.map(g => g.subType)
  if (index <= 0) return
  const temp = arr[index]
  arr[index] = arr[index - 1]
  arr[index - 1] = temp
  peripheralGroupOrder.value = arr
}

function movePeripheralGroupDown(index: number) {
  const arr = peripheralGroups.value.map(g => g.subType)
  if (index >= arr.length - 1) return
  const temp = arr[index]
  arr[index] = arr[index + 1]
  arr[index + 1] = temp
  peripheralGroupOrder.value = arr
}

// ==================== 外设接入分组展开/折叠 ====================
const expandedGroups = ref<Record<string, boolean>>({})

function toggleGroup(subType: string) {
  expandedGroups.value[subType] = !isExpanded(subType)
}

function isExpanded(subType: string) {
  return expandedGroups.value[subType] !== false
}

// ==================== 级联字典（从数据库加载）====================
const subTypeOptions = ref<{ label: string; value: string }[]>([])

function handleTypeChange(type: string) {
  formData.subType = ''
  subTypeOptions.value = dictSubTypes.value
    .filter(item => {
      try {
        const val = JSON.parse(item.itemValue || '{}')
        return val.group === type
      } catch { return false }
    })
    .map(item => ({ label: item.itemName, value: item.itemCode }))
}

// ==================== 表单与弹窗 ====================
const dialogVisible = ref(false)
const isEdit = ref(false)
const isDirty = ref(false)
const formShakeFields = ref<string[]>([])
const formRef = ref<FormInstance>()
const formData = reactive<DeviceSaveParams>({
  deviceName: '', deviceCode: '', deviceType: '', subType: '',
  connectionType: '', ipAddress: '', port: undefined, serialNo: '', configJson: ''
})

let dirtyEnabled = false
watch(formData, () => {
  if (dirtyEnabled) isDirty.value = true
}, { deep: true })

function handleAdd() {
  isEdit.value = false
  isDirty.value = false
  dirtyEnabled = false
  formShakeFields.value = []
  subTypeOptions.value = []
  Object.assign(formData, {
    id: undefined, deviceName: '', deviceCode: '', deviceType: '', subType: '',
    connectionType: '', ipAddress: '', port: undefined, serialNo: '', configJson: ''
  })
  dialogVisible.value = true
  nextTick(() => { dirtyEnabled = true })
}

function handleEdit(row: DeviceRecord) {
  isEdit.value = true
  isDirty.value = false
  dirtyEnabled = false
  formShakeFields.value = []
  handleTypeChange(row.deviceType)
  Object.assign(formData, {
    id: row.id, deviceName: row.deviceName, deviceCode: row.deviceCode,
    deviceType: row.deviceType, subType: row.subType, connectionType: row.connectionType,
    ipAddress: row.ipAddress, port: row.port, serialNo: row.serialNo,
    configJson: row.configJson
  })
  dialogVisible.value = true
  nextTick(() => { dirtyEnabled = true })
}

async function handleSubmit() {
  formShakeFields.value = []
  const errors: string[] = []
  if (!formData.deviceName?.trim()) errors.push('deviceName')
  if (!formData.deviceCode?.trim()) errors.push('deviceCode')
  if (!formData.deviceType) errors.push('deviceType')
  if (errors.length > 0) {
    formShakeFields.value = errors
    setTimeout(() => formShakeFields.value = [], 400)
    return
  }
  try {
    if (isEdit.value) {
      await updateDevice(formData)
      ElMessage.success('保存成功')
    } else {
      await saveDevice(formData)
      ElMessage.success('新增成功')
    }
    isDirty.value = false
    dialogVisible.value = false
    loadDeviceList()
  } catch (e) { /* ignore: 拦截器已提示 */ }
}

function handleDelete(row: DeviceRecord) {
  ElMessageBox.confirm('确认删除该设备吗', '提示', { confirmButtonText: '删除', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      await deleteDevice(row.id)
      ElMessage.success('删除成功')
      loadDeviceList()
    })
    .catch(() => {})
}

async function toggleStatus(row: DeviceRecord) {
  const newStatus = row.status === 1 ? 0 : 1
  await updateDeviceStatus(row.id, newStatus)
  ElMessage.success(newStatus === 1 ? '设备已上线' : '设备已下线')
  loadDeviceList()
}

async function handleTestConnection(row: DeviceRecord) {
  try {
    const res: any = await testDeviceConnection(row.id)
    if (res.success) {
      ElMessage.success(`${row.deviceName}: ${res.message}`)
    } else {
      ElMessage.warning(`${row.deviceName}: ${res.message}`)
    }
  } catch (e) {
    ElMessage.error('测试连接失败')
  }
}

function handleConfig(row: DeviceRecord) {
  handleEdit(row)
}
function handleDisconnect(row: DeviceRecord) {
  ElMessageBox.confirm(`确认断开 ${row.deviceName} 吗`, '提示', { confirmButtonText: '断开', cancelButtonText: '取消', type: 'warning' })
    .then(async () => {
      await updateDeviceStatus(row.id, 0)
      ElMessage.success('已断开连接')
      loadDeviceList()
    })
    .catch(() => {})
}

// ==================== 监控安防：默认选中第一个 ====================
watch(() => monitorDevices.value, (list) => {
  if (activeCategory.value === 'MONITOR' && list.length > 0 && !selectedDevice.value) {
    selectedDevice.value = list[0]
  }
}, { immediate: true })

watch(activeCategory, () => {
  selectedDevice.value = null
  if (activeCategory.value === 'MONITOR') {
    monitorDate.value = ''
    monitorCalendarDate.value = new Date()
    timelinePlaying.value = true
    updateLiveTime()
    if (liveTimeTimer) clearInterval(liveTimeTimer)
    liveTimeTimer = setInterval(updateLiveTime, 1000)
  } else {
    if (liveTimeTimer) { clearInterval(liveTimeTimer); liveTimeTimer = null }
  }
})

onMounted(() => {
  loadDictSubTypes()
})

onUnmounted(() => {
  if (liveTimeTimer) clearInterval(liveTimeTimer)
})
</script>

<style scoped lang="scss">
.device-center {
  display: flex;
  flex-direction: column;
  gap: 16px;
  height: 100%;
}

.device-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--toolbar-padding);
  border-radius: var(--radius-card);
}

.device-tabs {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-height: 0;

  :deep(.el-tabs__header) {
    margin: 0 0 12px 0;
    background: transparent;
    border: none;
  }

  :deep(.el-tabs__nav-wrap)::after {
    height: 1px;
    background-color: var(--border-color);
  }

  :deep(.el-tabs__item) {
    color: var(--text-secondary);
    font-weight: 500;
    font-size: 14px;
    padding: 0 20px;
    height: 40px;
    line-height: 40px;
    transition: color 0.2s ease;

    &.is-active {
      color: var(--color-primary);
      font-weight: 600;
    }

    &:hover {
      color: var(--text-primary);
    }
  }

  :deep(.el-tabs__active-bar) {
    background-color: var(--color-primary);
    height: 2px;
    border-radius: 1px;
  }

  :deep(.el-tabs__content) {
    flex: 1;
    min-height: 0;
    overflow: visible;
    padding: 0;
    background: transparent;
    border: none;
  }

  :deep(.el-tab-pane) {
    height: 100%;
    min-height: 0;
  }
}

.all-tab-content {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  gap: 16px;
}

// 设备侧边栏（监控三布局复用）
.device-sidebar {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
  padding: 12px;
  overflow-y: auto;
}

.sidebar-header {
  font-size: 14px;
  font-weight: 600;
  color: var(--text-primary);
  padding-bottom: 10px;
  margin-bottom: 10px;
  border-bottom: 1px solid var(--border-color);
}

.device-card {
  padding: 12px;
  border-radius: var(--radius-base);
  border: 1px solid var(--border-color);
  margin-bottom: 10px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    border-color: var(--color-primary);
    background: oklch(from var(--color-primary) l c h / 0.06);
  }

  &.active {
    border-color: var(--color-primary);
    background: oklch(from var(--color-primary) l c h / 0.1);
    box-shadow: inset 3px 0 0 var(--color-primary);
  }
}

.card-top {
  display: flex;
  align-items: center;
  gap: 8px;
}

.card-title {
  flex: 1;
  font-weight: 500;
  color: var(--text-primary);
  font-size: 13px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;

  &.s-1 { background: var(--color-success); }
  &.s-0 { background: var(--text-placeholder); }
  &.s-2 { background: var(--color-danger); }
}

.card-meta {
  font-size: 12px;
  color: var(--text-secondary);
  margin-top: 6px;
}

.canvas-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding-bottom: 12px;
  margin-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
  font-weight: 600;
  color: var(--text-primary);
}

.canvas-actions {
  display: flex;
  gap: 8px;
}

.screen-canvas {
  flex: 1;
  position: relative;
  border-radius: var(--radius-card);
  background: var(--bg-page);
  overflow: hidden;
  display: flex;
  align-items: center;
  justify-content: center;

  .monitor-placeholder {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    gap: 10px;
    color: var(--text-secondary);

    p { margin: 0; }
    .sub { font-size: 12px; color: var(--text-placeholder); }
  }
}

.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  color: var(--text-placeholder);
}

.control-panel {
  padding: 16px;
  border-radius: var(--radius-card);
}

.panel-title {
  font-weight: 600;
  color: var(--text-primary);
  padding-bottom: 12px;
  margin-bottom: 12px;
  border-bottom: 1px solid var(--border-color);
}

.panel-empty {
  color: var(--text-placeholder);
  text-align: center;
  padding: 40px 0;
}

// 空间智控 1行4列布局
.iot-layout-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
  overflow: hidden;
}

.iot-horizontal-layout {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  grid-template-rows: minmax(0, 1fr);
  gap: 16px;
  min-height: 0;
  overflow: hidden;
}

.iot-column {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
  padding: 14px;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;
}

.iot-column-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid var(--border-color);

  .iot-column-title {
    display: flex;
    align-items: center;
    gap: 10px;
    font-size: 15px;
    font-weight: 600;
    color: var(--text-primary);
  }
}

.iot-column-body {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 0;
}

.iot-card {
  padding: 16px;
  border-radius: var(--radius-card);
  flex-shrink: 0;
}

.iot-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 14px;
}

.iot-name {
  flex: 1;
  font-weight: 600;
  color: var(--text-primary);
}

.iot-control {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.sensor-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  color: var(--text-regular);
  font-size: 14px;
}

.ac-temp {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;

  .temp-display {
    font-size: 28px;
    font-weight: 700;
    color: var(--text-primary);
  }
}

.iot-placeholder {
  color: var(--text-placeholder);
  text-align: center;
  padding: 20px 0;
}

.iot-empty {
  color: var(--text-placeholder);
  font-size: 13px;
  padding: 12px 0;
}

// 监控安防四布局：左列表(收窄) / 中画面+内嵌时间轴 / 右日历+云台
.monitor-layout-v4 {
  flex: 1;
  display: grid;
  grid-template-columns: 200px 1fr 260px;
  gap: 16px;
  height: 100%;
  min-height: 0;
}

.monitor-sidebar.narrow {
  .device-card {
    padding: 10px;
  }
  .card-title {
    font-size: 12px;
  }
}

.monitor-center-v4 {
  display: flex;
  flex-direction: column;
  min-height: 0;
}

.monitor-canvas-area {
  flex: 1;
  background: var(--bg-card);
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;

  .canvas-inner {
    flex: 1;
    display: flex;
    flex-direction: column;
    padding: 16px;
    position: relative;
  }
}

.monitor-timeline-overlay {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  background: oklch(from var(--bg-card) l c h / 0.92);
  backdrop-filter: blur(6px);
  border-top: 1px solid var(--border-color);
  padding: 8px 16px;
  display: flex;
  align-items: center;
  gap: 12px;

  .live-time {
    font-size: 13px;
    font-weight: 600;
    color: var(--color-primary);
    white-space: nowrap;
    font-variant-numeric: tabular-nums;
  }
}

.toolbar-date {
  margin-left: 8px;
  font-size: 12px;
  color: var(--text-secondary);
  font-weight: 400;
}

.monitor-right-panel-v4 {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
  padding: 12px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: hidden;
  min-height: 0;
}

.history-calendar-area {
  flex: 3;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  min-height: 0;

  .panel-title {
    font-size: 13px;
    font-weight: 600;
    color: var(--text-primary);
    padding-bottom: 8px;
    margin-bottom: 8px;
    border-bottom: 1px solid var(--border-color);
  }

  .compact-calendar {
    flex: 1;
    overflow: hidden;

    :deep(.el-calendar__header) {
      padding: 6px 0;
      justify-content: center;
      border-bottom: none;
    }
    :deep(.el-calendar__button-group) {
      display: none;
    }
    :deep(.el-calendar__body) {
      padding: 4px 0 8px;
    }
    :deep(.el-calendar-table) {
      font-size: 12px;
    }
    :deep(.el-calendar-table td) {
      padding: 2px;
      height: 28px;
      border: none;
    }
    :deep(.el-calendar-day) {
      height: 100%;
      display: flex;
      align-items: center;
      justify-content: center;
      border-radius: 4px;
    }
    :deep(.el-calendar-day:hover) {
      background: oklch(from var(--color-primary) l c h / 0.1);
    }
    :deep(.is-selected .el-calendar-day) {
      background: var(--color-primary);
      color: #fff;
    }
  }

  .calendar-month {
    font-size: 13px;
    font-weight: 600;
    color: var(--text-primary);
  }

  .calendar-cell {
    width: 100%;
    height: 100%;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 4px;
    font-size: 12px;
    cursor: pointer;

    &.is-today {
      background: var(--color-primary);
      color: #fff;
      font-weight: 600;
    }

    &.is-future {
      color: var(--text-placeholder);
      cursor: not-allowed;
      pointer-events: none;
    }
  }
}

.ptz-panel-v4 {
  flex: 2;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding-top: 10px;
  border-top: 1px solid var(--border-color);
  min-height: 0;
}

.ptz-pad {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;

  .ptz-mid {
    display: flex;
    align-items: center;
    gap: 6px;
  }
}

.ptz-zoom {
  display: flex;
  gap: 8px;
}

// 外设接入分类布局
.peripheral-category-layout {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 20px;
  height: 100%;
  overflow-y: auto;
  padding-right: 4px;
  min-height: 0;
}

.peripheral-section {
  background: var(--bg-card);
  border-radius: var(--radius-card);
  border: 1px solid var(--border-color);
  padding: 16px;

  .section-title {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin-bottom: 12px;
    padding-bottom: 8px;
    border-bottom: 1px solid var(--border-color);
    position: sticky;
    top: 0;
    background: var(--bg-card);
    z-index: 2;
    cursor: pointer;
    user-select: none;

    .section-title-left {
      display: flex;
      align-items: center;
      gap: 10px;
      font-size: 15px;
      font-weight: 600;
      color: var(--text-primary);
    }

    .section-sort-actions {
      display: flex;
      align-items: center;
      gap: 4px;
    }

    .expand-icon {
      transition: transform 0.2s ease;
      color: var(--text-secondary);

      &.collapsed {
        transform: rotate(-90deg);
      }
    }
  }

  .peripheral-grid {
    display: grid;
    grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
    gap: 16px;
  }

  .peripheral-empty {
    color: var(--text-placeholder);
    font-size: 13px;
    padding: 24px 0;
    text-align: center;
  }
}

.peripheral-card {
  padding: 16px;
  border-radius: var(--radius-card);
  display: flex;
  flex-direction: column;
  gap: 12px;
  transition: all 0.25s ease;
  border: 1px solid transparent;

  &:hover {
    border-color: var(--color-primary);
    box-shadow: 0 4px 16px oklch(from var(--color-primary) l c h / 0.12);
    transform: translateY(-2px);
  }
}

.peripheral-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.peripheral-name {
  flex: 1;
  font-weight: 600;
  color: var(--text-primary);
  font-size: 14px;
}

.peripheral-info {
  display: flex;
  flex-direction: column;
  gap: 6px;
  font-size: 13px;
  color: var(--text-regular);

  .info-row {
    display: flex;
    justify-content: space-between;
  }

  .info-label {
    color: var(--text-secondary);
  }
}

.peripheral-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
  margin-top: 4px;
}

// 弹窗样式
:deep(.device-dialog) {
  .el-dialog__body {
    padding: 16px 24px 8px;
  }
  .el-form-item {
    margin-bottom: 14px;
  }
  .el-form-item__label {
    font-size: 13px;
    padding-right: 8px;
  }
  .el-dialog__footer {
    padding: 12px 24px 20px;
  }
}
</style>
