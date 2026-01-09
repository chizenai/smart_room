<template>
  <div class="seat-management-page">
    <h2 class="page-title">座位管理</h2>
    
    <!-- 操作栏 -->
    <div class="operation-bar">
      <el-select
        v-model="selectedRoomId"
        placeholder="选择自习室"
        class="room-select"
        @change="handleRoomChange"
      >
        <el-option
          v-for="room in roomList"
          :key="room.id"
          :label="room.name"
          :value="room.id"
        />
      </el-select>
      
      <el-date-picker
        v-model="selectedDate"
        type="date"
        placeholder="选择日期"
        format="YYYY-MM-DD"
        value-format="YYYY-MM-DD"
        style="width: 150px"
        @change="fetchSeatList"
      />
      
      <el-button type="primary" @click="handleAddSeat">
        <el-icon><Plus /></el-icon> 新增座位
      </el-button>
      <el-button type="primary" @click="handleBatchAddSeat">
        <el-icon><Plus /></el-icon> 批量新增
      </el-button>
      <el-button type="danger" @click="handleBatchDeleteSeat" :disabled="selectedRows.length === 0">
        <el-icon><Delete /></el-icon> 批量删除
      </el-button>
    </div>
    
    <!-- 搜索过滤 -->
    <div class="search-filter">
      <el-input
        v-model="searchKey"
        placeholder="搜索座位号"
        clearable
        class="search-input"
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <el-select
        v-model="selectedStatus"
        placeholder="筛选状态"
        clearable
        class="filter-select"
        @change="handleSearch"
      >
        <el-option label="全部" value="" />
        <el-option label="可用" value="0" />
        <el-option label="已预约" value="1" />
        <el-option label="使用中" value="2" />
        <el-option label="维护中" value="3" />
        <el-option label="不可用" value="4" />
      </el-select>
    </div>
    
    <!-- 座位列表 -->
    <el-table
      v-loading="loading"
      :data="paginatedSeats"
      style="width: 100%"
      class="seat-table"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="50" />
      <el-table-column prop="seatNo" label="座位号" width="90" />
      <el-table-column prop="rowNo" label="行" width="60" />
      <el-table-column prop="colNo" label="列" width="60" />
      <el-table-column label="属性" width="100">
        <template #default="scope">
          <el-tag v-if="scope.row.hasSocket == 1" type="success" size="small" style="margin-right: 4px">插座</el-tag>
          <el-tag v-if="scope.row.isWindow == 1" type="info" size="small">靠窗</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" width="100">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)" size="small">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="预约信息" min-width="200">
        <template #default="scope">
          <div v-if="scope.row.reservedByStudentId" class="reservation-info">
            <div><strong>学生ID:</strong> {{ scope.row.reservedByStudentId }}</div>
            <div><strong>时段:</strong> {{ scope.row.reservationStartTime }} - {{ scope.row.reservationEndTime }}</div>
          </div>
          <span v-else class="no-reservation">暂无预约</span>
        </template>
      </el-table-column>
      <el-table-column label="设置状态" width="130">
        <template #default="scope">
          <el-select
            v-model="scope.row.baseStatus"
            size="small"
            @change="handleStatusChange(scope.row)"
            style="width: 100px"
            :disabled="scope.row.reservedByStudentId && scope.row.baseStatus === 0"
          >
            <el-option label="可用" :value="0" />
            <el-option label="维护中" :value="3" />
            <el-option label="不可用" :value="4" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="scope">
          <el-button 
            v-if="scope.row.reservedByStudentId" 
            type="warning" 
            size="small" 
            @click="handleNotifyStudent(scope.row)"
          >
            通知学生
          </el-button>
          <el-button type="primary" size="small" @click="handleEditSeat(scope.row)">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="handleDeleteSeat(scope.row.id)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 分页 -->
    <div class="pagination-container">
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        layout="total, sizes, prev, pager, next, jumper"
        :total="filteredSeats.length"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑座位对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="座位号" prop="seatNo">
          <el-input v-model="form.seatNo" placeholder="请输入座位号" />
        </el-form-item>
        <el-form-item label="行号" prop="rowNo">
          <el-input-number v-model="form.rowNo" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="列号" prop="colNo">
          <el-input-number v-model="form.colNo" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="带插座">
          <el-switch v-model="form.hasSocket" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="靠窗">
          <el-switch v-model="form.isWindow" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="区域">
          <el-input v-model="form.areaLabel" placeholder="如 A区、B区" />
        </el-form-item>
        <el-form-item label="座位状态">
          <el-radio-group v-model="form.status">
            <el-radio :value="0">可用</el-radio>
            <el-radio :value="3">维护中</el-radio>
            <el-radio :value="4">不可用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" placeholder="备注信息" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 批量新增座位对话框 -->
    <el-dialog v-model="batchDialogVisible" title="批量新增座位" width="500px">
      <el-form :model="batchForm" label-width="100px" ref="batchFormRef">
        <el-form-item label="起始座位号" prop="startSeatNo">
          <el-input v-model="batchForm.startSeatNo" placeholder="如：1" />
        </el-form-item>
        <el-form-item label="结束座位号" prop="endSeatNo">
          <el-input v-model="batchForm.endSeatNo" placeholder="如：50" />
        </el-form-item>
        <el-form-item label="起始行号">
          <el-input-number v-model="batchForm.startRowNo" :min="1" :max="50" />
        </el-form-item>
        <el-form-item label="每行座位数">
          <el-input-number v-model="batchForm.colCount" :min="1" :max="20" />
        </el-form-item>
        <el-form-item label="带插座">
          <el-switch v-model="batchForm.hasSocket" :active-value="1" :inactive-value="0" />
        </el-form-item>
        <el-form-item label="靠窗">
          <el-switch v-model="batchForm.isWindow" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="batchDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleBatchSubmit">确定</el-button>
      </template>
    </el-dialog>
    
    <!-- 通知学生对话框 -->
    <el-dialog v-model="notifyDialogVisible" title="通知学生" width="520px">
      <div class="notify-info">
        <p><strong>座位号：</strong>{{ notifySeatInfo.seatNo }}</p>
        <p><strong>学生ID：</strong>{{ notifySeatInfo.studentId }}</p>
        <p><strong>预约时段：</strong>{{ notifySeatInfo.startTime }} - {{ notifySeatInfo.endTime }}</p>
      </div>
      <el-form :model="notifyForm" label-width="100px">
        <el-form-item label="通知标题">
          <el-input v-model="notifyForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input 
            v-model="notifyForm.content" 
            type="textarea" 
            :rows="4" 
            placeholder="请输入通知内容"
          />
        </el-form-item>
        <el-form-item label="快捷模板">
          <el-button size="small" @click="useTemplate('maintenance')">座位维护</el-button>
          <el-button size="small" @click="useTemplate('unavailable')">座位不可用</el-button>
          <el-button size="small" @click="useTemplate('change')">请更换座位</el-button>
        </el-form-item>
        <el-divider />
        <el-form-item label="取消预约">
          <el-switch v-model="notifyForm.cancelReservation" />
          <span style="margin-left: 8px; color: #909399; font-size: 12px;">
            通知后自动取消该学生的预约
          </span>
        </el-form-item>
        <el-form-item v-if="notifyForm.cancelReservation" label="座位状态">
          <el-radio-group v-model="notifyForm.newStatus">
            <el-radio :value="3">维护中</el-radio>
            <el-radio :value="4">不可用</el-radio>
            <el-radio :value="0">保持可用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="notifyDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSendNotification" :loading="notifySending">
          {{ notifyForm.cancelReservation ? '发送通知并取消预约' : '仅发送通知' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Delete, Search } from '@element-plus/icons-vue';
import { getRoomList } from '@/api/room';
import { getSeatListByRoomId, addSeat, updateSeat, deleteSeat, batchAddSeat, batchDeleteSeat, updateSeatStatus } from '@/api/seat';
import { sendNotification } from '@/api/notification';
import { cancelReservation } from '@/api/reservation';

// 数据
const roomList = ref([]);
const seatList = ref([]);
const loading = ref(false);
const selectedRoomId = ref('');
const selectedDate = ref(new Date().toISOString().split('T')[0]);
const searchKey = ref('');
const selectedStatus = ref('');
const selectedRows = ref([]);

// 分页
const currentPage = ref(1);
const pageSize = ref(10);

// 对话框
const dialogVisible = ref(false);
const dialogTitle = ref('新增座位');
const formRef = ref();
const form = ref({
  id: null, roomId: '', seatNo: '', rowNo: 1, colNo: 1,
  hasSocket: 0, isWindow: 0, areaLabel: '', status: 0, remark: ''
});

// 批量新增
const batchDialogVisible = ref(false);
const batchFormRef = ref();
const batchForm = ref({
  startSeatNo: '', endSeatNo: '', startRowNo: 1, colCount: 5, hasSocket: 0, isWindow: 0
});

// 通知对话框
const notifyDialogVisible = ref(false);
const notifySeatInfo = ref({});
const notifyForm = ref({ title: '', content: '' });
const notifySending = ref(false);

const rules = {
  seatNo: [{ required: true, message: '请输入座位号', trigger: 'blur' }]
};

// 计算属性
const filteredSeats = computed(() => {
  let filtered = [...seatList.value];
  if (searchKey.value) {
    filtered = filtered.filter(item => item.seatNo?.toLowerCase().includes(searchKey.value.toLowerCase()));
  }
  if (selectedStatus.value !== '') {
    filtered = filtered.filter(item => item.status === parseInt(selectedStatus.value));
  }
  return filtered;
});

const paginatedSeats = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredSeats.value.slice(start, start + pageSize.value);
});

// 状态相关
const getStatusType = (status) => {
  return { 0: 'success', 1: 'info', 2: 'danger', 3: 'warning', 4: '' }[status] || 'info';
};

const getStatusText = (status) => {
  return { 0: '可用', 1: '已预约', 2: '使用中', 3: '维护中', 4: '不可用' }[status] || '未知';
};

// 获取数据
const fetchRoomList = async () => {
  try {
    const data = await getRoomList();
    roomList.value = data;
    if (data.length > 0) {
      selectedRoomId.value = data[0].id;
      fetchSeatList();
    }
  } catch (e) {
    ElMessage.error('获取自习室列表失败');
  }
};

const fetchSeatList = async () => {
  if (!selectedRoomId.value) return;
  loading.value = true;
  try {
    const data = await getSeatListByRoomId(selectedRoomId.value, selectedDate.value);
    // 为每个座位添加 baseStatus 用于管理员设置
    seatList.value = data.map(seat => ({
      ...seat,
      baseStatus: (seat.status === 3 || seat.status === 4) ? seat.status : 0
    }));
  } catch (e) {
    ElMessage.error('获取座位列表失败');
  } finally {
    loading.value = false;
  }
};

// 事件处理
const handleRoomChange = () => { currentPage.value = 1; fetchSeatList(); };
const handleSearch = () => { currentPage.value = 1; };
const handleSizeChange = () => { currentPage.value = 1; };
const handleCurrentChange = () => {};
const handleSelectionChange = (selection) => { selectedRows.value = selection; };

const handleAddSeat = () => {
  dialogTitle.value = '新增座位';
  form.value = { id: null, roomId: selectedRoomId.value, seatNo: '', rowNo: 1, colNo: 1, hasSocket: 0, isWindow: 0, areaLabel: '', status: 0, remark: '' };
  dialogVisible.value = true;
};

const handleEditSeat = (row) => {
  dialogTitle.value = '编辑座位';
  form.value = { ...row, status: row.baseStatus };
  dialogVisible.value = true;
};

const handleDeleteSeat = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该座位吗？', '警告', { type: 'warning' });
    await deleteSeat(id);
    ElMessage.success('删除成功');
    fetchSeatList();
  } catch (e) { if (e !== 'cancel') ElMessage.error('删除失败'); }
};

const handleBatchAddSeat = () => {
  batchForm.value = { startSeatNo: '', endSeatNo: '', startRowNo: 1, colCount: 5, hasSocket: 0, isWindow: 0 };
  batchDialogVisible.value = true;
};

const handleBatchDeleteSeat = async () => {
  try {
    await ElMessageBox.confirm('确定要删除选中的座位吗？', '警告', { type: 'warning' });
    await batchDeleteSeat(selectedRows.value.map(row => row.id));
    ElMessage.success('批量删除成功');
    fetchSeatList();
    selectedRows.value = [];
  } catch (e) { if (e !== 'cancel') ElMessage.error('批量删除失败'); }
};

const handleStatusChange = async (row) => {
  try {
    // 如果座位有预约且要设置为维护中或不可用，提示管理员
    if (row.reservedByStudentId && (row.baseStatus === 3 || row.baseStatus === 4)) {
      await ElMessageBox.confirm(
        '该座位当前有学生预约，设置为维护中/不可用后建议通知学生更换座位。是否继续？',
        '提示',
        { type: 'warning' }
      );
    }
    await updateSeatStatus(row.id, row.baseStatus);
    ElMessage.success('状态更新成功');
    fetchSeatList();
  } catch (e) {
    if (e !== 'cancel') ElMessage.error('状态更新失败');
    fetchSeatList();
  }
};

const handleSubmit = async () => {
  try {
    await formRef.value?.validate();
    if (form.value.id) {
      await updateSeat(form.value);
      ElMessage.success('编辑成功');
    } else {
      await addSeat(form.value);
      ElMessage.success('新增成功');
    }
    dialogVisible.value = false;
    fetchSeatList();
  } catch (e) { if (e.message) ElMessage.error('操作失败：' + e.message); }
};

const handleBatchSubmit = async () => {
  const seats = [];
  const start = parseInt(batchForm.value.startSeatNo);
  const end = parseInt(batchForm.value.endSeatNo);
  let rowNo = batchForm.value.startRowNo, colNo = 1;
  
  for (let i = start; i <= end; i++) {
    seats.push({
      roomId: selectedRoomId.value, seatNo: i.toString(), rowNo, colNo,
      hasSocket: batchForm.value.hasSocket, isWindow: batchForm.value.isWindow, status: 0
    });
    colNo++;
    if (colNo > batchForm.value.colCount) { colNo = 1; rowNo++; }
  }
  
  if (seats.length === 0) { ElMessage.warning('请输入有效的座位范围'); return; }
  
  try {
    await batchAddSeat(seats);
    ElMessage.success(`批量新增 ${seats.length} 个座位成功`);
    batchDialogVisible.value = false;
    fetchSeatList();
  } catch (e) { ElMessage.error('批量新增失败'); }
};

const handleDialogClose = () => { formRef.value?.resetFields(); };

// 通知学生
const handleNotifyStudent = (row) => {
  notifySeatInfo.value = {
    seatId: row.id,
    seatNo: row.seatNo,
    studentId: row.reservedByStudentId,
    reservationId: row.reservationId,
    startTime: row.reservationStartTime,
    endTime: row.reservationEndTime
  };
  notifyForm.value = { title: '', content: '', cancelReservation: true, newStatus: 3 };
  notifyDialogVisible.value = true;
};

const useTemplate = (type) => {
  const seatNo = notifySeatInfo.value.seatNo;
  const templates = {
    maintenance: {
      title: '座位维护通知',
      content: `您预约的座位 ${seatNo} 因临时维护需要暂时关闭，请您尽快更换其他座位。给您带来的不便，敬请谅解。`
    },
    unavailable: {
      title: '座位不可用通知',
      content: `您预约的座位 ${seatNo} 因故障暂时不可用，请您取消当前预约并选择其他座位。给您带来的不便，敬请谅解。`
    },
    change: {
      title: '请更换座位',
      content: `您预约的座位 ${seatNo} 需要临时调整，请您尽快更换其他座位。如有疑问，请联系管理员。`
    }
  };
  notifyForm.value = templates[type];
};

const handleSendNotification = async () => {
  if (!notifyForm.value.title || !notifyForm.value.content) {
    ElMessage.warning('请填写通知标题和内容');
    return;
  }
  
  notifySending.value = true;
  try {
    // 1. 发送通知
    await sendNotification({
      studentId: notifySeatInfo.value.studentId,
      title: notifyForm.value.title,
      content: notifyForm.value.content,
      type: 1, // 座位通知
      relatedId: notifySeatInfo.value.seatId
    });
    
    // 2. 如果选择了取消预约，则取消预约并更新座位状态
    if (notifyForm.value.cancelReservation && notifySeatInfo.value.reservationId) {
      // 取消预约
      await cancelReservation(notifySeatInfo.value.reservationId);
      // 更新座位状态
      await updateSeatStatus(notifySeatInfo.value.seatId, notifyForm.value.newStatus);
    }
    
    ElMessage.success('通知发送成功' + (notifyForm.value.cancelReservation ? '，预约已取消' : ''));
    notifyDialogVisible.value = false;
    fetchSeatList();
  } catch (e) {
    ElMessage.error('操作失败：' + (e.message || '未知错误'));
  } finally {
    notifySending.value = false;
  }
};

onMounted(() => { fetchRoomList(); });
</script>

<style scoped>
.seat-management-page { padding: 20px; }
.page-title { font-size: 24px; font-weight: bold; margin-bottom: 20px; color: #333; }
.operation-bar { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; align-items: center; }
.room-select { width: 180px; }
.search-filter { display: flex; gap: 12px; margin-bottom: 16px; flex-wrap: wrap; }
.search-input { width: 200px; }
.filter-select { width: 120px; }
.seat-table { margin-bottom: 16px; }
.pagination-container { display: flex; justify-content: flex-end; }
.reservation-info { font-size: 12px; line-height: 1.6; color: #606266; }
.no-reservation { color: #909399; font-size: 12px; }
.notify-info { background: #f5f7fa; padding: 12px; border-radius: 4px; margin-bottom: 16px; }
.notify-info p { margin: 4px 0; font-size: 14px; }
</style>
