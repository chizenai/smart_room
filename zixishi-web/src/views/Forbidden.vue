<template>
  <div class="forbidden-container">
    <div class="forbidden-content">
      <h1 class="error-code">403</h1>
      <h2 class="error-title">无权限访问</h2>
      <p class="error-message">抱歉，您没有权限访问此页面或执行此操作。</p>
      <p class="error-suggestion">请联系管理员获取相应权限。</p>
      <div class="action-buttons">
        <el-button type="primary" @click="goBack">返回上一页</el-button>
        <el-button @click="goHome">返回首页</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';

const router = useRouter();

const goBack = () => {
  router.back();
};

const goHome = () => {
  const userStore = JSON.parse(localStorage.getItem('userInfo') || '{}');
  if (userStore.userType === 'ADMIN') {
    router.push('/admin');
  } else if (userStore.userType === 'STUDENT') {
    router.push('/student');
  } else {
    router.push('/login');
  }
};
</script>

<style scoped>
.forbidden-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
}

.forbidden-content {
  text-align: center;
  padding: 60px 40px;
  background-color: white;
  border-radius: 12px;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.1);
  max-width: 500px;
}

.error-code {
  font-size: 120px;
  font-weight: bold;
  color: #409eff;
  margin: 0;
  line-height: 1;
}

.error-title {
  font-size: 28px;
  color: #303133;
  margin: 20px 0 16px;
}

.error-message {
  font-size: 16px;
  color: #606266;
  margin: 0 0 8px;
}

.error-suggestion {
  font-size: 14px;
  color: #909399;
  margin: 0 0 32px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 16px;
}
</style>
