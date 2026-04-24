<template>
  <div class="achievements-page">
    <h2 class="page-title">成就系统</h2>
    
    <div class="achievement-stats">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
          <el-icon size="24"><Trophy /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ unlockedCount }}</div>
          <div class="stat-label">已解锁</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #909399, #b1b3b8);">
          <el-icon size="24"><Lock /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ lockedCount }}</div>
          <div class="stat-label">未解锁</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
          <el-icon size="24"><Coin /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ totalPoints }}</div>
          <div class="stat-label">成就积分</div>
        </div>
      </div>
      
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
          <el-icon size="24"><DataAnalysis /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ progressRate }}%</div>
          <div class="stat-label">完成进度</div>
        </div>
      </div>
    </div>

    <el-card class="categories-card">
      <template #header>
        <span>成就分类</span>
      </template>
      <div class="category-tabs">
        <div 
          v-for="cat in categories" 
          :key="cat.code"
          class="category-item"
          :class="{ active: selectedCategory === cat.code }"
          @click="selectedCategory = cat.code"
        >
          <el-icon><component :is="cat.icon" /></el-icon>
          <span>{{ cat.name }}</span>
          <el-tag type="info" size="small" effect="plain">
            {{ cat.unlocked }}/{{ cat.total }}
          </el-tag>
        </div>
      </div>
    </el-card>

    <el-card class="achievements-card">
      <template #header>
        <div class="card-header">
          <span>成就列表</span>
          <el-radio-group v-model="filterType" size="small">
            <el-radio-button label="all">全部</el-radio-button>
            <el-radio-button label="unlocked">已解锁</el-radio-button>
            <el-radio-button label="locked">未解锁</el-radio-button>
          </el-radio-group>
        </div>
      </template>
      
      <div v-if="achievementsLoading" class="loading-state">
        <el-icon class="is-loading" size="40"><Loading /></el-icon>
        <p>加载中...</p>
      </div>

      <div v-else-if="filteredAchievements.length === 0" class="empty-state">
        <el-empty :description="filterType === 'unlocked' ? '暂无已解锁的成就' : '暂无成就'" />
      </div>

      <div v-else class="achievements-grid">
        <div 
          v-for="achievement in filteredAchievements" 
          :key="achievement.achievementId" 
          class="achievement-card"
          :class="{ 
            'card-unlocked': achievement.isUnlocked,
            'card-locked': !achievement.isUnlocked,
            'card-secret': achievement.isSecret && !achievement.isUnlocked
          }"
        >
          <div class="achievement-badge" :style="{ background: achievement.badgeColor }">
            <el-icon :size="40">
              <component :is="getAchievementIcon(achievement.achievementCode)" />
            </el-icon>
            <div v-if="achievement.isUnlocked && !achievement.isClaimed" class="unlock-dot">
              <el-badge :value="''" is-dot />
            </div>
          </div>
          
          <div class="achievement-content">
            <h4 class="achievement-title">
              {{ achievement.isUnlocked || !achievement.isSecret ? achievement.achievementName : '???' }}
            </h4>
            <p class="achievement-desc">
              {{ achievement.isUnlocked || !achievement.isSecret ? achievement.achievementDescription : '继续探索解锁神秘成就' }}
            </p>
            
            <div class="achievement-footer">
              <div class="achievement-tags">
                <el-tag type="warning" size="small">
                  +{{ achievement.points }} 积分
                </el-tag>
                <el-tag v-if="achievement.level" type="info" size="small">
                  Lv.{{ achievement.level }}
                </el-tag>
              </div>
              
              <div class="achievement-progress" v-if="!achievement.isUnlocked && !achievement.isSecret">
                <el-progress 
                  :percentage="getProgress(achievement)" 
                  :stroke-width="6"
                  :show-text="false"
                  style="width: 80px"
                />
                <span class="progress-text">
                  {{ achievement.currentProgress || 0 }}/{{ achievement.targetProgress || 1 }}
                </span>
              </div>
              
              <el-button 
                v-if="achievement.isUnlocked && !achievement.isClaimed" 
                type="primary" 
                size="small"
                @click="claimReward(achievement)"
              >
                领取奖励
              </el-button>
              
              <el-button 
                v-else-if="achievement.isUnlocked && achievement.isClaimed" 
                type="success" 
                size="small"
                plain
              >
                已领取
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import {
  Trophy,
  Lock,
  Coin,
  DataAnalysis,
  Loading,
  User,
  Star,
  ChatDotRound,
  Document,
  Clock
} from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  getAchievementList,
  getAchievementCategories,
  claimAchievementReward
} from '@/api/achievement';

const userStore = useUserStore();
const userId = computed(() => userStore.userId);

const achievementsLoading = ref(false);
const allAchievements = ref([]);
const categories = ref([
  { code: 'all', name: '全部', icon: Trophy, unlocked: 0, total: 0 },
  { code: 'STUDY', name: '学习', icon: Clock, unlocked: 0, total: 0 },
  { code: 'SOCIAL', name: '社交', icon: User, unlocked: 0, total: 0 },
  { code: 'COLLECTION', name: '收藏', icon: Star, unlocked: 0, total: 0 }
]);

const selectedCategory = ref('all');
const filterType = ref('all');

const unlockedCount = computed(() => {
  return allAchievements.value.filter(a => a.isUnlocked).length;
});

const lockedCount = computed(() => {
  return allAchievements.value.length - unlockedCount.value;
});

const totalPoints = computed(() => {
  return allAchievements.value
    .filter(a => a.isUnlocked && a.isClaimed)
    .reduce((sum, a) => sum + (a.points || 0), 0);
});

const progressRate = computed(() => {
  if (allAchievements.value.length === 0) return 0;
  return Math.round((unlockedCount.value / allAchievements.value.length) * 100);
});

const filteredAchievements = computed(() => {
  let list = [...allAchievements.value];
  
  if (selectedCategory.value !== 'all') {
    list = list.filter(a => a.achievementCategory === selectedCategory.value);
  }
  
  if (filterType.value === 'unlocked') {
    list = list.filter(a => a.isUnlocked);
  } else if (filterType.value === 'locked') {
    list = list.filter(a => !a.isUnlocked);
  }
  
  return list;
});

const getAchievementIcon = (code) => {
  const iconMap = {
    'study_newbie': Clock,
    'study_intermediate': Clock,
    'study_master': Clock,
    'study_legend': Trophy,
    'checkin_streak_7': Clock,
    'checkin_streak_30': Clock,
    'post_first': ChatDotRound,
    'post_10': ChatDotRound,
    'post_50': ChatDotRound,
    'friend_1': User,
    'friend_10': User,
    'group_creator': User,
    'collection_10': Star
  };
  return iconMap[code] || Trophy;
};

const getProgress = (achievement) => {
  if (!achievement.targetProgress || achievement.targetProgress === 0) return 0;
  return Math.min(((achievement.currentProgress || 0) / achievement.targetProgress) * 100, 100);
};

const fetchAchievements = async () => {
  if (!userId.value) return;
  achievementsLoading.value = true;
  try {
    const data = await getAchievementList(userId.value);
    allAchievements.value = data || [];
    
    categories.value[0].total = allAchievements.value.length;
    categories.value[0].unlocked = unlockedCount.value;
    
    categories.value[1].total = allAchievements.value.filter(a => a.achievementCategory === 'STUDY').length;
    categories.value[1].unlocked = allAchievements.value.filter(a => a.achievementCategory === 'STUDY' && a.isUnlocked).length;
    
    categories.value[2].total = allAchievements.value.filter(a => a.achievementCategory === 'SOCIAL').length;
    categories.value[2].unlocked = allAchievements.value.filter(a => a.achievementCategory === 'SOCIAL' && a.isUnlocked).length;
    
    categories.value[3].total = allAchievements.value.filter(a => a.achievementCategory === 'COLLECTION').length;
    categories.value[3].unlocked = allAchievements.value.filter(a => a.achievementCategory === 'COLLECTION' && a.isUnlocked).length;
  } catch (e) {
    console.error('获取成就列表失败', e);
  } finally {
    achievementsLoading.value = false;
  }
};

const claimReward = async (achievement) => {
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
  fetchAchievements();
});
</script>

<style scoped>
.achievements-page {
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

.achievement-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #fff;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 16px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 2px;
}

.categories-card,
.achievements-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.category-tabs {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

.category-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: #f5f7fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.category-item:hover {
  background: #ecf5ff;
  border-color: #409eff;
}

.category-item.active {
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
  border-color: #409eff;
}

.category-item.active :deep(.el-tag) {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
  border-color: rgba(255, 255, 255, 0.3);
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

.achievements-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(360px, 1fr));
  gap: 16px;
  padding: 10px 0;
}

.achievement-card {
  display: flex;
  padding: 20px;
  background: #fff;
  border-radius: 12px;
  border: 2px solid #e4e7ed;
  transition: all 0.3s ease;
}

.achievement-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.achievement-card.card-unlocked {
  background: linear-gradient(135deg, #f0f9eb, #fff);
  border-color: #67c23a;
}

.achievement-card.card-locked {
  opacity: 0.8;
}

.achievement-card.card-secret {
  filter: grayscale(50%);
}

.achievement-badge {
  position: relative;
  width: 80px;
  height: 80px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
  margin-right: 20px;
}

.card-locked .achievement-badge {
  background: linear-gradient(135deg, #c0c4cc, #dcdfe6) !important;
}

.unlock-dot {
  position: absolute;
  top: -4px;
  right: -4px;
}

.achievement-content {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.achievement-title {
  margin: 0 0 6px 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.achievement-desc {
  margin: 0 0 auto 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.achievement-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 12px;
}

.achievement-tags {
  display: flex;
  gap: 8px;
}

.achievement-progress {
  display: flex;
  align-items: center;
  gap: 8px;
}

.progress-text {
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .achievement-stats {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .category-tabs {
    overflow-x: auto;
  }
  
  .achievements-grid {
    grid-template-columns: 1fr;
  }
  
  .achievement-card {
    flex-direction: column;
    text-align: center;
  }
  
  .achievement-badge {
    margin-right: 0;
    margin-bottom: 16px;
  }
  
  .achievement-footer {
    flex-direction: column;
    gap: 12px;
  }
}
</style>
