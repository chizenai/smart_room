<template>
  <div class="student-layout">
    <header class="student-header">
      <h1>校园自习室智能预约与座位推荐系统 - 学生端</h1>
      <div class="user-info">
        <span class="user-name">{{ userStore?.userInfo?.name || '' }}</span>
        <el-button type="danger" size="small" @click="handleLogout">退出登录</el-button>
      </div>
    </header>
    <div class="student-content">
      <aside class="student-sidebar">
        <nav class="student-nav">
          <el-menu
            default-active="/student/room-list"
            router
            class="student-menu"
          >
            <el-menu-item index="/student/room-list">
              <el-icon><OfficeBuilding /></el-icon>
              <span>自习室列表</span>
            </el-menu-item>
            <el-menu-item index="/student/recommend-seats">
              <el-icon><Star /></el-icon>
              <span>智能推荐</span>
            </el-menu-item>
            <el-menu-item index="/student/history-records">
              <el-icon><Document /></el-icon>
              <span>历史记录</span>
            </el-menu-item>
          </el-menu>
        </nav>
      </aside>
      <main class="student-main">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup>
import { OfficeBuilding, Star, Document } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();

// 退出登录
const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出登录成功');
  router.push('/login');
};
</script>

<style scoped>
.student-layout {
  display: flex;
  flex-direction: column;
  height: 100vh;
}

.student-header {
  background-color: #409eff;
  color: white;
  padding: 0 20px;
  line-height: 60px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.student-header h1 {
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

.student-content {
  display: flex;
  flex: 1;
  overflow: hidden;
}

.student-sidebar {
  width: 200px;
  background-color: #545c64;
  color: white;
}

.student-nav {
  padding: 20px 0;
}

.student-menu {
  background-color: #545c64;
  border-right: none;
}

.student-menu .el-menu-item {
  color: white;
}

.student-menu .el-menu-item.is-active {
  background-color: #409eff;
}

.student-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}
</style>
