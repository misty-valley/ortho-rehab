<template>
  <div>
    <el-row :gutter="16">
      <el-col :span="6" v-for="c in cards" :key="c.label">
        <el-card class="stat-card" shadow="never">
          <div class="stat-value" :style="{ color: c.color }">{{ c.value }}</div>
          <div class="stat-label">{{ c.label }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>近 14 天平均疼痛评分（VAS）趋势</span></template>
          <div ref="vasChartRef" class="chart"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header><span>近 14 天训练打卡量</span></template>
          <div ref="countChartRef" class="chart"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-card class="page-card" shadow="never">
      <template #header><span>预警列表</span></template>
      <el-table :data="warnings" stripe>
        <el-table-column prop="patientName" label="患者" width="110" />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">{{ row.type === 'pain' ? '疼痛预警' : row.type }}</template>
        </el-table-column>
        <el-table-column prop="detail" label="详情" />
        <el-table-column prop="level" label="级别" width="100">
          <template #default="{ row }">
            <el-tag :type="row.level === 'danger' ? 'danger' : 'warning'">
              {{ row.level === 'danger' ? '高危' : '警示' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.handled ? 'info' : 'danger'">{{ row.handled ? '已处理' : '未处理' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button v-if="!row.handled" size="small" type="primary" @click="onHandle(row)">处理</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import * as echarts from 'echarts/core'
import { LineChart, BarChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import { CanvasRenderer } from 'echarts/renderers'
import { getStatsOverview, getStatsTrend, getWarnings, handleWarning, failMsg } from '../api'

echarts.use([LineChart, BarChart, GridComponent, TooltipComponent, LegendComponent, CanvasRenderer])

const overview = ref({})
const warnings = ref([])
const vasChartRef = ref(null)
const countChartRef = ref(null)

const cards = computed(() => {
  const o = overview.value
  return [
    { label: '患者总数', value: o.patientCount ?? '-', color: '#409eff' },
    { label: '康复计划', value: o.planCount ?? '-', color: '#67c23a' },
    { label: '今日打卡', value: o.todayRecordCount ?? '-', color: '#e6a23c' },
    { label: '累计打卡', value: o.totalRecordCount ?? '-', color: '#909399' },
    { label: '未处理预警', value: o.unhandledWarningCount ?? '-', color: '#f56c6c' },
    { label: '待回复留言', value: o.pendingMessageCount ?? '-', color: '#e6a23c' },
  ]
})

async function loadOverview() {
  try {
    const r = await getStatsOverview()
    overview.value = r.data
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function loadWarnings() {
  try {
    const r = await getWarnings({ page: 1, size: 20 })
    warnings.value = r.data.records
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function onHandle(row) {
  try {
    await handleWarning(row.id)
    ElMessage.success('已标记处理')
    await Promise.all([loadWarnings(), loadOverview()])
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function loadCharts() {
  try {
    const r = await getStatsTrend(14)
    const list = r.data
    const dates = list.map((t) => t.date)
    const vas = list.map((t) => Number(t.avgVas).toFixed(1))
    const counts = list.map((t) => t.cnt)
    const angles = list.map((t) => Number(t.avgAngle).toFixed(1))

    const vasChart = echarts.init(vasChartRef.value)
    vasChart.setOption({
      tooltip: { trigger: 'axis' },
      legend: { data: ['平均 VAS', '平均活动角度'] },
      grid: { left: 40, right: 40, top: 40, bottom: 30 },
      xAxis: { type: 'category', data: dates },
      yAxis: [
        { type: 'value', name: 'VAS', max: 10 },
        { type: 'value', name: '角度°', max: 360 },
      ],
      series: [
        { name: '平均 VAS', type: 'line', data: vas, smooth: true, areaStyle: { opacity: 0.15 }, itemStyle: { color: '#f56c6c' } },
        { name: '平均活动角度', type: 'line', yAxisIndex: 1, data: angles, smooth: true, itemStyle: { color: '#409eff' } },
      ],
    })

    const countChart = echarts.init(countChartRef.value)
    countChart.setOption({
      tooltip: { trigger: 'axis' },
      grid: { left: 40, right: 20, top: 30, bottom: 30 },
      xAxis: { type: 'category', data: dates },
      yAxis: { type: 'value', name: '打卡次数', minInterval: 1 },
      series: [{ name: '打卡次数', type: 'bar', data: counts, itemStyle: { color: '#67c23a' }, barMaxWidth: 24 }],
    })

    window.addEventListener('resize', () => {
      vasChart.resize()
      countChart.resize()
    })
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

onMounted(() => {
  loadOverview()
  loadWarnings()
  loadCharts()
})
</script>

<style scoped>
.stat-card {
  text-align: center;
  margin-bottom: 16px;
}
.stat-value {
  font-size: 30px;
  font-weight: 700;
}
.stat-label {
  color: #909399;
  margin-top: 6px;
  font-size: 13px;
}
.chart {
  height: 320px;
}
</style>
