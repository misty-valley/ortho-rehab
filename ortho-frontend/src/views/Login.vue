<template>
  <div class="login-wrap">
    <el-card class="login-card">
      <h2 class="title">骨科术后康复云随访系统</h2>
      <p class="sub">计算机网络综合实践 · 课程演示环境</p>
      <el-form :model="form" label-width="0" @keyup.enter="onLogin">
        <el-form-item>
          <el-input v-model="form.username" placeholder="账号" size="large">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" placeholder="密码" size="large" show-password>
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-button type="primary" size="large" style="width: 100%" :loading="loading" @click="onLogin">
          登 录
        </el-button>
      </el-form>
      <el-divider><span class="divider-text">模拟账号</span></el-divider>
      <div class="demo-accounts">
        <el-tag v-for="a in demoAccounts" :key="a" class="demo-tag" @click="quickFill(a)">{{ a }} / 123456</el-tag>
      </div>
      <p class="tip">示例数据全部模拟生成，不含真实患者信息</p>
    </el-card>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { login, failMsg } from '../api'

const router = useRouter()
const form = reactive({ username: '', password: '' })
const loading = ref(false)
const demoAccounts = ['patient01', 'doctor01', 'admin']

function quickFill(username) {
  form.username = username
  form.password = '123456'
}

async function onLogin() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入账号和密码')
    return
  }
  loading.value = true
  try {
    const r = await login(form)
    const d = r.data
    localStorage.setItem('token', d.token)
    localStorage.setItem('role', d.role)
    localStorage.setItem('realName', d.realName || form.username)
    localStorage.setItem('patientId', d.patientId || '')
    ElMessage.success(`欢迎，${d.realName || d.username}`)
    router.push('/')
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-wrap {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f6feb 0%, #0d3b66 100%);
}
.login-card {
  width: 400px;
  border-radius: 8px;
}
.title {
  text-align: center;
  margin: 8px 0 4px;
  color: #1f2d3d;
}
.sub {
  text-align: center;
  color: #909399;
  font-size: 13px;
  margin: 0 0 20px;
}
.divider-text {
  color: #909399;
  font-size: 12px;
}
.demo-accounts {
  text-align: center;
}
.demo-tag {
  margin: 0 4px;
  cursor: pointer;
}
.tip {
  text-align: center;
  color: #c0c4cc;
  font-size: 12px;
  margin-top: 12px;
}
</style>
