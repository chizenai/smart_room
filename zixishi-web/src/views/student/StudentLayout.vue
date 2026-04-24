<template>
  <div class="student-layout">
    <header class="student-header">
      <h1>校园自习室智能预约与座位推荐系统 - 学生端</h1>
      <div class="user-info">
        <div class="points-display">
          <el-icon color="#e6a23c"><Coin /></el-icon>
          <span class="points-text">{{ studyPoints }} 积分</span>
        </div>
        <el-button 
          type="warning" 
          size="small" 
          :icon="Check"
          :disabled="hasChecked"
          @click="handleCheckin"
        >
          {{ hasChecked ? '已签到' : '签到' }}
        </el-button>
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
            <el-menu-item index="/student/study-goals">
              <el-icon><Flag /></el-icon>
              <span>学习目标</span>
            </el-menu-item>
            <el-menu-item index="/student/study-ranking">
              <el-icon><Trophy /></el-icon>
              <span>学习排行榜</span>
            </el-menu-item>
            <el-menu-item index="/student/favorites">
              <el-icon><Star /></el-icon>
              <span>我的收藏</span>
            </el-menu-item>
            <el-menu-item index="/student/points-mall">
              <el-icon><Shop /></el-icon>
              <span>积分商城</span>
            </el-menu-item>
            <el-menu-item index="/student/points-ranking">
              <el-icon><TrendCharts /></el-icon>
              <span>积分排行榜</span>
            </el-menu-item>
            <el-menu-item index="/student/tasks">
              <el-icon><List /></el-icon>
              <span>积分任务</span>
            </el-menu-item>
            <el-menu-item index="/student/achievements">
              <el-icon><Trophy /></el-icon>
              <span>成就展示</span>
            </el-menu-item>
            <el-menu-item index="/student/lottery">
              <el-icon><Gift /></el-icon>
              <span>积分抽奖</span>
            </el-menu-item>
            <el-menu-item index="/student/chat">
              <el-icon><ChatLineSquare /></el-icon>
              <span>消息聊天</span>
            </el-menu-item>
            <el-menu-item index="/student/messages">
              <el-icon><Bell /></el-icon>
              <span>消息中心</span>
              <el-badge v-if="unreadCount > 0" :value="unreadCount" class="menu-badge" />
            </el-menu-item>
            <el-menu-item index="/student/study-groups">
              <el-icon><User /></el-icon>
              <span>学习小组</span>
            </el-menu-item>
            <el-menu-item index="/student/seat-share">
              <el-icon><Share /></el-icon>
              <span>座位分享</span>
            </el-menu-item>
            <el-menu-item index="/student/study-posts">
              <el-icon><ChatDotRound /></el-icon>
              <span>学习动态</span>
            </el-menu-item>
          </el-menu>
        </nav>
      </aside>
      <main class="student-main">
        <router-view />
      </main>
    </div>

    <el-dialog
      v-model="showCheckinDialog"
      title="每日签到"
      width="400px"
      :close-on-click-modal="false"
      :close-on-press-escape="false"
    >
      <div class="checkin-dialog-content">
        <div class="checkin-icon">
          <el-icon color="#e6a23c" size="60"><Present /></el-icon>
        </div>
        <div class="checkin-info">
          <p v-if="hasChecked" class="checked-text">
            今日已签到
          </p>
          <p v-else class="checkin-prompt">
            每日签到可获得 <span class="points-highlight">5 积分</span>
          </p>
          <div class="streak-info" v-if="streakDays > 0">
            <span>连续签到：</span>
            <span class="streak-days">{{ streakDays }} 天</span>
          </div>
          <div class="total-points">
            <span>当前积分：</span>
            <span class="points-value">{{ studyPoints }} 积分</span>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="showCheckinDialog = false" v-if="hasChecked">
          关闭
        </el-button>
        <el-button type="warning" @click="doCheckin" :loading="checkingIn" v-else>
          立即签到
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { OfficeBuilding, Star, Document, Bell, TrendCharts, Trophy, Check, Coin, Present, Shop, Flag, User, Share, ChatDotRound, ChatLineSquare, List, Gift } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';
import { getUnreadCount } from '@/api/notification';
import { getCheckinStatus, doCheckin as doCheckinApi } from '@/api/checkin';

const router = useRouter();
const userStore = useUserStore();
const unreadCount = ref(0);
const hasChecked = ref(false);
const studyPoints = ref(0);
const streakDays = ref(0);
const showCheckinDialog = ref(false);
const checkingIn = ref(false);

const getTodayString = () => {
  const today = new Date();
  return `${today.getFullYear()}-${String(today.getMonth() + 1).padStart(2, '0')}-${String(today.getDate()).padStart(2, '0')}`;
};

const isFirstVisitToday = () => {
  const today = getTodayString();
  const lastVisitDate = localStorage.getItem('lastVisitDate');
  if (lastVisitDate !== today) {
    localStorage.setItem('lastVisitDate', today);
    return true;
  }
  return false;
};

const fetchUnreadCount = async () => {
  if (!userStore.userId) return;
  try {
    const count = await getUnreadCount(userStore.userId);
    unreadCount.value = count;
  } catch (e) {
    console.error('获取未读消息数量失败', e);
  }
};

const fetchCheckinStatus = async () => {
  if (!userStore.userId) return;
  try {
    const status = await getCheckinStatus(userStore.userId);
    hasChecked.value = status.hasChecked;
    studyPoints.value = status.studyPoints || 0;
    streakDays.value = status.streakDays || 0;
  } catch (e) {
    console.error('获取签到状态失败', e);
  }
};

const handleCheckin = () => {
  if (hasChecked.value) {
    ElMessage.info('今日已签到');
    return;
  }
  showCheckinDialog.value = true;
};

const doCheckin = async () => {
  if (!userStore.userId || checkingIn.value) return;
  
  checkingIn.value = true;
  try {
    const result = await doCheckinApi(userStore.userId);
    if (result.success) {
      ElMessage.success(result.message || '签到成功，获得 5 积分');
      hasChecked.value = true;
      studyPoints.value = result.totalPoints || studyPoints.value + 5;
      streakDays.value = result.streakDays || streakDays.value + 1;
      showCheckinDialog.value = false;
    } else {
      ElMessage.error(result.message || '签到失败');
    }
  } catch (e) {
    console.error('签到失败', e);
    ElMessage.error(e.message || '签到失败');
  } finally {
    checkingIn.value = false;
  }
};

const goToMessages = () => {
  router.push('/student/messages');
};

const handleLogout = () => {
  userStore.logout();
  ElMessage.success('退出登录成功');
  router.push('/login');
};

onMounted(() => {
  fetchUnreadCount();
  fetchCheckinStatus();
  
  setInterval(fetchUnreadCount, 30000);
  
  if (isFirstVisitToday()) {
    setTimeout(() => {
      if (!hasChecked.value) {
        showCheckinDialog.value = true;
      }
    }, 500);
  }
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
  height: 60px;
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
  gap: 12px;
}

.points-display {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  background-color: rgba(255, 255, 255, 0.2);
  padding: 0 12px;
  height: 28px;
  line-height: 28px;
  border-radius: 14px;
}

.points-text {
  font-size: 14px;
  font-weight: bold;
  color: #fff;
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
  overflow-y: auto;
}

.student-nav {
  padding: 20px 0;
}

.student-sidebar::-webkit-scrollbar {
  width: 6px;
}

.student-sidebar::-webkit-scrollbar-thumb {
  background-color: rgba(255, 255, 255, 0.3);
  border-radius: 3px;
}

.student-sidebar::-webkit-scrollbar-track {
  background-color: transparent;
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

.checkin-dialog-content {
  text-align: center;
  padding: 20px 0;
}

.checkin-icon {
  margin-bottom: 20px;
}

.checkin-info {
  text-align: center;
}

.checkin-prompt {
  font-size: 16px;
  color: #606266;
  margin-bottom: 16px;
}

.points-highlight {
  color: #e6a23c;
  font-weight: bold;
  font-size: 18px;
}

.checked-text {
  font-size: 18px;
  color: #67c23a;
  font-weight: bold;
  margin-bottom: 16px;
}

.streak-info,
.total-points {
  font-size: 14px;
  color: #909399;
  margin-bottom: 8px;
}

.streak-days,
.points-value {
  color: #409eff;
  font-weight: bold;
}

@media (max-width: 768px) {
  .student-header h1 {
    font-size: 16px;
  }
  
  .user-info {
    gap: 8px;
  }
  
  .points-display {
    display: none;
  }
}
</style>
