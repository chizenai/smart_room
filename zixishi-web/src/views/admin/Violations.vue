<template>
  <div class="violations-page">
    <h2 class="page-title">违约管理</h2>
    
    <div class="search-bar">
      <el-input
        v-model="searchStudentId"
        placeholder="输入学生ID搜索"
        clearable
        style="width: 200px"
        @clear="fetchViolations"
      >
        <template #append>
          <el-button @click="fetchViolations">搜索</el-button>
        </template>
      </el-input>
      <el-button type="primary" @click="exportViolations" :disabled="violations.length === 0" style="margin-left: 16px;">
        <el-icon><Download /></el-icon> 导出数据
      </el-button>
    </div>
    
    <el-table :data="violations" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="studentId" label="学生ID" width="100" />
      <el-table-column prop="reservationId" label="预约ID" width="100" />
      <el-table-column label="违约类型" width="120">
        <template #default="scope">
          <el-tag :type="getTypeTag(scope.row.type)" size="small">
            {{ getTypeText(scope.row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="description" label="描述" min-width="200" />
      <el-table-column label="扣除信用分" width="100">
        <template #default="scope">
          <span style="color: #f56c6c;">-{{ scope.row.deductScore }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="记录时间" width="180" />
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchViolations"
      />
    </div>
    
    <!-- 统计卡片 -->
    <el-card class="stats-card" style="margin-top: 20px;">
      <template #header>
        <span>违约统计</span>
      </template>
      <div class="stats-content">
        <div class="stat-item">
          <div class="stat-value">{{ stats.total || 0 }}</div>
          <div class="stat-label">总违约次数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.noShow || 0 }}</div>
          <div class="stat-label">未签到</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.late || 0 }}</div>
          <div class="stat-label">迟到</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.earlyLeave || 0 }}</div>
          <div class="stat-label">早退</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Download } from '@element-plus/icons-vue';
import * as XLSX from 'xlsx';
import { getViolationPage } from '@/api/violation';

const violations = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const searchStudentId = ref('');

const stats = computed(() => {
  const all = violations.value;
  return {
    total: total.value,
    noShow: all.filter(v => v.type === 1).length,
    late: all.filter(v => v.type === 2).length,
    earlyLeave: all.filter(v => v.type === 3).length
  };
});

const getTypeTag = (type) => ({ 1: 'danger', 2: 'warning', 3: 'info', 4: '' }[type] || '');
const getTypeText = (type) => ({ 1: '未签到', 2: '迟到', 3: '早退', 4: '其他' }[type] || '未知');

const fetchViolations = async () => {
  loading.value = true;
  try {
    const params = {
      pageNum: currentPage.value,
      pageSize: pageSize.value
    };
    if (searchStudentId.value) {
      params.studentId = searchStudentId.value;
    }
    const data = await getViolationPage(params);
    violations.value = data.records || [];
    total.value = data.total || 0;
  } catch (e) {
    ElMessage.error('获取违约记录失败');
  } finally {
    loading.value = false;
  }
};

const exportViolations = () => {
  if (violations.value.length === 0) {
    ElMessage.warning('没有可导出的数据');
    return;
  }
  
  const data = violations.value.map(item => ({
    'ID': item.id,
    '学生ID': item.studentId,
    '预约ID': item.reservationId,
    '违约类型': getTypeText(item.type),
    '描述': item.description,
    '扣除信用分': `-${item.deductScore}`,
    '记录时间': item.createTime
  }));
  
  const ws = XLSX.utils.json_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '违约记录');
  
  const fileName = `违约管理_${new Date().toISOString().split('T')[0]}.xlsx`;
  XLSX.writeFile(wb, fileName);
};

onMounted(() => { fetchViolations(); });
</script>

<style scoped>
.violations-page { padding: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 20px; }
.search-bar { margin-bottom: 16px; }
.pagination-container { display: flex; justify-content: flex-end; margin-top: 16px; }

.stats-card { border-radius: 12px; }
.stats-content { display: flex; justify-content: space-around; }
.stat-item { text-align: center; }
.stat-value { font-size: 28px; font-weight: 700; color: #303133; }
.stat-label { font-size: 14px; color: #909399; margin-top: 4px; }
</style>
