<template>
  <div>
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>患者档案管理</span>
          <div>
            <el-input v-model="keyword" placeholder="按姓名搜索" clearable style="width: 200px; margin-right: 10px" @keyup.enter="reload" />
            <el-button type="primary" @click="openAdd">新增患者</el-button>
          </div>
        </div>
      </template>
      <el-table :data="patients" stripe>
        <el-table-column prop="name" label="姓名" width="100" />
        <el-table-column prop="username" label="登录账号" width="120" />
        <el-table-column prop="gender" label="性别" width="70" />
        <el-table-column prop="age" label="年龄" width="70" />
        <el-table-column prop="surgeryType" label="手术类型" />
        <el-table-column prop="surgeryDate" label="手术日期" width="110" />
        <el-table-column prop="limbSide" label="术侧" width="80" />
        <el-table-column label="康复阶段" width="100">
          <template #default="{ row }">
            <el-tag type="primary">{{ row.stage }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="allergyHistory" label="过敏史" />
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

    <el-dialog v-model="addVisible" title="新增患者档案" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="登录账号" required>
          <el-input v-model="form.username" placeholder="患者登录账号" />
        </el-form-item>
        <el-form-item label="初始密码" required>
          <el-input v-model="form.password" placeholder="告知患者，建议首次登录后修改" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="form.age" :min="0" :max="120" />
        </el-form-item>
        <el-form-item label="手术类型">
          <el-input v-model="form.surgeryType" placeholder="如：全髋关节置换" />
        </el-form-item>
        <el-form-item label="手术日期" required>
          <el-date-picker v-model="form.surgeryDate" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="术侧">
          <el-radio-group v-model="form.limbSide">
            <el-radio value="左肢">左肢</el-radio>
            <el-radio value="右肢">右肢</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="植入物">
          <el-input v-model="form.implant" placeholder="如：生物型假体" />
        </el-form-item>
        <el-form-item label="过敏史">
          <el-input v-model="form.allergyHistory" placeholder="如：青霉素过敏；无" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="addVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitAdd">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { getPatients, addPatient, failMsg } from '../api'

const patients = ref([])
const keyword = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const addVisible = ref(false)
const submitting = ref(false)
const form = reactive({
  username: '', password: '', name: '', gender: '男', age: 60,
  surgeryType: '', surgeryDate: null, limbSide: '左肢', implant: '', allergyHistory: '',
})

async function load() {
  try {
    const params = { page: page.value, size }
    if (keyword.value) params.keyword = keyword.value
    const r = await getPatients(params)
    patients.value = r.data.records
    total.value = Number(r.data.total) || 0
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

function reload() {
  page.value = 1
  load()
}

function openAdd() {
  Object.assign(form, {
    username: '', password: '', name: '', gender: '男', age: 60,
    surgeryType: '', surgeryDate: null, limbSide: '左肢', implant: '', allergyHistory: '',
  })
  addVisible.value = true
}

async function submitAdd() {
  if (!form.username || !form.password || !form.name || !form.surgeryDate) {
    ElMessage.warning('请填写账号、密码、姓名与手术日期')
    return
  }
  submitting.value = true
  try {
    await addPatient(form)
    ElMessage.success('患者档案已创建')
    addVisible.value = false
    reload()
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
.pager {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>
