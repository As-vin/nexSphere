<template>
  <div class="member-list fade-in">
    <!-- 顶部工具栏：搜索 + 新增按钮 -->
    <div class="search-bar glass-card">
      <div class="search-row">
        <el-input
          v-model="searchForm.keyword"
          placeholder="请输入姓名或手机号"
          clearable
          style="width: 220px"
        />
        <el-select
          v-model="searchForm.level"
          placeholder="请选择会员等级"
          clearable
          style="width: 160px"
        >
          <el-option
            v-for="item in levelOptions"
            :key="item.itemCode"
            :label="item.itemName"
            :value="Number(item.itemCode)"
          />
        </el-select>
        <el-select
          v-model="searchForm.status"
          placeholder="请选择会员状态"
          clearable
          style="width: 160px"
        >
          <el-option label="在用" :value="1" />
          <el-option label="注销" :value="0" />
        </el-select>
        <el-button @click="handleReset">重置</el-button>
        <div class="spacer" />
        <el-button type="primary" :icon="Plus" @click="handleAdd">新增会员</el-button>
      </div>
    </div>

    <!-- 数据表格 -->
    <DataTable
      v-model:page-num="pagination.pageNum"
      v-model:page-size="pagination.pageSize"
      :total="pagination.total"
      :data="tableData"
      :loading="loading"
      :key="tableKey"
      @change="loadData()"
    >
      <el-table-column type="index" min-width="50" />
      <el-table-column prop="memberNo" label="会员编号" min-width="120" show-overflow-tooltip />
      <el-table-column prop="name" label="姓名" min-width="80" show-overflow-tooltip />
      <el-table-column prop="phone" label="手机号" min-width="100" show-overflow-tooltip>
        <template #default="{ row }">
          {{ maskPhone(row.phone) }}
        </template>
      </el-table-column>
      <el-table-column prop="balance" label="余额" min-width="100" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="amount-text" :style="{ color: getBalanceColor(row.balance) }">
            ¥{{ formatAmount(row.balance) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column prop="points" label="积分" min-width="80" show-overflow-tooltip />
      <el-table-column prop="level" label="等级" min-width="100" show-overflow-tooltip>
        <template #default="{ row }">
          <el-tag
            size="small"
            class="member-level-tag"
            :style="{
              ...getLevelTagStyle(getLevelGradient(row.level)),
              fontWeight: 600
            }"
          >
            {{ getLevelLabel(row.level) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" min-width="80" show-overflow-tooltip>
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'" :style="getStatusTagStyle(row.status)">
            {{ row.status === 1 ? '在用' : '注销' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" min-width="260" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="handleDetail(row)">详情</el-button>
          <el-button link type="primary" @click="handleRecharge(row)">充值</el-button>
          <el-button link type="warning" @click="handleConsume(row)">扣费</el-button>
          <el-button link @click="handleEdit(row)">编辑</el-button>
          <el-button v-if="showDeleteButton" link type="danger" @click="handleDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </DataTable>

    <!-- 充值弹窗 -->
    <el-dialog v-model="rechargeVisible" title="会员充值" draggable close-on-click-modal destroy-on-close>
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="会员">
          <span>{{ currentMember?.name }} ({{ maskPhone(currentMember?.phone) }})</span>
        </el-form-item>
        <el-form-item label="当前余额">
          <span class="amount-text" :style="{ color: getBalanceColor(currentMember?.balance || 0) }">¥{{ formatAmount(currentMember?.balance) }}</span>
        </el-form-item>
        <el-form-item label="充值金额" :class="{ 'field-shake': rechargeFormShakeFields.includes('amount') }">
          <el-input-number v-model="rechargeForm.amount" :min="0.01" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="赠送金额">
          <el-input-number v-model="rechargeForm.giftAmount" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <FormSelect v-model="rechargeForm.payType" label="支付方式">
          <el-option label="微信支付" value="WECHAT" />
          <el-option label="支付宝" value="ALIPAY" />
          <el-option label="现金" value="CASH" />
        </FormSelect>
      </el-form>
      <template #footer>
        <el-button @click="rechargeVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': rechargeFormDirty }" @click="confirmRecharge($event)">保存</el-button>
      </template>
    </el-dialog>

    <!-- 扣费弹窗 -->
    <el-dialog v-model="consumeVisible" title="会员扣费" draggable close-on-click-modal destroy-on-close>
      <el-form :model="consumeForm" label-width="80px">
        <el-form-item label="会员">
          <span>{{ currentMember?.name }} ({{ maskPhone(currentMember?.phone) }})</span>
        </el-form-item>
        <el-form-item label="当前余额" :class="{ 'field-shake': consumeFormShakeFields.includes('balance') }">
          <span class="amount-text" :style="{ color: getBalanceColor(currentMember?.balance || 0) }">¥{{ formatAmount(currentMember?.balance) }}</span>
        </el-form-item>
        <el-form-item label="扣费金额">
          <el-input-number v-model="consumeForm.amount" :min="0.01" :precision="2" style="width: 100%" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="consumeVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': consumeFormDirty }" @click="confirmConsume($event)">保存</el-button>
      </template>
    </el-dialog>

    <!-- 新增会员弹窗 -->
    <el-dialog v-model="addVisible" title="新增会员" draggable :close-on-click-modal="false" destroy-on-close>
      <el-form :model="addForm" label-width="80px">
        <el-form-item label="会员编号">
          <el-input v-model="addForm.memberNo" placeholder="自动生成" disabled />
        </el-form-item>
        <el-form-item label="姓名" required class="input-focus-flow" :class="{ 'field-shake': addFormShakeFields.includes('name') }">
          <el-input v-model="addForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" required class="input-focus-flow" :class="{ 'field-shake': addFormShakeFields.includes('phone') }">
          <el-input v-model="addForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="等级">
          <el-tag
            size="small"
            class="member-level-tag"
            :style="{
              ...getLevelTagStyle(getLevelGradient(addForm.level)),
              fontWeight: 600,
              minWidth: '80px',
              justifyContent: 'center'
            }"
          >
            {{ getLevelLabel(addForm.level) }}
          </el-tag>
        </el-form-item>
        <FormSelect v-model="addForm.status" label="状态">
          <el-option label="在用" :value="1" />
          <el-option label="注销" :value="0" />
        </FormSelect>
        <el-form-item label="卡内余额">
          <el-input-number v-model="addForm.balance" :min="0" :precision="2" style="width: 100%" />
        </el-form-item>
        <el-form-item label="积分">
          <el-input v-model="addForm.points" disabled />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': addFormDirty }" :loading="submitting" @click="confirmAdd($event)">保存</el-button>
      </template>
    </el-dialog>

    <!-- 编辑会员弹窗 -->
    <el-dialog v-model="editVisible" title="编辑会员" draggable :close-on-click-modal="false" destroy-on-close>
      <el-form :model="editForm" label-width="80px">
        <el-form-item label="会员编号">
          <span>{{ currentMember?.memberNo }}</span>
        </el-form-item>
        <el-form-item label="姓名" required class="input-focus-flow" :class="{ 'field-shake': editFormShakeFields.includes('name') }">
          <el-input v-model="editForm.name" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" required class="input-focus-flow" :class="{ 'field-shake': editFormShakeFields.includes('phone') }">
          <el-input v-model="editForm.phone" placeholder="请输入手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="等级">
          <el-tag
            size="small"
            class="member-level-tag"
            :style="{
              ...getLevelTagStyle(getLevelGradient(currentMember?.level || 1)),
              fontWeight: 600,
              minWidth: '80px',
              justifyContent: 'center'
            }"
          >
            {{ getLevelLabel(currentMember?.level || 1) }}
          </el-tag>
        </el-form-item>
        <FormSelect v-model="editForm.status" label="状态">
          <el-option label="在用" :value="1" />
          <el-option label="注销" :value="0" />
        </FormSelect>
        <el-form-item label="余额">
          <span class="amount-text" :style="{ color: getBalanceColor(currentMember?.balance || 0) }">¥{{ formatAmount(currentMember?.balance) }}</span>
        </el-form-item>
        <el-form-item label="积分">
          <span>{{ currentMember?.points }}</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible = false">取消</el-button>
        <el-button type="primary" :class="{ 'btn-ripple-active': editFormDirty }" :loading="submitting" @click="confirmEdit($event)">保存</el-button>
      </template>
    </el-dialog>

    <!-- 会员详情弹窗 -->
    <el-dialog v-model="detailVisible" title="会员详情" close-on-click-modal width="60%" top="10vh">
      <div v-if="detailData.member" class="detail-content" @wheel.stop>
        <div class="detail-info">
          <h4>基本信息</h4>
          <el-descriptions :column="3" border>
            <el-descriptions-item label="会员编号">{{ detailData.member.memberNo }}</el-descriptions-item>
            <el-descriptions-item label="姓名">{{ detailData.member.name }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ detailData.member.phone }}</el-descriptions-item>
            <el-descriptions-item label="余额">
              <span :style="{ color: getBalanceColor(detailData.member.balance), fontWeight: 700 }">
                ¥{{ formatAmount(detailData.member.balance) }}
              </span>
            </el-descriptions-item>
            <el-descriptions-item label="积分">{{ detailData.member.points }}</el-descriptions-item>
            <el-descriptions-item label="等级">
              <el-tag
                size="small"
                class="member-level-tag"
                :style="{
                  ...getLevelTagStyle(getLevelGradient(detailData.member.level)),
                  fontWeight: 600
                }"
              >
                {{ getLevelLabel(detailData.member.level) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="累计充值">¥{{ formatAmount(detailData.member.totalRecharge) }}</el-descriptions-item>
            <el-descriptions-item label="累计消费">¥{{ formatAmount(detailData.member.totalConsume) }}</el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="detailData.member.status === 1 ? 'success' : 'info'" size="small">
                {{ detailData.member.status === 1 ? '在用' : '注销' }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <div class="detail-transactions">
          <h4>交易记录</h4>
          <el-table :data="detailData.transactions" size="small" max-height="264">
            <el-table-column label="时间" min-width="160">
              <template #default="{ row }">
                {{ formatDateTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column prop="type" label="类型" min-width="80">
              <template #default="{ row }">
                <el-tag :type="row.type === 1 ? 'success' : 'warning'" size="small">
                  {{ row.type === 1 ? '充值' : '消费' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="amount" label="金额" min-width="100">
              <template #default="{ row }">
                <span :style="{ color: Number(row.amount) > 0 ? 'var(--color-success)' : 'var(--color-danger)', fontWeight: 600 }">
                  {{ Number(row.amount) > 0 ? '+' : '' }}¥{{ formatAmount(Math.abs(Number(row.amount))) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="balanceAfter" label="剩余金额" min-width="100">
              <template #default="{ row }">
                ¥{{ formatAmount(row.balanceAfter) }}
              </template>
            </el-table-column>
            <el-table-column prop="pointsChange" label="积分变化" min-width="90">
              <template #default="{ row }">
                <span v-if="row.pointsChange > 0" style="color: var(--color-success)">+{{ row.pointsChange }}</span>
                <span v-else-if="row.pointsChange < 0" style="color: var(--color-danger)">{{ row.pointsChange }}</span>
                <span v-else>-</span>
              </template>
            </el-table-column>
            <el-table-column prop="payChannel" label="渠道" min-width="90" />
            <el-table-column prop="remark" label="备注" min-width="120" show-overflow-tooltip />
          </el-table>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  getMemberPage, rechargeMember, consumeMember, deleteMember,
  addMember, updateMember, getMemberDetail, generateMemberNo
} from '@/api/member'
import type { RechargeParams, ConsumeParams } from '@/api/member'
import { refreshIdempotentToken } from '@/api/request'
import DataTable from '@/components/DataTable.vue'
import FormSelect from '@/components/FormSelect.vue'
import { getDictItems } from '@/api/dict'
import { getStrategyByKey } from '@/api/strategy'
import type { Member, MemberQueryParams, PageResult, MemberDetail, MemberSaveParams, MemberUpdateParams } from '@/api/member'
import type { DictItem } from '@/api/dict'
import type { StrategyConfig } from '@/api/strategy'
import { getLevelTagStyle } from '@/utils/color'
import { appConfig } from '@/config/app'
import { triggerSuccessParticles, triggerFormShake } from '@/utils/animation'

const loading = ref(false)
const tableData = ref<Member[]>([])
const rechargeVisible = ref(false)
const consumeVisible = ref(false)
const addVisible = ref(false)
const editVisible = ref(false)
const detailVisible = ref(false)
const currentMember = ref<Member | null>(null)
const submitting = ref(false)
const showDeleteButton = ref(false)
const levelOptions = ref<DictItem[]>([])
const levelStrategy = ref<StrategyConfig | null>(null)
const tableKey = ref(0)

const addFormDirty = ref(false)
const editFormDirty = ref(false)
const rechargeFormDirty = ref(false)
const consumeFormDirty = ref(false)

const addFormShakeFields = ref<string[]>([])
const editFormShakeFields = ref<string[]>([])
const rechargeFormShakeFields = ref<string[]>([])
const consumeFormShakeFields = ref<string[]>([])

let addFormInitial = ''
let editFormInitial = ''
let rechargeFormInitial = ''
let consumeFormInitial = ''

// 余额颜色策略
const balanceColorRanges = ref<{ min: number; max: number; color: string }[]>([
  ...appConfig.defaults.balanceColorRanges
])

const searchForm = reactive<MemberQueryParams>({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  level: undefined,
  status: undefined
})

const pagination = reactive({
  pageNum: 1,
  pageSize: 10,
  total: 0
})

const rechargeForm = reactive({
  amount: 100,
  giftAmount: 0,
  payType: 'WECHAT'
})

const consumeForm = reactive({
  amount: 1
})

const addForm = reactive({
  memberNo: '',
  name: '',
  phone: '',
  level: 1,
  status: 1,
  balance: 0,
  points: 0
})
addFormInitial = JSON.stringify(addForm)

const editForm = reactive<MemberUpdateParams>({
  id: '',
  name: '',
  phone: '',
  status: 1
})

const detailData = reactive<MemberDetail>({
  member: {} as Member,
  transactions: []
})

async function loadData(silent = false) {
  if (!silent) loading.value = true
  try {
    const params: MemberQueryParams = {
      name: searchForm.keyword || undefined,
      level: searchForm.level,
      status: searchForm.status,
      pageNum: pagination.pageNum,
      pageSize: pagination.pageSize
    }
    const res = await getMemberPage(params) as unknown as PageResult<Member>
    tableData.value = res.records
    pagination.total = Number(res.total) || 0
  } finally {
    if (!silent) loading.value = false
  }
}

async function loadDictAndStrategy() {
  try {
    // 加载会员等级字典
    const items = await getDictItems('member_level') as unknown as DictItem[]
    levelOptions.value = items

    // 加载会员等级策略（用于根据余额计算等级）
    const levelStr = await getStrategyByKey('member_level_strategy') as unknown as StrategyConfig
    if (levelStr) levelStrategy.value = levelStr

    // 加载删除按钮开关
    const deleteSwitch = await getStrategyByKey('member_delete_switch') as unknown as StrategyConfig
    if (deleteSwitch) {
      try {
        const val = JSON.parse(deleteSwitch.configValue)
        showDeleteButton.value = val.showDeleteButton === true
      } catch (e) { /* ignore */ }
    }

    // 加载余额颜色策略
    const colorStrategy = await getStrategyByKey('balance_color_strategy') as unknown as StrategyConfig
    if (colorStrategy) {
      try {
        const val = JSON.parse(colorStrategy.configValue)
        if (val.ranges) balanceColorRanges.value = val.ranges
      } catch (e) { /* ignore */ }
    }
  } catch (e) {
    // 错误已在拦截器处理
  }
}

function getBalanceColor(balance: number): string {
  for (const range of balanceColorRanges.value) {
    if (balance >= range.min && balance <= range.max) {
      return range.color
    }
  }
  return 'var(--accent-green)'
}

function handleSearch() {
  pagination.pageNum = 1
  loadData()
}

function handleReset() {
  searchForm.keyword = ''
  searchForm.level = undefined
  searchForm.status = undefined
}

watch(
  () => [searchForm.keyword, searchForm.level, searchForm.status],
  () => {
    pagination.pageNum = 1
    loadData()
  },
  { flush: 'post' }
)

function getDefaultLevel(): number {
  if (!levelStrategy.value) return 1
  try {
    const config = JSON.parse(levelStrategy.value.configValue)
    const levels = (config.levels || []).slice().sort((a: any, b: any) => a.minAmount - b.minAmount)
    if (levels.length > 0) return levels[0].code
  } catch { /* ignore */ }
  return 1
}

async function handleAdd() {
  addFormShakeFields.value = []
  addForm.memberNo = ''
  addForm.name = ''
  addForm.phone = ''
  addForm.level = getDefaultLevel()
  addForm.status = 1
  addForm.balance = 0
  addForm.points = 0
  try {
    const no = await generateMemberNo() as unknown as string
    addForm.memberNo = no
  } catch (e) {
    addForm.memberNo = 'HY0001'
  }
  addFormDirty.value = false
  addFormInitial = JSON.stringify(addForm)
  addVisible.value = true
}

function calculateLevelByBalance(balance: number): number {
  if (!levelStrategy.value) return 1
  try {
    const config = JSON.parse(levelStrategy.value.configValue)
    const levels = (config.levels || []).slice().sort((a: any, b: any) => a.minAmount - b.minAmount)
    for (let i = 0; i < levels.length; i++) {
      const currMin = levels[i].minAmount
      const nextMin = levels[i + 1]?.minAmount
      if (i === 0) {
        // 第一档：>=0 且 < nextMin（或如果只有一档则 >=0）
        if (nextMin !== undefined) {
          if (balance >= 0 && balance < nextMin) return levels[i].code
        } else {
          if (balance >= 0) return levels[i].code
        }
      } else if (nextMin !== undefined) {
        // 中间档：>= currMin 且 < nextMin
        if (balance >= currMin && balance < nextMin) return levels[i].code
      } else {
        // 最后一档：>= currMin
        if (balance >= currMin) return levels[i].code
      }
    }
  } catch { /* ignore */ }
  return 1
}

function getLevelGradient(level: number): string {
  // 优先从策略配置读取
  if (levelStrategy.value) {
    try {
      const config = JSON.parse(levelStrategy.value.configValue)
      const item = (config.levels || []).find((l: any) => Number(l.code) === Number(level))
      if (item?.gradient) return item.gradient
    } catch { /* ignore */ }
  }
  // 兜底：从字典项的 itemValue 中解析 gradient
  const dictItem = levelOptions.value.find(i => Number(i.itemCode) === Number(level))
  if (dictItem?.itemValue) {
    try {
      const val = JSON.parse(dictItem.itemValue)
      if (val.gradient) return val.gradient
    } catch { /* ignore */ }
  }
  return ''
}

function formatDateTime(dateStr: string): string {
  if (!dateStr) return '-'
  const d = new Date(dateStr)
  if (isNaN(d.getTime())) return dateStr
  return d.toLocaleString('zh-CN', {
    timeZone: 'Asia/Shanghai',
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
    hour12: false
  }).replace(/\//g, '-')
}

/**
 * 格式化金额，保留2位小数
 */
function formatAmount(value: number | string | undefined): string {
  if (value === undefined || value === null) return '0.00'
  const num = typeof value === 'string' ? parseFloat(value) : value
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

/**
 * 手机号脱敏展示
 * 138****8888
 */
function maskPhone(phone: string | undefined): string {
  if (!phone || phone.length !== 11) return phone || ''
  return phone.slice(0, 3) + '****' + phone.slice(7)
}

watch(() => addForm.balance, (val) => {
  if (val !== undefined && val !== null) {
    addForm.level = calculateLevelByBalance(Number(val))
  }
})

async function confirmAdd(e: MouseEvent) {
  const errors: string[] = []
  if (!addForm.name) {
    errors.push('name')
  }
  if (!addForm.phone) {
    errors.push('phone')
  } else if (!/^1\d{10}$/.test(addForm.phone)) {
    errors.push('phone')
  }
  if (errors.length > 0) {
    addFormShakeFields.value = errors
    setTimeout(() => addFormShakeFields.value = [], 400)
    return
  }
  submitting.value = true
  try {
    const params: MemberSaveParams = {
      memberNo: addForm.memberNo || undefined,
      name: addForm.name,
      phone: addForm.phone,
      balance: addForm.balance,
      status: addForm.status
    }
    await addMember(params)
    triggerSuccessParticles(e)
    ElMessage.success('新增成功')
    addVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

function handleEdit(row: Member) {
  editFormShakeFields.value = []
  currentMember.value = row
  editForm.id = row.id
  editForm.name = row.name
  editForm.phone = row.phone
  editForm.status = row.status
  editFormDirty.value = false
  editFormInitial = JSON.stringify(editForm)
  editVisible.value = true
}

async function confirmEdit(e: MouseEvent) {
  const errors: string[] = []
  if (!editForm.name) {
    errors.push('name')
  }
  if (!editForm.phone) {
    errors.push('phone')
  } else if (!/^1\d{10}$/.test(editForm.phone)) {
    errors.push('phone')
  }
  // 状态改为注销时前端校验余额
  if (editForm.status === 0 && currentMember.value && currentMember.value.balance > 0) {
    errors.push('status')
    ElMessage.warning('该会员余额大于0，不可注销')
  }
  if (errors.length > 0) {
    editFormShakeFields.value = errors
    setTimeout(() => editFormShakeFields.value = [], 400)
    return
  }
  submitting.value = true
  try {
    await updateMember({
      id: editForm.id,
      name: editForm.name,
      phone: editForm.phone,
      status: editForm.status
    })
    triggerSuccessParticles(e)
    ElMessage.success('保存成功')
    editVisible.value = false
    loadData()
  } finally {
    submitting.value = false
  }
}

async function handleDetail(row: Member) {
  try {
    const res = await getMemberDetail(row.id) as unknown as MemberDetail
    detailData.member = res.member
    detailData.transactions = res.transactions
    detailVisible.value = true
  } catch (e) {
    // 错误已在拦截器处理
  }
}

function handleRecharge(row: Member) {
  rechargeFormShakeFields.value = []
  currentMember.value = row
  rechargeForm.amount = 100
  rechargeForm.giftAmount = 0
  rechargeForm.payType = 'WECHAT'
  rechargeFormDirty.value = false
  rechargeFormInitial = JSON.stringify(rechargeForm)
  rechargeVisible.value = true
}

async function confirmRecharge(e: MouseEvent) {
  if (!currentMember.value) return
  const errors: string[] = []
  if (!rechargeForm.amount || rechargeForm.amount <= 0) {
    errors.push('amount')
  }
  if (errors.length > 0) {
    rechargeFormShakeFields.value = errors
    setTimeout(() => rechargeFormShakeFields.value = [], 400)
    return
  }
  try {
    const params: RechargeParams = {
      memberId: currentMember.value.id,
      amount: rechargeForm.amount,
      giftAmount: rechargeForm.giftAmount,
      payType: rechargeForm.payType
    }
    await rechargeMember(params)
    triggerSuccessParticles(e)
    ElMessage.success('充值成功')
    refreshIdempotentToken()
    rechargeVisible.value = false
    loadData()
  } catch (e) {
    // 错误已在拦截器处理
  }
}

function handleConsume(row: Member) {
  consumeFormShakeFields.value = []
  currentMember.value = row
  consumeForm.amount = 1
  consumeFormDirty.value = false
  consumeFormInitial = JSON.stringify(consumeForm)
  consumeVisible.value = true
}

async function confirmConsume(e: MouseEvent) {
  if (!currentMember.value) return
  const errors: string[] = []
  if (!consumeForm.amount || consumeForm.amount <= 0) {
    errors.push('amount')
  }
  if (consumeForm.amount > currentMember.value.balance) {
    errors.push('balance')
    ElMessage.warning('余额不足，请先充值')
  }
  if (errors.length > 0) {
    consumeFormShakeFields.value = errors
    setTimeout(() => consumeFormShakeFields.value = [], 400)
    return
  }
  try {
    const params: ConsumeParams = {
      memberId: currentMember.value.id,
      amount: consumeForm.amount
    }
    await consumeMember(params)
    triggerSuccessParticles(e)
    ElMessage.success('扣费成功')
    refreshIdempotentToken()
    consumeVisible.value = false
    loadData()
  } catch (e) {
    // 错误已在拦截器处理
  }
}

async function handleDelete(row: Member) {
  if (row.balance > 0) {
    ElMessage.warning('该会员余额大于0，不可删除')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确认删除会员 ${row.name}`,
      '二次确认',
      { confirmButtonText: '确认删除', cancelButtonText: '取消', type: 'warning' }
    )
    await deleteMember(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // 取消操作
  }
}

function getLevelLabel(level: number) {
  const item = levelOptions.value.find(i => Number(i.itemCode) === level)
  if (item) return item.itemName
  // 尝试从策略配置读取名称
  if (levelStrategy.value) {
    try {
      const config = JSON.parse(levelStrategy.value.configValue)
      const levelItem = (config.levels || []).find((l: any) => l.code === level)
      if (levelItem) return levelItem.name
    } catch { /* ignore */ }
  }
  return `等级${level}`
}

function getStatusTagStyle(status: number) {
  if (status === 1) {
    return 'color: var(--color-success); border-color: currentColor; background: transparent;'
  }
  return 'color: var(--text-secondary); border-color: currentColor; background: transparent;'
}

onMounted(async () => {
  await loadDictAndStrategy()
  await loadData()
})

watch(levelStrategy, () => {
  tableKey.value++
}, { deep: true })

// 表单 dirty 状态检测 — 视觉系提示（保存按钮水波纹）
watch(() => JSON.stringify(addForm), (val) => {
  addFormDirty.value = val !== addFormInitial
})

watch(() => JSON.stringify(editForm), (val) => {
  editFormDirty.value = val !== editFormInitial
})

watch(() => JSON.stringify(rechargeForm), (val) => {
  rechargeFormDirty.value = val !== rechargeFormInitial
})

watch(() => JSON.stringify(consumeForm), (val) => {
  consumeFormDirty.value = val !== consumeFormInitial
})
</script>

<style scoped lang="scss">
.member-list {
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.search-bar {
  padding: var(--toolbar-padding);
  margin-bottom: var(--toolbar-margin-bottom);
}

.search-row {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;

  .spacer {
    flex: 1;
  }
}

.amount-text {
  font-weight: 700;
  font-size: 15px;
}

// 覆盖 global.scss 中 .el-tag 的 !important 强制透明背景/边框
// 确保会员等级标签的渐变色背景能正常渲染
:deep(.el-tag.member-level-tag) {
  background: unset !important;
  border: unset !important;
}

.detail-content {
  h4 {
    margin: 0 0 12px 0;
    font-size: 15px;
    color: var(--text-primary);
  }
}

.detail-info {
  margin-bottom: 20px;
}

.detail-transactions {
  margin-top: 16px;
}

// 暗黑主题下 el-descriptions border 模式适配
:deep(.el-descriptions) {
  .el-descriptions__body {
    background: var(--bg-card);

    .el-descriptions__label {
      background: var(--bg-secondary);
      color: var(--text-primary);
    }

    .el-descriptions__content {
      color: var(--text-regular);
    }
  }
}
</style>
