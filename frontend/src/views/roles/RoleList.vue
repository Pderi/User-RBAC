<template>
  <div class="page-container">
    <div class="page-header">
      <h2>角色管理</h2>
      <p>管理系统角色信息</p>
    </div>
    
    <div class="page-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :model="searchForm" inline>
          <el-form-item label="角色名称">
            <el-input
              v-model="searchForm.roleName"
              placeholder="请输入角色名称"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="角色代码">
            <el-input
              v-model="searchForm.roleCode"
              placeholder="请输入角色代码"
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
      <div class="action-bar">
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          新增角色
        </el-button>
        <el-button type="warning" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
        <el-button type="danger" :disabled="selectedRows.length === 0" @click="handleBatchDelete">
          <el-icon><Delete /></el-icon>
          批量删除
        </el-button>
      </div>

      <!-- 表格 -->
      <div class="table-wrapper">
        <el-table
          v-loading="loading"
          :data="tableData"
          stripe
          style="width: 100%"
          height="100%"
          @selection-change="handleSelectionChange"
        >
          <el-table-column type="selection" width="55" />
          <el-table-column prop="roleName" label="角色名称" min-width="120" />
          <el-table-column prop="roleCode" label="角色代码" min-width="120" />
          <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="row.status === 'active' ? 'success' : 'danger'">
                {{ row.status === 'active' ? '激活' : '禁用' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="userCount" label="用户数量" width="100" />
          <el-table-column prop="createdAt" label="创建时间" width="180">
            <template #default="{ row }">
              {{ formatDate(row.createdAt) }}
            </template>
          </el-table-column>
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">
                编辑
              </el-button>
              <el-button type="success" size="small" @click="handleAssignPermissions(row)">
                分配权限
              </el-button>
              <el-button type="info" size="small" @click="handleViewUsers(row)">
                查看用户
              </el-button>
              <el-button type="warning" size="small" @click="handleToggleStatus(row)">
                {{ row.status === 'active' ? '禁用' : '启用' }}
              </el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>

      <!-- 分页 -->
      <div class="pagination">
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

    <!-- 新增/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑角色' : '新增角色'"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input v-model="form.roleName" placeholder="请输入角色名称" />
        </el-form-item>
        <el-form-item label="角色代码" prop="roleCode">
          <el-input v-model="form.roleCode" placeholder="请输入角色代码" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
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
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 权限分配对话框 -->
    <el-dialog
      v-model="permissionDialogVisible"
      title="分配权限"
      width="800px"
      @close="handlePermissionDialogClose"
    >
      <div class="permission-tree">
        <el-tree
          ref="permissionTreeRef"
          :data="permissionTreeData"
          :props="treeProps"
          show-checkbox
          node-key="id"
          :default-checked-keys="checkedPermissions"
          @check="handlePermissionCheck"
        />
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePermissionSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Refresh, Plus, Delete } from '@element-plus/icons-vue'
import { roleApi } from '@/api/role'
import { getAllMenus } from '@/api/menu'
import type { Role, RoleCreateRequest, RoleUpdateRequest, Permission } from '@/types/role'

// 搜索表单
const searchForm = reactive({
  roleName: '',
  roleCode: '',
  status: ''
})

// 表格数据
const tableData = ref<Role[]>([])
const loading = ref(false)
const selectedRows = ref<Role[]>([])

// 分页
const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

// 对话框
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref()

// 表单数据
const form = reactive<RoleCreateRequest>({
  roleName: '',
  roleCode: '',
  description: '',
  status: 'active'
})

// 表单验证规则
const rules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' }
  ],
  roleCode: [
    { required: true, message: '请输入角色代码', trigger: 'blur' }
  ],
  status: [
    { required: true, message: '请选择状态', trigger: 'change' }
  ]
}

// 权限分配对话框
const permissionDialogVisible = ref(false)
const permissionTreeRef = ref()
const permissionTreeData = ref([])
const checkedPermissions = ref<number[]>([])
const currentRoleId = ref<number | null>(null)

// 树形组件属性
const treeProps = {
  children: 'children',
  label: 'name'
}

// 格式化日期
const formatDate = (date: string) => {
  return new Date(date).toLocaleString('zh-CN')
}

// 获取角色列表
const getRoleList = async () => {
  try {
    loading.value = true
    const response = await roleApi.getRolePage({
      current: pagination.current,
      size: pagination.size,
      roleName: searchForm.roleName,
      roleCode: searchForm.roleCode,
      status: searchForm.status
    })
    
    tableData.value = response.data.records
    pagination.total = response.data.total
  } catch (error) {
    console.error('获取角色列表失败:', error)
    ElMessage.error('获取角色列表失败')
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  pagination.current = 1
  getRoleList()
}

// 重置
const handleReset = () => {
  searchForm.roleName = ''
  searchForm.roleCode = ''
  searchForm.status = ''
  pagination.current = 1
  getRoleList()
}

// 新增
const handleAdd = () => {
  isEdit.value = false
  dialogVisible.value = true
  resetForm()
}

// 编辑
const handleEdit = (row: Role) => {
  isEdit.value = true
  dialogVisible.value = true
  Object.assign(form, row)
}

// 删除
const handleDelete = async (row: Role) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色 "${row.roleName}" 吗？`,
      '确认删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await roleApi.deleteRole(row.id!)
    ElMessage.success('删除成功')
    getRoleList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除角色失败:', error)
      ElMessage.error('删除失败')
    }
  }
}

// 分配权限
const handleAssignPermissions = async (row: Role) => {
  currentRoleId.value = row.id!
  permissionDialogVisible.value = true
  
  try {
    // 获取菜单数据和角色权限
    const [menuResponse, rolePermissionResponse] = await Promise.all([
      getAllMenus(),
      roleApi.getRolePermissions(row.id!)
    ])
    
    // 构建权限树数据
    const menuData = menuResponse.data || []
    const rolePermissions = rolePermissionResponse.data || []
    
    // 定义操作类型
    const operationTypes = [
      { code: 'query', name: '查询' },
      { code: 'create', name: '创建' },
      { code: 'update', name: '更新' },
      { code: 'delete', name: '删除' },
      { code: 'export', name: '导出' },
      { code: 'print', name: '打印' }
    ]
    
    // 构建树形结构
    const treeData = menuData.map(menu => ({
      id: menu.id,
      name: menu.menuName,
      type: 'menu',
      children: operationTypes.map(operation => ({
        id: `${menu.id}-${operation.code}`,
        name: operation.name,
        type: 'operation',
        menuId: menu.id,
        operationCode: operation.code
      }))
    }))
    
    permissionTreeData.value = treeData
    
    // 设置已选中的权限
    const checkedKeys = rolePermissions.map(perm => `${perm.menuId}-${perm.operationCode}`)
    checkedPermissions.value = checkedKeys
  } catch (error) {
    console.error('获取权限数据失败:', error)
    ElMessage.error('获取权限数据失败')
  }
}

// 批量删除
const handleBatchDelete = async () => {
  if (selectedRows.value.length === 0) {
    ElMessage.warning('请选择要删除的角色')
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除选中的 ${selectedRows.value.length} 个角色吗？`,
      '确认批量删除',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const ids = selectedRows.value.map(row => row.id!)
    await roleApi.batchDeleteRoles(ids)
    ElMessage.success('批量删除成功')
    getRoleList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('批量删除失败:', error)
      ElMessage.error('批量删除失败')
    }
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    await formRef.value.validate()
    
    if (isEdit.value) {
      await roleApi.updateRole(form.id!, form as RoleUpdateRequest)
      ElMessage.success('更新成功')
    } else {
      await roleApi.createRole(form as RoleCreateRequest)
      ElMessage.success('创建成功')
    }
    
    dialogVisible.value = false
    getRoleList()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败')
  }
}

// 权限检查
const handlePermissionCheck = (data: any, checked: any) => {
  console.log('权限选择变化:', data, checked)
}

// 提交权限分配
const handlePermissionSubmit = async () => {
  try {
    const checkedKeys = (permissionTreeRef.value?.getCheckedKeys() || []) as Array<string | number>
    
    // 解析选中的权限
    const menuIds: number[] = []
    const operationCodes: string[] = []
    
    checkedKeys.forEach((key) => {
      const keyStr = String(key)
      if (keyStr.includes('-')) {
        const [menuId, operationCode] = keyStr.split('-')
        const menuIdNum = parseInt(menuId)
        if (!menuIds.includes(menuIdNum)) {
          menuIds.push(menuIdNum)
        }
        if (!operationCodes.includes(operationCode)) {
          operationCodes.push(operationCode)
        }
      }
    })
    
    await roleApi.assignRolePermissions(currentRoleId.value!, {
      menuIds,
      operationCodes
    })
    
    ElMessage.success('权限分配成功')
    permissionDialogVisible.value = false
  } catch (error) {
    console.error('权限分配失败:', error)
    ElMessage.error('权限分配失败')
  }
}

// 重置表单
const resetForm = () => {
  Object.assign(form, {
    roleName: '',
    roleCode: '',
    description: '',
    status: 'active'
  })
  formRef.value?.resetFields()
}

// 关闭对话框
const handleDialogClose = () => {
  resetForm()
}

// 关闭权限分配对话框
const handlePermissionDialogClose = () => {
  currentRoleId.value = null
  checkedPermissions.value = []
  permissionTreeData.value = []
}

// 选择变化
const handleSelectionChange = (selection: Role[]) => {
  selectedRows.value = selection
}

// 分页大小变化
const handleSizeChange = (size: number) => {
  pagination.size = size
  pagination.current = 1
  getRoleList()
}

// 当前页变化
const handleCurrentChange = (current: number) => {
  pagination.current = current
  getRoleList()
}

// 刷新数据
const handleRefresh = () => {
  getRoleList()
}

// 查看角色用户
const handleViewUsers = (row: Role) => {
  ElMessage.info(`查看角色 "${row.roleName}" 的用户列表功能开发中...`)
}

// 切换角色状态
const handleToggleStatus = async (row: Role) => {
  try {
    const newStatus = row.status === 'active' ? 'inactive' : 'active'
    const action = newStatus === 'active' ? '启用' : '禁用'
    
    await ElMessageBox.confirm(
      `确定要${action}角色 "${row.roleName}" 吗？`,
      `确认${action}`,
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    await roleApi.updateRole(row.id!, {
      ...row,
      status: newStatus
    })
    
    ElMessage.success(`${action}成功`)
    getRoleList()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('状态切换失败:', error)
      ElMessage.error('状态切换失败')
    }
  }
}

// 初始化
onMounted(() => {
  getRoleList()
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
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.action-bar {
  margin-bottom: 20px;
}

.pagination {
  margin-top: 20px;
  text-align: right;
}

.table-wrapper {
  flex: 1;
  min-height: 260px;
}

.permission-tree {
  max-height: 400px;
  overflow-y: auto;
}
</style>