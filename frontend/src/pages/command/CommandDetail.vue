<template>
  <div class="command-detail">
    <el-page-header @back="handleBack" content="指令详情" />

    <el-card v-loading="loading" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <el-tag :type="getStatusType(command.status)">
            {{ command.status }}
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="指令ID">{{ command.id }}</el-descriptions-item>
        <el-descriptions-item label="终端ID">{{ command.terminalId }}</el-descriptions-item>
        <el-descriptions-item label="指令编号">{{ command.cmdNum }}</el-descriptions-item>
        <el-descriptions-item label="指令类型">{{ command.cmdType }}</el-descriptions-item>
        <el-descriptions-item label="请求方法">
          <el-tag size="small">{{ command.method }}</el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="状态">
          <el-tag :type="getStatusType(command.status)">
            {{ command.status }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="创建时间" :span="2">
          {{ formatDate(command.createdAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="执行时间" :span="2">
          <span v-if="command.executedAt">{{ formatDate(command.executedAt) }}</span>
          <span v-else style="color: #909399">未执行</span>
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>请求信息</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="请求URL">
              <div style="word-break: break-all">{{ command.requestUrl || '-' }}</div>
            </el-descriptions-item>
            <el-descriptions-item label="请求体" v-if="command.requestBody">
              <el-input
                v-model="command.requestBody"
                type="textarea"
                :rows="10"
                readonly
                style="font-family: monospace"
              />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>响应信息</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="响应码">
              <el-tag v-if="command.responseCode" :type="getResponseCodeType(command.responseCode)">
                {{ command.responseCode }}
              </el-tag>
              <span v-else style="color: #909399">-</span>
            </el-descriptions-item>
            <el-descriptions-item label="响应体" v-if="command.responseBody">
              <el-input
                v-model="command.responseBody"
                type="textarea"
                :rows="10"
                readonly
                style="font-family: monospace"
              />
            </el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>
    </el-row>

    <el-card v-if="commandResult" style="margin-top: 20px">
      <template #header>
        <span>执行结果</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="退出码">
          <el-tag :type="commandResult.exitCode === 0 ? 'success' : 'danger'">
            {{ commandResult.exitCode }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="执行时长">
          {{ commandResult.durationMs }} ms
        </el-descriptions-item>
        <el-descriptions-item label="开始时间" :span="2">
          {{ formatDate(commandResult.startedAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="结束时间" :span="2">
          {{ formatDate(commandResult.finishedAt) }}
        </el-descriptions-item>
        <el-descriptions-item label="标准输出" :span="2" v-if="commandResult.stdout">
          <el-input
            v-model="commandResult.stdout"
            type="textarea"
            :rows="8"
            readonly
            style="font-family: monospace"
          />
        </el-descriptions-item>
        <el-descriptions-item label="错误输出" :span="2" v-if="commandResult.stderr">
          <el-input
            v-model="commandResult.stderr"
            type="textarea"
            :rows="8"
            readonly
            style="font-family: monospace; color: #f56c6c"
          />
        </el-descriptions-item>
        <el-descriptions-item label="错误信息" :span="2" v-if="commandResult.errorMessage">
          <el-alert :title="commandResult.errorMessage" type="error" :closable="false" />
        </el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>操作</span>
      </template>
      <el-space wrap>
        <el-button
          v-if="command.status === 'PENDING'"
          type="success"
          @click="handleExecute"
        >
          执行指令
        </el-button>
        <el-button type="primary" @click="handleRefresh">刷新状态</el-button>
        <el-button type="danger" @click="handleDelete">删除指令</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { commandApiService } from '@/api/command';
import type { Command, CommandResult } from '@/types';

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const command = ref<Command>({} as Command);
const commandResult = ref<CommandResult | null>(null);

onMounted(() => {
  fetchCommandDetail();
});

const fetchCommandDetail = async () => {
  loading.value = true;
  try {
    const id = parseInt(route.params.id as string);
    command.value = await commandApiService.getCommandById(id);
    
    // 尝试获取执行结果
    if (command.value.status === 'COMPLETED' || command.value.status === 'FAILED') {
      try {
        commandResult.value = await commandApiService.getResultByCommandId(id);
      } catch (error) {
        console.log('暂无执行结果');
      }
    }
  } catch (error: any) {
    ElMessage.error(error.message || '获取指令详情失败');
    router.back();
  } finally {
    loading.value = false;
  }
};

const handleBack = () => {
  router.back();
};

const handleExecute = async () => {
  try {
    await commandApiService.executeCommand(command.value.id!);
    ElMessage.success('指令执行请求已发送');
    setTimeout(() => {
      fetchCommandDetail();
    }, 1000);
  } catch (error: any) {
    ElMessage.error(error.message || '执行失败');
  }
};

const handleRefresh = () => {
  fetchCommandDetail();
  ElMessage.success('刷新成功');
};

const handleDelete = () => {
  ElMessageBox.confirm('确定要删除该指令吗？', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await commandApiService.deleteCommand(command.value.id!);
        ElMessage.success('删除成功');
        router.push('/command/history');
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {});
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

const formatDate = (date?: string) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.command-detail {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
