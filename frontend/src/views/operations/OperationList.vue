<template>
  <div class="page-container">
    <div class="page-header">
      <h2>操作管理</h2>
      <p>管理系统操作信息</p>
    </div>
    
    <div class="page-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :model="searchForm" inline>
          <el-form-item label="操作名称">
            <el-input
              v-model="searchForm.operationName"
              placeholder="请输入操作名称"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="操作代码">
            <el-input
              v-model="searchForm.operationCode"
              placeholder="请输入操作代码"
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
            v-if="hasPermission('operation_management:create')"
            @click="handleCreate"
          >
            <el-icon><Plus /></el-icon>
            新增操作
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
          <el-table-column prop="operationName" label="操作名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="operationCode" label="操作代码" min-width="180" show-overflow-tooltip />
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
                v-if="hasPermission('operation_management:query')"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="warning"
                size="small"
                v-if="hasPermission('operation_management:update')"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                size="small"
                v-if="hasPermission('operation_management:delete')"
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
    
    <!-- 操作表单对话框 -->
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
            <el-form-item label="操作名称" prop="operationName">
              <el-input
                v-model="form.operationName"
                placeholder="请输入操作名称"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="操作代码" prop="operationCode">
              <el-input
                v-model="form.operationCode"
                placeholder="请输入操作代码"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入操作描述"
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
import { getOperationList, createOperation, updateOperation, deleteOperation } from '@/api/operation'
import type { Operation, OperationCreateRequest, OperationUpdateRequest } from '@/types/operation'
import type { PageParams, PageResult } from '@/types/common'

const userStore = useUserStore()

// 搜索表单
const searchForm = reactive({
  operationName: '',
  operationCode: '',
  status: ''
})

// 表格数据
const tableData = ref<Operation[]>([])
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
const form = reactive<OperationCreateRequest & { id?: number; status?: string }>({
  operationName: '',
  operationCode: '',
  description: '',
  status: 'active'
})

// 表单验证规则
const formRules: FormRules = {
  operationName: [
    { required: true, message: '请输入操作名称', trigger: 'blur' },
    { min: 2, max: 50, message: '操作名称长度在2-50位', trigger: 'blur' }
  ],
  operationCode: [
    { required: true, message: '请输入操作代码', trigger: 'blur' },
    { min: 2, max: 50, message: '操作代码长度在2-50位', trigger: 'blur' }
  ]
}

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 获取操作列表
const fetchOperationList = async () => {
  try {
    loading.value = true
    const response = await getOperationList({
      current: pagination.current,
      size: pagination.size,
      operationName: searchForm.operationName,
      operationCode: searchForm.operationCode,
      status: searchForm.status
    })
    
    tableData.value = response.data.records
    pagination.total = response.data.total
  } catch (error: any) {
    ElMessage.error(error.message || '获取操作列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  fetchOperationList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    operationName: '',
    operationCode: '',
    status: ''
  })
  handleSearch()
}

// 新增操作
const handleCreate = () => {
  dialogTitle.value = '新增操作'
  isEdit.value = false
  Object.assign(form, {
    operationName: '',
    operationCode: '',
    description: '',
    status: 'active'
  })
  dialogVisible.value = true
}

// 查看操作
const handleView = (row: Operation) => {
  ElMessage.info('查看操作功能开发中...')
}

// 编辑操作
const handleEdit = (row: Operation) => {
  dialogTitle.value = '编辑操作'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    operationName: row.operationName,
    operationCode: row.operationCode,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除操作
const handleDelete = async (row: Operation) => {
  try {
    await ElMessageBox.confirm('确定要删除该操作吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteOperation(row.id)
    ElMessage.success('删除成功')
    fetchOperationList()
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
      // 更新操作
      await updateOperation(form.id!, form as OperationUpdateRequest)
      ElMessage.success('更新成功')
    } else {
      // 创建操作
      await createOperation(form as OperationCreateRequest)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    fetchOperationList()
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
  fetchOperationList()
}

// 当前页改变
const handleCurrentChange = (current: number) => {
  pagination.current = current
  fetchOperationList()
}

// 初始化
onMounted(() => {
  fetchOperationList()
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