<template>
  <div class="page-container">
    <div class="page-header">
      <h2>系统首页</h2>
      <p>欢迎使用用户权限管理系统</p>
    </div>
    
    <div class="page-content">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon user-icon">
                <el-icon><User /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.userCount }}</div>
                <div class="stat-label">用户总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon role-icon">
                <el-icon><UserFilled /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.roleCount }}</div>
                <div class="stat-label">角色总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon menu-icon">
                <el-icon><Menu /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.menuCount }}</div>
                <div class="stat-label">菜单总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="6">
          <el-card class="stat-card">
            <div class="stat-content">
              <div class="stat-icon operation-icon">
                <el-icon><Tools /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-number">{{ stats.operationCount }}</div>
                <div class="stat-label">操作总数</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <el-row :gutter="20" style="margin-top: 20px;">
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>系统信息</span>
              </div>
            </template>
            <div class="system-info">
              <div class="info-item">
                <span class="label">系统名称：</span>
                <span class="value">用户权限管理系统</span>
              </div>
              <div class="info-item">
                <span class="label">系统版本：</span>
                <span class="value">v1.0.0</span>
              </div>
              <div class="info-item">
                <span class="label">当前用户：</span>
                <span class="value">{{ userStore.userInfo?.realName || userStore.userInfo?.username }}</span>
              </div>
              <div class="info-item">
                <span class="label">登录时间：</span>
                <span class="value">{{ loginTime }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
        
        <el-col :span="12">
          <el-card>
            <template #header>
              <div class="card-header">
                <span>快捷操作</span>
              </div>
            </template>
            <div class="quick-actions">
              <el-button
                type="primary"
                v-if="hasPermission('user_management:create')"
                @click="goToPage('/users')"
              >
                <el-icon><User /></el-icon>
                用户管理
              </el-button>
              <el-button
                type="success"
                v-if="hasPermission('role_management:create')"
                @click="goToPage('/roles')"
              >
                <el-icon><UserFilled /></el-icon>
                角色管理
              </el-button>
              <el-button
                type="warning"
                v-if="hasPermission('menu_management:create')"
                @click="goToPage('/menus')"
              >
                <el-icon><Menu /></el-icon>
                菜单管理
              </el-button>
              <el-button
                type="info"
                v-if="hasPermission('operation_management:create')"
                @click="goToPage('/operations')"
              >
                <el-icon><Tools /></el-icon>
                操作管理
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, UserFilled, Menu, Tools } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const userStore = useUserStore()

// 统计数据
const stats = reactive({
  userCount: 0,
  roleCount: 0,
  menuCount: 0,
  operationCount: 0
})

// 登录时间
const loginTime = ref('')

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 跳转到指定页面
const goToPage = (path: string) => {
  router.push(path)
}

// 获取统计数据
const getStats = async () => {
  try {
    // 这里应该调用API获取统计数据
    // const response = await getStatsAPI()
    // Object.assign(stats, response.data)
    
    // 模拟数据
    Object.assign(stats, {
      userCount: 25,
      roleCount: 8,
      menuCount: 15,
      operationCount: 12
    })
  } catch (error) {
    console.error('获取统计数据失败:', error)
  }
}

// 初始化
onMounted(() => {
  getStats()
  loginTime.value = new Date().toLocaleString()
})
</script>

<style scoped>
.stat-card {
  margin-bottom: 20px;
}

.stat-content {
  display: flex;
  align-items: center;
}

.stat-icon {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  font-size: 24px;
  color: white;
}

.user-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.role-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.menu-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.operation-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 28px;
  font-weight: bold;
  color: #333;
  line-height: 1;
}

.stat-label {
  font-size: 14px;
  color: #666;
  margin-top: 4px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.system-info {
  padding: 16px 0;
}

.info-item {
  display: flex;
  margin-bottom: 12px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.label {
  width: 100px;
  color: #666;
  font-weight: 500;
}

.value {
  color: #333;
  flex: 1;
}

.quick-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.quick-actions .el-button {
  flex: 1;
  min-width: 120px;
}
</style>
