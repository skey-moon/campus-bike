<template>
  <div class="min-h-screen bg-gradient-to-b from-blue-50 via-indigo-50 to-purple-50">
    <nav class="bg-white/80 backdrop-blur-md shadow-sm">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <i class="fa-solid fa-bicycle text-blue-600 text-2xl mr-2"></i>
            <span class="text-xl font-bold text-gray-800">校园共享单车</span>
          </div>
          <div class="flex items-center space-x-4">
            <button @click="goLogin" class="text-gray-700 hover:text-blue-600 px-3 py-2 rounded-md text-sm font-medium transition duration-200">登录</button>
            <button @click="goRegister" class="bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-md text-sm font-medium transition duration-200">注册</button>
          </div>
        </div>
      </div>
    </nav>

    <main class="relative">
      <div class="relative overflow-hidden">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-16 md:py-24">
          <div class="grid grid-cols-1 lg:grid-cols-2 gap-12 items-center">
            <div>
              <h1 class="text-4xl md:text-5xl lg:text-6xl font-bold text-gray-900 mb-6">
                绿色出行，<br />
                <span class="text-blue-600">智慧校园</span>
              </h1>
              <p class="text-xl text-gray-600 mb-8">校园共享单车管理系统，为您提供便捷、高效、环保的出行体验。</p>
              <div class="flex flex-col sm:flex-row space-y-4 sm:space-y-0 sm:space-x-4">
                <button @click="goLogin" class="bg-blue-600 hover:bg-blue-700 text-white px-8 py-3 rounded-lg text-lg font-medium transition duration-200 flex items-center justify-center">
                  <i class="fa-solid fa-sign-in-alt mr-2"></i>
                  立即登录
                </button>
                <button @click="goRegister" class="bg-white hover:bg-gray-50 text-gray-800 border border-gray-300 px-8 py-3 rounded-lg text-lg font-medium transition duration-200 flex items-center justify-center">
                  <i class="fa-solid fa-user-plus mr-2"></i>
                  免费注册
                </button>
              </div>
            </div>

            <div class="relative">
              <div class="relative rounded-2xl overflow-hidden shadow-2xl transform rotate-1">
                <img
                  src="https://space.coze.cn/api/coze_space/gen_image?image_size=landscape_16_9&prompt=campus%20bicycle%20sharing%20system%20modern%20design&sign=467d15479c6f2a83c85643b4516224d2"
                  alt="校园共享单车"
                  class="w-full h-auto"
                />
              </div>
            </div>
          </div>
        </div>
      </div>

      <section v-if="stats" class="py-16 bg-gray-50">
        <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
          <div class="text-center mb-10">
            <h2 class="text-3xl font-bold text-gray-900 mb-4">系统数据统计</h2>
            <p class="text-xl text-gray-600 max-w-3xl mx-auto">实时掌握系统运营概况</p>
          </div>
          <div class="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-6">
            <div class="bg-white rounded-xl shadow-sm p-6">
              <p class="text-gray-500 text-sm">单车总数</p>
              <p class="text-3xl font-bold text-gray-800">{{ stats.totalBikes }}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm p-6">
              <p class="text-gray-500 text-sm">可用单车</p>
              <p class="text-3xl font-bold text-gray-800">{{ stats.availableBikes }}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm p-6">
              <p class="text-gray-500 text-sm">进行中订单</p>
              <p class="text-3xl font-bold text-gray-800">{{ stats.activeOrders }}</p>
            </div>
            <div class="bg-white rounded-xl shadow-sm p-6">
              <p class="text-gray-500 text-sm">待处理报修</p>
              <p class="text-3xl font-bold text-gray-800">{{ stats.pendingMaintenances }}</p>
            </div>
          </div>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { api } from '@/lib/api'
import type { Statistics } from '@/types'

const router = useRouter()
const auth = useAuthStore()
const stats = ref<Statistics | null>(null)

const goLogin = () => router.push('/login')
const goRegister = () => router.push('/register')

onMounted(async () => {
  auth.hydrate()
  if (auth.isAuthenticated && auth.currentUser) {
    router.replace(auth.currentUser.role === 'admin' ? '/admin-dashboard' : '/user-dashboard')
    return
  }
  stats.value = await api.getStatistics()
})
</script>
