<template>
  <div class="seat-map-page">
    <div class="page-header">
      <h2 class="page-title">{{ roomName }} - 座位图</h2>
      <el-button type="primary" @click="handleBack">返回自习室列表</el-button>
    </div>
    
    <div class="reservation-info">
      <div class="date-time-picker">
        <el-date-picker
          v-model="selectedDate"
          type="date"
          placeholder="选择日期"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          :disabled-date="disabledDate"
          class="date-picker"
        />
        
        <el-time-picker
          v-model="selectedStartTime"
          placeholder="开始时间"
          format="HH:mm"
          value-format="HH:mm"
          class="time-picker"
        />
        
        <el-time-picker
          v-model="selectedEndTime"
          placeholder="结束时间"
          format="HH:mm"
          value-format="HH:mm"
          class="time-picker"
        />
      </div>
      
      <div class="seat-filters">
        <el-checkbox v-model="filterOptions.hasSocket" @change="handleFilterChange">带插座</el-checkbox>
        <el-checkbox v-model="filterOptions.isWindow" @change="handleFilterChange">靠窗</el-checkbox>
        <el-select
          v-model="filterOptions.status"
          placeholder="座位状态"
          clearable
          class="status-select"
          @change="handleFilterChange"
        >
          <el-option label="全部" value="" />
          <el-option label="空闲" value="0" />
          <el-option label="已预约" value="1" />
          <el-option label="使用中" value="2" />
        </el-select>
      </div>
    </div>
    
    <div class="seat-map-container">
      <div class="seat-map" v-if="seatList.length > 0">
        <!-- 讲台上 -->
        <div class="platform">讲台</div>
        
        <!-- 座位网格 -->
        <div class="seat-grid">
          <div
            v-for="seat in filteredSeats"
            :key="seat.id"
            class="seat-item"
            :class="{
              'seat-available': seat.status === 0,
              'seat-occupied': seat.status === 2,
              'seat-unavailable': seat.status === 1,
              'seat-selected': selectedSeatId === seat.id
            }"
            @click="handleSeatClick(seat)"
          >
            <div class="seat-no">{{ seat.seatNo }}</div>

          </div>
        </div>
      </div>
      <div v-else class="empty-state">
        <el-empty description="暂无座位信息" />
      </div>
    </div>
    
    <!-- 座位详情和预约按钮 -->
    <div class="seat-detail" v-if="selectedSeat">
      <h3>座位详情</h3>
      <div class="detail-info">
        <p>座位号：{{ selectedSeat.seatNo }}</p>
        <p>位置：{{ selectedSeat.rowNo }}行{{ selectedSeat.colNo }}列</p>
        <p>带插座：{{ selectedSeat.hasSocket === 1 ? '是' : '否' }}</p>
        <p>靠窗：{{ selectedSeat.isWindow === 1 ? '是' : '否' }}</p>
        <p>状态：{{ getSeatStatusText(selectedSeat.status) }}</p>
      </div>
      <el-button
        type="primary"
        size="large"
        class="reserve-button"
        :disabled="!canReserve"
        @click="handleReserve"
      >
        确认预约
      </el-button>
    </div>
    
    <!-- 图例 -->
    <div class="legend">
      <div class="legend-item">
        <div class="legend-color seat-available"></div>
        <span>空闲</span>
      </div>
      <div class="legend-item">
        <div class="legend-color seat-occupied"></div>
        <span>占用</span>
      </div>
      <div class="legend-item">
        <div class="legend-color seat-unavailable"></div>
        <span>不可用</span>
      </div>
      <div class="legend-item">
        <div class="legend-color seat-selected"></div>
        <span>已选择</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';

import { getSeatListByRoomId } from '@/api/seat';
import { createReservation } from '@/api/reservation';
import { useUserStore } from '@/store/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

// 从路由参数获取自习室信息
const roomId = ref(route.query.roomId);
const roomName = ref(route.query.roomName || '自习室');

// 座位列表
const seatList = ref([]);
const selectedSeatId = ref(null);
const selectedSeat = computed(() => {
  return seatList.value.find(seat => seat.id === selectedSeatId.value);
});

// 预约时间
const selectedDate = ref('');
const selectedStartTime = ref('');
const selectedEndTime = ref('');

// 过滤选项
const filterOptions = ref({
  hasSocket: false,
  isWindow: false,
  status: ''
});

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7;
};

// 获取座位状态文本
const getSeatStatusText = (status) => {
  switch (status) {
    case 0: return '空闲';
    case 1: return '已预约';
    case 2: return '使用中';
    default: return '未知';
  }
};

// 过滤后的座位列表
const filteredSeats = computed(() => {
  return seatList.value.filter(seat => {
    const matchesSocket = !filterOptions.value.hasSocket || seat.hasSocket === 1;
    const matchesWindow = !filterOptions.value.isWindow || seat.isWindow === 1;
    const matchesStatus = !filterOptions.value.status || seat.status === parseInt(filterOptions.value.status);
    return matchesSocket && matchesWindow && matchesStatus;
  });
});

// 检查是否可以预约
const canReserve = computed(() => {
  return selectedSeat.value &&
         (selectedSeat.value.status === 0 || selectedSeat.value.status === '0') &&
         selectedDate.value &&
         selectedStartTime.value &&
         selectedEndTime.value &&
         selectedStartTime.value < selectedEndTime.value;
});

// 获取座位列表
const fetchSeatList = async () => {
  try {
    const data = await getSeatListByRoomId(roomId.value);
    seatList.value = data;
  } catch (e) {
    ElMessage.error('获取座位列表失败');
  }
};

// 处理座位点击
const handleSeatClick = (seat) => {
  if (seat.status === 0) {
    selectedSeatId.value = seat.id;
  } else {
    ElMessage.warning('该座位不可预约');
  }
};

// 处理预约
const handleReserve = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.error('请先登录');
    router.push('/login');
    return;
  }
  
  try {
    await createReservation({
      studentId: userStore.userId,
      roomId: Number(roomId.value),
      seatId: Number(selectedSeat.value.id),
      reserveDate: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: selectedEndTime.value
    });
    ElMessage.success('预约成功');
    // 刷新座位状态
    fetchSeatList();
    // 重置选择
    selectedSeatId.value = null;
  } catch (e) {
    ElMessage.error('预约失败：' + (e.message || '未知错误'));
  }
};

// 处理过滤条件变化
const handleFilterChange = () => {
  // 过滤条件变化时，重置选择
  selectedSeatId.value = null;
};

// 返回自习室列表
const handleBack = () => {
  router.push('/student/room-list');
};

// 监听时间变化，检查时间有效性
watch([selectedStartTime, selectedEndTime], () => {
  if (selectedStartTime.value && selectedEndTime.value && selectedStartTime.value >= selectedEndTime.value) {
    ElMessage.warning('结束时间必须晚于开始时间');
  }
});

// 页面加载时获取座位列表
onMounted(() => {
  fetchSeatList();
  // 默认选择今天
  const today = new Date();
  selectedDate.value = today.toISOString().split('T')[0];
});
</script>

<style scoped>
.seat-map-page {
  padding: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  color: #333;
  margin: 0;
}

.reservation-info {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.date-time-picker {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.date-picker {
  width: 180px;
}

.time-picker {
  width: 120px;
}

.seat-filters {
  display: flex;
  gap: 16px;
  align-items: center;
}

.status-select {
  width: 120px;
}

.seat-map-container {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  min-height: 400px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.seat-map {
  width: 100%;
  max-width: 800px;
}

.platform {
  background: #409eff;
  color: #fff;
  text-align: center;
  padding: 10px;
  border-radius: 4px;
  margin-bottom: 30px;
  font-weight: bold;
}

.seat-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(80px, 1fr));
  gap: 16px;
  justify-items: center;
}

.seat-item {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
}

.seat-item:hover {
  transform: scale(1.05);
}

.seat-available {
  background: #67c23a;
  color: #fff;
}

.seat-occupied {
  background: #f56c6c;
  color: #fff;
  cursor: not-allowed;
}

.seat-unavailable {
  background: #909399;
  color: #fff;
  cursor: not-allowed;
}

.seat-selected {
  background: #409eff;
  color: #fff;
  box-shadow: 0 0 0 2px #fff, 0 0 0 4px #409eff;
}

.seat-no {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 4px;
}

.seat-icons {
  display: flex;
  gap: 4px;
  font-size: 14px;
}

.seat-detail {
  background: #f5f7fa;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.seat-detail h3 {
  margin-top: 0;
  margin-bottom: 16px;
  color: #333;
}

.detail-info {
  margin-bottom: 20px;
}

.detail-info p {
  margin: 8px 0;
  color: #666;
}

.reserve-button {
  width: 100%;
}

.legend {
  display: flex;
  gap: 24px;
  justify-content: center;
  align-items: center;
  padding: 16px;
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 8px;
}

.legend-color {
  width: 20px;
  height: 20px;
  border-radius: 4px;
}

.empty-state {
  width: 100%;
  text-align: center;
  padding: 40px;
}
</style>