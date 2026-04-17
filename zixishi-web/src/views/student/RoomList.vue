<template>
  <div class="room-list-page">
    <!-- 公告区域 -->
    <el-card v-if="announcements.length > 0" class="announcement-card" shadow="never">
      <template #header>
        <div class="announcement-header">
          <el-icon color="#e6a23c"><Bell /></el-icon>
          <span>系统公告</span>
        </div>
      </template>
      <el-carousel height="60px" direction="vertical" :autoplay="true" indicator-position="none">
        <el-carousel-item v-for="item in announcements" :key="item.id">
          <div class="announcement-item" :class="{ urgent: item.type === 1 }">
            <el-tag v-if="item.type === 1" type="danger" size="small">紧急</el-tag>
            <span class="announcement-title">{{ item.title }}</span>
            <span class="announcement-content">{{ item.content }}</span>
          </div>
        </el-carousel-item>
      </el-carousel>
    </el-card>

    <!-- 页面标题和统计 -->
    <div class="page-header">
      <h2 class="page-title">选择自习室</h2>
      <div class="stats">
        <el-tag type="success" size="large">
          {{ openRoomCount }} 个自习室开放中
        </el-tag>
      </div>
    </div>

    <!-- 搜索和筛选 -->
    <el-card class="filter-card" shadow="never">
      <div class="filter-row">
        <el-input
          v-model="searchKey"
          placeholder="搜索自习室名称或房间号"
          clearable
          class="search-input"
          size="large"
        >
          <template #prefix>
            <el-icon><Search /></el-icon>
          </template>
        </el-input>
        
        <el-select
          v-model="selectedBuilding"
          placeholder="全部楼栋"
          clearable
          size="large"
        >
          <el-option
            v-for="building in buildingOptions"
            :key="building"
            :label="building"
            :value="building"
          />
        </el-select>
        
        <el-select
          v-model="selectedFloor"
          placeholder="全部楼层"
          clearable
          size="large"
        >
          <el-option
            v-for="floor in floorOptions"
            :key="floor"
            :label="floor + '楼'"
            :value="floor"
          />
        </el-select>

        <el-checkbox v-model="onlyOpen" border size="large">
          仅显示开放
        </el-checkbox>
      </div>
    </el-card>

    <!-- 自习室列表 -->
    <div class="room-grid" v-loading="loading">
      <el-card
        v-for="room in filteredRooms"
        :key="room.id"
        class="room-card"
        :class="{ 'room-closed': room.status !== 1 }"
        shadow="hover"
        @click="handleRoomClick(room)"
      >
        <div class="room-header">
          <div class="room-title">
            <h3>{{ room.name }}</h3>
            <el-tag :type="room.status === 1 ? 'success' : 'info'" size="small">
              {{ room.status === 1 ? '开放中' : '已关闭' }}
            </el-tag>
          </div>
          <div class="room-location">
            <el-icon><Location /></el-icon>
            {{ room.building }} {{ room.floor }}楼 {{ room.roomNo }}
          </div>
        </div>

        <el-divider />

        <div class="room-stats">
          <div class="stat-item">
            <div class="stat-value">{{ room.totalSeatCount || 0 }}</div>
            <div class="stat-label">总座位</div>
          </div>
          <div class="stat-item available">
            <div class="stat-value">{{ room.availableSeatCount || room.totalSeatCount || 0 }}</div>
            <div class="stat-label">可用</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ formatTime(room.openTimeStart) }}</div>
            <div class="stat-label">开放时间</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ formatTime(room.openTimeEnd) }}</div>
            <div class="stat-label">关闭时间</div>
          </div>
        </div>

        <div class="room-footer">
          <el-button type="primary" :disabled="room.status !== 1">
            <el-icon><Right /></el-icon>
            选择座位
          </el-button>
        </div>
      </el-card>

      <el-empty v-if="!loading && filteredRooms.length === 0" description="没有找到符合条件的自习室" />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search, Location, Right, Bell } from '@element-plus/icons-vue';
import { getRoomList } from '@/api/room';
import { getActiveAnnouncements } from '@/api/announcement';

const router = useRouter();

const roomList = ref([]);
const loading = ref(false);
const searchKey = ref('');
const selectedBuilding = ref('');
const selectedFloor = ref('');
const onlyOpen = ref(true);
const announcements = ref([]);

// 从数据中提取楼栋和楼层选项
const buildingOptions = computed(() => {
  const buildings = new Set(roomList.value.map(r => r.building).filter(Boolean));
  return Array.from(buildings);
});

const floorOptions = computed(() => {
  const floors = new Set(roomList.value.map(r => r.floor).filter(Boolean));
  return Array.from(floors).sort((a, b) => a - b);
});

// 开放的自习室数量
const openRoomCount = computed(() => roomList.value.filter(r => r.status === 1).length);

// 格式化时间
const formatTime = (time) => {
  if (!time) return '--';
  return time.substring(0, 5);
};

// 过滤后的自习室列表
const filteredRooms = computed(() => {
  return roomList.value.filter(room => {
    const matchesSearch = !searchKey.value || 
      room.name?.toLowerCase().includes(searchKey.value.toLowerCase()) ||
      room.roomNo?.toLowerCase().includes(searchKey.value.toLowerCase());
    const matchesBuilding = !selectedBuilding.value || room.building === selectedBuilding.value;
    const matchesFloor = !selectedFloor.value || room.floor === selectedFloor.value;
    const matchesOpen = !onlyOpen.value || room.status === 1;
    return matchesSearch && matchesBuilding && matchesFloor && matchesOpen;
  });
});

// 获取自习室列表
const fetchRoomList = async () => {
  loading.value = true;
  try {
    const data = await getRoomList();
    roomList.value = data;
  } catch (e) {
    ElMessage.error('获取自习室列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取公告
const fetchAnnouncements = async () => {
  try {
    const data = await getActiveAnnouncements();
    announcements.value = data || [];
  } catch (e) {
    console.error('获取公告失败', e);
  }
};

// 点击自习室
const handleRoomClick = (room) => {
  if (room.status !== 1) {
    ElMessage.warning('该自习室已关闭');
    return;
  }
  router.push({
    path: '/student/seat-map',
    query: { roomId: room.id, roomName: room.name }
  });
};

onMounted(() => {
  fetchRoomList();
  fetchAnnouncements();
});
</script>

<style scoped>
.room-list-page {
  padding: 20px;
  background: #f5f7fa;
  min-height: 100vh;
}

.announcement-card {
  margin-bottom: 20px;
  border-left: 4px solid #e6a23c;
}

.announcement-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  color: #e6a23c;
}

.announcement-item {
  display: flex;
  align-items: center;
  gap: 12px;
  height: 60px;
  padding: 0 10px;
}

.announcement-item.urgent {
  background: #fef0f0;
}

.announcement-title {
  font-weight: 600;
  color: #303133;
  white-space: nowrap;
}

.announcement-content {
  color: #606266;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: #303133;
  margin: 0;
}

.filter-card {
  margin-bottom: 20px;
}

.filter-row {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
  align-items: center;
}

.search-input {
  width: 280px;
}

.room-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.room-card {
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 12px;
}

.room-card:hover {
  transform: translateY(-4px);
}

.room-card.room-closed {
  opacity: 0.7;
}

.room-header {
  margin-bottom: 8px;
}

.room-title {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.room-title h3 {
  margin: 0;
  font-size: 18px;
  color: #303133;
}

.room-location {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 14px;
  color: #909399;
}

.el-divider {
  margin: 12px 0;
}

.room-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  text-align: center;
}

.stat-item {
  padding: 8px 0;
}

.stat-value {
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.stat-item.available .stat-value {
  color: #67c23a;
}

.stat-label {
  font-size: 12px;
  color: #909399;
  margin-top: 4px;
}

.room-footer {
  margin-top: 16px;
  text-align: right;
}

@media (max-width: 768px) {
  .filter-row {
    flex-direction: column;
    align-items: stretch;
  }
  
  .search-input {
    width: 100%;
  }
  
  .room-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
