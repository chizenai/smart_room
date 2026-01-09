<template>
  <div class="message-center-page">
    <div class="page-header">
      <h2 class="page-title">消息中心</h2>
      <div class="header-actions">
        <el-badge :value="unreadCount" :hidden="unreadCount === 0">
          <el-button type="primary" size="small" @click="handleMarkAllRead" :disabled="unreadCount === 0">
            全部已读
          </el-button>
        </el-badge>
      </div>
    </div>
    
    <div class="message-list" v-loading="loading">
      <div v-if="messageList.length === 0" class="empty-state">
        <el-empty description="暂无消息" />
      </div>
      
      <div
        v-for="msg in messageList"
        :key="msg.id"
        class="message-item"
        :class="{ 'unread': msg.isRead === 0 }"
        @click="handleReadMessage(msg)"
      >
        <div class="message-icon">
          <el-icon :size="24" :color="getTypeColor(msg.type)">
            <Bell v-if="msg.type === 0" />
            <Position v-else-if="msg.type === 1" />
            <Calendar v-else />
          </el-icon>
        </div>
        <div class="message-content">
          <div class="message-header">
            <span class="message-title">{{ msg.title }}</span>
            <el-tag v-if="msg.isRead === 0" type="danger" size="small">未读</el-tag>
          </div>
          <div class="message-body">{{ msg.content }}</div>
          <div class="message-time">{{ formatTime(msg.createTime) }}</div>
        </div>
        <div class="message-actions">
          <el-button type="danger" size="small" text @click.stop="handleDeleteMessage(msg.id)">
            删除
          </el-button>
        </div>
      </div>
    </div>
    
    <!-- 消息详情弹窗 -->
    <el-dialog v-model="detailDialogVisible" :title="currentMessage.title" width="500px">
      <div class="message-detail">
        <div class="detail-type">
          <el-tag :type="getTypeTagType(currentMessage.type)" size="small">
            {{ getTypeText(currentMessage.type) }}
          </el-tag>
        </div>
        <div class="detail-content">{{ currentMessage.content }}</div>
        <div class="detail-time">{{ formatTime(currentMessage.createTime) }}</div>
      </div>
      <template #footer>
        <el-button @click="detailDialogVisible = false">关闭</el-button>
        <el-button v-if="currentMessage.type === 1" type="primary" @click="goToReservation">
          去预约新座位
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Bell, Position, Calendar } from '@element-plus/icons-vue';
import { useRouter } from 'vue-router';
import { getNotificationsByStudentId, markAsRead, markAllAsRead, deleteNotification } from '@/api/notification';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();
const messageList = ref([]);
const loading = ref(false);
const detailDialogVisible = ref(false);
const currentMessage = ref({});

const unreadCount = computed(() => messageList.value.filter(m => m.isRead === 0).length);

const fetchMessages = async () => {
  if (!userStore.userId) return;
  loading.value = true;
  try {
    const data = await getNotificationsByStudentId(userStore.userId);
    messageList.value = data;
  } catch (e) {
    ElMessage.error('获取消息失败');
  } finally {
    loading.value = false;
  }
};

const handleReadMessage = async (msg) => {
  currentMessage.value = msg;
  detailDialogVisible.value = true;
  
  if (msg.isRead === 0) {
    try {
      await markAsRead(msg.id);
      msg.isRead = 1;
    } catch (e) {
      console.error('标记已读失败', e);
    }
  }
};

const handleMarkAllRead = async () => {
  try {
    await markAllAsRead(userStore.userId);
    messageList.value.forEach(m => m.isRead = 1);
    ElMessage.success('已全部标记为已读');
  } catch (e) {
    ElMessage.error('操作失败');
  }
};

const handleDeleteMessage = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条消息吗？', '提示', { type: 'warning' });
    await deleteNotification(id);
    messageList.value = messageList.value.filter(m => m.id !== id);
    ElMessage.success('删除成功');
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败');
  }
};

const getTypeColor = (type) => {
  return { 0: '#409eff', 1: '#e6a23c', 2: '#67c23a' }[type] || '#909399';
};

const getTypeTagType = (type) => {
  return { 0: '', 1: 'warning', 2: 'success' }[type] || 'info';
};

const getTypeText = (type) => {
  return { 0: '系统通知', 1: '座位通知', 2: '预约通知' }[type] || '通知';
};

const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diff = now - date;
  
  if (diff < 60000) return '刚刚';
  if (diff < 3600000) return Math.floor(diff / 60000) + '分钟前';
  if (diff < 86400000) return Math.floor(diff / 3600000) + '小时前';
  if (diff < 604800000) return Math.floor(diff / 86400000) + '天前';
  
  return date.toLocaleDateString();
};

// 跳转到预约页面
const goToReservation = () => {
  detailDialogVisible.value = false;
  router.push('/student/room-list');
};

onMounted(() => { fetchMessages(); });
</script>

<style scoped>
.message-center-page {
  padding: 20px;
  max-width: 800px;
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  margin: 0;
}

.message-list {
  background: #fff;
  border-radius: 8px;
  overflow: hidden;
}

.message-item {
  display: flex;
  align-items: flex-start;
  padding: 16px;
  border-bottom: 1px solid #ebeef5;
  cursor: pointer;
  transition: background 0.2s;
}

.message-item:hover {
  background: #f5f7fa;
}

.message-item.unread {
  background: #ecf5ff;
}

.message-item.unread:hover {
  background: #d9ecff;
}

.message-icon {
  width: 48px;
  height: 48px;
  background: #f5f7fa;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 16px;
  flex-shrink: 0;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.message-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
}

.message-body {
  font-size: 14px;
  color: #606266;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.message-time {
  font-size: 12px;
  color: #909399;
  margin-top: 8px;
}

.message-actions {
  flex-shrink: 0;
  margin-left: 16px;
}

.empty-state {
  padding: 60px 20px;
}

.message-detail {
  padding: 10px 0;
}

.detail-type {
  margin-bottom: 16px;
}

.detail-content {
  font-size: 15px;
  line-height: 1.8;
  color: #303133;
  margin-bottom: 16px;
}

.detail-time {
  font-size: 13px;
  color: #909399;
}
</style>
