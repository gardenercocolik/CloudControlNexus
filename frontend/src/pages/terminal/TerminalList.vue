<template>
  <div class="terminal-list">
    <el-card class="page-header">
      <div class="header-content">
        <h2>终端列表</h2>
        <div class="header-actions">
          <el-button type="success" @click="handleRefresh">
            <el-icon><Refresh /></el-icon>
            刷新
          </el-button>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            添加终端
          </el-button>
        </div>
      </div>
    </el-card>

    <el-card class="main-content">
      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-statistic title="总终端数" :value="stats.total">
            <template #prefix>
              <el-icon><Monitor /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="在线终端" :value="stats.online">
            <template #prefix>
              <el-icon style="color: #67c23a"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="离线终端" :value="stats.offline">
            <template #prefix>
              <el-icon style="color: #909399"><CircleClose /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="终端组数" :value="stats.groups">
            <template #prefix>
              <el-icon><FolderOpened /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>

      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索设备名称或账号"
          clearable
          style="width: 300px"
          @clear="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
        <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 150px; margin-left: 10px" @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option label="在线" value="ONLINE" />
          <el-option label="离线" value="OFFLINE" />
        </el-select>
        <el-select v-model="filterGroup" placeholder="终端组筛选" clearable style="width: 200px; margin-left: 10px" @change="handleSearch">
          <el-option label="全部" value="" />
          <el-option v-for="group in groupList" :key="group.id" :label="group.name" :value="group.id" />
        </el-select>
        <el-button type="primary" style="margin-left: 10px" @click="showOnlineOnly = !showOnlineOnly">
          {{ showOnlineOnly ? '显示全部' : '仅显示在线' }}
        </el-button>
      </div>

      <!-- 终端列表 -->
      <el-table
        :data="displayedTerminals"
        style="width: 100%; margin-top: 20px"
        v-loading="loading"
        stripe
      >
        <el-table-column prop="serialNo" label="序列号" width="100" />
        <el-table-column prop="deviceName" label="设备名称" min-width="150" />
        <el-table-column prop="accountName" label="账号" min-width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              <el-icon style="margin-right: 4px">
                <component :is="getStatusIcon(row.status)" />
              </el-icon>
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="ledDescription" label="描述" min-width="150" show-overflow-tooltip />
        <el-table-column label="设备参数" width="200">
          <template #default="{ row }">
            <div v-if="row.brightness !== null || row.volume !== null">
              <span v-if="row.brightness !== null">亮度: {{ row.brightness }}</span>
              <span v-if="row.volume !== null" style="margin-left: 10px">音量: {{ row.volume }}</span>
            </div>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column label="GPS" width="150">
          <template #default="{ row }">
            <span v-if="row.lat && row.lng">{{ row.lat }}, {{ row.lng }}</span>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="lastHeartbeat" label="最后心跳" width="180">
          <template #default="{ row }">
            <span v-if="row.lastHeartbeat">{{ formatDate(row.lastHeartbeat) }}</span>
            <span v-else style="color: #909399">从未连接</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="240" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="warning" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="info" size="small" @click="handleHeartbeat(row)">心跳</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <el-pagination
        v-model:current-page="currentPage"
        v-model:page-size="pageSize"
        :page-sizes="[10, 20, 50, 100]"
        :total="total"
        layout="total, sizes, prev, pager, next, jumper"
        @size-change="handleSizeChange"
        @current-change="handleCurrentChange"
        style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="120px"
      >
        <el-form-item label="设备名称" prop="deviceName">
          <el-input v-model="formData.deviceName" placeholder="请输入设备名称" />
        </el-form-item>
        <el-form-item label="账号名称" prop="accountName">
          <el-input v-model="formData.accountName" placeholder="请输入账号名称" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input v-model="formData.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-form-item label="设备描述">
          <el-input v-model="formData.ledDescription" type="textarea" :rows="3" placeholder="请输入设备描述" />
        </el-form-item>
        <el-form-item label="亮度">
          <el-slider v-model="formData.brightness" :min="0" :max="255" show-input />
        </el-form-item>
        <el-form-item label="音量">
          <el-slider v-model="formData.volume" :min="0" :max="15" show-input />
        </el-form-item>
        <el-form-item label="GPS坐标">
          <el-row :gutter="10">
            <el-col :span="12">
              <el-input v-model.number="formData.lat" placeholder="纬度" />
            </el-col>
            <el-col :span="12">
              <el-input v-model.number="formData.lng" placeholder="经度" />
            </el-col>
          </el-row>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Plus, Refresh, Search, Monitor, CircleCheck, CircleClose, FolderOpened } from '@element-plus/icons-vue';
import { terminalApiService } from '@/api/terminal';
import type { Terminal, TerminalGroup } from '@/types';

const router = useRouter();

// 数据定义
const loading = ref(false);
const submitLoading = ref(false);
const terminalList = ref<Terminal[]>([]);
const groupList = ref<TerminalGroup[]>([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const searchKeyword = ref('');
const filterStatus = ref('');
const filterGroup = ref('');
const showOnlineOnly = ref(false);

// 统计数据
const stats = reactive({
  total: 0,
  online: 0,
  offline: 0,
  groups: 0,
});

// 对话框
const dialogVisible = ref(false);
const dialogTitle = computed(() => (isEdit.value ? '编辑终端' : '添加终端'));
const isEdit = ref(false);
const formRef = ref<FormInstance>();

// 表单数据
const formData = reactive({
  serialNo: 0,
  deviceName: '',
  accountName: '',
  password: '',
  ledDescription: '',
  brightness: 50,
  volume: 8,
  lat: null as number | null,
  lng: null as number | null,
});

// 表单验证规则
const formRules: FormRules = {
  deviceName: [{ required: true, message: '请输入设备名称', trigger: 'blur' }],
  accountName: [{ required: true, message: '请输入账号名称', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少6个字符', trigger: 'blur' },
  ],
};

// 计算显示的终端列表
const displayedTerminals = computed(() => {
  let list = terminalList.value;
  if (showOnlineOnly.value) {
    list = list.filter(t => t.status === 'ONLINE');
  }
  return list;
});

// 生命周期
onMounted(() => {
  fetchTerminalList();
  fetchGroupList();
  fetchStats();
});

// 获取终端列表
const fetchTerminalList = async () => {
  loading.value = true;
  try {
    const response = await terminalApiService.getTerminalsByPage({
      page: currentPage.value - 1,
      size: pageSize.value,
      sort: 'createdAt',
      direction: 'desc',
    });

    terminalList.value = response.content || [];
    total.value = response.totalElements || 0;
  } catch (error: any) {
    ElMessage.error(error.message || '获取终端列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取终端组列表
const fetchGroupList = async () => {
  try {
    groupList.value = await terminalApiService.getAllGroups();
    stats.groups = groupList.value.length;
  } catch (error: any) {
    console.error('获取终端组失败:', error);
  }
};

// 获取统计数据
const fetchStats = async () => {
  try {
    const allTerminals = await terminalApiService.getAllTerminals();
    stats.total = allTerminals.length;
    stats.online = allTerminals.filter(t => t.status === 'ONLINE').length;
    stats.offline = allTerminals.filter(t => t.status === 'OFFLINE').length;
  } catch (error: any) {
    console.error('获取统计数据失败:', error);
  }
};

// 搜索
const handleSearch = () => {
  currentPage.value = 1;
  fetchTerminalList();
};

// 刷新
const handleRefresh = () => {
  fetchTerminalList();
  fetchStats();
  ElMessage.success('刷新成功');
};

// 分页改变
const handleSizeChange = () => {
  fetchTerminalList();
};

const handleCurrentChange = () => {
  fetchTerminalList();
};

// 添加终端
const handleAdd = () => {
  isEdit.value = false;
  resetFormData();
  dialogVisible.value = true;
};

// 查看终端
const handleView = (row: Terminal) => {
  router.push(`/terminal/${row.serialNo}`);
};

// 编辑终端
const handleEdit = (row: Terminal) => {
  isEdit.value = true;
  formData.serialNo = row.serialNo || 0;
  formData.deviceName = row.deviceName || '';
  formData.accountName = row.accountName || '';
  formData.ledDescription = row.ledDescription || '';
  formData.brightness = row.brightness || 50;
  formData.volume = row.volume || 8;
  formData.lat = row.lat || null;
  formData.lng = row.lng || null;
  dialogVisible.value = true;
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        if (isEdit.value) {
          // 编辑终端
          await terminalApiService.updateTerminal(formData.serialNo, {
            ledDescription: formData.ledDescription,
            brightness: formData.brightness,
            volume: formData.volume,
            lat: formData.lat || undefined,
            lng: formData.lng || undefined,
          });
          ElMessage.success('终端更新成功');
        } else {
          // 添加终端
          await terminalApiService.createTerminal({
            deviceName: formData.deviceName,
            accountName: formData.accountName,
            password: formData.password,
            ledDescription: formData.ledDescription,
          });
          ElMessage.success('终端添加成功');
        }
        dialogVisible.value = false;
        fetchTerminalList();
        fetchStats();
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败');
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

// 删除终端
const handleDelete = async (row: Terminal) => {
  ElMessageBox.confirm('确定要删除该终端吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await terminalApiService.deleteTerminal(row.serialNo!);
        ElMessage.success('删除成功');
        fetchTerminalList();
        fetchStats();
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {});
};

// 更新心跳
const handleHeartbeat = async (row: Terminal) => {
  try {
    await terminalApiService.updateHeartbeat(row.serialNo!);
    ElMessage.success('心跳更新成功');
    fetchTerminalList();
  } catch (error: any) {
    ElMessage.error(error.message || '心跳更新失败');
  }
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields();
  resetFormData();
};

// 重置表单数据
const resetFormData = () => {
  formData.serialNo = 0;
  formData.deviceName = '';
  formData.accountName = '';
  formData.password = '';
  formData.ledDescription = '';
  formData.brightness = 50;
  formData.volume = 8;
  formData.lat = null;
  formData.lng = null;
};

// 辅助函数
const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    ONLINE: 'success',
    OFFLINE: 'info',
    ERROR: 'danger',
    MAINTENANCE: 'warning',
  };
  return types[status] || 'info';
};

const getStatusIcon = (status: string) => {
  const icons: Record<string, any> = {
    ONLINE: 'CircleCheck',
    OFFLINE: 'CircleClose',
  };
  return icons[status] || 'QuestionFilled';
};

const formatDate = (date: string) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.terminal-list {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    .header-content {
      display: flex;
      justify-content: space-between;
      align-items: center;

      h2 {
        margin: 0;
        font-size: 24px;
        font-weight: 600;
      }

      .header-actions {
        display: flex;
        gap: 10px;
      }
    }
  }

  .main-content {
    .search-bar {
      display: flex;
      align-items: center;
      margin-top: 20px;
    }
  }
}
</style>
