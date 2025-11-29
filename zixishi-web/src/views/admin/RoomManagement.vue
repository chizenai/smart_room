<template>
  <div class="room-management-page">
    <h2 class="page-title">自习室管理</h2>
    
    <!-- 操作栏 -->
    <div class="operation-bar">
      <el-button type="primary" @click="handleAddRoom">
        <el-icon><Plus /></el-icon> 新增自习室
      </el-button>
    </div>
    
    <!-- 搜索过滤 -->
    <div class="search-filter">
      <el-input
        v-model="searchKey"
        placeholder="搜索自习室名称或编号"
        clearable
        class="search-input"
        @input="handleSearch"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
      
      <el-select
        v-model="selectedBuilding"
        placeholder="选择楼栋"
        clearable
        class="filter-select"
        @change="handleSearch"
      >
        <el-option
          v-for="building in buildingList"
          :key="building"
          :label="building"
          :value="building"
        />
      </el-select>
    </div>
    
    <!-- 自习室列表 -->
    <el-table
      v-loading="loading"
      :data="paginatedRooms"
      style="width: 100%"
      class="room-table"
      @selection-change="handleSelectionChange"
    >
      <el-table-column type="selection" width="55" />
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="name" label="自习室名称" />
      <el-table-column prop="building" label="楼栋" width="100" />
      <el-table-column prop="floor" label="楼层" width="80" />
      <el-table-column prop="roomNo" label="房间号" width="100" />
      <el-table-column prop="openTimeStart" label="开放开始时间" width="150" />
      <el-table-column prop="openTimeEnd" label="开放结束时间" width="150" />
      <el-table-column prop="totalSeatCount" label="总座位数" width="100" />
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
      <el-table-column prop="createTime" label="创建时间" width="180" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="scope">
          <el-button type="primary" size="small" @click="handleEditRoom(scope.row)">
            <el-icon><Edit /></el-icon> 编辑
          </el-button>
          <el-button type="danger" size="small" @click="handleDeleteRoom(scope.row.id)">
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
        :total="filteredRooms.length"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
      />
    </div>
    
    <!-- 新增/编辑自习室对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form :model="form" label-width="100px" :rules="rules" ref="formRef">
        <el-form-item label="自习室名称" prop="name">
          <el-input v-model="form.name" placeholder="请输入自习室名称" />
        </el-form-item>
        <el-form-item label="楼栋" prop="building">
          <el-input v-model="form.building" placeholder="请输入楼栋名称" />
        </el-form-item>
        <el-form-item label="楼层" prop="floor">
          <el-input-number v-model="form.floor" :min="1" :max="20" placeholder="请输入楼层" />
        </el-form-item>
        <el-form-item label="房间号" prop="roomNo">
          <el-input v-model="form.roomNo" placeholder="请输入房间号" />
        </el-form-item>
        <el-form-item label="开放开始时间" prop="openTimeStart">
          <el-time-picker
            v-model="form.openTimeStart"
            placeholder="选择开放开始时间"
            format="HH:mm"
            value-format="HH:mm"
          />
        </el-form-item>
        <el-form-item label="开放结束时间" prop="openTimeEnd">
          <el-time-picker
            v-model="form.openTimeEnd"
            placeholder="选择开放结束时间"
            format="HH:mm"
            value-format="HH:mm"
          />
        </el-form-item>
        <el-form-item label="总座位数" prop="totalSeatCount">
          <el-input-number v-model="form.totalSeatCount" :min="1" :max="500" placeholder="请输入总座位数" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-switch v-model="form.status" active-value="1" inactive-value="0" />
        </el-form-item>
        <el-form-item label="描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            placeholder="请输入自习室描述"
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
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Plus, Search, Edit, Delete } from '@element-plus/icons-vue';
import { getRoomList, addRoom, updateRoom, deleteRoom } from '@/api/room';

// 表格数据
const roomList = ref([]);
const loading = ref(false);
const searchKey = ref('');
const selectedBuilding = ref('');
const buildingList = ref(['图书馆', '教学楼A', '教学楼B', '实验楼']);

// 分页参数
const currentPage = ref(1);
const pageSize = ref(10);

// 选中的行
const selectedRows = ref([]);

// 对话框
const dialogVisible = ref(false);
const dialogTitle = ref('新增自习室');
const formRef = ref();
const form = ref({
  id: null,
  name: '',
  building: '',
  floor: 1,
  roomNo: '',
  openTimeStart: '',
  openTimeEnd: '',
  totalSeatCount: 0,
  status: 1,
  description: ''
});

// 表单验证规则
const rules = {
  name: [{ required: true, message: '请输入自习室名称', trigger: 'blur' }],
  building: [{ required: true, message: '请输入楼栋名称', trigger: 'blur' }],
  floor: [{ required: true, message: '请输入楼层', trigger: 'blur' }],
  roomNo: [{ required: true, message: '请输入房间号', trigger: 'blur' }],
  openTimeStart: [{ required: true, message: '请选择开放开始时间', trigger: 'blur' }],
  openTimeEnd: [{ required: true, message: '请选择开放结束时间', trigger: 'blur' }],
  totalSeatCount: [{ required: true, message: '请输入总座位数', trigger: 'blur' }]
};

// 计算属性：筛选后的自习室列表
const filteredRooms = computed(() => {
  let filtered = [...roomList.value];
  
  // 按关键词搜索
  if (searchKey.value) {
    const key = searchKey.value.toLowerCase();
    filtered = filtered.filter(item => 
      item.name.toLowerCase().includes(key) || 
      item.roomNo.toLowerCase().includes(key)
    );
  }
  
  // 按楼栋筛选
  if (selectedBuilding.value) {
    filtered = filtered.filter(item => item.building === selectedBuilding.value);
  }
  
  return filtered;
});

// 计算属性：分页后的自习室列表
const paginatedRooms = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  const end = start + pageSize.value;
  return filteredRooms.value.slice(start, end);
});

// 获取自习室列表
const fetchRoomList = async () => {
  loading.value = true;
  try {
    const data = await getRoomList();
    // 将status字段转换为字符串类型，确保与el-switch组件的active-value/inactive-value匹配
    roomList.value = data.map(item => ({
      ...item,
      status: item.status.toString()
    }));
  } catch (e) {
    ElMessage.error('获取自习室列表失败：' + (e.message || '未知错误'));
  } finally {
    loading.value = false;
  }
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

// 新增自习室
const handleAddRoom = () => {
  dialogTitle.value = '新增自习室';
  resetForm();
  dialogVisible.value = true;
};

// 编辑自习室
const handleEditRoom = (row) => {
  dialogTitle.value = '编辑自习室';
  form.value = { ...row };
  dialogVisible.value = true;
};

// 删除自习室
const handleDeleteRoom = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除该自习室吗？删除后将无法恢复。', '警告', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    });
    
    await deleteRoom(id);
    ElMessage.success('删除成功');
    fetchRoomList();
  } catch (e) {
    if (e !== 'cancel') {
      ElMessage.error('删除失败：' + (e.message || '未知错误'));
    }
  }
};

// 状态变化
const handleStatusChange = async (row) => {
  try {
    // 直接使用开关的新状态，v-model已经更新了row.status
    // 只传递必要的字段，确保类型匹配
    const updateData = {
      id: row.id,
      status: parseInt(row.status)
    };
    
    await updateRoom(updateData);
    ElMessage.success('状态更新成功');
    
    // 刷新列表数据，确保与后端保持一致
    fetchRoomList();
  } catch (e) {
    ElMessage.error('状态更新失败：' + (e.message || '未知错误'));
    // 刷新列表数据，恢复原状态
    fetchRoomList();
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;
  
  try {
    await formRef.value.validate();
    
    if (form.value.id) {
      // 编辑
      await updateRoom(form.value);
      ElMessage.success('编辑成功');
    } else {
      // 新增
      await addRoom(form.value);
      ElMessage.success('新增成功');
    }
    
    dialogVisible.value = false;
    fetchRoomList();
  } catch (e) {
    if (e.name !== 'ValidationError') {
      ElMessage.error('操作失败：' + (e.message || '未知错误'));
    }
  }
};

// 关闭对话框
const handleDialogClose = () => {
  resetForm();
  if (formRef.value) {
    formRef.value.resetFields();
  }
};

// 重置表单
const resetForm = () => {
  form.value = {
    id: null,
    name: '',
    building: '',
    floor: 1,
    roomNo: '',
    openTimeStart: '',
    openTimeEnd: '',
    totalSeatCount: 0,
    status: 1,
    description: ''
  };
};

// 页面加载时获取数据
onMounted(() => {
  fetchRoomList();
});
</script>

<style scoped>
.room-management-page {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.operation-bar {
  margin-bottom: 20px;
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

.room-table {
  margin-bottom: 20px;
}

.pagination-container {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}
</style>