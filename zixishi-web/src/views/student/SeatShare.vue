<template>
  <div class="seat-share-page">
    <h2 class="page-title">座位分享</h2>
    
    <div class="overview-cards">
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
            <el-icon size="28"><Share /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ shareStatistics.shareCount || 0 }}</div>
            <div class="card-label">我分享的</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
            <el-icon size="28"><Coin /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ shareStatistics.claimedCount || 0 }}</div>
            <div class="card-label">被认领的</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
            <el-icon size="28"><Document /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ shareStatistics.claimCount || 0 }}</div>
            <div class="card-label">我认领的</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-card class="action-card">
      <el-button type="primary" size="large" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon> 创建分享
      </el-button>
      <el-button @click="refreshData">
        <el-icon><Refresh /></el-icon> 刷新
      </el-button>
    </el-card>

    <el-tabs v-model="activeTab" class="share-tabs">
      <el-tab-pane label="可用分享" name="available">
        <el-card class="share-card">
          <div v-if="availableSharesLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="availableShares.length === 0" class="empty-state">
            <el-empty description="暂无可认领的座位分享" />
          </div>

          <div v-else class="shares-list">
            <div 
              v-for="share in availableShares" 
              :key="share.id" 
              class="share-item"
            >
              <div class="share-header">
                <div class="share-type" :class="share.shareType.toLowerCase()">
                  {{ getShareTypeLabel(share.shareType) }}
                </div>
                <el-tag type="success">可认领</el-tag>
              </div>

              <div class="share-body">
                <div class="share-info">
                  <div class="info-item">
                    <span class="info-label">分享日期：</span>
                    <span class="info-value">{{ share.shareDate }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">时间段：</span>
                    <span class="info-value">{{ share.startTime }} - {{ share.endTime }}</span>
                  </div>
                </div>

                <div class="share-note" v-if="share.shareNote">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ share.shareNote }}</span>
                </div>
              </div>

              <div class="share-footer">
                <div class="sharer-info">
                  <el-avatar :size="24">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <span>分享者：{{ share.sharerId }}</span>
                </div>
                <el-button 
                  type="primary" 
                  size="small"
                  @click="claimShare(share)"
                >
                  认领
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的分享" name="my-shares">
        <el-card class="share-card">
          <div v-if="mySharesLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="myShares.length === 0" class="empty-state">
            <el-empty description="您还没有创建任何分享">
              <el-button type="primary" @click="showCreateDialog = true">创建分享</el-button>
            </el-empty>
          </div>

          <div v-else class="shares-list">
            <div 
              v-for="share in myShares" 
              :key="share.id" 
              class="share-item"
            >
              <div class="share-header">
                <div class="share-type" :class="share.shareType.toLowerCase()">
                  {{ getShareTypeLabel(share.shareType) }}
                </div>
                <el-tag :type="getStatusType(share.shareStatus)">
                  {{ getShareStatusLabel(share.shareStatus) }}
                </el-tag>
              </div>

              <div class="share-body">
                <div class="share-info">
                  <div class="info-item">
                    <span class="info-label">分享日期：</span>
                    <span class="info-value">{{ share.shareDate }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">时间段：</span>
                    <span class="info-value">{{ share.startTime }} - {{ share.endTime }}</span>
                  </div>
                </div>

                <div class="share-note" v-if="share.shareNote">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ share.shareNote }}</span>
                </div>
              </div>

              <div class="share-footer">
                <div class="claim-info" v-if="share.shareStatus === 'CLAIMED'">
                  <span>认领人：{{ share.recipientId }}</span>
                  <span>认领时间：{{ share.claimTime }}</span>
                </div>
                <el-button 
                  v-if="share.shareStatus === 'AVAILABLE'"
                  type="danger" 
                  size="small"
                  @click="cancelShare(share)"
                >
                  取消
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的认领" name="my-claims">
        <el-card class="share-card">
          <div v-if="myClaimsLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="myClaims.length === 0" class="empty-state">
            <el-empty description="您还没有认领任何分享" />
          </div>

          <div v-else class="shares-list">
            <div 
              v-for="share in myClaims" 
              :key="share.id" 
              class="share-item"
            >
              <div class="share-header">
                <div class="share-type" :class="share.shareType.toLowerCase()">
                  {{ getShareTypeLabel(share.shareType) }}
                </div>
                <el-tag type="success">已认领</el-tag>
              </div>

              <div class="share-body">
                <div class="share-info">
                  <div class="info-item">
                    <span class="info-label">分享日期：</span>
                    <span class="info-value">{{ share.shareDate }}</span>
                  </div>
                  <div class="info-item">
                    <span class="info-label">时间段：</span>
                    <span class="info-value">{{ share.startTime }} - {{ share.endTime }}</span>
                  </div>
                </div>

                <div class="share-note" v-if="share.shareNote">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ share.shareNote }}</span>
                </div>
              </div>

              <div class="share-footer">
                <div class="sharer-info">
                  <el-avatar :size="24">
                    <el-icon><User /></el-icon>
                  </el-avatar>
                  <span>分享者：{{ share.sharerId }}</span>
                </div>
                <span class="claim-time">认领时间：{{ share.claimTime }}</span>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showCreateDialog" title="创建座位分享" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="分享类型" prop="shareType">
          <el-radio-group v-model="createForm.shareType">
            <el-radio label="TEMPORARY">临时分享</el-radio>
            <el-radio label="TRANSFER">转让</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="预约ID" prop="reservationId">
          <el-input-number 
            v-model="createForm.reservationId" 
            :min="1" 
            :controls="false"
            placeholder="请输入预约ID"
          />
          <div class="form-hint">请输入您当前有效的预约ID</div>
        </el-form-item>

        <el-form-item label="分享备注">
          <el-input
            v-model="createForm.shareNote"
            type="textarea"
            :rows="2"
            placeholder="可选，填写分享备注"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreateShare" :loading="creating">
          创建分享
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Share, Plus, Refresh, Loading, ChatDotRound, User, Document, Coin } from '@element-plus/icons-vue';
import { 
  getAvailableShares, 
  getMyShares, 
  getMyClaims, 
  createShare as createShareApi,
  claimShare as claimShareApi,
  cancelShare as cancelShareApi,
  getShareStatistics 
} from '@/api/seatShare';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const activeTab = ref('available');
const availableShares = ref([]);
const myShares = ref([]);
const myClaims = ref([]);
const shareStatistics = ref({});

const availableSharesLoading = ref(false);
const mySharesLoading = ref(false);
const myClaimsLoading = ref(false);
const creating = ref(false);

const showCreateDialog = ref(false);
const createFormRef = ref(null);
const createForm = ref({
  shareType: 'TEMPORARY',
  reservationId: null,
  shareNote: ''
});

const createRules = {
  shareType: [
    { required: true, message: '请选择分享类型', trigger: 'change' }
  ],
  reservationId: [
    { required: true, message: '请输入预约ID', trigger: 'blur' }
  ]
};

const getShareTypeLabel = (type) => {
  const labels = {
    'TEMPORARY': '临时分享',
    'TRANSFER': '转让',
    'EXCHANGE': '交换'
  };
  return labels[type] || type;
};

const getShareStatusLabel = (status) => {
  const labels = {
    'AVAILABLE': '可认领',
    'CLAIMED': '已认领',
    'CANCELLED': '已取消',
    'EXPIRED': '已过期'
  };
  return labels[status] || status;
};

const getStatusType = (status) => {
  const types = {
    'AVAILABLE': 'success',
    'CLAIMED': 'primary',
    'CANCELLED': 'info',
    'EXPIRED': 'danger'
  };
  return types[status] || 'info';
};

const fetchAvailableShares = async () => {
  availableSharesLoading.value = true;
  try {
    const data = await getAvailableShares(null, 1, 20);
    availableShares.value = data || [];
  } catch (e) {
    console.error('获取可用分享失败', e);
    ElMessage.error('获取可用分享失败');
  } finally {
    availableSharesLoading.value = false;
  }
};

const fetchMyShares = async () => {
  if (!userStore.userId) return;
  mySharesLoading.value = true;
  try {
    const data = await getMyShares(userStore.userId, 1, 20);
    myShares.value = data || [];
  } catch (e) {
    console.error('获取我的分享失败', e);
    ElMessage.error('获取我的分享失败');
  } finally {
    mySharesLoading.value = false;
  }
};

const fetchMyClaims = async () => {
  if (!userStore.userId) return;
  myClaimsLoading.value = true;
  try {
    const data = await getMyClaims(userStore.userId, 1, 20);
    myClaims.value = data || [];
  } catch (e) {
    console.error('获取我的认领失败', e);
    ElMessage.error('获取我的认领失败');
  } finally {
    myClaimsLoading.value = false;
  }
};

const fetchShareStatistics = async () => {
  if (!userStore.userId) return;
  try {
    const data = await getShareStatistics(userStore.userId);
    shareStatistics.value = data || {};
  } catch (e) {
    console.error('获取分享统计失败', e);
  }
};

const refreshData = () => {
  if (activeTab.value === 'available') {
    fetchAvailableShares();
  } else if (activeTab.value === 'my-shares') {
    fetchMyShares();
  } else if (activeTab.value === 'my-claims') {
    fetchMyClaims();
  }
  fetchShareStatistics();
  ElMessage.success('已刷新');
};

const claimShare = async (share) => {
  try {
    await ElMessageBox.confirm(
      `确定要认领这个${getShareTypeLabel(share.shareType)}吗？`,
      '认领确认',
      {
        confirmButtonText: '确定认领',
        cancelButtonText: '取消',
        type: 'info'
      }
    );
    
    await claimShareApi(share.id, userStore.userId);
    ElMessage.success('认领成功');
    fetchAvailableShares();
    fetchShareStatistics();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '认领失败');
    }
  }
};

const cancelShare = async (share) => {
  try {
    await ElMessageBox.confirm(
      '确定要取消这个分享吗？',
      '取消确认',
      {
        confirmButtonText: '确定取消',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    await cancelShareApi(share.id, userStore.userId);
    ElMessage.success('已取消分享');
    fetchMyShares();
    fetchShareStatistics();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '取消失败');
    }
  }
};

const resetCreateForm = () => {
  createForm.value = {
    shareType: 'TEMPORARY',
    reservationId: null,
    shareNote: ''
  };
  if (createFormRef.value) {
    createFormRef.value.resetFields();
  }
};

const submitCreateShare = async () => {
  if (!createFormRef.value) return;

  await createFormRef.value.validate(async (valid) => {
    if (!valid) return;

    creating.value = true;
    try {
      const shareData = {
        shareType: createForm.value.shareType,
        reservationId: createForm.value.reservationId,
        shareNote: createForm.value.shareNote || undefined
      };
      
      await createShareApi(shareData, userStore.userId);
      ElMessage.success('分享创建成功');
      showCreateDialog.value = false;
      resetCreateForm();
      fetchMyShares();
      fetchShareStatistics();
    } catch (e) {
      console.error('创建分享失败', e);
      ElMessage.error(e.message || '创建失败');
    } finally {
      creating.value = false;
    }
  });
};

watch(activeTab, (newTab) => {
  if (newTab === 'available') {
    fetchAvailableShares();
  } else if (newTab === 'my-shares') {
    fetchMyShares();
  } else if (newTab === 'my-claims') {
    fetchMyClaims();
  }
});

onMounted(() => {
  fetchAvailableShares();
  fetchShareStatistics();
});
</script>

<style scoped>
.seat-share-page {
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

.overview-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.overview-card {
  border-radius: 12px;
}

.card-content {
  display: flex;
  align-items: center;
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  margin-right: 16px;
}

.card-value {
  font-size: 28px;
  font-weight: 700;
  color: #303133;
}

.card-label {
  font-size: 14px;
  color: #909399;
  margin-top: 4px;
}

.action-card {
  margin-bottom: 20px;
  display: flex;
  gap: 12px;
  padding: 16px 20px;
  border-radius: 12px;
}

.share-tabs {
  margin-top: 20px;
}

.share-card {
  border-radius: 12px;
}

.empty-state,
.loading-state {
  padding: 40px 0;
  text-align: center;
}

.loading-state .el-icon {
  animation: rotating 1.5s linear infinite;
}

@keyframes rotating {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

.shares-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.share-item {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.share-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.share-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.share-type {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.share-type.temporary {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.share-type.transfer {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.share-type.exchange {
  background: linear-gradient(135deg, #909399, #c0c4cc);
}

.share-body {
  margin-bottom: 12px;
}

.share-info {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 8px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.info-label {
  color: #909399;
  font-size: 14px;
}

.info-value {
  color: #303133;
  font-size: 14px;
  font-weight: 500;
}

.share-note {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: #fff;
  border-radius: 8px;
  color: #606266;
  font-size: 13px;
}

.share-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-top: 12px;
  border-top: 1px solid #e4e7ed;
}

.sharer-info,
.claim-info {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: #606266;
}

.claim-info {
  gap: 16px;
}

.claim-time {
  font-size: 13px;
  color: #909399;
}

.form-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }

  .share-info {
    flex-direction: column;
    gap: 8px;
  }

  .share-footer {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .claim-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
