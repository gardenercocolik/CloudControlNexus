<template>
  <div class="dashboard">
    <!-- 页面标题 -->
    <div class="page-header">
      <h1>仪表板</h1>
      <el-button 
        type="primary" 
        :icon="Refresh" 
        :loading="loading"
        @click="loadDashboardData"
      >
        刷新数据
      </el-button>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-grid">
      <!-- 终端统计 -->
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon terminal-icon">
            <el-icon :size="32"><Monitor /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.terminals.total }}</div>
            <div class="stat-label">终端总数</div>
          </div>
        </div>
        <div class="stat-footer">
          <div class="stat-detail">
            在线: <span style="color: #67c23a; font-weight: bold">{{ stats.terminals.online }}</span> | 
            离线: <span style="color: #909399">{{ stats.terminals.offline }}</span>
          </div>
        </div>
      </el-card>

      <!-- 终端组统计 -->
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon group-icon">
            <el-icon :size="32"><FolderOpened /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.groups.total }}</div>
            <div class="stat-label">终端组数</div>
          </div>
        </div>
        <div class="stat-footer">
          <div class="stat-detail">
            启用: {{ stats.groups.enabled }}
          </div>
        </div>
      </el-card>

      <!-- 指令统计 -->
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon command-icon">
            <el-icon :size="32"><Promotion /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.commands.total }}</div>
            <div class="stat-label">指令总数</div>
          </div>
        </div>
        <div class="stat-footer">
          <div class="stat-detail">
            已完成: <span style="color: #67c23a; font-weight: bold">{{ stats.commands.completed }}</span> | 
            待处理: <span style="color: #e6a23c">{{ stats.commands.pending }}</span> |
            失败: <span style="color: #f56c6c">{{ stats.commands.failed }}</span>
          </div>
        </div>
      </el-card>

      <!-- 用户统计 -->
      <el-card class="stat-card">
        <div class="stat-content">
          <div class="stat-icon user-icon">
            <el-icon :size="32"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-number">{{ stats.users.total }}</div>
            <div class="stat-label">用户总数</div>
          </div>
        </div>
        <div class="stat-footer">
          <div class="stat-detail">
            管理员: {{ stats.users.managers }} | 
            操作员: {{ stats.users.operators }}
          </div>
        </div>
      </el-card>
    </div>

    <!-- 图表和监控区域 -->
    <div class="charts-grid">
      <!-- 终端状态图表 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>终端状态分布</span>
            <el-button 
              type="text" 
              :icon="Refresh" 
              @click="refreshTerminalStats"
            >
              刷新
            </el-button>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart">
            <div style="text-align: center; width: 100%;">
              <div style="font-size: 64px; color: #409eff; margin-bottom: 16px; font-weight: bold;">
                {{ stats.terminals.online }}/{{ stats.terminals.total }}
              </div>
              <div style="font-size: 18px; color: #606266; margin-bottom: 24px;">
                在线终端
              </div>
              <div style="max-width: 300px; margin: 0 auto;">
                <el-progress 
                  :percentage="getTerminalOnlinePercentage" 
                  :color="getProgressColor(getTerminalOnlinePercentage)"
                  :stroke-width="20"
                />
              </div>
            </div>
          </div>
        </div>
      </el-card>

      <!-- 指令执行图表 -->
      <el-card class="chart-card">
        <template #header>
          <div class="card-header">
            <span>指令执行状态</span>
            <el-button 
              type="text" 
              :icon="Refresh" 
              @click="refreshCommandStats"
            >
              刷新
            </el-button>
          </div>
        </template>
        <div class="chart-container">
          <div class="chart">
            <div style="text-align: center; width: 100%;">
              <div style="font-size: 64px; color: #67c23a; margin-bottom: 16px; font-weight: bold;">
                {{ stats.commands.completed }}/{{ stats.commands.total }}
              </div>
              <div style="font-size: 18px; color: #606266; margin-bottom: 24px;">
                成功指令
              </div>
              <div style="max-width: 300px; margin: 0 auto;">
                <el-progress 
                  :percentage="getCommandSuccessPercentage" 
                  :color="getProgressColor(getCommandSuccessPercentage)"
                  :stroke-width="20"
                />
              </div>
            </div>
          </div>
        </div>
      </el-card>
    </div>

    <!-- 监控区域 -->
    <div class="monitor-grid">
      <!-- 在线终端 -->
      <el-card class="monitor-card">
        <template #header>
          <div class="card-header">
            <span>在线终端 ({{ onlineTerminals.length }})</span>
            <el-button 
              type="text" 
              @click="viewAllTerminals"
            >
              查看全部 →
            </el-button>
          </div>
        </template>
        <div class="terminal-list" v-loading="loadingTerminals">
          <div 
            v-for="terminal in onlineTerminals.slice(0, 5)" 
            :key="terminal.serialNo"
            class="terminal-item"
            @click="viewTerminal(terminal)"
          >
            <div class="terminal-info">
              <div class="terminal-name">
                <el-icon style="margin-right: 8px"><Monitor /></el-icon>
                {{ terminal.deviceName }}
              </div>
              <div class="terminal-status">
                <el-tag type="success" size="small">在线</el-tag>
                <span class="last-heartbeat">
                  最后心跳: {{ formatTime(terminal.lastHeartbeat) }}
                </span>
              </div>
            </div>
            <div class="terminal-actions">
              <el-button 
                type="text" 
                size="small"
                :icon="ArrowRight"
              >
                查看
              </el-button>
            </div>
          </div>
          <div v-if="onlineTerminals.length === 0" class="empty-state">
            <el-empty description="暂无在线终端" :image-size="80" />
          </div>
        </div>
      </el-card>

      <!-- 最近指令 -->
      <el-card class="monitor-card">
        <template #header>
          <div class="card-header">
            <span>最近指令 ({{ recentCommands.length }})</span>
            <el-button 
              type="text" 
              @click="viewAllCommands"
            >
              查看全部 →
            </el-button>
          </div>
        </template>
        <div class="command-list" v-loading="loadingCommands">
          <div 
            v-for="command in recentCommands.slice(0, 5)" 
            :key="command.id"
            class="command-item"
            @click="viewCommand(command)"
          >
            <div class="command-info">
              <div class="command-type">
                <el-icon style="margin-right: 8px"><Promotion /></el-icon>
                {{ command.cmdType || '指令' }} (终端#{{ command.terminalId }})
              </div>
              <div class="command-status">
                <el-tag 
                  :type="getCommandStatusType(command.status)"
                  size="small"
                >
                  {{ getCommandStatusName(command.status) }}
                </el-tag>
                <span class="command-time">
                  {{ formatTime(command.createdAt) }}
                </span>
              </div>
            </div>
            <div class="command-actions">
              <el-button 
                type="text" 
                size="small"
                :icon="ArrowRight"
              >
                查看
              </el-button>
            </div>
          </div>
          <div v-if="recentCommands.length === 0" class="empty-state">
            <el-empty description="暂无最近指令" :image-size="80" />
          </div>
        </div>
      </el-card>
    </div>

    <!-- 快速操作 -->
    <el-card class="quick-actions-card">
      <template #header>
        <span>快速操作</span>
      </template>
      <div class="quick-actions">
        <el-button 
          type="primary" 
          size="large"
          @click="router.push('/terminal')"
        >
          <el-icon><Monitor /></el-icon>
          终端管理
        </el-button>
        <el-button 
          type="success" 
          size="large"
          @click="router.push('/command/send')"
        >
          <el-icon><Promotion /></el-icon>
          发送指令
        </el-button>
        <el-button 
          type="warning" 
          size="large"
          @click="router.push('/command/history')"
        >
          <el-icon><Document /></el-icon>
          指令历史
        </el-button>
        <el-button 
          type="info" 
          size="large"
          @click="router.push('/system/users')"
        >
          <el-icon><User /></el-icon>
          用户管理
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import {
  Monitor,
  Refresh,
  Promotion,
  User,
  FolderOpened,
  ArrowRight,
  Document,
} from '@element-plus/icons-vue';
import { terminalApiService } from '@/api/terminal';
import { commandApiService } from '@/api/command';
import { authApiService } from '@/api/auth';
import type { Terminal, Command } from '@/types';

// 路由
const router = useRouter();

// 状态
const loading = ref(false);
const loadingTerminals = ref(false);
const loadingCommands = ref(false);

// 统计数据
const stats = ref({
  terminals: {
    total: 0,
    online: 0,
    offline: 0,
  },
  groups: {
    total: 0,
    enabled: 0,
  },
  commands: {
    total: 0,
    completed: 0,
    pending: 0,
    failed: 0,
  },
  users: {
    total: 0,
    managers: 0,
    operators: 0,
  },
});

// 在线终端
const onlineTerminals = ref<Terminal[]>([]);

// 最近指令
const recentCommands = ref<Command[]>([]);

// 计算属性
const getTerminalOnlinePercentage = computed(() => {
  if (stats.value.terminals.total === 0) return 0;
  return Math.round((stats.value.terminals.online / stats.value.terminals.total) * 100);
});

const getCommandSuccessPercentage = computed(() => {
  if (stats.value.commands.total === 0) return 0;
  return Math.round((stats.value.commands.completed / stats.value.commands.total) * 100);
});

// 定时器
let refreshTimer: any;

// 方法
const loadDashboardData = async () => {
  loading.value = true;
  try {
    await Promise.all([
      loadStats(),
      loadOnlineTerminals(),
      loadRecentCommands(),
    ]);
    ElMessage.success('数据刷新成功');
  } catch (error: any) {
    console.error('加载仪表板数据失败:', error);
    ElMessage.error('加载仪表板数据失败');
  } finally {
    loading.value = false;
  }
};

const loadStats = async () => {
  try {
    // 获取终端统计
    const allTerminals = await terminalApiService.getAllTerminals();
    stats.value.terminals.total = allTerminals.length;
    stats.value.terminals.online = allTerminals.filter((t: any) => t.status === 'ONLINE').length;
    stats.value.terminals.offline = allTerminals.filter((t: any) => t.status === 'OFFLINE' || t.status !== 'ONLINE').length;

    // 获取终端组统计
    const allGroups = await terminalApiService.getAllGroups();
    stats.value.groups.total = allGroups.length;
    stats.value.groups.enabled = allGroups.filter((g: any) => g.enabled).length;

    // 获取指令统计
    const allCommands = await commandApiService.getAllCommands();
    stats.value.commands.total = allCommands.length;
    stats.value.commands.completed = allCommands.filter((c: any) => c.status === 'COMPLETED').length;
    stats.value.commands.pending = allCommands.filter((c: any) => c.status === 'PENDING').length;
    stats.value.commands.failed = allCommands.filter((c: any) => c.status === 'FAILED').length;

    // 获取用户统计
    const allUsers = await authApiService.getAllUsers();
    const users = allUsers.content || allUsers || [];
    stats.value.users.total = users.length;
    stats.value.users.managers = users.filter((u: any) => u.role === 'MANAGER').length;
    stats.value.users.operators = users.filter((u: any) => u.role === 'OPERATOR').length;
  } catch (error: any) {
    console.error('加载统计数据失败:', error);
  }
};

const loadOnlineTerminals = async () => {
  loadingTerminals.value = true;
  try {
    onlineTerminals.value = await terminalApiService.getOnlineTerminals();
  } catch (error: any) {
    console.error('加载在线终端失败:', error);
    onlineTerminals.value = [];
  } finally {
    loadingTerminals.value = false;
  }
};

const loadRecentCommands = async () => {
  loadingCommands.value = true;
  try {
    const result = await commandApiService.getCommandsByPage({
      page: 0,
      size: 10,
      sort: 'createdAt',
      direction: 'desc',
    });
    recentCommands.value = result.content || [];
  } catch (error: any) {
    console.error('加载最近指令失败:', error);
    recentCommands.value = [];
  } finally {
    loadingCommands.value = false;
  }
};

const refreshTerminalStats = () => {
  loadStats();
  loadOnlineTerminals();
  ElMessage.success('终端统计已刷新');
};

const refreshCommandStats = () => {
  loadStats();
  loadRecentCommands();
  ElMessage.success('指令统计已刷新');
};

const viewTerminal = (terminal: Terminal) => {
  router.push(`/terminal/${terminal.serialNo}`);
};

const viewAllTerminals = () => {
  router.push('/terminal');
};

const viewCommand = (command: Command) => {
  router.push(`/command/${command.id}`);
};

const viewAllCommands = () => {
  router.push('/command/history');
};

const getCommandStatusName = (status: string) => {
  const statusMap: Record<string, string> = {
    PENDING: '等待中',
    SENT: '已发送',
    EXECUTING: '执行中',
    COMPLETED: '已完成',
    FAILED: '失败',
    TIMEOUT: '超时',
  };
  return statusMap[status] || status;
};

const getCommandStatusType = (status: string) => {
  const typeMap: Record<string, any> = {
    PENDING: 'warning',
    SENT: 'info',
    EXECUTING: 'primary',
    COMPLETED: 'success',
    FAILED: 'danger',
    TIMEOUT: 'danger',
  };
  return typeMap[status] || 'info';
};

const getProgressColor = (percentage: number) => {
  if (percentage >= 80) return '#67c23a';
  if (percentage >= 50) return '#e6a23c';
  return '#f56c6c';
};

const formatTime = (time: string | undefined) => {
  if (!time) return '未知';
  const date = new Date(time);
  const now = new Date();
  const diff = now.getTime() - date.getTime();
  
  if (diff < 60000) return '刚刚';
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`;
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`;
  
  return date.toLocaleString('zh-CN');
};

// 生命周期
onMounted(() => {
  loadDashboardData();
  
  // 设置定时刷新（30秒）
  refreshTimer = setInterval(() => {
    loadOnlineTerminals();
    loadRecentCommands();
  }, 30000);
});

onUnmounted(() => {
  if (refreshTimer) {
    clearInterval(refreshTimer);
  }
});
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;
  background: #f5f7fa;
  min-height: 100vh;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
  color: #303133;
  font-weight: 600;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
}

.stat-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  transition: transform 0.2s, box-shadow 0.2s;
  cursor: pointer;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 12px;
}

.stat-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.terminal-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.group-icon {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
}

.command-icon {
  background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%);
}

.user-icon {
  background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%);
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 36px;
  font-weight: 700;
  color: #303133;
  line-height: 1;
  margin-bottom: 6px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  font-weight: 500;
}

.stat-footer {
  border-top: 1px solid #f0f0f0;
  padding-top: 12px;
  margin-top: 12px;
}

.stat-detail {
  font-size: 13px;
  color: #606266;
}

.charts-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
  gap: 20px;
}

.chart-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  font-weight: 600;
  color: #303133;
}

.chart-container {
  height: 280px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.monitor-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(450px, 1fr));
  gap: 20px;
}

.monitor-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.terminal-list,
.command-list {
  max-height: 350px;
  overflow-y: auto;
}

.terminal-item,
.command-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 0;
  border-bottom: 1px solid #f0f0f0;
  cursor: pointer;
  transition: background-color 0.2s;
}

.terminal-item:hover,
.command-item:hover {
  background-color: #f5f7fa;
  padding-left: 8px;
  padding-right: 8px;
  margin-left: -8px;
  margin-right: -8px;
  border-radius: 8px;
}

.terminal-item:last-child,
.command-item:last-child {
  border-bottom: none;
}

.terminal-info,
.command-info {
  flex: 1;
}

.terminal-name,
.command-type {
  font-weight: 500;
  color: #303133;
  margin-bottom: 6px;
  display: flex;
  align-items: center;
}

.terminal-status,
.command-status {
  display: flex;
  align-items: center;
  gap: 12px;
}

.last-heartbeat,
.command-time {
  font-size: 12px;
  color: #909399;
}

.terminal-actions,
.command-actions {
  flex-shrink: 0;
}

.empty-state {
  padding: 40px 0;
}

.quick-actions-card {
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
}

.quick-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.quick-actions .el-button {
  flex: 1;
  min-width: 180px;
  height: 56px;
  font-size: 16px;
  font-weight: 500;
}
</style>
