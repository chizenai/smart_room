<template>
  <div class="points-mall-management-page">
    <h2 class="page-title">积分商城管理</h2>
    
    <el-tabs v-model="activeTab" class="management-tabs">
      <el-tab-pane label="兑换配置管理" name="config">
        <div class="config-section">
          <div class="section-header">
            <h3>兑换项配置</h3>
            <el-button type="primary" size="small" @click="refreshConfigs">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          
          <el-table :data="configList" v-loading="configLoading" style="width: 100%">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="exchangeType" label="兑换类型" width="180">
              <template #default="scope">
                <el-tag :type="getTypeTag(scope.row.exchangeType)" size="small">
                  {{ scope.row.exchangeName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="exchangeName" label="兑换名称" width="150" />
            <el-table-column prop="points" label="所需积分" width="100">
              <template #default="scope">
                <span style="color: #e6a23c; font-weight: bold;">{{ scope.row.points }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" min-width="200" />
            <el-table-column prop="enabled" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.enabled === 1 ? 'success' : 'danger'" size="small">
                  {{ scope.row.enabled === 1 ? '已启用' : '已禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="sortOrder" label="排序" width="80" />
            <el-table-column label="操作" width="150" fixed="right">
              <template #default="scope">
                <el-button 
                  :type="scope.row.enabled === 1 ? 'danger' : 'success'" 
                  size="small"
                  @click="toggleConfig(scope.row)"
                >
                  {{ scope.row.enabled === 1 ? '禁用' : '启用' }}
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>
      </el-tab-pane>
      
      <el-tab-pane label="兑换记录管理" name="records">
        <div class="records-section">
          <div class="section-header">
            <h3>兑换记录</h3>
            <div class="filter-bar">
              <el-select 
                v-model="filterExchangeType" 
                placeholder="兑换类型" 
                clearable 
                size="small"
                style="width: 150px"
                @change="fetchRecords"
              >
                <el-option label="延长预约时长" value="extend_reservation" />
                <el-option label="小礼品" value="small_gift" />
                <el-option label="专属座位标识" value="special_seat_mark" />
                <el-option label="免除违约记录" value="remove_violation" />
              </el-select>
              <el-select 
                v-model="filterStatus" 
                placeholder="状态" 
                clearable 
                size="small"
                style="width: 120px; margin-left: 12px;"
                @change="fetchRecords"
              >
                <el-option label="有效" :value="1" />
                <el-option label="已使用/已过期" :value="0" />
              </el-select>
              <el-button type="primary" size="small" @click="fetchRecords" style="margin-left: 12px;">
                <el-icon><Search /></el-icon> 搜索
              </el-button>
              <el-button size="small" @click="refreshRecords" style="margin-left: 8px;">
                <el-icon><Refresh /></el-icon> 刷新
              </el-button>
            </div>
          </div>
          
          <el-table :data="recordList" v-loading="recordLoading" style="width: 100%">
            <el-table-column prop="id" label="记录ID" width="80" />
            <el-table-column prop="studentId" label="学生ID" width="100" />
            <el-table-column prop="exchangeType" label="兑换类型" width="150">
              <template #default="scope">
                <el-tag :type="getTypeTag(scope.row.exchangeType)" size="small">
                  {{ scope.row.exchangeName }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="pointsCost" label="消耗积分" width="100">
              <template #default="scope">
                <span style="color: #f56c6c;">-{{ scope.row.pointsCost }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="exchangeValue" label="兑换内容" min-width="150" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'" size="small">
                  {{ scope.row.status === 1 ? '有效' : '已使用/已过期' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="兑换时间" width="180" />
            <el-table-column prop="usedTime" label="使用时间" width="180">
              <template #default="scope">
                {{ scope.row.usedTime || '-' }}
              </template>
            </el-table-column>
            <el-table-column prop="remark" label="备注" min-width="120">
              <template #default="scope">
                {{ scope.row.remark || '-' }}
              </template>
            </el-table-column>
          </el-table>
          
          <div class="pagination-container">
            <el-pagination
              v-model:current-page="currentPage"
              v-model:page-size="pageSize"
              :page-sizes="[10, 20, 50, 100]"
              :total="totalRecords"
              layout="total, sizes, prev, pager, next, jumper"
              @size-change="fetchRecords"
              @current-change="fetchRecords"
            />
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
    
    <el-card class="stats-card" style="margin-top: 20px;">
      <template #header>
        <span>兑换统计</span>
      </template>
      <div class="stats-content">
        <div class="stat-item">
          <div class="stat-value">{{ stats.totalRecords || 0 }}</div>
          <div class="stat-label">总兑换次数</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.extendReservation || 0 }}</div>
          <div class="stat-label">延长预约时长</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.smallGift || 0 }}</div>
          <div class="stat-label">小礼品</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.specialSeatMark || 0 }}</div>
          <div class="stat-label">专属座位标识</div>
        </div>
        <div class="stat-item">
          <div class="stat-value">{{ stats.removeViolation || 0 }}</div>
          <div class="stat-label">免除违约记录</div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage } from 'element-plus';
import { Refresh, Search } from '@element-plus/icons-vue';
import { 
  getAllExchangeConfigs, 
  getAllExchangeRecords, 
  toggleExchangeConfig 
} from '@/api/points';

const activeTab = ref('config');

// 配置管理
const configList = ref([]);
const configLoading = ref(false);

// 记录管理
const recordList = ref([]);
const recordLoading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const totalRecords = ref(0);
const filterExchangeType = ref('');
const filterStatus = ref(null);

// 统计数据
const stats = computed(() => {
  const all = recordList.value;
  return {
    totalRecords: totalRecords.value,
    extendReservation: all.filter(r => r.exchangeType === 'extend_reservation').length,
    smallGift: all.filter(r => r.exchangeType === 'small_gift').length,
    specialSeatMark: all.filter(r => r.exchangeType === 'special_seat_mark').length,
    removeViolation: all.filter(r => r.exchangeType === 'remove_violation').length
  };
});

const getTypeTag = (type) => {
  const tagMap = {
    'extend_reservation': 'primary',
    'small_gift': 'success',
    'special_seat_mark': 'warning',
    'remove_violation': 'danger'
  };
  return tagMap[type] || '';
};

// 获取配置列表
const fetchConfigs = async () => {
  configLoading.value = true;
  try {
    const data = await getAllExchangeConfigs();
    configList.value = data || [];
  } catch (e) {
    ElMessage.error('获取兑换配置失败');
  } finally {
    configLoading.value = false;
  }
};

const refreshConfigs = () => {
  fetchConfigs();
};

// 切换配置状态
const toggleConfig = async (config) => {
  try {
    const newStatus = config.enabled === 1 ? 0 : 1;
    await toggleExchangeConfig(config.id, newStatus === 1);
    ElMessage.success(newStatus === 1 ? '已启用' : '已禁用');
    fetchConfigs();
  } catch (e) {
    ElMessage.error('操作失败：' + (e.message || '未知错误'));
  }
};

// 获取兑换记录
const fetchRecords = async () => {
  recordLoading.value = true;
  try {
    const data = await getAllExchangeRecords(
      currentPage.value,
      pageSize.value,
      filterExchangeType.value || undefined,
      filterStatus.value
    );
    recordList.value = data.records || [];
    totalRecords.value = data.total || 0;
  } catch (e) {
    ElMessage.error('获取兑换记录失败');
  } finally {
    recordLoading.value = false;
  }
};

const refreshRecords = () => {
  filterExchangeType.value = '';
  filterStatus.value = null;
  currentPage.value = 1;
  fetchRecords();
};

onMounted(() => {
  fetchConfigs();
  fetchRecords();
});
</script>

<style scoped>
.points-mall-management-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
}

.management-tabs {
  background: #fff;
  border-radius: 8px;
  padding: 0 20px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
}

.section-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.filter-bar {
  display: flex;
  align-items: center;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 16px;
}

.stats-card {
  border-radius: 12px;
}

.stats-content {
  display: flex;
  justify-content: space-around;
  flex-wrap: wrap;
  gap: 20px;
}

.stat-item {
  text-align: center;
  padding: 16px 24px;
  background: #f5f7fa;
  border-radius: 8px;
  min-width: 100px;
}

.stat-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}
</style>
