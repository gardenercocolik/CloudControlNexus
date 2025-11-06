import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'
import AppLayout from '@/components/AppLayout.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    // 登录页面（无布局）
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/auth/Login.vue'),
      meta: { requiresAuth: false }
    },
    
    // 主应用（带布局）
    {
      path: '/',
      component: AppLayout,
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          redirect: '/dashboard'
        },
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/Dashboard.vue'),
          meta: { title: '仪表板' }
        },
        
        // 终端管理
        {
          path: 'terminal',
          name: 'TerminalList',
          component: () => import('@/pages/terminal/TerminalList.vue'),
          meta: { title: '终端列表' }
        },
        {
          path: 'terminal/groups',
          name: 'TerminalGroups',
          component: () => import('@/pages/terminal/TerminalGroups.vue'),
          meta: { title: '终端组管理' }
        },
        {
          path: 'terminal/:id',
          name: 'TerminalDetail',
          component: () => import('@/pages/terminal/TerminalDetail.vue'),
          meta: { title: '终端详情' }
        },
        
        // 指令管理
        {
          path: 'command/send',
          name: 'CommandSend',
          component: () => import('@/pages/command/CommandSend.vue'),
          meta: { title: '发送指令' }
        },
        {
          path: 'command/history',
          name: 'CommandHistory',
          component: () => import('@/pages/command/CommandHistory.vue'),
          meta: { title: '指令历史' }
        },
        {
          path: 'command/:id',
          name: 'CommandDetail',
          component: () => import('@/pages/command/CommandDetail.vue'),
          meta: { title: '指令详情' }
        },
        
        // 系统管理
        {
          path: 'system/users',
          name: 'UserManagement',
          component: () => import('@/pages/system/UserManagement.vue'),
          meta: { title: '用户管理', requiresRole: 'MANAGER' }
        },
      ]
    },
    
    // 404页面
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: () => import('@/views/Dashboard.vue'),
      meta: { requiresAuth: true }
    }
  ]
})

// 路由守卫
router.beforeEach((to, _from, next) => {
  const authStore = useAuthStore()

  // 检查是否需要登录
  if (to.meta.requiresAuth !== false && !authStore.isAuthenticated) {
    next('/login')
    return
  }

  // 已登录用户访问登录页，跳转到首页
  if (to.path === '/login' && authStore.isAuthenticated) {
    next('/dashboard')
    return
  }

  // 检查角色权限
  if (to.meta.requiresRole) {
    const userRole = authStore.user?.role
    if (userRole !== to.meta.requiresRole) {
      ElMessage.error('权限不足')
      next('/dashboard')
      return
    }
  }

  next()
})

// 路由后置守卫 - 设置页面标题
router.afterEach((to) => {
  const title = to.meta.title as string || 'CloudControl Nexus'
  document.title = `${title} - CloudControl Nexus`
})

export default router
