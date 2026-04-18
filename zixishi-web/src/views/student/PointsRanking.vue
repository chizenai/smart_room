<template>
  <div class="points-ranking">
    <el-card class="ranking-card">
      <template #header>
        <div class="card-header">
          <span>积分排行榜</span>
          <el-select v-model="rankingLimit" size="small" @change="handleLimitChange">
            <el-option label="Top 10" :value="10" />
            <el-option label="Top 20" :value="20" />
            <el-option label="Top 50" :value="50" />
          </el-select>
        </div>
      </template>

      <div class="ranking-content" v-loading="loading">
        <div v-if="rankingList.length === 0" class="empty-state">
          <el-empty description="暂无排行榜数据" />
        </div>

        <div class="top-three" v-if="rankingList.length >= 1">
          <div class="rank-item second" v-if="rankingList.length >= 2">
            <div class="rank-badge">
              <el-icon :size="32" color="#a0a0a0"><Medal /></el-icon>
            </div>
            <el-avatar :size="60" :src="rankingList[1].avatarUrl">
              {{ rankingList[1].name?.charAt(0) || '?' }}
            </el-avatar>
            <div class="rank-name">{{ rankingList[1].name }}</div>
            <div class="rank-points">{{ rankingList[1].studyPoints }} 积分</div>
          </div>

          <div class="rank-item first" v-if="rankingList.length >= 1">
            <div class="rank-badge">
              <el-icon :size="40" color="#f7d716"><Trophy /></el-icon>
            </div>
            <el-avatar :size="70" :src="rankingList[0].avatarUrl">
              {{ rankingList[0].name?.charAt(0) || '?' }}
            </el-avatar>
            <div class="rank-name">{{ rankingList[0].name }}</div>
            <div class="rank-points">{{ rankingList[0].studyPoints }} 积分</div>
          </div>

          <div class="rank-item third" v-if="rankingList.length >= 3">
            <div class="rank-badge">
              <el-icon :size="32" color="#d4a76a"><Medal /></el-icon>
            </div>
            <el-avatar :size="60" :src="rankingList[2].avatarUrl">
              {{ rankingList[2].name?.charAt(0) || '?' }}
            </el-avatar>
            <div class="rank-name">{{ rankingList[2].name }}</div>
            <div class="rank-points">{{ rankingList[2].studyPoints }} 积分</div>
          </div>
        </div>

        <div class="ranking-list" v-if="rankingList.length > 3">
          <div
            v-for="(item, index) in rankingList.slice(3)"
            :key="item.studentId"
            class="list-item"
          >
            <div class="list-rank">{{ index + 4 }}</div>
            <el-avatar :size="40" :src="item.avatarUrl">
              {{ item.name?.charAt(0) || '?' }}
            </el-avatar>
            <div class="list-info">
              <div class="list-name">{{ item.name }}</div>
              <div class="list-no">{{ item.studentNo }}</div>
            </div>
            <div class="list-points">{{ item.studyPoints }} 积分</div>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { Trophy, Medal } from '@element-plus/icons-vue';
import { getPointsRanking } from '@/api/points';

const loading = ref(false);
const rankingList = ref([]);
const rankingLimit = ref(10);

const fetchRanking = async () => {
  loading.value = true;
  try {
    const ranking = await getPointsRanking(rankingLimit.value);
    rankingList.value = ranking || [];
  } catch (e) {
    console.error('获取积分排行榜失败', e);
    rankingList.value = [];
  } finally {
    loading.value = false;
  }
};

const handleLimitChange = () => {
  fetchRanking();
};

onMounted(() => {
  fetchRanking();
});
</script>

<style scoped>
.points-ranking {
  max-width: 900px;
  margin: 0 auto;
}

.ranking-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ranking-content {
  min-height: 400px;
}

.empty-state {
  padding: 60px 0;
}

.top-three {
  display: flex;
  justify-content: center;
  align-items: flex-end;
  gap: 20px;
  padding: 40px 0;
  background: linear-gradient(180deg, #f5f7fa 0%, #ffffff 100%);
  border-radius: 12px;
  margin-bottom: 20px;
}

.rank-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.rank-item.first {
  order: 2;
  margin-bottom: 20px;
}

.rank-item.second {
  order: 1;
}

.rank-item.third {
  order: 3;
}

.rank-badge {
  margin-bottom: 8px;
}

.rank-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-top: 12px;
  margin-bottom: 4px;
}

.rank-points {
  font-size: 14px;
  color: #e6a23c;
  font-weight: bold;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.list-item {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  background-color: #fafafa;
  border-radius: 8px;
  transition: all 0.3s;
}

.list-item:hover {
  background-color: #f5f7fa;
}

.list-rank {
  width: 30px;
  font-size: 18px;
  font-weight: bold;
  color: #909399;
  text-align: center;
}

.list-info {
  flex: 1;
  margin-left: 12px;
}

.list-name {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.list-no {
  font-size: 12px;
  color: #909399;
}

.list-points {
  font-size: 16px;
  font-weight: bold;
  color: #e6a23c;
}
</style>
