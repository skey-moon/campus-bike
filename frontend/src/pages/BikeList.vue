<template>
  <div class="bg-gray-50" :class="isEmbedded ? 'w-full h-full flex flex-col overflow-hidden' : 'min-h-screen'">
    <div v-if="loading" class="flex items-center justify-center" :class="isEmbedded ? 'w-full h-full' : 'min-h-screen'">
      <div class="text-center">
        <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
        <p class="text-xl text-gray-600">加载中...</p>
      </div>
    </div>

    <template v-else>
    <header v-if="!isEmbedded" class="bg-white shadow-md">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <button class="mr-2" @click="router.back()">
              <i class="fa-solid fa-arrow-left text-gray-600"></i>
            </button>
            <h1 class="text-xl font-bold text-gray-800">
              {{ auth.currentUser?.role === 'admin' ? '单车管理' : '单车列表' }}
            </h1>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 overflow-y-auto" :class="isEmbedded ? 'w-full' : 'max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6'">
      <div class="bg-white rounded-xl shadow-sm p-4 mb-6">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <div class="relative">
            <span class="absolute inset-y-0 left-0 flex items-center pl-3 text-gray-400">
              <i class="fa-solid fa-search"></i>
            </span>
            <input
              v-model="searchQuery"
              type="text"
              placeholder="搜索单车编号或型号..."
              class="w-full pl-10 pr-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
            />
          </div>
          <select
            v-model="statusFilter"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
          >
            <option value="all">全部状态</option>
            <option value="available">可用</option>
            <option value="rented">已租用</option>
            <option value="maintenance">维修中</option>
            <option value="broken">故障</option>
          </select>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm overflow-hidden">
        <div v-if="filteredBikes.length === 0" class="text-center py-12 text-gray-500">
          <i class="fa-solid fa-bicycle text-4xl mb-2"></i>
          <p>暂无符合条件的单车</p>
        </div>
        <div v-else class="overflow-x-auto">
          <table class="min-w-full">
            <thead class="bg-gray-50">
              <tr>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">单车编号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">型号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">使用者</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">进行中订单</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">电量</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">位置</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">最近维护</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="bike in filteredBikes" :key="bike.id" class="hover:bg-gray-50 transition duration-150">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ bike.bikeCode }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ bike.model }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full" :class="getStatusInfo(bike.status).className">
                    {{ getStatusInfo(bike.status).text }}
                  </span>
                </td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  <span v-if="getUsageByBikeId(bike.id)?.activeUserId">
                    {{ getUsageByBikeId(bike.id)?.activeUserName || '-' }}（{{ getUsageByBikeId(bike.id)?.activeUsername || '-' }}）
                  </span>
                  <span v-else>-</span>
                </td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  <span v-if="getUsageByBikeId(bike.id)?.activeOrderId">{{ getUsageByBikeId(bike.id)?.activeOrderId }}</span>
                  <span v-else>-</span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm">
                  <span class="inline-flex items-center" :class="getBatteryClass(bike.batteryLevel)">
                    <i class="fa-solid mr-1" :class="getBatteryIcon(bike.batteryLevel)"></i>
                    {{ bike.batteryLevel }}%
                  </span>
                </td>
                <td class="px-6 py-4 text-sm text-gray-500 max-w-xs">
                  {{ formatLocation(bike.location) }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ bike.lastMaintenanceDate || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <div class="flex space-x-2">
                    <template v-if="auth.currentUser?.role === 'admin'">
                      <button
                        class="text-blue-600 hover:text-blue-900 transition duration-200"
                        @click="router.push('/bike-map?bikeId=' + bike.id)"
                        type="button"
                      >
                        <i class="fa-solid fa-map-marker-alt mr-1"></i> 查看地图
                      </button>
                      <select
                        class="text-sm border border-gray-300 rounded px-2 py-1 focus:outline-none focus:ring-1 focus:ring-blue-500"
                        :value="bike.status"
                        @change="(e) => handleUpdateStatus(bike.id, (e.target as HTMLSelectElement).value)"
                      >
                        <option value="available">可用</option>
                        <option value="rented">已租用</option>
                        <option value="maintenance">维修中</option>
                        <option value="broken">故障</option>
                      </select>
                    </template>

                    <template v-else>
                      <button
                        class="text-blue-600 hover:text-blue-900 transition duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
                        :disabled="bike.status !== 'available'"
                        @click="openRentModal(bike)"
                        type="button"
                      >
                        <i class="fa-solid fa-key mr-1"></i> {{ bike.status === 'available' ? '租用' : '不可租用' }}
                      </button>
                    </template>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
    </template>
  </div>

  <div v-if="rentModalOpen" class="fixed inset-0 z-50">
    <div class="absolute inset-0 bg-black/40" @click="closeRentModal"></div>
    <div class="absolute inset-0 flex items-center justify-center p-4">
      <div class="w-full max-w-lg bg-white rounded-xl shadow-lg overflow-hidden">
        <div class="px-5 py-4 border-b border-gray-100 flex items-center justify-between">
          <h2 class="text-base font-semibold text-gray-800">确认租车</h2>
          <button class="text-gray-400 hover:text-gray-600" type="button" @click="closeRentModal">
            <i class="fa-solid fa-xmark"></i>
          </button>
        </div>

        <div class="px-5 py-4 space-y-3 text-sm">
          <div class="grid grid-cols-3 gap-2">
            <div class="text-gray-500">单车编号</div>
            <div class="col-span-2 text-gray-800 font-medium">{{ rentBikeCandidate?.bikeCode || '-' }}</div>
          </div>
          <div class="grid grid-cols-3 gap-2">
            <div class="text-gray-500">型号</div>
            <div class="col-span-2 text-gray-800">{{ rentBikeCandidate?.model || '-' }}</div>
          </div>
          <div class="grid grid-cols-3 gap-2">
            <div class="text-gray-500">电量</div>
            <div class="col-span-2 text-gray-800">{{ rentBikeCandidate?.batteryLevel ?? '-' }}%</div>
          </div>
          <div class="grid grid-cols-3 gap-2">
            <div class="text-gray-500">位置</div>
            <div class="col-span-2 text-gray-800">{{ rentBikeCandidate ? formatLocation(rentBikeCandidate.location) : '-' }}</div>
          </div>
          <div class="grid grid-cols-3 gap-2 items-center">
            <div class="text-gray-500">租车时间</div>
            <div class="col-span-2">
              <input
                v-model="rentStartTime"
                type="datetime-local"
                class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
              />
              <p class="text-xs text-gray-400 mt-1">结算按 2 元/小时计算（向上取整）。</p>
            </div>
          </div>
        </div>

        <div class="px-5 py-4 border-t border-gray-100 flex justify-end gap-2">
          <button class="px-4 py-2 rounded-lg border border-gray-300 text-gray-700 hover:bg-gray-50" type="button" @click="closeRentModal">
            取消
          </button>
          <button
            class="px-4 py-2 rounded-lg bg-blue-600 text-white hover:bg-blue-700 disabled:opacity-50 disabled:cursor-not-allowed"
            type="button"
            :disabled="rentSubmitting || !rentBikeCandidate || rentBikeCandidate.status !== 'available'"
            @click="confirmRent"
          >
            {{ rentSubmitting ? '提交中...' : '确认租用' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Bike, BikeStatus, BikeUsage, Location } from '@/types'

const props = defineProps<{ isEmbedded?: boolean }>()

const emit = defineEmits<{
  (e: 'navigate', module: string, params?: Record<string, any>): void
}>()

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const bikes = ref<Bike[]>([])
const usage = ref<BikeUsage[]>([])
const loading = ref(true)
const searchQuery = ref('')
const statusFilter = ref<string>('all')

const rentModalOpen = ref(false)
const rentBikeCandidate = ref<Bike | null>(null)
const rentStartTime = ref('')
const rentSubmitting = ref(false)

const filteredBikes = computed(() => {
  let result = [...bikes.value]

  if (searchQuery.value.trim()) {
    const q = searchQuery.value.trim().toLowerCase()
    result = result.filter((bike) => bike.bikeCode.toLowerCase().includes(q) || (bike.model || '').toLowerCase().includes(q))
  }

  if (statusFilter.value !== 'all') {
    result = result.filter((bike) => bike.status === (statusFilter.value as BikeStatus))
  }
  return result
})

const formatLocation = (location: Location) => `${location.latitude.toFixed(4)}, ${location.longitude.toFixed(4)}`

const toDateTimeLocal = (d: Date) => {
  const pad = (n: number) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`
}

const openRentModal = (bike: Bike) => {
  if (bike.status !== 'available') return
  rentBikeCandidate.value = bike
  rentStartTime.value = toDateTimeLocal(new Date())
  rentModalOpen.value = true
}

const closeRentModal = () => {
  if (rentSubmitting.value) return
  rentModalOpen.value = false
  rentBikeCandidate.value = null
}

const getUsageByBikeId = (bikeId: number) => usage.value.find((u) => u.bike.id === bikeId)

const getStatusInfo = (status: BikeStatus) => {
  switch (status) {
    case 'available':
      return { text: '可用', className: 'bg-green-100 text-green-800' }
    case 'rented':
      return { text: '已租用', className: 'bg-blue-100 text-blue-800' }
    case 'maintenance':
      return { text: '维修中', className: 'bg-amber-100 text-amber-800' }
    case 'broken':
      return { text: '故障', className: 'bg-red-100 text-red-800' }
    default:
      return { text: '未知', className: 'bg-gray-100 text-gray-800' }
  }
}

const getBatteryClass = (level?: number) => {
  if (!level && level !== 0) return 'text-gray-400'
  if (level > 70) return 'text-green-500'
  if (level > 30) return 'text-amber-500'
  return 'text-red-500'
}

const getBatteryIcon = (level?: number) => {
  if (!level && level !== 0) return 'fa-battery-empty'
  if (level > 70) return 'fa-battery-full'
  if (level > 30) return 'fa-battery-half'
  return 'fa-battery-quarter'
}

const loadBikes = async () => {
  loading.value = true
  try {
    if (auth.currentUser?.role === 'admin') {
      usage.value = await api.getBikeUsage()
      bikes.value = usage.value.map((u) => u.bike)
    } else {
      usage.value = []
      bikes.value = await api.getBikes()
    }
  } catch {
    alert('加载单车列表失败')
  } finally {
    loading.value = false
  }
}

const confirmRent = async () => {
  const bike = rentBikeCandidate.value
  if (!bike) return
  try {
    rentSubmitting.value = true
    await api.createOrder(bike.id, { latitude: bike.location.latitude, longitude: bike.location.longitude }, rentStartTime.value)
    alert('已生成租车订单，可在“我的订单”查看')
    closeRentModal()
    await loadBikes()
  } catch (e: any) {
    alert(e?.message || '租用失败，请稍后重试')
  } finally {
    rentSubmitting.value = false
  }
}

const handleUpdateStatus = async (bikeId: number, newStatus: string) => {
  try {
    await api.updateBikeStatus(bikeId, newStatus as BikeStatus)
    await loadBikes()
    alert('单车状态更新成功')
  } catch {
    alert('更新失败，请稍后重试')
  }
}

onMounted(async () => {
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadBikes()
})
</script>
