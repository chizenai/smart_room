<template>
  <div class="operation-logs-container">
    <div class="page-header">
      <h2>操作日志</h2>
    </div>

    <div class="search-bar">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="操作人">
          <el-input
            v-model="searchForm.adminName"
            placeholder="请输入操作人姓名"
            clearable
            style="width: 200px"
          />
        </el-form-item>
        <el-form-item label="操作模块">
          <el-select
            v-model="searchForm.operationModule"
            placeholder="请选择操作模块"
            clearable
            style="width: 150px"
          >
            <el-option
              v-for="module in operationModules"
              :key="module.value"
              :label="module.label"
              :value="module.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作类型">
          <el-select
            v-model="searchForm.operationType"
            placeholder="请选择操作类型"
            clearable
            style="width: 120px"
          >
            <el-option
              v-for="type in operationTypes"
              :key="type.value"
              :label="type.label"
              :value="type.value"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="操作状态">
          <el-select
            v-model="searchForm.status"
            placeholder="请选择操作状态"
            clearable
            style="width: 120px"
          >
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </el-form-item>
        <el-form-item label="操作时间">
          <el-date-picker
            v-model="searchForm.dateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD HH:mm:ss"
            style="width: 300px"
          />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </div>

    <el-table :data="logList" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="adminName" label="操作人" width="120">
        <template #default="{ row }">
          {{ row.adminName || row.adminUsername || '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="operationModule" label="操作模块" width="120" />
      <el-table-column prop="operationType" label="操作类型" width="100" />
      <el-table-column prop="operationDescription" label="操作描述" min-width="200" />
      <el-table-column prop="requestMethod" label="请求方法" width="100">
        <template #default="{ row }">
          <el-tag :type="getRequestMethodType(row.requestMethod)" size="small">
            {{ row.requestMethod }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="requestUrl" label="请求URL" min-width="200" show-overflow-tooltip />
      <el-table-column prop="status" label="状态" width="80">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'danger'" size="small">
            {{ row.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="executeTime" label="执行时间" width="100">
        <template #default="{ row }">
          {{ row.executeTime ? row.executeTime + 'ms' : '-' }}
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="操作时间" width="180" />
      <el-table-column label="操作" fixed="right" width="100">
        <template #default="{ row }">
          <el-button
            type="primary"
            link
            size="small"
            @click="showDetailDialog(row)"
          >
            详情
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="loadLogList"
        @current-change="loadLogList"
      />
    </div>

    <el-dialog
      v-model="detailDialogVisible"
      title="操作日志详情"
      width="700px"
    >
      <el-descriptions :column="2" border>
        <el-descriptions-item label="日志ID">{{ currentLog?.id }}</el-descriptions-item>
        <el-descriptions-item label="操作人">
          {{ currentLog?.adminName || currentLog?.adminUsername || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="操作模块">{{ currentLog?.operationModule || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作类型">{{ currentLog?.operationType || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作描述" :span="2">
          {{ currentLog?.operationDescription || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="请求方法">
          <el-tag :type="getRequestMethodType(currentLog?.requestMethod)" size="small">
            {{ currentLog?.requestMethod }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="请求URL">
          {{ currentLog?.requestUrl || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="操作状态">
          <el-tag :type="currentLog?.status === 1 ? 'success' : 'danger'" size="small">
            {{ currentLog?.status === 1 ? '成功' : '失败' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行时间">
          {{ currentLog?.executeTime ? currentLog.executeTime + 'ms' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="IP地址">{{ currentLog?.ipAddress || '-' }}</el-descriptions-item>
        <el-descriptions-item label="操作时间">{{ currentLog?.createTime }}</el-descriptions-item>
        <el-descriptions-item label="请求参数" :span="2">
          <div class="params-container">
            <pre>{{ formatJson(currentLog?.requestParams) || '-' }}</pre>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2" v-if="currentLog?.errorMessage">
          <div class="error-container">
            <pre class="error-text">{{ currentLog?.errorMessage }}</pre>
          </div>
        </el-descriptions-item>
        <el-descriptions-item label="用户代理" :span="2">
          <div class="user-agent-container">
            {{ currentLog?.userAgent || '-' }}
          </div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { ElMessage } from 'element-plus';
import { useUserStore } from '@/store/user';
import { listOperationLogs } from '@/api/operationLog';

const userStore = useUserStore();

const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const logList = ref([]);

const detailDialogVisible = ref(false);
const currentLog = ref(null);

const operationModules = [
  { label: '账号管理', value: '账号管理' },
  { label: '角色管理', value: '角色管理' },
  { label: '权限分配', value: '权限分配' },
  { label: '自习室管理', value: '自习室管理' },
  { label: '座位管理', value: '座位管理' },
  { label: '公告管理', value: '公告管理' },
  { label: '违约管理', value: '违约管理' },
  { label: '积分商城管理', value: '积分商城管理' },
];

const operationTypes = [
  { label: '新增', value: '新增' },
  { label: '修改', value: '修改' },
  { label: '删除', value: '删除' },
  { label: '查询', value: '查询' },
  { label: '状态切换', value: '状态切换' },
  { label: '重置密码', value: '重置密码' },
];

const searchForm = reactive({
  adminName: '',
  operationModule: '',
  operationType: '',
  status: null,
  dateRange: [],
});

const hasPermission = (permissionCode) => {
  return userStore.hasPermission(permissionCode);
};

const getRequestMethodType = (method) => {
  switch (method) {
    case 'GET':
      return 'success';
    case 'POST':
      return 'primary';
    case 'PUT':
      return 'warning';
    case 'DELETE':
      return 'danger';
    default:
      return 'info';
  }
};

const formatJson = (jsonStr) => {
  if (!jsonStr) return null;
  try {
    const obj = typeof jsonStr === 'string' ? JSON.parse(jsonStr) : jsonStr;
    return JSON.stringify(obj, null, 2);
  } catch (e) {
    return jsonStr;
  }
};

const loadLogList = async () => {
  loading.value = true;
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
    };
    
    if (searchForm.adminName) {
      params.adminName = searchForm.adminName;
    }
    if (searchForm.operationModule) {
      params.operationModule = searchForm.operationModule;
    }
    if (searchForm.operationType) {
      params.operationType = searchForm.operationType;
    }
    if (searchForm.status !== null) {
      params.status = searchForm.status;
    }
    if (searchForm.dateRange && searchForm.dateRange.length === 2) {
      params.startTime = searchForm.dateRange[0];
      params.endTime = searchForm.dateRange[1];
    }
    
    const result = await listOperationLogs(params);
    logList.value = result.records || [];
    total.value = result.total || 0;
  } catch (error) {
    ElMessage.error('加载操作日志失败：' + error.message);
  } finally {
    loading.value = false;
  }
};

const handleSearch = () => {
  currentPage.value = 1;
  loadLogList();
};

const resetSearch = () => {
  searchForm.adminName = '';
  searchForm.operationModule = '';
  searchForm.operationType = '';
  searchForm.status = null;
  searchForm.dateRange = [];
  currentPage.value = 1;
  loadLogList();
};

const showDetailDialog = (row) => {
  currentLog.value = row;
  detailDialogVisible.value = true;
};

onMounted(() => {
  loadLogList();
});
</script>

<style scoped>
.operation-logs-container {
  padding: 20px;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.search-bar {
  margin-bottom: 20px;
  padding: 16px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.params-container {
  max-height: 200px;
  overflow-y: auto;
  background-color: #f5f7fa;
  border-radius: 4px;
  padding: 8px;
}

.params-container pre {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 12px;
  color: #606266;
}

.error-container {
  background-color: #fef0f0;
  border-radius: 4px;
  padding: 8px;
}

.error-text {
  margin: 0;
  white-space: pre-wrap;
  word-break: break-all;
  font-size: 12px;
  color: #f56c6c;
}

.user-agent-container {
  word-break: break-all;
  font-size: 12px;
  color: #909399;
}
</style>
