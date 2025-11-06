<template>
  <div class="terminal-detail">
    <el-page-header @back="handleBack" content="终端详情" />

    <el-card v-loading="loading" style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>基本信息</span>
          <el-tag :type="getStatusType(terminal.status)">
            {{ terminal.status }}
          </el-tag>
        </div>
      </template>

      <el-descriptions :column="2" border>
        <el-descriptions-item label="序列号">{{ terminal.serialNo }}</el-descriptions-item>
        <el-descriptions-item label="设备名称">{{ terminal.deviceName }}</el-descriptions-item>
        <el-descriptions-item label="账号名称">{{ terminal.accountName || '-' }}</el-descriptions-item>
        <el-descriptions-item label="设备描述">{{ terminal.ledDescription || '-' }}</el-descriptions-item>
        <el-descriptions-item label="创建时间">{{ formatDate(terminal.createdAt) }}</el-descriptions-item>
        <el-descriptions-item label="最后心跳">{{ formatDate(terminal.lastHeartbeat) }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>设备参数</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="亮度">{{ terminal.brightness || '-' }}</el-descriptions-item>
            <el-descriptions-item label="色温">{{ terminal.colortemp || '-' }}</el-descriptions-item>
            <el-descriptions-item label="音量">{{ terminal.volume || '-' }}</el-descriptions-item>
            <el-descriptions-item label="电源状态">{{ getPowerStatus(terminal.powerStatus) }}</el-descriptions-item>
            <el-descriptions-item label="信号源">{{ terminal.inputMode || '-' }}</el-descriptions-item>
            <el-descriptions-item label="当前节目">{{ terminal.program || '-' }}</el-descriptions-item>
          </el-descriptions>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header>
            <span>定位信息</span>
          </template>
          <el-descriptions :column="1" border>
            <el-descriptions-item label="GPS纬度">{{ terminal.lat || '-' }}</el-descriptions-item>
            <el-descriptions-item label="GPS经度">{{ terminal.lng || '-' }}</el-descriptions-item>
            <el-descriptions-item label="时区">{{ terminal.timezoneId || '-' }}</el-descriptions-item>
            <el-descriptions-item label="语言">{{ terminal.language || '-' }}</el-descriptions-item>
            <el-descriptions-item label="地区">{{ terminal.country || '-' }}</el-descriptions-item>
          </el-descriptions>
          
          <div v-if="terminal.lat && terminal.lng" style="margin-top: 20px">
            <div id="map" style="height: 300px; border: 1px solid #dcdfe6; border-radius: 4px">
              <div style="display: flex; align-items: center; justify-content: center; height: 100%; color: #909399">
                地图显示: {{ terminal.lat }}, {{ terminal.lng }}
              </div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-card style="margin-top: 20px">
      <template #header>
        <span>上报配置</span>
      </template>
      <el-descriptions :column="2" border>
        <el-descriptions-item label="GPS上报间隔">{{ terminal.gpsReportInterval || '-' }} 秒</el-descriptions-item>
        <el-descriptions-item label="传感器上报间隔">{{ terminal.sensorReportInterval || '-' }} 秒</el-descriptions-item>
        <el-descriptions-item label="内容上报状态">{{ getReportStatus(terminal.contentReportStatus) }}</el-descriptions-item>
        <el-descriptions-item label="日志上报">{{ terminal.logReport || '-' }}</el-descriptions-item>
      </el-descriptions>
    </el-card>

    <el-card style="margin-top: 20px">
      <template #header>
        <div class="card-header">
          <span>操作</span>
        </div>
      </template>
      <el-space wrap>
        <el-button type="primary" @click="handleEdit">编辑终端</el-button>
        <el-button type="success" @click="handleHeartbeat">更新心跳</el-button>
        <el-button type="warning" @click="handleSendCommand">发送指令</el-button>
        <el-button type="danger" @click="handleDelete">删除终端</el-button>
      </el-space>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import { terminalApiService } from '@/api/terminal';
import type { Terminal } from '@/types';

const route = useRoute();
const router = useRouter();

const loading = ref(false);
const terminal = ref<Terminal>({} as Terminal);

onMounted(() => {
  fetchTerminalDetail();
});

const fetchTerminalDetail = async () => {
  loading.value = true;
  try {
    const serialNo = parseInt(route.params.id as string);
    terminal.value = await terminalApiService.getTerminalById(serialNo);
  } catch (error: any) {
    ElMessage.error(error.message || '获取终端详情失败');
    router.back();
  } finally {
    loading.value = false;
  }
};

const handleBack = () => {
  router.back();
};

const handleEdit = () => {
  router.push(`/terminal/${terminal.value.serialNo}/edit`);
};

const handleHeartbeat = async () => {
  try {
    await terminalApiService.updateHeartbeat(terminal.value.serialNo!);
    ElMessage.success('心跳更新成功');
    fetchTerminalDetail();
  } catch (error: any) {
    ElMessage.error(error.message || '心跳更新失败');
  }
};

const handleSendCommand = () => {
  router.push(`/command/send?terminalId=${terminal.value.serialNo}`);
};

const handleDelete = () => {
  ElMessageBox.confirm('确定要删除该终端吗？此操作不可恢复！', '警告', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning',
  })
    .then(async () => {
      try {
        await terminalApiService.deleteTerminal(terminal.value.serialNo!);
        ElMessage.success('删除成功');
        router.push('/terminal');
      } catch (error: any) {
        ElMessage.error(error.message || '删除失败');
      }
    })
    .catch(() => {});
};

const getStatusType = (status: string) => {
  const types: Record<string, any> = {
    ONLINE: 'success',
    OFFLINE: 'info',
    ERROR: 'danger',
    MAINTENANCE: 'warning',
  };
  return types[status] || 'info';
};

const getPowerStatus = (status?: number) => {
  if (status === 0) return '睡眠';
  if (status === 1) return '唤醒';
  return '-';
};

const getReportStatus = (status?: number) => {
  if (status === 0) return '关闭';
  if (status === 1) return '开启';
  return '-';
};

const formatDate = (date?: string) => {
  if (!date) return '-';
  return new Date(date).toLocaleString('zh-CN');
};
</script>

<style scoped>
.terminal-detail {
  padding: 20px;

  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
