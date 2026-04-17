<template>
  <div class="dashboard-page">
    <h2 class="page-title">数据统计面板</h2>
    
    <div class="operation-bar">
      <el-button type="primary" @click="exportDashboardData">
        <el-icon><Download /></el-icon> 导出数据
      </el-button>
    </div>
    
    <!-- 概览卡片 -->
    <div class="overview-cards">
      <el-card class="overview-card clickable" @click="showDetail('reservations')">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
            <el-icon size="32"><Tickets /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ overview.todayReservations || 0 }}</div>
            <div class="card-label">今日预约</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card clickable" @click="showDetail('checkins')">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
            <el-icon size="32"><Check /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ overview.todayCheckins || 0 }}</div>
            <div class="card-label">今日签到</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card clickable" @click="showDetail('inuse')">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
            <el-icon size="32"><Position /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ overview.inUseSeats || 0 }} / {{ overview.totalSeats || 0 }}</div>
            <div class="card-label">使用中座位</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #f56c6c, #f78989);">
            <el-icon size="32"><TrendCharts /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ overview.usageRate || 0 }}%</div>
            <div class="card-label">座位使用率</div>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 图表区域 -->
    <div class="charts-row">
      <el-card class="chart-card">
        <template #header>
          <span>近7天预约趋势</span>
        </template>
        <div class="chart-container">
          <div class="simple-chart">
            <div 
              v-for="(item, index) in dailyTrend" 
              :key="index" 
              class="chart-bar-wrapper"
            >
              <div 
                class="chart-bar" 
                :style="{ height: getBarHeight(item.count) + '%' }"
                :title="`${item.date}: ${item.count}次预约`"
              >
                <span class="bar-value">{{ item.count }}</span>
              </div>
              <span class="bar-label">{{ formatDate(item.date) }}</span>
            </div>
          </div>
        </div>
      </el-card>
      
      <el-card class="chart-card">
        <template #header>
          <span>今日时段分布</span>
        </template>
        <div class="chart-container">
          <div class="hourly-chart">
            <div 
              v-for="(item, index) in hourlyDistribution" 
              :key="index" 
              class="hourly-bar"
              :class="getHourlyClass(item.count)"
              :title="`${item.hour}: ${item.count}人`"
            >
              <span class="hour-label">{{ item.hour.split(':')[0] }}</span>
            </div>
          </div>
          <div class="hourly-legend">
            <span><span class="dot low"></span>空闲</span>
            <span><span class="dot medium"></span>适中</span>
            <span><span class="dot high"></span>繁忙</span>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 自习室使用率排行 -->
    <el-card class="ranking-card">
      <template #header>
        <div class="card-header-with-btn">
          <span>自习室使用率排行</span>
          <el-button type="primary" size="small" @click="exportRoomUsage">
            <el-icon><Download /></el-icon> 导出
          </el-button>
        </div>
      </template>
      <el-table :data="roomUsage" style="width: 100%">
        <el-table-column type="index" label="排名" width="80" />
        <el-table-column prop="roomName" label="自习室名称" width="150" />
        <el-table-column prop="reservationCount" label="预约数" width="100" />
        <el-table-column prop="totalSeats" label="总座位数" width="100" />
        <el-table-column label="使用率">
          <template #default="scope">
            <el-progress 
              :percentage="scope.row.usageRate" 
              :color="getUsageColor(scope.row.usageRate)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="700px">
      <template #footer>
        <el-button @click="dialogVisible = false">关闭</el-button>
        <el-button type="primary" @click="exportDetailData" :disabled="detailList.length === 0">
          <el-icon><Download /></el-icon> 导出当前数据
        </el-button>
      </template>
      <!-- 今日预约列表（带分页） -->
      <template v-if="detailType === 'reservations'">
        <el-table :data="paginatedList" max-height="350">
          <el-table-column prop="roomName" label="自习室" width="120" />
          <el-table-column prop="seatNo" label="座位" width="80" />
          <el-table-column prop="studentName" label="学生姓名" width="100" />
          <el-table-column prop="timeRange" label="时间段" width="150" />
          <el-table-column label="状态" width="80">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row.status)" size="small">
                {{ getStatusText(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
        <el-pagination
          v-if="detailList.length > 0"
          class="pagination"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20]"
          :total="detailList.length"
          layout="total, sizes, prev, pager, next"
          small
        />
      </template>

      <!-- 今日签到列表 -->
      <el-table v-if="detailType === 'checkins'" :data="detailList" max-height="400">
        <el-table-column prop="roomName" label="自习室" width="120" />
        <el-table-column prop="seatNo" label="座位" width="80" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column prop="timeRange" label="预约时段" width="150" />
        <el-table-column prop="checkinTime" label="签到时间" width="160" />
      </el-table>

      <!-- 使用中座位列表 -->
      <el-table v-if="detailType === 'inuse'" :data="detailList" max-height="400">
        <el-table-column prop="roomName" label="自习室" width="120" />
        <el-table-column prop="seatNo" label="座位" width="80" />
        <el-table-column prop="studentName" label="学生姓名" width="100" />
        <el-table-column label="使用时段" width="150">
          <template #default="scope">
            {{ scope.row.startTime }} - {{ scope.row.endTime }}
          </template>
        </el-table-column>
        <el-table-column prop="checkinTime" label="签到时间" width="160" />
      </el-table>

      <div v-if="detailList.length === 0" class="empty-tip">暂无数据</div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { Tickets, Check, Position, TrendCharts, Download } from '@element-plus/icons-vue';
import * as XLSX from 'xlsx';
import { 
  getOverview, getDailyTrend, getHourlyDistribution, getRoomUsage,
  getTodayReservations, getTodayCheckins, getInUseSeats 
} from '@/api/statistics';

const overview = ref({});
const dailyTrend = ref([]);
const hourlyDistribution = ref([]);
const roomUsage = ref([]);

const dialogVisible = ref(false);
const dialogTitle = ref('');
const detailType = ref('');
const detailList = ref([]);
const currentPage = ref(1);
const pageSize = ref(10);

// 分页后的列表
const paginatedList = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return detailList.value.slice(start, start + pageSize.value);
});

const fetchData = async () => {
  try {
    const [overviewData, trendData, hourlyData, usageData] = await Promise.all([
      getOverview(),
      getDailyTrend(7),
      getHourlyDistribution(),
      getRoomUsage()
    ]);
    overview.value = overviewData || {};
    dailyTrend.value = trendData || [];
    hourlyDistribution.value = hourlyData || [];
    roomUsage.value = usageData || [];
  } catch (e) {
    console.error('获取统计数据失败', e);
  }
};

const showDetail = async (type) => {
  detailType.value = type;
  detailList.value = [];
  currentPage.value = 1;
  
  try {
    if (type === 'reservations') {
      dialogTitle.value = '今日预约详情';
      detailList.value = await getTodayReservations() || [];
    } else if (type === 'checkins') {
      dialogTitle.value = '今日签到详情';
      detailList.value = await getTodayCheckins() || [];
    } else if (type === 'inuse') {
      dialogTitle.value = '使用中座位详情';
      detailList.value = await getInUseSeats() || [];
    }
    dialogVisible.value = true;
  } catch (e) {
    console.error('获取详情失败', e);
  }
};

const getBarHeight = (count) => {
  const max = Math.max(...dailyTrend.value.map(d => d.count), 1);
  return (count / max) * 100;
};

const formatDate = (dateStr) => {
  const date = new Date(dateStr);
  return `${date.getMonth() + 1}/${date.getDate()}`;
};

const getHourlyClass = (count) => {
  if (count < 5) return 'low';
  if (count < 15) return 'medium';
  return 'high';
};

const getUsageColor = (rate) => {
  if (rate >= 80) return '#f56c6c';
  if (rate >= 50) return '#e6a23c';
  return '#67c23a';
};

const getStatusType = (status) => {
  const types = { 0: 'warning', 1: 'success', 2: 'info', 3: 'info', 4: 'danger' };
  return types[status] || 'info';
};

const getStatusText = (status) => {
  const texts = { 0: '待签到', 1: '使用中', 2: '已结束', 3: '已取消', 4: '违约' };
  return texts[status] || '未知';
};

const exportDashboardData = () => {
  const wb = XLSX.utils.book_new();
  
  const overviewData = [
    ['数据统计面板概览'],
    ['今日预约', overview.value.todayReservations || 0],
    ['今日签到', overview.value.todayCheckins || 0],
    ['使用中座位', `${overview.value.inUseSeats || 0} / ${overview.value.totalSeats || 0}`],
    ['座位使用率', `${overview.value.usageRate || 0}%`],
    [''],
    ['近7天预约趋势'],
    ['日期', '预约次数'],
    ...dailyTrend.value.map(item => [item.date, item.count]),
    [''],
    ['今日时段分布'],
    ['时段', '人数'],
    ...hourlyDistribution.value.map(item => [item.hour, item.count])
  ];
  
  const ws1 = XLSX.utils.aoa_to_sheet(overviewData);
  XLSX.utils.book_append_sheet(wb, ws1, '概览数据');
  
  if (roomUsage.value.length > 0) {
    const roomUsageData = roomUsage.value.map((item, index) => ({
      '排名': index + 1,
      '自习室名称': item.roomName,
      '预约数': item.reservationCount,
      '总座位数': item.totalSeats,
      '使用率': `${item.usageRate}%`
    }));
    const ws2 = XLSX.utils.json_to_sheet(roomUsageData);
    XLSX.utils.book_append_sheet(wb, ws2, '自习室使用率排行');
  }
  
  const fileName = `数据统计面板_${new Date().toISOString().split('T')[0]}.xlsx`;
  XLSX.writeFile(wb, fileName);
};

const exportRoomUsage = () => {
  if (roomUsage.value.length === 0) {
    return;
  }
  
  const data = roomUsage.value.map((item, index) => ({
    '排名': index + 1,
    '自习室名称': item.roomName,
    '预约数': item.reservationCount,
    '总座位数': item.totalSeats,
    '使用率': `${item.usageRate}%`
  }));
  
  const ws = XLSX.utils.json_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '自习室使用率排行');
  
  const fileName = `自习室使用率排行_${new Date().toISOString().split('T')[0]}.xlsx`;
  XLSX.writeFile(wb, fileName);
};

const exportDetailData = () => {
  if (detailList.value.length === 0) {
    return;
  }
  
  let data = [];
  let sheetName = '';
  
  if (detailType.value === 'reservations') {
    data = detailList.value.map(item => ({
      '自习室': item.roomName,
      '座位': item.seatNo,
      '学生姓名': item.studentName,
      '时间段': item.timeRange,
      '状态': getStatusText(item.status)
    }));
    sheetName = '今日预约详情';
  } else if (detailType.value === 'checkins') {
    data = detailList.value.map(item => ({
      '自习室': item.roomName,
      '座位': item.seatNo,
      '学生姓名': item.studentName,
      '预约时段': item.timeRange,
      '签到时间': item.checkinTime
    }));
    sheetName = '今日签到详情';
  } else if (detailType.value === 'inuse') {
    data = detailList.value.map(item => ({
      '自习室': item.roomName,
      '座位': item.seatNo,
      '学生姓名': item.studentName,
      '使用时段': `${item.startTime} - ${item.endTime}`,
      '签到时间': item.checkinTime
    }));
    sheetName = '使用中座位详情';
  }
  
  const ws = XLSX.utils.json_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, sheetName);
  
  const fileName = `${sheetName}_${new Date().toISOString().split('T')[0]}.xlsx`;
  XLSX.writeFile(wb, fileName);
};

onMounted(() => { fetchData(); });
</script>

<style scoped>
.dashboard-page { padding: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 20px; }
.operation-bar { margin-bottom: 16px; }
.card-header-with-btn { display: flex; justify-content: space-between; align-items: center; }

.overview-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.overview-card { border-radius: 12px; }
.overview-card.clickable { cursor: pointer; transition: transform 0.2s, box-shadow 0.2s; }
.overview-card.clickable:hover { transform: translateY(-2px); box-shadow: 0 4px 12px rgba(0,0,0,0.1); }
.card-content { display: flex; align-items: center; }
.card-icon { width: 64px; height: 64px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; margin-right: 16px; }
.card-value { font-size: 28px; font-weight: 700; color: #303133; }
.card-label { font-size: 14px; color: #909399; margin-top: 4px; }

.charts-row { display: grid; grid-template-columns: repeat(2, 1fr); gap: 16px; margin-bottom: 20px; }
.chart-card { border-radius: 12px; }
.chart-container { height: 250px; padding: 10px 0; }

.simple-chart { display: flex; justify-content: space-around; align-items: flex-end; height: 200px; padding: 0 10px; }
.chart-bar-wrapper { display: flex; flex-direction: column; align-items: center; width: 40px; }
.chart-bar { width: 30px; background: linear-gradient(180deg, #409eff, #66b1ff); border-radius: 4px 4px 0 0; min-height: 20px; display: flex; align-items: flex-start; justify-content: center; transition: height 0.3s; }
.bar-value { font-size: 12px; color: #fff; padding-top: 4px; }
.bar-label { font-size: 12px; color: #909399; margin-top: 8px; }

.hourly-chart { display: flex; gap: 2px; height: 180px; align-items: flex-end; }
.hourly-bar { flex: 1; border-radius: 2px 2px 0 0; min-height: 20px; display: flex; align-items: flex-end; justify-content: center; padding-bottom: 4px; }
.hourly-bar.low { background: #67c23a; height: 30%; }
.hourly-bar.medium { background: #e6a23c; height: 60%; }
.hourly-bar.high { background: #f56c6c; height: 90%; }
.hour-label { font-size: 10px; color: #fff; }

.hourly-legend { display: flex; justify-content: center; gap: 20px; margin-top: 12px; font-size: 12px; color: #606266; }
.dot { display: inline-block; width: 10px; height: 10px; border-radius: 50%; margin-right: 4px; }
.dot.low { background: #67c23a; }
.dot.medium { background: #e6a23c; }
.dot.high { background: #f56c6c; }

.ranking-card { border-radius: 12px; }
.empty-tip { text-align: center; color: #909399; padding: 40px 0; }
.pagination { margin-top: 16px; justify-content: flex-end; }

@media (max-width: 1200px) {
  .overview-cards { grid-template-columns: repeat(2, 1fr); }
  .charts-row { grid-template-columns: 1fr; }
}
</style>
