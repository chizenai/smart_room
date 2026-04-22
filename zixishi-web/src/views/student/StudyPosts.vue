<template>
  <div class="study-posts-page">
    <h2 class="page-title">学习动态</h2>
    
    <el-card class="create-post-card">
      <el-form :model="newPost" ref="postFormRef">
        <el-form-item>
          <el-input
            v-model="newPost.content"
            type="textarea"
            :rows="3"
            placeholder="分享你的学习心得、打卡记录或学习资源..."
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
        <el-form-item class="post-actions">
          <div class="post-options">
            <el-radio-group v-model="newPost.visibility" size="small">
              <el-radio label="PUBLIC">公开</el-radio>
              <el-radio label="FOLLOWERS">仅粉丝可见</el-radio>
              <el-radio label="PRIVATE">仅自己可见</el-radio>
            </el-radio-group>
          </div>
          <el-button type="primary" @click="submitPost" :loading="posting">
            发布动态
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-tabs v-model="activeTab" class="posts-tabs">
      <el-tab-pane label="广场" name="public">
        <el-card class="posts-card">
          <div v-if="publicPostsLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="publicPosts.length === 0" class="empty-state">
            <el-empty description="暂无可查看的动态，快来发布第一条动态吧！" />
          </div>

          <div v-else class="posts-list">
            <div 
              v-for="post in publicPosts" 
              :key="post.id" 
              class="post-item"
            >
              <div class="post-header">
                <div class="post-author">
                  <el-avatar :size="40">
                    <el-icon :size="24"><User /></el-icon>
                  </el-avatar>
                  <div class="author-info">
                    <span class="author-name">用户 {{ post.studentId }}</span>
                    <span class="post-time">{{ post.createTime }}</span>
                  </div>
                </div>
              </div>

              <div class="post-content">
                <el-tag v-if="post.contentType && post.contentType !== 'TEXT'" type="info" size="small" class="content-type">
                  {{ getContentTypeLabel(post.contentType) }}
                </el-tag>
                <p>{{ post.content }}</p>
                
                <div v-if="post.studyMinutes || post.studyContent" class="checkin-info">
                  <el-tag type="success" size="small">
                    学习了 {{ post.studyMinutes || 0 }} 分钟
                  </el-tag>
                  <span v-if="post.studyContent" class="study-content">{{ post.studyContent }}</span>
                </div>
              </div>

              <div class="post-actions">
                <div class="action-item" @click="handleLike(post)">
                  <el-icon><Heart /></el-icon>
                  <span>{{ post.likeCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleComment(post)">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ post.commentCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleShare(post)">
                  <el-icon><Share /></el-icon>
                  <span>{{ post.shareCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="hasMorePublic" class="load-more">
            <el-button text @click="loadMorePublicPosts">
              加载更多
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="关注" name="following">
        <el-card class="posts-card">
          <div v-if="followingPostsLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="followingPosts.length === 0" class="empty-state">
            <el-empty description="暂无关注用户的动态，快去关注更多好友吧！" />
          </div>

          <div v-else class="posts-list">
            <div 
              v-for="post in followingPosts" 
              :key="post.id" 
              class="post-item"
            >
              <div class="post-header">
                <div class="post-author">
                  <el-avatar :size="40">
                    <el-icon :size="24"><User /></el-icon>
                  </el-avatar>
                  <div class="author-info">
                    <span class="author-name">用户 {{ post.studentId }}</span>
                    <span class="post-time">{{ post.createTime }}</span>
                  </div>
                </div>
              </div>

              <div class="post-content">
                <el-tag v-if="post.contentType && post.contentType !== 'TEXT'" type="info" size="small" class="content-type">
                  {{ getContentTypeLabel(post.contentType) }}
                </el-tag>
                <p>{{ post.content }}</p>
                
                <div v-if="post.studyMinutes || post.studyContent" class="checkin-info">
                  <el-tag type="success" size="small">
                    学习了 {{ post.studyMinutes || 0 }} 分钟
                  </el-tag>
                  <span v-if="post.studyContent" class="study-content">{{ post.studyContent }}</span>
                </div>
              </div>

              <div class="post-actions">
                <div class="action-item" @click="handleLike(post)">
                  <el-icon><Heart /></el-icon>
                  <span>{{ post.likeCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleComment(post)">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ post.commentCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleShare(post)">
                  <el-icon><Share /></el-icon>
                  <span>{{ post.shareCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="hasMoreFollowing" class="load-more">
            <el-button text @click="loadMoreFollowingPosts">
              加载更多
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>

      <el-tab-pane label="我的" name="my">
        <el-card class="posts-card">
          <div v-if="myPostsLoading" class="loading-state">
            <el-icon class="is-loading" size="40"><Loading /></el-icon>
            <p>加载中...</p>
          </div>

          <div v-else-if="myPosts.length === 0" class="empty-state">
            <el-empty description="你还没有发布任何动态" />
          </div>

          <div v-else class="posts-list">
            <div 
              v-for="post in myPosts" 
              :key="post.id" 
              class="post-item"
            >
              <div class="post-header">
                <div class="post-author">
                  <el-avatar :size="40">
                    <el-icon :size="24"><User /></el-icon>
                  </el-avatar>
                  <div class="author-info">
                    <span class="author-name">用户 {{ post.studentId }}</span>
                    <span class="post-time">{{ post.createTime }}</span>
                  </div>
                </div>
                <el-dropdown>
                  <span class="more-icon">
                    <el-icon><MoreFilled /></el-icon>
                  </span>
                  <template #dropdown>
                    <el-dropdown-menu>
                      <el-dropdown-item @click="handleDelete(post)">
                        删除
                      </el-dropdown-item>
                    </el-dropdown-menu>
                  </template>
                </el-dropdown>
              </div>

              <div class="post-content">
                <el-tag v-if="post.contentType && post.contentType !== 'TEXT'" type="info" size="small" class="content-type">
                  {{ getContentTypeLabel(post.contentType) }}
                </el-tag>
                <p>{{ post.content }}</p>
                
                <div v-if="post.studyMinutes || post.studyContent" class="checkin-info">
                  <el-tag type="success" size="small">
                    学习了 {{ post.studyMinutes || 0 }} 分钟
                  </el-tag>
                  <span v-if="post.studyContent" class="study-content">{{ post.studyContent }}</span>
                </div>
              </div>

              <div class="post-actions">
                <div class="action-item" @click="handleLike(post)">
                  <el-icon><Heart /></el-icon>
                  <span>{{ post.likeCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleComment(post)">
                  <el-icon><ChatDotRound /></el-icon>
                  <span>{{ post.commentCount || 0 }}</span>
                </div>
                <div class="action-item" @click="handleShare(post)">
                  <el-icon><Share /></el-icon>
                  <span>{{ post.shareCount || 0 }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="hasMoreMy" class="load-more">
            <el-button text @click="loadMoreMyPosts">
              加载更多
            </el-button>
          </div>
        </el-card>
      </el-tab-pane>
    </el-tabs>

    <el-dialog v-model="showCommentDialog" :title="`评论 (${selectedPost?.commentCount || 0})`" width="500px">
      <div v-if="selectedPost" class="comment-section">
        <div class="post-preview">
          <div class="post-author">
            <el-avatar :size="32">
              <el-icon><User /></el-icon>
            </el-avatar>
            <span class="author-name">用户 {{ selectedPost.studentId }}</span>
          </div>
          <div class="post-content">{{ selectedPost.content }}</div>
        </div>

        <el-divider />

        <div class="comments-list">
          <div v-if="commentsLoading" class="loading-state">
            <el-icon class="is-loading" size="24"><Loading /></el-icon>
          </div>

          <div v-else-if="comments.length === 0" class="empty-state">
            <el-empty description="暂无评论，快来发表第一条评论吧！" :image-size="80" />
          </div>

          <div v-else class="comments">
            <div v-for="comment in comments" :key="comment.id" class="comment-item">
              <div class="comment-header">
                <el-avatar :size="24">
                  <el-icon><User /></el-icon>
                </el-avatar>
                <span class="comment-author">用户 {{ comment.studentId }}</span>
                <span class="comment-time">{{ comment.createTime }}</span>
              </div>
              <div class="comment-content">{{ comment.content }}</div>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="comment-input">
          <el-input
            v-model="newComment"
            placeholder="发表你的评论..."
            maxlength="200"
            show-word-limit
            @keyup.enter="submitComment"
          >
            <template #append>
              <el-button type="primary" @click="submitComment" :loading="commenting">
                发送
              </el-button>
            </template>
          </el-input>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Loading, User, ChatDotRound, Share, Heart, MoreFilled } from '@element-plus/icons-vue';
import { 
  getPublicPosts, 
  getFollowingPosts, 
  getMyPosts, 
  createPost,
  toggleLike,
  sharePost as sharePostApi,
  deletePost as deletePostApi,
  getPostWithComments
} from '@/api/studyPost';
import { useUserStore } from '@/store/user';

const userStore = useUserStore();

const activeTab = ref('public');
const newPost = ref({
  content: '',
  visibility: 'PUBLIC'
});
const postFormRef = ref(null);
const posting = ref(false);

const publicPosts = ref([]);
const followingPosts = ref([]);
const myPosts = ref([]);

const publicPostsLoading = ref(false);
const followingPostsLoading = ref(false);
const myPostsLoading = ref(false);

const publicPage = ref(1);
const followingPage = ref(1);
const myPage = ref(1);
const pageSize = 10;

const hasMorePublic = ref(true);
const hasMoreFollowing = ref(true);
const hasMoreMy = ref(true);

const showCommentDialog = ref(false);
const selectedPost = ref(null);
const comments = ref([]);
const commentsLoading = ref(false);
const newComment = ref('');
const commenting = ref(false);

const getContentTypeLabel = (type) => {
  const labels = {
    'TEXT': '动态',
    'RICH': '富文本',
    'CHECKIN': '打卡',
    'SHARE': '分享'
  };
  return labels[type] || '动态';
};

const fetchPublicPosts = async (page = 1, append = false) => {
  publicPostsLoading.value = true;
  try {
    const data = await getPublicPosts(page, pageSize);
    if (append) {
      publicPosts.value = [...publicPosts.value, ...(data || [])];
    } else {
      publicPosts.value = data || [];
    }
    hasMorePublic.value = (data || []).length === pageSize;
    publicPage.value = page;
  } catch (e) {
    console.error('获取公开动态失败', e);
    ElMessage.error('获取动态失败');
  } finally {
    publicPostsLoading.value = false;
  }
};

const fetchFollowingPosts = async (page = 1, append = false) => {
  if (!userStore.userId) return;
  followingPostsLoading.value = true;
  try {
    const data = await getFollowingPosts(userStore.userId, page, pageSize);
    if (append) {
      followingPosts.value = [...followingPosts.value, ...(data || [])];
    } else {
      followingPosts.value = data || [];
    }
    hasMoreFollowing.value = (data || []).length === pageSize;
    followingPage.value = page;
  } catch (e) {
    console.error('获取关注动态失败', e);
    ElMessage.error('获取动态失败');
  } finally {
    followingPostsLoading.value = false;
  }
};

const fetchMyPosts = async (page = 1, append = false) => {
  if (!userStore.userId) return;
  myPostsLoading.value = true;
  try {
    const data = await getMyPosts(userStore.userId, page, pageSize);
    if (append) {
      myPosts.value = [...myPosts.value, ...(data || [])];
    } else {
      myPosts.value = data || [];
    }
    hasMoreMy.value = (data || []).length === pageSize;
    myPage.value = page;
  } catch (e) {
    console.error('获取我的动态失败', e);
    ElMessage.error('获取动态失败');
  } finally {
    myPostsLoading.value = false;
  }
};

const loadMorePublicPosts = () => {
  fetchPublicPosts(publicPage.value + 1, true);
};

const loadMoreFollowingPosts = () => {
  fetchFollowingPosts(followingPage.value + 1, true);
};

const loadMoreMyPosts = () => {
  fetchMyPosts(myPage.value + 1, true);
};

const submitPost = async () => {
  if (!newPost.value.content.trim()) {
    ElMessage.warning('请输入动态内容');
    return;
  }
  
  posting.value = true;
  try {
    const postData = {
      content: newPost.value.content,
      visibility: newPost.value.visibility,
      contentType: 'TEXT'
    };
    
    await createPost(postData, userStore.userId);
    ElMessage.success('动态发布成功');
    
    newPost.value.content = '';
    newPost.value.visibility = 'PUBLIC';
    
    if (activeTab.value === 'public' || activeTab.value === 'my') {
      fetchPublicPosts(1);
      fetchMyPosts(1);
    }
  } catch (e) {
    console.error('发布动态失败', e);
    ElMessage.error(e.message || '发布失败');
  } finally {
    posting.value = false;
  }
};

const handleLike = async (post) => {
  try {
    await toggleLike(post.id, userStore.userId);
    ElMessage.success('操作成功');
    
    if (activeTab.value === 'public') {
      fetchPublicPosts(publicPage.value);
    } else if (activeTab.value === 'following') {
      fetchFollowingPosts(followingPage.value);
    } else if (activeTab.value === 'my') {
      fetchMyPosts(myPage.value);
    }
  } catch (e) {
    console.error('点赞失败', e);
    ElMessage.error(e.message || '操作失败');
  }
};

const handleComment = async (post) => {
  selectedPost.value = post;
  showCommentDialog.value = true;
  
  commentsLoading.value = true;
  try {
    const data = await getPostWithComments(post.id, userStore.userId, 1, 20);
    comments.value = data.comments || [];
  } catch (e) {
    console.error('获取评论失败', e);
    ElMessage.error('获取评论失败');
  } finally {
    commentsLoading.value = false;
  }
};

const handleShare = async (post) => {
  try {
    await ElMessageBox.prompt('输入分享内容（可选）', '分享动态', {
      confirmButtonText: '分享',
      cancelButtonText: '取消',
      inputPlaceholder: '说说你的想法...',
      inputType: 'textarea'
    }).then(async ({ value }) => {
      await sharePostApi(post.id, userStore.userId, value);
      ElMessage.success('分享成功');
    });
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '分享失败');
    }
  }
};

const handleDelete = async (post) => {
  try {
    await ElMessageBox.confirm(
      '确定要删除这条动态吗？',
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    );
    
    await deletePostApi(post.id, userStore.userId);
    ElMessage.success('删除成功');
    fetchMyPosts(1);
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error(e.message || '删除失败');
    }
  }
};

const submitComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容');
    return;
  }
  
  commenting.value = true;
  try {
    ElMessage.success('评论发布成功');
    newComment.value = '';
    
    if (selectedPost.value) {
      const data = await getPostWithComments(selectedPost.value.id, userStore.userId, 1, 20);
      comments.value = data.comments || [];
    }
  } catch (e) {
    console.error('发布评论失败', e);
    ElMessage.error(e.message || '发布失败');
  } finally {
    commenting.value = false;
  }
};

watch(activeTab, (newTab) => {
  if (newTab === 'public' && publicPosts.value.length === 0) {
    fetchPublicPosts(1);
  } else if (newTab === 'following' && followingPosts.value.length === 0) {
    fetchFollowingPosts(1);
  } else if (newTab === 'my' && myPosts.value.length === 0) {
    fetchMyPosts(1);
  }
});

onMounted(() => {
  fetchPublicPosts(1);
});
</script>

<style scoped>
.study-posts-page {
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

.create-post-card {
  margin-bottom: 20px;
  border-radius: 12px;
}

.post-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 0;
}

.post-options {
  display: flex;
  align-items: center;
}

.posts-tabs {
  margin-top: 20px;
}

.posts-card {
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

.posts-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.post-item {
  background: #fff;
  border-radius: 12px;
  padding: 20px;
  border: 1px solid #e4e7ed;
  transition: all 0.3s ease;
}

.post-item:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.post-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12px;
}

.post-author {
  display: flex;
  align-items: center;
  gap: 12px;
}

.author-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.author-name {
  font-weight: 600;
  color: #303133;
}

.post-time {
  font-size: 12px;
  color: #909399;
}

.more-icon {
  cursor: pointer;
  color: #909399;
  font-size: 18px;
}

.post-content {
  margin-bottom: 16px;
}

.content-type {
  margin-right: 8px;
  margin-bottom: 8px;
}

.post-content p {
  margin: 0;
  color: #303133;
  line-height: 1.6;
  white-space: pre-wrap;
}

.checkin-info {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 12px;
  padding: 12px;
  background: #f0f9eb;
  border-radius: 8px;
}

.study-content {
  color: #67c23a;
  font-size: 14px;
}

.post-actions {
  display: flex;
  justify-content: flex-start;
  gap: 24px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #909399;
  cursor: pointer;
  transition: color 0.3s ease;
}

.action-item:hover {
  color: #409eff;
}

.load-more {
  text-align: center;
  padding: 16px;
}

.comment-section {
  padding: 10px 0;
}

.post-preview {
  padding: 16px;
  background: #f5f7fa;
  border-radius: 8px;
}

.post-preview .post-author {
  margin-bottom: 12px;
}

.post-preview .post-content {
  margin-bottom: 0;
  color: #606266;
}

.comments-list {
  max-height: 300px;
  overflow-y: auto;
}

.comments {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.comment-item {
  padding: 12px;
  background: #f9fafc;
  border-radius: 8px;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
}

.comment-author {
  font-weight: 500;
  color: #303133;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  color: #606266;
  line-height: 1.5;
}

.comment-input {
  margin-top: 16px;
}

@media (max-width: 768px) {
  .post-actions {
    flex-direction: column;
    gap: 12px;
  }

  .post-options {
    margin-bottom: 12px;
  }

  .post-actions {
    justify-content: space-around;
  }
}
</style>
