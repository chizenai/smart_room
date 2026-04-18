<template>
  <div class="points-history">
    <el-card class="history-card">
      <template #header>
        <div class="card-header">
          <span>积分明细</span>
          <el-radio-group v-model="filterType" size="small" @change="handleFilterChange">
            <el-radio-button value="all">全部</el-radio-button>
            <el-radio-button value="income">收入</el-radio-button>
            <el-radio-button value="expenditure">支出</el-radio-button>
          </el-radio-group>
        </div>
      </template>

      <div class="history-list" v-loading="loading">
        <div v-if="transactions.length === 0" class="empty-state">
          <el-empty description="暂无积分记录" />
        </div>
        <div
          v-for="item in filteredTransactions"
          :key="item.id"
          class="history-item"
        >
          <div class="item-icon" :class="item.type === 1 ? 'income' : 'expenditure'">
            <el-icon :size="24">
              <Plus v-if="item.type === 1" />
              <Warning v-else />
            </el-icon>
          </div>
          <div class="item-info">
            <div class="item-desc">{{ item.description }}</div>
            <div class="item-time">{{ formatTime(item.createTime) }}</div>
          </div>
          <div class="item-points" :class="item.type === 1 ? 'income' : 'expenditure'">
            {{ item.type === 1 ? '+' : '-' }}{{ item.points }}
          </div>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="total > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { Plus, Warning } from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import { getPointsTransactions } from '@/api/points';

const userStore = useUserStore();

const loading = ref(false);
const transactions = ref([]);
const filterType = ref('all');
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const filteredTransactions = computed(() => {
  if (filterType.value === 'all') {
    return transactions.value;
  }
  return transactions.value.filter(item => {
    if (filterType.value === 'income') {
      return item.type === 1;
    }
    return item.type === 2;
  });
});

const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
  });
};

const fetchTransactions = async () => {
  if (!userStore.userId) return;
  loading.value = true;
  try {
    const page = await getPointsTransactions(userStore.userId, currentPage.value, pageSize.value);
    transactions.value = page.records || [];
    total.value = page.total || 0;
  } catch (e) {
    console.error('获取积分明细失败', e);
    transactions.value = [];
    total.value = 0;
  } finally {
    loading.value = false;
  }
};

const handleFilterChange = () => {
  currentPage.value = 1;
  fetchTransactions();
};

const handleSizeChange = (size) => {
  pageSize.value = size;
  fetchTransactions();
};

const handleCurrentChange = (page) => {
  currentPage.value = page;
  fetchTransactions();
};

onMounted(() => {
  fetchTransactions();
});
</script>

<style scoped>
.points-history {
  max-width: 900px;
  margin: 0 auto;
}

.history-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.history-list {
  min-height: 300px;
}

.empty-state {
  padding: 40px 0;
}

.history-item {
  display: flex;
  align-items: center;
  padding: 16px 0;
  border-bottom: 1px solid #ebeef5;
}

.history-item:last-child {
  border-bottom: none;
}

.item-icon {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 50%;
  margin-right: 16px;
}

.item-icon.income {
  background-color: rgba(103, 194, 58, 0.1);
  color: #67c23a;
}

.item-icon.expenditure {
  background-color: rgba(245, 108, 108, 0.1);
  color: #f56c6c;
}

.item-info {
  flex: 1;
}

.item-desc {
  font-size: 14px;
  color: #303133;
  margin-bottom: 4px;
}

.item-time {
  font-size: 12px;
  color: #909399;
}

.item-points {
  font-size: 18px;
  font-weight: bold;
}

.item-points.income {
  color: #67c23a;
}

.item-points.expenditure {
  color: #f56c6c;
}

.pagination-wrapper {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>
