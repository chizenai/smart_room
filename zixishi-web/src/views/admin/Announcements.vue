<template>
  <div class="announcements-page">
    <h2 class="page-title">公告管理</h2>
    
    <div class="operation-bar">
      <el-button type="primary" @click="handleAdd">
        <el-icon><Plus /></el-icon> 发布公告
      </el-button>
      <el-button type="primary" @click="exportAnnouncements" :disabled="announcements.length === 0">
        <el-icon><Download /></el-icon> 导出数据
      </el-button>
    </div>
    
    <el-table :data="announcements" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="title" label="标题" min-width="200" />
      <el-table-column label="类型" width="100">
        <template #default="scope">
          <el-tag :type="getTypeTag(scope.row.type)" size="small">
            {{ getTypeText(scope.row.type) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="80">
        <template #default="scope">
          <el-tag :type="scope.row.isActive ? 'success' : 'info'" size="small">
            {{ scope.row.isActive ? '有效' : '无效' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="发布时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEdit(scope.row)">编辑</el-button>
          <el-button type="warning" size="small" @click="handleNotify(scope.row)">群发</el-button>
          <el-button type="danger" size="small" @click="handleDelete(scope.row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        @current-change="fetchAnnouncements"
      />
    </div>
    
    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="标题" required>
          <el-input v-model="form.title" placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.content" type="textarea" :rows="5" placeholder="请输入公告内容" />
        </el-form-item>
        <el-form-item label="类型">
          <el-radio-group v-model="form.type">
            <el-radio :value="0">普通公告</el-radio>
            <el-radio :value="1">紧急公告</el-radio>
            <el-radio :value="2">自习室公告</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item v-if="form.type === 2" label="关联自习室">
          <el-select v-model="form.roomId" placeholder="选择自习室">
            <el-option v-for="room in roomList" :key="room.id" :label="room.name" :value="room.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="有效期">
          <el-date-picker
            v-model="form.dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 群发通知对话框 -->
    <el-dialog v-model="notifyDialogVisible" title="群发通知" width="500px">
      <p>将向该自习室所有预约学生发送通知</p>
      <el-form :model="notifyForm" label-width="100px">
        <el-form-item label="选择自习室">
          <el-select v-model="notifyForm.roomId" placeholder="选择自习室">
            <el-option v-for="room in roomList" :key="room.id" :label="room.name" :value="room.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="notifyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSendNotify" :loading="notifySending">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Download } from '@element-plus/icons-vue';
import * as XLSX from 'xlsx';
import { getAnnouncementPage, createAnnouncement, updateAnnouncement, deleteAnnouncement, notifyRoomStudents } from '@/api/announcement';
import { getRoomList } from '@/api/room';

const announcements = ref([]);
const roomList = ref([]);
const loading = ref(false);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);

const dialogVisible = ref(false);
const dialogTitle = ref('发布公告');
const form = ref({ title: '', content: '', type: 0, roomId: null, dateRange: null });

const notifyDialogVisible = ref(false);
const notifyForm = ref({ roomId: null });
const notifySending = ref(false);
const currentAnnouncement = ref(null);

const getTypeTag = (type) => ({ 0: '', 1: 'danger', 2: 'warning' }[type] || '');
const getTypeText = (type) => ({ 0: '普通', 1: '紧急', 2: '自习室' }[type] || '未知');

const fetchAnnouncements = async () => {
  loading.value = true;
  try {
    const data = await getAnnouncementPage({ pageNum: currentPage.value, pageSize: pageSize.value });
    announcements.value = data.records || [];
    total.value = data.total || 0;
  } catch (e) {
    ElMessage.error('获取公告列表失败');
  } finally {
    loading.value = false;
  }
};

const fetchRoomList = async () => {
  try {
    roomList.value = await getRoomList();
  } catch (e) {
    console.error('获取自习室列表失败', e);
  }
};

const handleAdd = () => {
  dialogTitle.value = '发布公告';
  form.value = { id: null, title: '', content: '', type: 0, roomId: null, dateRange: null };
  dialogVisible.value = true;
};

const handleEdit = (row) => {
  dialogTitle.value = '编辑公告';
  form.value = { ...row, dateRange: row.startTime && row.endTime ? [row.startTime, row.endTime] : null };
  dialogVisible.value = true;
};

const handleDelete = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该公告吗？', '警告', { type: 'warning' });
    await deleteAnnouncement(id);
    ElMessage.success('删除成功');
    fetchAnnouncements();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('删除失败');
  }
};

const handleSubmit = async () => {
  if (!form.value.title || !form.value.content) {
    ElMessage.warning('请填写标题和内容');
    return;
  }
  try {
    const data = {
      ...form.value,
      startTime: form.value.dateRange?.[0],
      endTime: form.value.dateRange?.[1]
    };
    if (form.value.id) {
      await updateAnnouncement(data);
      ElMessage.success('更新成功');
    } else {
      await createAnnouncement(data);
      ElMessage.success('发布成功');
    }
    dialogVisible.value = false;
    fetchAnnouncements();
  } catch (e) {
    ElMessage.error('操作失败');
  }
};

const handleNotify = (row) => {
  currentAnnouncement.value = row;
  notifyForm.value = { roomId: row.roomId };
  notifyDialogVisible.value = true;
};

const handleSendNotify = async () => {
  if (!notifyForm.value.roomId) {
    ElMessage.warning('请选择自习室');
    return;
  }
  notifySending.value = true;
  try {
    const count = await notifyRoomStudents(notifyForm.value.roomId, currentAnnouncement.value);
    ElMessage.success(`已向 ${count} 名学生发送通知`);
    notifyDialogVisible.value = false;
  } catch (e) {
    ElMessage.error('发送失败');
  } finally {
    notifySending.value = false;
  }
};

const exportAnnouncements = () => {
  if (announcements.value.length === 0) {
    ElMessage.warning('没有可导出的数据');
    return;
  }
  
  const data = announcements.value.map(item => ({
    'ID': item.id,
    '标题': item.title,
    '类型': getTypeText(item.type),
    '状态': item.isActive ? '有效' : '无效',
    '发布时间': item.createTime
  }));
  
  const ws = XLSX.utils.json_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '公告列表');
  
  const fileName = `公告管理_${new Date().toISOString().split('T')[0]}.xlsx`;
  XLSX.writeFile(wb, fileName);
};

onMounted(() => {
  fetchAnnouncements();
  fetchRoomList();
});
</script>

<style scoped>
.announcements-page { padding: 20px; }
.page-title { font-size: 24px; font-weight: 600; margin-bottom: 20px; }
.operation-bar { margin-bottom: 16px; }
.pagination-container { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
