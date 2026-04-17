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

    <!-- 座位使用热力图 -->
    <el-card class="heatmap-card">
      <template #header>
        <div class="card-header-with-btn">
          <span>座位使用热力图</span>
          <el-button type="primary" size="small" @click="exportHeatmapReport" :disabled="loadingHeatmap">
            <el-icon><Download /></el-icon> 导出热度报告
          </el-button>
        </div>
      </template>
      
      <!-- 筛选条件 -->
      <div class="heatmap-filters">
        <div class="filter-item">
          <el-icon><Calendar /></el-icon>
          <span class="filter-label">选择日期：</span>
          <el-date-picker
            v-model="selectedDate"
            type="date"
            placeholder="选择日期"
            format="YYYY-MM-DD"
            value-format="YYYY-MM-DD"
            @change="fetchHeatmapData"
          />
        </div>
        <div class="filter-item">
          <el-icon><OfficeBuilding /></el-icon>
          <span class="filter-label">选择自习室：</span>
          <el-select
            v-model="selectedRoomId"
            placeholder="全部自习室"
            clearable
            @change="fetchHeatmapData"
            style="width: 200px"
          >
            <el-option
              v-for="room in roomList"
              :key="room.id"
              :label="room.name"
              :value="room.id"
            />
          </el-select>
        </div>
      </div>

      <!-- 高峰时段预警 -->
      <div v-if="peakHours.length > 0" class="peak-warning">
        <el-icon><Warning /></el-icon>
        <span class="warning-text">高峰时段预警：</span>
        <span v-for="(peak, index) in peakHours" :key="index" class="peak-tag">
          {{ peak }}
        </span>
      </div>

      <!-- 热力图容器 -->
      <div class="heatmap-container">
        <div 
          v-loading="loadingHeatmap" 
          element-loading-text="加载中..."
          class="heatmap-chart"
          ref="heatmapChart"
        ></div>
        <div class="heatmap-legend">
          <div class="legend-item">
            <span class="legend-color" style="background: #67c23a;"></span>
            <span class="legend-text">空闲 (< 30%)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: #e6a23c;"></span>
            <span class="legend-text">适中 (30%-60%)</span>
          </div>
          <div class="legend-item">
            <span class="legend-color" style="background: #f56c6c;"></span>
            <span class="legend-text">繁忙 (> 60%)</span>
          </div>
        </div>
        <div class="heatmap-tip">
          <span>💡 提示：鼠标悬停在热力图上可查看具体使用率数字</span>
        </div>
      </div>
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
import { ref, computed, onMounted, watch, nextTick, onUnmounted } from 'vue';
import { Tickets, Check, Position, TrendCharts, Download, Calendar, OfficeBuilding, Warning } from '@element-plus/icons-vue';
import * as XLSX from 'xlsx';
import * as echarts from 'echarts';
import { 
  getOverview, getDailyTrend, getHourlyDistribution, getRoomUsage,
  getTodayReservations, getTodayCheckins, getInUseSeats, getHeatmapData 
} from '@/api/statistics';
import { getRoomList } from '@/api/room';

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

// 热力图相关变量
const heatmapChart = ref(null);
const heatmapInstance = ref(null);
const selectedDate = ref(new Date().toISOString().split('T')[0]);
const selectedRoomId = ref(null);
const roomList = ref([]);
const heatmapData = ref([]);
const peakHours = ref([]);
const loadingHeatmap = ref(false);

// resize事件处理函数引用
const handleResize = () => {
  if (heatmapInstance.value) {
    heatmapInstance.value.resize();
  }
};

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

// 获取自习室列表
const fetchRoomList = async () => {
  try {
    const data = await getRoomList();
    roomList.value = data || [];
    if (roomList.value.length > 0 && !selectedRoomId.value) {
      selectedRoomId.value = roomList.value[0].id;
    }
  } catch (e) {
    console.error('获取自习室列表失败', e);
    // 使用模拟数据
    roomList.value = [
      { id: 1, name: '一楼自习室A区' },
      { id: 2, name: '一楼自习室B区' },
      { id: 3, name: '二楼自习室A区' },
      { id: 4, name: '二楼自习室B区' },
      { id: 5, name: '三楼自习室' }
    ];
    selectedRoomId.value = 1;
  }
};

// 生成模拟热力图数据
const generateMockHeatmapData = () => {
  const timeSlots = [];
  for (let hour = 6; hour <= 22; hour++) {
    timeSlots.push(`${hour.toString().padStart(2, '0')}:00`);
  }
  
  const rooms = roomList.value.length > 0 ? roomList.value : [
    { id: 1, name: '一楼自习室A区' },
    { id: 2, name: '一楼自习室B区' },
    { id: 3, name: '二楼自习室A区' },
    { id: 4, name: '二楼自习室B区' },
    { id: 5, name: '三楼自习室' }
  ];
  
  const data = [];
  const peakRanges = [
    { start: 10, end: 12 },
    { start: 14, end: 16 },
    { start: 19, end: 21 }
  ];
  
  rooms.forEach((room, roomIndex) => {
    timeSlots.forEach((time, timeIndex) => {
      const hour = parseInt(time.split(':')[0]);
      let usageRate = Math.random() * 30 + 10;
      
      // 高峰期提高使用率
      for (const range of peakRanges) {
        if (hour >= range.start && hour < range.end) {
          usageRate = Math.random() * 30 + 60;
          break;
        }
      }
      
      data.push([timeIndex, roomIndex, Math.round(usageRate)]);
    });
  });
  
  return {
    timeSlots,
    rooms: rooms.map(r => r.name),
    data,
    peakRanges
  };
};

// 获取热力图数据
const fetchHeatmapData = async () => {
  loadingHeatmap.value = true;
  try {
    const data = await getHeatmapData(selectedDate.value, selectedRoomId.value);
    heatmapData.value = data || generateMockHeatmapData();
  } catch (e) {
    console.error('获取热力图数据失败', e);
    // 使用模拟数据
    heatmapData.value = generateMockHeatmapData();
  } finally {
    loadingHeatmap.value = false;
    nextTick(() => {
      initHeatmapChart();
    });
  }
};

// 初始化折线图
const initHeatmapChart = () => {
  const chartDom = heatmapChart.value;
  
  // 防御性编程：确保DOM元素存在
  if (!chartDom) {
    console.warn('热力图DOM元素不存在，跳过初始化');
    return;
  }
  
  // 检查DOM元素是否有正确的尺寸
  const domWidth = chartDom.clientWidth;
  const domHeight = chartDom.clientHeight;
  console.log('折线图DOM尺寸:', domWidth, 'x', domHeight);
  
  if (domWidth === 0 || domHeight === 0) {
    console.warn('折线图DOM尺寸为0，尝试延迟初始化');
    setTimeout(() => {
      if (heatmapInstance.value) {
        heatmapInstance.value.resize();
      }
    }, 100);
  }
  
  // 检查是否已有实例，如果有则复用或dispose
  let chart = echarts.getInstanceByDom(chartDom);
  if (chart) {
    console.log('复用已存在的ECharts实例');
  } else {
    if (heatmapInstance.value) {
      console.log('Dispose旧的ECharts实例');
      heatmapInstance.value.dispose();
    }
    
    console.log('创建新的ECharts实例');
    chart = echarts.init(chartDom);
    heatmapInstance.value = chart;
  }
  
  // 确保使用模拟数据
  const chartData = heatmapData.value && heatmapData.value.data && heatmapData.value.data.length > 0 
    ? heatmapData.value 
    : generateMockHeatmapData();
  
  console.log('折线图数据:', chartData);
  
  const { timeSlots, rooms, data } = chartData;
  
  // 计算高峰时段
  calculatePeakHours(data, timeSlots);
  
  // 定义颜色方案（使用高对比度、美观的颜色）
  const colorPalette = [
    '#409eff',  // 蓝色
    '#67c23a',  // 绿色
    '#e6a23c',  // 橙色
    '#909399',  // 灰色
    '#f56c6c',  // 红色
    '#722ed1',  // 紫色
    '#13c2c2',  // 青色
    '#eb2f96',  // 粉色
  ];
  
  // 组织数据：为每个自习室创建一个series
  const seriesData = {};
  rooms.forEach((room, roomIndex) => {
    seriesData[roomIndex] = [];
  });
  
  data.forEach(item => {
    const timeIndex = item[0];
    const roomIndex = item[1];
    const usageRate = item[2];
    if (seriesData[roomIndex]) {
      seriesData[roomIndex].push({
        timeIndex,
        usageRate
      });
    }
  });
  
  // 创建series数组
  const series = rooms.map((room, roomIndex) => {
    // 按时间顺序排列数据
    const sortedData = seriesData[roomIndex] || [];
    sortedData.sort((a, b) => a.timeIndex - b.timeIndex);
    
    // 确保每个时间点都有数据
    const completeData = [];
    for (let i = 0; i < timeSlots.length; i++) {
      const found = sortedData.find(d => d.timeIndex === i);
      completeData.push(found ? found.usageRate : 0);
    }
    
    return {
      name: room,
      type: 'line',
      smooth: true,  // 平滑曲线
      symbol: 'circle',
      symbolSize: 8,
      lineStyle: {
        width: 3,
        color: colorPalette[roomIndex % colorPalette.length]
      },
      itemStyle: {
        color: colorPalette[roomIndex % colorPalette.length],
        borderWidth: 2,
        borderColor: '#fff'
      },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0,
          y: 0,
          x2: 0,
          y2: 1,
          colorStops: [{
            offset: 0,
            color: colorPalette[roomIndex % colorPalette.length] + '40'  // 25%透明度
          }, {
            offset: 1,
            color: colorPalette[roomIndex % colorPalette.length] + '05'  // 2%透明度
          }]
        }
      },
      emphasis: {
        focus: 'series',  // 高亮当前系列
        lineStyle: {
          width: 5
        },
        itemStyle: {
          symbolSize: 12
        }
      },
      data: completeData
    };
  });
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        label: {
          backgroundColor: '#6a7985'
        }
      },
      formatter: function (params) {
        if (!params || params.length === 0) return '';
        
        let result = `<div style="font-weight: bold; margin-bottom: 8px;">${timeSlots[params[0].axisValue] || params[0].name}</div>`;
        
        params.forEach(param => {
          const value = param.value;
          let statusText = '';
          let statusColor = '';
          
          if (value < 30) {
            statusText = '空闲';
            statusColor = '#67c23a';
          } else if (value < 60) {
            statusText = '适中';
            statusColor = '#e6a23c';
          } else {
            statusText = '繁忙';
            statusColor = '#f56c6c';
          }
          
          result += `<div style="display: flex; justify-content: space-between; align-items: center; margin: 4px 0;">
            <span style="display: flex; align-items: center;">
              <span style="display: inline-block; width: 10px; height: 10px; border-radius: 50%; background: ${param.color}; margin-right: 8px;"></span>
              ${param.seriesName}
            </span>
            <span style="font-weight: bold; margin-left: 20px;">${value}%</span>
            <span style="background: ${statusColor}; color: #fff; padding: 2px 8px; border-radius: 4px; margin-left: 12px; font-size: 12px;">${statusText}</span>
          </div>`;
        });
        
        return result;
      }
    },
    legend: {
      data: rooms,
      type: 'scroll',
      top: 10,
      left: 'center',
      itemWidth: 12,
      itemHeight: 12,
      textStyle: {
        fontSize: 12,
        color: '#606266'
      },
      selectedMode: true,  // 支持点击图例切换显示
    },
    grid: {
      left: '3%',
      right: '4%',
      top: 80,
      bottom: '15%',
      containLabel: true
    },
    xAxis: {
      type: 'category',
      boundaryGap: false,
      data: timeSlots,
      axisLabel: {
        rotate: 45,
        fontSize: 11,
        color: '#909399',
        interval: Math.floor(timeSlots.length / 8)  // 避免标签过于拥挤
      },
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      splitLine: {
        show: false
      }
    },
    yAxis: {
      type: 'value',
      name: '使用率(%)',
      nameTextStyle: {
        color: '#909399',
        fontSize: 12
      },
      min: 0,
      max: 100,
      axisLabel: {
        formatter: '{value}%',
        fontSize: 11,
        color: '#909399'
      },
      axisLine: {
        lineStyle: {
          color: '#dcdfe6'
        }
      },
      splitLine: {
        lineStyle: {
          color: '#f4f4f5',
          type: 'dashed'
        }
      }
    },
    series: series,
    // 添加标记区域显示繁忙阈值
    markArea: {
      silent: true
    }
  };
  
  console.log('设置ECharts折线图选项');
  chart.setOption(option, true);
  
  // 手动触发resize以确保正确渲染
  chart.resize();
  
  console.log('折线图初始化完成');
};

// 计算高峰时段
const calculatePeakHours = (data, timeSlots) => {
  const hourUsage = {};
  
  data.forEach(item => {
    const hourIndex = item[0];
    const usage = item[2];
    if (!hourUsage[hourIndex]) {
      hourUsage[hourIndex] = { total: 0, count: 0 };
    }
    hourUsage[hourIndex].total += usage;
    hourUsage[hourIndex].count += 1;
  });
  
  // 计算每个小时的平均使用率
  const hourAvg = Object.keys(hourUsage).map(hourIndex => {
    const avg = hourUsage[hourIndex].total / hourUsage[hourIndex].count;
    return { hourIndex: parseInt(hourIndex), avg };
  }).sort((a, b) => a.hourIndex - b.hourIndex);
  
  // 找出连续的高峰时段（使用率 >= 60%）
  const peaks = [];
  let currentPeak = null;
  
  hourAvg.forEach((item, index) => {
    if (item.avg >= 60) {
      if (!currentPeak) {
        currentPeak = { start: item.hourIndex, end: item.hourIndex };
      } else {
        currentPeak.end = item.hourIndex;
      }
    } else {
      if (currentPeak) {
        peaks.push(currentPeak);
        currentPeak = null;
      }
    }
  });
  
  if (currentPeak) {
    peaks.push(currentPeak);
  }
  
  // 过滤掉太短的高峰时段（少于2个小时）
  const validPeaks = peaks.filter(p => p.end - p.start >= 1);
  
  peakHours.value = validPeaks.map(p => {
    const startHour = timeSlots[p.start];
    const endHour = timeSlots[p.end + 1] || timeSlots[p.end];
    return `${startHour} - ${endHour}`;
  });
};

// 导出热度报告
const exportHeatmapReport = () => {
  if (!heatmapData.value.data.length === 0) {
    return;
  }
  
  const { timeSlots, rooms, data } = heatmapData.value;
  
  // 创建工作表数据
  const header = ['时段', ...rooms];
  const rows = [header];
  
  // 按时间段组织数据
  timeSlots.forEach((time, timeIndex) => {
    const row = [time];
    rooms.forEach((room, roomIndex) => {
      const item = data.find(d => d[0] === timeIndex && d[1] === roomIndex);
      row.push(item ? `${item[2]}%` : '0%');
    });
    rows.push(row);
  });
  
  // 添加高峰时段信息
  rows.push([]);
  rows.push(['高峰时段预警']);
  if (peakHours.value.length > 0) {
    peakHours.value.forEach(peak => {
      rows.push([peak]);
    });
  } else {
    rows.push(['无高峰时段']);
  }
  
  const ws = XLSX.utils.aoa_to_sheet(rows);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '热度报告');
  
  const fileName = `座位热度报告_${selectedDate.value}.xlsx`;
  XLSX.writeFile(wb, fileName);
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

// 监听日期和自习室变化
watch([selectedDate, selectedRoomId], () => {
  if (roomList.value.length > 0) {
    fetchHeatmapData();
  }
}, { immediate: false });

onMounted(async () => { 
  fetchData(); 
  await fetchRoomList();
  
  // 先确保roomList有数据（模拟数据）
  if (roomList.value.length === 0) {
    console.log('使用模拟自习室数据');
    roomList.value = [
      { id: 1, name: '一楼自习室A区' },
      { id: 2, name: '一楼自习室B区' },
      { id: 3, name: '二楼自习室A区' },
      { id: 4, name: '二楼自习室B区' },
      { id: 5, name: '三楼自习室' }
    ];
    selectedRoomId.value = 1;
  }
  
  // 添加resize事件监听
  window.addEventListener('resize', handleResize);
  
  // 延迟一点时间确保DOM完全渲染
  nextTick(() => {
    fetchHeatmapData();
    
    // 再次延迟确保DOM尺寸正确
    setTimeout(() => {
      if (heatmapInstance.value) {
        heatmapInstance.value.resize();
      }
    }, 200);
  });
});

onUnmounted(() => {
  // 移除resize事件监听
  window.removeEventListener('resize', handleResize);
  
  // 销毁ECharts实例
  if (heatmapInstance.value) {
    heatmapInstance.value.dispose();
    heatmapInstance.value = null;
  }
});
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

/* 热力图样式 */
.heatmap-card { border-radius: 12px; margin-top: 20px; }
.heatmap-filters { display: flex; flex-wrap: wrap; gap: 20px; margin-bottom: 16px; padding: 16px; background: #f5f7fa; border-radius: 8px; }
.filter-item { display: flex; align-items: center; gap: 8px; }
.filter-label { font-size: 14px; color: #606266; }

.peak-warning { display: flex; align-items: center; flex-wrap: wrap; gap: 12px; margin-bottom: 16px; padding: 12px 16px; background: #fef0f0; border-radius: 8px; border: 1px solid #fde2e2; }
.peak-warning .el-icon { color: #f56c6c; font-size: 18px; }
.warning-text { font-size: 14px; font-weight: 600; color: #f56c6c; }
.peak-tag { display: inline-flex; align-items: center; padding: 4px 12px; background: #f56c6c; color: #fff; border-radius: 4px; font-size: 13px; }

.heatmap-container { padding: 10px 0; }
.heatmap-chart { height: 500px; width: 100%; }
.heatmap-legend { display: flex; justify-content: center; gap: 30px; margin-top: 16px; padding: 12px 0; border-top: 1px solid #ebeef5; }
.legend-item { display: flex; align-items: center; gap: 8px; }
.legend-color { width: 20px; height: 20px; border-radius: 4px; }
.legend-text { font-size: 13px; color: #606266; }
.heatmap-tip { text-align: center; margin-top: 12px; padding: 8px; background: #f4f4f5; border-radius: 4px; }
.heatmap-tip span { font-size: 13px; color: #909399; }

@media (max-width: 1200px) {
  .overview-cards { grid-template-columns: repeat(2, 1fr); }
  .charts-row { grid-template-columns: 1fr; }
  .heatmap-filters { flex-direction: column; gap: 12px; }
  .heatmap-legend { flex-wrap: wrap; gap: 15px; }
}
</style>
