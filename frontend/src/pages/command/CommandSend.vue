<template>
  <div class="command-send">
    <el-card class="page-header">
      <h2>发送指令</h2>
    </el-card>

    <el-card class="main-content">
      <el-form ref="formRef" :model="formData" :rules="formRules" label-width="120px">
        <el-form-item label="选择终端" prop="terminalId">
          <el-select
            v-model="formData.terminalId"
            placeholder="请选择终端"
            style="width: 100%"
            filterable
          >
            <el-option
              v-for="terminal in terminalList"
              :key="terminal.serialNo"
              :label="`${terminal.deviceName} (${terminal.accountName})`"
              :value="terminal.serialNo"
            >
              <span>{{ terminal.deviceName }}</span>
              <el-tag :type="getStatusType(terminal.status)" size="small" style="margin-left: 10px">
                {{ terminal.status }}
              </el-tag>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="指令类型" prop="cmdNum">
          <el-select
            v-model="formData.cmdNum"
            placeholder="请选择指令类型"
            style="width: 100%"
            @change="handleCommandTypeChange"
          >
            <el-option
              v-for="cmdType in commandTypes"
              :key="cmdType.cmdNum"
              :label="`${cmdType.desc} (${cmdType.cmdType})`"
              :value="cmdType.cmdNum"
            >
              <div style="display: flex; justify-content: space-between; align-items: center">
                <span>{{ cmdType.desc }}</span>
                <el-tag size="small">{{ cmdType.cmdType }}</el-tag>
              </div>
            </el-option>
          </el-select>
        </el-form-item>

        <el-form-item label="请求方法" prop="method">
          <el-radio-group v-model="formData.method">
            <el-radio label="GET">GET</el-radio>
            <el-radio label="POST">POST</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item label="请求体" v-if="formData.method === 'POST'">
          <el-input
            v-model="formData.requestBody"
            type="textarea"
            :rows="6"
            placeholder="请输入JSON格式的请求体"
          />
          <div style="margin-top: 8px; color: #909399; font-size: 12px">
            提示：请输入符合JSON格式的数据
          </div>
        </el-form-item>

        <el-form-item label="指令描述">
          <el-input
            v-model="selectedCommandDesc"
            type="textarea"
            :rows="3"
            disabled
            placeholder="选择指令后显示描述"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="submitLoading">
            发送指令
          </el-button>
          <el-button @click="handleReset">重置</el-button>
          <el-button type="success" @click="showBatchDialog = true">批量发送</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 最近指令 -->
    <el-card style="margin-top: 20px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <span>最近发送的指令</span>
          <el-button type="text" @click="fetchRecentCommands">刷新</el-button>
        </div>
      </template>
      <el-table :data="recentCommands" v-loading="recentLoading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column label="终端" min-width="150">
          <template #default="{ row }">
            {{ getTerminalName(row.terminalId) }}
          </template>
        </el-table-column>
        <el-table-column prop="cmdType" label="指令类型" width="150" />
        <el-table-column prop="method" label="方法" width="100" />
        <el-table-column label="状态" width="120">
          <template #default="{ row }">
            <el-tag :type="getCommandStatusType(row.status)">
              {{ row.status }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="发送时间" width="180">
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="viewCommandDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <!-- 批量发送对话框 -->
    <el-dialog v-model="showBatchDialog" title="批量发送指令" width="600px">
      <el-form label-width="120px">
        <el-form-item label="选择终端">
          <el-select
            v-model="batchTerminals"
            multiple
            placeholder="请选择终端"
            style="width: 100%"
          >
            <el-option
              v-for="terminal in terminalList"
              :key="terminal.serialNo"
              :label="terminal.deviceName"
              :value="terminal.serialNo"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="指令类型">
          <el-select v-model="batchCmdNum" placeholder="请选择指令类型" style="width: 100%">
            <el-option
              v-for="cmdType in commandTypes"
              :key="cmdType.cmdNum"
              :label="cmdType.desc"
              :value="cmdType.cmdNum"
            />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showBatchDialog = false">取消</el-button>
        <el-button type="primary" @click="handleBatchSubmit" :loading="batchLoading">
          批量发送
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { ElMessage, type FormInstance, type FormRules } from 'element-plus';
import { terminalApiService } from '@/api/terminal';
import { commandApiService, type CommandTypeInfo } from '@/api/command';
import type { Terminal, Command } from '@/types';

const router = useRouter();
const route = useRoute();

// 数据定义
const submitLoading = ref(false);
const batchLoading = ref(false);
const recentLoading = ref(false);
const terminalList = ref<Terminal[]>([]);
const commandTypes = ref<CommandTypeInfo[]>([]);
const recentCommands = ref<Command[]>([]);
const formRef = ref<FormInstance>();

// 表单数据
const formData = reactive({
  terminalId: null as number | null,
  cmdNum: null as number | null,
  method: 'GET' as string,
  requestBody: '',
});

// 批量发送
const showBatchDialog = ref(false);
const batchTerminals = ref<number[]>([]);
const batchCmdNum = ref<number | null>(null);

// 表单验证规则
const formRules: FormRules = {
  terminalId: [{ required: true, message: '请选择终端', trigger: 'change' }],
  cmdNum: [{ required: true, message: '请选择指令类型', trigger: 'change' }],
  method: [{ required: true, message: '请选择请求方法', trigger: 'change' }],
};

// 当前选中的指令描述
const selectedCommandDesc = computed(() => {
  if (!formData.cmdNum) return '';
  const cmd = commandTypes.value.find(c => c.cmdNum === formData.cmdNum);
  return cmd ? cmd.desc : '';
});

// 生命周期
onMounted(() => {
  fetchTerminals();
  fetchCommandTypes();
  fetchRecentCommands();

  // 如果URL带有terminalId参数，自动选中
  const terminalId = route.query.terminalId;
  if (terminalId) {
    formData.terminalId = parseInt(terminalId as string);
  }
});

// 获取终端列表
const fetchTerminals = async () => {
  try {
    terminalList.value = await terminalApiService.getAllTerminals();
  } catch (error: any) {
    ElMessage.error(error.message || '获取终端列表失败');
  }
};

// 获取指令类型列表
const fetchCommandTypes = async () => {
  try {
    commandTypes.value = await commandApiService.getCommandTypes();
  } catch (error: any) {
    ElMessage.error(error.message || '获取指令类型失败');
  }
};

// 获取最近的指令
const fetchRecentCommands = async () => {
  recentLoading.value = true;
  try {
    const result = await commandApiService.getCommandsByPage({
      page: 0,
      size: 10,
      sort: 'createdAt',
      direction: 'desc',
    });
    recentCommands.value = result.content || [];
  } catch (error: any) {
    console.error('获取最近指令失败:', error);
  } finally {
    recentLoading.value = false;
  }
};

// 指令类型改变
const handleCommandTypeChange = () => {
  // 可以根据指令类型自动设置默认值
};

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return;

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitLoading.value = true;
      try {
      await commandApiService.createCommand({
        terminalId: formData.terminalId!,
        cmdNum: formData.cmdNum!,
        value: formData.requestBody || undefined,
      });
        ElMessage.success('指令发送成功');
        handleReset();
        fetchRecentCommands();
      } catch (error: any) {
        ElMessage.error(error.message || '指令发送失败');
      } finally {
        submitLoading.value = false;
      }
    }
  });
};

// 批量发送
const handleBatchSubmit = async () => {
  if (batchTerminals.value.length === 0) {
    ElMessage.warning('请选择至少一个终端');
    return;
  }
  if (!batchCmdNum.value) {
    ElMessage.warning('请选择指令类型');
    return;
  }

  batchLoading.value = true;
  try {
    const commands = batchTerminals.value.map(terminalId => ({
      terminalId,
      cmdNum: batchCmdNum.value!,
    }));

    await commandApiService.createBatchCommands(commands);
    ElMessage.success(`成功发送${commands.length}条指令`);
    showBatchDialog.value = false;
    batchTerminals.value = [];
    batchCmdNum.value = null;
    fetchRecentCommands();
  } catch (error: any) {
    ElMessage.error(error.message || '批量发送失败');
  } finally {
    batchLoading.value = false;
  }
};

// 重置表单
const handleReset = () => {
  formRef.value?.resetFields();
  formData.requestBody = '';
};

// 查看指令详情
const viewCommandDetail = (command: Command) => {
  router.push(`/command/${command.id}`);
};

// 辅助函数
const getTerminalName = (terminalId: number) => {
  const terminal = terminalList.value.find(t => t.serialNo === terminalId);
  return terminal ? terminal.deviceName : `终端${terminalId}`;
};

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    ONLINE: 'success',
    OFFLINE: 'info',
  };
  return types[status] || 'info';
};

const getCommandStatusType = (status: string) => {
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

const formatDate = (date: string | undefined) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.command-send {
  padding: 20px;

  .page-header {
    margin-bottom: 20px;

    h2 {
      margin: 0;
      font-size: 24px;
      font-weight: 600;
    }
  }
}
</style>
