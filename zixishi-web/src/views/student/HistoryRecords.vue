<template>
  <div class="history-records-page">
    <h2 class="page-title">历史记录</h2>
    
    <!-- 违约记录概览 -->
    <el-card class="violation-overview" shadow="hover">
      <div class="overview-content">
        <div class="overview-item">
          <div class="overview-label">未签到次数</div>
          <div class="overview-value">{{ violationCount }}</div>
        </div>
        <div class="overview-item">
          <div class="overview-label">当前状态</div>
          <div class="overview-value">
            <el-tag :type="isBanned ? 'danger' : 'success'">
              {{ isBanned ? '已被限制预约' : '正常' }}
            </el-tag>
          </div>
        </div>
        <div class="overview-item" v-if="isBanned">
          <div class="overview-label">限制结束时间</div>
          <div class="overview-value">{{ banEndTime }}</div>
        </div>
      </div>
    </el-card>
    
    <!-- 标签页切换 -->
    <el-tabs v-model="activeTab" class="records-tabs">
      <el-tab-pane label="预约记录" name="reservation">
        <div class="reservation-filter">
          <el-select
            v-model="reservationStatus"
            placeholder="筛选状态"
            clearable
            class="status-select"
            @change="handleFilterChange"
          >
            <el-option label="全部" value="" />
            <el-option label="待签到" value="0" />
            <el-option label="已签到" value="1" />
            <el-option label="已结束" value="2" />
            <el-option label="已取消" value="3" />
            <el-option label="已违约" value="4" />
          </el-select>
          
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            class="date-range-picker"
            @change="handleFilterChange"
          />
        </div>
        
        <el-table
          v-loading="loading"
          :data="filteredReservations"
          style="width: 100%"
          class="reservation-table"
        >
          <el-table-column prop="reservationNo" label="预约编号" width="180" />
          <el-table-column prop="roomName" label="自习室" />
          <el-table-column prop="seatNo" label="座位号" width="100" />
          <el-table-column prop="reserveDate" label="预约日期" width="120" />
          <el-table-column prop="startTime" label="开始时间" width="100" />
          <el-table-column prop="endTime" label="结束时间" width="100" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="预约时间" width="180" />
          <el-table-column label="操作" width="280" fixed="right">
            <template #default="scope">
              <el-button
                v-if="scope.row.status === 0"
                type="danger"
                size="small"
                @click="handleCancelReservation(scope.row.id)"
              >
                取消预约
              </el-button>
              <el-tooltip
                v-if="scope.row.status === 0"
                :content="getCheckinTooltip(scope.row)"
                placement="top"
                :disabled="isCheckinAllowed(scope.row)"
              >
                <el-button
                  :type="isCheckinAllowed(scope.row) ? 'primary' : 'info'"
                  size="small"
                  :disabled="!isCheckinAllowed(scope.row)"
                  @click="handleCheckin(scope.row.id)"
                >
                  {{ getCheckinButtonText(scope.row) }}
                </el-button>
              </el-tooltip>
              <el-button
                v-if="scope.row.status === 1"
                type="success"
                size="small"
                @click="handleCheckout(scope.row.id)"
              >
                签退
              </el-button>
              <el-button
                v-if="scope.row.status === 2 && !scope.row.reviewed"
                type="warning"
                size="small"
                @click="openReviewDialog(scope.row)"
              >
                评价
              </el-button>
              <el-tag v-if="scope.row.status === 2 && scope.row.reviewed" type="success" size="small">
                已评价
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        
        <!-- 分页 -->
        <div class="pagination-container">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            :total="filteredReservations.length"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
          />
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="违约记录" name="violation">
        <div class="violation-actions-bar">
          <el-alert
            v-if="hasRemoveViolationVoucher"
            type="success"
            :closable="false"
            show-icon
          >
            <template #title>
              您有可用的免除违约记录兑换券
            </template>
            <span>点击下方表格中的"免除违约"按钮即可使用</span>
          </el-alert>
          <el-alert
            v-else
            type="info"
            :closable="false"
            show-icon
          >
            <template #title>
              暂无可用的免除违约记录兑换券
            </template>
            <span>如需免除违约记录，请先在<a href="/#/student/points-mall" style="color: #409eff; text-decoration: underline;">积分商城</a>兑换</span>
          </el-alert>
        </div>
        
        <el-table
          v-loading="loading"
          :data="violationRecords"
          style="width: 100%"
          class="violation-table"
        >
          <el-table-column prop="id" label="记录ID" width="80" />
          <el-table-column label="违约类型" width="120">
            <template #default="scope">
              <el-tag :type="getViolationTypeTag(scope.row.type)" size="small">
                {{ getViolationTypeText(scope.row.type) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="description" label="描述" min-width="200" />
          <el-table-column label="扣除信用分" width="120">
            <template #default="scope">
              <span style="color: #f56c6c; font-weight: bold;">-{{ scope.row.deductScore }}分</span>
            </template>
          </el-table-column>
          <el-table-column prop="createTime" label="记录时间" width="180" />
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="scope">
              <el-button
                type="primary"
                size="small"
                :disabled="!hasRemoveViolationVoucher"
                @click="handleRemoveViolation(scope.row)"
              >
                免除违约
              </el-button>
            </template>
          </el-table-column>
        </el-table>
        
        <div v-if="violationRecords.length === 0" class="empty-state">
          <el-empty description="暂无违约记录" />
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <!-- 评价弹窗 -->
    <el-dialog v-model="showReviewDialog" title="座位评价" width="500px">
      <el-form :model="reviewForm" label-width="100px">
        <el-form-item label="安静程度">
          <el-rate v-model="reviewForm.quietScore" show-text :texts="['很吵', '较吵', '一般', '较安静', '很安静']" />
        </el-form-item>
        <el-form-item label="舒适度">
          <el-rate v-model="reviewForm.comfortScore" show-text :texts="['很差', '较差', '一般', '较好', '很好']" />
        </el-form-item>
        <el-form-item label="光线">
          <el-rate v-model="reviewForm.lightScore" show-text :texts="['很暗', '较暗', '一般', '较亮', '很亮']" />
        </el-form-item>
        <el-form-item label="总体评分">
          <el-rate v-model="reviewForm.overallScore" show-text :texts="['很差', '较差', '一般', '较好', '很好']" />
        </el-form-item>
        <el-form-item label="评价内容">
          <el-input v-model="reviewForm.comment" type="textarea" :rows="3" placeholder="请输入您的评价（选填）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showReviewDialog = false">取消</el-button>
        <el-button type="primary" @click="submitReview">提交评价</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { getReservationByStudentId, cancelReservation, checkIn, checkin, checkout } from '@/api/reservation';
import { getRoomList } from '@/api/room';
import { addReview, checkReviewed } from '@/api/review';
import { getViolationsByStudentId, getViolationCount } from '@/api/violation';
import { getStudentExchangeSummary, useRemoveViolation } from '@/api/points';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

// 活跃标签页
const activeTab = ref('reservation');

// 预约记录数据
const reservationList = ref([]);
const loading = ref(false);

// 违约记录数据
const violationRecords = ref([]);
const violationCount = ref(0);
const isBanned = ref(false);
const banEndTime = ref('');

// 兑换概览
const exchangeSummary = ref(null);
const hasRemoveViolationVoucher = ref(false);

// 自习室列表
const roomList = ref([]);

// 筛选条件
const reservationStatus = ref('');
const dateRange = ref([]);

// 分页参数
const currentPage = ref(1);
const pageSize = ref(10);

// 评价弹窗
const showReviewDialog = ref(false);
const reviewForm = ref({
  reservationId: null,
  seatId: null,
  quietScore: 5,
  comfortScore: 5,
  lightScore: 5,
  overallScore: 5,
  comment: ''
});

// 计算属性：筛选后的预约记录
const filteredReservations = computed(() => {
  let filtered = [...reservationList.value];

  // 按状态筛选
  if (reservationStatus.value !== '') {
    filtered = filtered.filter(item => item.status === parseInt(reservationStatus.value));
  }

  // 按日期范围筛选
  if (dateRange.value && dateRange.value.length === 2) {
    const [startDate, endDate] = dateRange.value;
    filtered = filtered.filter(item => {
      const reserveDate = new Date(item.reserveDate);
      return reserveDate >= new Date(startDate) && reserveDate <= new Date(endDate);
    });
  }

  return filtered;
});

// 分页后的预约记录
const paginatedReservations = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredReservations.value.slice(start, end);
});

// 获取预约状态文本
const getStatusText = (status) => {
  const statusMap = {
    0: '待签到',
    1: '已签到',
    2: '已结束',
    3: '已取消',
    4: '已违约'
  };
  return statusMap[status] || '未知';
};

// 获取状态标签类型
const getStatusType = (status) => {
  const typeMap = {
    0: 'warning',
    1: 'success',
    2: 'info',
    3: 'success',
    4: 'danger'
  };
  return typeMap[status] || 'info';
};

// 检查是否在签到时间窗口内
const isCheckinAllowed = (reservation) => {
  if (reservation.status !== 0) return false; // 只有待签到状态才能签到

  const now = new Date();
  const today = now.toDateString();
  const reservationDate = new Date(reservation.reserveDate).toDateString();

  // 只能签到当天的预约
  if (today !== reservationDate) return false;

  // 检查时间窗口
  const currentTime = now.getHours() * 60 + now.getMinutes();
  const [startHour, startMinute] = reservation.startTime.split(':');
  const startTime = parseInt(startHour) * 60 + parseInt(startMinute);

  // 允许签到的时间窗口：开始时间前15分钟到开始时间后15分钟
  return currentTime >= startTime - 15 && currentTime <= startTime + 15;
};

// 获取签到按钮文本
const getCheckinButtonText = (reservation) => {
  if (reservation.status !== 0) return '签到';

  const now = new Date();
  const today = now.toDateString();
  const reservationDate = new Date(reservation.reserveDate).toDateString();

  if (today !== reservationDate) {
    return '非当日预约';
  }

  const currentTime = now.getHours() * 60 + now.getMinutes();
  const [startHour, startMinute] = reservation.startTime.split(':');
  const startTime = parseInt(startHour) * 60 + parseInt(startMinute);

  if (currentTime < startTime - 15) {
    return '未到签到时间';
  } else if (currentTime > startTime + 15) {
    return '签到超时';
  } else {
    return '签到';
  }
};

// 获取签到按钮提示信息
const getCheckinTooltip = (reservation) => {
  if (reservation.status !== 0) return '';

  const now = new Date();
  const today = now.toDateString();
  const reservationDate = new Date(reservation.reserveDate).toDateString();

  if (today !== reservationDate) {
    return '只能签到当天的预约';
  }

  const currentTime = now.getHours() * 60 + now.getMinutes();
  const [startHour, startMinute] = reservation.startTime.split(':');
  const startTime = parseInt(startHour) * 60 + parseInt(startMinute);

  if (currentTime < startTime - 15) {
    return `请在预约开始时间前15分钟内签到 (${reservation.startTime})`;
  } else if (currentTime > startTime + 15) {
    return `已超过签到时间，请在预约开始时间后15分钟内签到 (${reservation.startTime})`;
  }

  return '';
};

// 处理筛选条件变化
const handleFilterChange = () => {
  currentPage.value = 1; // 筛选条件变化时重置到第一页
};

// 处理分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  currentPage.value = 1;
};

// 处理当前页变化
const handleCurrentChange = (current) => {
  currentPage.value = current;
};

// 取消预约
const handleCancelReservation = async (id) => {
  try {
    await cancelReservation(id);
    ElMessage.success('取消预约成功');
    // 重新获取预约记录
    fetchReservationRecords();
  } catch (e) {
    ElMessage.error('取消预约失败：' + (e.message || '未知错误'));
  }
};

// 签到（使用新的增强接口）
const handleCheckin = async (id) => {
  try {
    await checkIn(id, userStore.userId);
    ElMessage.success('签到成功');
    // 重新获取预约记录
    fetchReservationRecords();
  } catch (e) {
    ElMessage.error('签到失败：' + (e.message || '未知错误'));
  }
};

// 签退
const handleCheckout = async (id) => {
  try {
    await checkout(id);
    ElMessage.success('签退成功');
    // 重新获取预约记录
    fetchReservationRecords();
  } catch (e) {
    ElMessage.error('签退失败：' + (e.message || '未知错误'));
  }
};

// 打开评价弹窗
const openReviewDialog = (reservation) => {
  reviewForm.value = {
    reservationId: reservation.id,
    seatId: reservation.seatId,
    studentId: userStore.userId,
    quietScore: 5,
    comfortScore: 5,
    lightScore: 5,
    overallScore: 5,
    comment: ''
  };
  showReviewDialog.value = true;
};

// 提交评价
const submitReview = async () => {
  try {
    await addReview(reviewForm.value);
    ElMessage.success('评价成功');
    showReviewDialog.value = false;
    fetchReservationRecords();
  } catch (e) {
    ElMessage.error(e.message || '评价失败');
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

// 获取学生兑换概览
const fetchExchangeSummary = async () => {
  if (!userStore.userId) return;
  try {
    const result = await getStudentExchangeSummary(userStore.userId);
    if (result) {
      exchangeSummary.value = result;
      const counts = result.activeExchangeCounts || {};
      hasRemoveViolationVoucher.value = (counts['remove_violation'] || 0) > 0;
    }
  } catch (e) {
    console.error('获取兑换概览失败', e);
  }
};

// 获取违约记录
const fetchViolationRecords = async () => {
  if (!userStore.userId) return;
  try {
    const data = await getViolationsByStudentId(userStore.userId);
    violationRecords.value = data || [];
    violationCount.value = violationRecords.value.length;
  } catch (e) {
    console.error('获取违约记录失败', e);
  }
};

// 获取违约类型文本
const getViolationTypeText = (type) => {
  const typeMap = {
    1: '未签到',
    2: '迟到',
    3: '早退',
    4: '其他'
  };
  return typeMap[type] || '未知';
};

// 获取违约类型标签颜色
const getViolationTypeTag = (type) => {
  const typeMap = {
    1: 'danger',
    2: 'warning',
    3: 'info',
    4: ''
  };
  return typeMap[type] || '';
};

// 处理免除违约记录
const handleRemoveViolation = async (record) => {
  if (!hasRemoveViolationVoucher.value) {
    ElMessage.warning('没有可用的免除违约记录兑换券，请先在积分商城兑换');
    return;
  }

  try {
    await ElMessageBox.confirm(
      `确定要使用免除违约记录兑换券来免除这条违约记录吗？\n\n违约类型：${getViolationTypeText(record.type)}\n扣除信用分：${record.deductScore}分`,
      '确认免除违约',
      {
        confirmButtonText: '确认免除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );

    loading.value = true;
    await useRemoveViolation(userStore.userId, record.id);
    ElMessage.success('免除违约记录成功！');
    
    await Promise.all([
      fetchViolationRecords(),
      fetchExchangeSummary()
    ]);
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '免除违约记录失败');
    }
  } finally {
    loading.value = false;
  }
};

// 获取预约记录
const fetchReservationRecords = async () => {
  loading.value = true;
  try {
    const data = await getReservationByStudentId(userStore.userId);
    const recordsWithRoomName = await Promise.all(data.map(async record => {
      const room = roomList.value.find(r => r.id === record.roomId);
      let reviewed = false;
      if (record.status === 2) {
        try {
          reviewed = await checkReviewed(record.id);
        } catch (e) {
          console.error('检查评价状态失败', e);
        }
      }
      return {
        ...record,
        roomName: room ? room.name : `自习室${record.roomId}`,
        reviewed
      };
    }));
    reservationList.value = recordsWithRoomName;
  } catch (e) {
    ElMessage.error('获取预约记录失败：' + (e.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

// 页面加载时获取数据
onMounted(async () => {
  await fetchRoomList();
  await fetchReservationRecords();
  await fetchViolationRecords();
  await fetchExchangeSummary();
  isBanned.value = false;
  banEndTime.value = '';
});
</script>

<style scoped>
.history-records-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.violation-overview {
  margin-bottom: 20px;
}

.overview-content {
  display: flex;
  gap: 40px;
  flex-wrap: wrap;
}

.overview-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.overview-label {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.overview-value {
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.records-tabs {
  margin-top: 20px;
}

.violation-actions-bar {
  margin-bottom: 16px;
}

.reservation-filter {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  align-items: center;
  flex-wrap: wrap;
}

.status-select {
  width: 150px;
}

.date-range-picker {
  width: 300px;
}

.reservation-table,
.violation-table {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}
</style>