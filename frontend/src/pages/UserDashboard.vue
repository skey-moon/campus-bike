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
              @click="switchModule('home')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'home' 
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm' 
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-house text-lg w-5"></i>
              <span>首页</span>
            </button>
            <button 
              v-if="auth.currentUser?.role === 'admin'"
              @click="switchModule('map')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'map' 
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm' 
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-map text-lg w-5"></i>
              <span>单车地图</span>
            </button>

            <button 
              v-else
              @click="switchModule('bikeList')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'bikeList' 
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm' 
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-bicycle text-lg w-5"></i>
              <span>单车列表</span>
            </button>
            <button 
              @click="switchModule('order')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'order'
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm'
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-receipt text-lg w-5"></i>
              <span>我的订单</span>
            </button>
            <button 
              v-if="auth.currentUser?.role !== 'admin'"
              @click="switchModule('riding')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'riding'
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm'
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-stopwatch text-lg w-5"></i>
              <span>正在骑行</span>
            </button>
            <button 
              @click="switchModule('maint')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'maint'
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm'
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
            >
              <i class="fa-solid fa-wrench text-lg w-5"></i>
              <span>报修记录</span>
            </button>
            <button 
              @click="switchModule('profile')"
              :class="[
                'w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-all duration-200',
                currentModule === 'profile'
                  ? 'bg-gradient-to-r from-blue-50 to-blue-100 text-blue-700 border-l-4 border-blue-600 shadow-sm'
                  : 'text-gray-700 hover:bg-gray-50'
              ]"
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
        <!-- Sub-Module Views -->
        <div v-if="currentModule !== 'home'" class="w-full h-full">
          <component 
            :is="currentComponent" 
            :is-embedded="true" 
            v-bind="moduleParams"
            @navigate="handleNavigate"
          />
        </div>

        <!-- Home Dashboard View -->
        <div v-else class="p-8 h-full overflow-y-auto">
          <!-- Welcome Section -->
          <div class="mb-8">
            <h2 class="text-3xl font-bold text-gray-900 mb-2">欢迎回来！</h2>
            <p class="text-gray-600">管理您的骑行生活，享受绿色出行体验</p>
          </div>

          <!-- Quick Stats -->
          <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
            <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
              <div class="flex items-center justify-between">
                <div>
                  <p class="text-gray-600 text-sm font-medium mb-1">累计骑行距离</p>
                  <p class="text-3xl font-bold text-gray-900">--</p>
                  <p class="text-xs text-gray-500 mt-1">公里</p>
                </div>
                <div class="w-14 h-14 bg-gradient-to-br from-blue-100 to-blue-200 rounded-full flex items-center justify-center">
                  <i class="fa-solid fa-route text-blue-600 text-2xl"></i>
                </div>
              </div>
            </div>

            <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
              <div class="flex items-center justify-between">
                <div>
                  <p class="text-gray-600 text-sm font-medium mb-1">进行中的订单</p>
                  <p class="text-3xl font-bold text-gray-900">0</p>
                  <p class="text-xs text-gray-500 mt-1">个</p>
                </div>
                <div class="w-14 h-14 bg-gradient-to-br from-green-100 to-green-200 rounded-full flex items-center justify-center">
                  <i class="fa-solid fa-hourglass-start text-green-600 text-2xl"></i>
                </div>
              </div>
            </div>

            <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 hover:shadow-md transition-shadow">
              <div class="flex items-center justify-between">
                <div>
                  <p class="text-gray-600 text-sm font-medium mb-1">待处理报修</p>
                  <p class="text-3xl font-bold text-gray-900">0</p>
                  <p class="text-xs text-gray-500 mt-1">个</p>
                </div>
                <div class="w-14 h-14 bg-gradient-to-br from-amber-100 to-amber-200 rounded-full flex items-center justify-center">
                  <i class="fa-solid fa-exclamation-triangle text-amber-600 text-2xl"></i>
                </div>
              </div>
            </div>
          </div>

          <!-- Featured Actions -->
          <div class="bg-white rounded-xl shadow-sm border border-gray-100 overflow-hidden">
            <div class="bg-gradient-to-r from-blue-600 to-indigo-600 px-8 py-6 text-white text-center">
              <h3 class="text-xl font-bold">快速操作</h3>
              <p class="text-blue-100 text-sm mt-1">开始您的骑行之旅</p>
            </div>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-6 p-8">
              <button 
                v-if="auth.currentUser?.role === 'admin'"
                @click="switchModule('map')"
                class="group flex flex-col items-center justify-center p-8 bg-blue-50 rounded-lg hover:bg-blue-100 transition-all duration-200 border border-blue-100"
              >
                <i class="fa-solid fa-location-dot text-4xl text-blue-600 mb-3"></i>
                <h4 class="font-bold text-gray-900 text-lg">查找周边单车</h4>
                <p class="text-sm text-gray-600 mt-1">实时查看可用单车位置</p>
              </button>

              <button 
                v-else
                @click="switchModule('bikeList')"
                class="group flex flex-col items-center justify-center p-8 bg-blue-50 rounded-lg hover:bg-blue-100 transition-all duration-200 border border-blue-100"
              >
                <i class="fa-solid fa-bicycle text-4xl text-blue-600 mb-3"></i>
                <h4 class="font-bold text-gray-900 text-lg">选择单车租用</h4>
                <p class="text-sm text-gray-600 mt-1">查看可租用单车并下单</p>
              </button>
              <button 
                @click="switchModule('order')"
                class="group flex flex-col items-center justify-center p-8 bg-green-50 rounded-lg hover:bg-green-100 transition-all duration-200 border border-green-100"
              >
                <i class="fa-solid fa-list-check text-4xl text-green-600 mb-3"></i>
                <h4 class="font-bold text-gray-900 text-lg">查看我的订单</h4>
                <p class="text-sm text-gray-600 mt-1">管理进行中的骑行记录</p>
              </button>
            </div>
          </div>

        </div>
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import BikeMap from './BikeMap.vue'
import BikeList from './BikeList.vue'
import OrderList from './OrderList.vue'
import MaintenanceList from './MaintenanceList.vue'
import Profile from './Profile.vue'
import RidingStatus from './RidingStatus.vue'

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const currentModule = ref('home')
const moduleParams = ref<Record<string, any>>({})

const switchModule = (module: string) => {
  currentModule.value = module
  moduleParams.value = {}
}

const handleNavigate = (module: string, params: Record<string, any> = {}) => {
  currentModule.value = module
  moduleParams.value = params
}

const currentComponent = computed(() => {
  switch (currentModule.value) {
    case 'map': return BikeMap
    case 'bikeList': return BikeList
    case 'order': return OrderList
    case 'riding': return RidingStatus
    case 'maint': return MaintenanceList
    case 'profile': return Profile
    default: return null
  }
})

// const go = (path: string) => router.push(path) // Removed as we use internal state now
const goBack = () => router.back() // Kept for header if needed
const logout = () => {
  auth.clear()
  router.push('/login')
}
</script>
