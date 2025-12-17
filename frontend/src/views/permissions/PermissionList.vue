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
          <el-form-item label="权限名称">
            <el-input
              v-model="searchForm.permissionName"
              placeholder="请输入权限名称"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="权限代码">
            <el-input
              v-model="searchForm.permissionCode"
              placeholder="请输入权限代码"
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
          <el-table-column prop="permissionName" label="权限名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="permissionCode" label="权限代码" min-width="200" show-overflow-tooltip />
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
        label-width="80px"
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="权限名称" prop="permissionName">
              <el-input
                v-model="form.permissionName"
                placeholder="请输入权限名称"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="权限代码" prop="permissionCode">
              <el-input
                v-model="form.permissionCode"
                placeholder="请输入权限代码"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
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
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { Search, Refresh, Plus } from '@element-plus/icons-vue'
import { useUserStore } from '@/stores/user'
import { getPermissionList, createPermission, updatePermission, deletePermission } from '@/api/permission'
import type { Permission, PermissionCreateRequest, PermissionUpdateRequest } from '@/types/permission'
import type { PageParams, PageResult } from '@/types/common'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  permissionName: '',
  permissionCode: '',
  status: ''
})

// 表格数据
const tableData = ref<Permission[]>([])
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

// 表单
const formRef = ref<FormInstance>()
const form = reactive<PermissionCreateRequest & { id?: number; status?: string }>({
  permissionName: '',
  permissionCode: '',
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
    { min: 2, max: 50, message: '权限代码长度在2-50位', trigger: 'blur' }
  ]
}

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 获取权限列表
const fetchPermissionList = async () => {
  try {
    loading.value = true
    const response = await getPermissionList({
      current: pagination.current,
      size: pagination.size,
      permissionName: searchForm.permissionName,
      permissionCode: searchForm.permissionCode,
      status: searchForm.status
    })
    
    tableData.value = response.data.records
    pagination.total = response.data.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取权限列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchPermissionList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    permissionName: '',
    permissionCode: '',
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
    ElMessage.success('删除成功')
    fetchPermissionList()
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
      ElMessage.success('更新成功')
    } else {
      // 创建权限
      await createPermission(form as PermissionCreateRequest)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchPermissionList()
  } catch (error: any) {
    ElMessage.error(error.message || '操作失败')
  } finally {
    submitLoading.value = false
  }
}

// 分页大小改变
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  fetchPermissionList()
}

// 当前页改变
const handleCurrentChange = (current: number) => {
  pagination.current = current
  fetchPermissionList()
}

// 初始化
onMounted(() => {
  fetchPermissionList()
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

.table-pagination {
  margin-top: 16px;
  text-align: right;
}

.table-wrapper {
  flex: 1;
  min-height: 260px;
}
</style>