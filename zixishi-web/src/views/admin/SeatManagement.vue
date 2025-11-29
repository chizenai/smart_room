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
      <el-button type="primary" @click="handleAddSeat">
        <el-icon><Plus /></el-icon> 新增座位
      </el-button>
      <el-button type="primary" @click="handleBatchAddSeat">
        <el-icon><Plus /></el-icon> 批量新增座位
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
        <el-option label="可用" value="1" />
        <el-option label="不可用" value="0" />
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
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="seatNo" label="座位号" width="100" />
      <el-table-column prop="rowNo" label="行号" width="80" />
      <el-table-column prop="colNo" label="列号" width="80" />
      <el-table-column prop="hasSocket" label="带插座" width="100">
        <template #default="scope">
          <el-switch
            v-model="scope.row.hasSocket"
            active-value="1"
            inactive-value="0"
            @change="handleSocketChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="isWindow" label="靠窗" width="100">
        <template #default="scope">
          <el-switch
            v-model="scope.row.isWindow"
            active-value="1"
            inactive-value="0"
            @change="handleWindowChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="areaLabel" label="区域" width="100" />
      <el-table-column prop="status" label="状态" width="100">
        <template #default="scope">
          <el-switch
            v-model="scope.row.status"
            active-value="1"
            inactive-value="0"
            @change="handleStatusChange(scope.row)"
          />
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditSeat(scope.row)">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button type="danger" size="small" @click="handleDeleteSeat(scope.row.id)">
            <el-icon><Delete /></el-icon> 删除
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
          <el-input-number v-model="form.rowNo" :min="1" :max="50" placeholder="请输入行号" />
        </el-form-item>
        <el-form-item label="列号" prop="colNo">
          <el-input-number v-model="form.colNo" :min="1" :max="50" placeholder="请输入列号" />
        </el-form-item>
        <el-form-item label="带插座" prop="hasSocket">
          <el-switch v-model="form.hasSocket" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="靠窗" prop="isWindow">
          <el-switch v-model="form.isWindow" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="区域" prop="areaLabel">
          <el-input v-model="form.areaLabel" placeholder="请输入区域标签" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input
            v-model="form.remark"
            type="textarea"
            placeholder="请输入备注"
            :rows="3"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
    
    <!-- 批量新增座位对话框 -->
    <el-dialog
      v-model="batchDialogVisible"
      title="批量新增座位"
      width="500px"
      @close="handleBatchDialogClose"
    >
      <el-form :model="batchForm" label-width="100px" :rules="batchRules" ref="batchFormRef">
        <el-form-item label="起始座位号" prop="startSeatNo">
          <el-input v-model="batchForm.startSeatNo" placeholder="请输入起始座位号" />
        </el-form-item>
        <el-form-item label="结束座位号" prop="endSeatNo">
          <el-input v-model="batchForm.endSeatNo" placeholder="请输入结束座位号" />
        </el-form-item>
        <el-form-item label="起始行号" prop="startRowNo">
          <el-input-number v-model="batchForm.startRowNo" :min="1" :max="50" placeholder="请输入起始行号" />
        </el-form-item>
        <el-form-item label="起始列号" prop="startColNo">
          <el-input-number v-model="batchForm.startColNo" :min="1" :max="50" placeholder="请输入起始列号" />
        </el-form-item>
        <el-form-item label="带插座" prop="hasSocket">
          <el-switch v-model="batchForm.hasSocket" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="靠窗" prop="isWindow">
          <el-switch v-model="batchForm.isWindow" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="区域" prop="areaLabel">
          <el-input v-model="batchForm.areaLabel" placeholder="请输入区域标签" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="batchDialogVisible = false">取消</el-button>
          <el-button type="primary" @click="handleBatchSubmit">确定</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue';
import { getRoomList } from '@/api/room';
import { getSeatListByRoomId, addSeat, updateSeat, deleteSeat, batchAddSeat, batchDeleteSeat } from '@/api/seat';

// 表格数据
const roomList = ref([]);
const seatList = ref([]);
const loading = ref(false);
const selectedRoomId = ref('');
const searchKey = ref('');
const selectedStatus = ref('');

// 分页参数
const currentPage = ref(1);
const pageSize = ref(10);

// 选中的行
const selectedRows = ref([]);

// 对话框
const dialogVisible = ref(false);
const dialogTitle = ref('新增座位');
const formRef = ref();
const form = ref({
  id: null,
  roomId: '',
  seatNo: '',
  rowNo: 1,
  colNo: 1,
  hasSocket: 0,
  isWindow: 0,
  areaLabel: '',
  status: 1,
  remark: ''
});

// 批量新增对话框
const batchDialogVisible = ref(false);
const batchFormRef = ref();
const batchForm = ref({
  startSeatNo: '',
  endSeatNo: '',
  startRowNo: 1,
  startColNo: 1,
  hasSocket: 0,
  isWindow: 0,
  areaLabel: ''
});

// 表单验证规则
const rules = {
  seatNo: [{ required: true, message: '请输入座位号', trigger: 'blur' }],
  rowNo: [{ required: true, message: '请输入行号', trigger: 'blur' }],
  colNo: [{ required: true, message: '请输入列号', trigger: 'blur' }]
};

// 批量表单验证规则
const batchRules = {
  startSeatNo: [{ required: true, message: '请输入起始座位号', trigger: 'blur' }],
  endSeatNo: [{ required: true, message: '请输入结束座位号', trigger: 'blur' }],
  startRowNo: [{ required: true, message: '请输入起始行号', trigger: 'blur' }],
  startColNo: [{ required: true, message: '请输入起始列号', trigger: 'blur' }]
};

// 计算属性：筛选后的座位列表
const filteredSeats = computed(() => {
  let filtered = [...seatList.value];
  
  // 按关键词搜索
  if (searchKey.value) {
    const key = searchKey.value.toLowerCase();
    filtered = filtered.filter(item => item.seatNo.toLowerCase().includes(key));
  }
  
  // 按状态筛选
  if (selectedStatus.value !== '') {
    filtered = filtered.filter(item => item.status === parseInt(selectedStatus.value));
  }
  
  return filtered;
});

// 计算属性：分页后的座位列表
const paginatedSeats = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredSeats.value.slice(start, end);
});

// 获取自习室列表
const fetchRoomList = async () => {
  try {
    const data = await getRoomList();
    roomList.value = data;
    // 默认选择第一个自习室
    if (data.length > 0) {
      selectedRoomId.value = data[0].id;
      fetchSeatList();
    }
  } catch (e) {
    ElMessage.error('获取自习室列表失败：' + (e.message || '未知错误'));
  }
};

// 获取座位列表
const fetchSeatList = async () => {
  if (!selectedRoomId.value) return;
  
  loading.value = true;
  try {
    const data = await getSeatListByRoomId(selectedRoomId.value);
    // 将状态字段转换为字符串类型，确保与el-switch组件的active-value/inactive-value匹配
    seatList.value = data.map(item => ({
      ...item,
      hasSocket: item.hasSocket.toString(),
      isWindow: item.isWindow.toString(),
      status: item.status.toString()
    }));
  } catch (e) {
    ElMessage.error('获取座位列表失败：' + (e.message || '未知错误'));
  } finally {
    loading.value = false;
  }
};

// 切换自习室
const handleRoomChange = () => {
  currentPage.value = 1;
  fetchSeatList();
};

// 搜索
const handleSearch = () => {
  currentPage.value = 1;
};

// 分页大小变化
const handleSizeChange = (size) => {
  pageSize.value = size;
  currentPage.value = 1;
};

// 当前页变化
const handleCurrentChange = (current) => {
  currentPage.value = current;
};

// 选择行变化
const handleSelectionChange = (selection) => {
  selectedRows.value = selection;
};

// 新增座位
const handleAddSeat = () => {
  dialogTitle.value = '新增座位';
  resetForm();
  form.value.roomId = selectedRoomId.value;
  dialogVisible.value = true;
};

// 编辑座位
const handleEditSeat = (row) => {
  dialogTitle.value = '编辑座位';
  form.value = { ...row };
  dialogVisible.value = true;
};

// 删除座位
const handleDeleteSeat = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该座位吗？删除后将无法恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await deleteSeat(id);
    ElMessage.success('删除成功');
    fetchSeatList();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败：' + (e.message || '未知错误'));
    }
  }
};

// 批量新增座位
const handleBatchAddSeat = () => {
  resetBatchForm();
  batchDialogVisible.value = true;
};

// 批量删除座位
const handleBatchDeleteSeat = async () => {
  try {
    await ElMessageBox.confirm('确定要删除选中的座位吗？删除后将无法恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    const ids = selectedRows.value.map(row => row.id);
    await batchDeleteSeat(ids);
    ElMessage.success('批量删除成功');
    fetchSeatList();
    selectedRows.value = [];
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('批量删除失败：' + (e.message || '未知错误'));
    }
  }
};

// 插座状态变化
const handleSocketChange = async (row) => {
  try {
    // 直接使用开关的新状态，v-model已经更新了row.hasSocket
    // 只传递必要的字段，确保类型匹配
    const updateData = {
      id: row.id,
      hasSocket: parseInt(row.hasSocket),
      isWindow: parseInt(row.isWindow),
      status: parseInt(row.status)
    };
    await updateSeat(updateData);
    ElMessage.success('状态更新成功');
    // 刷新列表数据，确保与后端保持一致
    fetchSeatList();
  } catch (e) {
    ElMessage.error('状态更新失败：' + (e.message || '未知错误'));
    // 刷新列表数据，恢复原状态
    fetchSeatList();
  }
};

// 靠窗状态变化
const handleWindowChange = async (row) => {
  try {
    // 直接使用开关的新状态，v-model已经更新了row.isWindow
    // 只传递必要的字段，确保类型匹配
    const updateData = {
      id: row.id,
      hasSocket: parseInt(row.hasSocket),
      isWindow: parseInt(row.isWindow),
      status: parseInt(row.status)
    };
    await updateSeat(updateData);
    ElMessage.success('状态更新成功');
    // 刷新列表数据，确保与后端保持一致
    fetchSeatList();
  } catch (e) {
    ElMessage.error('状态更新失败：' + (e.message || '未知错误'));
    // 刷新列表数据，恢复原状态
    fetchSeatList();
  }
};

// 状态变化
const handleStatusChange = async (row) => {
  try {
    // 直接使用开关的新状态，v-model已经更新了row.status
    // 只传递必要的字段，确保类型匹配
    const updateData = {
      id: row.id,
      hasSocket: parseInt(row.hasSocket),
      isWindow: parseInt(row.isWindow),
      status: parseInt(row.status)
    };
    await updateSeat(updateData);
    ElMessage.success('状态更新成功');
    // 刷新列表数据，确保与后端保持一致
    fetchSeatList();
  } catch (e) {
    ElMessage.error('状态更新失败：' + (e.message || '未知错误'));
    // 刷新列表数据，恢复原状态
    fetchSeatList();
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    
    if (form.value.id) {
      // 编辑
      await updateSeat(form.value);
      ElMessage.success('编辑成功');
    } else {
      // 新增
      await addSeat(form.value);
      ElMessage.success('新增成功');
    }
    
    dialogVisible.value = false;
    fetchSeatList();
  } catch (e) {
    if (e.name !== 'ValidationError') {
      ElMessage.error('操作失败：' + (e.message || '未知错误'));
    }
  }
};

// 批量提交表单
const handleBatchSubmit = async () => {
  if (!batchFormRef.value) return;
  
  try {
    await batchFormRef.value.validate();
    
    // 生成座位列表
    const seats = generateSeatList();
    if (seats.length === 0) {
      ElMessage.warning('请输入有效的座位范围');
      return;
    }
    
    await batchAddSeat(seats);
    ElMessage.success('批量新增成功');
    
    batchDialogVisible.value = false;
    fetchSeatList();
  } catch (e) {
    if (e.name !== 'ValidationError') {
      ElMessage.error('操作失败：' + (e.message || '未知错误'));
    }
  }
};

// 生成座位列表
const generateSeatList = () => {
  const seats = [];
  const startSeatNo = parseInt(batchForm.value.startSeatNo);
  const endSeatNo = parseInt(batchForm.value.endSeatNo);
  let rowNo = batchForm.value.startRowNo;
  let colNo = batchForm.value.startColNo;
  
  for (let i = startSeatNo; i <= endSeatNo; i++) {
    seats.push({
      roomId: selectedRoomId.value,
      seatNo: i.toString(),
      rowNo: rowNo,
      colNo: colNo,
      hasSocket: batchForm.value.hasSocket,
      isWindow: batchForm.value.isWindow,
      areaLabel: batchForm.value.areaLabel,
      status: 1
    });
    colNo++;
    // 每5个座位换一行
    if (colNo > batchForm.value.startColNo + 4) {
      colNo = batchForm.value.startColNo;
      rowNo++;
    }
  }
  
  return seats;
};

// 关闭对话框
const handleDialogClose = () => {
  resetForm();
  if (formRef.value) {
    formRef.value.resetFields();
  }
};

// 关闭批量对话框
const handleBatchDialogClose = () => {
  resetBatchForm();
  if (batchFormRef.value) {
    batchFormRef.value.resetFields();
  }
};

// 重置表单
const resetForm = () => {
  form.value = {
    id: null,
    roomId: selectedRoomId.value,
    seatNo: '',
    rowNo: 1,
    colNo: 1,
    hasSocket: 0,
    isWindow: 0,
    areaLabel: '',
    status: 1,
    remark: ''
  };
};

// 重置批量表单
const resetBatchForm = () => {
  batchForm.value = {
    startSeatNo: '',
    endSeatNo: '',
    startRowNo: 1,
    startColNo: 1,
    hasSocket: 0,
    isWindow: 0,
    areaLabel: ''
  };
};

// 页面加载时获取数据
onMounted(() => {
  fetchRoomList();
});
</script>

<style scoped>
.seat-management-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.operation-bar {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  align-items: center;
}

.room-select {
  width: 200px;
}

.search-filter {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.filter-select {
  width: 150px;
}

.seat-table {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>