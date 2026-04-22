<template>
  <div class="study-groups-page">
    <h2 class="page-title">学习小组</h2>
    
    <div class="overview-cards">
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #409eff, #66b1ff);">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ myGroups.length }}</div>
            <div class="card-label">我的小组</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #67c23a, #85ce61);">
            <el-icon size="28"><Clock /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ totalStudyMinutes }}</div>
            <div class="card-label">总学习时长(分钟)</div>
          </div>
        </div>
      </el-card>
      
      <el-card class="overview-card">
        <div class="card-content">
          <div class="card-icon" style="background: linear-gradient(135deg, #e6a23c, #ebb563);">
            <el-icon size="28"><ChatDotRound /></el-icon>
          </div>
          <div class="card-info">
            <div class="card-value">{{ totalPosts }}</div>
            <div class="card-label">总动态数</div>
          </div>
        </div>
      </el-card>
    </div>

    <el-card class="action-card">
      <el-button type="primary" size="large" @click="showCreateDialog = true">
        <el-icon><Plus /></el-icon> 创建小组
      </el-button>
      <el-button @click="refreshGroups">
        <el-icon><Refresh /></el-icon> 刷新
      </el-button>
    </el-card>

    <el-tabs v-model="activeTab" class="groups-tabs">
      <el-tab-pane label="我的小组" name="my">
        <el-card class="groups-card">
          <div v-if="myGroups.length === 0" class="empty-state">
            <el-empty description="您还没有加入任何小组">
              <el-button type="primary" @click="activeTab = 'search'">去探索</el-button>
            </el-empty>
          </div>

          <div v-else class="groups-list">
            <div 
              v-for="group in myGroups" 
              :key="group.id" 
              class="group-item"
              @click="viewGroupDetail(group)"
            >
              <div class="group-avatar">
                <el-avatar :size="60" :src="group.groupAvatar">
                  <el-icon size="30"><User /></el-icon>
                </el-avatar>
              </div>
              <div class="group-info">
                <div class="group-header">
                  <h3 class="group-name">{{ group.groupName }}</h3>
                  <el-tag v-if="group.isPublic === 1" type="success" size="small">公开</el-tag>
                  <el-tag v-else type="info" size="small">私有</el-tag>
                </div>
                <p class="group-desc">{{ group.groupDescription || '暂无描述' }}</p>
                <div class="group-meta">
                  <span class="meta-item">
                    <el-icon><User /></el-icon>
                    {{ group.currentMembers }}/{{ group.maxMembers }} 人
                  </span>
                  <span class="meta-item">
                    <el-icon><Clock /></el-icon>
                    {{ group.totalStudyMinutes }} 分钟
                  </span>
                  <span class="meta-item">
                    <el-icon><ChatDotRound /></el-icon>
                    {{ group.totalPosts }} 条动态
                  </span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="探索小组" name="search">
        <el-card class="search-card">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索小组名称或描述"
            prefix-icon="Search"
            clearable
            @clear="searchGroups"
            @keyup.enter="searchGroups"
          >
            <template #append>
              <el-button @click="searchGroups">搜索</el-button>
            </template>
          </el-input>
        </el-card>

        <el-card class="groups-card">
          <div v-if="searchGroupsLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="searchedGroups.length === 0" class="empty-state">
            <el-empty :description="searchKeyword ? '未找到相关小组' : '输入关键词搜索小组'" />
          </div>

          <div v-else class="groups-list">
            <div 
              v-for="group in searchedGroups" 
              :key="group.id" 
              class="group-item"
            >
              <div class="group-avatar">
                <el-avatar :size="60" :src="group.groupAvatar">
                  <el-icon size="30"><User /></el-icon>
                </el-avatar>
              </div>
              <div class="group-info">
                <div class="group-header">
                  <h3 class="group-name">{{ group.groupName }}</h3>
                  <el-tag v-if="group.isPublic === 1" type="success" size="small">公开</el-tag>
                  <el-tag v-else type="info" size="small">私有</el-tag>
                </div>
                <p class="group-desc">{{ group.groupDescription || '暂无描述' }}</p>
                <div class="group-meta">
                  <span class="meta-item">
                    <el-icon><User /></el-icon>
                    {{ group.currentMembers }}/{{ group.maxMembers }} 人
                  </span>
                  <span class="meta-item">
                    <el-icon><Clock /></el-icon>
                    {{ group.totalStudyMinutes }} 分钟
                  </span>
                </div>
              </div>
              <div class="group-actions">
                <el-button 
                  v-if="!isInGroup(group.id)" 
                  type="primary" 
                  size="small"
                  @click.stop="joinGroup(group)"
                >
                  加入
                </el-button>
                <el-button 
                  v-else 
                  type="success" 
                  size="small"
                  disabled
                >
                  已加入
                </el-button>
              </div>
            </div>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showCreateDialog" title="创建学习小组" width="500px">
      <el-form :model="createForm" :rules="createRules" ref="createFormRef" label-width="100px">
        <el-form-item label="小组名称" prop="groupName">
          <el-input v-model="createForm.groupName" placeholder="请输入小组名称" maxlength="50" show-word-limit />
        </el-form-item>

        <el-form-item label="小组描述">
          <el-input
            v-model="createForm.groupDescription"
            type="textarea"
            :rows="3"
            placeholder="请输入小组描述"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="最大人数">
          <el-input-number v-model="createForm.maxMembers" :min="2" :max="100" :controls="false" />
        </el-form-item>

        <el-form-item label="是否公开">
          <el-radio-group v-model="createForm.isPublic">
            <el-radio :label="1">公开（任何人可搜索并申请加入）</el-radio>
            <el-radio :label="0">私有（仅邀请可加入）</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="加入审核">
          <el-radio-group v-model="createForm.joinApprovalRequired">
            <el-radio :label="0">无需审核</el-radio>
            <el-radio :label="1">需要审核</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showCreateDialog = false">取消</el-button>
        <el-button type="primary" @click="submitCreateGroup" :loading="creating">
          创建
        </el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="showDetailDialog" :title="currentGroup?.groupName" width="600px">
      <div v-if="currentGroup" class="group-detail">
        <div class="detail-header">
          <el-avatar :size="80" :src="currentGroup.groupAvatar">
            <el-icon size="40"><User /></el-icon>
          </el-avatar>
          <div class="detail-info">
            <h2>{{ currentGroup.groupName }}</h2>
            <div class="detail-tags">
              <el-tag v-if="currentGroup.isPublic === 1" type="success">公开</el-tag>
              <el-tag v-else type="info">私有</el-tag>
              <el-tag v-if="currentGroup.joinApprovalRequired === 1" type="warning">需审核</el-tag>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="detail-stats">
          <div class="stat-item">
            <div class="stat-value">{{ currentGroup.currentMembers }}</div>
            <div class="stat-label">成员数</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ currentGroup.totalStudyMinutes }}</div>
            <div class="stat-label">总学习时长(分钟)</div>
          </div>
          <div class="stat-item">
            <div class="stat-value">{{ currentGroup.totalPosts }}</div>
            <div class="stat-label">动态数</div>
          </div>
        </div>

        <el-divider />

        <div class="detail-description">
          <h4>小组描述</h4>
          <p>{{ currentGroup.groupDescription || '暂无描述' }}</p>
        </div>

        <div class="detail-actions">
          <el-button type="primary" @click="viewGroupRanking">
            <el-icon><Trophy /></el-icon> 小组排名
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { User, Plus, Refresh, Search, Loading, ChatDotRound, Clock, Trophy } from '@element-plus/icons-vue';
import { getMyGroups, searchGroups, createGroup, getGroupDetail, getGroupStatistics } from '@/api/studyGroup';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const activeTab = ref('my');
const myGroups = ref([]);
const searchedGroups = ref([]);
const searchKeyword = ref('');
const searchGroupsLoading = ref(false);
const loading = ref(false);
const creating = ref(false);

const showCreateDialog = ref(false);
const showDetailDialog = ref(false);
const currentGroup = ref(null);

const createFormRef = ref(null);
const createForm = ref({
  groupName: '',
  groupDescription: '',
  maxMembers: 50,
  isPublic: 1,
  joinApprovalRequired: 0
});

const createRules = {
  groupName: [
    { required: true, message: '请输入小组名称', trigger: 'blur' },
    { min: 2, max: 50, message: '小组名称长度为 2-50 个字符', trigger: 'blur' }
  ]
};

const totalStudyMinutes = computed(() => {
  return myGroups.value.reduce((sum, group) => sum + (group.totalStudyMinutes || 0), 0);
});

const totalPosts = computed(() => {
  return myGroups.value.reduce((sum, group) => sum + (group.totalPosts || 0), 0);
});

const myGroupIds = computed(() => {
  return myGroups.value.map(g => g.id);
});

const isInGroup = (groupId) => {
  return myGroupIds.value.includes(groupId);
};

const fetchMyGroups = async () => {
  if (!userStore.userId) return;
  loading.value = true;
  try {
    const data = await getMyGroups(userStore.userId);
    myGroups.value = data || [];
  } catch (e) {
    console.error('获取我的小组失败', e);
    ElMessage.error('获取我的小组失败');
  } finally {
    loading.value = false;
  }
};

const searchGroupsList = async () => {
  searchGroupsLoading.value = true;
  try {
    const data = await searchGroups(searchKeyword.value, 1, 20);
    searchedGroups.value = data || [];
  } catch (e) {
    console.error('搜索小组失败', e);
    ElMessage.error('搜索小组失败');
  } finally {
    searchGroupsLoading.value = false;
  }
};

const refreshGroups = () => {
  fetchMyGroups();
  if (activeTab.value === 'search') {
    searchGroupsList();
  }
  ElMessage.success('已刷新');
};

const viewGroupDetail = async (group) => {
  try {
    const data = await getGroupDetail(group.id);
    currentGroup.value = data;
    showDetailDialog.value = true;
  } catch (e) {
    console.error('获取小组详情失败', e);
    ElMessage.error('获取小组详情失败');
  }
};

const joinGroup = async (group) => {
  try {
    if (group.joinApprovalRequired === 1) {
      await ElMessageBox.confirm(
        '该小组需要审核才能加入，确定要申请加入吗？',
        '申请加入',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      );
      ElMessage.success('已提交申请，请等待审核');
    } else {
      await ElMessageBox.confirm(
        `确定要加入 "${group.groupName}" 吗？`,
        '加入小组',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'info'
        }
      );
      ElMessage.success('加入成功');
    }
    fetchMyGroups();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '操作失败');
    }
  }
};

const viewGroupRanking = () => {
  ElMessage.info('小组排名功能开发中...');
};

const resetCreateForm = () => {
  createForm.value = {
    groupName: '',
    groupDescription: '',
    maxMembers: 50,
    isPublic: 1,
    joinApprovalRequired: 0
  };
  if (createFormRef.value) {
    createFormRef.value.resetFields();
  }
};

const submitCreateGroup = async () => {
  if (!createFormRef.value) return;

  await createFormRef.value.validate(async (valid) => {
    if (!valid) return;

    creating.value = true;
    try {
      await createGroup(createForm.value, userStore.userId);
      ElMessage.success('小组创建成功');
      showCreateDialog.value = false;
      resetCreateForm();
      fetchMyGroups();
    } catch (e) {
      console.error('创建小组失败', e);
      ElMessage.error(e.message || '创建失败');
    } finally {
      creating.value = false;
    }
  });
};

onMounted(() => {
  fetchMyGroups();
});
</script>

<style scoped>
.study-groups-page {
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

.groups-tabs {
  margin-top: 20px;
}

.search-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.groups-card {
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

.groups-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.group-item {
  background: #f9fafc;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: flex-start;
  gap: 16px;
  transition: all 0.3s ease;
  cursor: pointer;
  border: 2px solid transparent;
}

.group-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  border-color: #409eff;
}

.group-avatar {
  flex-shrink: 0;
}

.group-info {
  flex: 1;
  min-width: 0;
}

.group-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 8px;
}

.group-name {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.group-desc {
  color: #606266;
  font-size: 14px;
  margin: 0 0 12px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.group-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 16px;
  font-size: 13px;
  color: #909399;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 4px;
}

.group-actions {
  flex-shrink: 0;
}

.group-detail {
  padding: 10px 0;
}

.detail-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.detail-info h2 {
  margin: 0 0 12px 0;
  font-size: 24px;
  color: #303133;
}

.detail-tags {
  display: flex;
  gap: 8px;
}

.detail-stats {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16px;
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

.detail-description h4 {
  margin: 0 0 8px 0;
  color: #303133;
}

.detail-description p {
  margin: 0;
  color: #606266;
  line-height: 1.6;
}

.detail-actions {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .overview-cards {
    grid-template-columns: 1fr;
  }

  .detail-stats {
    grid-template-columns: 1fr;
  }

  .group-item {
    flex-direction: column;
    align-items: center;
    text-align: center;
  }

  .group-header {
    justify-content: center;
  }

  .group-meta {
    justify-content: center;
  }
}
</style>
