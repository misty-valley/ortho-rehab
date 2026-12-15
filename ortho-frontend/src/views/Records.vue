<template>
  <div>
    <el-card class="page-card" shadow="never" v-if="role === 'patient'">
      <template #header><span>新增打卡</span></template>
      <el-form :model="form" inline label-width="90px">
        <el-form-item label="训练动作">
          <el-select v-model="form.planId" placeholder="选择计划动作" style="width: 200px">
            <el-option v-for="p in myPlans" :key="p.id" :label="p.actionName" :value="p.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="完成次数">
          <el-input-number v-model="form.repsDone" :min="0" :max="1000" />
        </el-form-item>
        <el-form-item label="活动角度">
          <el-input-number v-model="form.angle" :min="0" :max="360" :precision="1" />
        </el-form-item>
        <el-form-item label="VAS 评分">
          <el-input-number v-model="form.vasScore" :min="0" :max="10" :step="0.5" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" style="width: 220px" maxlength="200" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="submitting" @click="submit">提交打卡</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>训练记录</span>
          <el-select v-if="role === 'doctor'" v-model="patientFilter" placeholder="按患者筛选" clearable style="width: 180px" @change="reload">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </div>
      </template>
      <el-table :data="records" stripe>
        <el-table-column v-if="role === 'doctor'" prop="patientName" label="患者" width="110" />
        <el-table-column prop="recordDate" label="日期" width="120" />
        <el-table-column prop="actionName" label="动作" />
        <el-table-column prop="repsDone" label="完成次数" width="100" />
        <el-table-column prop="angle" label="活动角度(°)" width="110" />
        <el-table-column label="VAS 评分" width="110">
          <template #default="{ row }">
            <el-tag :type="row.vasScore >= 6 ? 'danger' : row.vasScore >= 4 ? 'warning' : 'success'">
              {{ row.vasScore }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" />
      </el-table>
      <el-pagination
        class="pager"
        v-model:current-page="page"
        :page-size="size"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getRecords, addRecord, getPlans, getPatients, failMsg } from '../api'

const role = localStorage.getItem('role') || 'patient'

const records = ref([])
const myPlans = ref([])
const patients = ref([])
const patientFilter = ref(null)
const page = ref(1)
const size = 10
const total = ref(0)
const submitting = ref(false)
const form = reactive({ planId: null, repsDone: 15, angle: 45, vasScore: 3, remark: '' })

async function load() {
  try {
    const params = { page: page.value, size }
    if (role === 'doctor' && patientFilter.value) params.patientId = patientFilter.value
    const r = await getRecords(params)
    records.value = r.data.records
    total.value = Number(r.data.total) || 0
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

function reload() {
  page.value = 1
  load()
}

async function loadRefs() {
  try {
    if (role === 'patient') {
      const r = await getPlans()
      myPlans.value = r.data
    } else {
      const r = await getPatients({ page: 1, size: 100 })
      patients.value = r.data.records
    }
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function submit() {
  if (!form.planId) {
    ElMessage.warning('请选择训练动作')
    return
  }
  submitting.value = true
  try {
    await addRecord(form)
    ElMessage.success('打卡成功')
    form.repsDone = 15
    form.angle = 45
    form.vasScore = 3
    form.remark = ''
    reload()
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  load()
  loadRefs()
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.pager {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>
