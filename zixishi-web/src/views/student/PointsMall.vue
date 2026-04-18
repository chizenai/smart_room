<template>
  <div class="points-mall">
    <el-card class="points-summary-card">
      <template #header>
        <div class="card-header">
          <span>我的积分</span>
          <el-button type="primary" size="small" @click="goToHistory">积分明细</el-button>
        </div>
      </template>
      <div class="points-content">
        <div class="points-display">
          <div class="points-value">{{ pointsSummary.currentPoints || 0 }}</div>
          <div class="points-label">当前积分</div>
        </div>
        <div class="points-stats">
          <div class="stat-item">
            <div class="stat-value">{{ pointsSummary.incomeCount || 0 }}</div>
            <div class="stat-label">收入次数</div>
          </div>
          <div class="stat-divider"></div>
          <div class="stat-item">
            <div class="stat-value">{{ pointsSummary.expenditureCount || 0 }}</div>
            <div class="stat-label">支出次数</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="exchange-card">
      <template #header>
        <span>礼物兑换</span>
      </template>
      <div class="exchange-list">
        <div
          v-for="item in exchangeList"
          :key="item.code"
          class="exchange-item"
          :class="{ disabled: (pointsSummary.currentPoints || 0) < item.points }"
        >
          <div class="exchange-icon">
            <el-icon :size="40" :color="(pointsSummary.currentPoints || 0) >= item.points ? '#409eff' : '#c0c4cc'">
              <component :is="getExchangeIcon(item.code)" />
            </el-icon>
          </div>
          <div class="exchange-info">
            <div class="exchange-name">{{ item.name }}</div>
            <div class="exchange-desc">{{ item.description }}</div>
            <div class="exchange-points">
              <span class="points-amount">{{ item.points }}</span>
              <span class="points-unit">积分</span>
            </div>
          </div>
          <div class="exchange-action">
            <el-button
              type="primary"
              size="small"
              :disabled="(pointsSummary.currentPoints || 0) < item.points || exchanging"
              @click="handleExchange(item)"
            >
              立即兑换
            </el-button>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="rules-card">
      <template #header>
        <span>积分获得规则</span>
      </template>
      <div class="rules-list">
        <div
          v-for="(rule, index) in rules"
          :key="index"
          class="rule-item"
        >
          <div class="rule-icon">
            <el-tag type="success" effect="dark">+{{ rule.points }}</el-tag>
          </div>
          <div class="rule-info">
            <div class="rule-name">{{ rule.rule }}</div>
            <div class="rule-desc">{{ rule.description }}</div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog
      v-model="showExchangeConfirm"
      title="确认兑换"
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="confirm-content">
        <div class="confirm-icon">
          <el-icon :size="50" color="#e6a23c">
            <component :is="getExchangeIcon(selectedExchange?.code)" />
          </el-icon>
        </div>
        <div class="confirm-info">
          <p class="confirm-name">{{ selectedExchange?.name }}</p>
          <p class="confirm-desc">{{ selectedExchange?.description }}</p>
          <p class="confirm-points">
            将消耗 <span class="points-highlight">{{ selectedExchange?.points }} 积分</span>
          </p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showExchangeConfirm = false">取消</el-button>
        <el-button type="primary" :loading="exchanging" @click="confirmExchange">
          确认兑换
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Calendar,
  Present,
  Star,
  Warning,
} from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import { getPointsSummary, getExchangeList, doExchange } from '@/api/points';

const router = useRouter();
const userStore = useUserStore();

const pointsSummary = ref({});
const exchangeList = ref([]);
const rules = ref([]);
const selectedExchange = ref(null);
const showExchangeConfirm = ref(false);
const exchanging = ref(false);

const getExchangeIcon = (code) => {
  const iconMap = {
    'extend_reservation': Calendar,
    'small_gift': Present,
    'special_seat_mark': Star,
    'remove_violation': Warning,
  };
  return iconMap[code] || Present;
};

const fetchPointsSummary = async () => {
  if (!userStore.userId) return;
  try {
    const summary = await getPointsSummary(userStore.userId);
    pointsSummary.value = summary || {};
  } catch (e) {
    console.error('获取积分概览失败', e);
  }
};

const fetchExchangeList = async () => {
  try {
    const result = await getExchangeList();
    exchangeList.value = result.exchangeList || [];
    rules.value = result.rules || [];
  } catch (e) {
    console.error('获取兑换列表失败', e);
  }
};

const handleExchange = (item) => {
  if ((pointsSummary.value.currentPoints || 0) < item.points) {
    ElMessage.warning('积分不足');
    return;
  }
  selectedExchange.value = item;
  showExchangeConfirm.value = true;
};

const confirmExchange = async () => {
  if (!selectedExchange.value || exchanging.value || !userStore.userId) return;

  exchanging.value = true;
  try {
    const result = await doExchange(userStore.userId, selectedExchange.value.code);
    if (result.success) {
      ElMessage.success(result.message || '兑换成功');
      showExchangeConfirm.value = false;
      fetchPointsSummary();
    } else {
      ElMessage.error(result.message || '兑换失败');
    }
  } catch (e) {
    console.error('兑换失败', e);
    ElMessage.error(e.message || '兑换失败');
  } finally {
    exchanging.value = false;
  }
};

const goToHistory = () => {
  router.push('/student/points-history');
};

onMounted(() => {
  fetchPointsSummary();
  fetchExchangeList();
});
</script>

<style scoped>
.points-mall {
  max-width: 900px;
  margin: 0 auto;
}

.points-summary-card {
  margin-bottom: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.points-display {
  text-align: center;
}

.points-value {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
  line-height: 1.2;
}

.points-label {
  font-size: 14px;
  color: #909399;
  margin-top: 8px;
}

.points-stats {
  display: flex;
  align-items: center;
  gap: 40px;
}

.stat-item {
  text-align: center;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #606266;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.stat-divider {
  width: 1px;
  height: 40px;
  background-color: #e4e7ed;
}

.exchange-card {
  margin-bottom: 20px;
}

.exchange-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.exchange-item {
  display: flex;
  align-items: center;
  padding: 16px;
  border: 1px solid #ebeef5;
  border-radius: 8px;
  transition: all 0.3s;
}

.exchange-item:hover:not(.disabled) {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.exchange-item.disabled {
  opacity: 0.6;
}

.exchange-icon {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: #f5f7fa;
  border-radius: 8px;
  margin-right: 16px;
}

.exchange-info {
  flex: 1;
}

.exchange-name {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 4px;
}

.exchange-desc {
  font-size: 13px;
  color: #909399;
  margin-bottom: 8px;
}

.exchange-points {
  display: flex;
  align-items: baseline;
}

.points-amount {
  font-size: 20px;
  font-weight: bold;
  color: #e6a23c;
}

.points-unit {
  font-size: 12px;
  color: #909399;
  margin-left: 2px;
}

.exchange-action {
  margin-left: 20px;
}

.rules-card {
  margin-bottom: 20px;
}

.rules-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 16px;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.rule-icon {
  margin-right: 12px;
}

.rule-name {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 2px;
}

.rule-desc {
  font-size: 12px;
  color: #909399;
}

.confirm-content {
  text-align: center;
  padding: 20px 0;
}

.confirm-icon {
  margin-bottom: 16px;
}

.confirm-name {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}

.confirm-desc {
  font-size: 14px;
  color: #909399;
  margin-bottom: 12px;
}

.confirm-points {
  font-size: 14px;
  color: #606266;
}

.points-highlight {
  color: #e6a23c;
  font-weight: bold;
  font-size: 16px;
}
</style>
