<template>
  <div class="lottery-page">
    <h2 class="page-title">积分抽奖</h2>
    
    <div class="lottery-header">
      <div class="points-card">
        <div class="points-info">
          <span class="points-label">当前积分</span>
          <span class="points-value">{{ currentPoints }}</span>
        </div>
        <el-button type="primary" size="small" @click="goToHistory">积分明细</el-button>
      </div>
      
      <div class="draw-info-card">
        <div class="draw-info-item">
          <span class="info-label">今日已抽</span>
          <span class="info-value">{{ dailyDrawCount }} 次</span>
        </div>
        <div class="draw-info-divider"></div>
        <div class="draw-info-item">
          <span class="info-label">今日剩余</span>
          <span class="info-value highlight">{{ dailyRemaining }} 次</span>
        </div>
      </div>
    </div>

    <el-card class="lottery-main-card">
      <div class="lottery-container">
        <div class="lottery-wheel-wrapper">
          <div class="lottery-wheel" :class="{ spinning: isSpinning }" :style="wheelStyle">
            <div 
              v-for="(prize, index) in displayPrizes" 
              :key="index"
              class="prize-item"
              :style="getPrizeStyle(index)"
            >
              <div class="prize-content">
                <el-icon :size="20" class="prize-icon">
                  <component :is="getPrizeIcon(prize.prizeType)" />
                </el-icon>
                <span class="prize-name">{{ prize.prizeName }}</span>
              </div>
            </div>
            <div class="wheel-center">
              <div class="center-btn" @click="startLottery" :disabled="!canDraw">
                <span class="btn-text">{{ canDraw ? '抽奖' : '抽奖' }}</span>
                <span class="btn-cost">{{ currentLottery?.costPoints || 10 }} 积分/次</span>
              </div>
            </div>
          </div>
          
          <div class="lottery-pointer" :class="{ spinning: isSpinning }">
            <el-icon :size="40" color="#ff6b6b">
              <ArrowUp />
            </el-icon>
          </div>
        </div>
        
        <div class="lottery-info">
          <h3 class="lottery-title">{{ currentLottery?.lotteryName || '每日抽奖' }}</h3>
          <p class="lottery-desc">{{ currentLottery?.lotteryDescription || '消耗积分参与抽奖，有机会获得丰厚奖励！' }}</p>
          
          <div class="lottery-rules">
            <h4>抽奖规则</h4>
            <ul>
              <li v-if="currentLottery?.dailyLimit">
                每日最多可抽奖 {{ currentLottery.dailyLimit }} 次
              </li>
              <li>每次抽奖消耗 {{ currentLottery?.costPoints || 10 }} 积分</li>
              <li>奖品数量有限，先到先得</li>
              <li>获得的积分实时到账</li>
            </ul>
          </div>
          
          <div class="lottery-actions">
            <el-button 
              type="primary" 
              size="large" 
              :loading="isSpinning" 
              :disabled="!canDraw"
              @click="startLottery"
            >
              <el-icon><Present /></el-icon>
              立即抽奖
            </el-button>
            <el-button size="large" @click="viewRecords">
              抽奖记录
            </el-button>
          </div>
          
          <div v-if="!canDraw" class="cant-draw-tip">
            <el-alert 
              :title="cantDrawReason" 
              type="warning" 
              :closable="false"
              show-icon
            />
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="prizes-card">
      <template #header>
        <span>奖品列表</span>
      </template>
      <div class="prizes-grid">
        <div 
          v-for="prize in prizes" 
          :key="prize.id" 
          class="prize-card"
        >
          <div class="prize-card-icon" :style="{ background: getPrizeBg(prize.prizeType) }">
            <el-icon :size="28" color="#fff">
              <component :is="getPrizeIcon(prize.prizeType)" />
            </el-icon>
          </div>
          <div class="prize-card-info">
            <h4 class="prize-card-name">{{ prize.prizeName }}</h4>
            <p class="prize-card-value" v-if="prize.prizeValue > 0">
              +{{ prize.prizeValue }} 积分
            </p>
          </div>
          <div class="prize-card-probability">
            <el-tag size="small" type="info">
              {{ (prize.probability * 100).toFixed(2) }}%
            </el-tag>
          </div>
        </div>
      </div>
    </el-card>

    <el-card class="records-card">
      <template #header>
        <div class="card-header">
          <span>最近抽奖记录</span>
          <el-button type="text" size="small" @click="viewRecords">
            查看全部 <el-icon><ArrowRight /></el-icon>
          </el-button>
        </div>
      </template>
      <el-table :data="recentRecords" style="width: 100%" v-if="recentRecords.length > 0">
        <el-table-column prop="prizeName" label="奖品名称" width="200">
          <template #default="{ row }">
            <div class="record-prize">
              <el-tag :type="getPrizeTagType(row.prizeType)" size="small">
                {{ getPrizeTypeLabel(row.prizeType) }}
              </el-tag>
              <span>{{ row.prizeName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="prizeValue" label="获得积分" width="120">
          <template #default="{ row }">
            <span v-if="row.prizeValue > 0" class="points-gain">
              +{{ row.prizeValue }}
            </span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="costPoints" label="消耗积分" width="120">
          <template #default="{ row }">
            <span class="points-cost">-{{ row.costPoints }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="lotteryTime" label="抽奖时间" width="200">
          <template #default="{ row }">
            {{ formatTime(row.lotteryTime) }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.isClaimed" type="success" size="small">已领取</el-tag>
            <el-button v-else type="primary" size="small" link @click="claimRecord(row)">
              领取
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <el-empty v-else description="暂无抽奖记录" :image-size="80" />
    </el-card>

    <el-dialog 
      v-model="showResultDialog" 
      :title="isWinning ? '恭喜中奖！' : '抽奖结果'" 
      width="400px"
      :close-on-click-modal="false"
    >
      <div class="result-content">
        <div class="result-icon" :class="{ winning: isWinning }">
          <el-icon :size="60">
            <component :is="isWinning ? Trophy : Emoji" />
          </el-icon>
        </div>
        <div class="result-info">
          <h3 class="result-title">{{ resultPrize?.prizeName }}</h3>
          <p class="result-value" v-if="resultPrize?.prizeValue > 0">
            获得 <span class="highlight">+{{ resultPrize.prizeValue }}</span> 积分
          </p>
          <p class="result-desc" v-else>
            再接再厉，下次一定中大奖！
          </p>
        </div>
      </div>
      <template #footer>
        <el-button @click="showResultDialog = false; refreshAll()">确定</el-button>
        <el-button 
          v-if="canDraw" 
          type="primary" 
          @click="showResultDialog = false; startLottery()"
        >
          再抽一次
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  Present,
  ArrowUp,
  ArrowRight,
  Trophy,
  Coin,
  Star,
  Warning,
  Document,
  Emoji,
  Refresh
} from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  getLotteryList,
  getLotteryDetail,
  drawLottery,
  getLotteryRecords,
  getDailyDrawCount,
  getLotteryPrizes
} from '@/api/lottery';
import { getPointsSummary } from '@/api/points';

const router = useRouter();
const userStore = useUserStore();
const userId = computed(() => userStore.userId);

const currentPoints = ref(0);
const currentLottery = ref(null);
const prizes = ref([]);
const recentRecords = ref([]);
const dailyDrawCount = ref(0);
const dailyRemaining = ref(5);

const isSpinning = ref(false);
const showResultDialog = ref(false);
const resultPrize = ref(null);
const isWinning = ref(false);
const currentRotation = ref(0);

const displayPrizes = computed(() => {
  const displayList = prizes.value.slice(0, 8);
  while (displayList.length < 8) {
    displayList.push({ id: 0, prizeName: '谢谢参与', prizeType: 'THANK_YOU', probability: 0.1 });
  }
  return displayList;
});

const wheelStyle = computed(() => {
  return {
    transform: `rotate(${currentRotation.value}deg)`
  };
});

const canDraw = computed(() => {
  if (!userId.value) return false;
  if (currentPoints.value < (currentLottery.value?.costPoints || 10)) return false;
  if (currentLottery.value?.dailyLimit && dailyDrawCount.value >= currentLottery.value.dailyLimit) return false;
  return true;
});

const cantDrawReason = computed(() => {
  if (!userId.value) return '请先登录';
  if (currentPoints.value < (currentLottery.value?.costPoints || 10)) return '积分不足';
  if (currentLottery.value?.dailyLimit && dailyDrawCount.value >= currentLottery.value.dailyLimit) return '今日抽奖次数已用完';
  return '';
});

const getPrizeIcon = (type) => {
  const iconMap = {
    'POINTS': Coin,
    'BADGE': Star,
    'COUPON': Document,
    'PHYSICAL': Present,
    'THANK_YOU': Emoji
  };
  return iconMap[type] || Coin;
};

const getPrizeBg = (type) => {
  const bgMap = {
    'POINTS': 'linear-gradient(135deg, #409eff, #66b1ff)',
    'BADGE': 'linear-gradient(135deg, #e6a23c, #ebb563)',
    'COUPON': 'linear-gradient(135deg, #67c23a, #85ce61)',
    'PHYSICAL': 'linear-gradient(135deg, #f56c6c, #f78989)',
    'THANK_YOU': 'linear-gradient(135deg, #909399, #b1b3b8)'
  };
  return bgMap[type] || bgMap['POINTS'];
};

const getPrizeTagType = (type) => {
  const typeMap = {
    'POINTS': 'primary',
    'BADGE': 'warning',
    'COUPON': 'success',
    'PHYSICAL': 'danger',
    'THANK_YOU': 'info'
  };
  return typeMap[type] || 'info';
};

const getPrizeTypeLabel = (type) => {
  const labelMap = {
    'POINTS': '积分',
    'BADGE': '徽章',
    'COUPON': '优惠券',
    'PHYSICAL': '实物',
    'THANK_YOU': '谢谢参与'
  };
  return labelMap[type] || '其他';
};

const getPrizeStyle = (index) => {
  const angle = 360 / 8;
  return {
    transform: `rotate(${index * angle}deg) skewY(-${angle - 90}deg)`,
    transformOrigin: '100% 100%'
  };
};

const formatTime = (time) => {
  if (!time) return '';
  return new Date(time).toLocaleString('zh-CN');
};

const fetchCurrentPoints = async () => {
  if (!userId.value) return;
  try {
    const summary = await getPointsSummary(userId.value);
    currentPoints.value = summary.currentPoints || 0;
  } catch (e) {
    console.error('获取积分失败', e);
  }
};

const fetchCurrentLottery = async () => {
  try {
    const list = await getLotteryList();
    if (list && list.length > 0) {
      currentLottery.value = list[0];
      
      const [prizesData, recordsData] = await Promise.all([
        getLotteryPrizes(list[0].id),
        getLotteryRecords(userId.value, list[0].id, 1, 5)
      ]);
      
      prizes.value = prizesData || [];
      recentRecords.value = recordsData?.records || [];
    }
  } catch (e) {
    console.error('获取抽奖信息失败', e);
  }
};

const fetchDailyCount = async () => {
  if (!userId.value || !currentLottery.value) return;
  try {
    const data = await getDailyDrawCount(userId.value, currentLottery.value.id);
    dailyDrawCount.value = data.count || 0;
    dailyRemaining.value = currentLottery.value.dailyLimit 
      ? currentLottery.value.dailyLimit - dailyDrawCount.value 
      : 999;
  } catch (e) {
    console.error('获取每日次数失败', e);
  }
};

const startLottery = async () => {
  if (!canDraw.value || isSpinning.value) return;
  
  isSpinning.value = true;
  
  try {
    const result = await drawLottery(currentLottery.value.id, userId.value);
    
    const targetIndex = Math.floor(Math.random() * 8);
    const spins = 5 + Math.floor(Math.random() * 3);
    const targetRotation = spins * 360 + (targetIndex * (360 / 8));
    
    currentRotation.value += targetRotation;
    
    await new Promise(resolve => setTimeout(resolve, 3000));
    
    resultPrize.value = result;
    isWinning.value = result.prizeType !== 'THANK_YOU';
    showResultDialog.value = true;
    
  } catch (e) {
    ElMessage.error(e.message || '抽奖失败');
  } finally {
    isSpinning.value = false;
  }
};

const refreshAll = () => {
  fetchCurrentPoints();
  fetchDailyCount();
  if (currentLottery.value) {
    getLotteryRecords(userId.value, currentLottery.value.id, 1, 5).then(data => {
      recentRecords.value = data?.records || [];
    });
  }
};

const viewRecords = () => {
  ElMessage.info('抽奖记录功能开发中...');
};

const goToHistory = () => {
  router.push('/student/points-history');
};

const claimRecord = (record) => {
  ElMessage.success('领取成功');
  record.isClaimed = 1;
};

onMounted(() => {
  fetchCurrentLottery().then(() => {
    fetchDailyCount();
  });
  fetchCurrentPoints();
});
</script>

<style scoped>
.lottery-page {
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

.lottery-header {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 20px;
}

.points-card,
.draw-info-card {
  background: linear-gradient(135deg, #667eea, #764ba2);
  padding: 20px;
  border-radius: 12px;
  color: #fff;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points-card {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.points-info {
  display: flex;
  flex-direction: column;
}

.points-label {
  font-size: 14px;
  opacity: 0.9;
}

.points-value {
  font-size: 32px;
  font-weight: bold;
  margin-top: 4px;
}

.draw-info-card {
  background: linear-gradient(135deg, #f093fb, #f5576c);
}

.draw-info-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.info-label {
  font-size: 14px;
  opacity: 0.9;
}

.info-value {
  font-size: 24px;
  font-weight: bold;
  margin-top: 4px;
}

.info-value.highlight {
  color: #fff59d;
}

.draw-info-divider {
  width: 1px;
  height: 40px;
  background: rgba(255, 255, 255, 0.3);
}

.lottery-main-card,
.prizes-card,
.records-card {
  border-radius: 12px;
  margin-bottom: 20px;
}

.lottery-container {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 40px;
  align-items: flex-start;
}

.lottery-wheel-wrapper {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.lottery-wheel {
  width: 320px;
  height: 320px;
  border-radius: 50%;
  background: conic-gradient(
    #ff6b6b 0deg 45deg,
    #ffd93d 45deg 90deg,
    #6bcb77 90deg 135deg,
    #4d96ff 135deg 180deg,
    #9b59b6 180deg 225deg,
    #e67e22 225deg 270deg,
    #1abc9c 270deg 315deg,
    #e74c3c 315deg 360deg
  );
  position: relative;
  transition: transform 3s cubic-bezier(0.17, 0.67, 0.12, 0.99);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.lottery-wheel.spinning {
  transition: transform 4s cubic-bezier(0.17, 0.67, 0.12, 0.99);
}

.prize-item {
  position: absolute;
  width: 50%;
  height: 50%;
  right: 0;
  top: 0;
  transform-origin: 100% 100%;
  overflow: hidden;
}

.prize-content {
  position: absolute;
  left: 50%;
  top: 25%;
  transform: translateX(-50%) skewY(45deg);
  text-align: center;
  color: #fff;
  font-size: 12px;
}

.prize-icon {
  margin-bottom: 4px;
}

.wheel-center {
  position: absolute;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: linear-gradient(135deg, #fff, #f5f5f5);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.15);
  z-index: 10;
}

.center-btn {
  text-align: center;
  cursor: pointer;
}

.btn-text {
  display: block;
  font-size: 18px;
  font-weight: bold;
  color: #ff6b6b;
}

.btn-cost {
  display: block;
  font-size: 10px;
  color: #909399;
  margin-top: 2px;
}

.lottery-pointer {
  position: absolute;
  top: -40px;
  z-index: 20;
  transition: transform 0.1s ease;
}

.lottery-pointer.spinning {
  animation: pointer-vibrate 0.1s infinite;
}

@keyframes pointer-vibrate {
  0%, 100% { transform: rotate(-2deg); }
  50% { transform: rotate(2deg); }
}

.lottery-info {
  padding: 20px 0;
}

.lottery-title {
  margin: 0 0 12px 0;
  font-size: 22px;
  font-weight: 600;
  color: #303133;
}

.lottery-desc {
  margin: 0 0 20px 0;
  color: #606266;
  line-height: 1.6;
}

.lottery-rules {
  background: #f5f7fa;
  padding: 16px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.lottery-rules h4 {
  margin: 0 0 12px 0;
  font-size: 14px;
  color: #303133;
}

.lottery-rules ul {
  margin: 0;
  padding-left: 20px;
}

.lottery-rules li {
  color: #606266;
  font-size: 13px;
  margin-bottom: 6px;
}

.lottery-actions {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.cant-draw-tip {
  margin-top: 16px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.prizes-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

.prize-card {
  display: flex;
  align-items: center;
  padding: 16px;
  background: #f9fafc;
  border-radius: 10px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.prize-card:hover {
  border-color: #409eff;
  box-shadow: 0 2px 12px rgba(64, 158, 255, 0.1);
}

.prize-card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 12px;
}

.prize-card-info {
  flex: 1;
  min-width: 0;
}

.prize-card-name {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.prize-card-value {
  margin: 0;
  font-size: 12px;
  color: #e6a23c;
}

.prize-card-probability {
  margin-left: 12px;
}

.record-prize {
  display: flex;
  align-items: center;
  gap: 8px;
}

.points-gain {
  color: #67c23a;
  font-weight: 500;
}

.points-cost {
  color: #f56c6c;
}

.result-content {
  text-align: center;
  padding: 20px 0;
}

.result-icon {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
  color: #909399;
}

.result-icon.winning {
  background: linear-gradient(135deg, #667eea, #764ba2);
  color: #fff;
  animation: pulse 1s ease infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}

.result-title {
  margin: 0 0 8px 0;
  font-size: 20px;
  font-weight: 600;
  color: #303133;
}

.result-value {
  margin: 0 0 8px 0;
  color: #606266;
}

.result-value .highlight {
  color: #e6a23c;
  font-size: 24px;
  font-weight: bold;
}

.result-desc {
  margin: 0;
  color: #909399;
}

@media (max-width: 768px) {
  .lottery-header {
    grid-template-columns: 1fr;
  }
  
  .lottery-container {
    grid-template-columns: 1fr;
    gap: 20px;
  }
  
  .lottery-wheel {
    width: 280px;
    height: 280px;
  }
  
  .prizes-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
