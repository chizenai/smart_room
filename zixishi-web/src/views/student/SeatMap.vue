<template>
  <div class="seat-map-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <div class="header-left">
        <el-button :icon="ArrowLeft" @click="handleBack">返回</el-button>
        <h2 class="page-title">{{ roomName }}</h2>
        <el-tag v-if="autoRefreshEnabled" type="success" size="small" :effect="'dark'">
          <el-icon><Refresh /></el-icon> 自动刷新中
        </el-tag>
      </div>
      <div class="header-right">
        <div class="refresh-controls">
          <el-switch 
            v-model="autoRefreshEnabled" 
            active-text="自动刷新"
            @change="toggleAutoRefresh"
          />
          <el-button :icon="Refresh" @click="manualRefresh" :loading="loading">
            {{ loading ? '刷新中...' : '刷新' }}
          </el-button>
        </div>
        <el-tag type="info" size="large">
          共 {{ seatList.length }} 个座位 | 可用 {{ availableCount }} 个
        </el-tag>
      </div>
    </div>

    <!-- 预约时间选择卡片 -->
    <el-card class="time-card" shadow="hover">
      <template #header>
        <div class="card-header">
          <span><el-icon><Calendar /></el-icon> 选择预约时间</span>
          <el-tag v-if="isTimeValid" type="success" size="small">时间有效</el-tag>
          <el-tag v-else type="warning" size="small">请选择时间</el-tag>
        </div>
      </template>
      
      <div class="time-selector">
        <div class="time-item">
          <label>预约日期</label>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            format="YYYY年MM月DD日"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledDate"
            :shortcuts="dateShortcuts"
            style="width: 100%"
          />
        </div>
        
        <div class="time-item">
          <label>开始时间</label>
          <el-select v-model="selectedStartTime" placeholder="选择开始时间" style="width: 100%">
            <el-option
              v-for="time in timeOptions"
              :key="time"
              :label="time"
              :value="time"
              :disabled="isStartTimeDisabled(time)"
            />
          </el-select>
        </div>
        
        <div class="time-item">
          <label>结束时间</label>
          <el-select v-model="selectedEndTime" placeholder="选择结束时间" style="width: 100%">
            <el-option
              v-for="time in timeOptions"
              :key="time"
              :label="time"
              :value="time"
              :disabled="isEndTimeDisabled(time)"
            />
          </el-select>
        </div>
        
        <div class="time-item duration">
          <label>预约时长</label>
          <div class="duration-display">
            <el-icon><Timer /></el-icon>
            <span>{{ durationText }}</span>
          </div>
        </div>
      </div>
      
      <!-- 快捷时段选择 -->
      <div class="quick-time">
        <span class="quick-label">快捷选择：</span>
        <el-button-group>
          <el-button size="small" @click="setQuickTime('morning')">上午 (8:00-12:00)</el-button>
          <el-button size="small" @click="setQuickTime('afternoon')">下午 (14:00-18:00)</el-button>
          <el-button size="small" @click="setQuickTime('evening')">晚上 (19:00-22:00)</el-button>
        </el-button-group>
      </div>
    </el-card>

    <!-- 筛选和图例 -->
    <div class="filter-legend-row">
      <div class="filters">
        <el-checkbox v-model="filterOptions.hasSocket" border>
          <el-icon><Lightning /></el-icon> 带插座
        </el-checkbox>
        <el-checkbox v-model="filterOptions.isWindow" border>
          <el-icon><Sunny /></el-icon> 靠窗
        </el-checkbox>
        <el-checkbox v-model="filterOptions.onlyAvailable" border>
          仅显示可用
        </el-checkbox>
      </div>
      
      <div class="legend">
        <div class="legend-item">
          <div class="legend-color available"></div>
          <span>可预约(绿)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color reserved"></div>
          <span>已预约待签到(灰)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color in-use"></div>
          <span>使用中已签到(红)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color maintenance"></div>
          <span>维护中(橙)</span>
        </div>
        <div class="legend-item">
          <div class="legend-color selected"></div>
          <span>已选择(蓝)</span>
        </div>
      </div>
    </div>

    <!-- 座位图主体 -->
    <div class="seat-map-container" v-loading="loading">
      <div class="seat-map" v-if="filteredSeats.length > 0">
        <!-- 讲台 -->
        <div class="platform">
          <el-icon><Monitor /></el-icon>
          <span>讲台</span>
        </div>
        
        <!-- 座位网格 -->
        <div class="seat-grid" :style="gridStyle">
          <div
            v-for="seat in filteredSeats"
            :key="seat.id"
            class="seat-item"
            :class="getSeatClass(seat)"
            @click="handleSeatClick(seat)"
          >
            <!-- 专属座位标识徽章 -->
            <div v-if="seat.hasSpecialSeatMark" class="special-seat-badge">
              <el-avatar v-if="seat.specialSeatIcon" :size="20" :src="seat.specialSeatIcon" />
              <span v-else class="special-initial">{{ seat.specialSeatInitial || '?' }}</span>
            </div>
            <div class="seat-no">{{ seat.seatNo }}</div>
            <div class="seat-icons">
              <el-icon v-if="seat.hasSocket === 1" title="带插座"><Lightning /></el-icon>
              <el-icon v-if="seat.isWindow === 1" title="靠窗"><Sunny /></el-icon>
            </div>
          </div>
        </div>
      </div>
      
      <el-empty v-else description="没有符合条件的座位" />
    </div>

    <!-- 底部预约栏 -->
    <transition name="slide-up">
      <div class="booking-bar" v-if="selectedSeat">
        <div class="booking-info">
          <div class="seat-preview">
            <div class="preview-icon">
              <el-icon size="24"><Position /></el-icon>
            </div>
            <div class="preview-detail">
              <div class="preview-title">座位 {{ selectedSeat.seatNo }}</div>
              <div class="preview-tags">
                <el-tag size="small" v-if="selectedSeat.hasSocket === 1" type="success">带插座</el-tag>
                <el-tag size="small" v-if="selectedSeat.isWindow === 1" type="info">靠窗</el-tag>
                <el-tag size="small">{{ selectedSeat.rowNo }}行{{ selectedSeat.colNo }}列</el-tag>
              </div>
            </div>
          </div>
          
          <div class="booking-time" v-if="isTimeValid">
            <div class="time-range">
              {{ selectedDate }} {{ selectedStartTime }} - {{ selectedEndTime }}
            </div>
            <div class="time-duration">共 {{ durationText }}</div>
          </div>
        </div>
        
        <div class="booking-actions">
          <el-button @click="toggleFavorite" :type="isFavorited ? 'warning' : 'default'">
            <el-icon><Star /></el-icon>
            {{ isFavorited ? '已收藏' : '收藏' }}
          </el-button>
          <el-button @click="selectedSeatId = null">取消选择</el-button>
          <el-button
            type="primary"
            size="large"
            :disabled="!canReserve"
            :loading="submitting"
            @click="handleReserve"
          >
            <el-icon><Check /></el-icon>
            确认预约
          </el-button>
        </div>
      </div>
    </transition>

    <!-- 预约成功弹窗 -->
    <el-dialog v-model="showSuccessDialog" title="预约成功" width="400px" center>
      <div class="success-content">
        <el-icon class="success-icon" color="#67c23a" size="64"><CircleCheck /></el-icon>
        <h3>座位预约成功！</h3>
        <div class="success-detail">
          <p><strong>座位号：</strong>{{ lastReservation.seatNo }}</p>
          <p><strong>预约日期：</strong>{{ lastReservation.date }}</p>
          <p><strong>预约时段：</strong>{{ lastReservation.startTime }} - {{ lastReservation.endTime }}</p>
          <p><strong>当前状态：</strong><el-tag type="info" size="small">待签到</el-tag></p>
        </div>
        <el-alert type="info" :closable="false" show-icon style="margin-bottom: 12px;">
          预约成功后座位显示为灰色（待签到状态），签到后将变为红色（使用中）
        </el-alert>
        <el-alert type="warning" :closable="false" show-icon>
          请在预约开始时间前后15分钟内完成签到，否则预约将自动取消
        </el-alert>
      </div>
      <template #footer>
        <el-button @click="showSuccessDialog = false">继续预约</el-button>
        <el-button type="primary" @click="goToHistory">查看我的预约</el-button>
      </template>
    </el-dialog>

    <!-- 取消预约弹窗 -->
    <el-dialog v-model="showCancelDialog" title="我的预约" width="400px" center>
      <div class="cancel-content">
        <div class="cancel-detail">
          <p><strong>座位号：</strong>{{ cancelSeatInfo.seatNo }}</p>
          <p><strong>预约时段：</strong>{{ cancelSeatInfo.startTime }} - {{ cancelSeatInfo.endTime }}</p>
          <p><strong>当前状态：</strong>
            <el-tag :type="cancelSeatInfo.status === 1 ? 'info' : 'danger'" size="small">
              {{ cancelSeatInfo.status === 1 ? '待签到' : '使用中' }}
            </el-tag>
          </p>
        </div>
        <el-alert v-if="cancelSeatInfo.status === 1" type="warning" :closable="false" show-icon>
          取消预约后，该座位将重新开放给其他同学预约
        </el-alert>
        <el-alert v-else type="info" :closable="false" show-icon>
          您正在使用该座位，如需离开请先签退
        </el-alert>
      </div>
      <template #footer>
        <el-button @click="showCancelDialog = false">关闭</el-button>
        <el-button v-if="cancelSeatInfo.status === 1" type="danger" @click="handleCancelReservation">
          取消预约
        </el-button>
        <el-button v-else type="primary" @click="goToHistory">
          去签退
        </el-button>
      </template>
    </el-dialog>

    <!-- 6小时预约券使用提示弹窗 -->
    <el-dialog v-model="showExtendVoucherDialog" title="使用6小时预约券" width="450px" center>
      <div class="voucher-content">
        <el-icon class="voucher-icon" color="#409eff" size="48"><Calendar /></el-icon>
        <h3>您有可用的6小时预约券</h3>
        <p class="voucher-info">当前可用延长时长：<span class="highlight">{{ exchangeSummary.extendReservationHours || 0 }} 小时</span></p>
        <p class="voucher-desc">使用后，本次预约结束时间将自动延长6小时</p>
        <el-divider />
        <div class="voucher-preview">
          <p><strong>原预约时间：</strong></p>
          <p class="time-text">{{ selectedDate }} {{ selectedStartTime }} - {{ selectedEndTime }}</p>
          <p><strong>使用后时间：</strong></p>
          <p class="time-text extended">{{ selectedDate }} {{ selectedStartTime }} - {{ extendedEndTime }}</p>
        </div>
      </div>
      <template #footer>
        <el-button @click="handleReserveWithoutVoucher">不使用，继续预约</el-button>
        <el-button type="primary" @click="handleReserveWithVoucher">使用预约券</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, onUnmounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  ArrowLeft, Calendar, Timer, Lightning, Sunny, Monitor,
  Check, CircleCheck, Position, Star, Refresh
} from '@element-plus/icons-vue';

import { getSeatListByRoomId } from '@/api/seat';
import { createReservation, cancelReservation } from '@/api/reservation';
import { addFavorite, removeFavorite, checkFavorite } from '@/api/favorite';
import { getStudentExchangeSummary, useExtendReservation } from '@/api/points';
import { useUserStore } from '@/store/user';

const router = useRouter();
const route = useRoute();
const userStore = useUserStore();

// 基础数据
const roomId = ref(route.query.roomId);
const roomName = ref(route.query.roomName || '自习室');
const seatList = ref([]);
const selectedSeatId = ref(null);
const loading = ref(false);
const submitting = ref(false);

// 自动刷新相关
const autoRefreshEnabled = ref(false);
const autoRefreshInterval = ref(null);
const REFRESH_INTERVAL = 10000; // 10秒刷新一次

// 预约时间
const selectedDate = ref('');
const selectedStartTime = ref('');
const selectedEndTime = ref('');

// 过滤选项
const filterOptions = ref({
  hasSocket: false,
  isWindow: false,
  onlyAvailable: false
});

// 成功弹窗
const showSuccessDialog = ref(false);
const lastReservation = ref({});

// 取消预约弹窗
const showCancelDialog = ref(false);
const cancelSeatInfo = ref({});

// 6小时预约券使用提示弹窗
const showExtendVoucherDialog = ref(false);

// 学生兑换概览
const exchangeSummary = ref({
  extendReservationHours: 0,
  hasSpecialSeatMark: false,
  specialSeatIcon: null
});

// 收藏状态
const isFavorited = ref(false);

// 时间选项 (6:00 - 23:00，每30分钟一个选项)
const timeOptions = computed(() => {
  const options = [];
  for (let h = 6; h <= 23; h++) {
    options.push(`${h.toString().padStart(2, '0')}:00`);
    if (h < 23) {
      options.push(`${h.toString().padStart(2, '0')}:30`);
    }
  }
  return options;
});

// 日期快捷选项
const dateShortcuts = [
  { text: '今天', value: new Date() },
  { text: '明天', value: () => { const d = new Date(); d.setDate(d.getDate() + 1); return d; } },
  { text: '后天', value: () => { const d = new Date(); d.setDate(d.getDate() + 2); return d; } },
];

// 计算属性
const selectedSeat = computed(() => seatList.value.find(s => s.id === selectedSeatId.value));

const availableCount = computed(() => seatList.value.filter(s => Number(s.status) === 0).length);

const isTimeValid = computed(() => {
  return selectedDate.value && selectedStartTime.value && selectedEndTime.value && selectedStartTime.value < selectedEndTime.value;
});

const durationText = computed(() => {
  if (!selectedStartTime.value || !selectedEndTime.value) return '--';
  const [sh, sm] = selectedStartTime.value.split(':').map(Number);
  const [eh, em] = selectedEndTime.value.split(':').map(Number);
  const minutes = (eh * 60 + em) - (sh * 60 + sm);
  if (minutes <= 0) return '时间无效';
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  return hours > 0 ? `${hours}小时${mins > 0 ? mins + '分钟' : ''}` : `${mins}分钟`;
});

const canReserve = computed(() => {
  return selectedSeat.value && Number(selectedSeat.value.status) === 0 && isTimeValid.value;
});

// 计算使用6小时预约券后的结束时间
const extendedEndTime = computed(() => {
  if (!selectedEndTime.value) return '--';
  const [eh, em] = selectedEndTime.value.split(':').map(Number);
  let newHour = eh + 6;
  let newMinute = em;
  
  // 确保不超过23:00
  if (newHour >= 23) {
    newHour = 23;
    newMinute = 0;
  }
  
  return `${newHour.toString().padStart(2, '0')}:${newMinute.toString().padStart(2, '0')}`;
});

const filteredSeats = computed(() => {
  return seatList.value.filter(seat => {
    if (filterOptions.value.hasSocket && seat.hasSocket !== 1) return false;
    if (filterOptions.value.isWindow && seat.isWindow !== 1) return false;
    if (filterOptions.value.onlyAvailable && Number(seat.status) !== 0) return false;
    return true;
  });
});

// 动态网格样式
const gridStyle = computed(() => {
  const cols = Math.min(10, Math.max(5, Math.ceil(Math.sqrt(filteredSeats.value.length))));
  return { gridTemplateColumns: `repeat(${cols}, 1fr)` };
});

// 方法
const disabledDate = (time) => time.getTime() < Date.now() - 8.64e7;

const isStartTimeDisabled = (time) => {
  if (!selectedDate.value) return false;
  const today = new Date().toISOString().split('T')[0];
  if (selectedDate.value === today) {
    const now = new Date();
    const [h, m] = time.split(':').map(Number);
    return h < now.getHours() || (h === now.getHours() && m <= now.getMinutes());
  }
  return false;
};

const isEndTimeDisabled = (time) => {
  if (!selectedStartTime.value) return true;
  return time <= selectedStartTime.value;
};

const getSeatClass = (seat) => {
  const status = Number(seat.status);
  return {
    'seat-available': status === 0,
    'seat-reserved': status === 1,
    'seat-in-use': status === 2,
    'seat-maintenance': status === 3 || status === 4,
    'seat-selected': selectedSeatId.value === seat.id
  };
};

const setQuickTime = (period) => {
  const today = new Date().toISOString().split('T')[0];
  if (!selectedDate.value) selectedDate.value = today;
  
  switch (period) {
    case 'morning':
      selectedStartTime.value = '08:00';
      selectedEndTime.value = '12:00';
      break;
    case 'afternoon':
      selectedStartTime.value = '14:00';
      selectedEndTime.value = '18:00';
      break;
    case 'evening':
      selectedStartTime.value = '19:00';
      selectedEndTime.value = '22:00';
      break;
  }
};

const fetchSeatList = async () => {
  loading.value = true;
  try {
    const data = await getSeatListByRoomId(
      roomId.value,
      selectedDate.value || null,
      selectedStartTime.value || null,
      selectedEndTime.value || null
    );
    seatList.value = data;
  } catch (e) {
    ElMessage.error('获取座位列表失败');
  } finally {
    loading.value = false;
  }
};

const handleSeatClick = (seat) => {
  const status = Number(seat.status);
  
  // 可预约的座位
  if (status === 0) {
    selectedSeatId.value = selectedSeatId.value === seat.id ? null : seat.id;
    return;
  }
  
  // 已预约或使用中的座位
  if (status === 1 || status === 2) {
    // 检查是否是当前用户的预约
    if (seat.reservedByStudentId && seat.reservedByStudentId === userStore.userId) {
      // 是自己的预约，弹出取消预约弹窗
      cancelSeatInfo.value = {
        seatNo: seat.seatNo,
        reservationId: seat.reservationId,
        startTime: seat.reservationStartTime,
        endTime: seat.reservationEndTime,
        status: status
      };
      showCancelDialog.value = true;
    } else {
      // 是其他人的预约
      const statusText = status === 1 ? '已被预约' : '正在使用中';
      ElMessage.warning(`该座位${statusText}`);
    }
    return;
  }
  
  // 维护中或不可用
  const statusText = {
    3: '维护中',
    4: '不可用'
  }[status] || '不可预约';
  ElMessage.warning(`该座位${statusText}`);
};

// 取消预约
const handleCancelReservation = async () => {
  try {
    await cancelReservation(cancelSeatInfo.value.reservationId);
    ElMessage.success('预约已取消');
    showCancelDialog.value = false;
    fetchSeatList();
  } catch (e) {
    ElMessage.error(e.message || '取消预约失败');
  }
};

const handleReserve = async () => {
  if (!userStore.isLoggedIn) {
    ElMessage.error('请先登录');
    router.push('/login');
    return;
  }

  // 检查是否有可用的6小时预约券
  if (exchangeSummary.value.extendReservationHours > 0) {
    showExtendVoucherDialog.value = true;
    return;
  }

  // 没有可用的预约券，直接预约
  await handleReserveWithoutVoucher();
};

// 不使用预约券，直接预约
const handleReserveWithoutVoucher = async () => {
  showExtendVoucherDialog.value = false;
  submitting.value = true;
  try {
    await createReservation({
      studentId: userStore.userId,
      roomId: Number(roomId.value),
      seatId: Number(selectedSeat.value.id),
      reserveDate: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: selectedEndTime.value
    });
    
    // 保存预约信息用于弹窗显示
    lastReservation.value = {
      seatNo: selectedSeat.value.seatNo,
      date: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: selectedEndTime.value
    };
    
    showSuccessDialog.value = true;
    selectedSeatId.value = null;
    fetchSeatList();
    // 重新获取兑换概览
    await fetchExchangeSummary();
  } catch (e) {
    ElMessage.error(e.message || '预约失败');
  } finally {
    submitting.value = false;
  }
};

// 使用预约券预约
const handleReserveWithVoucher = async () => {
  showExtendVoucherDialog.value = false;
  submitting.value = true;
  try {
    const reservationData = {
      studentId: userStore.userId,
      roomId: Number(roomId.value),
      seatId: Number(selectedSeat.value.id),
      reserveDate: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: extendedEndTime.value
    };

    const result = await createReservation(reservationData);
    const reservationId = result?.reservationId;
    
    if (reservationId) {
      await useExtendReservation(userStore.userId, reservationId);
    }
    
    lastReservation.value = {
      seatNo: selectedSeat.value.seatNo,
      date: selectedDate.value,
      startTime: selectedStartTime.value,
      endTime: extendedEndTime.value
    };
    
    await fetchExchangeSummary();
    
    showSuccessDialog.value = true;
    selectedSeatId.value = null;
    fetchSeatList();
  } catch (e) {
    ElMessage.error(e.message || '预约失败');
  } finally {
    submitting.value = false;
  }
};

// 获取学生兑换概览
const fetchExchangeSummary = async () => {
  if (!userStore.userId) return;
  try {
    const result = await getStudentExchangeSummary(userStore.userId);
    if (result) {
      exchangeSummary.value = result;
    }
  } catch (e) {
    console.error('获取兑换概览失败', e);
  }
};

const handleBack = () => router.push('/student/room-list');

const goToHistory = () => {
  showSuccessDialog.value = false;
  router.push('/student/history-records');
};

// 收藏相关
const checkSeatFavorite = async (seatId) => {
  if (!userStore.userId) return;
  try {
    const result = await checkFavorite(userStore.userId, seatId);
    isFavorited.value = result;
  } catch (e) {
    console.error('检查收藏状态失败', e);
  }
};

const toggleFavorite = async () => {
  if (!selectedSeat.value || !userStore.userId) return;
  try {
    if (isFavorited.value) {
      await removeFavorite(userStore.userId, selectedSeat.value.id);
      isFavorited.value = false;
      ElMessage.success('已取消收藏');
    } else {
      await addFavorite({
        studentId: userStore.userId,
        seatId: selectedSeat.value.id,
        roomId: Number(roomId.value)
      });
      isFavorited.value = true;
      ElMessage.success('收藏成功');
    }
  } catch (e) {
    ElMessage.error(e.message || '操作失败');
  }
};

// 监听时间变化
watch([selectedDate, selectedStartTime, selectedEndTime], () => {
  if (selectedDate.value) {
    fetchSeatList();
    selectedSeatId.value = null;
  }
}, { deep: true });

// 监听选中座位变化，检查收藏状态
watch(selectedSeatId, (newVal) => {
  if (newVal) {
    checkSeatFavorite(newVal);
  } else {
    isFavorited.value = false;
  }
});

// 初始化
onMounted(async () => {
  const today = new Date().toISOString().split('T')[0];
  selectedDate.value = today;
  selectedStartTime.value = '08:00';
  selectedEndTime.value = '12:00';
  fetchSeatList();
  // 获取学生兑换概览
  await fetchExchangeSummary();
});

// 页面卸载时清理定时器
onUnmounted(() => {
  if (autoRefreshInterval.value) {
    clearInterval(autoRefreshInterval.value);
    autoRefreshInterval.value = null;
  }
});

// 自动刷新切换
const toggleAutoRefresh = (val) => {
  if (val) {
    startAutoRefresh();
    ElMessage.success('已开启自动刷新，每10秒更新一次座位状态');
  } else {
    stopAutoRefresh();
    ElMessage.info('已关闭自动刷新');
  }
};

// 开始自动刷新
const startAutoRefresh = () => {
  if (autoRefreshInterval.value) {
    clearInterval(autoRefreshInterval.value);
  }
  autoRefreshInterval.value = setInterval(() => {
    if (!loading.value) {
      fetchSeatList();
    }
  }, REFRESH_INTERVAL);
};

// 停止自动刷新
const stopAutoRefresh = () => {
  if (autoRefreshInterval.value) {
    clearInterval(autoRefreshInterval.value);
    autoRefreshInterval.value = null;
  }
};

// 手动刷新
const manualRefresh = async () => {
  await fetchSeatList();
  ElMessage.success('座位状态已更新');
};
</script>

<style scoped>
.seat-map-page {
  padding: 20px;
  padding-bottom: 100px;
  background: #f5f7fa;
  min-height: 100vh;
}

/* 顶部导航 */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.refresh-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}

.page-title {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

/* 时间选择卡片 */
.time-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 12px;
  font-weight: 600;
}

.time-selector {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.time-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.time-item label {
  font-size: 14px;
  color: #606266;
}

.duration-display {
  display: flex;
  align-items: center;
  gap: 8px;
  height: 32px;
  padding: 0 12px;
  background: #f0f9eb;
  border-radius: 4px;
  color: #67c23a;
  font-weight: 600;
}

.quick-time {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px solid #ebeef5;
  display: flex;
  align-items: center;
  gap: 12px;
}

.quick-label {
  font-size: 14px;
  color: #909399;
}

/* 筛选和图例 */
.filter-legend-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  flex-wrap: wrap;
  gap: 16px;
}

.filters {
  display: flex;
  gap: 12px;
}

.legend {
  display: flex;
  gap: 20px;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #606266;
}

.legend-color {
  width: 16px;
  height: 16px;
  border-radius: 4px;
}

.legend-color.available { background: #67c23a; }
.legend-color.reserved { background: #909399; }
.legend-color.in-use { background: #f56c6c; }
.legend-color.maintenance { background: #e6a23c; }
.legend-color.selected { background: #409eff; }

/* 座位图容器 */
.seat-map-container {
  background: #fff;
  border-radius: 12px;
  padding: 24px;
  min-height: 400px;
}

.seat-map {
  max-width: 900px;
  margin: 0 auto;
}

.platform {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  color: #fff;
  padding: 12px 24px;
  border-radius: 8px;
  margin-bottom: 32px;
  font-weight: 600;
}

.seat-grid {
  display: grid;
  gap: 12px;
  justify-items: center;
}

.seat-item {
  width: 70px;
  height: 70px;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  cursor: pointer;
  transition: all 0.2s ease;
  position: relative;
}

.seat-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.seat-available {
  background: #67c23a;
  color: #fff;
}

.seat-reserved {
  background: #909399;
  color: #fff;
  cursor: not-allowed;
}

.seat-in-use {
  background: #f56c6c;
  color: #fff;
  cursor: not-allowed;
}

.seat-maintenance {
  background: #e6a23c;
  color: #fff;
  cursor: not-allowed;
}

.seat-selected {
  background: #409eff;
  color: #fff;
  box-shadow: 0 0 0 3px rgba(64, 158, 255, 0.3);
  transform: scale(1.05);
}

.seat-no {
  font-size: 14px;
  font-weight: 600;
}

.seat-icons {
  display: flex;
  gap: 4px;
  font-size: 12px;
  margin-top: 4px;
}

/* 专属座位标识徽章 */
.special-seat-badge {
  position: absolute;
  top: -8px;
  right: -8px;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: linear-gradient(135deg, #ff6b6b, #feca57);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.2);
  z-index: 10;
  border: 2px solid #fff;
}

.special-initial {
  font-size: 12px;
  font-weight: bold;
  color: #fff;
}

/* 6小时预约券弹窗样式 */
.voucher-content {
  text-align: center;
  padding: 20px 0;
}

.voucher-icon {
  margin-bottom: 16px;
}

.voucher-content h3 {
  margin: 0 0 16px;
  color: #303133;
}

.voucher-info {
  font-size: 16px;
  color: #606266;
  margin-bottom: 8px;
}

.voucher-info .highlight {
  color: #e6a23c;
  font-weight: bold;
  font-size: 20px;
}

.voucher-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 16px;
}

.voucher-preview {
  text-align: left;
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
}

.voucher-preview p {
  margin: 8px 0;
  color: #606266;
}

.voucher-preview .time-text {
  font-size: 14px;
  color: #303133;
  font-weight: 500;
}

.voucher-preview .time-text.extended {
  color: #e6a23c;
}

/* 底部预约栏 */
.booking-bar {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  background: #fff;
  padding: 16px 24px;
  box-shadow: 0 -4px 12px rgba(0, 0, 0, 0.1);
  display: flex;
  justify-content: space-between;
  align-items: center;
  z-index: 100;
}

.booking-info {
  display: flex;
  align-items: center;
  gap: 32px;
}

.seat-preview {
  display: flex;
  align-items: center;
  gap: 12px;
}

.preview-icon {
  width: 48px;
  height: 48px;
  background: #ecf5ff;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #409eff;
}

.preview-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.preview-tags {
  display: flex;
  gap: 6px;
  margin-top: 4px;
}

.booking-time {
  text-align: right;
}

.time-range {
  font-size: 14px;
  color: #303133;
}

.time-duration {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.booking-actions {
  display: flex;
  gap: 12px;
}

/* 成功弹窗 */
.success-content {
  text-align: center;
  padding: 20px 0;
}

.success-icon {
  margin-bottom: 16px;
}

.success-content h3 {
  margin: 0 0 20px;
  color: #303133;
}

.success-detail {
  text-align: left;
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.success-detail p {
  margin: 8px 0;
  color: #606266;
}

/* 取消预约弹窗 */
.cancel-content {
  padding: 10px 0;
}

.cancel-detail {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 16px;
}

.cancel-detail p {
  margin: 8px 0;
  color: #606266;
}

/* 动画 */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  transform: translateY(100%);
  opacity: 0;
}

/* 响应式 */
@media (max-width: 768px) {
  .time-selector {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .filter-legend-row {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .booking-bar {
    flex-direction: column;
    gap: 16px;
  }
  
  .booking-info {
    width: 100%;
    justify-content: space-between;
  }
  
  .booking-actions {
    width: 100%;
  }
  
  .booking-actions .el-button {
    flex: 1;
  }
}
</style>
