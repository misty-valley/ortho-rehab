<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>{{ role === 'doctor' ? '康复计划管理' : '我的康复计划' }}</span>
          <div v-if="role === 'doctor'">
            <el-select v-model="patientFilter" placeholder="按患者筛选" clearable style="width: 180px; margin-right: 10px" @change="load">
              <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
            <el-button type="primary" @click="openCreate">制定计划</el-button>
          </div>
        </div>
      </template>
      <el-empty v-if="plans.length === 0" description="暂无计划" />
      <el-table v-else :data="plans" stripe>
        <el-table-column prop="patientName" label="患者" width="110" v-if="role === 'doctor'" />
        <el-table-column prop="actionName" label="训练动作" />
        <el-table-column prop="stage" label="康复阶段" width="100" />
        <el-table-column label="组数 × 次数" width="130">
          <template #default="{ row }">{{ row.sets }} 组 × {{ row.reps }} 次</template>
        </el-table-column>
        <el-table-column prop="frequency" label="频次" width="110" />
        <el-table-column prop="startDate" label="开始日期" width="110" />
        <el-table-column prop="endDate" label="结束日期" width="110" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'">
              {{ row.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="role === 'doctor'" label="操作" width="120">
          <template #default="{ row }">
            <el-button size="small" :type="row.status === 'published' ? 'warning' : 'success'" @click="toggleStatus(row)">
              {{ row.status === 'published' ? '撤回' : '发布' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="createVisible" title="制定康复计划" width="520px">
      <el-form :model="form" label-width="110px">
        <el-form-item label="患者" required>
          <el-select v-model="form.patientId" placeholder="选择患者" style="width: 100%">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="康复阶段" required>
          <el-select v-model="form.stage" style="width: 100%">
            <el-option v-for="s in stages" :key="s" :label="s" :value="s" />
          </el-select>
        </el-form-item>
        <el-form-item label="训练动作" required>
          <el-input v-model="form.actionName" placeholder="如：直腿抬高" />
        </el-form-item>
        <el-form-item label="组数 / 次数">
          <el-input-number v-model="form.sets" :min="1" :max="20" />
          <span class="sep">×</span>
          <el-input-number v-model="form.reps" :min="1" :max="100" />
        </el-form-item>
        <el-form-item label="每日频次">
          <el-input v-model="form.frequency" placeholder="如：每日 3 次" />
        </el-form-item>
        <el-form-item label="起止日期">
          <el-date-picker v-model="dateRange" type="daterange" value-format="YYYY-MM-DD" start-placeholder="开始" end-placeholder="结束" />
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio value="published">立即发布</el-radio>
            <el-radio value="draft">存为草稿</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getPlans, addPlan, setPlanStatus, getPatients, failMsg } from '../api'

const role = localStorage.getItem('role') || 'patient'
const stages = ['0-2周', '2-6周', '6-12周', '3-6月']

const plans = ref([])
const patients = ref([])
const patientFilter = ref(null)
const createVisible = ref(false)
const submitting = ref(false)
const dateRange = ref([])
const form = reactive({ patientId: null, stage: '0-2周', actionName: '', sets: 3, reps: 15, frequency: '每日 3 次', status: 'published' })

async function load() {
  try {
    const params = role === 'doctor' && patientFilter.value ? { patientId: patientFilter.value } : {}
    const r = await getPlans(params)
    plans.value = r.data
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function loadPatients() {
  if (role !== 'doctor') return
  try {
    const r = await getPatients({ page: 1, size: 100 })
    patients.value = r.data.records
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

function openCreate() {
  form.patientId = null
  form.stage = '0-2周'
  form.actionName = ''
  form.sets = 3
  form.reps = 15
  form.frequency = '每日 3 次'
  form.status = 'published'
  dateRange.value = []
  createVisible.value = true
}

async function submitCreate() {
  if (!form.patientId || !form.actionName) {
    ElMessage.warning('请填写患者与训练动作')
    return
  }
  submitting.value = true
  try {
    await addPlan({
      ...form,
      startDate: dateRange.value?.[0] || null,
      endDate: dateRange.value?.[1] || null,
    })
    ElMessage.success('计划已保存')
    createVisible.value = false
    await load()
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    submitting.value = false
  }
}

async function toggleStatus(row) {
  const target = row.status === 'published' ? 'draft' : 'published'
  try {
    await setPlanStatus(row.id, target)
    ElMessage.success(target === 'published' ? '计划已发布' : '计划已撤回')
    await load()
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

onMounted(() => {
  load()
  loadPatients()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.sep {
  margin: 0 8px;
  color: #909399;
}
</style>
