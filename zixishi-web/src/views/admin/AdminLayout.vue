<template>
  <div class="admin-layout">
    <header class="admin-header">
      <h1>校园自习室智能预约与座位推荐系统 - 管理端</h1>
      <div class="user-info">
        <span class="user-name">{{ userStore?.userInfo?.name || '' }}</span>
        <span class="user-role" v-if="currentRoleName">{{ currentRoleName }}</span>
        <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
      </div>
    </header>
    <div class="admin-content">
      <aside class="admin-sidebar">
        <nav class="admin-nav">
          <el-menu
            :default-active="activeMenu"
            router
            class="admin-menu"
          >
            <el-menu-item 
              v-if="hasPermission('room:view')"
              index="/admin/room-management"
            >
              <el-icon><OfficeBuilding /></el-icon>
              <span>自习室管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('seat:view')"
              index="/admin/seat-management"
            >
              <el-icon><Monitor /></el-icon>
              <span>座位管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('statistics:view')"
              index="/admin/dashboard"
            >
              <el-icon><TrendCharts /></el-icon>
              <span>数据统计</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('announcement:view')"
              index="/admin/announcements"
            >
              <el-icon><Bell /></el-icon>
              <span>公告管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('violation:view')"
              index="/admin/violations"
            >
              <el-icon><Warning /></el-icon>
              <span>违约管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('points-mall:view')"
              index="/admin/points-mall"
            >
              <el-icon><Present /></el-icon>
              <span>积分商城管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('admin:view')"
              index="/admin/admin-management"
            >
              <el-icon><User /></el-icon>
              <span>账号管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('role:view')"
              index="/admin/role-management"
            >
              <el-icon><UserFilled /></el-icon>
              <span>角色管理</span>
            </el-menu-item>
            <el-menu-item 
              v-if="hasPermission('operation-log:view')"
              index="/admin/operation-logs"
            >
              <el-icon><Document /></el-icon>
              <span>操作日志</span>
            </el-menu-item>
          </el-menu>
        </nav>
      </aside>
      <main class="admin-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { OfficeBuilding, Monitor, TrendCharts, Bell, Warning, Present, User, UserFilled, Key, Document } from '@element-plus/icons-vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';
import { getCurrentAdminInfo } from '@/api/admin';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

const activeMenu = ref('/admin/room-management');

const currentRoleName = computed(() => {
  if (userStore.roles && userStore.roles.length > 0) {
    return userStore.roles[0].roleName;
  }
  return '';
});

const hasPermission = (permissionCode) => {
  return userStore.hasPermission(permissionCode);
};

const loadAdminPermissions = async () => {
  if (userStore.userType === 'ADMIN' && userStore.permissions.length === 0) {
    try {
      const data = await getCurrentAdminInfo();
      userStore.setPermissionData(data);
    } catch (error) {
      console.error('加载权限信息失败:', error);
    }
  }
};

onMounted(() => {
  loadAdminPermissions();
  activeMenu.value = route.path;
});

const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出登录成功');
  router.push('/login');
};
</script>

<style scoped>
.admin-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.admin-header {
  background-color: #409eff;
  color: white;
  padding: 0 20px;
  line-height: 60px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.admin-header h1 {
  margin: 0;
  font-size: 20px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-name {
  font-size: 16px;
  font-weight: bold;
}

.user-role {
  font-size: 12px;
  background-color: rgba(255, 255, 255, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
}

.admin-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.admin-sidebar {
  width: 200px;
  background-color: #545c64;
  color: white;
}

.admin-nav {
  padding: 20px 0;
}

.admin-menu {
  background-color: #545c64;
  border-right: none;
}

.admin-menu .el-menu-item {
  color: white;
}

.admin-menu .el-menu-item.is-active {
  background-color: #409eff;
}

.admin-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}
</style>
