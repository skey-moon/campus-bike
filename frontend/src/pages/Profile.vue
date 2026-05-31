<template>
  <div v-if="loading" class="flex items-center justify-center bg-gray-50" :class="isEmbedded ? 'w-full h-full' : 'min-h-screen'">
    <div class="text-center">
      <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
      <p class="text-xl text-gray-600">加载中...</p>
    </div>
  </div>

  <div v-else class="bg-gray-50" :class="isEmbedded ? 'w-full h-full overflow-y-auto' : 'min-h-screen'">
    <header v-if="!isEmbedded" class="bg-white shadow-md">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <button class="mr-2" @click="router.back()">
              <i class="fa-solid fa-arrow-left text-gray-600"></i>
            </button>
            <h1 class="text-xl font-bold text-gray-800">我的资料</h1>
          </div>
        </div>
      </div>
    </header>

    <main class="overflow-y-auto" :class="isEmbedded ? 'w-full p-6' : 'max-w-4xl mx-auto px-4 sm:px-6 lg:px-8 py-8'">
      <!-- Profile Card -->
      <div class="bg-gradient-to-br from-blue-500 to-indigo-600 rounded-2xl shadow-lg p-8 mb-6 text-white">
        <div class="flex items-center gap-6">
          <div class="relative group">
            <div class="w-24 h-24 rounded-full bg-white/20 backdrop-blur-sm flex items-center justify-center text-3xl font-bold overflow-hidden border-4 border-white/30">
              <img v-if="profile.avatar" :src="profile.avatar" alt="avatar" class="w-full h-full object-cover" />
              <span v-else>{{ profile.name?.charAt(0) || 'U' }}</span>
            </div>
            <label class="absolute inset-0 flex items-center justify-center bg-black/40 rounded-full opacity-0 group-hover:opacity-100 transition-opacity cursor-pointer">
              <i class="fa-solid fa-camera text-white text-xl"></i>
              <input type="file" class="hidden" accept="image/*" @change="handleAvatarUpload" />
            </label>
          </div>
          <div class="flex-1">
            <h2 class="text-2xl font-bold mb-1">{{ profile.name }}</h2>
            <p class="text-blue-100 text-sm mb-2">@{{ profile.username }}</p>
            <div class="inline-flex items-center gap-2 bg-white/20 backdrop-blur-sm px-3 py-1 rounded-full text-sm">
              <i class="fa-solid" :class="profile.role === 'admin' ? 'fa-crown' : 'fa-user'"></i>
              <span>{{ profile.role === 'admin' ? '管理员' : '普通用户' }}</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Stats Cards -->
      <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-6">
        <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-semibold text-gray-600">今日消费</h3>
            <div class="w-10 h-10 bg-green-100 rounded-full flex items-center justify-center">
              <i class="fa-solid fa-calendar-day text-green-600"></i>
            </div>
          </div>
          <p class="text-3xl font-bold text-gray-900">¥{{ stats.todaySpent.toFixed(2) }}</p>
          <p class="text-xs text-gray-500 mt-1">{{ stats.todayOrders }} 笔订单</p>
        </div>

        <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <div class="flex items-center justify-between mb-4">
            <h3 class="text-sm font-semibold text-gray-600">本月消费</h3>
            <div class="w-10 h-10 bg-blue-100 rounded-full flex items-center justify-center">
              <i class="fa-solid fa-calendar-alt text-blue-600"></i>
            </div>
          </div>
          <p class="text-3xl font-bold text-gray-900">¥{{ stats.monthSpent.toFixed(2) }}</p>
          <p class="text-xs text-gray-500 mt-1">{{ stats.monthOrders }} 笔订单</p>
        </div>
      </div>

      <!-- Wallet Card -->
      <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100 mb-6">
        <div class="flex items-center justify-between mb-4">
          <h3 class="text-sm font-semibold text-gray-600">账户余额</h3>
          <div class="w-10 h-10 bg-emerald-100 rounded-full flex items-center justify-center">
            <i class="fa-solid fa-wallet text-emerald-600"></i>
          </div>
        </div>
        <div class="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
          <div>
            <p class="text-3xl font-bold text-gray-900">¥{{ walletBalance.toFixed(2) }}</p>
            <p class="text-xs text-gray-500 mt-1">用于抵扣骑行费用</p>
          </div>
          <div class="flex items-center gap-3">
            <input
              v-model="rechargeAmount"
              type="number"
              min="1"
              step="1"
              class="w-32 px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-emerald-500 focus:border-emerald-500 transition duration-200"
              placeholder="充值金额"
            />
            <button
              @click="handleRecharge"
              :disabled="rechargeLoading"
              class="bg-emerald-600 hover:bg-emerald-700 text-white px-4 py-2 rounded-lg font-medium transition duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              {{ rechargeLoading ? '充值中...' : '充值' }}
            </button>
          </div>
        </div>
      </div>

      <!-- Edit Form -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6">
        <h3 class="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
          <i class="fa-solid fa-user-edit text-blue-600"></i>
          编辑资料
        </h3>

        <div class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">姓名</label>
            <input
              v-model="profile.name"
              type="text"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
              placeholder="请输入姓名"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">学号/工号</label>
            <input
              v-model="profile.studentId"
              type="text"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
              placeholder="请输入学号或工号"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
            <input
              v-model="profile.phone"
              type="tel"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200"
              placeholder="请输入手机号"
            />
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">个性签名</label>
            <textarea
              v-model="profile.bio"
              rows="3"
              class="w-full px-4 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-blue-500 transition duration-200 resize-none"
              placeholder="写点什么介绍一下自己吧..."
            ></textarea>
          </div>

          <div class="flex gap-3 pt-4">
            <button
              @click="handleSave"
              :disabled="saving"
              class="flex-1 bg-blue-600 hover:bg-blue-700 text-white px-6 py-2.5 rounded-lg font-medium transition duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <i class="fa-solid fa-save mr-2"></i>
              {{ saving ? '保存中...' : '保存修改' }}
            </button>
            <button
              @click="loadProfile"
              :disabled="saving"
              class="px-6 py-2.5 border border-gray-300 text-gray-700 rounded-lg font-medium hover:bg-gray-50 transition duration-200 disabled:opacity-50 disabled:cursor-not-allowed"
            >
              <i class="fa-solid fa-undo mr-2"></i>
              重置
            </button>
          </div>
        </div>
      </div>

      <!-- Account Info -->
      <div class="bg-white rounded-xl shadow-sm border border-gray-100 p-6 mt-6">
        <h3 class="text-lg font-semibold text-gray-800 mb-4 flex items-center gap-2">
          <i class="fa-solid fa-shield-alt text-blue-600"></i>
          账号信息
        </h3>
        <div class="space-y-3 text-sm">
          <div class="flex justify-between py-2 border-b border-gray-100">
            <span class="text-gray-600">用户名</span>
            <span class="font-medium text-gray-900">{{ profile.username }}</span>
          </div>
          <div class="flex justify-between py-2 border-b border-gray-100">
            <span class="text-gray-600">用户ID</span>
            <span class="font-medium text-gray-900">{{ profile.id }}</span>
          </div>
          <div class="flex justify-between py-2">
            <span class="text-gray-600">账号类型</span>
            <span class="font-medium" :class="profile.role === 'admin' ? 'text-purple-600' : 'text-blue-600'">
              {{ profile.role === 'admin' ? '管理员账号' : '普通用户' }}
            </span>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { UserDto } from '@/types'

defineProps<{ isEmbedded?: boolean }>()

const router = useRouter()
const auth = useAuthStore()
auth.hydrate()

const loading = ref(true)
const saving = ref(false)
const walletBalance = ref(0)
const rechargeAmount = ref('')
const rechargeLoading = ref(false)
const profile = ref<UserDto & { bio?: string }>({
  id: 0,
  username: '',
  role: 'user',
  name: '',
  studentId: '',
  phone: '',
  avatar: '',
  bio: ''
})

const stats = ref({
  todaySpent: 0,
  todayOrders: 0,
  monthSpent: 0,
  monthOrders: 0
})

const loadProfile = async () => {
  loading.value = true
  try {
    const user = auth.currentUser
    if (user) {
      profile.value = { ...user, bio: user.bio || '' }
      walletBalance.value = typeof user.balance === 'number' ? user.balance : 0
    }
    // 加载消费统计
    const result = await api.getUserStats()
    stats.value = result
    const wallet = await api.getWallet()
    walletBalance.value = wallet.balance || 0
  } catch (e: any) {
    console.error('加载资料失败', e)
  } finally {
    loading.value = false
  }
}

const handleRecharge = async () => {
  if (!rechargeAmount.value) return
  const amount = Number(rechargeAmount.value)
  if (!Number.isFinite(amount) || amount <= 0) {
    alert('请输入有效的充值金额')
    return
  }
  try {
    rechargeLoading.value = true
    const result = await api.rechargeWallet(amount)
    walletBalance.value = result.balance || 0
    if (auth.currentUser) {
      auth.setUser({ ...auth.currentUser, balance: walletBalance.value })
    }
    rechargeAmount.value = ''
    alert('充值成功')
  } catch (e: any) {
    alert(e?.message || '充值失败，请稍后重试')
  } finally {
    rechargeLoading.value = false
  }
}

const handleSave = async () => {
  saving.value = true
  try {
    const updated = await api.updateProfile({
      name: profile.value.name,
      studentId: profile.value.studentId,
      phone: profile.value.phone,
      avatar: profile.value.avatar,
      bio: profile.value.bio
    })
    
    // 更新本地存储
    auth.setUser(updated)
    profile.value = { ...updated, bio: updated.bio || '' }
    
    alert('保存成功！')
  } catch (e: any) {
    alert(e?.message || '保存失败，请稍后重试')
  } finally {
    saving.value = false
  }
}

const handleAvatarUpload = (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (!file) return

  // 简单的本地预览（实际项目中应上传到服务器）
  const reader = new FileReader()
  reader.onload = (e) => {
    profile.value.avatar = e.target?.result as string
  }
  reader.readAsDataURL(file)
}

onMounted(async () => {
  if (!auth.isAuthenticated) {
    router.push('/login')
    return
  }
  await loadProfile()
})
</script>
