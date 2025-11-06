<template>
  <div class="user-management">
    <el-card class="page-header">
      <div class="header-content">
        <h2>用户管理</h2>
        <el-button type="primary" @click="handleAdd">
          <el-icon><Plus /></el-icon>
          添加用户
        </el-button>
      </div>
    </el-card>

    <el-card class="main-content">
      <!-- 搜索栏 -->
      <div class="search-bar">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名或邮箱"
          clearable
          style="width: 300px"
          @clear="handleSearch"
        >
          <template #append>
            <el-button :icon="Search" @click="handleSearch" />
          </template>
        </el-input>
        <el-select v-model="filterRole" placeholder="角色筛选" clearable style="width: 150px; margin-left: 10px">
          <el-option label="全部" value="" />
          <el-option label="管理员" value="MANAGER" />
          <el-option label="编辑员" value="EDITOR" />
          <el-option label="操作员" value="OPERATOR" />
        </el-select>
        <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 150px; margin-left: 10px">
          <el-option label="全部" value="" />
          <el-option label="激活" value="ACTIVE" />
          <el-option label="禁用" value="BANNED" />
        </el-select>
      </div>

      <!-- 用户列表 -->
      <el-table
        :data="userList"
        style="width: 100%; margin-top: 20px"
        v-loading="loading"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" min-width="150" />
        <el-table-column prop="email" label="邮箱" min-width="200" />
        <el-table-column label="角色" width="120">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.role)">
              {{ getRoleLabel(row.role) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ getStatusLabel(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="created_at" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.created_at) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="warning" size="small" @click="handleResetPassword(row)">重置密码</el-button>
            <el-button
              :type="row.status === 'ACTIVE' ? 'danger' : 'success'"
              size="small"
              @click="handleToggleStatus(row)"
            >
              {{ row.status === 'ACTIVE' ? '禁用' : '启用' }}
            </el-button>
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
      width="500px"
      @close="handleDialogClose"
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
      >
        <el-form-item label="用户名" prop="username">
          <el-input v-model="formData.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="邮箱" prop="email">
          <el-input v-model="formData.email" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item label="密码" prop="password" v-if="!isEdit">
          <el-input
            v-model="formData.password"
            type="password"
            placeholder="请输入密码"
            show-password
          />
        </el-form-item>
        <el-form-item label="角色" prop="role">
          <el-select v-model="formData.role" placeholder="请选择角色" style="width: 100%">
            <el-option label="管理员" value="MANAGER" />
            <el-option label="编辑员" value="EDITOR" />
            <el-option label="操作员" value="OPERATOR" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态" prop="status" v-if="isEdit">
          <el-select v-model="formData.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="激活" value="ACTIVE" />
            <el-option label="禁用" value="BANNED" />
          </el-select>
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
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus';
import { Plus, Search } from '@element-plus/icons-vue';
import { authApiService } from '@/api/auth';
import type { User } from '@/types';

// 数据定义
const loading = ref(false);
const submitLoading = ref(false);
const userList = ref<User[]>([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const searchKeyword = ref('');
const filterRole = ref('');
const filterStatus = ref('');

// 对话框
const dialogVisible = ref(false);
const dialogTitle = computed(() => (isEdit.value ? '编辑用户' : '添加用户'));
const isEdit = ref(false);
const formRef = ref<FormInstance>();

// 表单数据
const formData = reactive({
  id: 0,
  username: '',
  email: '',
  password: '',
  role: '',
  status: 'ACTIVE',
});

// 表单验证规则
const formRules: FormRules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在3-20个字符', trigger: 'blur' },
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 8, max: 20, message: '密码长度在8-20个字符', trigger: 'blur' },
  ],
  role: [{ required: true, message: '请选择角色', trigger: 'change' }],
};

// 生命周期
onMounted(() => {
  fetchUserList();
});

// 获取用户列表
const fetchUserList = async () => {
  loading.value = true;
  try {
    const response = await authApiService.getAllUsers({
      page: currentPage.value - 1,
      size: pageSize.value,
    });
    
    userList.value = response.content || response;
    total.value = response.totalElements || userList.value.length;
  } catch (error: any) {
    ElMessage.error(error.message || '获取用户列表失败');
  } finally {
    loading.value = false;
  }
};

// 搜索
const handleSearch = () => {
  currentPage.value = 1;
  fetchUserList();
};

// 分页改变
const handleSizeChange = () => {
  fetchUserList();
};

const handleCurrentChange = () => {
  fetchUserList();
};

// 添加用户
const handleAdd = () => {
  isEdit.value = false;
  resetFormData();
  dialogVisible.value = true;
};

// 编辑用户
const handleEdit = (row: User) => {
  isEdit.value = true;
  formData.id = row.id || 0;
  formData.username = row.username;
  formData.email = row.email;
  formData.role = row.role;
  formData.status = row.status;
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
          // 编辑用户
          await authApiService.updateUser(formData.id, {
            username: formData.username,
            email: formData.email,
            role: formData.role as any,
            status: formData.status as any,
          });
          ElMessage.success('用户更新成功');
        } else {
          // 添加用户
          await authApiService.createUser({
            username: formData.username,
            email: formData.email,
            password: formData.password,
            role: formData.role as any,
          });
          ElMessage.success('用户添加成功');
        }
        dialogVisible.value = false;
        fetchUserList();
      } catch (error: any) {
        ElMessage.error(error.message || '操作失败');
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

// 删除用户
const handleDelete = async (row: User) => {
  ElMessageBox.confirm('确定要删除该用户吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await authApiService.deleteUser(row.id!);
        ElMessage.success('删除成功');
        fetchUserList();
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {
      // 取消删除
    });
};

// 重置密码
const handleResetPassword = async (row: User) => {
  ElMessageBox.prompt('请输入新密码', '重置密码', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPattern: /^.{8,20}$/,
    inputErrorMessage: '密码长度在8-20个字符',
  })
    .then(async ({ value }) => {
      try {
        await authApiService.resetPassword(row.id!, value);
        ElMessage.success('密码重置成功');
      } catch (error: any) {
        ElMessage.error(error.message || '密码重置失败');
      }
    })
    .catch(() => {
      // 取消操作
    });
};

// 切换用户状态
const handleToggleStatus = async (row: User) => {
  const action = row.status === 'ACTIVE' ? '禁用' : '启用';
  ElMessageBox.confirm(`确定要${action}该用户吗？`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await authApiService.toggleUserStatus(row.id!);
        ElMessage.success(`${action}成功`);
        fetchUserList();
      } catch (error: any) {
        ElMessage.error(error.message || `${action}失败`);
      }
    })
    .catch(() => {
      // 取消操作
    });
};

// 关闭对话框
const handleDialogClose = () => {
  formRef.value?.resetFields();
  resetFormData();
};

// 重置表单数据
const resetFormData = () => {
  formData.id = 0;
  formData.username = '';
  formData.email = '';
  formData.password = '';
  formData.role = '';
  formData.status = 'ACTIVE';
};

// 辅助函数
const getRoleType = (role: string) => {
  const types: Record<string, any> = {
    MANAGER: 'danger',
    EDITOR: 'warning',
    OPERATOR: 'info',
  };
  return types[role] || '';
};

const getRoleLabel = (role: string) => {
  const labels: Record<string, string> = {
    MANAGER: '管理员',
    EDITOR: '编辑员',
    OPERATOR: '操作员',
  };
  return labels[role] || role;
};

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    ACTIVE: 'success',
    BANNED: 'danger',
  };
  return types[status] || 'info';
};

const getStatusLabel = (status: string) => {
  const labels: Record<string, string> = {
    ACTIVE: '激活',
    BANNED: '禁用',
  };
  return labels[status] || status;
};

const formatDate = (date: string | undefined) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.user-management {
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

  .main-content {
    .search-bar {
      display: flex;
      align-items: center;
    }
  }
}
</style>
