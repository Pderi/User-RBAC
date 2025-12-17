<template>
  <div class="page-container">
    <div class="page-header">
      <h2>菜单管理</h2>
      <p>管理系统菜单信息</p>
    </div>
    
    <div class="page-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-form :model="searchForm" inline>
          <el-form-item label="菜单名称">
            <el-input
              v-model="searchForm.menuName"
              placeholder="请输入菜单名称"
              clearable
              style="width: 200px"
            />
          </el-form-item>
          <el-form-item label="菜单代码">
            <el-input
              v-model="searchForm.menuCode"
              placeholder="请输入菜单代码"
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
            v-if="hasPermission('menu_management:create')"
            @click="handleCreate"
          >
            <el-icon><Plus /></el-icon>
            新增菜单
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
          row-key="id"
          :tree-props="{ children: 'children', hasChildren: 'hasChildren' }"
          :default-expand-all="false"
        >
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="menuName" label="菜单名称" min-width="180" show-overflow-tooltip />
          <el-table-column prop="menuCode" label="菜单代码" min-width="180" show-overflow-tooltip />
          <el-table-column prop="path" label="路径" min-width="220" show-overflow-tooltip />
          <el-table-column prop="icon" label="图标" width="100">
            <template #default="{ row }">
              <el-icon v-if="row.icon && isValidIcon(row.icon)">
                <component :is="row.icon" />
              </el-icon>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="sortOrder" label="排序" width="100" />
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
                v-if="hasPermission('menu_management:query')"
                @click="handleView(row)"
              >
                查看
              </el-button>
              <el-button
                type="warning"
                size="small"
                v-if="hasPermission('menu_management:update')"
                @click="handleEdit(row)"
              >
                编辑
              </el-button>
              <el-button
                type="danger"
                size="small"
                v-if="hasPermission('menu_management:delete')"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
    
    <!-- 菜单表单对话框 -->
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
            <el-form-item label="菜单名称" prop="menuName">
              <el-input
                v-model="form.menuName"
                placeholder="请输入菜单名称"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="菜单代码" prop="menuCode">
              <el-input
                v-model="form.menuCode"
                placeholder="请输入菜单代码"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="父菜单" prop="parentId">
              <el-tree-select
                v-model="form.parentId"
                :data="menuTreeData"
                :props="{ value: 'id', label: 'menuName', children: 'children' }"
                placeholder="请选择父菜单"
                clearable
                check-strictly
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="排序" prop="sortOrder">
              <el-input-number
                v-model="form.sortOrder"
                :min="0"
                :max="999"
                placeholder="排序"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        
        <el-form-item label="路径" prop="path">
          <el-input
            v-model="form.path"
            placeholder="请输入菜单路径"
          />
        </el-form-item>
        
        <el-form-item label="图标" prop="icon">
          <el-input
            v-model="form.icon"
            placeholder="请输入图标名称（如：House、User等）"
            @input="validateIconInput"
          />
        </el-form-item>
        
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入菜单描述"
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
import { getMenuList, createMenu, updateMenu, deleteMenu } from '@/api/menu'
import type { Menu, MenuCreateRequest, MenuUpdateRequest } from '@/types/menu'
import type { PageParams, PageResult } from '@/types/common'

const userStore = useUserStore()

// 组件是否已卸载
const isUnmounted = ref(false)

// 搜索表单
const searchForm = reactive({
  menuName: '',
  menuCode: '',
  status: ''
})

// 表格数据
const tableData = ref<Menu[]>([])
const loading = ref(false)

// 对话框
const dialogVisible = ref(false)
const dialogTitle = ref('')
const isEdit = ref(false)
const submitLoading = ref(false)

// 表单
const formRef = ref<FormInstance>()
const form = reactive<MenuCreateRequest & { id?: number; status?: string }>({
  menuName: '',
  menuCode: '',
  parentId: 0,
  path: '',
  icon: '',
  sortOrder: 0,
  description: '',
  status: 'active'
})

// 菜单树数据
const menuTreeData = ref<Menu[]>([])

// 表单验证规则
const formRules: FormRules = {
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { min: 2, max: 50, message: '菜单名称长度在2-50位', trigger: 'blur' }
  ],
  menuCode: [
    { required: true, message: '请输入菜单代码', trigger: 'blur' },
    { min: 2, max: 50, message: '菜单代码长度在2-50位', trigger: 'blur' }
  ],
  path: [
    { required: true, message: '请输入菜单路径', trigger: 'blur' }
  ]
}

// 检查权限
const hasPermission = (permission: string) => {
  return userStore.hasPermission(permission)
}

// 验证图标名称是否有效
const isValidIcon = (iconName: string) => {
  // 检查是否为有效的组件名（不能是纯数字）
  return /^[a-zA-Z][a-zA-Z0-9]*$/.test(iconName) && !/^\d+$/.test(iconName)
}

// 验证图标输入
const validateIconInput = (value: string) => {
  if (value && !isValidIcon(value)) {
    ElMessage.warning('图标名称必须是有效的组件名，不能是纯数字')
  }
}

// 获取菜单列表
const fetchMenuList = async () => {
  try {
    loading.value = true
    const response = await getMenuList({
      current: 1,
      size: 1000,
      menuName: searchForm.menuName,
      menuCode: searchForm.menuCode,
      status: searchForm.status
    })
    
    if (!isUnmounted.value) {
      tableData.value = response.data.records
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      ElMessage.error(error.message || '获取菜单列表失败')
    }
  } finally {
    if (!isUnmounted.value) {
      loading.value = false
    }
  }
}

// 获取菜单树数据
const fetchMenuTree = async () => {
  try {
    const response = await getMenuList({
      current: 1,
      size: 1000,
      status: 'active'
    })
    
    if (!isUnmounted.value) {
      menuTreeData.value = response.data.records
    }
  } catch (error: any) {
    if (!isUnmounted.value) {
      console.error('获取菜单树失败:', error)
    }
  }
}

// 搜索
const handleSearch = () => {
  fetchMenuList()
}

// 重置
const handleReset = () => {
  Object.assign(searchForm, {
    menuName: '',
    menuCode: '',
    status: ''
  })
  handleSearch()
}

// 新增菜单
const handleCreate = () => {
  dialogTitle.value = '新增菜单'
  isEdit.value = false
  Object.assign(form, {
    menuName: '',
    menuCode: '',
    parentId: 0,
    path: '',
    icon: '',
    sortOrder: 0,
    description: '',
    status: 'active'
  })
  dialogVisible.value = true
}

// 查看菜单
const handleView = (row: Menu) => {
  ElMessage.info('查看菜单功能开发中...')
}

// 编辑菜单
const handleEdit = (row: Menu) => {
  dialogTitle.value = '编辑菜单'
  isEdit.value = true
  Object.assign(form, {
    id: row.id,
    menuName: row.menuName,
    menuCode: row.menuCode,
    parentId: row.parentId,
    path: row.path,
    icon: row.icon,
    sortOrder: row.sortOrder,
    description: row.description,
    status: row.status
  })
  dialogVisible.value = true
}

// 删除菜单
const handleDelete = async (row: Menu) => {
  try {
    await ElMessageBox.confirm('确定要删除该菜单吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    await deleteMenu(row.id)
    if (!isUnmounted.value) {
      ElMessage.success('删除成功')
      fetchMenuList()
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
      // 更新菜单
      await updateMenu(form.id!, form as MenuUpdateRequest)
      if (!isUnmounted.value) {
        ElMessage.success('更新成功')
      }
    } else {
      // 创建菜单
      await createMenu(form as MenuCreateRequest)
      if (!isUnmounted.value) {
        ElMessage.success('创建成功')
      }
    }
    
    if (!isUnmounted.value) {
      dialogVisible.value = false
      fetchMenuList()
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
  fetchMenuList()
  fetchMenuTree()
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