<template>
  <div>
    <el-card shadow="never">
      <el-tabs v-model="tab">
        <el-tab-pane label="用户管理" name="users">
          <el-input v-model="keyword" placeholder="按账号搜索" clearable style="width: 220px; margin-bottom: 12px" @keyup.enter="reload" />
          <el-table :data="users" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="130" />
            <el-table-column prop="realName" label="姓名" width="120" />
            <el-table-column label="角色" width="100">
              <template #default="{ row }">
                <el-tag :type="roleType(row.role)">{{ roleName(row.role) }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180" />
            <el-table-column label="状态" width="90">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">{{ row.status === 1 ? '启用' : '禁用' }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="110">
              <template #default="{ row }">
                <el-button v-if="row.role !== 'admin'" size="small" :type="row.status === 1 ? 'danger' : 'success'" @click="toggle(row)">
                  {{ row.status === 1 ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            class="pager"
            v-model:current-page="page"
            :page-size="size"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="load"
          />
        </el-tab-pane>

        <el-tab-pane label="操作日志" name="logs">
          <el-table :data="logs" stripe>
            <el-table-column prop="id" label="ID" width="70" />
            <el-table-column prop="username" label="账号" width="130" />
            <el-table-column prop="operation" label="操作内容" />
            <el-table-column prop="ip" label="IP" width="150" />
            <el-table-column prop="createTime" label="时间" width="180" />
          </el-table>
          <el-pagination
            class="pager"
            v-model:current-page="logPage"
            :page-size="size"
            :total="logTotal"
            layout="total, prev, pager, next"
            @current-change="loadLogs"
          />
        </el-tab-pane>
      </el-tabs>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { getUsers, setUserStatus, getLogs, failMsg } from '../api'

const tab = ref('users')
const users = ref([])
const logs = ref([])
const keyword = ref('')
const page = ref(1)
const size = 10
const total = ref(0)
const logPage = ref(1)
const logTotal = ref(0)

const roleName = (r) => ({ patient: '患者', doctor: '医生', admin: '管理员' }[r] || r)
const roleType = (r) => ({ patient: 'info', doctor: 'primary', admin: 'warning' }[r] || 'info')

async function load() {
  try {
    const params = { page: page.value, size }
    if (keyword.value) params.keyword = keyword.value
    const r = await getUsers(params)
    users.value = r.data.records
    total.value = Number(r.data.total) || 0
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

function reload() {
  page.value = 1
  load()
}

async function loadLogs() {
  try {
    const r = await getLogs({ page: logPage.value, size })
    logs.value = r.data.records
    logTotal.value = Number(r.data.total) || 0
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function toggle(row) {
  const target = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(`确认${target === 0 ? '禁用' : '启用'}账号「${row.username}」？`, '提示', { type: 'warning' })
    await setUserStatus(row.id, target)
    ElMessage.success('操作成功')
    load()
  } catch (err) {
    if (err !== 'cancel') ElMessage.error(failMsg(err))
  }
}

watch(tab, (v) => {
  if (v === 'logs') loadLogs()
})

onMounted(load)
</script>

<style scoped>
.pager {
  margin-top: 12px;
  justify-content: flex-end;
}
</style>
