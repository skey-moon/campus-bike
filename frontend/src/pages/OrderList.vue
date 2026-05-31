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
            <h1 class="text-xl font-bold text-gray-800">{{ auth.currentUser?.role === 'admin' ? '订单管理' : '我的订单' }}</h1>
          </div>
        </div>
      </div>
    </header>

    <main class="flex-1 overflow-y-auto" :class="isEmbedded ? 'w-full' : 'max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6'">
      <div class="bg-white rounded-xl shadow-sm p-4 mb-6">
        <div class="grid grid-cols-1 md:grid-cols-3 gap-4">
          <select
            v-model="statusFilter"
            class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
          >
            <option value="all">全部状态</option>
            <option value="active">进行中</option>
            <option value="completed">已完成</option>
            <option value="cancelled">已取消</option>
          </select>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">开始日期</label>
            <input
              v-model="dateRange.start"
              type="date"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">结束日期</label>
            <input
              v-model="dateRange.end"
              type="date"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
            />
          </div>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm overflow-hidden">
        <div v-if="filteredOrders.length === 0" class="text-center py-12 text-gray-500">
          <i class="fa-solid fa-clipboard-list text-4xl mb-2"></i>
          <p>暂无订单记录</p>
          <button
            v-if="auth.currentUser?.role !== 'admin'"
            class="mt-4 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition duration-200"
            @click="props.isEmbedded ? emit('navigate', 'bikeList') : router.push('/bike-list')"
            type="button"
          >
            立即租车
          </button>
        </div>

        <div v-else class="overflow-x-auto">
          <table class="min-w-full">
            <thead class="bg-gray-50">
              <tr>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">订单编号</th>
                <th
                  v-if="auth.currentUser?.role === 'admin'"
                  scope="col"
                  class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                >
                  用户账号
                </th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">单车编号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">车辆型号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">开始时间</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">结束时间</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">时长</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">费用（元）</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">订单状态</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">支付状态</th>
                <th
                  v-if="auth.currentUser?.role !== 'admin'"
                  scope="col"
                  class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                >
                  操作
                </th>
                <th
                  v-else
                  scope="col"
                  class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider"
                >
                  操作
                </th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="order in filteredOrders" :key="order.id" class="hover:bg-gray-50 transition duration-150">
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ order.id }}</td>
                <td v-if="auth.currentUser?.role === 'admin'" class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.username || order.userId }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.bikeCode || order.bikeId }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.bikeModel || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ formatDate(order.startTime) }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.endTime ? formatDate(order.endTime) : '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ order.duration ? formatDuration(order.duration) : '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium text-gray-900">{{ order.cost || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full" :class="getStatusInfo(order.status).className">
                    {{ getStatusInfo(order.status).text }}
                  </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span
                    class="px-2 inline-flex text-xs leading-5 font-semibold rounded-full"
                    :class="getPaymentStatusInfo(order.paymentStatus).className"
                  >
                    {{ getPaymentStatusInfo(order.paymentStatus).text }}
                  </span>
                </td>
                <td v-if="auth.currentUser?.role !== 'admin'" class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button
                    v-if="order.status === 'active'"
                    class="text-blue-600 hover:text-blue-900 transition duration-200"
                    @click="handleReturn(order)"
                    type="button"
                  >
                    还车
                  </button>
                  <button
                    v-else-if="order.status === 'completed' && order.paymentStatus === 'pending' && order.cost && order.cost > 0"
                    class="text-green-600 hover:text-green-900 transition duration-200"
                    @click="goPay(order.id)"
                    type="button"
                  >
                    支付
                  </button>
                  <button
                    v-else-if="order.status === 'completed'"
                    class="text-red-600 hover:text-red-900 transition duration-200"
                    @click="handleDelete(order.id)"
                    type="button"
                  >
                    删除
                  </button>
                  <span v-else>-</span>
                </td>

                <td v-else class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button
                    v-if="order.status === 'active'"
                    class="text-red-600 hover:text-red-900 transition duration-200"
                    @click="adminForceReturn(order.id)"
                    type="button"
                  >
                    强制还车
                  </button>
                  <span v-else>-</span>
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
import { api, formatDate, formatDuration } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Order, OrderPaymentStatus, OrderStatus } from '@/types'

const props = defineProps<{ isEmbedded?: boolean }>()

const emit = defineEmits<{
  (e: 'navigate', module: string, params?: Record<string, any>): void
}>()

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const orders = ref<Order[]>([])
const loading = ref(true)
const statusFilter = ref<string>('all')
const dateRange = reactive<{ start: string; end: string }>({
  start: new Date(new Date().setMonth(new Date().getMonth() - 1)).toISOString().split('T')[0],
  end: new Date().toISOString().split('T')[0]
})

const filteredOrders = computed(() => {
  let result = [...orders.value]

  if (statusFilter.value !== 'all') {
    result = result.filter((o) => o.status === (statusFilter.value as OrderStatus))
  }

  const startDate = new Date(dateRange.start)
  const endDate = new Date(dateRange.end)
  endDate.setHours(23, 59, 59, 999)

  result = result.filter((o) => {
    const d = o.endTime ? new Date(o.endTime) : new Date(o.startTime)
    return d >= startDate && d <= endDate
  })

  return result
})

const getStatusInfo = (status: OrderStatus) => {
  switch (status) {
    case 'active':
      return { text: '进行中', className: 'bg-blue-100 text-blue-800' }
    case 'completed':
      return { text: '已完成', className: 'bg-green-100 text-green-800' }
    case 'cancelled':
      return { text: '已取消', className: 'bg-red-100 text-red-800' }
    default:
      return { text: '未知', className: 'bg-gray-100 text-gray-800' }
  }
}

const getPaymentStatusInfo = (status: OrderPaymentStatus) => {
  switch (status) {
    case 'pending':
      return { text: '待支付', className: 'bg-amber-100 text-amber-800' }
    case 'paid':
      return { text: '已支付', className: 'bg-green-100 text-green-800' }
    case 'failed':
      return { text: '支付失败', className: 'bg-red-100 text-red-800' }
    default:
      return { text: '未知', className: 'bg-gray-100 text-gray-800' }
  }
}

const goPay = (orderId: number) => router.push(`/payment/${orderId}`)

const handleReturn = async (order: Order) => {
  if (!window.confirm('确认结束本次骑行并还车提现吗？')) return
  try {
    // 使用租车时位置或默认位置
    const endLocation = {
      latitude: order.startLocation?.latitude || 39.9042,
      longitude: order.startLocation?.longitude || 116.4074
    }
    await api.completeOrder(order.id, endLocation)
    alert('已还车并完成结算，可前往支付')
    await loadOrders()
  } catch (e: any) {
    alert(e?.message || '还车失败，请稍后重试')
  }
}

const handleDelete = async (orderId: number) => {
  if (!window.confirm('确定要删除该订单记录吗？')) return
  try {
    await api.deleteOrder(orderId)
    alert('已删除订单记录')
    await loadOrders()
  } catch (e: any) {
    alert(e?.message || '删除失败，请稍后重试')
  }
}

const loadOrders = async () => {
  if (!auth.currentUser) return
  loading.value = true
  try {
    const list = auth.currentUser.role === 'admin' ? await api.getOrders() : await api.getOrders(auth.currentUser.id)

    list.sort((a, b) => {
      const dateA = a.endTime ? new Date(a.endTime) : new Date(a.startTime)
      const dateB = b.endTime ? new Date(b.endTime) : new Date(b.startTime)
      return dateB.getTime() - dateA.getTime()
    })

    orders.value = list
  } catch {
    alert('加载订单列表失败')
  } finally {
    loading.value = false
  }
}

const adminForceReturn = async (orderId: number) => {
  if (!window.confirm('确定要强制结束该订单并还车吗？')) return
  try {
    const endLocation = { latitude: 39.9042, longitude: 116.4074 }
    await api.adminCompleteOrder(orderId, endLocation)
    alert('已强制还车')
    await loadOrders()
  } catch (e: any) {
    alert(e?.message || '操作失败，请稍后重试')
  }
}

onMounted(async () => {
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadOrders()
  
  // 如果从支付页面返回，显示提示
  const urlParams = new URLSearchParams(window.location.search)
  if (urlParams.get('fromPayment') === 'success') {
    // 清除 URL 参数
    window.history.replaceState({}, '', window.location.pathname)
  }
})
</script>
