<template>
  <div class="tasks-page">
    <h2 class="page-title">积分任务</h2>
    
    <div class="overview-cards">
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
            <el-icon size="28"><Tickets /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ todayTasks.completed }} / {{ todayTasks.total }}</div>
            <div class="card-label">今日任务</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
            <el-icon size="28"><Coin /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ totalPoints }}</div>
            <div class="card-label">今日获得积分</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
            <el-icon size="28"><Trophy /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ achievements.unlocked }} / {{ achievements.total }}</div>
            <div class="card-label">已解锁成就</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-tabs v-model="activeTab" class="tasks-tabs">
      <el-tab-pane label="每日任务" name="daily">
        <el-card class="tasks-card">
          <div v-if="dailyTasksLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="dailyTasks.length === 0" class="empty-state">
            <el-empty description="暂无每日任务" />
          </div>

          <div v-else class="tasks-list">
            <div 
              v-for="task in dailyTasks" 
              :key="task.taskId" 
              class="task-item"
              :class="{ 'task-completed': task.isCompleted }"
            >
              <div class="task-icon">
                <el-icon :size="32" :color="task.isCompleted ? '#67c23a' : '#409eff'">
                  <component :is="getTaskIcon(task.taskCode)" />
                </el-icon>
              </div>
              
              <div class="task-info">
                <div class="task-header">
                  <h3 class="task-name">{{ task.taskName }}</h3>
                  <el-tag v-if="task.isCompleted" type="success" effect="dark">已完成</el-tag>
                  <el-tag v-else type="info" effect="plain">进行中</el-tag>
                </div>
                <p class="task-desc">{{ task.taskDescription }}</p>
                
                <div class="task-progress">
                  <el-progress 
                    :percentage="getProgressPercentage(task)" 
                    :status="task.isCompleted ? 'success' : ''"
                    :stroke-width="8"
                  >
                    <template #default="{ percentage }">
                      <span class="progress-text">
                        {{ task.currentCount || 0 }} / {{ task.targetCount || 1 }}
                      </span>
                    </template>
                  </el-progress>
                </div>
              </div>
              
              <div class="task-action">
                <div class="points-info">
                  <span class="points-amount">+{{ task.points }}</span>
                  <span class="points-label">积分</span>
                </div>
                <el-button
                  v-if="task.isCompleted && !task.isClaimed"
                  type="primary"
                  size="small"
                  @click="claimReward(task)"
                >
                  领取奖励
                </el-button>
                <el-button
                  v-else-if="task.isClaimed"
                  type="success"
                  size="small"
                  disabled
                >
                  已领取
                </el-button>
                <el-button
                  v-else
                  type="info"
                  size="small"
                  plain
                >
                  进行中
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="成就系统" name="achievement">
        <el-card class="achievements-card">
          <el-tabs v-model="achievementTab" type="card">
            <el-tab-pane label="全部成就" name="all">
              <div class="achievements-grid">
                <div 
                  v-for="achievement in allAchievements" 
                  :key="achievement.achievementId" 
                  class="achievement-item"
                  :class="{ 
                    'achievement-unlocked': achievement.isUnlocked,
                    'achievement-locked': !achievement.isUnlocked && !achievement.isSecret
                  }"
                >
                  <div class="achievement-icon">
                    <el-icon 
                      :size="40" 
                      :color="achievement.isUnlocked ? achievement.badgeColor : '#c0c4cc'"
                    >
                      <Trophy />
                    </el-icon>
                    <el-badge 
                      v-if="achievement.isUnlocked && !achievement.isClaimed" 
                      :value="''"
                      class="unlock-badge"
                    />
                  </div>
                  <div class="achievement-info">
                    <h4 class="achievement-name">
                      {{ achievement.isUnlocked ? achievement.achievementName : (achievement.isSecret ? '???' : achievement.achievementName) }}
                    </h4>
                    <p class="achievement-desc">
                      {{ achievement.isUnlocked ? achievement.achievementDescription : (achievement.isSecret ? '继续探索解锁神秘成就' : achievement.achievementDescription) }}
                    </p>
                    
                    <div v-if="!achievement.isUnlocked && !achievement.isSecret" class="achievement-progress">
                      <el-progress 
                        :percentage="getAchievementProgress(achievement)" 
                        :stroke-width="6"
                      />
                      <span class="progress-mini">
                        {{ achievement.currentProgress || 0 }} / {{ achievement.targetProgress || 1 }}
                      </span>
                    </div>
                    
                    <div v-if="achievement.isUnlocked" class="achievement-reward">
                      <el-tag type="warning" size="small">+{{ achievement.points }} 积分</el-tag>
                      <el-tag v-if="achievement.level" type="info" size="small">Lv.{{ achievement.level }}</el-tag>
                    </div>
                  </div>
                  <div class="achievement-action" v-if="achievement.isUnlocked && !achievement.isClaimed">
                    <el-button type="primary" size="small" @click="claimAchievement(achievement)">
                      领取
                    </el-button>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="已解锁" name="unlocked">
              <div class="achievements-grid">
                <div 
                  v-for="achievement in unlockedAchievements" 
                  :key="achievement.achievementId" 
                  class="achievement-item achievement-unlocked"
                >
                  <div class="achievement-icon">
                    <el-icon :size="40" :color="achievement.badgeColor">
                      <Trophy />
                    </el-icon>
                  </div>
                  <div class="achievement-info">
                    <h4 class="achievement-name">{{ achievement.achievementName }}</h4>
                    <p class="achievement-desc">{{ achievement.achievementDescription }}</p>
                    <div class="achievement-reward">
                      <el-tag type="warning" size="small">+{{ achievement.points }} 积分</el-tag>
                      <el-tag v-if="achievement.level" type="info" size="small">Lv.{{ achievement.level }}</el-tag>
                    </div>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  Loading,
  Tickets,
  Coin,
  Trophy,
  Calendar,
  User,
  ChatDotRound,
  Clock,
  Star
} from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  getDailyTasks,
  claimTaskReward,
  getTaskStatistics
} from '@/api/tasks';
import {
  getAchievementList,
  getUnlockedAchievements,
  claimAchievementReward
} from '@/api/achievement';

const userStore = useUserStore();
const userId = computed(() => userStore.userId);

const activeTab = ref('daily');
const achievementTab = ref('all');

const dailyTasksLoading = ref(false);
const dailyTasks = ref([]);
const allAchievements = ref([]);
const unlockedAchievements = ref([]);

const todayTasks = ref({ completed: 0, total: 0 });
const totalPoints = ref(0);
const achievements = ref({ unlocked: 0, total: 0 });

const getTaskIcon = (taskCode) => {
  const iconMap = {
    'daily_checkin': Calendar,
    'daily_study_1h': Clock,
    'daily_study_2h': Clock,
    'daily_post': ChatDotRound,
    'daily_comment': ChatDotRound,
    'weekly_study_10h': Clock,
    'continuous_checkin_7': Calendar,
    'continuous_checkin_30': Calendar,
    'first_reservation': Star,
    'first_group': User
  };
  return iconMap[taskCode] || Tickets;
};

const getProgressPercentage = (task) => {
  if (!task.targetCount || task.targetCount === 0) return 0;
  const percentage = ((task.currentCount || 0) / task.targetCount) * 100;
  return Math.min(percentage, 100);
};

const getAchievementProgress = (achievement) => {
  if (!achievement.targetProgress || achievement.targetProgress === 0) return 0;
  const percentage = ((achievement.currentProgress || 0) / achievement.targetProgress) * 100;
  return Math.min(percentage, 100);
};

const fetchDailyTasks = async () => {
  if (!userId.value) return;
  dailyTasksLoading.value = true;
  try {
    const data = await getDailyTasks(userId.value);
    dailyTasks.value = data || [];
    
    todayTasks.value = {
      completed: dailyTasks.value.filter(t => t.isCompleted).length,
      total: dailyTasks.value.length
    };
    
    totalPoints.value = dailyTasks.value
      .filter(t => t.isClaimed)
      .reduce((sum, t) => sum + (t.pointsEarned || 0), 0);
  } catch (e) {
    console.error('获取每日任务失败', e);
  } finally {
    dailyTasksLoading.value = false;
  }
};

const fetchAchievements = async () => {
  if (!userId.value) return;
  try {
    const [allData, unlockedData] = await Promise.all([
      getAchievementList(userId.value),
      getUnlockedAchievements(userId.value)
    ]);
    
    allAchievements.value = allData || [];
    unlockedAchievements.value = unlockedData || [];
    
    achievements.value = {
      unlocked: unlockedData?.length || 0,
      total: allData?.length || 0
    };
  } catch (e) {
    console.error('获取成就列表失败', e);
  }
};

const claimReward = async (task) => {
  if (!userId.value) return;
  try {
    await claimTaskReward(task.taskId, userId.value);
    ElMessage.success(`领取成功，获得 ${task.points} 积分`);
    task.isClaimed = 1;
    totalPoints.value += task.points;
  } catch (e) {
    ElMessage.error(e.message || '领取失败');
  }
};

const claimAchievement = async (achievement) => {
  if (!userId.value) return;
  try {
    await claimAchievementReward(achievement.achievementId, userId.value);
    ElMessage.success(`领取成功，获得 ${achievement.points} 积分`);
    achievement.isClaimed = 1;
  } catch (e) {
    ElMessage.error(e.message || '领取失败');
  }
};

onMounted(() => {
  fetchDailyTasks();
  fetchAchievements();
});
</script>

<style scoped>
.tasks-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  color: #303133;
}

.overview-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.overview-card {
  border-radius: 12px;
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 16px;
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.card-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.tasks-tabs {
  margin-top: 20px;
}

.tasks-card,
.achievements-card {
  border-radius: 12px;
}

.empty-state,
.loading-state {
  padding: 40px 0;
  text-align: center;
}

.loading-state .el-icon {
  animation: rotating 1.5s linear infinite;
}

@keyframes rotating {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

.tasks-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.task-item {
  display: flex;
  align-items: center;
  padding: 20px;
  background: #f9fafc;
  border-radius: 12px;
  border: 2px solid transparent;
  transition: all 0.3s ease;
}

.task-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.task-item.task-completed {
  background: #f0f9eb;
}

.task-icon {
  flex-shrink: 0;
  margin-right: 20px;
}

.task-info {
  flex: 1;
  min-width: 0;
}

.task-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.task-name {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.task-desc {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #909399;
}

.task-progress {
  max-width: 300px;
}

.progress-text {
  font-size: 12px;
  color: #606266;
}

.task-action {
  margin-left: 20px;
  text-align: center;
}

.points-info {
  margin-bottom: 8px;
}

.points-amount {
  font-size: 20px;
  font-weight: bold;
  color: #e6a23c;
}

.points-label {
  font-size: 12px;
  color: #909399;
}

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 16px;
  padding: 10px 0;
}

.achievement-item {
  display: flex;
  align-items: flex-start;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  border: 2px solid #e4e7ed;
  transition: all 0.3s ease;
}

.achievement-item:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.achievement-item.achievement-unlocked {
  background: linear-gradient(135deg, #f0f9eb, #fff);
  border-color: #67c23a;
}

.achievement-item.achievement-locked {
  opacity: 0.7;
}

.achievement-icon {
  position: relative;
  flex-shrink: 0;
  margin-right: 16px;
}

.unlock-badge {
  position: absolute;
  top: -4px;
  right: -4px;
}

.achievement-info {
  flex: 1;
  min-width: 0;
}

.achievement-name {
  margin: 0 0 6px 0;
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.achievement-desc {
  margin: 0 0 10px 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.achievement-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.achievement-progress :deep(.el-progress) {
  flex: 1;
}

.progress-mini {
  font-size: 12px;
  color: #909399;
  white-space: nowrap;
}

.achievement-reward {
  display: flex;
  gap: 8px;
  margin-top: 8px;
}

.achievement-action {
  margin-left: 12px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .task-item {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }
  
  .task-icon {
    margin-right: 0;
    margin-bottom: 12px;
  }
  
  .task-header {
    justify-content: center;
  }
  
  .task-progress {
    max-width: 100%;
  }
  
  .task-action {
    margin-left: 0;
    margin-top: 12px;
  }
  
  .achievements-grid {
    grid-template-columns: 1fr;
  }
}
</style>
