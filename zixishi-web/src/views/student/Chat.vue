<template>
  <div class="chat-page">
    <div class="chat-container">
      <div class="chat-sidebar">
        <div class="sidebar-header">
          <h3 class="sidebar-title">消息</h3>
          <el-button type="primary" size="small" circle @click="showNewChat = true">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
        
        <el-input
          v-model="searchKeyword"
          placeholder="搜索会话"
          prefix-icon="Search"
          clearable
          style="margin-bottom: 12px"
        />

        <div class="session-list">
          <div
            v-for="session in filteredSessions"
            :key="session.sessionId"
            class="session-item"
            :class="{
              active: currentSession?.sessionId === session.sessionId,
              unread: session.unreadCount > 0
            }"
            @click="selectSession(session)"
          >
            <div class="session-avatar">
              <el-avatar :size="48" :src="session.avatar">
                <el-icon :size="24" v-if="session.sessionType === 'GROUP'">
                  <UserFilled />
                </el-icon>
                <el-icon :size="24" v-else>
                  <ChatDotRound />
                </el-icon>
              </el-avatar>
              <el-badge
                v-if="session.unreadCount > 0"
                :value="session.unreadCount"
                :max="99"
                class="unread-badge"
              />
            </div>
            <div class="session-info">
              <div class="session-header">
                <span class="session-name">{{ session.name }}</span>
                <span class="session-time">{{ formatTime(session.lastMessageTime) }}</span>
              </div>
              <div class="session-preview">
                <span class="last-message">{{ session.lastMessage || '暂无消息' }}</span>
                <div class="session-badges">
                  <el-tag v-if="session.isTop" type="danger" size="small" effect="plain">置顶</el-tag>
                  <el-tag v-if="session.isMuted" type="info" size="small" effect="plain">免打扰</el-tag>
                </div>
              </div>
            </div>
            <div class="session-actions" @click.stop>
              <el-dropdown trigger="click">
                <el-icon class="action-icon"><MoreFilled /></el-icon>
                <template #dropdown>
                  <el-dropdown-menu>
                    <el-dropdown-item @click="handleToggleTop(session)">
                      <el-icon><Top /></el-icon>
                      {{ session.isTop ? '取消置顶' : '置顶' }}
                    </el-dropdown-item>
                    <el-dropdown-item @click="handleToggleMute(session)">
                      <el-icon><Bell /></el-icon>
                      {{ session.isMuted ? '取消免打扰' : '免打扰' }}
                    </el-dropdown-item>
                    <el-dropdown-item divided>
                      <el-icon><Delete /></el-icon>
                      删除会话
                    </el-dropdown-item>
                  </el-dropdown-menu>
                </template>
              </el-dropdown>
            </div>
          </div>
          
          <div v-if="sessions.length === 0" class="empty-sessions">
            <el-empty description="暂无会话，开始聊天吧！" :image-size="80" />
          </div>
        </div>
      </div>

      <div class="chat-main">
        <template v-if="currentSession">
          <div class="chat-header">
            <div class="chat-info">
              <el-avatar :size="36" :src="currentSession.avatar">
                <el-icon :size="20" v-if="currentSession.sessionType === 'GROUP'">
                  <UserFilled />
                </el-icon>
                <el-icon :size="20" v-else>
                  <ChatDotRound />
                </el-icon>
              </el-avatar>
              <div class="chat-meta">
                <span class="chat-title">{{ currentSession.name }}</span>
                <span class="chat-subtitle">
                  {{ currentSession.sessionType === 'GROUP' ? '小组聊天' : '私信' }}
                  {{ currentSession.isMuted ? ' · 免打扰' : '' }}
                </span>
              </div>
            </div>
            <div class="chat-actions">
              <el-button type="text" size="small" @click="refreshMessages">
                <el-icon><Refresh /></el-icon>
              </el-button>
              <el-button type="text" size="small">
                <el-icon><MoreFilled /></el-icon>
              </el-button>
            </div>
          </div>

          <div class="chat-messages" ref="messagesContainer">
            <div
              v-for="(msg, index) in messages"
              :key="msg.id"
              class="message-item"
              :class="{
                'message-self': msg.senderId === userId,
                'message-other': msg.senderId !== userId,
                'message-recalled': msg.isRecalled
              }"
            >
              <div class="message-avatar">
                <el-avatar :size="36">
                  <el-icon :size="18"><User /></el-icon>
                </el-avatar>
              </div>
              <div class="message-content">
                <div class="message-header">
                  <span class="message-sender">
                    {{ msg.senderId === userId ? '我' : `用户${msg.senderId}` }}
                  </span>
                  <span class="message-time">{{ formatTime(msg.sendTime) }}</span>
                </div>
                <div class="message-bubble">
                  <template v-if="msg.isRecalled">
                    <span class="recalled-text">
                      <el-icon><Warning /></el-icon>
                      该消息已撤回
                    </span>
                  </template>
                  <template v-else-if="msg.messageType === 'TEXT'">
                    <p class="text-content">{{ msg.content }}</p>
                  </template>
                  <template v-else-if="msg.messageType === 'IMAGE'">
                    <el-image
                      :src="msg.mediaUrl"
                      :preview-src-list="[msg.mediaUrl]"
                      class="image-message"
                      fit="cover"
                    />
                  </template>
                  <template v-else-if="msg.messageType === 'FILE'">
                    <div class="file-message">
                      <el-icon class="file-icon"><Document /></el-icon>
                      <div class="file-info">
                        <span class="file-name">{{ msg.mediaName }}</span>
                        <span class="file-size">{{ formatFileSize(msg.mediaSize) }}</span>
                      </div>
                      <el-icon class="download-icon"><Download /></el-icon>
                    </div>
                  </template>
                </div>
                <div class="message-actions" v-if="msg.senderId === userId && !msg.isRecalled">
                  <el-button
                    v-if="canRecall(msg)"
                    type="text"
                    size="small"
                    @click="handleRecall(msg)"
                  >
                    撤回
                  </el-button>
                </div>
              </div>
            </div>
            
            <div v-if="messagesLoading" class="loading-messages">
              <el-icon class="is-loading" size="24"><Loading /></el-icon>
              <span>加载中...</span>
            </div>
          </div>

          <div class="chat-input">
            <div class="input-actions">
              <el-button type="text" size="small">
                <el-icon><Picture /></el-icon>
              </el-button>
              <el-button type="text" size="small">
                <el-icon><FolderOpened /></el-icon>
              </el-button>
              <el-button type="text" size="small">
                <el-icon><Smile /></el-icon>
              </el-button>
            </div>
            <el-input
              v-model="inputMessage"
              type="textarea"
              :rows="2"
              placeholder="输入消息..."
              maxlength="500"
              show-word-limit
              resize="none"
              @keyup.enter.ctrl="sendMessage"
            />
            <div class="send-actions">
              <el-button type="primary" :loading="sending" @click="sendMessage">
                发送
              </el-button>
            </div>
          </div>
        </template>
        
        <template v-else>
          <div class="empty-chat">
            <el-empty description="选择一个会话开始聊天" :image-size="120">
              <template #image>
                <el-icon :size="80" color="#c0c4cc">
                  <ChatDotRound />
                </el-icon>
              </template>
            </el-empty>
          </div>
        </template>
      </div>
    </div>

    <el-dialog v-model="showNewChat" title="发起新聊天" width="400px">
      <el-form label-width="80px">
        <el-form-item label="聊天类型">
          <el-radio-group v-model="newChatType">
            <el-radio value="PRIVATE">私信</el-radio>
            <el-radio value="GROUP">小组</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="选择对象">
          <el-input
            v-if="newChatType === 'PRIVATE'"
            v-model="newChatUserId"
            type="number"
            placeholder="请输入用户ID"
          />
          <el-input
            v-else
            v-model="newChatGroupId"
            type="number"
            placeholder="请输入小组ID"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNewChat = false">取消</el-button>
        <el-button type="primary" @click="startNewChat">开始聊天</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, nextTick, watch } from 'vue';
import { ElMessage } from 'element-plus';
import {
  User,
  UserFilled,
  ChatDotRound,
  Plus,
  Search,
  MoreFilled,
  Top,
  Bell,
  Delete,
  Refresh,
  Loading,
  Warning,
  Picture,
  FolderOpened,
  Smile,
  Document,
  Download
} from '@element-plus/icons-vue';
import { useUserStore } from '@/store/user';
import {
  getMySessions,
  getSessionMessages,
  sendMessage as sendMessageApi,
  markMessagesAsRead,
  toggleMute,
  toggleTop,
  recallMessage,
  getOrCreatePrivateSession,
  getOrCreateGroupSession
} from '@/api/chat';

const userStore = useUserStore();
const userId = computed(() => userStore.userId);

const sessions = ref([]);
const currentSession = ref(null);
const messages = ref([]);
const messagesLoading = ref(false);
const sending = ref(false);
const inputMessage = ref('');
const searchKeyword = ref('');
const messagesContainer = ref(null);

const showNewChat = ref(false);
const newChatType = ref('PRIVATE');
const newChatUserId = ref('');
const newChatGroupId = ref('');

const filteredSessions = computed(() => {
  if (!searchKeyword.value) {
    return sessions.value.sort((a, b) => {
      if (a.isTop !== b.isTop) return b.isTop - a.isTop;
      if (!a.lastMessageTime) return 1;
      if (!b.lastMessageTime) return -1;
      return new Date(b.lastMessageTime) - new Date(a.lastMessageTime);
    });
  }
  return sessions.value.filter(s => 
    s.name.toLowerCase().includes(searchKeyword.value.toLowerCase())
  );
});

const formatTime = (time) => {
  if (!time) return '';
  const date = new Date(time);
  const now = new Date();
  const diff = now - date;
  const day = 24 * 60 * 60 * 1000;
  
  if (diff < day && date.toDateString() === now.toDateString()) {
    return date.toLocaleTimeString('zh-CN', { hour: '2-digit', minute: '2-digit' });
  } else if (diff < 2 * day) {
    return '昨天';
  } else {
    return date.toLocaleDateString('zh-CN', { month: '2-digit', day: '2-digit' });
  }
};

const formatFileSize = (bytes) => {
  if (!bytes || bytes === 0) return '0 B';
  const k = 1024;
  const sizes = ['B', 'KB', 'MB', 'GB'];
  const i = Math.floor(Math.log(bytes) / Math.log(k));
  return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i];
};

const canRecall = (message) => {
  if (!message.sendTime) return false;
  const sendTime = new Date(message.sendTime);
  const now = new Date();
  const diff = now - sendTime;
  return diff < 2 * 60 * 1000;
};

const fetchSessions = async () => {
  if (!userId.value) return;
  try {
    const data = await getMySessions(userId.value);
    sessions.value = data || [];
  } catch (e) {
    console.error('获取会话列表失败', e);
  }
};

const fetchMessages = async (sessionId) => {
  if (!userId.value || !sessionId) return;
  messagesLoading.value = true;
  try {
    const result = await getSessionMessages(sessionId, userId.value, 1, 100);
    messages.value = (result?.records || []).reverse();
    scrollToBottom();
  } catch (e) {
    console.error('获取消息失败', e);
    ElMessage.error('获取消息失败');
  } finally {
    messagesLoading.value = false;
  }
};

const scrollToBottom = async () => {
  await nextTick();
  if (messagesContainer.value) {
    messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight;
  }
};

const selectSession = async (session) => {
  currentSession.value = session;
  
  if (session.unreadCount > 0) {
    try {
      await markMessagesAsRead(session.sessionId, userId.value);
      session.unreadCount = 0;
    } catch (e) {
      console.error('标记已读失败', e);
    }
  }
  
  await fetchMessages(session.sessionId);
};

const refreshMessages = () => {
  if (currentSession.value) {
    fetchMessages(currentSession.value.sessionId);
  }
};

const sendMessage = async () => {
  if (!inputMessage.value.trim() || !currentSession.value || sending.value) return;
  
  sending.value = true;
  try {
    const result = await sendMessageApi(
      currentSession.value.sessionId,
      userId.value,
      'TEXT',
      inputMessage.value
    );
    
    if (result) {
      messages.value.push(result);
      currentSession.value.lastMessage = inputMessage.value;
      currentSession.value.lastMessageTime = result.sendTime;
      inputMessage.value = '';
      scrollToBottom();
    }
  } catch (e) {
    console.error('发送消息失败', e);
    ElMessage.error('发送失败');
  } finally {
    sending.value = false;
  }
};

const handleRecall = async (message) => {
  try {
    await recallMessage(message.id, userId.value);
    message.isRecalled = 1;
    ElMessage.success('已撤回');
  } catch (e) {
    ElMessage.error(e.message || '撤回失败');
  }
};

const handleToggleTop = async (session) => {
  try {
    await toggleTop(session.sessionId, userId.value, !session.isTop);
    session.isTop = !session.isTop;
    ElMessage.success(session.isTop ? '已置顶' : '已取消置顶');
  } catch (e) {
    ElMessage.error('操作失败');
  }
};

const handleToggleMute = async (session) => {
  try {
    await toggleMute(session.sessionId, userId.value, !session.isMuted);
    session.isMuted = !session.isMuted;
    ElMessage.success(session.isMuted ? '已开启免打扰' : '已取消免打扰');
  } catch (e) {
    ElMessage.error('操作失败');
  }
};

const startNewChat = async () => {
  try {
    let sessionId;
    
    if (newChatType.value === 'PRIVATE' && newChatUserId.value) {
      const result = await getOrCreatePrivateSession(userId.value, parseInt(newChatUserId.value));
      sessionId = result.sessionId;
    } else if (newChatType.value === 'GROUP' && newChatGroupId.value) {
      const result = await getOrCreateGroupSession(parseInt(newChatGroupId.value));
      sessionId = result.sessionId;
    }
    
    if (sessionId) {
      showNewChat.value = false;
      await fetchSessions();
      const session = sessions.value.find(s => s.sessionId === sessionId);
      if (session) {
        selectSession(session);
      }
    }
  } catch (e) {
    ElMessage.error('创建会话失败');
  }
};

onMounted(() => {
  fetchSessions();
});
</script>

<style scoped>
.chat-page {
  height: calc(100vh - 60px);
  background: #f5f7fa;
  display: flex;
}

.chat-container {
  display: flex;
  width: 100%;
  max-width: 1400px;
  margin: 0 auto;
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.chat-sidebar {
  width: 320px;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.sidebar-title {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.session-list {
  flex: 1;
  overflow-y: auto;
  padding: 8px;
}

.session-item {
  display: flex;
  align-items: flex-start;
  padding: 12px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  margin-bottom: 4px;
}

.session-item:hover {
  background: #f5f7fa;
}

.session-item.active {
  background: #ecf5ff;
}

.session-item.unread {
  font-weight: 500;
}

.session-avatar {
  position: relative;
  margin-right: 12px;
}

.unread-badge {
  position: absolute;
  top: -6px;
  right: -6px;
}

.session-info {
  flex: 1;
  min-width: 0;
}

.session-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.session-name {
  font-size: 15px;
  font-weight: 500;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
  margin-left: 8px;
}

.session-preview {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.last-message {
  font-size: 13px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  flex: 1;
}

.session-badges {
  display: flex;
  gap: 4px;
  margin-left: 8px;
  flex-shrink: 0;
}

.session-actions {
  margin-left: 8px;
  opacity: 0;
  transition: opacity 0.2s;
}

.session-item:hover .session-actions {
  opacity: 1;
}

.action-icon {
  color: #909399;
  font-size: 14px;
  cursor: pointer;
}

.action-icon:hover {
  color: #409eff;
}

.empty-sessions {
  padding: 40px 20px;
}

.chat-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.chat-info {
  display: flex;
  align-items: center;
  gap: 12px;
}

.chat-meta {
  display: flex;
  flex-direction: column;
}

.chat-title {
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.chat-subtitle {
  font-size: 12px;
  color: #909399;
  margin-top: 2px;
}

.chat-actions {
  display: flex;
  gap: 8px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #fafafa;
}

.message-item {
  display: flex;
  margin-bottom: 20px;
}

.message-item.message-self {
  flex-direction: row-reverse;
}

.message-avatar {
  flex-shrink: 0;
  margin: 0 12px;
}

.message-content {
  max-width: 60%;
}

.message-self .message-content {
  align-items: flex-end;
}

.message-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 4px;
}

.message-sender {
  font-size: 12px;
  color: #909399;
}

.message-time {
  font-size: 11px;
  color: #c0c4cc;
}

.message-bubble {
  display: inline-block;
  padding: 10px 14px;
  border-radius: 12px;
  max-width: 100%;
  word-break: break-word;
}

.message-item:not(.message-self) .message-bubble {
  background: #fff;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.08);
}

.message-self .message-bubble {
  background: #409eff;
  color: #fff;
  border-bottom-right-radius: 4px;
}

.text-content {
  margin: 0;
  line-height: 1.5;
  white-space: pre-wrap;
}

.image-message {
  max-width: 200px;
  max-height: 200px;
  border-radius: 8px;
  cursor: pointer;
}

.file-message {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.05);
  border-radius: 8px;
}

.file-icon {
  font-size: 32px;
  color: #409eff;
}

.file-info {
  flex: 1;
  min-width: 0;
}

.file-name {
  display: block;
  font-size: 14px;
  font-weight: 500;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

.download-icon {
  font-size: 18px;
  color: #409eff;
  cursor: pointer;
}

.recalled-text {
  font-style: italic;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 4px;
}

.message-actions {
  margin-top: 4px;
}

.loading-messages {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  padding: 20px;
  color: #909399;
}

.empty-chat {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #fafafa;
}

.chat-input {
  padding: 16px 20px;
  border-top: 1px solid #e4e7ed;
  background: #fff;
}

.input-actions {
  display: flex;
  gap: 4px;
  margin-bottom: 8px;
}

.send-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 12px;
}

@media (max-width: 768px) {
  .chat-container {
    border-radius: 0;
  }
  
  .chat-sidebar {
    display: none;
  }
}
</style>
