<template>
  <div class="h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex flex-col">
    <!-- Unified Header -->
    <header class="bg-white border-b border-gray-200 sticky top-0 z-40">
      <div class="flex items-center justify-between h-16 px-6">
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-2">
            <i class="fa-solid fa-bicycle text-blue-600 text-2xl"></i>
            <h1 class="text-xl font-bold text-gray-900">校园单车</h1>
          </div>
        </div>
        <div class="flex items-center gap-6">
          <div class="text-sm text-gray-600">
            👋 <span class="font-semibold">{{ auth.currentUser?.name }}</span>
          </div>
          <button @click="logout" class="flex items-center gap-2 bg-red-50 text-red-600 hover:bg-red-100 px-4 py-2 rounded-lg transition-colors font-medium">
            <i class="fa-solid fa-sign-out-alt"></i>
            退出
          </button>
        </div>
      </div>
    </header>

    <!-- Main Layout: Sidebar + Content -->
    <div class="flex flex-1 overflow-hidden h-[calc(100vh-4rem)]">
      <!-- Sidebar - Always Visible -->
      <aside class="w-72 bg-white border-r border-gray-200 overflow-y-auto shadow-sm flex-shrink-0 h-full">
        <nav class="p-6">
          <div class="space-y-1">
            <button 
              @click="router.push('/user-dashboard')"
              :class="getMenuClass('home')"
            >
              <i class="fa-solid fa-house text-lg w-5"></i>
              <span>首页</span>
            </button>
            
            <button 
              @click="router.push('/bike-list')"
              :class="getMenuClass('bike-list')"
            >
              <i class="fa-solid fa-bicycle text-lg w-5"></i>
              <span>单车列表</span>
            </button>
            
            <button 
              @click="router.push('/order-list')"
              :class="getMenuClass('order-list')"
            >
              <i class="fa-solid fa-receipt text-lg w-5"></i>
              <span>我的订单</span>
            </button>
            
            <button 
              @click="router.push('/maintenance-list')"
              :class="getMenuClass('maintenance-list')"
            >
              <i class="fa-solid fa-wrench text-lg w-5"></i>
              <span>报修记录</span>
            </button>
            
            <button 
              @click="router.push('/user-dashboard')"
              :class="getMenuClass('profile')"
            >
              <i class="fa-solid fa-user-circle text-lg w-5"></i>
              <span>我的</span>
            </button>
          </div>
        </nav>

        <!-- Info Card in Sidebar -->
        <div class="mx-6 mb-6 p-4 bg-gradient-to-br from-blue-50 to-indigo-50 rounded-lg border border-blue-200">
          <p class="text-sm text-gray-700 flex items-center gap-2 mb-2">
            <i class="fa-solid fa-info-circle text-blue-600"></i>
            <span class="font-semibold">使用提示</span>
          </p>
          <p class="text-xs text-gray-600 leading-relaxed">点击地图扫码骑行，追踪订单进度，及时报修异常单车。</p>
        </div>
      </aside>

      <!-- Main Content Area -->
      <main class="flex-1 overflow-y-auto bg-gray-50 relative h-full">
        <slot></slot>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const getMenuClass = (path: string) => {
  const isActive = route.path === `/${path}` || route.path === '/user-dashboard' && path === 'home'
  return [
    'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
    isActive
      ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm'
      : 'text-gray-700 hover:bg-gray-50'
  ]
}

const logout = () => {
  auth.clear()
  router.push('/login')
}
</script>
