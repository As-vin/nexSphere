<template>
  <div class="data-table-wrapper glass-card">
    <el-table
      :data="data"
      :row-key="rowKey"
      v-loading="loading"
      :highlight-current-row="false"
      height="100%"
      style="width: 100%"
      class="table-spotlight"
    >
      <slot />
    </el-table>
    <div class="data-table-pagination">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="currentPageSize"
        :total="total"
        :page-sizes="pageSizes"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = withDefaults(defineProps<{
  data: any[]
  loading?: boolean
  pageNum: number
  pageSize: number
  total: number
  pageSizes?: number[]
  rowKey?: string
}>(), {
  loading: false,
  pageSizes: () => [10, 20, 50, 100],
  rowKey: 'id'
})

const emit = defineEmits<{
  'update:pageNum': [val: number]
  'update:pageSize': [val: number]
  change: []
}>()

const currentPage = computed({
  get: () => props.pageNum,
  set: (val: number) => {
    emit('update:pageNum', val)
  }
})

const currentPageSize = computed({
  get: () => props.pageSize,
  set: (val: number) => {
    emit('update:pageSize', val)
  }
})

function handleSizeChange(val: number) {
  emit('update:pageSize', val)
  emit('change')
}

function handlePageChange(val: number) {
  emit('update:pageNum', val)
  emit('change')
}
</script>

<style scoped lang="scss">
.data-table-wrapper {
  flex: 1;
  padding: var(--list-area-padding);
  display: flex;
  flex-direction: column;
  min-height: 0;
  overflow: hidden;

  .el-table {
    flex: 1;
    min-height: 0;
  }
}

.data-table-pagination {
  margin-top: 16px;
  display: flex;
  justify-content: flex-end;
}
</style>
