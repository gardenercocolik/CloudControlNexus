<template>
  <div class="app-layout">
    <!-- 侧边栏 -->
    <div class="sidebar" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
      <!-- Logo -->
      <div class="sidebar-header">
        <div class="logo">
          <el-icon :size="28" color="#409eff"><Monitor /></el-icon>
          <span v-if="!sidebarCollapsed" class="logo-text">CloudControl</span>
        </div>
      </div>

      <!-- 导航菜单 -->
      <el-scrollbar class="sidebar-menu">
        <el-menu
          :default-active="activeMenu"
          :collapse="sidebarCollapsed"
          router
          :collapse-transition="false"
        >
          <el-menu-item index="/dashboard">
            <el-icon><DataLine /></el-icon>
            <template #title>仪表板</template>
          </el-menu-item>

          <el-sub-menu index="terminal">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>终端管理</span>
            </template>
            <el-menu-item index="/terminal">终端列表</el-menu-item>
            <el-menu-item index="/terminal/groups">终端组管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="command">
            <template #title>
              <el-icon><Promotion /></el-icon>
              <span>指令管理</span>
            </template>
            <el-menu-item index="/command/send">发送指令</el-menu-item>
            <el-menu-item index="/command/history">指令历史</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="system" v-if="isManager">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>系统管理</span>
            </template>
            <el-menu-item index="/system/users">用户管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-scrollbar>

      <!-- 折叠按钮 -->
      <div class="sidebar-footer">
        <el-button
          text
          :icon="sidebarCollapsed ? Expand : Fold"
          @click="toggleSidebar"
          class="toggle-btn"
        >
          {{ sidebarCollapsed ? '' : '收起' }}
        </el-button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="main-container">
      <!-- 顶部导航栏 -->
      <div class="top-navbar">
        <div class="navbar-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item
              v-for="item in breadcrumbs"
              :key="item.path"
            >
              {{ item.name }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>

        <div class="navbar-right">
          <!-- 刷新按钮 -->
          <el-tooltip content="刷新页面">
            <el-button
              circle
              :icon="Refresh"
              @click="handleRefresh"
            />
          </el-tooltip>

          <!-- 用户下拉菜单 -->
          <el-dropdown @command="handleUserCommand">
            <div class="user-info">
              <el-avatar :size="36">
                {{ userInitials }}
              </el-avatar>
              <span class="username">{{ user?.username }}</span>
              <el-icon class="dropdown-icon"><ArrowDown /></el-icon>
            </div>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  <div style="text-align: center;">
                    <div style="font-weight: bold;">{{ user?.username }}</div>
                    <div style="font-size: 12px; color: #909399;">{{ getRoleLabel(user?.role) }}</div>
                  </div>
                </el-dropdown-item>
                <el-dropdown-item divided command="profile">
                  <el-icon><User /></el-icon>
                  个人资料
                </el-dropdown-item>
                <el-dropdown-item command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>

      <!-- 页面内容 -->
      <div class="page-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage, ElMessageBox } from 'element-plus';
import {
  Monitor,
  DataLine,
  Promotion,
  Setting,
  Fold,
  Expand,
  Refresh,
  User,
  ArrowDown,
  SwitchButton,
} from '@element-plus/icons-vue';
import { useAuthStore } from '@/stores/auth';

// 路由和store
const route = useRoute();
const router = useRouter();
const authStore = useAuthStore();

// 状态
const sidebarCollapsed = ref(false);

// 计算属性
const user = computed(() => authStore.user);
const isManager = computed(() => user.value?.role === 'MANAGER');
const activeMenu = computed(() => route.path);

const userInitials = computed(() => {
  if (!user.value?.username) return 'U';
  return user.value.username.substring(0, 2).toUpperCase();
});

const breadcrumbs = computed(() => {
  const paths = route.path.split('/').filter(Boolean);
  const result = [{ path: '/dashboard', name: '首页' }];
  
  const nameMap: Record<string, string> = {
    dashboard: '仪表板',
    terminal: '终端列表',
    groups: '终端组管理',
    command: '指令管理',
    send: '发送指令',
    history: '指令历史',
    system: '系统管理',
    users: '用户管理',
  };
  
  let currentPath = '';
  paths.forEach(path => {
    currentPath += `/${path}`;
    const name = nameMap[path] || path;
    if (name !== '首页') {
      result.push({ path: currentPath, name });
    }
  });
  
  return result;
});

// 方法
const toggleSidebar = () => {
  sidebarCollapsed.value = !sidebarCollapsed.value;
};

const handleRefresh = () => {
  window.location.reload();
};

const handleUserCommand = async (command: string) => {
  if (command === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning',
      });
      
      authStore.logout();
      ElMessage.success('已退出登录');
      router.push('/login');
    } catch {
      // 用户取消
    }
  } else if (command === 'profile') {
    ElMessage.info('个人资料功能开发中');
  }
};

const getRoleLabel = (role: string | undefined) => {
  const roleMap: Record<string, string> = {
    MANAGER: '管理员',
    EDITOR: '编辑员',
    OPERATOR: '操作员',
  };
  return roleMap[role || ''] || role || '用户';
};
</script>

<style scoped>
.app-layout {
  display: flex;
  height: 100vh;
  background: #f0f2f5;
}

.sidebar {
  width: 240px;
  background: #fff;
  box-shadow: 2px 0 8px rgba(0, 0, 0, 0.08);
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  display: flex;
  flex-direction: column;
  z-index: 100;
}

.sidebar-collapsed {
  width: 64px;
}

.sidebar-header {
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-bottom: 1px solid #f0f0f0;
  padding: 0 16px;
}

.logo {
  display: flex;
  align-items: center;
  gap: 12px;
}

.logo-text {
  font-size: 20px;
  font-weight: 700;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.sidebar-menu {
  flex: 1;
  padding: 8px 0;
}

.sidebar-footer {
  padding: 16px;
  border-top: 1px solid #f0f0f0;
}

.toggle-btn {
  width: 100%;
  justify-content: center;
}

.main-container {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.top-navbar {
  height: 64px;
  background: #fff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 24px;
  z-index: 99;
}

.navbar-left,
.navbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  cursor: pointer;
  padding: 8px 12px;
  border-radius: 8px;
  transition: background-color 0.3s;
}

.user-info:hover {
  background-color: #f5f7fa;
}

.username {
  font-size: 14px;
  font-weight: 500;
  color: #303133;
}

.dropdown-icon {
  font-size: 12px;
  color: #909399;
}

.page-content {
  flex: 1;
  overflow-y: auto;
  background: #f0f2f5;
}

/* 页面过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* Element Plus菜单样式覆盖 */
:deep(.el-menu) {
  border-right: none;
}

:deep(.el-menu-item),
:deep(.el-sub-menu__title) {
  height: 48px;
  line-height: 48px;
  margin: 4px 8px;
  border-radius: 8px;
}

:deep(.el-menu-item:hover),
:deep(.el-sub-menu__title:hover) {
  background-color: #f5f7fa;
}

:deep(.el-menu-item.is-active) {
  background-color: #ecf5ff;
  color: #409eff;
  font-weight: 500;
}
</style>

