<template>
  <div class="page-container">
    <div class="page-header">
      <h2>权限管理</h2>
      <p>管理系统权限信息，为每个菜单配置可用的操作权限</p>
    </div>
    
    <div class="page-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :model="searchForm" inline>
          <el-form-item label="菜单">
            <el-select
              v-model="searchForm.menuId"
              placeholder="请选择菜单"
              clearable
              style="width: 200px"
            >
              <el-option
                v-for="menu in menuList"
                :key="menu.id"
                :label="menu.menuName"
                :value="menu.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="操作类型">
            <el-select
              v-model="searchForm.operationType"
              placeholder="请选择操作类型"
              clearable
              style="width: 150px"
            >
              <el-option label="查询" value="query" />
              <el-option label="创建" value="create" />
              <el-option label="更新" value="update" />
              <el-option label="删除" value="delete" />
              <el-option label="导出" value="export" />
              <el-option label="打印" value="print" />
            </el-select>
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
            v-if="hasPermission('permission_management:create')"
            @click="handleCreate"
          >
            <el-icon><Plus /></el-icon>
            新增权限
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
          <el-table-column prop="permissionName" label="权限名称" min-width="200" show-overflow-tooltip />
          <el-table-column prop="permissionCode" label="权限代码" min-width="220" show-overflow-tooltip />
          <el-table-column prop="menuName" label="关联菜单" min-width="180" show-overflow-tooltip />
          <el-table-column prop="operationType" label="操作类型" width="140">
            <template #default="{ row }">
              <el-tag :type="getOperationTypeColor(row.operationType)">
                {{ getOperationTypeName(row.operationType) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="220" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
                {{ row.status === 'active' ? '激活' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createdAt" label="创建时间" min-width="200" />
          <el-table-column label="操作" fixed="right" min-width="240">
            <template #default="{ row }">
              <el-button
                type="primary"
                size="small"
                v-if="hasPermission('permission_management:query')"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="warning"
                size="small"
                v-if="hasPermission('permission_management:update')"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                size="small"
                v-if="hasPermission('permission_management:delete')"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    
    <!-- 权限表单对话框 -->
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
        label-width="100px"
      >
        <el-form-item label="权限名称" prop="permissionName">
          <el-input
            v-model="form.permissionName"
            placeholder="请输入权限名称"
          />
        </el-form-item>
        
        <el-form-item label="权限代码" prop="permissionCode">
          <el-input
            v-model="form.permissionCode"
            placeholder="请输入权限代码（如：user_management:create）"
          />
        </el-form-item>
        
        <el-form-item label="关联菜单" prop="menuId">
          <el-select
            v-model="form.menuId"
            placeholder="请选择菜单"
            style="width: 100%"
          >
            <el-option
              v-for="menu in menuList"
              :key="menu.id"
              :label="menu.menuName"
              :value="menu.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="操作类型" prop="operationType">
          <el-select
            v-model="form.operationType"
            placeholder="请选择操作类型"
            style="width: 100%"
          >
            <el-option label="查询" value="query" />
            <el-option label="创建" value="create" />
            <el-option label="更新" value="update" />
            <el-option label="删除" value="delete" />
            <el-option label="导出" value="export" />
            <el-option label="打印" value="print" />
          </el-select>
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入权限描述"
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPermissionList, createPermission, updatePermission, deletePermission } from '@/api/permission'
import { getMenuList } from '@/api/menu'
import type { Permission, PermissionCreateRequest, PermissionUpdateRequest } from '@/types/permission'
import type { Menu } from '@/types/menu'
import type { PageParams, PageResult } from '@/types/common'

const userStore = useUserStore()

// 组件是否已卸载
const isUnmounted = ref(false)

// 搜索表单
const searchForm = reactive({
  menuId: '',
  operationType: '',
  status: ''
})

// 表格数据
const tableData = ref<Permission[]>([])
const loading = ref(false)

// 菜单列表
const menuList = ref<Menu[]>([])

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const submitLoading = ref(false)

// 表单
const formRef = ref<FormInstance>()
const form = reactive<PermissionCreateRequest & { id?: number; status?: string }>({
  permissionName: '',
  permissionCode: '',
  menuId: 0,
  operationType: 'query',
  description: '',
  status: 'active'
})

// 表单验证规则
const formRules: FormRules = {
  permissionName: [
    { required: true, message: '请输入权限名称', trigger: 'blur' },
    { min: 2, max: 50, message: '权限名称长度在2-50位', trigger: 'blur' }
  ],
  permissionCode: [
    { required: true, message: '请输入权限代码', trigger: 'blur' },
    { pattern: /^[a-z][a-z0-9_]*:[a-z][a-z0-9]*$/, message: '权限代码格式：菜单代码:操作代码', trigger: 'blur' }
  ],
  menuId: [
    { required: true, message: '请选择关联菜单', trigger: 'change' }
  ],
  operationType: [
    { required: true, message: '请选择操作类型', trigger: 'change' }
  ]
}

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 获取操作类型名称
const getOperationTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    query: '查询',
    create: '创建',
    update: '更新',
    delete: '删除',
    export: '导出',
    print: '打印'
  }
  return typeMap[type] || type
}

// 获取操作类型颜色
const getOperationTypeColor = (type: string) => {
  const colorMap: Record<string, string> = {
    query: 'primary',
    create: 'success',
    update: 'warning',
    delete: 'danger',
    export: 'info',
    print: ''
  }
  return colorMap[type] || ''
}

// 获取权限列表
const fetchPermissionList = async () => {
  try {
    loading.value = true
    const response = await getPermissionList({
      current: 1,
      size: 1000,
      menuId: searchForm.menuId,
      operationType: searchForm.operationType,
      status: searchForm.status
    })
    
    if (!isUnmounted.value) {
      tableData.value = response.data.records
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '获取权限列表失败')
    }
  } finally {
    if (!isUnmounted.value) {
      loading.value = false
    }
  }
}

// 获取菜单列表
const fetchMenuList = async () => {
  try {
    const response = await getMenuList({
      current: 1,
      size: 1000,
      status: 'active'
    })
    
    if (!isUnmounted.value) {
      menuList.value = response.data.records
    }
  } catch (error: any) {
    console.error('获取菜单列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  fetchPermissionList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    menuId: '',
    operationType: '',
    status: ''
  })
  handleSearch()
}

// 新增权限
const handleCreate = () => {
  dialogTitle.value = '新增权限'
  isEdit.value = false
  Object.assign(form, {
    permissionName: '',
    permissionCode: '',
    menuId: 0,
    operationType: 'query',
    description: '',
    status: 'active'
  })
  dialogVisible.value = true
}

// 查看权限
const handleView = (row: Permission) => {
  ElMessage.info('查看权限功能开发中...')
}

// 编辑权限
const handleEdit = (row: Permission) => {
  dialogTitle.value = '编辑权限'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    permissionName: row.permissionName,
    permissionCode: row.permissionCode,
    menuId: row.menuId,
    operationType: row.operationType,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除权限
const handleDelete = async (row: Permission) => {
  try {
    await ElMessageBox.confirm('确定要删除该权限吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deletePermission(row.id)
    if (!isUnmounted.value) {
      ElMessage.success('删除成功')
      fetchPermissionList()
    }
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
      // 更新权限
      await updatePermission(form.id!, form as PermissionUpdateRequest)
      if (!isUnmounted.value) {
        ElMessage.success('更新成功')
      }
    } else {
      // 创建权限
      await createPermission(form as PermissionCreateRequest)
      if (!isUnmounted.value) {
        ElMessage.success('创建成功')
      }
    }
    
    if (!isUnmounted.value) {
      dialogVisible.value = false
      fetchPermissionList()
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '操作失败')
    }
  } finally {
    if (!isUnmounted.value) {
      submitLoading.value = false
    }
  }
}

// 初始化
onMounted(() => {
  fetchPermissionList()
  fetchMenuList()
})

// 组件卸载时标记
onUnmounted(() => {
  isUnmounted.value = true
})
</script>

<style scoped>
.page-container {
  padding: 20px;
  background: #f5f5f5;
  min-height: calc(100vh - 60px);
}

.page-header {
  background: white;
  padding: 16px 20px;
  margin-bottom: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.page-content {
  background: white;
  padding: 20px;
  border-radius: 4px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
}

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

.table-wrapper {
  flex: 1;
  min-height: 260px;
}
</style>
