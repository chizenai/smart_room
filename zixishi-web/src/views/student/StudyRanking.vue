<template>
  <div class="study-ranking-page">
    <h2 class="page-title">学习排行榜</h2>
    
    <!-- 切换按钮 -->
    <div class="period-switch">
      <el-radio-group v-model="period" size="large" @change="fetchRanking">
        <el-radio-button label="week">本周排行</el-radio-button>
        <el-radio-button label="month">本月排行</el-radio-button>
      </el-radio-group>
    </div>
    
    <!-- 前三名展示 -->
    <div class="top-three" v-if="rankingList.length > 0">
      <div class="top-item second" v-if="rankingList[1]" @click="scrollToRank(2)">
        <div class="medal silver">
          <el-icon size="32"><Trophy /></el-icon>
        </div>
        <div class="avatar-wrapper">
          <el-avatar :size="60" :src="rankingList[1].avatarUrl">
            {{ rankingList[1].studentName?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="info">
          <div class="name">{{ rankingList[1].studentName }}</div>
          <div class="duration">{{ formatMinutes(rankingList[1].totalMinutes) }}</div>
          <div class="days">{{ rankingList[1].totalDays }} 天</div>
        </div>
        <div class="rank-badge">2</div>
      </div>
      
      <div class="top-item first" v-if="rankingList[0]" @click="scrollToRank(1)">
        <div class="medal gold">
          <el-icon size="40"><Trophy /></el-icon>
        </div>
        <div class="avatar-wrapper">
          <el-avatar :size="80" :src="rankingList[0].avatarUrl">
            {{ rankingList[0].studentName?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="info">
          <div class="name">{{ rankingList[0].studentName }}</div>
          <div class="duration">{{ formatMinutes(rankingList[0].totalMinutes) }}</div>
          <div class="days">{{ rankingList[0].totalDays }} 天</div>
        </div>
        <div class="rank-badge">1</div>
      </div>
      
      <div class="top-item third" v-if="rankingList[2]" @click="scrollToRank(3)">
        <div class="medal bronze">
          <el-icon size="28"><Trophy /></el-icon>
        </div>
        <div class="avatar-wrapper">
          <el-avatar :size="50" :src="rankingList[2].avatarUrl">
            {{ rankingList[2].studentName?.charAt(0) }}
          </el-avatar>
        </div>
        <div class="info">
          <div class="name">{{ rankingList[2].studentName }}</div>
          <div class="duration">{{ formatMinutes(rankingList[2].totalMinutes) }}</div>
          <div class="days">{{ rankingList[2].totalDays }} 天</div>
        </div>
        <div class="rank-badge">3</div>
      </div>
    </div>
    
    <!-- 当前用户排名卡片 -->
    <div class="my-ranking-card" v-if="myRanking">
      <div class="my-ranking-header">
        <span>我的排名</span>
        <el-tag :type="myRanking.rank <= 3 ? 'success' : 'primary'" size="large">
          第 {{ myRanking.rank }} 名
        </el-tag>
      </div>
      <div class="my-ranking-content">
        <el-avatar :size="50" :src="myRanking.avatarUrl">
          {{ myRanking.studentName?.charAt(0) }}
        </el-avatar>
        <div class="my-info">
          <div class="my-name">{{ myRanking.studentName }}</div>
          <div class="my-stats">
            <span class="stat-item">
              <el-icon><Timer /></el-icon>
              {{ formatMinutes(myRanking.totalMinutes) }}
            </span>
            <span class="stat-item">
              <el-icon><Calendar /></el-icon>
              {{ myRanking.totalDays }} 天
            </span>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 排行榜列表 -->
    <el-card class="ranking-list-card">
      <template #header>
        <span>完整排行</span>
        <span class="ranking-count">共 {{ rankingList.length }} 人</span>
      </template>
      
      <el-table 
        :data="rankingList" 
        style="width: 100%"
        :row-class-name="getRowClassName"
        v-loading="loading"
      >
        <el-table-column prop="rank" label="排名" width="100" align="center">
          <template #default="scope">
            <div class="rank-cell">
              <span v-if="scope.row.rank === 1" class="medal-badge gold">
                <el-icon><Trophy /></el-icon>
              </span>
              <span v-else-if="scope.row.rank === 2" class="medal-badge silver">
                <el-icon><Trophy /></el-icon>
              </span>
              <span v-else-if="scope.row.rank === 3" class="medal-badge bronze">
                <el-icon><Trophy /></el-icon>
              </span>
              <span v-else class="normal-rank">{{ scope.row.rank }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="姓名" width="150">
          <template #default="scope">
            <div class="name-cell">
              <el-avatar :size="36" :src="scope.row.avatarUrl">
                {{ scope.row.studentName?.charAt(0) }}
              </el-avatar>
              <span class="user-name">{{ scope.row.studentName }}</span>
            </div>
          </template>
        </el-table-column>
        
        <el-table-column label="学习时长" width="150" align="center">
          <template #default="scope">
            <span class="duration-text">{{ formatMinutes(scope.row.totalMinutes) }}</span>
          </template>
        </el-table-column>
        
        <el-table-column label="学习天数" width="120" align="center">
          <template #default="scope">
            <el-tag size="small" :type="getDaysTagType(scope.row.totalDays)">
              {{ scope.row.totalDays }} 天
            </el-tag>
          </template>
        </el-table-column>
        
        <el-table-column label="学习进度" align="center">
          <template #default="scope">
            <el-progress 
              :percentage="Math.min(100, scope.row.totalMinutes / maxMinutes * 100)" 
              :color="getProgressColor(scope.row.totalMinutes)"
              :stroke-width="10"
              :show-text="false"
            />
          </template>
        </el-table-column>
      </el-table>
      
      <el-empty v-if="!loading && rankingList.length === 0" description="暂无学习数据" />
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue';
import { Trophy, Timer, Calendar } from '@element-plus/icons-vue';
import { getStudyRanking } from '@/api/studyRecord';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();
const period = ref('week');
const rankingList = ref([]);
const loading = ref(false);

const maxMinutes = computed(() => {
  if (rankingList.value.length > 0) {
    return rankingList.value[0].totalMinutes || 1;
  }
  return 1;
});

const myRanking = computed(() => {
  if (!userStore.userId) return null;
  return rankingList.value.find(item => item.studentId === userStore.userId);
});

const formatMinutes = (minutes) => {
  if (!minutes) return '0分钟';
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  if (hours > 0) {
    return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`;
  }
  return `${mins}分钟`;
};

const getProgressColor = (minutes) => {
  const percent = minutes / maxMinutes.value;
  if (percent >= 0.8) return '#67c23a';
  if (percent >= 0.5) return '#409eff';
  if (percent >= 0.3) return '#e6a23c';
  return '#f56c6c';
};

const getDaysTagType = (days) => {
  if (days >= 20) return 'success';
  if (days >= 10) return 'primary';
  if (days >= 5) return 'warning';
  return 'info';
};

const getRowClassName = ({ row }) => {
  if (userStore.userId && row.studentId === userStore.userId) {
    return 'my-rank-row';
  }
  return '';
};

const scrollToRank = async (rank) => {
  await nextTick();
  const rows = document.querySelectorAll('.el-table__row');
  const targetRow = rows[rank - 1];
  if (targetRow) {
    targetRow.scrollIntoView({ behavior: 'smooth', block: 'center' });
  }
};

const fetchRanking = async () => {
  loading.value = true;
  try {
    const data = await getStudyRanking({ period: period.value, limit: 100 });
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

.period-switch {
  margin-bottom: 24px;
  text-align: center;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
  margin-bottom: 24px;
  padding: 30px 0;
}

.top-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: transform 0.3s ease;
  position: relative;
}

.top-item:hover {
  transform: translateY(-5px);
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
  position: absolute;
  top: -10px;
  right: -10px;
  z-index: 10;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.medal.gold {
  background: linear-gradient(135deg, #ffd700, #ffec8b);
  color: #b8860b;
  box-shadow: 0 2px 10px rgba(255, 215, 0, 0.5);
}

.medal.silver {
  background: linear-gradient(135deg, #c0c0c0, #e8e8e8);
  color: #708090;
  box-shadow: 0 2px 10px rgba(192, 192, 192, 0.5);
}

.medal.bronze {
  background: linear-gradient(135deg, #cd7f32, #daa520);
  color: #8b4513;
  box-shadow: 0 2px 10px rgba(205, 127, 50, 0.5);
}

.avatar-wrapper {
  margin-bottom: 12px;
  position: relative;
}

.top-item.first .avatar-wrapper::before {
  content: '';
  position: absolute;
  inset: -5px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ffd700, #ff6b6b);
  z-index: -1;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.6; transform: scale(1); }
  50% { opacity: 1; transform: scale(1.05); }
}

.top-item .info {
  text-align: center;
}

.top-item .name {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 4px;
}

.top-item.first .name {
  font-size: 18px;
}

.top-item .duration {
  font-size: 14px;
  font-weight: 600;
  color: #409eff;
  margin-bottom: 2px;
}

.top-item .days {
  font-size: 12px;
  color: #909399;
}

.rank-badge {
  position: absolute;
  bottom: -15px;
  left: 50%;
  transform: translateX(-50%);
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  color: white;
  font-size: 14px;
}

.top-item.first .rank-badge {
  background: linear-gradient(135deg, #ffd700, #ffec8b);
  color: #b8860b;
}

.top-item.second .rank-badge {
  background: linear-gradient(135deg, #c0c0c0, #e8e8e8);
  color: #708090;
}

.top-item.third .rank-badge {
  background: linear-gradient(135deg, #cd7f32, #daa520);
  color: #8b4513;
}

.my-ranking-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px;
  margin-bottom: 24px;
  color: white;
}

.my-ranking-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-size: 16px;
  font-weight: 600;
}

.my-ranking-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.my-info {
  flex: 1;
}

.my-name {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
}

.my-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  opacity: 0.9;
}

.ranking-list-card {
  margin-bottom: 20px;
}

.ranking-list-card :deep(.el-card__header) {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ranking-count {
  font-size: 14px;
  color: #909399;
}

.rank-cell {
  display: flex;
  justify-content: center;
  align-items: center;
}

.medal-badge {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
}

.medal-badge.gold {
  background: linear-gradient(135deg, #ffd700, #ffec8b);
  color: #b8860b;
}

.medal-badge.silver {
  background: linear-gradient(135deg, #c0c0c0, #e8e8e8);
  color: #708090;
}

.medal-badge.bronze {
  background: linear-gradient(135deg, #cd7f32, #daa520);
  color: #8b4513;
}

.normal-rank {
  font-size: 16px;
  font-weight: 600;
  color: #606266;
}

.name-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-name {
  font-weight: 500;
  color: #303133;
}

.duration-text {
  font-weight: 600;
  color: #409eff;
}

:deep(.my-rank-row) {
  background-color: #ecf5ff !important;
}

:deep(.my-rank-row:hover > td) {
  background-color: #d9ecff !important;
}

@media (max-width: 768px) {
  .top-three {
    flex-direction: column;
    align-items: center;
    gap: 30px;
  }
  
  .top-item {
    order: 0 !important;
  }
  
  .my-stats {
    flex-direction: column;
    gap: 8px;
  }
}
</style>
