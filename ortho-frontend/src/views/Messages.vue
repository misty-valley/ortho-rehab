<template>
  <div>
    <el-card class="page-card" shadow="never" v-if="role === 'patient'">
      <template #header><span>发起留言</span></template>
      <el-input v-model="content" type="textarea" :rows="3" maxlength="500" show-word-limit placeholder="描述你的康复情况或疑问…" />
      <div class="send-row">
        <el-button type="primary" :loading="sending" @click="send">发送留言</el-button>
      </div>
    </el-card>

    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>留言记录</span>
          <el-select v-if="role === 'doctor'" v-model="patientFilter" placeholder="按患者筛选" clearable style="width: 180px" @change="load">
            <el-option v-for="p in patients" :key="p.id" :label="p.name" :value="p.id" />
          </el-select>
        </div>
      </template>
      <el-empty v-if="messages.length === 0" description="暂无留言" />
      <el-timeline v-else>
        <el-timeline-item v-for="m in messages" :key="m.id" :timestamp="fmt(m.createTime)" placement="top">
          <el-card shadow="never" class="msg-card">
            <div class="msg-head">
              <span class="msg-user">
                {{ role === 'patient' ? '我' : m.patientName }} ：
              </span>
              <span class="msg-content">{{ m.content }}</span>
            </div>
            <div v-if="m.reply" class="msg-reply">
              <el-icon><ChatLineSquare /></el-icon>
              <span class="msg-user">医生回复（{{ fmt(m.replyTime) }}）：</span>
              <span>{{ m.reply }}</span>
            </div>
            <div v-else-if="role === 'doctor'" class="send-row">
              <el-button size="small" type="primary" @click="openReply(m)">回复</el-button>
            </div>
          </el-card>
        </el-timeline-item>
      </el-timeline>
    </el-card>

    <el-dialog v-model="replyVisible" title="回复患者留言" width="480px">
      <el-input v-model="replyContent" type="textarea" :rows="3" maxlength="500" show-word-limit />
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" :loading="replying" @click="submitReply">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { getMessages, addMessage, replyMessage, getPatients, failMsg } from '../api'

const role = localStorage.getItem('role') || 'patient'

const messages = ref([])
const patients = ref([])
const patientFilter = ref(null)
const content = ref('')
const sending = ref(false)
const replyVisible = ref(false)
const replyContent = ref('')
const replying = ref(false)
const currentMsg = ref(null)

function fmt(t) {
  return t ? String(t).replace('T', ' ').slice(0, 16) : ''
}

async function load() {
  try {
    const params = role === 'doctor' && patientFilter.value ? { patientId: patientFilter.value } : {}
    const r = await getMessages(params)
    messages.value = r.data
  } catch (err) {
    ElMessage.error(failMsg(err))
  }
}

async function send() {
  if (!content.value.trim()) {
    ElMessage.warning('留言内容不能为空')
    return
  }
  sending.value = true
  try {
    await addMessage({ content: content.value.trim() })
    ElMessage.success('留言已发送')
    content.value = ''
    await load()
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    sending.value = false
  }
}

function openReply(m) {
  currentMsg.value = m
  replyContent.value = ''
  replyVisible.value = true
}

async function submitReply() {
  if (!replyContent.value.trim()) {
    ElMessage.warning('回复内容不能为空')
    return
  }
  replying.value = true
  try {
    await replyMessage(currentMsg.value.id, { reply: replyContent.value.trim() })
    ElMessage.success('已回复')
    replyVisible.value = false
    await load()
  } catch (err) {
    ElMessage.error(failMsg(err))
  } finally {
    replying.value = false
  }
}

onMounted(async () => {
  load()
  if (role === 'doctor') {
    try {
      const r = await getPatients({ page: 1, size: 100 })
      patients.value = r.data.records
    } catch (err) {
      ElMessage.error(failMsg(err))
    }
  }
})
</script>

<style scoped>
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.send-row {
  margin-top: 10px;
  text-align: right;
}
.msg-card {
  max-width: 720px;
}
.msg-user {
  font-weight: 600;
  color: #303133;
}
.msg-content {
  color: #303133;
}
.msg-reply {
  margin-top: 10px;
  padding: 8px 12px;
  background: #f0f9eb;
  border-radius: 4px;
  color: #67c23a;
  display: flex;
  gap: 6px;
  align-items: flex-start;
}
</style>
