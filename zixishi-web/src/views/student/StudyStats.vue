<template>
  <div class="study-stats-page">
    <h2 class="page-title">学习统计与深度分析</h2>
    
    <el-tabs v-model="activeTab" class="stats-tabs">
      <el-tab-pane label="学习概览" name="overview">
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
      </el-tab-pane>

      <el-tab-pane label="时段偏好分析" name="preference">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>24小时时段分布</span>
              <el-button type="primary" size="small" @click="fetchTimePreference">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
          </template>
          <div ref="hourChartRef" class="chart-container"></div>
        </el-card>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>最活跃时段TOP5</span>
              </template>
              <div class="top-hours-list">
                <div 
                  v-for="(item, index) in topHours" 
                  :key="index" 
                  class="top-hour-item"
                >
                  <div class="rank" :class="'rank-' + (index + 1)">
                    {{ index + 1 }}
                  </div>
                  <div class="hour-info">
                    <div class="hour-range">{{ item.hourOfDay }}:00 - {{ item.hourOfDay + 1 }}:00</div>
                    <div class="hour-stats">
                      学习{{ item.studyCount }}次 · 共{{ formatMinutes(item.totalMinutes) }}
                    </div>
                  </div>
                  <el-progress 
                    :percentage="Math.round(item.totalMinutes / maxMinutes * 100)" 
                    :show-text="false"
                    :color="getRankColor(index)"
                  />
                </div>
              </div>
            </el-card>
          </el-col>
          
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>时段偏好分布</span>
              </template>
              <div ref="periodChartRef" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>

        <el-alert 
          title="学习建议" 
          type="info" 
          show-icon
          :closable="false"
          class="suggestion-alert"
        >
          <p>根据您的学习时段偏好分析，建议您：</p>
          <ul>
            <li v-if="topHours.length > 0">
              您最活跃的学习时段是 <strong>{{ topHours[0].hourOfDay }}:00</strong>，建议将重要的学习任务安排在此时段
            </li>
            <li v-if="periodPreference.morning > periodPreference.evening">
              您在 <strong>早晨</strong> 的学习效率相对更高，可以尝试早起学习
            </li>
            <li v-else-if="periodPreference.evening > periodPreference.morning">
              您在 <strong>晚上</strong> 的学习效率相对更高，适合安排需要专注的学习内容
            </li>
            <li>建议保持相对固定的学习时段，有助于形成学习生物钟</li>
          </ul>
        </el-alert>
      </el-tab-pane>

      <el-tab-pane label="学习效率分析" name="efficiency">
        <el-card class="chart-card">
          <template #header>
            <div class="card-header">
              <span>效率趋势分析</span>
              <el-date-picker
                v-model="efficiencyDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                @change="fetchEfficiencyAnalysis"
              />
            </div>
          </template>
          <div ref="efficiencyChartRef" class="chart-container"></div>
        </el-card>

        <el-row :gutter="20">
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="efficiency-stat">
                <div class="efficiency-icon" style="background: #67c23a;">
                  <el-icon size="32"><TrendCharts /></el-icon>
                </div>
                <div class="efficiency-value">
                  <span class="number">{{ efficiencySummary.avgEfficiency || 0 }}</span>
                  <span class="unit">分</span>
                </div>
                <div class="efficiency-label">平均效率评分</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="efficiency-stat">
                <div class="efficiency-icon" style="background: #409eff;">
                  <el-icon size="32"><Timer /></el-icon>
                </div>
                <div class="efficiency-value">
                  <span class="number">{{ formatMinutes(efficiencySummary.totalPlannedMinutes || 0) }}</span>
                </div>
                <div class="efficiency-label">计划学习时长</div>
              </div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card class="stat-card">
              <div class="efficiency-stat">
                <div class="efficiency-icon" style="background: #e6a23c;">
                  <el-icon size="32"><Check /></el-icon>
                </div>
                <div class="efficiency-value">
                  <span class="number">{{ formatMinutes(efficiencySummary.totalActualMinutes || 0) }}</span>
                </div>
                <div class="efficiency-label">实际学习时长</div>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-row :gutter="20" style="margin-top: 20px;">
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>各时段效率对比</span>
              </template>
              <div ref="hourEfficiencyChartRef" class="chart-container"></div>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="chart-card">
              <template #header>
                <span>每周各天效率对比</span>
              </template>
              <div ref="weekdayEfficiencyChartRef" class="chart-container"></div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <el-tab-pane label="学习报告" name="report">
        <el-card class="action-card">
          <div class="report-actions">
            <span class="action-title">生成新报告</span>
            <div class="action-controls">
              <el-select v-model="newReportType" placeholder="报告类型" style="width: 150px;">
                <el-option label="周报告" value="WEEKLY" />
                <el-option label="月报告" value="MONTHLY" />
              </el-select>
              <el-date-picker
                v-model="reportDateRange"
                type="daterange"
                range-separator="至"
                start-placeholder="开始日期"
                end-placeholder="结束日期"
                value-format="YYYY-MM-DD"
                style="width: 240px;"
              />
              <el-button type="primary" @click="generateNewReport" :loading="generatingReport">
                <el-icon><Document /></el-icon> 生成报告
              </el-button>
            </div>
          </div>
        </el-card>

        <el-card class="report-card">
          <template #header>
            <div class="card-header">
              <span>历史报告列表</span>
              <el-badge :value="unreadReportCount" :hidden="unreadReportCount === 0" class="unread-badge">
                <el-tag type="danger" size="small">未读报告</el-tag>
              </el-badge>
            </div>
          </template>
          
          <div v-if="reportList.length === 0" class="empty-state">
            <el-empty description="暂无学习报告，点击上方按钮生成您的第一份报告" />
          </div>

          <div v-else class="report-list">
            <div 
              v-for="report in reportList" 
              :key="report.id" 
              class="report-item"
              :class="{ 'report-unread': !report.isRead }"
              @click="viewReport(report)"
            >
              <div class="report-icon">
                <el-icon size="32"><Document /></el-icon>
              </div>
              <div class="report-content">
                <div class="report-title">
                  {{ report.reportType === 'WEEKLY' ? '周学习报告' : '月学习报告' }}
                  <el-tag v-if="!report.isRead" type="danger" size="small" effect="dark">NEW</el-tag>
                </div>
                <div class="report-period">
                  报告周期：{{ report.startDate }} 至 {{ report.endDate }}
                </div>
                <div class="report-summary">
                  总学习时长 {{ formatMinutes(report.totalMinutes || 0) }} · 学习 {{ report.studyDays || 0 }} 天
                </div>
              </div>
              <div class="report-action">
                <el-button type="primary" text>
                  查看详情 <el-icon><ArrowRight /></el-icon>
                </el-button>
              </div>
            </div>
          </div>
        </el-card>

        <el-dialog v-model="showReportDialog" :title="currentReportTitle" width="800px">
          <div v-if="currentReport" class="report-detail">
            <div class="report-period">
              <el-icon><Calendar /></el-icon>
              报告周期：{{ currentReport.startDate }} 至 {{ currentReport.endDate }}
            </div>

            <el-divider />

            <div class="report-section">
              <h3><el-icon><DataLine /></el-icon> 学习统计概览</h3>
              <div class="stats-grid">
                <div class="stat-item">
                  <div class="stat-value">{{ formatMinutes(currentReport.totalMinutes || 0) }}</div>
                  <div class="stat-label">总学习时长</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ currentReport.studyDays || 0 }} 天</div>
                  <div class="stat-label">学习天数</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ formatMinutes(currentReport.avgDailyMinutes || 0) }}</div>
                  <div class="stat-label">日均学习时长</div>
                </div>
                <div class="stat-item">
                  <div class="stat-value">{{ currentReport.avgEfficiency || 0 }} 分</div>
                  <div class="stat-label">平均效率</div>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="report-section">
              <h3><el-icon><Sunny /></el-icon> 学习亮点</h3>
              <div class="highlight-list">
                <div 
                  v-for="(highlight, index) in parsedStrengths" 
                  :key="index" 
                  class="highlight-item"
                >
                  <el-icon color="#67c23a"><CircleCheck /></el-icon>
                  <span>{{ highlight }}</span>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="report-section">
              <h3><el-icon><Warning /></el-icon> 需要改进</h3>
              <div class="weakness-list">
                <div 
                  v-for="(weakness, index) in parsedWeaknesses" 
                  :key="index" 
                  class="weakness-item"
                >
                  <el-icon color="#e6a23c"><Warning /></el-icon>
                  <span>{{ weakness }}</span>
                </div>
              </div>
            </div>

            <el-divider />

            <div class="report-section">
              <h3><el-icon><Lightning /></el-icon> 个性化学习建议</h3>
              <el-alert type="success" :closable="false" show-icon>
                <ul class="suggestion-list">
                  <li v-for="(suggestion, index) in parsedSuggestions" :key="index">
                    {{ suggestion }}
                  </li>
                </ul>
              </el-alert>
            </div>

            <el-divider />

            <div class="report-section">
              <h3><el-icon><Coin /></el-icon> 积分奖励</h3>
              <el-alert type="warning" :closable="false" show-icon title="报告生成奖励">
                根据您本次报告周期的学习表现，您已获得 <strong>{{ currentReport.pointsEarned || 0 }}</strong> 积分奖励！
              </el-alert>
            </div>
          </div>
        </el-dialog>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue';
import { useUserStore } from '@/store/user';
import { ElMessage } from 'element-plus';
import * as echarts from 'echarts';
import {
  Timer, Calendar, TrendCharts, Trophy, Refresh, Document, 
  ArrowRight, DataLine, Sunny, Warning, Lightning, Coin, CircleCheck
} from '@element-plus/icons-vue';
import { getStudyStats, getDailyRecords } from '@/api/studyRecord';
import {
  getTimePreference, getTopHours, getPeriodPreference,
  getEfficiencyAnalysis, getEfficiencySummary, getEfficiencyByHour, getEfficiencyByDayOfWeek,
  getReportList, getLatestReport, generateReport, markReportAsRead, getUnreadReportCount, getReportDetails
} from '@/api/studyAnalytics';

const userStore = useUserStore();
const activeTab = ref('overview');

const weekStats = ref({});
const monthStats = ref({});
const dailyRecords = ref([]);
const selectedMonth = ref(new Date().toISOString().slice(0, 7));

const timePreference = ref([]);
const topHours = ref([]);
const periodPreference = ref({});
const maxMinutes = ref(0);

const efficiencyData = ref([]);
const efficiencySummary = ref({});
const efficiencyByHour = ref([]);
const efficiencyByWeekday = ref([]);
const efficiencyDateRange = ref([]);

const reportList = ref([]);
const unreadReportCount = ref(0);
const showReportDialog = ref(false);
const currentReport = ref(null);
const newReportType = ref('WEEKLY');
const reportDateRange = ref([]);
const generatingReport = ref(false);

const hourChartRef = ref(null);
const periodChartRef = ref(null);
const efficiencyChartRef = ref(null);
const hourEfficiencyChartRef = ref(null);
const weekdayEfficiencyChartRef = ref(null);

let hourChart = null;
let periodChart = null;
let efficiencyChart = null;
let hourEfficiencyChart = null;
let weekdayEfficiencyChart = null;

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

const getRankColor = (index) => {
  const colors = ['#f56c6c', '#e6a23c', '#409eff', '#67c23a', '#909399'];
  return colors[index] || '#909399';
};

const calendarDays = computed(() => {
  const [year, month] = selectedMonth.value.split('-').map(Number);
  const firstDay = new Date(year, month - 1, 1);
  const lastDay = new Date(year, month, 0);
  const days = [];
  
  for (let i = 0; i < firstDay.getDay(); i++) {
    days.push({ date: null });
  }
  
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

const currentReportTitle = computed(() => {
  if (!currentReport.value) return '学习报告';
  return currentReport.value.reportType === 'WEEKLY' ? '周学习报告' : '月学习报告';
});

const parsedStrengths = computed(() => {
  if (!currentReport.value?.strengths) return [];
  try {
    return JSON.parse(currentReport.value.strengths);
  } catch {
    return [currentReport.value.strengths];
  }
});

const parsedWeaknesses = computed(() => {
  if (!currentReport.value?.weaknesses) return [];
  try {
    return JSON.parse(currentReport.value.weaknesses);
  } catch {
    return [currentReport.value.weaknesses];
  }
});

const parsedSuggestions = computed(() => {
  if (!currentReport.value?.suggestions) return [];
  try {
    return JSON.parse(currentReport.value.suggestions);
  } catch {
    return [currentReport.value.suggestions];
  }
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

const fetchTimePreference = async () => {
  if (!userStore.userId) return;
  try {
    const [preference, top, period] = await Promise.all([
      getTimePreference(userStore.userId),
      getTopHours(userStore.userId),
      getPeriodPreference(userStore.userId)
    ]);
    timePreference.value = preference || [];
    topHours.value = top || [];
    periodPreference.value = period || {};
    
    if (topHours.value.length > 0) {
      maxMinutes.value = Math.max(...topHours.value.map(t => t.totalMinutes));
    }
    
    nextTick(() => {
      renderHourChart();
      renderPeriodChart();
    });
  } catch (e) {
    console.error('获取时段偏好失败', e);
  }
};

const fetchEfficiencyAnalysis = async () => {
  if (!userStore.userId) return;
  
  let startDate = null;
  let endDate = null;
  
  if (efficiencyDateRange.value && efficiencyDateRange.value.length === 2) {
    [startDate, endDate] = efficiencyDateRange.value;
  }
  
  try {
    const [data, summary, byHour, byWeekday] = await Promise.all([
      getEfficiencyAnalysis(userStore.userId),
      getEfficiencySummary(userStore.userId, startDate, endDate),
      getEfficiencyByHour(userStore.userId, startDate, endDate),
      getEfficiencyByDayOfWeek(userStore.userId, startDate, endDate)
    ]);
    efficiencyData.value = data || [];
    efficiencySummary.value = summary || {};
    efficiencyByHour.value = byHour || [];
    efficiencyByWeekday.value = byWeekday || [];
    
    nextTick(() => {
      renderEfficiencyChart();
      renderHourEfficiencyChart();
      renderWeekdayEfficiencyChart();
    });
  } catch (e) {
    console.error('获取效率分析失败', e);
  }
};

const fetchReports = async () => {
  if (!userStore.userId) return;
  try {
    const [list, unread] = await Promise.all([
      getReportList(userStore.userId, 20),
      getUnreadReportCount(userStore.userId)
    ]);
    reportList.value = list || [];
    unreadReportCount.value = unread || 0;
  } catch (e) {
    console.error('获取报告列表失败', e);
  }
};

const generateNewReport = async () => {
  if (!userStore.userId) return;
  if (!reportDateRange.value || reportDateRange.value.length !== 2) {
    ElMessage.warning('请选择报告日期范围');
    return;
  }
  
  generatingReport.value = true;
  try {
    await generateReport(
      userStore.userId, 
      newReportType.value, 
      reportDateRange.value[0], 
      reportDateRange.value[1]
    );
    ElMessage.success('报告生成成功！');
    fetchReports();
  } catch (e) {
    console.error('生成报告失败', e);
    ElMessage.error(e.message || '生成报告失败');
  } finally {
    generatingReport.value = false;
  }
};

const viewReport = async (report) => {
  if (!report.id) return;
  try {
    const details = await getReportDetails(report.id);
    currentReport.value = details || report;
    
    if (!report.isRead) {
      await markReportAsRead(report.id);
      report.isRead = true;
      unreadReportCount.value = Math.max(0, unreadReportCount.value - 1);
    }
    
    showReportDialog.value = true;
  } catch (e) {
    console.error('获取报告详情失败', e);
  }
};

const renderHourChart = () => {
  if (!hourChartRef.value) return;
  if (hourChart) hourChart.dispose();
  
  hourChart = echarts.init(hourChartRef.value);
  
  const hours = Array.from({ length: 24 }, (_, i) => i);
  const data = hours.map(hour => {
    const item = timePreference.value.find(t => t.hourOfDay === hour);
    return item ? item.totalMinutes : 0;
  });
  
  const option = {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => {
        const hour = params[0].axisValue;
        const minutes = params[0].value;
        return `${hour}:00 - ${hour + 1}:00<br/>学习时长: ${formatMinutes(minutes)}`;
      }
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: hours.map(h => `${h}:00`),
      axisLabel: {
        rotate: 45,
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      axisLabel: {
        formatter: (value) => `${Math.floor(value / 60)}h`
      }
    },
    series: [{
      data: data,
      type: 'bar',
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#409eff' },
          { offset: 1, color: '#66b1ff' }
        ])
      }
    }]
  };
  
  hourChart.setOption(option);
};

const renderPeriodChart = () => {
  if (!periodChartRef.value) return;
  if (periodChart) periodChart.dispose();
  
  periodChart = echarts.init(periodChartRef.value);
  
  const data = [
    { name: '早晨', value: periodPreference.value.morning || 0 },
    { name: '上午', value: periodPreference.value.afternoon || 0 },
    { name: '下午', value: periodPreference.value.evening || 0 },
    { name: '晚上', value: periodPreference.value.night || 0 }
  ];
  
  const option = {
    tooltip: {
      trigger: 'item',
      formatter: '{a} <br/>{b}: {c}次 ({d}%)'
    },
    legend: {
      orient: 'vertical',
      right: 10,
      top: 'center'
    },
    series: [{
      name: '时段偏好',
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 14,
          fontWeight: 'bold'
        }
      },
      data: data,
      color: ['#67c23a', '#409eff', '#e6a23c', '#f56c6c']
    }]
  };
  
  periodChart.setOption(option);
};

const renderEfficiencyChart = () => {
  if (!efficiencyChartRef.value) return;
  if (efficiencyChart) efficiencyChart.dispose();
  
  efficiencyChart = echarts.init(efficiencyChartRef.value);
  
  const dates = efficiencyData.value.map(d => d.studyDate);
  const efficiency = efficiencyData.value.map(d => d.efficiencyScore || 0);
  const distraction = efficiencyData.value.map(d => d.distractionCount || 0);
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    legend: {
      data: ['效率评分', '分心次数']
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: dates,
      axisLabel: {
        rotate: 45,
        fontSize: 10
      }
    },
    yAxis: [
      {
        type: 'value',
        name: '效率评分',
        min: 0,
        max: 100
      },
      {
        type: 'value',
        name: '分心次数',
        position: 'right'
      }
    ],
    series: [
      {
        name: '效率评分',
        type: 'line',
        data: efficiency,
        smooth: true,
        itemStyle: {
          color: '#67c23a'
        },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        }
      },
      {
        name: '分心次数',
        type: 'bar',
        yAxisIndex: 1,
        data: distraction,
        itemStyle: {
          color: '#f56c6c'
        }
      }
    ]
  };
  
  efficiencyChart.setOption(option);
};

const renderHourEfficiencyChart = () => {
  if (!hourEfficiencyChartRef.value) return;
  if (hourEfficiencyChart) hourEfficiencyChart.dispose();
  
  hourEfficiencyChart = echarts.init(hourEfficiencyChartRef.value);
  
  const hours = efficiencyByHour.value.map(h => `${h.hourOfDay}:00`);
  const avgEfficiency = efficiencyByHour.value.map(h => h.avgEfficiency || 0);
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    grid: {
      left: '3%',
      right: '4%',
      bottom: '3%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      data: hours,
      axisLabel: {
        rotate: 45,
        fontSize: 10
      }
    },
    yAxis: {
      type: 'value',
      name: '平均效率',
      min: 0,
      max: 100
    },
    series: [{
      data: avgEfficiency,
      type: 'line',
      smooth: true,
      itemStyle: {
        color: '#409eff'
      },
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
          { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
        ])
      }
    }]
  };
  
  hourEfficiencyChart.setOption(option);
};

const renderWeekdayEfficiencyChart = () => {
  if (!weekdayEfficiencyChartRef.value) return;
  if (weekdayEfficiencyChart) weekdayEfficiencyChart.dispose();
  
  weekdayEfficiencyChart = echarts.init(weekdayEfficiencyChartRef.value);
  
  const weekdays = ['周日', '周一', '周二', '周三', '周四', '周五', '周六'];
  const data = weekdays.map((day, index) => {
    const item = efficiencyByWeekday.value.find(w => w.dayOfWeek === index);
    return item ? item.avgEfficiency || 0 : 0;
  });
  
  const option = {
    tooltip: {
      trigger: 'axis'
    },
    radar: {
      indicator: weekdays.map((day, i) => ({
        name: day,
        max: 100
      }))
    },
    series: [{
      type: 'radar',
      data: [{
        value: data,
        name: '学习效率',
        areaStyle: {
          color: 'rgba(230, 162, 60, 0.3)'
        }
      }],
      itemStyle: {
        color: '#e6a23c'
      }
    }]
  };
  
  weekdayEfficiencyChart.setOption(option);
};

watch(activeTab, (newVal) => {
  if (newVal === 'preference') {
    nextTick(() => fetchTimePreference());
  } else if (newVal === 'efficiency') {
    nextTick(() => fetchEfficiencyAnalysis());
  } else if (newVal === 'report') {
    fetchReports();
  }
});

onMounted(() => {
  fetchStats();
  fetchDailyRecords();
});

onUnmounted(() => {
  if (hourChart) hourChart.dispose();
  if (periodChart) periodChart.dispose();
  if (efficiencyChart) efficiencyChart.dispose();
  if (hourEfficiencyChart) hourEfficiencyChart.dispose();
  if (weekdayEfficiencyChart) weekdayEfficiencyChart.dispose();
});
</script>

<style scoped>
.study-stats-page { 
  padding: 20px; 
  background: #f5f7fa;
  min-height: 100vh;
}

.page-title { 
  font-size: 24px; 
  font-weight: 600; 
  margin-bottom: 20px;
  color: #303133;
}

.stats-tabs {
  background: #fff;
  border-radius: 12px;
  padding: 0 20px;
}

.stats-cards { 
  display: grid; 
  grid-template-columns: repeat(4, 1fr); 
  gap: 16px; 
  margin-bottom: 20px; 
}

.stat-card { 
  display: flex; 
  align-items: center; 
  padding: 20px; 
  border-radius: 12px;
}

.stat-icon { 
  width: 56px; 
  height: 56px; 
  border-radius: 12px; 
  display: flex; 
  align-items: center; 
  justify-content: center; 
  color: #fff; 
  margin-right: 16px; 
}

.stat-value { 
  font-size: 24px; 
  font-weight: 600; 
  color: #303133; 
}

.stat-label { 
  font-size: 14px; 
  color: #909399; 
  margin-top: 4px; 
}

.chart-card, .detail-card { 
  margin-bottom: 20px; 
  border-radius: 12px;
}

.card-header { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
}

.calendar-grid { 
  padding: 10px 0; 
}

.weekday-header { 
  display: grid; 
  grid-template-columns: repeat(7, 1fr); 
  text-align: center; 
  color: #909399; 
  font-size: 12px; 
  margin-bottom: 8px; 
}

.calendar-days { 
  display: grid; 
  grid-template-columns: repeat(7, 1fr); 
  gap: 4px; 
}

.calendar-day { 
  aspect-ratio: 1; 
  display: flex; 
  align-items: center; 
  justify-content: center; 
  border-radius: 4px; 
  font-size: 12px; 
  cursor: default; 
}

.calendar-day.empty { background: transparent; }
.calendar-day.level-0 { background: #ebeef5; color: #909399; }
.calendar-day.level-1 { background: #d9ecff; color: #409eff; }
.calendar-day.level-2 { background: #a0cfff; color: #fff; }
.calendar-day.level-3 { background: #409eff; color: #fff; }
.calendar-day.level-4 { background: #337ecc; color: #fff; }

.calendar-legend { 
  display: flex; 
  align-items: center; 
  justify-content: flex-end; 
  gap: 4px; 
  margin-top: 12px; 
  font-size: 12px; 
  color: #909399; 
}

.legend-item { 
  width: 12px; 
  height: 12px; 
  border-radius: 2px; 
}

.legend-item.level-0 { background: #ebeef5; }
.legend-item.level-1 { background: #d9ecff; }
.legend-item.level-2 { background: #a0cfff; }
.legend-item.level-3 { background: #409eff; }
.legend-item.level-4 { background: #337ecc; }

.chart-container {
  height: 300px;
}

.top-hours-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.top-hour-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.rank {
  width: 28px;
  height: 28px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  color: #fff;
  font-size: 14px;
}

.rank-1 { background: linear-gradient(135deg, #f56c6c, #f78989); }
.rank-2 { background: linear-gradient(135deg, #e6a23c, #ebb563); }
.rank-3 { background: linear-gradient(135deg, #409eff, #66b1ff); }
.rank-4, .rank-5 { background: #909399; }

.hour-info {
  flex: 1;
}

.hour-range {
  font-size: 14px;
  font-weight: 600;
  color: #303133;
}

.hour-stats {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.suggestion-alert {
  margin-top: 20px;
}

.suggestion-alert ul {
  margin: 0;
  padding-left: 20px;
}

.suggestion-alert li {
  margin: 8px 0;
}

.efficiency-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.efficiency-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-bottom: 12px;
}

.efficiency-value {
  display: flex;
  align-items: baseline;
  gap: 4px;
}

.efficiency-value .number {
  font-size: 32px;
  font-weight: 700;
  color: #303133;
}

.efficiency-value .unit {
  font-size: 14px;
  color: #909399;
}

.efficiency-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.action-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.report-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.action-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.action-controls {
  display: flex;
  gap: 12px;
  align-items: center;
  flex-wrap: wrap;
}

.report-card {
  border-radius: 12px;
}

.unread-badge {
  margin-left: 12px;
}

.empty-state {
  padding: 40px 0;
}

.report-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.report-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 2px solid transparent;
}

.report-item:hover {
  background: #ecf5ff;
  border-color: #409eff;
}

.report-item.report-unread {
  background: #fff7e6;
  border-left: 4px solid #e6a23c;
}

.report-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  background: linear-gradient(135deg, #409eff, #66b1ff);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.report-content {
  flex: 1;
}

.report-title {
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  display: flex;
  align-items: center;
  gap: 8px;
}

.report-period {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.report-summary {
  font-size: 13px;
  color: #606266;
  margin-top: 4px;
}

.report-action {
  flex-shrink: 0;
}

.report-detail {
  padding: 10px 0;
}

.report-period {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: #606266;
  background: #f5f7fa;
  padding: 12px 16px;
  border-radius: 8px;
}

.report-section {
  margin-bottom: 16px;
}

.report-section h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 16px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stats-grid .stat-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stats-grid .stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #409eff;
}

.stats-grid .stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.highlight-list, .weakness-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.highlight-item, .weakness-item {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  padding: 12px;
  background: #f5f7fa;
  border-radius: 8px;
}

.suggestion-list {
  margin: 0;
  padding-left: 20px;
}

.suggestion-list li {
  margin: 8px 0;
  line-height: 1.6;
}

@media (max-width: 768px) {
  .stats-cards { 
    grid-template-columns: repeat(2, 1fr); 
  }
  
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .report-actions {
    flex-direction: column;
    align-items: flex-start;
  }
  
  .action-controls {
    width: 100%;
    flex-direction: column;
  }
  
  .action-controls > * {
    width: 100%;
  }
}
</style>
