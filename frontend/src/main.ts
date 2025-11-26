import { createApp } from 'vue'
import { createPinia } from 'pinia'
import router from './router'
import App from './App.vue'
import 'element-plus/dist/index.css'
import './styles/index.css'

const app = createApp(App)

// 全局错误处理
app.config.errorHandler = (err, instance, info) => {
  console.warn('Vue全局错误:', err, info)
  // 忽略组件卸载相关的错误和无效标签名错误
  if (err && typeof err === 'object' && 'message' in err) {
    const message = (err as Error).message
    if (message.includes('Cannot read properties of null') ||
      message.includes('parentNode') ||
      message.includes('unmountComponent') ||
      message.includes('InvalidCharacterError') ||
      message.includes('Failed to execute \'createElement\'')) {
      return // 忽略这些错误
    }
  }
}

app.use(createPinia())
app.use(router)

app.mount('#app')
