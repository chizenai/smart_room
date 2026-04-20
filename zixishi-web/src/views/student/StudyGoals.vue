<template>
  <div class="study-goals-page">
    <h2 class="page-title">学习目标设定</h2>
    
    <div class="overview-cards">
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
            <el-icon size="28"><Flag /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ goalDetails.activeCount || 0 }}</div>
            <div class="card-label">进行中目标</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
            <el-icon size="28"><CircleCheck /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ goalDetails.completedCount || 0 }}</div>
            <div class="card-label">已完成目标</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
            <el-icon size="28"><Coin /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ totalBonusPoints }}</div>
            <div class="card-label">获得奖励积分</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-card class="action-card">
      <el-button type="primary" size="large" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon> 设定新目标
      </el-button>
      <el-button @click="refreshGoals">
        <el-icon><Refresh /></el-icon> 刷新
      </el-button>
    </el-card>

    <el-card class="goals-card">
      <template #header>
        <div class="card-header">
          <span>我的学习目标</span>
          <el-select v-model="filterStatus" placeholder="筛选状态" size="small" clearable>
            <el-option label="进行中" value="1" />
            <el-option label="已完成" value="2" />
            <el-option label="已过期" value="3" />
          </el-select>
        </div>
      </template>

      <div v-if="filteredGoals.length === 0" class="empty-state">
        <el-empty description="暂无学习目标，点击上方按钮设定新目标">
          <el-button type="primary" @click="showCreateDialog = true">立即设定</el-button>
        </el-empty>
      </div>

      <div v-else class="goals-list">
        <div 
          v-for="goal in filteredGoals" 
          :key="goal.id" 
          class="goal-item"
          :class="{ 'goal-completed': goal.status === 2, 'goal-expired': goal.status === 3 }"
        >
          <div class="goal-header">
            <div class="goal-type-badge" :class="getGoalTypeClass(goal.goalType)">
              {{ getGoalTypeLabel(goal.goalType) }}
            </div>
            <div class="goal-actions">
              <el-button 
                v-if="goal.status === 1" 
                type="text" 
                size="small" 
                @click="viewGoalProgress(goal)"
              >
                查看进度
              </el-button>
              <el-button 
                v-if="goal.status === 1" 
                type="text" 
                size="small" 
                @click="editGoal(goal)"
              >
                编辑
              </el-button>
              <el-button 
                v-if="goal.status === 1" 
                type="text" 
                size="small" 
                class="delete-btn"
                @click="deleteGoal(goal)"
              >
                删除
              </el-button>
            </div>
          </div>

          <div class="goal-body">
            <div class="goal-description">
              {{ goal.description || getDefaultDescription(goal) }}
            </div>
            
            <div class="goal-progress">
              <div class="progress-info">
                <span class="progress-text">
                  <strong>{{ goal.currentValue || 0 }}</strong> / {{ goal.targetValue }} 
                  <span class="progress-unit">{{ getGoalUnitLabel(goal.unit) }}</span>
                </span>
                <span class="progress-percent">{{ getProgressPercent(goal) }}%</span>
              </div>
              <el-progress 
                :percentage="getProgressPercent(goal)" 
                :color="getProgressColor(goal)"
                :status="goal.status === 2 ? 'success' : goal.status === 3 ? 'exception' : ''"
              />
            </div>

            <div class="goal-meta">
              <div class="meta-item">
                <el-icon size="14"><Calendar /></el-icon>
                <span>{{ goal.startDate }} 至 {{ goal.endDate }}</span>
              </div>
              <div class="meta-item" v-if="goal.status === 2">
                <el-tag type="success" size="small">
                  <el-icon><CircleCheck /></el-icon> 已完成
                </el-tag>
              </div>
              <div class="meta-item" v-if="goal.status === 3">
                <el-tag type="info" size="small">
                  <el-icon><Clock /></el-icon> 已过期
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </el-card>

    <el-dialog v-model="showCreateDialog" :title="editingGoal ? '编辑学习目标' : '设定新目标'" width="500px">
      <el-form :model="goalForm" :rules="goalRules" ref="goalFormRef" label-width="100px">
        <el-form-item label="目标类型" prop="goalType">
          <el-select v-model="goalForm.goalType" placeholder="选择目标类型" style="width: 100%">
            <el-option label="每日学习时长" value="DAILY_MINUTES" />
            <el-option label="每周学习天数" value="WEEKLY_DAYS" />
            <el-option label="每周学习时长" value="WEEKLY_MINUTES" />
            <el-option label="每月学习时长" value="MONTHLY_MINUTES" />
          </el-select>
        </el-form-item>

        <el-form-item label="目标值" prop="targetValue">
          <el-input-number 
            v-model="goalForm.targetValue" 
            :min="getTargetMin(goalForm.goalType)" 
            :max="getTargetMax(goalForm.goalType)"
            :controls="false"
            :precision="0"
            style="width: 100%"
            class="left-align-input"
            @blur="clampTargetValue"
            @change="clampTargetValue"
          />
          <div class="form-hint-group">
            <span class="form-hint-item">{{ getTargetHint(goalForm.goalType) }}</span>
            <span v-if="goalForm.goalType" class="form-hint-item">
              范围：{{ getTargetMin(goalForm.goalType) }} - {{ getTargetMax(goalForm.goalType) }}
            </span>
          </div>
        </el-form-item>

        <el-form-item label="开始日期" prop="startDate">
          <el-date-picker
            v-model="goalForm.startDate"
            type="date"
            placeholder="选择开始日期"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledStartDate"
            placement="bottom-end"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="结束日期" prop="endDate">
          <el-date-picker
            v-model="goalForm.endDate"
            type="date"
            placeholder="选择结束日期"
            value-format="YYYY-MM-DD"
            :disabled-date="disabledEndDate"
            placement="bottom-end"
            style="width: 100%"
          />
        </el-form-item>

        <el-form-item label="目标描述">
          <el-input
            v-model="goalForm.description"
            type="textarea"
            :rows="3"
            placeholder="可选，填写目标描述"
            maxlength="200"
            show-word-limit
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitGoal" :loading="submitting">
          {{ editingGoal ? '保存修改' : '确认设定' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showProgressDialog" title="目标进度详情" width="600px">
      <div v-if="currentGoal" class="progress-detail">
        <div class="detail-header">
          <h3>{{ getGoalTypeLabel(currentGoal.goalType) }}</h3>
          <el-tag :type="currentGoal.status === 2 ? 'success' : currentGoal.status === 3 ? 'info' : 'primary'" size="large">
            {{ currentGoal.status === 1 ? '进行中' : currentGoal.status === 2 ? '已完成' : '已过期' }}
          </el-tag>
        </div>

        <div class="detail-stats">
          <div class="stat-item">
            <div class="stat-value">{{ currentGoal.currentValue || 0 }}</div>
            <div class="stat-label">当前完成</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ currentGoal.targetValue }}</div>
            <div class="stat-label">目标值</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ getProgressPercent(currentGoal) }}%</div>
            <div class="stat-label">完成进度</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ getRemainingValue(currentGoal) }}</div>
            <div class="stat-label">还需完成</div>
          </div>
        </div>

        <el-progress 
          :percentage="getProgressPercent(currentGoal)" 
          :color="getProgressColor(currentGoal)"
          :stroke-width="20"
        />

        <div class="detail-info">
          <p><strong>目标描述：</strong>{{ currentGoal.description || '暂无描述' }}</p>
          <p><strong>时间范围：</strong>{{ currentGoal.startDate }} 至 {{ currentGoal.endDate }}</p>
          <p><strong>奖励积分：</strong>完成目标可获得 <el-tag type="warning">{{ getBonusPoints(currentGoal) }}</el-tag> 积分</p>
        </div>

        <el-alert 
          v-if="currentGoal.status === 1" 
          type="info" 
          :closable="false"
          show-icon
        >
          提示：系统会根据您的学习记录自动更新目标进度，完成目标后将自动发放奖励积分！
        </el-alert>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Flag, CircleCheck, Coin, Plus, Refresh, Calendar, Clock } from '@element-plus/icons-vue';
import { getGoalList, getGoalDetails, createGoal, updateGoal, deleteGoal as deleteGoalApi, getGoalProgress } from '@/api/studyGoal';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const goalList = ref([]);
const goalDetails = ref({});
const totalBonusPoints = ref(0);
const filterStatus = ref(null);
const loading = ref(false);
const submitting = ref(false);

const showCreateDialog = ref(false);
const showProgressDialog = ref(false);
const editingGoal = ref(null);
const currentGoal = ref(null);

const goalFormRef = ref(null);
const goalForm = ref({
  goalType: '',
  targetValue: null,
  startDate: '',
  endDate: '',
  description: ''
});

const validateTargetRange = (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    callback(new Error('请输入目标值'));
    return;
  }
  const min = getTargetMin(goalForm.value.goalType);
  const max = getTargetMax(goalForm.value.goalType);
  if (value < min || value > max) {
    callback(new Error(`目标值必须在 ${min} - ${max} 之间`));
    return;
  }
  callback();
};

const clampTargetValue = () => {
  if (goalForm.value.targetValue === null || goalForm.value.targetValue === undefined) return;
  const min = getTargetMin(goalForm.value.goalType);
  const max = getTargetMax(goalForm.value.goalType);
  let value = parseInt(goalForm.value.targetValue);
  if (isNaN(value)) {
    value = min;
  }
  if (value < min) {
    goalForm.value.targetValue = min;
    ElMessage.warning(`目标值不能小于 ${min}，已自动修正`);
  } else if (value > max) {
    goalForm.value.targetValue = max;
    ElMessage.warning(`目标值不能大于 ${max}，已自动修正`);
  } else {
    goalForm.value.targetValue = value;
  }
};

const goalRules = {
  goalType: [{ required: true, message: '请选择目标类型', trigger: 'change' }],
  targetValue: [
    { required: true, message: '请输入目标值', trigger: ['blur', 'change'] },
    { validator: validateTargetRange, trigger: ['blur', 'change'] }
  ],
  startDate: [{ required: true, message: '请选择开始日期', trigger: 'change' }],
  endDate: [{ required: true, message: '请选择结束日期', trigger: 'change' }]
};

const filteredGoals = computed(() => {
  if (!filterStatus.value) {
    return goalList.value;
  }
  return goalList.value.filter(g => g.status === parseInt(filterStatus.value));
});

const getGoalTypeLabel = (type) => {
  const labels = {
    'DAILY_MINUTES': '每日学习时长',
    'WEEKLY_DAYS': '每周学习天数',
    'WEEKLY_MINUTES': '每周学习时长',
    'MONTHLY_MINUTES': '每月学习时长'
  };
  return labels[type] || type;
};

const getGoalTypeClass = (type) => {
  const classes = {
    'DAILY_MINUTES': 'type-daily',
    'WEEKLY_DAYS': 'type-weekly-days',
    'WEEKLY_MINUTES': 'type-weekly-minutes',
    'MONTHLY_MINUTES': 'type-monthly'
  };
  return classes[type] || 'type-default';
};

const getGoalUnitLabel = (unit) => {
  const labels = {
    'minutes': '分钟',
    'days': '天'
  };
  return labels[unit] || unit;
};

const getProgressPercent = (goal) => {
  if (!goal || !goal.targetValue || goal.targetValue === 0) return 0;
  const current = goal.currentValue || 0;
  const percent = Math.min(100, Math.round((current / goal.targetValue) * 100));
  return percent;
};

const getProgressColor = (goal) => {
  if (goal.status === 2) return '#67c23a';
  if (goal.status === 3) return '#909399';
  const percent = getProgressPercent(goal);
  if (percent >= 80) return '#67c23a';
  if (percent >= 50) return '#409eff';
  if (percent >= 20) return '#e6a23c';
  return '#f56c6c';
};

const getRemainingValue = (goal) => {
  const current = goal.currentValue || 0;
  const target = goal.targetValue || 0;
  return Math.max(0, target - current);
};

const getBonusPoints = (goal) => {
  const points = {
    'DAILY_MINUTES': 15,
    'WEEKLY_DAYS': 30,
    'WEEKLY_MINUTES': 30,
    'MONTHLY_MINUTES': 50
  };
  return points[goal.goalType] || 15;
};

const getDefaultDescription = (goal) => {
  const desc = {
    'DAILY_MINUTES': `每天学习 ${goal.targetValue} 分钟`,
    'WEEKLY_DAYS': `每周学习 ${goal.targetValue} 天`,
    'WEEKLY_MINUTES': `每周学习 ${goal.targetValue} 分钟`,
    'MONTHLY_MINUTES': `每月学习 ${goal.targetValue} 分钟`
  };
  return desc[goal.goalType] || '';
};

const getTargetHint = (type) => {
  const hints = {
    'DAILY_MINUTES': '单位：分钟，建议每天学习 120-300 分钟',
    'WEEKLY_DAYS': '单位：天，建议每周学习 5-7 天',
    'WEEKLY_MINUTES': '单位：分钟，建议每周学习 600-1500 分钟',
    'MONTHLY_MINUTES': '单位：分钟，建议每月学习 2400-6000 分钟'
  };
  return hints[type] || '';
};

const getTargetMin = (type) => {
  if (type === 'WEEKLY_DAYS') {
    return 1;
  }
  return 1;
};

const getTargetMax = (type) => {
  switch (type) {
    case 'WEEKLY_DAYS':
      return 7;
    case 'DAILY_MINUTES':
      return 1440;
    case 'WEEKLY_MINUTES':
      return 10080;
    case 'MONTHLY_MINUTES':
      return 43200;
    default:
      return 9999;
  }
};

const disabledStartDate = (time) => {
  return time.getTime() < Date.now() - 8.64e7;
};

const disabledEndDate = (time) => {
  if (!goalForm.value.startDate) return false;
  const startDate = new Date(goalForm.value.startDate);
  return time.getTime() <= startDate.getTime();
};

const fetchGoals = async () => {
  if (!userStore.userId) return;
  loading.value = true;
  try {
    const [listData, detailsData] = await Promise.all([
      getGoalList(userStore.userId),
      getGoalDetails(userStore.userId)
    ]);
    goalList.value = listData || [];
    goalDetails.value = detailsData || {};
  } catch (e) {
    console.error('获取目标列表失败', e);
    ElMessage.error('获取目标列表失败');
  } finally {
    loading.value = false;
  }
};

const refreshGoals = () => {
  fetchGoals();
  ElMessage.success('已刷新');
};

const editGoal = (goal) => {
  editingGoal.value = goal;
  goalForm.value = {
    goalType: goal.goalType,
    targetValue: goal.targetValue,
    startDate: goal.startDate,
    endDate: goal.endDate,
    description: goal.description || ''
  };
  showCreateDialog.value = true;
};

const viewGoalProgress = async (goal) => {
  currentGoal.value = goal;
  showProgressDialog.value = true;
};

const deleteGoal = async (goal) => {
  try {
    await ElMessageBox.confirm('确定要删除这个学习目标吗？此操作不可恢复。', '确认删除', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await deleteGoalApi(goal.id);
    ElMessage.success('目标已删除');
    fetchGoals();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败');
    }
  }
};

const resetGoalForm = () => {
  goalForm.value = {
    goalType: '',
    targetValue: null,
    startDate: '',
    endDate: '',
    description: ''
  };
  if (goalFormRef.value) {
    goalFormRef.value.resetFields();
  }
};

const submitGoal = async () => {
  if (!goalFormRef.value) return;
  
  await goalFormRef.value.validate(async (valid) => {
    if (!valid) return;
    
    submitting.value = true;
    try {
      const goalData = {
        studentId: userStore.userId,
        ...goalForm.value
      };
      
      if (editingGoal.value) {
        await updateGoal(editingGoal.value.id, goalData);
        ElMessage.success('目标已更新');
      } else {
        await createGoal(goalData);
        ElMessage.success('目标设定成功');
      }
      
      showCreateDialog.value = false;
      editingGoal.value = null;
      resetGoalForm();
      fetchGoals();
    } catch (e) {
      console.error('提交目标失败', e);
      ElMessage.error(e.message || '操作失败');
    } finally {
      submitting.value = false;
    }
  });
};

onMounted(() => {
  fetchGoals();
});
</script>

<style scoped>
.study-goals-page {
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

.goals-card {
  border-radius: 12px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.empty-state {
  padding: 40px 0;
}

.goals-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.goal-item {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  border-left: 4px solid #409eff;
  transition: all 0.3s ease;
}

.goal-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.goal-item.goal-completed {
  border-left-color: #67c23a;
  background: #f0f9eb;
}

.goal-item.goal-expired {
  border-left-color: #909399;
  background: #f4f4f5;
  opacity: 0.8;
}

.goal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.goal-type-badge {
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

.goal-type-badge.type-daily {
  background: linear-gradient(135deg, #409eff, #66b1ff);
}

.goal-type-badge.type-weekly-days {
  background: linear-gradient(135deg, #67c23a, #85ce61);
}

.goal-type-badge.type-weekly-minutes {
  background: linear-gradient(135deg, #e6a23c, #ebb563);
}

.goal-type-badge.type-monthly {
  background: linear-gradient(135deg, #909399, #c0c4cc);
}

.goal-actions {
  display: flex;
  gap: 8px;
}

.delete-btn {
  color: #f56c6c !important;
}

.goal-body {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.goal-description {
  color: #606266;
  font-size: 14px;
}

.goal-progress {
  padding: 12px 0;
}

.progress-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.progress-text {
  font-size: 14px;
  color: #606266;
}

.progress-text strong {
  color: #303133;
  font-size: 16px;
}

.progress-unit {
  color: #909399;
  margin-left: 4px;
}

.progress-percent {
  font-size: 16px;
  font-weight: 600;
  color: #409eff;
}

.goal-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.form-hint-group {
  display: flex;
  flex-direction: column;
  margin-top: 8px;
  font-size: 12px;
  color: #909399;
  gap: 4px;
}

.form-hint-item {
  font-size: 12px;
  color: #909399;
}

.left-align-input :deep(.el-input__inner) {
  text-align: left !important;
}

:deep(.el-form-item__content) {
  justify-content: flex-start;
}

:deep(.el-date-editor) {
  width: 100% !important;
}

:deep(.el-select) {
  width: 100% !important;
}

.progress-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-header h3 {
  margin: 0;
  font-size: 20px;
  color: #303133;
}

.detail-stats {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  text-align: center;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.detail-info {
  margin-top: 20px;
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.detail-info p {
  margin: 8px 0;
  color: #606266;
}

.detail-info p strong {
  color: #303133;
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }
  
  .detail-stats {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
