<template>
  <div class="role-management-container">
    <div class="page-header">
      <h2>角色管理</h2>
      <el-button type="primary" @click="showCreateDialog" v-if="hasPermission('role:add')">
        <el-icon><Plus /></el-icon>
        新增角色
      </el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索角色名称或代码"
        clearable
        @keyup.enter="handleSearch"
        style="width: 300px"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      <el-button type="primary" @click="handleSearch">搜索</el-button>
      <el-button @click="resetSearch">重置</el-button>
    </div>

    <el-table :data="roleList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="roleName" label="角色名称" width="150" />
      <el-table-column prop="roleCode" label="角色代码" width="180">
        <template #default="{ row }">
          <el-tag :type="getRoleTagType(row.roleCode)">{{ row.roleCode }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column prop="sortOrder" label="排序" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" fixed="right" width="320">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            size="small"
            @click="showEditDialog(row)"
            v-if="hasPermission('role:edit') && row.roleCode !== 'SUPER_ADMIN'"
          >
            编辑
          </el-button>
          <el-button
            type="warning"
            link
            size="small"
            @click="showPermissionDialog(row)"
            v-if="hasPermission('role:permission-edit')"
          >
            权限分配
          </el-button>
          <el-button
            :type="row.status === 1 ? 'danger' : 'success'"
            link
            size="small"
            @click="handleToggleStatus(row)"
            v-if="hasPermission('role:edit') && row.roleCode !== 'SUPER_ADMIN'"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button
            type="danger"
            link
            size="small"
            @click="handleDelete(row)"
            v-if="hasPermission('role:delete') && row.roleCode !== 'SUPER_ADMIN'"
          >
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadRoleList"
        @current-change="loadRoleList"
      />
    </div>

    <el-dialog
      v-model="createDialogVisible"
      :title="editingRole ? '编辑角色' : '新增角色'"
      width="500px"
    >
      <el-form
        ref="roleFormRef"
        :model="roleForm"
        :rules="roleRules"
        label-width="100px"
      >
        <el-form-item label="角色名称" prop="roleName">
          <el-input
            v-model="roleForm.roleName"
            placeholder="请输入角色名称"
          />
        </el-form-item>
        <el-form-item label="角色代码" prop="roleCode" v-if="!editingRole">
          <el-input
            v-model="roleForm.roleCode"
            placeholder="请输入角色代码（如：ADMIN）"
          />
        </el-form-item>
        <el-form-item label="角色代码" v-else>
          <el-input :value="roleForm.roleCode" disabled />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="roleForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入角色描述"
          />
        </el-form-item>
        <el-form-item label="排序" prop="sortOrder">
          <el-input-number
            v-model="roleForm.sortOrder"
            :min="0"
            :max="100"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="editingRole">
          <el-radio-group v-model="roleForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveRole">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="permissionDialogVisible"
      title="权限分配"
      width="600px"
    >
      <div class="permission-info">
        <p><strong>角色：</strong>{{ currentRole?.roleName }} ({{ currentRole?.roleCode }})</p>
      </div>
      <div class="permission-tree-container">
        <el-tree
          ref="permissionTreeRef"
          :data="permissionTree"
          :props="{ children: 'children', label: 'label' }"
          show-checkbox
          node-key="id"
          :default-checked-keys="checkedPermissionIds"
          :check-strictly="false"
        />
      </div>
      <template #footer>
        <el-button @click="permissionDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSavePermissions">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search } from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  listRoles,
  createRole,
  updateRole,
  deleteRole,
  toggleRoleStatus,
  getPermissionTree,
  getRolePermissions,
  assignPermissions,
} from '@/api/role';

const userStore = useUserStore();

const loading = ref(false);
const searchKeyword = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const roleList = ref([]);

const createDialogVisible = ref(false);
const permissionDialogVisible = ref(false);
const editingRole = ref(null);
const currentRole = ref(null);

const roleFormRef = ref(null);
const permissionTreeRef = ref(null);

const permissionTree = ref([]);
const checkedPermissionIds = ref([]);

const roleForm = reactive({
  roleName: '',
  roleCode: '',
  description: '',
  sortOrder: 0,
  status: 1,
});

const roleRules = {
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 50, message: '角色名称长度为 2 到 50 个字符', trigger: 'blur' },
  ],
  roleCode: [
    { required: true, message: '请输入角色代码', trigger: 'blur' },
    { min: 2, max: 50, message: '角色代码长度为 2 到 50 个字符', trigger: 'blur' },
    { pattern: /^[A-Z_]+$/, message: '角色代码只能包含大写字母和下划线', trigger: 'blur' },
  ],
};

const hasPermission = (permissionCode) => {
  return userStore.hasPermission(permissionCode);
};

const getRoleTagType = (roleCode) => {
  switch (roleCode) {
    case 'SUPER_ADMIN':
      return 'danger';
    case 'ADMIN':
      return 'primary';
    case 'DATA_ADMIN':
      return 'warning';
    default:
      return 'info';
  }
};

const loadRoleList = async () => {
  loading.value = true;
  try {
    const result = await listRoles({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
    });
    roleList.value = result.records || [];
    total.value = result.total || 0;
  } catch (error) {
    ElMessage.error('加载角色列表失败：' + error.message);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  currentPage.value = 1;
  loadRoleList();
};

const resetSearch = () => {
  searchKeyword.value = '';
  currentPage.value = 1;
  loadRoleList();
};

const showCreateDialog = () => {
  editingRole.value = null;
  roleForm.roleName = '';
  roleForm.roleCode = '';
  roleForm.description = '';
  roleForm.sortOrder = 0;
  roleForm.status = 1;
  createDialogVisible.value = true;
};

const showEditDialog = (row) => {
  editingRole.value = row;
  roleForm.roleName = row.roleName;
  roleForm.roleCode = row.roleCode;
  roleForm.description = row.description;
  roleForm.sortOrder = row.sortOrder;
  roleForm.status = row.status;
  createDialogVisible.value = true;
};

const handleSaveRole = async () => {
  const valid = await roleFormRef.value.validate().catch(() => false);
  if (!valid) return;

  try {
    if (editingRole.value) {
      await updateRole(editingRole.value.id, {
        roleName: roleForm.roleName,
        description: roleForm.description,
        sortOrder: roleForm.sortOrder,
        status: roleForm.status,
      });
      ElMessage.success('更新成功');
    } else {
      await createRole({
        roleName: roleForm.roleName,
        roleCode: roleForm.roleCode,
        description: roleForm.description,
        sortOrder: roleForm.sortOrder,
      });
      ElMessage.success('创建成功');
    }
    createDialogVisible.value = false;
    loadRoleList();
  } catch (error) {
    ElMessage.error('操作失败：' + error.message);
  }
};

const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用';
  try {
    await ElMessageBox.confirm(
      `确定要${action}该角色吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    await toggleRoleStatus(row.id);
    ElMessage.success(`${action}成功`);
    loadRoleList();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${action}失败：` + error.message);
    }
  }
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该角色吗？此操作不可恢复。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    await deleteRole(row.id);
    ElMessage.success('删除成功');
    loadRoleList();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + error.message);
    }
  }
};

const showPermissionDialog = async (row) => {
  currentRole.value = row;
  permissionDialogVisible.value = true;
  
  try {
    const [treeData, checkedIds] = await Promise.all([
      getPermissionTree(),
      getRolePermissions(row.id),
    ]);
    permissionTree.value = treeData || [];
    checkedPermissionIds.value = checkedIds || [];
  } catch (error) {
    ElMessage.error('加载权限数据失败：' + error.message);
  }
};

const handleSavePermissions = async () => {
  if (!currentRole.value) return;
  
  const checkedNodes = permissionTreeRef.value.getCheckedNodes(false, true);
  const permissionIds = checkedNodes.map(node => node.id);
  
  try {
    await assignPermissions(currentRole.value.id, permissionIds);
    ElMessage.success('权限分配成功');
    permissionDialogVisible.value = false;
  } catch (error) {
    ElMessage.error('权限分配失败：' + error.message);
  }
};

onMounted(() => {
  loadRoleList();
});
</script>

<style scoped>
.role-management-container {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.permission-info {
  margin-bottom: 16px;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.permission-tree-container {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  padding: 12px;
}
</style>
