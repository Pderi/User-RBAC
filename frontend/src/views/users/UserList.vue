<template>
  <div class="page-container">
    <div class="page-header">
      <h2>用户管理</h2>
      <p>管理系统用户信息</p>
    </div>
    
    <div class="page-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :model="searchForm" inline>
          <el-form-item label="用户名">
            <el-input
              v-model="searchForm.username"
              placeholder="请输入用户名"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="真实姓名">
            <el-input
              v-model="searchForm.realName"
              placeholder="请输入真实姓名"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="状态">
            <el-select
              v-model="searchForm.status"
              placeholder="请选择状态"
              clearable
              style="width: 120px"
            >
              <el-option label="激活" value="active" />
              <el-option label="禁用" value="inactive" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">
              <el-icon><Refresh /></el-icon>
              重置
            </el-button>
          </el-form-item>
        </el-form>
      </div>
      
      <!-- 操作栏 -->
      <div class="table-toolbar">
        <div>
          <el-button
            type="primary"
            v-if="hasPermission('user_management:create')"
            @click="handleCreate"
          >
            <el-icon><Plus /></el-icon>
            新增用户
          </el-button>
        </div>
      </div>
      
      <!-- 表格 -->
      <div class="table-wrapper">
        <el-table
          :data="tableData"
          v-loading="loading"
          stripe
          border
          style="width: 100%"
          height="100%"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="username" label="用户名" min-width="150" show-overflow-tooltip />
          <el-table-column prop="realName" label="真实姓名" min-width="150" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
                {{ row.status === 'active' ? '激活' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="200" />
          <el-table-column label="操作" fixed="right" min-width="280">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                v-if="hasPermission('user_management:query')"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="warning"
                size="small"
                v-if="hasPermission('user_management:update')"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="info"
                size="small"
                v-if="hasPermission('user_management:update')"
                @click="handleAssignRole(row)"
              >
                分配角色
              </el-button>
              <el-button
                type="danger"
                size="small"
                v-if="hasPermission('user_management:delete')"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
      
      <!-- 分页 -->
      <div class="table-pagination">
        <el-pagination
          v-model:current-page="pagination.current"
          v-model:page-size="pagination.size"
          :total="pagination.total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </div>
    
    <!-- 用户表单对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-width="80px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入用户名"
            :disabled="isEdit"
          />
        </el-form-item>
        
        <el-form-item label="真实姓名" prop="realName">
          <el-input
            v-model="form.realName"
            placeholder="请输入真实姓名"
          />
        </el-form-item>
        
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="active">激活</el-radio>
            <el-radio label="inactive">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <!-- 角色分配对话框 -->
    <el-dialog
      v-model="roleDialogVisible"
      title="分配角色"
      width="500px"
      :close-on-click-modal="false"
    >
      <div class="role-assignment">
        <div class="user-info">
          <h4>用户信息</h4>
          <p><strong>用户名：</strong>{{ currentUser.username }}</p>
          <p><strong>真实姓名：</strong>{{ currentUser.realName }}</p>
        </div>
        
        <div class="role-selection">
          <h4>选择角色</h4>
          <el-checkbox-group v-model="selectedRoleIds">
            <el-checkbox
              v-for="role in roleList"
              :key="role.id"
              :label="role.id"
              :disabled="role.status === 'inactive'"
            >
              {{ role.roleName }}
              <span v-if="role.status === 'inactive'" class="text-muted">(已禁用)</span>
            </el-checkbox>
          </el-checkbox-group>
        </div>
      </div>
      
      <template #footer>
        <el-button @click="roleDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleRoleSubmit" :loading="roleSubmitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getUserList, createUser, updateUser, deleteUser, resetUserPassword } from '@/api/user'
import { getRoleList } from '@/api/role'
import { assignUserRoles, getUserRoles } from '@/api/user'
import type { User, UserCreateRequest, UserUpdateRequest } from '@/types/user'
import type { Role } from '@/types/role'
import type { PageParams, PageResult } from '@/types/common'

const userStore = useUserStore()

// 组件是否已卸载
const isUnmounted = ref(false)

// 搜索表单
const searchForm = reactive({
  username: '',
  realName: '',
  status: ''
})

// 表格数据
const tableData = ref<User[]>([])
const loading = ref(false)

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const submitLoading = ref(false)

// 角色分配对话框
const roleDialogVisible = ref(false)
const roleSubmitLoading = ref(false)
const currentUser = ref<User>({} as User)
const roleList = ref<Role[]>([])
const selectedRoleIds = ref<number[]>([])

// 表单
const formRef = ref<FormInstance>()
const form = reactive<UserCreateRequest & { id?: number; status?: string }>({
  username: '',
  password: '',
  realName: '',
  status: 'active'
})

// 表单验证规则
const formRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 50, message: '用户名长度在3-50位', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6位', trigger: 'blur' }
  ],
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ]
}

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 获取用户列表
const fetchUserList = async () => {
  try {
    loading.value = true
    const response = await getUserList({
      current: pagination.current,
      size: pagination.size,
      username: searchForm.username,
      realName: searchForm.realName,
      status: searchForm.status
    })
    
    if (!isUnmounted.value) {
      tableData.value = response.data.records
      pagination.total = response.data.total
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '获取用户列表失败')
    }
  } finally {
    if (!isUnmounted.value) {
      loading.value = false
    }
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchUserList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    username: '',
    realName: '',
    status: ''
  })
  handleSearch()
}

// 新增用户
const handleCreate = () => {
  dialogTitle.value = '新增用户'
  isEdit.value = false
  Object.assign(form, {
    username: '',
    password: '',
    realName: '',
    status: 'active'
  })
  dialogVisible.value = true
}

// 查看用户
const handleView = (row: User) => {
  ElMessage.info('查看用户功能开发中...')
}

// 编辑用户
const handleEdit = (row: User) => {
  dialogTitle.value = '编辑用户'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    username: row.username,
    realName: row.realName,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除用户
const handleDelete = async (row: User) => {
  try {
    await ElMessageBox.confirm('确定要删除该用户吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteUser(row.id)
    ElMessage.success('删除成功')
    fetchUserList()
  } catch {
    // 用户取消
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    submitLoading.value = true
    
    if (isEdit.value) {
      // 更新用户
      await updateUser(form.id!, form as UserUpdateRequest)
      ElMessage.success('更新成功')
    } else {
      // 创建用户
      await createUser(form as UserCreateRequest)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchUserList()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 分配角色
const handleAssignRole = async (row: User) => {
  try {
    currentUser.value = { ...row }
    selectedRoleIds.value = []
    
    // 获取角色列表
    const roleResponse = await getRoleList({ current: 1, size: 1000 })
    if (!isUnmounted.value) {
      roleList.value = roleResponse.data.records
    }
    
    // 获取用户当前角色
    const userRoleResponse = await getUserRoles(row.id)
    if (!isUnmounted.value) {
      selectedRoleIds.value = userRoleResponse.data.map((role: Role) => role.id)
    }
    
    roleDialogVisible.value = true
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '获取角色信息失败')
    }
  }
}

// 提交角色分配
const handleRoleSubmit = async () => {
  try {
    roleSubmitLoading.value = true
    
    await assignUserRoles(currentUser.value.id, selectedRoleIds.value)
    
    if (!isUnmounted.value) {
      ElMessage.success('角色分配成功')
      roleDialogVisible.value = false
      fetchUserList()
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '角色分配失败')
    }
  } finally {
    if (!isUnmounted.value) {
      roleSubmitLoading.value = false
    }
  }
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  fetchUserList()
}

// 当前页改变
const handleCurrentChange = (current: number) => {
  pagination.current = current
  fetchUserList()
}

// 初始化
onMounted(() => {
  fetchUserList()
})

// 组件卸载时标记
onUnmounted(() => {
  isUnmounted.value = true
})
</script>

<style scoped>
.search-bar {
  background: #f8f9fa;
  padding: 16px;
  border-radius: 4px;
  margin-bottom: 16px;
}

.table-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.table-pagination {
  margin-top: 16px;
  text-align: right;
}

.table-wrapper {
  flex: 1;
  min-height: 260px;
}

.role-assignment {
  padding: 16px 0;
}

.user-info {
  margin-bottom: 24px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 4px;
}

.user-info h4 {
  margin: 0 0 12px 0;
  color: #303133;
}

.user-info p {
  margin: 8px 0;
  color: #606266;
}

.role-selection h4 {
  margin: 0 0 16px 0;
  color: #303133;
}

.role-selection .el-checkbox {
  display: block;
  margin-bottom: 12px;
}

.text-muted {
  color: #909399;
  font-size: 12px;
}
</style>
