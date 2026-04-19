<template>
  <div class="login-page">
    <div class="login-card">
      <h1 class="title">校园自习室智能预约与座位推荐系统</h1>
      <p class="subtitle">请选择登录身份</p>

      <el-radio-group v-model="form.userType" class="user-type">
        <el-radio-button label="student">学生登录</el-radio-button>
        <el-radio-button label="admin">管理员登录</el-radio-button>
      </el-radio-group>

      <el-form :model="form" class="login-form" @keyup.enter.native="handleSubmit">
        <el-form-item :label="form.userType === 'student' ? '学号' : '用户名'">
          <el-input v-model="form.account" autocomplete="off" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" show-password autocomplete="off" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" :loading="loading" style="width: 100%" @click="handleSubmit">
            登录
          </el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { studentLogin, adminLogin } from '@/api/auth';
import { getCurrentAdminInfo } from '@/api/admin';
import { useUserStore } from '@/store/user';

const router = useRouter();
const userStore = useUserStore();

const form = reactive({
  userType: 'student',
  account: '',
  password: '',
});

const loading = ref(false);

const handleSubmit = async () => {
  if (!form.account || !form.password) {
    ElMessage.error('请输入账号和密码');
    return;
  }
  loading.value = true;
  try {
    let result;
    if (form.userType === 'student') {
      result = await studentLogin({
        studentNo: form.account,
        password: form.password,
      });
      userStore.setUserInfo(result.userInfo);
      userStore.setToken(result.token);
      ElMessage.success('登录成功');
      router.push('/student');
    } else {
      result = await adminLogin({
        username: form.account,
        password: form.password,
      });
      userStore.setUserInfo(result.userInfo);
      userStore.setToken(result.token);
      
      try {
        const permissionData = await getCurrentAdminInfo();
        userStore.setPermissionData(permissionData);
      } catch (error) {
        console.error('获取权限信息失败:', error);
      }
      
      ElMessage.success('登录成功');
      router.push('/admin');
    }
  } catch (e) {
    ElMessage.error(e.message || '登录失败');
  } finally {
    loading.value = false;
  }
};
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
}

.login-card {
  width: 420px;
  padding: 32px 40px 24px;
  background: #fff;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  border-radius: 12px;
}

.title {
  margin: 0;
  text-align: center;
  font-size: 20px;
}

.subtitle {
  text-align: center;
  margin: 8px 0 24px;
  color: #666;
}

.user-type {
  display: flex;
  justify-content: center;
  margin-bottom: 16px;
}

.login-form {
  margin-top: 8px;
}
</style>
