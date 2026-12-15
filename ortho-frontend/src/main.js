import { createApp } from 'vue'
import {
  FirstAidKit, HomeFilled, Calendar, EditPen, ChatDotRound,
  User, DataAnalysis, Setting, ChatLineSquare, Lock,
} from '@element-plus/icons-vue'
import App from './App.vue'
import router from './router'

const app = createApp(App)

// 仅注册用到的图标（Element Plus 组件与样式由 vite 插件按需引入）
const icons = {
  FirstAidKit, HomeFilled, Calendar, EditPen, ChatDotRound,
  User, DataAnalysis, Setting, ChatLineSquare, Lock,
}
for (const [name, comp] of Object.entries(icons)) {
  app.component(name, comp)
}

app.use(router)
app.mount('#app')
