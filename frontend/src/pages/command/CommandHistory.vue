<template>
  <div class="command-history">
    <el-card class="page-header">
      <div class="header-content">
        <h2>指令历史</h2>
        <el-button type="primary" @click="handleRefresh">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </el-card>

    <el-card class="main-content">
      <!-- 统计卡片 -->
      <el-row :gutter="20" style="margin-bottom: 20px">
        <el-col :span="6">
          <el-statistic title="总指令数" :value="stats.total" />
        </el-col>
        <el-col :span="6">
          <el-statistic title="待处理" :value="stats.pending">
            <template #prefix>
              <el-icon style="color: #909399"><Clock /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="已完成" :value="stats.completed">
            <template #prefix>
              <el-icon style="color: #67c23a"><CircleCheck /></el-icon>
            </template>
          </el-statistic>
        </el-col>
        <el-col :span="6">
          <el-statistic title="失败" :value="stats.failed">
            <template #prefix>
              <el-icon style="color: #f56c6c"><CircleClose /></el-icon>
            </template>
          </el-statistic>
        </el-col>
      </el-row>

      <!-- 搜索和筛选 -->
      <div class="search-bar">
        <el-select
          v-model="filterTerminalId"
          placeholder="终端筛选"
          clearable
          style="width: 200px"
          @change="handleSearch"
        >
          <el-option label="全部终端" :value="null" />
          <el-option
            v-for="terminal in terminalList"
            :key="terminal.serialNo"
            :label="terminal.deviceName"
            :value="terminal.serialNo"
          />
        </el-select>
        <el-select
          v-model="filterStatus"
          placeholder="状态筛选"
          clearable
          style="width: 150px; margin-left: 10px"
          @change="handleSearch"
        >
          <el-option label="全部状态" value="" />
          <el-option label="待处理" value="PENDING" />
          <el-option label="已发送" value="SENT" />
          <el-option label="执行中" value="EXECUTING" />
          <el-option label="已完成" value="COMPLETED" />
          <el-option label="失败" value="FAILED" />
          <el-option label="超时" value="TIMEOUT" />
        </el-select>
        <el-date-picker
          v-model="dateRange"
          type="daterange"
          range-separator="至"
          start-placeholder="开始日期"
          end-placeholder="结束日期"
          style="margin-left: 10px"
          @change="handleSearch"
        />
      </div>

      <!-- 指令列表 -->
      <el-table
        :data="commandList"
        style="width: 100%; margin-top: 20px"
        v-loading="loading"
        stripe
      >
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="终端" min-width="150">
          <template #default="{ row }">
            {{ getTerminalName(row.terminalId) }}
          </template>
        </el-table-column>
        <el-table-column prop="cmdType" label="指令类型" width="150" />
        <el-table-column prop="cmdNum" label="指令编号" width="100" />
        <el-table-column prop="method" label="方法" width="80" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="requestUrl" label="请求URL" min-width="200" show-overflow-tooltip />
        <el-table-column prop="responseCode" label="响应码" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.responseCode" :type="getResponseCodeType(row.responseCode)">
              {{ row.responseCode }}
            </el-tag>
            <span v-else style="color: #909399">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="创建时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column prop="executedAt" label="执行时间" width="180">
          <template #default="{ row }">
            <span v-if="row.executedAt">{{ formatDate(row.executedAt) }}</span>
            <span v-else style="color: #909399">未执行</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button
              v-if="row.status === 'PENDING'"
              type="success"
              size="small"
              @click="handleExecute(row)"
            >
              执行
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
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { Refresh, Clock, CircleCheck, CircleClose } from '@element-plus/icons-vue';
import { commandApiService } from '@/api/command';
import { terminalApiService } from '@/api/terminal';
import type { Command, Terminal } from '@/types';

const router = useRouter();

// 数据定义
const loading = ref(false);
const commandList = ref<Command[]>([]);
const terminalList = ref<Terminal[]>([]);
const currentPage = ref(1);
const pageSize = ref(10);
const total = ref(0);
const filterTerminalId = ref<number | null>(null);
const filterStatus = ref('');
const dateRange = ref<[Date, Date] | null>(null);

// 统计数据
const stats = reactive({
  total: 0,
  pending: 0,
  completed: 0,
  failed: 0,
});

// 生命周期
onMounted(() => {
  fetchCommandList();
  fetchTerminalList();
  fetchStats();
});

// 获取指令列表
const fetchCommandList = async () => {
  loading.value = true;
  try {
    const response = await commandApiService.getCommandsByPage({
      page: currentPage.value - 1,
      size: pageSize.value,
      sort: 'createdAt',
      direction: 'desc',
    });

    commandList.value = response.content || [];
    total.value = response.totalElements || 0;
  } catch (error: any) {
    ElMessage.error(error.message || '获取指令列表失败');
  } finally {
    loading.value = false;
  }
};

// 获取终端列表
const fetchTerminalList = async () => {
  try {
    terminalList.value = await terminalApiService.getAllTerminals();
  } catch (error: any) {
    console.error('获取终端列表失败:', error);
  }
};

// 获取统计数据
const fetchStats = async () => {
  try {
    const allCommands = await commandApiService.getAllCommands();
    stats.total = allCommands.length;
    stats.pending = allCommands.filter(c => c.status === 'PENDING').length;
    stats.completed = allCommands.filter(c => c.status === 'COMPLETED').length;
    stats.failed = allCommands.filter(c => c.status === 'FAILED').length;
  } catch (error: any) {
    console.error('获取统计数据失败:', error);
  }
};

// 搜索
const handleSearch = () => {
  currentPage.value = 1;
  fetchCommandList();
};

// 刷新
const handleRefresh = () => {
  fetchCommandList();
  fetchStats();
  ElMessage.success('刷新成功');
};

// 分页改变
const handleSizeChange = () => {
  fetchCommandList();
};

const handleCurrentChange = () => {
  fetchCommandList();
};

// 查看详情
const handleView = (row: Command) => {
  router.push(`/command/${row.id}`);
};

// 执行指令
const handleExecute = async (row: Command) => {
  try {
    await commandApiService.executeCommand(row.id!);
    ElMessage.success('指令执行请求已发送');
    fetchCommandList();
  } catch (error: any) {
    ElMessage.error(error.message || '执行失败');
  }
};

// 删除指令
const handleDelete = async (row: Command) => {
  ElMessageBox.confirm('确定要删除该指令吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await commandApiService.deleteCommand(row.id!);
        ElMessage.success('删除成功');
        fetchCommandList();
        fetchStats();
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {});
};

// 辅助函数
const getTerminalName = (terminalId: number) => {
  const terminal = terminalList.value.find(t => t.serialNo === terminalId);
  return terminal ? terminal.deviceName : `终端${terminalId}`;
};

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    PENDING: 'info',
    SENT: 'warning',
    EXECUTING: 'primary',
    COMPLETED: 'success',
    FAILED: 'danger',
    TIMEOUT: 'danger',
  };
  return types[status] || 'info';
};

const getResponseCodeType = (code: number) => {
  if (code >= 200 && code < 300) return 'success';
  if (code >= 400 && code < 500) return 'warning';
  if (code >= 500) return 'danger';
  return 'info';
};

const formatDate = (date: string | undefined) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.command-history {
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
