<template>
  <div>
    <!-- 患者首页：今日任务 + 快速打卡 + 最近记录 -->
    <template v-if="role === 'patient'">
      <el-card class="page-card" shadow="never">
        <template #header>
          <div class="card-header">
            <span>今日康复任务</span>
            <el-button type="primary" size="small" @click="checkInVisible = true">快速打卡</el-button>
          </div>
        </template>
        <el-empty v-if="plans.length === 0" description="暂无已发布的康复计划，请等待医生下发" />
        <el-table v-else :data="plans" stripe>
          <el-table-column prop="actionName" label="训练动作" />
          <el-table-column prop="stage" label="阶段" width="100" />
          <el-table-column label="组数 × 次数" width="130">
            <template #default="{ row }">{{ row.sets }} 组 × {{ row.reps }} 次</template>
          </el-table-column>
          <el-table-column prop="frequency" label="频次" width="120" />
        </el-table>
      </el-card>

      <el-card class="page-card" shadow="never">
        <template #header><span>最近打卡记录</span></template>
        <el-table :data="records" stripe>
          <el-table-column prop="recordDate" label="日期" width="120" />
          <el-table-column prop="actionName" label="动作" />
          <el-table-column prop="repsDone" label="完成次数" width="100" />
          <el-table-column prop="angle" label="活动角度(°)" width="110" />
          <el-table-column label="VAS 疼痛评分" width="130">
            <template #default="{ row }">
              <el-tag :type="row.vasScore >= 6 ? 'danger' : row.vasScore >= 4 ? 'warning' : 'success'">
                {{ row.vasScore }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" />
        </el-table>
      </el-card>
    </template>

    <!-- 医生首页：看板汇总卡片 -->
    <template v-else-if="role === 'doctor'">
      <el-row :gutter="16">
        <el-col :span="6" v-for="c in cards" :key="c.label">
          <el-card class="stat-card" shadow="never">
            <div class="stat-value" :style="{ color: c.color }">{{ c.value }}</div>
            <div class="stat-label">{{ c.label }}</div>
          </el-card>
        </el-col>
      </el-row>
      <el-card shadow="never">
        <template #header><span>工作台说明</span></template>
        <p>可在「患者管理」为患者建档，「康复计划」制定训练方案，「统计看板」查看疼痛趋势与预警，「留言咨询」回复患者问题。</p>
        <el-button type="primary" @click="$router.push('/dashboard')">前往统计看板</el-button>
        <el-button @click="$router.push('/patients')">患者管理</el-button>
      </el-card>
    </template>

    <!-- 管理员首页 -->
    <template v-else>
      <el-card shadow="never">
        <template #header><span>系统管理</span></template>
        <p>可在「系统管理」页面进行用户管理与操作日志审计。数据库每日 2:00 自动备份至 OSS，请定期检查备份与恢复演练记录。</p>
        <el-button type="primary" @click="$router.push('/users')">进入系统管理</el-button>
      </el-card>
    </template>

    <!-- 快速打卡弹窗（患者） -->
    <el-dialog v-model="checkInVisible" title="训练打卡" width="480px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="训练动作">
          <el-select v-model="form.planId" placeholder="选择计划动作" style="width: 100%">
            <el-option v-for="p in plans" :key="p.id" :label="p.actionName" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="完成次数">
          <el-input-number v-model="form.repsDone" :min="0" :max="1000" />
        </el-form-item>
        <el-form-item label="关节活动角度">
          <el-input-number v-model="form.angle" :min="0" :max="360" :precision="1" />
        </el-form-item>
        <el-form-item label="VAS 疼痛评分">
          <el-slider v-model="form.vasScore" :min="0" :max="10" :step="0.5" show-stops />
          <span class="vas-text">{{ form.vasScore }}</span>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" maxlength="200" show-word-limit />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="checkInVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCheckIn">提交打卡</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { getPlans, getRecords, addRecord, getStatsOverview, failMsg } from '../api'

const role = localStorage.getItem('role') || 'patient'

const plans = ref([])
const records = ref([])
const checkInVisible = ref(false)
const submitting = ref(false)
const form = reactive({ planId: null, repsDone: 15, angle: 45, vasScore: 3, remark: '' })

const overview = ref({})
const cards = computed(() => {
  const o = overview.value
  return [
    { label: '患者总数', value: o.patientCount ?? '-', color: '#409eff' },
    { label: '康复计划', value: o.planCount ?? '-', color: '#67c23a' },
    { label: '今日打卡', value: o.todayRecordCount ?? '-', color: '#e6a23c' },
    { label: '未处理预警', value: o.unhandledWarningCount ?? '-', color: '#f56c6c' },
    { label: '待回复留言', value: o.pendingMessageCount ?? '-', color: '#909399' },
  ]
})

async function load() {
  try {
    if (role === 'patient') {
      const [pr, rr] = await Promise.all([getPlans(), getRecords({ page: 1, size: 5 })])
      plans.value = pr.data
      records.value = rr.data.records
    } else if (role === 'doctor') {
      const r = await getStatsOverview()
      overview.value = r.data
    }
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function submitCheckIn() {
  if (!form.planId) {
    ElMessage.warning('请选择训练动作')
    return
  }
  submitting.value = true
  try {
    await addRecord(form)
    ElMessage.success('打卡成功')
    checkInVisible.value = false
    await load()
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    submitting.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.stat-card {
  text-align: center;
  margin-bottom: 16px;
}
.stat-value {
  font-size: 32px;
  font-weight: 700;
}
.stat-label {
  color: #909399;
  margin-top: 6px;
}
.vas-text {
  margin-left: 8px;
  color: #f56c6c;
  font-weight: 600;
}
</style>
