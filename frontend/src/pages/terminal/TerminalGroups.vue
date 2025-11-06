<template>
  <div class="terminal-groups">
    <el-card class="page-header">
      <div class="header-content">
        <h2>终端组管理</h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加终端组
        </el-button>
      </div>
    </el-card>

    <el-card class="main-content">
      <!-- 终端组列表 -->
      <el-table
        :data="groupList"
        style="width: 100%"
        v-loading="loading"
        stripe
        row-key="id"
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="组名" min-width="200" />
        <el-table-column prop="description" label="描述" min-width="300" show-overflow-tooltip />
        <el-table-column label="排序" width="100">
          <template #default="{ row }">
            {{ row.sortOrder || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.enabled ? 'success' : 'info'">
              {{ row.enabled ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看终端</el-button>
            <el-button type="warning" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 添加/编辑对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="组名" prop="name">
          <el-input v-model="formData.name" placeholder="请输入组名" />
        </el-form-item>
        <el-form-item label="描述">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="请输入描述"
          />
        </el-form-item>
        <el-form-item label="排序">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.enabled" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
          确定
        </el-button>
      </template>
    </el-dialog>

    <!-- 查看终端对话框 -->
    <el-dialog
      v-model="viewDialogVisible"
      :title="`${currentGroup?.name} - 终端列表`"
      width="800px"
    >
      <el-table
        :data="groupTerminals"
        style="width: 100%"
        v-loading="viewLoading"
      >
        <el-table-column prop="serialNo" label="序列号" width="100" />
        <el-table-column prop="deviceName" label="设备名称" min-width="150" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="lastHeartbeat" label="最后心跳" width="180">
          <template #default="{ row }">
            {{ formatDate(row.lastHeartbeat) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="goToTerminalDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Plus } from '@element-plus/icons-vue';
import { terminalApiService } from '@/api/terminal';
import type { TerminalGroup, Terminal } from '@/types';

const router = useRouter();

// 数据定义
const loading = ref(false);
const submitLoading = ref(false);
const viewLoading = ref(false);
const groupList = ref<TerminalGroup[]>([]);
const groupTerminals = ref<Terminal[]>([]);
const currentGroup = ref<TerminalGroup | null>(null);

// 对话框
const dialogVisible = ref(false);
const viewDialogVisible = ref(false);
const dialogTitle = computed(() => (isEdit.value ? '编辑终端组' : '添加终端组'));
const isEdit = ref(false);
const formRef = ref<FormInstance>();

// 表单数据
const formData = reactive({
  id: 0,
  name: '',
  description: '',
  sortOrder: 0,
  enabled: true,
});

// 表单验证规则
const formRules: FormRules = {
  name: [
    { required: true, message: '请输入组名', trigger: 'blur' },
    { min: 2, max: 50, message: '组名长度在2-50个字符', trigger: 'blur' },
  ],
};

// 生命周期
onMounted(() => {
  fetchGroupList();
});

// 获取终端组列表
const fetchGroupList = async () => {
  loading.value = true;
  try {
    groupList.value = await terminalApiService.getAllGroups();
  } catch (error: any) {
    ElMessage.error(error.message || '获取终端组列表失败');
  } finally {
    loading.value = false;
  }
};

// 添加终端组
const handleAdd = () => {
  isEdit.value = false;
  resetFormData();
  dialogVisible.value = true;
};

// 编辑终端组
const handleEdit = (row: TerminalGroup) => {
  isEdit.value = true;
  formData.id = row.id || 0;
  formData.name = row.name;
  formData.description = row.description || '';
  formData.sortOrder = row.sortOrder || 0;
  formData.enabled = row.enabled !== false;
  dialogVisible.value = true;
};

// 查看终端组下的终端
const handleView = async (row: TerminalGroup) => {
  currentGroup.value = row;
  viewDialogVisible.value = true;
  viewLoading.value = true;
  try {
    groupTerminals.value = await terminalApiService.getTerminalsByGroupId(row.id!);
  } catch (error: any) {
    ElMessage.error(error.message || '获取终端列表失败');
  } finally {
    viewLoading.value = false;
  }
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
        if (isEdit.value) {
          // 编辑终端组
          await terminalApiService.updateGroup(formData.id, {
            name: formData.name,
            description: formData.description,
            sortOrder: formData.sortOrder,
            enabled: formData.enabled,
          } as any);
          ElMessage.success('终端组更新成功');
        } else {
          // 添加终端组
          await terminalApiService.createGroup({
            name: formData.name,
            description: formData.description,
            sortOrder: formData.sortOrder,
          });
          ElMessage.success('终端组添加成功');
        }
        dialogVisible.value = false;
        fetchGroupList();
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败');
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

// 删除终端组
const handleDelete = async (row: TerminalGroup) => {
  ElMessageBox.confirm('确定要删除该终端组吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await terminalApiService.deleteGroup(row.id!);
        ElMessage.success('删除成功');
        fetchGroupList();
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {});
};

// 跳转到终端详情
const goToTerminalDetail = (terminal: Terminal) => {
  viewDialogVisible.value = false;
  router.push(`/terminal/${terminal.serialNo}`);
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields();
  resetFormData();
};

// 重置表单数据
const resetFormData = () => {
  formData.id = 0;
  formData.name = '';
  formData.description = '';
  formData.sortOrder = 0;
  formData.enabled = true;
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

const formatDate = (date: string | undefined) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.terminal-groups {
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
    }
  }
}
</style>
