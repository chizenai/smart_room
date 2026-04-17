<template>
  <div class="study-stats-page">
    <h2 class="page-title">学习统计</h2>
    
    <!-- 统计卡片 -->
    <div class="stats-cards">
      <el-card class="stat-card">
        <div class="stat-icon" style="background: #409eff;">
          <el-icon size="28"><Timer /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ formatMinutes(weekStats.totalMinutes || 0) }}</div>
          <div class="stat-label">本周学习时长</div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: #67c23a;">
          <el-icon size="28"><Calendar /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ weekStats.totalDays || 0 }} 天</div>
          <div class="stat-label">本周学习天数</div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: #e6a23c;">
          <el-icon size="28"><TrendCharts /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ formatMinutes(monthStats.totalMinutes || 0) }}</div>
          <div class="stat-label">本月学习时长</div>
        </div>
      </el-card>
      
      <el-card class="stat-card">
        <div class="stat-icon" style="background: #f56c6c;">
          <el-icon size="28"><Trophy /></el-icon>
        </div>
        <div class="stat-info">
          <div class="stat-value">{{ monthStats.totalDays || 0 }} 天</div>
          <div class="stat-label">本月学习天数</div>
        </div>
      </el-card>
    </div>
    
    <!-- 日历热力图 -->
    <el-card class="chart-card">
      <template #header>
        <div class="card-header">
          <span>学习日历</span>
          <el-date-picker
            v-model="selectedMonth"
            type="month"
            placeholder="选择月份"
            format="YYYY年MM月"
            value-format="YYYY-MM"
            @change="fetchDailyRecords"
          />
        </div>
      </template>
      <div class="calendar-grid">
        <div class="weekday-header">
          <span v-for="day in ['日', '一', '二', '三', '四', '五', '六']" :key="day">{{ day }}</span>
        </div>
        <div class="calendar-days">
          <div
            v-for="(day, index) in calendarDays"
            :key="index"
            class="calendar-day"
            :class="getDayClass(day)"
            :title="day.date ? `${day.date}: ${formatMinutes(day.minutes)}` : ''"
          >
            <span v-if="day.date">{{ day.dayNum }}</span>
          </div>
        </div>
        <div class="calendar-legend">
          <span>少</span>
          <div class="legend-item level-0"></div>
          <div class="legend-item level-1"></div>
          <div class="legend-item level-2"></div>
          <div class="legend-item level-3"></div>
          <div class="legend-item level-4"></div>
          <span>多</span>
        </div>
      </div>
    </el-card>
    
    <!-- 每日详情 -->
    <el-card class="detail-card">
      <template #header>
        <span>最近学习记录</span>
      </template>
      <el-table :data="recentRecords" style="width: 100%">
        <el-table-column prop="studyDate" label="日期" width="120" />
        <el-table-column label="学习时长">
          <template #default="scope">
            {{ formatMinutes(scope.row.totalMinutes) }}
          </template>
        </el-table-column>
        <el-table-column label="进度">
          <template #default="scope">
            <el-progress 
              :percentage="Math.min(100, scope.row.totalMinutes / 480 * 100)" 
              :color="getProgressColor(scope.row.totalMinutes)"
            />
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { Timer, Calendar, TrendCharts, Trophy } from '@element-plus/icons-vue';
import { getStudyStats, getDailyRecords } from '@/api/studyRecord';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();
const weekStats = ref({});
const monthStats = ref({});
const dailyRecords = ref([]);
const selectedMonth = ref(new Date().toISOString().slice(0, 7));

const formatMinutes = (minutes) => {
  if (!minutes) return '0分钟';
  const hours = Math.floor(minutes / 60);
  const mins = minutes % 60;
  if (hours > 0) {
    return mins > 0 ? `${hours}小时${mins}分钟` : `${hours}小时`;
  }
  return `${mins}分钟`;
};

const getProgressColor = (minutes) => {
  if (minutes >= 480) return '#67c23a';
  if (minutes >= 240) return '#409eff';
  if (minutes >= 120) return '#e6a23c';
  return '#f56c6c';
};

const calendarDays = computed(() => {
  const [year, month] = selectedMonth.value.split('-').map(Number);
  const firstDay = new Date(year, month - 1, 1);
  const lastDay = new Date(year, month, 0);
  const days = [];
  
  // 填充月初空白
  for (let i = 0; i < firstDay.getDay(); i++) {
    days.push({ date: null });
  }
  
  // 填充日期
  for (let d = 1; d <= lastDay.getDate(); d++) {
    const dateStr = `${year}-${String(month).padStart(2, '0')}-${String(d).padStart(2, '0')}`;
    const record = dailyRecords.value.find(r => r.studyDate === dateStr);
    days.push({
      date: dateStr,
      dayNum: d,
      minutes: record?.totalMinutes || 0
    });
  }
  
  return days;
});

const recentRecords = computed(() => {
  return [...dailyRecords.value].reverse().slice(0, 10);
});

const getDayClass = (day) => {
  if (!day.date) return 'empty';
  const minutes = day.minutes || 0;
  if (minutes === 0) return 'level-0';
  if (minutes < 60) return 'level-1';
  if (minutes < 180) return 'level-2';
  if (minutes < 360) return 'level-3';
  return 'level-4';
};

const fetchStats = async () => {
  if (!userStore.userId) return;
  try {
    const [week, month] = await Promise.all([
      getStudyStats(userStore.userId, { period: 'week' }),
      getStudyStats(userStore.userId, { period: 'month' })
    ]);
    weekStats.value = week || {};
    monthStats.value = month || {};
  } catch (e) {
    console.error('获取统计失败', e);
  }
};

const fetchDailyRecords = async () => {
  if (!userStore.userId) return;
  const [year, month] = selectedMonth.value.split('-');
  const startDate = `${year}-${month}-01`;
  const endDate = new Date(year, month, 0).toISOString().split('T')[0];
  
  try {
    const data = await getDailyRecords(userStore.userId, startDate, endDate);
    dailyRecords.value = data || [];
  } catch (e) {
    console.error('获取每日记录失败', e);
  }
};

onMounted(() => {
  fetchStats();
  fetchDailyRecords();
});
</script>

<style scoped>
.study-stats-page { padding: 20px; }
.page-title { font-size: 20px; font-weight: 600; margin-bottom: 20px; }

.stats-cards { display: grid; grid-template-columns: repeat(4, 1fr); gap: 16px; margin-bottom: 20px; }
.stat-card { display: flex; align-items: center; padding: 20px; }
.stat-icon { width: 56px; height: 56px; border-radius: 12px; display: flex; align-items: center; justify-content: center; color: #fff; margin-right: 16px; }
.stat-value { font-size: 24px; font-weight: 600; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }

.chart-card, .detail-card { margin-bottom: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }

.calendar-grid { padding: 10px 0; }
.weekday-header { display: grid; grid-template-columns: repeat(7, 1fr); text-align: center; color: #909399; font-size: 12px; margin-bottom: 8px; }
.calendar-days { display: grid; grid-template-columns: repeat(7, 1fr); gap: 4px; }
.calendar-day { aspect-ratio: 1; display: flex; align-items: center; justify-content: center; border-radius: 4px; font-size: 12px; cursor: default; }
.calendar-day.empty { background: transparent; }
.calendar-day.level-0 { background: #ebeef5; color: #909399; }
.calendar-day.level-1 { background: #d9ecff; color: #409eff; }
.calendar-day.level-2 { background: #a0cfff; color: #fff; }
.calendar-day.level-3 { background: #409eff; color: #fff; }
.calendar-day.level-4 { background: #337ecc; color: #fff; }

.calendar-legend { display: flex; align-items: center; justify-content: flex-end; gap: 4px; margin-top: 12px; font-size: 12px; color: #909399; }
.legend-item { width: 12px; height: 12px; border-radius: 2px; }
.legend-item.level-0 { background: #ebeef5; }
.legend-item.level-1 { background: #d9ecff; }
.legend-item.level-2 { background: #a0cfff; }
.legend-item.level-3 { background: #409eff; }
.legend-item.level-4 { background: #337ecc; }

@media (max-width: 768px) {
  .stats-cards { grid-template-columns: repeat(2, 1fr); }
}
</style>
