<template>
  <div class="min-h-screen bg-gradient-to-br from-gray-50 to-gray-100 p-8">
    <div class="max-w-2xl mx-auto">
      <h1 class="text-3xl font-bold text-gray-900 mb-6">🔧 登录测试调试</h1>
      
      <div class="space-y-6">
        <!-- API Status -->
        <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <h2 class="text-lg font-semibold text-gray-800 mb-4">API 连接状态</h2>
          <button 
            @click="testApi" 
            class="bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg font-medium transition-colors"
          >
            {{ apiTesting ? '测试中...' : '测试 API 连接' }}
          </button>
          <div v-if="apiStatus" :class="['mt-4 p-4 rounded-lg', apiStatus.success ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200']">
            <p :class="apiStatus.success ? 'text-green-700' : 'text-red-700'">
              {{ apiStatus.message }}
            </p>
          </div>
        </div>

        <!-- Login Test -->
        <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <h2 class="text-lg font-semibold text-gray-800 mb-4">快速登录测试</h2>
          <div class="space-y-3 mb-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
              <input v-model="testUsername" class="w-full px-4 py-2 border border-gray-300 rounded-lg" placeholder="admin" />
            </div>
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
              <input v-model="testPassword" type="password" class="w-full px-4 py-2 border border-gray-300 rounded-lg" placeholder="admin123" />
            </div>
          </div>
          <button 
            @click="testLogin" 
            class="bg-green-600 hover:bg-green-700 text-white px-6 py-2 rounded-lg font-medium transition-colors w-full"
          >
            {{ loginTesting ? '登录中...' : '测试登录' }}
          </button>
          <div v-if="loginStatus" :class="['mt-4 p-4 rounded-lg', loginStatus.success ? 'bg-green-50 border border-green-200' : 'bg-red-50 border border-red-200']">
            <p :class="loginStatus.success ? 'text-green-700 font-semibold' : 'text-red-700 font-semibold'">
              {{ loginStatus.message }}
            </p>
            <pre v-if="loginStatus.data" class="mt-3 bg-gray-100 p-2 rounded text-xs overflow-auto">{{ JSON.stringify(loginStatus.data, null, 2) }}</pre>
          </div>
        </div>

        <!-- LocalStorage Check -->
        <div class="bg-white rounded-xl p-6 shadow-sm border border-gray-100">
          <h2 class="text-lg font-semibold text-gray-800 mb-4">LocalStorage 状态</h2>
          <button 
            @click="checkLocalStorage" 
            class="bg-purple-600 hover:bg-purple-700 text-white px-6 py-2 rounded-lg font-medium transition-colors"
          >
            检查 LocalStorage
          </button>
          <div v-if="storageInfo" class="mt-4 bg-gray-50 p-4 rounded-lg border border-gray-200">
            <pre class="text-xs overflow-auto">{{ storageInfo }}</pre>
          </div>
        </div>

        <!-- Navigation -->
        <div class="text-center">
          <router-link to="/login" class="inline-block bg-blue-600 hover:bg-blue-700 text-white px-6 py-2 rounded-lg font-medium transition-colors">
            返回登录页
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'

const apiTesting = ref(false)
const loginTesting = ref(false)
const apiStatus = ref<{ success: boolean; message: string; data?: any } | null>(null)
const loginStatus = ref<{ success: boolean; message: string; data?: any } | null>(null)
const storageInfo = ref('')
const testUsername = ref('admin')
const testPassword = ref('admin123')

const testApi = async () => {
  apiTesting.value = true
  apiStatus.value = null
  try {
    const stats = await api.getStatistics()
    apiStatus.value = {
      success: true,
      message: '✅ API 连接成功！数据已获取。',
      data: stats
    }
  } catch (e: any) {
    apiStatus.value = {
      success: false,
      message: `❌ API 连接失败：${e.message || '未知错误'}`
    }
  } finally {
    apiTesting.value = false
  }
}

const testLogin = async () => {
  loginTesting.value = true
  loginStatus.value = null
  try {
    const res = await api.login(testUsername.value, testPassword.value)
    const auth = useAuthStore()
    auth.setSession(res.token, res.user)
    loginStatus.value = {
      success: true,
      message: '✅ 登录成功！',
      data: { token: res.token, user: res.user }
    }
  } catch (e: any) {
    loginStatus.value = {
      success: false,
      message: `❌ 登录失败：${e.message || '未知错误'}`
    }
  } finally {
    loginTesting.value = false
  }
}

const checkLocalStorage = () => {
  const token = localStorage.getItem('token')
  const user = localStorage.getItem('currentUser')
  storageInfo.value = JSON.stringify(
    {
      token: token ? `${token.slice(0, 20)}...` : 'null',
      user: user ? JSON.parse(user) : null,
      allKeys: Object.keys(localStorage)
    },
    null,
    2
  )
}
</script>
