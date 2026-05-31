<template>
  <div v-if="loading" class="flex items-center justify-center bg-gray-50" :class="isEmbedded ? 'w-full h-full' : 'min-h-screen'">
    <div class="text-center">
      <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
      <p class="text-xl text-gray-600">加载中...</p>
    </div>
  </div>

  <div v-else class="bg-gray-50" :class="isEmbedded ? 'w-full h-full flex flex-col overflow-hidden' : 'min-h-screen'">
    <header v-if="!isEmbedded" class="bg-white shadow-md">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <button class="mr-2" @click="router.back()">
              <i class="fa-solid fa-arrow-left text-gray-600"></i>
            </button>
            <h1 class="text-xl font-bold text-gray-800">{{ auth.currentUser?.role === 'admin' ? '运维管理' : '我的报修' }}</h1>
          </div>
          <div v-if="auth.currentUser?.role !== 'admin'" class="flex items-center">
            <button
              class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition duration-200 flex items-center"
              type="button"
              @click="showReportForm = !showReportForm"
            >
              <i class="fa-solid fa-plus mr-2"></i>
              申请报修
            </button>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 overflow-y-auto" :class="isEmbedded ? 'w-full' : 'max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6'">
      <div v-if="isEmbedded && auth.currentUser?.role !== 'admin'" class="flex justify-end mb-4">
        <button
          class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition duration-200 flex items-center"
          type="button"
          @click="showReportForm = !showReportForm"
        >
          <i class="fa-solid fa-plus mr-2"></i>
          申请报修
        </button>
      </div>

      <div v-if="auth.currentUser?.role !== 'admin' && showReportForm" class="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h2 class="text-lg font-semibold text-gray-800 mb-4">申请报修</h2>
        <form class="space-y-4" @submit.prevent="submitMaintenance">
          <div>
            <label for="bikeId" class="block text-sm font-medium text-gray-700 mb-1">单车编号 <span class="text-red-500">*</span></label>
            <select
              id="bikeId"
              v-model="newMaintenance.bikeId"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
            >
              <option value="">请选择单车</option>
              <option v-for="bike in reportableBikes" :key="bike.id" :value="String(bike.id)">
                {{ bike.bikeCode }} - {{ bike.model }}
              </option>
            </select>
          </div>

          <div>
            <label for="description" class="block text-sm font-medium text-gray-700 mb-1">故障描述 <span class="text-red-500">*</span></label>
            <textarea
              id="description"
              v-model="newMaintenance.description"
              rows="4"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
              placeholder="请详细描述单车的故障情况..."
            ></textarea>
          </div>

          <div class="flex space-x-4">
            <button type="submit" class="px-6 py-2 bg-blue-600 hover:bg-blue-700 text-white rounded-lg transition duration-200">提交</button>
            <button
              type="button"
              class="px-6 py-2 bg-gray-200 hover:bg-gray-300 text-gray-800 rounded-lg transition duration-200"
              @click="cancelReport"
            >
              取消
            </button>
          </div>
        </form>
      </div>

      <div class="bg-white rounded-xl shadow-sm p-4 mb-6">
        <div class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <select
            v-model="statusFilter"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
          >
            <option value="all">全部状态</option>
            <option value="pending">待处理</option>
            <option value="processing">处理中</option>
            <option value="completed">已完成</option>
          </select>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm overflow-hidden">
        <div v-if="filteredMaintenances.length === 0" class="text-center py-12 text-gray-500">
          <i class="fa-solid fa-tools text-4xl mb-2"></i>
          <p>暂无报修记录</p>
          <button
            v-if="auth.currentUser?.role !== 'admin'"
            class="mt-4 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition duration-200"
            type="button"
            @click="showReportForm = true"
          >
            申请报修
          </button>
        </div>

        <div v-else class="overflow-x-auto">
          <table class="min-w-full">
            <thead class="bg-gray-50">
              <tr>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">报修编号</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">用户ID</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">单车编号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">车辆型号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">故障描述</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">提交时间</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">更新时间</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">状态</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">备注</th>
                <th v-if="auth.currentUser?.role === 'admin'" scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="m in filteredMaintenances" :key="m.id" class="hover:bg-gray-50 transition duration-150">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ m.id }}</td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ m.userId }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ getBikeCode(m.bikeId) }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ getBikeModel(m.bikeId) }}</td>
                <td class="px-6 py-4 text-sm text-gray-500 max-w-xs">{{ m.description }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatDate(m.createdAt) }}</td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ m.updatedAt ? formatDate(m.updatedAt) : '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full" :class="getStatusInfo(m.status).className">
                    {{ getStatusInfo(m.status).text }}
                  </span>
                </td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 text-sm text-gray-500 max-w-xs">{{ m.remarks || '-' }}</td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <div class="flex space-x-2">
                    <button
                      v-if="m.status !== 'processing' && m.status !== 'completed'"
                      class="text-blue-600 hover:text-blue-900 transition duration-200"
                      type="button"
                      @click="processMaintenance(m.id, 'processing')"
                    >
                      开始处理
                    </button>
                    <button
                      v-if="m.status !== 'completed'"
                      class="text-green-600 hover:text-green-900 transition duration-200"
                      type="button"
                      @click="completeMaintenance(m.id)"
                    >
                      标记完成
                    </button>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api, formatDate } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Bike, Maintenance, MaintenanceStatus } from '@/types'

defineProps<{ isEmbedded?: boolean }>()

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const maintenances = ref<Maintenance[]>([])
const bikes = ref<Bike[]>([])
const loading = ref(true)
const statusFilter = ref<string>('all')
const showReportForm = ref(false)
const newMaintenance = reactive<{ bikeId: string; description: string }>({ bikeId: '', description: '' })

const reportableBikes = computed(() => bikes.value)

const filteredMaintenances = computed(() => {
  let result = [...maintenances.value]
  if (statusFilter.value !== 'all') {
    result = result.filter((m) => m.status === (statusFilter.value as MaintenanceStatus))
  }
  return result
})

const bikeIdToCode = computed(() => {
  const map = new Map<number, string>()
  for (const b of bikes.value) {
    map.set(b.id, b.bikeCode)
  }
  return map
})

const bikeIdToModel = computed(() => {
  const map = new Map<number, string>()
  for (const b of bikes.value) {
    map.set(b.id, b.model || '')
  }
  return map
})

const getBikeCode = (bikeId: number) => {
  return bikeIdToCode.value.get(bikeId) || String(bikeId)
}

const getBikeModel = (bikeId: number) => {
  return bikeIdToModel.value.get(bikeId) || '-'
}

const getStatusInfo = (status: MaintenanceStatus) => {
  switch (status) {
    case 'pending':
      return { text: '待处理', className: 'bg-amber-100 text-amber-800' }
    case 'processing':
      return { text: '处理中', className: 'bg-blue-100 text-blue-800' }
    case 'completed':
      return { text: '已完成', className: 'bg-green-100 text-green-800' }
    default:
      return { text: '未知', className: 'bg-gray-100 text-gray-800' }
  }
}

const loadData = async () => {
  if (!auth.currentUser) return
  loading.value = true
  try {
    if (auth.currentUser.role === 'admin') {
      const list = await api.getMaintenances()
      list.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      maintenances.value = list
      bikes.value = await api.getBikes()
    } else {
      const list = await api.getMaintenances(auth.currentUser.id)
      list.sort((a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
      maintenances.value = list
      bikes.value = await api.getBikes()
    }
  } catch {
    alert('加载报修记录失败')
  } finally {
    loading.value = false
  }
}

const cancelReport = () => {
  showReportForm.value = false
  newMaintenance.bikeId = ''
  newMaintenance.description = ''
}

const submitMaintenance = async () => {
  if (!newMaintenance.bikeId || !newMaintenance.description.trim()) {
    alert('请填写单车编号和报修描述')
    return
  }
  const bikeId = Number(newMaintenance.bikeId)
  if (!Number.isFinite(bikeId)) {
    alert('请选择正确的单车')
    return
  }

  try {
    await api.createMaintenance(bikeId, newMaintenance.description.trim())
    alert('报修申请提交成功')
    cancelReport()
    await loadData()
  } catch (e: any) {
    alert(e?.message || '提交失败，请稍后重试')
  }
}

const processMaintenance = async (id: number, status: MaintenanceStatus) => {
  try {
    await api.updateMaintenanceStatus(id, status)
    alert('报修状态更新成功')
    await loadData()
  } catch {
    alert('更新失败，请稍后重试')
  }
}

const completeMaintenance = async (id: number) => {
  const remarks = window.prompt('请输入处理结果：')
  if (remarks === null) return
  try {
    await api.updateMaintenanceStatus(id, 'completed', remarks)
    alert('报修状态更新成功')
    await loadData()
  } catch {
    alert('更新失败，请稍后重试')
  }
}

onMounted(async () => {
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadData()
})
</script>
