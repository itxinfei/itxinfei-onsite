import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import store from './store'
import { setupRouterGuard } from './router/guard'
import { permission } from './directives/permission'
import './styles/index.css'

const app = createApp(App)

app.use(store)
app.use(router)
app.use(ElementPlus)
app.directive('permission', permission)

setupRouterGuard(router)

app.mount('#app')
