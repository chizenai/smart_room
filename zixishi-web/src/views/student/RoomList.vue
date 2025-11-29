<template>
  <div class="room-list-page">
    <h2 class="page-title">自习室列表</h2>
    
    <div class="search-filter">
      <el-input
        v-model="searchKey"
        placeholder="搜索自习室"
        clearable
        class="search-input"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <el-select
        v-model="selectedBuilding"
        placeholder="选择楼栋"
        clearable
        class="filter-select"
      >
        <el-option
          v-for="building in buildingList"
          :key="building"
          :label="building"
          :value="building"
        />
      </el-select>
      
      <el-select
        v-model="selectedFloor"
        placeholder="选择楼层"
        clearable
        class="filter-select"
      >
        <el-option
          v-for="floor in floorList"
          :key="floor"
          :label="floor + '楼'"
          :value="floor"
        />
      </el-select>
    </div>
    
    <div class="room-card-container">
      <el-card
        v-for="room in filteredRooms"
        :key="room.id"
        class="room-card"
        @click="handleRoomClick(room)"
      >
        <div class="room-info">
          <h3 class="room-name">{{ room.name }}</h3>
          <p class="room-location">{{ room.building }} {{ room.floor }}楼 {{ room.roomNo }}</p>
          <div class="room-detail">
            <span class="room-item">开放时间：{{ formatTime(room.openTimeStart) }} - {{ formatTime(room.openTimeEnd) }}</span>
            <span class="room-item">总座位数：{{ room.totalSeatCount }}</span>
            <span class="room-item">状态：{{ room.status === 1 ? '开放' : '关闭' }}</span>
          </div>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Search } from '@element-plus/icons-vue';
import { getRoomList } from '@/api/room';

const router = useRouter();

const roomList = ref([]);
const searchKey = ref('');
const selectedBuilding = ref('');
const selectedFloor = ref('');

// 楼栋和楼层列表（后续可以从API获取）
const buildingList = ref(['图书馆', '教学楼A', '教学楼B', '实验楼']);
const floorList = ref([1, 2, 3, 4, 5, 6, 7, 8]);

// 格式化时间
const formatTime = (time) => {
  if (!time) return '';
  return time.substring(0, 5);
};

// 过滤后的自习室列表
const filteredRooms = computed(() => {
  return roomList.value.filter(room => {
    const matchesSearch = room.name.toLowerCase().includes(searchKey.value.toLowerCase()) ||
                         room.roomNo.toLowerCase().includes(searchKey.value.toLowerCase());
    const matchesBuilding = !selectedBuilding.value || room.building === selectedBuilding.value;
    const matchesFloor = !selectedFloor.value || room.floor === selectedFloor.value;
    return matchesSearch && matchesBuilding && matchesFloor;
  });
});

// 获取自习室列表
const fetchRoomList = async () => {
  try {
    const data = await getRoomList();
    roomList.value = data;
  } catch (e) {
    ElMessage.error('获取自习室列表失败');
  }
};

// 点击自习室，进入座位图页面
const handleRoomClick = (room) => {
  router.push({
    path: '/student/seat-map',
    query: { roomId: room.id, roomName: room.name }
  });
};

// 页面加载时获取自习室列表
onMounted(() => {
  fetchRoomList();
});
</script>

<style scoped>
.room-list-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.search-filter {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.filter-select {
  width: 150px;
}

.room-card-container {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.room-card {
  cursor: pointer;
  transition: all 0.3s ease;
}

.room-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.room-info {
  padding: 10px 0;
}

.room-name {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.room-location {
  color: #666;
  margin-bottom: 12px;
}

.room-detail {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.room-item {
  font-size: 14px;
  color: #666;
}
</style>