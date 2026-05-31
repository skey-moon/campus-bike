<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 flex flex-col">
    <!-- Unified Header -->
    <header class="bg-white border-b border-gray-200 sticky top-0 z-40">
      <div class="flex items-center justify-between h-16 px-6">
        <div class="flex items-center gap-4">
          <div class="flex items-center gap-2">
            <i class="fa-solid fa-bicycle text-blue-600 text-2xl"></i>
            <h1 class="text-xl font-bold text-gray-900">校园单车管理</h1>
          </div>
          <div v-if="showBackBtn" class="pl-4 border-l border-gray-200">
            <button @click="goBack" class="flex items-center gap-2 text-gray-600 hover:text-blue-600 transition-colors font-medium">
              <i class="fa-solid fa-arrow-left"></i>
              返回
            </button>
          </div>
        </div>
        <div class="flex items-center gap-6">
          <div class="text-sm text-gray-600">
            <span class="font-semibold">{{ auth.currentUser?.name }}</span>
          </div>
          <button @click="logout" class="flex items-center gap-2 bg-red-50 text-red-600 hover:bg-red-100 px-4 py-2 rounded-lg transition-colors font-medium">
            <i class="fa-solid fa-sign-out-alt"></i>
            退出
          </button>
        </div>
      </div>
    </header>

    <!-- Main Layout: Sidebar + Content -->
    <div class="flex flex-1 overflow-hidden">
      <!-- Dark Sidebar -->
      <aside class="w-64 bg-slate-800 text-white flex flex-col shadow-xl">
        <!-- Logo Area -->
        <div class="h-16 flex items-center px-6 bg-slate-900 border-b border-slate-700">
          <i class="fa-solid fa-bicycle text-blue-400 text-2xl mr-3"></i>
          <span class="text-lg font-bold tracking-wide">CampusBike</span>
        </div>

        <nav class="flex-1 py-6 px-3 space-y-1 overflow-y-auto">
          <button 
            @click="currentModule = 'dashboard'"
            :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'dashboard' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-chart-line w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>仪表盘</span>
          </button>
          
          <div class="pt-4 pb-2 px-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">业务管理</div>
          
          <button 
            @click="go('/bike-list'); currentModule = 'bike'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'bike' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-bicycle w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>单车管理</span>
          </button>
          <button 
            @click="go('/order-list'); currentModule = 'order'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'order' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-receipt w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>订单管理</span>
          </button>
          <button 
            @click="go('/maintenance-list'); currentModule = 'maint'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'maint' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-wrench w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>运维管理</span>
          </button>

          <div class="pt-4 pb-2 px-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">监控</div>

          <button 
            @click="go('/bike-map'); currentModule = 'map'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'map' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-map w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>实时地图</span>
          </button>
          <button 
            @click="go('/geofences'); currentModule = 'geofence'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'geofence'
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50'
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-draw-polygon w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>电子围栏</span>
          </button>

          <div class="pt-4 pb-2 px-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">系统</div>

          <button 
            @click="currentModule = 'users'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'users' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-users w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>用户管理</span>
          </button>

          <div class="pt-4 pb-2 px-4 text-xs font-semibold text-slate-500 uppercase tracking-wider">账号</div>

          <button 
            @click="go('/profile'); currentModule = 'profile'"
             :class="[
              'w-full flex items-center px-4 py-3 rounded-lg text-sm font-medium transition-all duration-200 group',
              currentModule === 'profile' 
                ? 'bg-blue-600 text-white shadow-lg shadow-blue-900/50' 
                : 'text-slate-300 hover:bg-slate-700 hover:text-white'
            ]"
          >
            <i class="fa-solid fa-user-circle w-6 text-center text-lg opacity-80 group-hover:opacity-100 transition-opacity"></i>
            <span>我的</span>
          </button>
        </nav>

        <!-- User Profile (Bottom) -->
        <div class="p-4 bg-slate-900 border-t border-slate-700">
          <div class="flex items-center gap-3">
             <div class="w-10 h-10 rounded-full bg-blue-500 flex items-center justify-center text-white font-bold">
                {{ auth.currentUser?.name?.charAt(0) || 'A' }}
             </div>
             <div class="overflow-hidden">
                <p class="text-sm font-medium text-white truncate">{{ auth.currentUser?.name }}</p>
                <p class="text-xs text-slate-400 truncate">管理员</p>
             </div>
             <button @click="logout" class="ml-auto text-slate-400 hover:text-white transition-colors">
                <i class="fa-solid fa-right-from-bracket"></i>
             </button>
          </div>
        </div>
      </aside>

      <!-- Main Content Area -->
      <main class="flex-1 bg-gray-100 p-0 overflow-y-auto w-full relative">
        <!-- Top Navbar in Main Content (Search/Notifs) - mimicking the dashboard style -->
        <header class="bg-white h-16 shadow-sm px-8 flex items-center justify-between sticky top-0 z-30">
           <h2 class="text-xl font-bold text-gray-800 tracking-tight">
             {{ currentModule === 'dashboard' ? '仪表盘' : '管理中心' }}
           </h2>
           <div class="flex items-center gap-4">
              <button class="w-10 h-10 rounded-full bg-gray-50 flex items-center justify-center text-gray-500 hover:bg-gray-100 hover:text-blue-600 transition-all relative">
                <i class="fa-solid fa-bell"></i>
                <span class="absolute top-2 right-2 w-2 h-2 bg-red-500 rounded-full border-2 border-white"></span>
              </button>
           </div>
        </header>

        <div v-if="loading" class="h-[calc(100vh-4rem)] flex items-center justify-center">
          <div class="text-center">
            <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
            <p class="text-xl text-gray-600 font-semibold">加载仪表盘...</p>
          </div>
        </div>
        
        <template v-else>
          <!-- User Management Module -->
          <UserManagement v-if="currentModule === 'users'" />
          
          <!-- Dashboard Module -->
          <div v-else class="p-8 space-y-8">
            <!-- Key Metrics Grid -->
            <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
              <div class="bg-white rounded-lg p-6 shadow-sm border-l-4 border-blue-500 hover:shadow-md transition-shadow">
                <div class="flex justify-between items-start">
                  <div>
                    <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">单车总数</h3>
                    <div class="flex items-baseline">
                      <span class="text-3xl font-extrabold text-gray-900">{{ stats?.totalBikes ?? 0 }}</span>
                      <span class="ml-2 text-sm text-green-500 font-semibold"><i class="fa-solid fa-arrow-up"></i> 12%</span>
                    </div>
                  </div>
                  <div class="p-3 bg-blue-500 text-white rounded-lg shadow-blue-200 shadow-md">
                     <i class="fa-solid fa-bicycle text-xl"></i>
                  </div>
                </div>
              </div>

              <div class="bg-white rounded-lg p-6 shadow-sm border-l-4 border-green-500 hover:shadow-md transition-shadow">
                <div class="flex justify-between items-start">
                  <div>
                    <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">可用车辆</h3>
                    <div class="flex items-baseline">
                      <span class="text-3xl font-extrabold text-gray-900">{{ stats?.availableBikes ?? 0 }}</span>
                      <span class="ml-2 text-sm text-gray-500 font-semibold">Ready</span>
                    </div>
                  </div>
                  <div class="p-3 bg-green-500 text-white rounded-lg shadow-green-200 shadow-md">
                     <i class="fa-solid fa-check text-xl"></i>
                  </div>
                </div>
              </div>

              <div class="bg-white rounded-lg p-6 shadow-sm border-l-4 border-purple-500 hover:shadow-md transition-shadow">
                <div class="flex justify-between items-start">
                  <div>
                    <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">活跃订单</h3>
                    <div class="flex items-baseline">
                      <span class="text-3xl font-extrabold text-gray-900">{{ stats?.activeOrders ?? 0 }}</span>
                      <span class="ml-2 text-sm text-blue-500 font-semibold">Running</span>
                    </div>
                  </div>
                  <div class="p-3 bg-purple-500 text-white rounded-lg shadow-purple-200 shadow-md">
                     <i class="fa-solid fa-clock text-xl"></i>
                  </div>
                </div>
              </div>

              <div class="bg-white rounded-lg p-6 shadow-sm border-l-4 border-amber-500 hover:shadow-md transition-shadow">
                <div class="flex justify-between items-start">
                  <div>
                    <h3 class="text-xs font-bold text-gray-400 uppercase tracking-widest mb-1">总收入</h3>
                    <div class="flex items-baseline">
                      <span class="text-3xl font-extrabold text-gray-900">¥ {{ formatNumber(stats?.revenueTotal ?? 0) }}</span>
                    </div>
                  </div>
                  <div class="p-3 bg-amber-500 text-white rounded-lg shadow-amber-200 shadow-md">
                     <i class="fa-solid fa-yen-sign text-xl"></i>
                  </div>
                </div>
              </div>
            </div>

            <!-- Charts Section -->
            <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
               <!-- Main Chart (Revenue) -->
               <div class="lg:col-span-2 bg-white rounded-lg shadow-sm p-6 overflow-hidden">
                 <div class="flex items-center justify-between mb-6">
                    <h3 class="text-lg font-bold text-gray-800">收入趋势分析</h3>
                    <div class="flex gap-2">
                       <span class="px-3 py-1 bg-blue-50 text-blue-600 rounded text-xs font-medium">近7天</span>
                       <span class="px-3 py-1 hover:bg-gray-50 text-gray-500 rounded text-xs font-medium cursor-pointer">近30天</span>
                    </div>
                 </div>
                 <div class="h-80 w-full">
                    <!-- Custom Chart Implementation (Same data, better styling) -->
                     <svg class="w-full h-full" viewBox="0 0 800 300" role="img" aria-label="收入趋势">
                      <!-- Grid Lines -->
                      <g class="text-gray-100" stroke-dasharray="4,4">
                        <line x1="50" y1="250" x2="750" y2="250" stroke="currentColor" stroke-width="1" />
                        <line x1="50" y1="200" x2="750" y2="200" stroke="currentColor" stroke-width="1" />
                        <line x1="50" y1="150" x2="750" y2="150" stroke="currentColor" stroke-width="1" />
                        <line x1="50" y1="100" x2="750" y2="100" stroke="currentColor" stroke-width="1" />
                        <line x1="50" y1="50" x2="750" y2="50" stroke="currentColor" stroke-width="1" />
                      </g>
                      
                      <!-- Area Fill (Gradient simulation via opacity) -->
                      <path :d="revenueAreaPath" fill="rgba(59, 130, 246, 0.1)" />

                      <!-- Line -->
                      <polyline :points="revenuePolylineWide" fill="none" stroke="#3b82f6" stroke-width="3" stroke-linecap="round" stroke-linejoin="round" />
                      
                      <!-- Dots -->
                      <template v-for="p in revenuePointsWide" :key="p.key">
                        <circle :cx="p.x" :cy="p.y" r="4" fill="white" stroke="#3b82f6" stroke-width="2" class="hover:r-6 transition-all" />
                         <!-- Tooltip text (simplified) -->
                        <text :x="p.x" :y="p.y - 10" text-anchor="middle" font-size="10" fill="#64748b" class="opacity-0 hover:opacity-100 transition-opacity">¥{{p.value}}</text>
                      </template>

                      <!-- X Axis Labels -->
                      <template v-for="(l, i) in revenueLabelsWide" :key="l.key">
                         <text :x="l.x" y="275" text-anchor="middle" class="fill-gray-400" font-size="12" font-weight="500">{{ l.label }}</text>
                      </template>
                    </svg>
                 </div>
               </div>

               <!-- Side Panel (Donut Chart & Status) -->
               <div class="bg-white rounded-lg shadow-sm p-6 overflow-hidden flex flex-col">
                  <h3 class="text-lg font-bold text-gray-800 mb-6 font-mono">单车分布监控</h3>
                  <div class="flex-1 flex items-center justify-center relative">
                     <!-- Donut Chart -->
                     <svg width="220" height="220" viewBox="0 0 220 220">
                        <g transform="translate(110,110)">
                           <template v-for="seg in donutSegments" :key="seg.key">
                             <path :d="seg.path" fill="currentColor" :class="seg.className" />
                           </template>
                           <!-- Inner Circle for 'Donut' effect and Center Text -->
                           <circle r="70" fill="white" />
                           <text x="0" y="-5" text-anchor="middle" font-size="28" font-weight="bold" fill="#334155">{{ stats?.totalBikes ?? 0 }}</text>
                           <text x="0" y="20" text-anchor="middle" font-size="12" fill="#94a3b8">总车辆数</text>
                        </g>
                     </svg>
                  </div>
                  <div class="mt-6 space-y-3">
                     <div class="flex justify-between items-center text-sm">
                        <span class="flex items-center text-gray-600"><span class="w-3 h-3 rounded-full bg-green-500 mr-2"></span>可用</span>
                        <span class="font-bold text-gray-800">{{ stats?.availableBikes ?? 0 }}</span>
                     </div>
                     <div class="flex justify-between items-center text-sm">
                        <span class="flex items-center text-gray-600"><span class="w-3 h-3 rounded-full bg-blue-500 mr-2"></span>已租用</span>
                        <span class="font-bold text-gray-800">{{ stats?.rentedBikes ?? 0 }}</span>
                     </div>
                     <div class="flex justify-between items-center text-sm">
                        <span class="flex items-center text-gray-600"><span class="w-3 h-3 rounded-full bg-amber-500 mr-2"></span>维修/其它</span>
                        <span class="font-bold text-gray-800">{{ stats?.maintenanceBikes ?? 0 }}</span>
                     </div>
                  </div>
               </div>
            </div>

            <!-- Recent Activity / Maintenance List (Full Width Table) -->
            <div class="bg-white rounded-lg shadow-sm overflow-hidden">
               <div class="px-6 py-4 border-b border-gray-100 flex justify-between items-center bg-gray-50">
                  <h3 class="text-lg font-bold text-gray-800">最新报修请求</h3>
                  <button class="text-blue-600 text-sm hover:underline font-medium">查看所有报修 > </button>
               </div>
               <div class="overflow-x-auto">
                 <table class="w-full text-left border-collapse">
                    <thead>
                       <tr class="bg-gray-50 text-xs text-gray-500 uppercase tracking-wider">
                          <th class="px-6 py-4 font-semibold">报修ID</th>
                          <th class="px-6 py-4 font-semibold">单车编号</th>
                          <th class="px-6 py-4 font-semibold">用户</th>
                          <th class="px-6 py-4 font-semibold">描述</th>
                          <th class="px-6 py-4 font-semibold">状态</th>
                          <th class="px-6 py-4 font-semibold text-right">操作</th>
                       </tr>
                    </thead>
                    <tbody class="divide-y divide-gray-100">
                       <tr v-for="m in pendingMaintenances" :key="m.id" class="hover:bg-blue-50/50 transition-colors">
                          <td class="px-6 py-4 text-sm font-mono text-gray-600">#{{ m.id }}</td>
                          <td class="px-6 py-4 text-sm font-medium text-gray-900">Bike-{{ m.bikeId }}</td>
                          <td class="px-6 py-4 text-sm text-gray-600 flex items-center gap-2">
                             <div class="w-6 h-6 rounded-full bg-gray-200 flex items-center justify-center text-xs text-gray-500">U</div>
                             User-{{ m.userId }}
                          </td>
                          <td class="px-6 py-4 text-sm text-gray-600 max-w-xs truncate">{{ m.description }}</td>
                          <td class="px-6 py-4">
                             <span class="px-2 py-1 rounded text-xs font-semibold bg-amber-100 text-amber-700">待处理</span>
                          </td>
                          <td class="px-6 py-4 text-right">
                             <button @click="go('/maintenance-list')" class="text-blue-600 hover:text-blue-800 text-sm font-medium">处理</button>
                          </td>
                       </tr>
                       <tr v-if="pendingMaintenances.length === 0">
                          <td colspan="6" class="px-6 py-12 text-center text-gray-400">
                             <p>暂无待处理报修</p>
                          </td>
                       </tr>
                    </tbody>
                 </table>
               </div>
            </div>

          </div>
        </template>
      </main>
    </div>
  </div>
</template>





<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Maintenance, Statistics } from '@/types'
import UserManagement from '@/pages/UserManagement.vue'

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const loading = ref(true)
const stats = ref<Statistics | null>(null)
const pendingMaintenances = ref<Maintenance[]>([])
const currentModule = ref('dashboard')
const showBackBtn = ref(false)

type RevenuePoint = { key: string; x: number; y: number; value?: number }
type RevenueLabel = { key: string; x: number; label: string }
type RevenueDatum = { date: string; revenue: number }

const revenueData = ref<RevenueDatum[]>([])

const go = (path: string) => router.push(path)
const goBack = () => router.back()
const logout = () => {
  auth.clear()
  router.push('/login')
}

onMounted(async () => {
  loading.value = true
  try {
    stats.value = await api.getStatistics()

    const trend: RevenueDatum[] = []
    for (let i = 6; i >= 0; i--) {
      const date = new Date()
      date.setDate(date.getDate() - i)
      const dateStr = date.toISOString().split('T')[0]
      const revenue = Math.floor(Math.random() * 200) + 50
      trend.push({ date: dateStr.substring(5), revenue })
    }
    revenueData.value = trend

    const maints = await api.getMaintenances()
    pendingMaintenances.value = maints
      .filter((m) => m.status === 'pending')
      .sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      .slice(0, 5)
  } finally {
    loading.value = false
  }
})

const formatNumber = (num: number) => {
  return new Intl.NumberFormat('zh-CN').format(num)
}

const formatShort = (dateString?: string) => {
  if (!dateString) return '-'
  const date = new Date(dateString)
  return new Intl.DateTimeFormat('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(date)
}

const donutSegments = computed(() => {
  const available = stats.value?.availableBikes ?? 0
  const rented = stats.value?.rentedBikes ?? 0
  const maintenance = stats.value?.maintenanceBikes ?? 0
  const total = Math.max(available + rented + maintenance, 1)

  const parts = [
    { key: 'available', value: available, className: 'text-green-500' },
    { key: 'rented', value: rented, className: 'text-blue-500' },
    { key: 'maintenance', value: maintenance, className: 'text-amber-500' }
  ]

  const rOuter = 90
  const rInner = 60

  let start = -Math.PI / 2

  const toXY = (r: number, angle: number) => ({ x: Math.cos(angle) * r, y: Math.sin(angle) * r })
  const arc = (r: number, a0: number, a1: number, largeArcFlag: number, sweep: number) => {
    const p0 = toXY(r, a0)
    const p1 = toXY(r, a1)
    return `A ${r} ${r} 0 ${largeArcFlag} ${sweep} ${p1.x} ${p1.y}`
  }

  return parts
    .filter((p) => p.value > 0)
    .map((p) => {
      const angle = (p.value / total) * Math.PI * 2
      const end = start + angle
      const large = angle > Math.PI ? 1 : 0

      const o0 = toXY(rOuter, start)
      const i1 = toXY(rInner, start)

      const d = [
        `M ${o0.x} ${o0.y}`,
        arc(rOuter, start, end, large, 1),
        `L ${Math.cos(end) * rInner} ${Math.sin(end) * rInner}`,
        arc(rInner, end, start, large, 0),
        `Z`
      ].join(' ')

      start = end
      return { key: p.key, path: d, className: p.className }
    })
})

const revenuePolyline = computed(() => {
  const data = revenueData.value
  if (!data.length) return ''

  const left = 40
  const right = 580
  const top = 40
  const bottom = 200

  const max = Math.max(...data.map((d) => d.revenue), 1)
  const min = Math.min(...data.map((d) => d.revenue), 0)
  const range = Math.max(max - min, 1)

  return data
    .map((d, i) => {
      const x = left + (i / (data.length - 1)) * (right - left)
      const y = bottom - ((d.revenue - min) / range) * (bottom - top)
      return `${x},${y}`
    })
    .join(' ')
})

const revenuePoints = computed<RevenuePoint[]>(() => {
  const data = revenueData.value
  if (!data.length) return []

  const left = 40
  const right = 580
  const top = 40
  const bottom = 200

  const max = Math.max(...data.map((d) => d.revenue), 1)
  const min = Math.min(...data.map((d) => d.revenue), 0)
  const range = Math.max(max - min, 1)

  return data.map((d, i) => {
    const x = left + (i / (data.length - 1)) * (right - left)
    const y = bottom - ((d.revenue - min) / range) * (bottom - top)
    return { key: `${d.date}-${d.revenue}`, x, y, value: d.revenue }
  })
})

const revenueLabels = computed<RevenueLabel[]>(() => {
  const data = revenueData.value
  if (!data.length) return []
  const left = 40
  const right = 580
  return data.map((d, i) => {
    const x = left + (i / (data.length - 1)) * (right - left)
    return { key: d.date, x, label: d.date }
  })
})

const revenuePolylineWide = computed(() => {
  const data = revenueData.value
  if (!data.length) return ''

  // SVG viewBox 0 0 800 300
  // Margins: left 50, right 750, top 50, bottom 250
  const left = 50
  const right = 750
  const top = 50
  const bottom = 250

  const max = Math.max(...data.map((d) => d.revenue), 1)
  const min = Math.min(...data.map((d) => d.revenue), 0)
  const range = Math.max(max - min, 1)

  return data
    .map((d, i) => {
      const x = left + (i / (data.length - 1)) * (right - left)
      const y = bottom - ((d.revenue - min) / range) * (bottom - top)
      return `${x},${y}`
    })
    .join(' ')
})

const revenueAreaPath = computed(() => {
  const data = revenueData.value
  if (!data.length) return ''

  const left = 50
  const right = 750
  const top = 50
  const bottom = 250

  const max = Math.max(...data.map((d) => d.revenue), 1)
  const min = Math.min(...data.map((d) => d.revenue), 0)
  const range = Math.max(max - min, 1)

  const points = data
    .map((d, i) => {
      const x = left + (i / (data.length - 1)) * (right - left)
      const y = bottom - ((d.revenue - min) / range) * (bottom - top)
      return `${x},${y}`
    })
    .join(' ')
  
  return `M ${left},${bottom} L ${points} L ${right},${bottom} Z`
})

const revenuePointsWide = computed<RevenuePoint[]>(() => {
  const data = revenueData.value
  if (!data.length) return []

  const left = 50
  const right = 750
  const top = 50
  const bottom = 250

  const max = Math.max(...data.map((d) => d.revenue), 1)
  const min = Math.min(...data.map((d) => d.revenue), 0)
  const range = Math.max(max - min, 1)

  return data.map((d, i) => {
    const x = left + (i / (data.length - 1)) * (right - left)
    const y = bottom - ((d.revenue - min) / range) * (bottom - top)
    return { key: `${d.date}-${d.revenue}`, x, y, value: d.revenue }
  })
})

const revenueLabelsWide = computed<RevenueLabel[]>(() => {
  const data = revenueData.value
  if (!data.length) return []
  const left = 50
  const right = 750
  return data.map((d, i) => {
    const x = left + (i / (data.length - 1)) * (right - left)
    return { key: d.date, x, label: d.date }
  })
})
</script>
