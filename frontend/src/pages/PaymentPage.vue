<template>
  <div v-if="loading" class="min-h-screen flex items-center justify-center bg-gray-50">
    <div class="text-center">
      <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
      <p class="text-xl text-gray-600">加载中...</p>
    </div>
  </div>

  <div v-else-if="!order" class="min-h-screen flex items-center justify-center bg-gray-50">
    <div class="text-center">
      <i class="fa-solid fa-exclamation-circle text-5xl text-red-500 mb-4"></i>
      <p class="text-xl text-gray-600">订单不存在</p>
      <button
        class="mt-4 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition duration-200"
        type="button"
        @click="router.push('/user-dashboard')"
      >
        返回首页
      </button>
    </div>
  </div>

  <UserLayout v-else>
    <div class="max-w-2xl mx-auto px-8 py-8">
      <div
        v-if="showSuccessToast"
        class="fixed top-6 left-1/2 z-50 -translate-x-1/2 bg-green-600 text-white px-4 py-2 rounded-lg shadow-lg flex items-center gap-2"
      >
        <i class="fa-solid fa-circle-check"></i>
        <span>支付成功</span>
      </div>

      <div
        v-if="paymentError"
        class="fixed top-6 left-1/2 z-50 -translate-x-1/2 bg-red-600 text-white px-4 py-2 rounded-lg shadow-lg flex items-center gap-2"
      >
        <i class="fa-solid fa-circle-exclamation"></i>
        <span>{{ paymentError }}</span>
      </div>

      <!-- 调试信息 - 开发时可见 -->
      <div v-if="showDebug" class="bg-gray-100 border border-gray-300 rounded p-3 mb-4 text-xs">
        <p><strong>调试信息：</strong></p>
        <p>支付成功: {{ paymentSuccess }}</p>
        <p>处理中: {{ processingPayment }}</p>
        <p>显示提示: {{ showSuccessToast }}</p>
        <p>错误: {{ paymentError || '无' }}</p>
      </div>

      <div v-if="paymentSuccess" class="bg-white rounded-xl shadow-sm p-6 mb-6 animate-fadeIn">
        <div class="text-center mb-4">
          <div class="inline-flex items-center justify-center w-20 h-20 bg-green-100 rounded-full mb-4">
            <i class="fa-solid fa-circle-check text-4xl text-green-600"></i>
          </div>
          <h2 class="text-2xl font-bold text-gray-800 mb-2">支付成功！</h2>
          <p class="text-gray-600">订单已完成支付</p>
        </div>
        
        <div class="bg-gray-50 rounded-lg p-4 mb-4">
          <div class="flex items-center justify-between text-sm">
            <span class="text-gray-600">支付金额</span>
            <span class="text-xl font-bold text-red-600">￥{{ order?.cost || 0 }}</span>
          </div>
        </div>
        
        <button
          class="w-full bg-blue-600 hover:bg-blue-700 text-white px-4 py-3 rounded-lg transition duration-200 font-medium"
          type="button"
          @click="router.push('/order-list')"
        >
          <i class="fa-solid fa-arrow-left mr-2"></i>
          返回订单列表
        </button>
      </div>

      <div v-if="!paymentSuccess" class="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h2 class="text-lg font-semibold text-gray-800 mb-4">订单信息</h2>

        <div class="space-y-3">
          <div class="flex justify-between">
            <span class="text-gray-500">订单编号</span>
            <span class="font-medium text-gray-800">{{ order.id }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">单车编号</span>
            <span class="font-medium text-gray-800">{{ order.bikeCode || order.bikeId }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">车辆型号</span>
            <span class="font-medium text-gray-800">{{ order.bikeModel || '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">开始时间</span>
            <span class="font-medium text-gray-800">{{ formatDate(order.startTime) }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">结束时间</span>
            <span class="font-medium text-gray-800">{{ order.endTime ? formatDate(order.endTime) : '-' }}</span>
          </div>
          <div class="flex justify-between">
            <span class="text-gray-500">骑行时长</span>
            <span class="font-medium text-gray-800">{{ order.duration ? formatDuration(order.duration) : '-' }}</span>
          </div>

          <div class="pt-4 mt-4 border-t border-gray-200 flex justify-between">
            <span class="text-lg font-medium text-gray-800">应付金额</span>
            <span class="text-2xl font-bold text-red-600">¥{{ order.cost || 0 }}</span>
          </div>
        </div>
      </div>

      <div v-if="!paymentSuccess" class="bg-white rounded-xl shadow-sm p-6 mb-6">
        <h2 class="text-lg font-semibold text-gray-800 mb-4">支付方式</h2>

        <div class="space-y-4">
          <button
            class="w-full flex items-center p-4 border rounded-lg transition"
            :class="paymentMethod === 'wallet' ? 'border-emerald-400 bg-emerald-50' : 'border-gray-200 bg-white hover:bg-gray-50'"
            type="button"
            @click="paymentMethod = 'wallet'"
          >
            <div class="flex items-center justify-center w-12 h-12 bg-emerald-100 rounded-full mr-4">
              <i class="fa-solid fa-wallet text-2xl text-emerald-600"></i>
            </div>
            <div class="text-left">
              <div class="font-semibold text-gray-800">余额抵扣</div>
              <div class="text-sm text-gray-500">当前余额：¥{{ walletBalance.toFixed(2) }}</div>
              <div v-if="!walletEnough" class="text-xs text-red-500">余额不足，请先充值</div>
            </div>
            <i v-if="paymentMethod === 'wallet'" class="fa-solid fa-check-circle text-emerald-600 text-xl ml-auto"></i>
          </button>

          <button
            class="w-full flex items-center p-4 border rounded-lg transition"
            :class="paymentMethod === 'wechat' ? 'border-green-300 bg-green-50' : 'border-gray-200 bg-white hover:bg-gray-50'"
            type="button"
            @click="paymentMethod = 'wechat'"
          >
            <div class="flex items-center justify-center w-12 h-12 bg-green-100 rounded-full mr-4">
              <i class="fa-brands fa-weixin text-3xl text-green-600"></i>
            </div>
            <div class="text-left">
              <div class="font-semibold text-gray-800">微信支付</div>
              <div class="text-sm text-gray-500">安全便捷的在线支付</div>
            </div>
            <i v-if="paymentMethod === 'wechat'" class="fa-solid fa-check-circle text-green-600 text-xl ml-auto"></i>
          </button>
        </div>
      </div>

      <button
        v-if="!paymentSuccess"
        class="w-full py-3 rounded-lg font-medium transition duration-200"
        :disabled="processingPayment"
        :class="processingPayment ? 'bg-gray-300 text-gray-500 cursor-not-allowed' : 'bg-blue-600 hover:bg-blue-700 text-white'"
        type="button"
        @click="handlePayment"
      >
        <template v-if="processingPayment">
          <i class="fa-solid fa-spinner fa-spin mr-2"></i>
          支付处理中...
        </template>
        <template v-else>
          <i class="fa-solid fa-lock mr-2"></i>
          确认支付 ¥{{ order.cost || 0 }}
        </template>
      </button>
    </div>
  </UserLayout>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api, formatDate, formatDuration } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Order, PaymentMethod } from '@/types'
import UserLayout from '@/components/UserLayout.vue'

declare global {
  interface Window {
    wx?: any
  }
}

const route = useRoute()
const router = useRouter()

const auth = useAuthStore()
auth.hydrate()

const orderId = computed(() => Number(route.params.orderId))
const order = ref<Order | null>(null)
const loading = ref(true)
const paymentMethod = ref<PaymentMethod>('wechat')
const walletBalance = ref(0)
const processingPayment = ref(false)
const paymentSuccess = ref(false)
const showSuccessToast = ref(false)
const paymentError = ref<string | null>(null)
const showDebug = ref(true) // 开发调试开关，生产环境可改为 false

const walletEnough = computed(() => {
  if (!order.value) return false
  const cost = order.value.cost || 0
  return walletBalance.value >= cost
})

const loadOrder = async () => {
  if (!auth.currentUser || !Number.isFinite(orderId.value)) return

  loading.value = true
  try {
    const orders = await api.getOrders(auth.currentUser.id)
    const selected = orders.find((o) => o.id === orderId.value) || null
    if (!selected) {
      alert('未找到指定的订单')
      router.push('/order-list')
      return
    }
    order.value = selected
    if (selected.paymentStatus === 'paid') {
      paymentSuccess.value = true
      return
    }
  } catch {
    alert('加载订单信息失败')
    router.push('/order-list')
  } finally {
    loading.value = false
  }
}

const loadWallet = async () => {
  try {
    const result = await api.getWallet()
    walletBalance.value = result.balance || 0
    if (walletEnough.value) {
      paymentMethod.value = 'wallet'
    }
  } catch {
    walletBalance.value = 0
  }
}

const handlePayment = async () => {
  if (!order.value || !auth.currentUser || processingPayment.value) return
  
  console.log('[支付] 开始支付流程', { orderId: order.value.id, cost: order.value.cost })
  processingPayment.value = true
  paymentError.value = null

  try {
    if (paymentMethod.value === 'wallet' && !walletEnough.value) {
      paymentError.value = '余额不足，请先充值'
      processingPayment.value = false
      return
    }

    const result = await api.createPayment(order.value.id, order.value.cost || 0, paymentMethod.value)
    console.log('[支付] 创建支付成功', result)
    await completePayment(result)
  } catch (e: any) {
    console.error('[支付] 支付失败', e)
    paymentError.value = e?.message || '支付失败，请稍后重试'
    processingPayment.value = false
  }
}

const completePayment = async (result: any) => {
  try {
    console.log('[支付] 完成支付流程', result)
    
    if (paymentMethod.value === 'wechat' && result.wechatParams) {
      const wechatParams = result.wechatParams
      console.log('[支付] 微信支付参数', wechatParams)
      
      // 演示环境：直接确认支付成功
      console.log('[支付] 演示模式，直接确认支付')
      await api.confirmPaymentSuccess(order.value!.id, wechatParams.nonceStr)
      console.log('[支付] 确认支付成功')
    }

    // 支付成功 - 显示成功卡片与提示
    console.log('[支付] 设置支付成功状态')
    if (order.value) {
      order.value = { ...order.value, paymentStatus: 'paid' }
    }
    if (paymentMethod.value === 'wallet' && order.value) {
      const cost = order.value.cost || 0
      walletBalance.value = Math.max(0, walletBalance.value - cost)
      if (auth.currentUser) {
        auth.setUser({ ...auth.currentUser, balance: walletBalance.value })
      }
    }
    paymentSuccess.value = true
    showSuccessToast.value = true
    console.log('[支付] 支付成功，显示提示', { paymentSuccess: paymentSuccess.value, showSuccessToast: showSuccessToast.value })
    
    setTimeout(() => {
      showSuccessToast.value = false
      console.log('[支付] 隐藏提示条')
    }, 2000)
  } catch (e: any) {
    console.error('[支付] 确认支付失败', e)
    paymentError.value = e?.message || '支付确认失败，请联系客服'
  } finally {
    processingPayment.value = false
    console.log('[支付] 支付流程结束')
  }
}

onMounted(async () => {
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadOrder()
  await loadWallet()
})
</script>

<style scoped>
@keyframes fadeIn {
  from {
    opacity: 0;
    transform: scale(0.9);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

.animate-fadeIn {
  animation: fadeIn 0.3s ease-out;
}
</style>
