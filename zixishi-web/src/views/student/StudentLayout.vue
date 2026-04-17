<template>
  <div class="student-layout">
    <header class="student-header">
      <h1>校园自习室智能预约与座位推荐系统 - 学生端</h1>
      <div class="user-info">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="message-badge">
          <el-button :icon="Bell" circle size="small" @click="goToMessages" />
        </el-badge>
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
            <el-menu-item index="/student/study-stats">
              <el-icon><TrendCharts /></el-icon>
              <span>学习统计</span>
            </el-menu-item>
            <el-menu-item index="/student/study-ranking">
              <el-icon><Trophy /></el-icon>
              <span>学习排行榜</span>
            </el-menu-item>
            <el-menu-item index="/student/favorites">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/student/messages">
              <el-icon><Bell /></el-icon>
              <span>消息中心</span>
              <el-badge v-if="unreadCount > 0" :value="unreadCount" class="menu-badge" />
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
import { ref, onMounted } from 'vue';
import { OfficeBuilding, Star, Document, Bell, TrendCharts, Trophy } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';
import { getUnreadCount } from '@/api/notification';

const router = useRouter();
const userStore = useUserStore();
const unreadCount = ref(0);

// 获取未读消息数量
const fetchUnreadCount = async () => {
  if (!userStore.userId) return;
  try {
    const count = await getUnreadCount(userStore.userId);
    unreadCount.value = count;
  } catch (e) {
    console.error('获取未读消息数量失败', e);
  }
};

// 跳转到消息中心
const goToMessages = () => {
  router.push('/student/messages');
};

// 退出登录
const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出登录成功');
  router.push('/login');
};

// 定时刷新未读消息数量
onMounted(() => {
  fetchUnreadCount();
  // 每30秒刷新一次
  setInterval(fetchUnreadCount, 30000);
});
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

.message-badge {
  margin-right: 8px;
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

.menu-badge {
  margin-left: 8px;
}

.student-main {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #f5f7fa;
}
</style>
