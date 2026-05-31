<template>
  <div class="min-h-screen flex bg-white">
    <!-- Left Section: Image/Branding -->
    <div class="hidden lg:flex w-1/2 bg-blue-600 relative overflow-hidden flex-col justify-center items-center text-white p-12">
      <div class="absolute inset-0 bg-gradient-to-br from-blue-600 to-indigo-900 opacity-90"></div>
      
      <!-- Background Pattern/Image Placeholder -->
      <div class="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1571333250630-f0230c320b6d?q=80&w=2070&auto=format&fit=crop')] bg-cover bg-center mix-blend-overlay opacity-30"></div>

      <div class="relative z-10 max-w-lg text-center">
        <div class="mb-8 inline-block p-4 bg-white/10 rounded-full backdrop-blur-sm">
           <i class="fa-solid fa-bicycle text-6xl"></i>
        </div>
        <h1 class="text-5xl font-bold mb-6 tracking-tight">绿色校园出行</h1>
        <p class="text-xl text-blue-100 leading-relaxed mb-8">
          连接校园生活的每一处美好。智能借还、便捷支付，让已注册用户享受骑行的乐趣。
        </p>
        <div class="flex justify-center space-x-4">
           <div class="flex items-center text-sm bg-white/20 px-4 py-2 rounded-full">
             <i class="fa-solid fa-check-circle mr-2"></i> 智能调度
           </div>
           <div class="flex items-center text-sm bg-white/20 px-4 py-2 rounded-full">
             <i class="fa-solid fa-shield-alt mr-2"></i> 安全保障
           </div>
        </div>
      </div>
      
      <div class="absolute bottom-8 text-blue-200 text-sm">
        &copy; 2026 Campus Bike System. All rights reserved.
      </div>
    </div>

    <!-- Right Section: Form -->
    <div class="w-full lg:w-1/2 flex items-center justify-center p-8 lg:p-16">
      <div class="w-full max-w-md space-y-8">
        <div class="text-center lg:text-left">
          <h2 class="text-3xl font-bold text-gray-900 tracking-tight">欢迎回来</h2>
          <p class="mt-2 text-gray-600">请输入您的账号信息进行登录</p>
        </div>

        <form class="mt-8 space-y-6" @submit.prevent="submit">
          <div class="space-y-5">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
              <div class="relative">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
                   <i class="fa-solid fa-user"></i>
                </div>
                <input 
                  v-model="username" 
                  type="text" 
                  class="block w-full pl-10 pr-3 py-3 border border-gray-300 rounded-lg text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200" 
                  placeholder="请输入您的用户名" 
                />
              </div>
            </div>
            
            <div>
               <div class="flex items-center justify-between mb-1">
                 <label class="block text-sm font-medium text-gray-700">密码</label>
                 <a href="#" class="text-sm font-medium text-blue-600 hover:text-blue-500">忘记密码?</a>
               </div>
              <div class="relative">
                <div class="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
                   <i class="fa-solid fa-lock"></i>
                </div>
                <input 
                   v-model="password" 
                   type="password" 
                   class="block w-full pl-10 pr-3 py-3 border border-gray-300 rounded-lg text-gray-900 placeholder-gray-400 focus:outline-none focus:ring-2 focus:ring-blue-500 focus:border-transparent transition duration-200" 
                   placeholder="••••••••" 
                />
              </div>
            </div>
          </div>

          <button 
            :disabled="loading" 
            type="submit" 
            class="w-full flex justify-center py-3 px-4 border border-transparent rounded-lg shadow-sm text-sm font-medium text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 transition duration-200 transform hover:scale-[1.01]"
          >
            <span v-if="loading" class="flex items-center">
              <i class="fa-solid fa-circle-notch fa-spin mr-2"></i> 登录中...
            </span>
            <span v-else>立即登录</span>
          </button>

          <p class="text-center text-sm text-gray-600">
            还没有账号？ 
            <button type="button" @click="goRegister" class="font-medium text-blue-600 hover:text-blue-500 transition duration-150">立即注册</button>
          </p>
        </form>

        <div class="mt-10 pt-6 border-t border-gray-100">
          <div class="bg-blue-50 rounded-xl p-4">
            <h4 class="text-sm font-semibold text-blue-800 mb-3 flex items-center">
               <i class="fa-solid fa-flask mr-2"></i> 测试账号
            </h4>
            <div class="grid grid-cols-1 sm:grid-cols-2 gap-3 text-sm">
               <div class="flex flex-col bg-white p-2 rounded border border-blue-100">
                  <span class="text-gray-500 text-xs">管理员</span>
                  <span class="font-mono font-medium text-blue-900">admin / admin123</span>
               </div>
               <div class="flex flex-col bg-white p-2 rounded border border-blue-100">
                  <span class="text-gray-500 text-xs">普通用户</span>
                  <span class="font-mono font-medium text-blue-900">user1 / user123</span>
               </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const auth = useAuthStore()

const username = ref('')
const password = ref('')
const loading = ref(false)

const goRegister = () => router.push('/register')

const submit = async () => {
  if (!username.value || !password.value) {
    alert('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    const res = await api.login(username.value, password.value)
    auth.setSession(res.token, res.user)
    router.push(res.user.role === 'admin' ? '/admin-dashboard' : '/user-dashboard')
  } catch (e: any) {
    alert(e?.message || '登录失败')
  } finally {
    loading.value = false
  }
}
</script>
