<template>
  <div class="study-ranking-page">
    <h2 class="page-title">学习排行榜</h2>
    
    <!-- 切换标签 -->
    <div class="period-tabs">
      <el-radio-group v-model="period" size="large" @change="fetchRanking">
        <el-radio-button value="week">本周</el-radio-button>
        <el-radio-button value="month">本月</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 前三名展示 -->
    <div class="top-three" v-if="rankingList.length > 0">
      <div 
        class="top-item second" 
        v-if="rankingList[1]"
        :class="{ 'current-user': isCurrentUser(rankingList[1]) }"
      >
        <div class="medal silver">🥈</div>
        <div class="avatar-placeholder">{{ getInitials(rankingList[1].name) }}</div>
        <div class="user-name">{{ rankingList[1].name }}</div>
        <div class="study-time">{{ formatMinutes(rankingList[1].totalMinutes) }}</div>
        <div class="study-days">{{ rankingList[1].studyDays }} 天</div>
      </div>
      
      <div 
        class="top-item first"
        :class="{ 'current-user': rankingList[0] && isCurrentUser(rankingList[0]) }"
      >
        <div class="medal gold">🥇</div>
        <div class="avatar-placeholder first-avatar">{{ rankingList[0] ? getInitials(rankingList[0].name) : '' }}</div>
        <div class="user-name">{{ rankingList[0]?.name }}</div>
        <div class="study-time">{{ formatMinutes(rankingList[0]?.totalMinutes) }}</div>
        <div class="study-days">{{ rankingList[0]?.studyDays }} 天</div>
      </div>
      
      <div 
        class="top-item third"
        v-if="rankingList[2]"
        :class="{ 'current-user': isCurrentUser(rankingList[2]) }"
      >
        <div class="medal bronze">🥉</div>
        <div class="avatar-placeholder">{{ getInitials(rankingList[2].name) }}</div>
        <div class="user-name">{{ rankingList[2].name }}</div>
        <div class="study-time">{{ formatMinutes(rankingList[2].totalMinutes) }}</div>
        <div class="study-days">{{ rankingList[2].studyDays }} 天</div>
      </div>
    </div>

    <!-- 排行榜列表 -->
    <el-card class="ranking-card">
      <template #header>
        <span>完整排行</span>
      </template>
      
      <el-table :data="rankingList" style="width: 100%" v-loading="loading" :row-class-name="tableRowClassName">
        <el-table-column prop="rank" label="排名" width="80" align="center">
          <template #default="scope">
            <span v-if="scope.$index < 3" class="rank-medal">
              <span v-if="scope.$index === 0">🥇</span>
              <span v-else-if="scope.$index === 1">🥈</span>
              <span v-else-if="scope.$index === 2">🥉</span>
            </span>
            <span v-else class="rank-number">{{ scope.$index + 1 }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="姓名" width="150">
          <template #default="scope">
            <div class="user-info-cell">
              <div class="small-avatar">{{ getInitials(scope.row.name) }}</div>
              <span>{{ scope.row.name }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="学习时长">
          <template #default="scope">
            <span class="time-text">{{ formatMinutes(scope.row.totalMinutes) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="学习天数" width="120" align="center">
          <template #default="scope">
            <span class="days-text">{{ scope.row.studyDays }} 天</span>
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="rankingList.length === 0 && !loading" description="暂无排行数据" />
    </el-card>

    <!-- 当前用户排名卡片 -->
    <el-card class="my-rank-card" v-if="myRankInfo">
      <template #header>
        <span>我的排名</span>
      </template>
      <div class="my-rank-info">
        <div class="rank-badge">
          <span class="rank-value">{{ myRankInfo.rank > 0 ? myRankInfo.rank : '未上榜' }}</span>
        </div>
        <div class="my-stats">
          <div class="stat-item">
            <span class="stat-label">学习时长</span>
            <span class="stat-value">{{ formatMinutes(myRankInfo.totalMinutes) }}</span>
          </div>
          <div class="stat-item">
            <span class="stat-label">学习天数</span>
            <span class="stat-value">{{ myRankInfo.studyDays }} 天</span>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { getStudyRanking } from '@/api/studyRecord';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();
const period = ref('week');
const rankingList = ref([]);
const loading = ref(false);

const getDateRange = () => {
  const now = new Date();
  let start, end;
  
  if (period.value === 'week') {
    const day = now.getDay();
    const diff = now.getDate() - day + (day === 0 ? -6 : 1);
    start = new Date(now.setDate(diff));
    end = new Date();
  } else {
    start = new Date(now.getFullYear(), now.getMonth(), 1);
    end = new Date();
  }
  
  return {
    startDate: formatDate(start),
    endDate: formatDate(end)
  };
};

const formatDate = (date) => {
  const year = date.getFullYear();
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${year}-${month}-${day}`;
};

const formatMinutes = (minutes) => {
  if (!minutes) return '0分钟';
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  if (hours > 0) {
    return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`;
  }
  return `${mins}分钟`;
};

const getInitials = (name) => {
  if (!name) return '?';
  return name.charAt(0);
};

const isCurrentUser = (item) => {
  if (!item || !userStore.userId) return false;
  return String(item.studentId) === String(userStore.userId);
};

const tableRowClassName = ({ row }) => {
  if (isCurrentUser(row)) {
    return 'current-user-row';
  }
  return '';
};

const myRankInfo = computed(() => {
  if (!userStore.userId || !rankingList.value.length) return null;
  
  const myIndex = rankingList.value.findIndex(item => item.studentId === userStore.userId);
  if (myIndex === -1) {
    return { rank: 0, totalMinutes: 0, studyDays: 0 };
  }
  
  return {
    rank: myIndex + 1,
    totalMinutes: rankingList.value[myIndex].totalMinutes,
    studyDays: rankingList.value[myIndex].studyDays
  };
});

const fetchRanking = async () => {
  loading.value = true;
  try {
    const { startDate, endDate } = getDateRange();
    const data = await getStudyRanking(startDate, endDate, 50);
    rankingList.value = data || [];
  } catch (e) {
    console.error('获取排行榜失败', e);
    rankingList.value = [];
  } finally {
    loading.value = false;
  }
};

onMounted(() => {
  fetchRanking();
});
</script>

<style scoped>
.study-ranking-page {
  padding: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 20px;
}

.period-tabs {
  margin-bottom: 20px;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 30px;
  padding: 30px 0;
}

.top-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  border-radius: 12px;
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.top-item:hover {
  transform: translateY(-5px);
}

.top-item.current-user {
  border: 2px solid #409eff;
  background: linear-gradient(135deg, #ecf5ff, #fff);
}

.top-item.first {
  order: 2;
}

.top-item.second {
  order: 1;
}

.top-item.third {
  order: 3;
}

.medal {
  font-size: 32px;
  margin-bottom: 10px;
}

.avatar-placeholder {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #67c23a);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 10px;
}

.avatar-placeholder.first-avatar {
  width: 80px;
  height: 80px;
  font-size: 32px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.study-time {
  font-size: 14px;
  color: #409eff;
  font-weight: 600;
}

.study-days {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.ranking-card {
  margin-bottom: 20px;
}

.rank-medal {
  font-size: 20px;
}

.rank-number {
  font-size: 16px;
  font-weight: 600;
  color: #606266;
}

.user-info-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.small-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #67c23a);
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 14px;
  font-weight: bold;
}

.time-text {
  font-weight: 600;
  color: #409eff;
}

.days-text {
  color: #606266;
}

.my-rank-card {
  background: linear-gradient(135deg, #ecf5ff, #f0f9eb);
}

.my-rank-info {
  display: flex;
  align-items: center;
  gap: 30px;
}

.rank-badge {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #409eff, #67c23a);
  display: flex;
  align-items: center;
  justify-content: center;
}

.rank-value {
  font-size: 28px;
  font-weight: bold;
  color: white;
}

.my-stats {
  display: flex;
  gap: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

:deep(.el-table__row.current-user-row) {
  background-color: #ecf5ff !important;
}

:deep(.el-table__row.current-user-row:hover > td) {
  background-color: #d9ecff !important;
}

@media (max-width: 768px) {
  .top-three {
    flex-direction: column;
    align-items: center;
  }
  
  .top-item.first {
    order: 1;
  }
  
  .my-rank-info {
    flex-direction: column;
    align-items: center;
  }
  
  .my-stats {
    gap: 20px;
  }
}
</style>
