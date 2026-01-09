<template>
  <div class="favorites-page">
    <h2 class="page-title">我的收藏</h2>
    
    <div v-if="loading" class="loading-state">
      <el-skeleton :rows="5" animated />
    </div>
    
    <div v-else-if="favorites.length === 0" class="empty-state">
      <el-empty description="暂无收藏的座位">
        <el-button type="primary" @click="goToRoomList">去预约座位</el-button>
      </el-empty>
    </div>
    
    <div v-else class="favorites-list">
      <el-card 
        v-for="item in favorites" 
        :key="item.id" 
        class="favorite-card"
        shadow="hover"
      >
        <div class="favorite-content">
          <div class="seat-info">
            <div class="seat-icon">
              <el-icon size="24"><Position /></el-icon>
            </div>
            <div class="seat-detail">
              <div class="seat-name">座位 {{ item.seatNo || item.seatId }}</div>
              <div class="seat-room">{{ item.roomName || `自习室ID: ${item.roomId}` }}</div>
              <div class="seat-location" v-if="item.rowNo && item.colNo">
                {{ item.rowNo }}行{{ item.colNo }}列
              </div>
              <div class="seat-tags">
                <el-tag v-if="item.hasSocket === 1" type="success" size="small">带插座</el-tag>
                <el-tag v-if="item.isWindow === 1" type="info" size="small">靠窗</el-tag>
              </div>
            </div>
          </div>
          <div class="favorite-actions">
            <el-button type="primary" size="small" @click="goToReserve(item)">
              去预约
            </el-button>
            <el-button type="danger" size="small" text @click="handleRemove(item)">
              取消收藏
            </el-button>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Position } from '@element-plus/icons-vue';
import { getFavoritesByStudentId, removeFavorite } from '@/api/favorite';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();
const favorites = ref([]);
const loading = ref(false);

const fetchFavorites = async () => {
  if (!userStore.userId) return;
  loading.value = true;
  try {
    const data = await getFavoritesByStudentId(userStore.userId);
    favorites.value = data || [];
  } catch (e) {
    ElMessage.error('获取收藏列表失败');
  } finally {
    loading.value = false;
  }
};

const handleRemove = async (item) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏该座位吗？', '提示', { type: 'warning' });
    await removeFavorite(userStore.userId, item.seatId);
    favorites.value = favorites.value.filter(f => f.id !== item.id);
    ElMessage.success('已取消收藏');
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('操作失败');
  }
};

const goToRoomList = () => {
  router.push('/student/room-list');
};

const goToReserve = (item) => {
  router.push({
    path: '/student/seat-map',
    query: { roomId: item.roomId }
  });
};

onMounted(() => { fetchFavorites(); });
</script>

<style scoped>
.favorites-page { padding: 20px; max-width: 800px; margin: 0 auto; }
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }

.favorites-list { display: flex; flex-direction: column; gap: 12px; }
.favorite-card { border-radius: 12px; }
.favorite-content { display: flex; justify-content: space-between; align-items: center; }

.seat-info { display: flex; align-items: center; gap: 16px; }
.seat-icon { width: 48px; height: 48px; background: #ecf5ff; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #409eff; }
.seat-name { font-size: 16px; font-weight: 600; color: #303133; }
.seat-room { font-size: 13px; color: #909399; margin: 4px 0; }
.seat-location { font-size: 12px; color: #c0c4cc; margin-bottom: 4px; }
.seat-tags { display: flex; gap: 6px; }

.favorite-actions { display: flex; gap: 8px; }
.empty-state { padding: 60px 20px; }
</style>
