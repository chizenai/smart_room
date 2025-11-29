<template>
  <div class="recommend-seats-page">
    <h2 class="page-title">智能推荐座位</h2>
    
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
          @change="handleDateTimeChange"
        />
        
        <el-time-picker
          v-model="selectedStartTime"
          placeholder="开始时间"
          format="HH:mm"
          value-format="HH:mm"
          class="time-picker"
          @change="handleDateTimeChange"
        />
        
        <el-time-picker
          v-model="selectedEndTime"
          placeholder="结束时间"
          format="HH:mm"
          value-format="HH:mm"
          class="time-picker"
          @change="handleDateTimeChange"
        />
        
        <el-button
          type="primary"
          @click="fetchRecommendSeats"
          :loading="loading"
          class="refresh-button"
        >
          <el-icon><Refresh /></el-icon> 刷新推荐
        </el-button>
      </div>
    </div>
    
    <div class="recommend-seats-container" v-if="recommendSeats.length > 0">
      <h3 class="section-title">为您推荐的座位</h3>
      <div class="seats-grid">
        <el-card
          v-for="(seat, index) in recommendSeats"
          :key="seat.seat.id"
          class="seat-card"
          :class="{ 'top-recommend': index === 0 }"
        >
          <div class="seat-rank">{{ index + 1 }}</div>
          <div class="seat-info">
            <h4 class="seat-name">{{ seat.seat.seatNo }}</h4>
            <p class="room-info">{{ getRoomName(seat.seat.roomId) }}</p>
            <div class="seat-features">
              <el-tag v-if="seat.seat.hasSocket === 1" size="small" type="success">带插座</el-tag>
              <el-tag v-if="seat.seat.isWindow === 1" size="small" type="info">靠窗</el-tag>
              <el-tag size="small" type="warning">{{ seat.reason }}</el-tag>
            </div>
            <div class="recommend-score">
              <span class="score-label">推荐指数：</span>
              <el-rate
                v-model="seat.score"
                disabled
                :max="100"
                :precision="0"
                show-score
                score-template="{{ value }}分"
              />
            </div>
          </div>
          <div class="seat-actions">
            <el-button
              type="primary"
              size="small"
              @click="handleReserve(seat)"
              :disabled="!canReserve"
            >
              立即预约
            </el-button>
            <el-button
              size="small"
              @click="handleViewSeat(seat)"
            >
              查看座位
            </el-button>
          </div>
        </el-card>
      </div>
    </div>
    
    <div v-else-if="loading" class="loading-state">
      <el-skeleton :rows="3" animated />
    </div>
    
    <div v-else class="empty-state">
      <el-empty description="暂无推荐座位" />
      <el-button type="primary" @click="fetchRecommendSeats">重新获取推荐</el-button>
    </div>
    
    <!-- 用户偏好设置 -->
    <div class="preference-section">
      <h3 class="section-title">偏好设置</h3>
      <el-card class="preference-card">
        <el-form :model="userPreference" label-width="80px">
          <el-form-item label="插座偏好">
            <el-radio-group v-model="userPreference.preferSocket">
              <el-radio label="1">需要插座</el-radio>
              <el-radio label="0">不需要插座</el-radio>
              <el-radio label="">无所谓</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item label="靠窗偏好">
            <el-radio-group v-model="userPreference.preferWindow">
              <el-radio label="1">需要靠窗</el-radio>
              <el-radio label="0">不需要靠窗</el-radio>
              <el-radio label="">无所谓</el-radio>
            </el-radio-group>
          </el-form-item>
          
          <el-form-item>
            <el-button type="primary" @click="saveUserPreference">保存偏好</el-button>
            <el-button @click="resetPreference">重置</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { Refresh } from '@element-plus/icons-vue';
import { getRecommendSeats, getUserPreference, saveUserPreference as savePreference } from '@/api/recommend';
import { createReservation } from '@/api/reservation';
import { getRoomList } from '@/api/room';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();

// 预约时间
const selectedDate = ref('');
const selectedStartTime = ref('');
const selectedEndTime = ref('');

// 推荐座位列表
const recommendSeats = ref([]);
const loading = ref(false);

// 自习室列表
const roomList = ref([]);

// 用户偏好
const userPreference = ref({
  studentId: null,
  preferSocket: '',
  preferWindow: ''
});

// 从localStorage加载用户偏好
const loadUserPreferenceFromLocal = () => {
  if (!userStore.userId) {
    console.error('加载用户偏好失败：用户ID未设置');
    return;
  }
  const savedPreference = localStorage.getItem(`userPreference_${userStore.userId}`);
  if (savedPreference) {
    try {
      const parsedPreference = JSON.parse(savedPreference);
      // 更新属性而不是替换整个对象，确保v-model绑定正常
      userPreference.value.studentId = parsedPreference.studentId;
      // 确保preferSocket和preferWindow是字符串类型，与radio的label值类型一致
      userPreference.value.preferSocket = String(parsedPreference.preferSocket || '');
      userPreference.value.preferWindow = String(parsedPreference.preferWindow || '');
      console.log('从本地存储加载用户偏好成功：', userPreference.value);
    } catch (e) {
      console.error('解析本地存储的用户偏好失败：', e);
    }
  }
};

// 保存用户偏好到localStorage
const saveUserPreferenceToLocal = () => {
  if (!userStore.userId) {
    console.error('保存用户偏好失败：用户ID未设置');
    return;
  }
  localStorage.setItem(`userPreference_${userStore.userId}`, JSON.stringify(userPreference.value));
  console.log('用户偏好已保存到本地存储：', userPreference.value);
};

// 禁用过去的日期
const disabledDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7;
};

// 检查是否可以预约
const canReserve = computed(() => {
  return selectedDate.value && selectedStartTime.value && selectedEndTime.value && selectedStartTime.value < selectedEndTime.value;
});

// 获取自习室名称
const getRoomName = (roomId) => {
  const room = roomList.value.find(r => r.id === roomId);
  return room ? room.name : `自习室${roomId}`;
};

// 获取推荐座位
const fetchRecommendSeats = async () => {
  if (!canReserve.value) {
    ElMessage.warning('请选择有效的预约时间');
    return;
  }
  
  if (!userStore.userId) {
    ElMessage.error('用户信息未加载，请重新登录');
    return;
  }
  
  loading.value = true;
  try {
    const data = await getRecommendSeats({
      studentId: userStore.userId,
      date: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: selectedEndTime.value
    });
    recommendSeats.value = data;
  } catch (e) {
    ElMessage.error('获取推荐座位失败：' + (e.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

// 保存用户偏好
const saveUserPreference = async () => {
  if (!userStore.userId) {
    ElMessage.error('用户信息未加载，请重新登录');
    return;
  }
  
  try {
    userPreference.value.studentId = userStore.userId;
    await savePreference(userPreference.value);
    // 保存到localStorage，实现持久化存储
    saveUserPreferenceToLocal();
    ElMessage.success('偏好保存成功');
    // 保存成功后，重新获取推荐
    fetchRecommendSeats();
  } catch (e) {
    ElMessage.error('保存偏好失败：' + (e.message || '未知错误'));
  }
};

// 重置偏好
const resetPreference = () => {
  userPreference.value = {
    studentId: userStore.userId,
    preferSocket: '',
    preferWindow: ''
  };
};

// 处理预约
const handleReserve = async (seat) => {
  if (!canReserve.value) {
    ElMessage.warning('请选择有效的预约时间');
    return;
  }
  
  try {
    await createReservation({
      studentId: userStore.userId,
      roomId: seat.seat.roomId,
      seatId: seat.seat.id,
      reserveDate: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: selectedEndTime.value
    });
    ElMessage.success('预约成功');
    // 刷新推荐座位
    fetchRecommendSeats();
  } catch (e) {
    ElMessage.error('预约失败：' + (e.message || '未知错误'));
  }
};

// 查看座位详情
const handleViewSeat = (seat) => {
  router.push({
    path: '/student/seat-map',
    query: {
      roomId: seat.seat.roomId,
      roomName: getRoomName(seat.seat.roomId)
    }
  });
};

// 处理日期时间变化
const handleDateTimeChange = () => {
  // 日期或时间变化时，自动刷新推荐
  if (canReserve.value) {
    fetchRecommendSeats();
  }
};

// 获取用户偏好
const fetchUserPreference = async () => {
  if (!userStore.userId) {
    console.error('获取用户偏好失败：用户信息未加载');
    return;
  }
  
  // 先从localStorage加载，确保页面刷新后立即显示
  loadUserPreferenceFromLocal();
  
  try {
    const data = await getUserPreference(userStore.userId);
    if (data) {
      // 更新属性而不是替换整个对象，确保v-model绑定正常
      // 确保preferSocket和preferWindow是字符串类型，与radio的label值类型一致
      userPreference.value.studentId = data.studentId;
      userPreference.value.preferSocket = String(data.preferSocket || '');
      userPreference.value.preferWindow = String(data.preferWindow || '');
      // 将后端返回的偏好保存到localStorage
      saveUserPreferenceToLocal();
    }
  } catch (e) {
    console.error('获取用户偏好失败，使用本地存储的偏好：', e);
    // 从localStorage加载用户偏好
    loadUserPreferenceFromLocal();
  }
};

// 获取自习室列表
const fetchRoomList = async () => {
  try {
    const data = await getRoomList();
    roomList.value = data;
  } catch (e) {
    console.error('获取自习室列表失败：', e);
  }
};

// 监听时间变化，检查时间有效性
watch([selectedStartTime, selectedEndTime], () => {
  if (selectedStartTime.value && selectedEndTime.value && selectedStartTime.value >= selectedEndTime.value) {
    ElMessage.warning('结束时间必须晚于开始时间');
  }
});

// 监听用户偏好变化，自动保存到localStorage
watch(userPreference, (newValue) => {
  if (newValue.studentId) {
    saveUserPreferenceToLocal();
  }
}, { deep: true });

// 页面加载时初始化数据
onMounted(() => {
  // 默认选择今天
  const today = new Date();
  selectedDate.value = today.toISOString().split('T')[0];
  // 设置默认时间
  selectedStartTime.value = '08:00';
  selectedEndTime.value = '12:00';
  
  // 设置用户ID
  userPreference.value.studentId = userStore.userId;
  
  // 获取自习室列表
  fetchRoomList();
  // 获取用户偏好
  fetchUserPreference();
  // 获取推荐座位
  fetchRecommendSeats();
});
</script>

<style scoped>
.recommend-seats-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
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
  align-items: center;
  flex-wrap: wrap;
}

.date-picker {
  width: 180px;
}

.time-picker {
  width: 120px;
}

.refresh-button {
  white-space: nowrap;
}

.recommend-seats-container {
  margin-bottom: 30px;
}

.section-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 16px;
  color: #333;
}

.seats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.seat-card {
  position: relative;
  transition: all 0.3s ease;
}

.seat-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.1);
}

.seat-card.top-recommend {
  border: 2px solid #f56c6c;
}

.seat-rank {
  position: absolute;
  top: -10px;
  right: -10px;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  background: #f56c6c;
  color: #fff;
  display: flex;
  justify-content: center;
  align-items: center;
  font-weight: bold;
  font-size: 16px;
}

.seat-info {
  margin-bottom: 16px;
}

.seat-name {
  font-size: 20px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.room-info {
  color: #666;
  margin-bottom: 12px;
}

.seat-features {
  display: flex;
  gap: 8px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.recommend-score {
  margin-top: 12px;
}

.score-label {
  font-size: 14px;
  color: #666;
  margin-right: 8px;
}

.seat-actions {
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

.loading-state {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
}

.empty-state {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  padding: 40px;
  text-align: center;
  margin-bottom: 30px;
}

.preference-section {
  margin-top: 30px;
}

.preference-card {
  background: #fff;
  border: 1px solid #e4e7ed;
  border-radius: 8px;
}
</style>