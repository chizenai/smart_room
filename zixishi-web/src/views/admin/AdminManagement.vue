<template>
  <div class="admin-management-container">
    <div class="page-header">
      <h2>账号管理</h2>
      <el-button type="primary" @click="showCreateDialog" v-if="hasPermission('admin:add')">
        <el-icon><Plus /></el-icon>
        新增管理员
      </el-button>
    </div>

    <div class="search-bar">
      <el-input
        v-model="searchKeyword"
        placeholder="搜索用户名或姓名"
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

    <el-table :data="adminList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="username" label="用户名" width="150" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="role" label="角色" width="150">
        <template #default="{ row }">
          <el-tag :type="getRoleTagType(row.role)">{{ getRoleName(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'">
            {{ row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" fixed="right" width="280">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            size="small"
            @click="showEditDialog(row)"
            v-if="hasPermission('admin:edit')"
          >
            编辑
          </el-button>
          <el-button
            type="warning"
            link
            size="small"
            @click="showResetPasswordDialog(row)"
            v-if="hasPermission('admin:reset-password')"
          >
            重置密码
          </el-button>
          <el-button
            :type="row.status === 1 ? 'danger' : 'success'"
            link
            size="small"
            @click="handleToggleStatus(row)"
            v-if="hasPermission('admin:toggle-status')"
          >
            {{ row.status === 1 ? '禁用' : '启用' }}
          </el-button>
          <el-button
            type="danger"
            link
            size="small"
            @click="handleDelete(row)"
            v-if="hasPermission('admin:delete') && !isCurrentUser(row.id)"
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
        @size-change="loadAdminList"
        @current-change="loadAdminList"
      />
    </div>

    <el-dialog
      v-model="createDialogVisible"
      :title="editingAdmin ? '编辑管理员' : '新增管理员'"
      width="500px"
    >
      <el-form
        ref="adminFormRef"
        :model="adminForm"
        :rules="adminRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input
            v-model="adminForm.username"
            placeholder="请输入用户名"
            :disabled="!!editingAdmin"
          />
        </el-form-item>
        <el-form-item
          label="密码"
          prop="password"
          v-if="!editingAdmin"
        >
          <el-input
            v-model="adminForm.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="姓名" prop="name">
          <el-input
            v-model="adminForm.name"
            placeholder="请输入姓名"
          />
        </el-form-item>
        <el-form-item label="角色" prop="roleCode">
          <el-select
            v-model="adminForm.roleCode"
            placeholder="请选择角色"
            style="width: 100%"
          >
            <el-option
              v-for="role in roleOptions"
              :key="role.code"
              :label="role.name"
              :value="role.code"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="editingAdmin">
          <el-radio-group v-model="adminForm.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSaveAdmin">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="resetPasswordDialogVisible"
      title="重置密码"
      width="400px"
    >
      <el-form
        ref="resetPasswordFormRef"
        :model="resetPasswordForm"
        :rules="resetPasswordRules"
        label-width="80px"
      >
        <el-form-item label="用户名">
          <el-input :value="resetPasswordForm.username" disabled />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input
            v-model="resetPasswordForm.newPassword"
            type="password"
            placeholder="请输入新密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="resetPasswordForm.confirmPassword"
            type="password"
            placeholder="请确认新密码"
            show-password
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetPasswordDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleResetPassword">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search } from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  listAdmins,
  createAdmin,
  updateAdmin,
  resetPassword,
  toggleAdminStatus,
  deleteAdmin,
} from '@/api/admin';

const userStore = useUserStore();

const loading = ref(false);
const searchKeyword = ref('');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const adminList = ref([]);

const createDialogVisible = ref(false);
const resetPasswordDialogVisible = ref(false);
const editingAdmin = ref(null);

const adminFormRef = ref(null);
const resetPasswordFormRef = ref(null);

const roleOptions = [
  { code: 'SUPER_ADMIN', name: '超级管理员' },
  { code: 'ADMIN', name: '普通管理员' },
  { code: 'DATA_ADMIN', name: '数据管理员' },
];

const adminForm = reactive({
  username: '',
  password: '',
  name: '',
  roleCode: 'ADMIN',
  status: 1,
});

const resetPasswordForm = reactive({
  adminId: null,
  username: '',
  newPassword: '',
  confirmPassword: '',
});

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== resetPasswordForm.newPassword) {
    callback(new Error('两次输入的密码不一致'));
  } else {
    callback();
  }
};

const adminRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 2, max: 20, message: '用户名长度为 2 到 20 个字符', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 个字符', trigger: 'blur' },
  ],
  name: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
  ],
  roleCode: [
    { required: true, message: '请选择角色', trigger: 'change' },
  ],
};

const resetPasswordRules = {
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度为 6 到 20 个字符', trigger: 'blur' },
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' },
  ],
};

const hasPermission = (permissionCode) => {
  return userStore.hasPermission(permissionCode);
};

const isCurrentUser = (adminId) => {
  return userStore.userId === adminId;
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

const getRoleName = (roleCode) => {
  const role = roleOptions.find(r => r.code === roleCode);
  return role ? role.name : roleCode;
};

const loadAdminList = async () => {
  loading.value = true;
  try {
    const result = await listAdmins({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
    });
    adminList.value = result.records || [];
    total.value = result.total || 0;
  } catch (error) {
    ElMessage.error('加载管理员列表失败：' + error.message);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  currentPage.value = 1;
  loadAdminList();
};

const resetSearch = () => {
  searchKeyword.value = '';
  currentPage.value = 1;
  loadAdminList();
};

const showCreateDialog = () => {
  editingAdmin.value = null;
  adminForm.username = '';
  adminForm.password = '';
  adminForm.name = '';
  adminForm.roleCode = 'ADMIN';
  adminForm.status = 1;
  createDialogVisible.value = true;
};

const showEditDialog = (row) => {
  editingAdmin.value = row;
  adminForm.username = row.username;
  adminForm.name = row.name;
  adminForm.roleCode = row.role;
  adminForm.status = row.status;
  createDialogVisible.value = true;
};

const showResetPasswordDialog = (row) => {
  resetPasswordForm.adminId = row.id;
  resetPasswordForm.username = row.username;
  resetPasswordForm.newPassword = '';
  resetPasswordForm.confirmPassword = '';
  resetPasswordDialogVisible.value = true;
};

const handleSaveAdmin = async () => {
  const valid = await adminFormRef.value.validate().catch(() => false);
  if (!valid) return;

  try {
    if (editingAdmin.value) {
      await updateAdmin(editingAdmin.value.id, {
        name: adminForm.name,
        roleCode: adminForm.roleCode,
        status: adminForm.status,
      });
      ElMessage.success('更新成功');
    } else {
      await createAdmin({
        username: adminForm.username,
        password: adminForm.password,
        name: adminForm.name,
        roleCode: adminForm.roleCode,
      });
      ElMessage.success('创建成功');
    }
    createDialogVisible.value = false;
    loadAdminList();
  } catch (error) {
    ElMessage.error('操作失败：' + error.message);
  }
};

const handleResetPassword = async () => {
  const valid = await resetPasswordFormRef.value.validate().catch(() => false);
  if (!valid) return;

  try {
    await resetPassword(resetPasswordForm.adminId, resetPasswordForm.newPassword);
    ElMessage.success('密码重置成功');
    resetPasswordDialogVisible.value = false;
  } catch (error) {
    ElMessage.error('密码重置失败：' + error.message);
  }
};

const handleToggleStatus = async (row) => {
  const action = row.status === 1 ? '禁用' : '启用';
  try {
    await ElMessageBox.confirm(
      `确定要${action}该管理员账号吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    await toggleAdminStatus(row.id);
    ElMessage.success(`${action}成功`);
    loadAdminList();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error(`${action}失败：` + error.message);
    }
  }
};

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除该管理员账号吗？此操作不可恢复。',
      '警告',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      }
    );
    await deleteAdmin(row.id);
    ElMessage.success('删除成功');
    loadAdminList();
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败：' + error.message);
    }
  }
};

onMounted(() => {
  loadAdminList();
});
</script>

<style scoped>
.admin-management-container {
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
</style>
