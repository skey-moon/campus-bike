<template>
  <div class="min-h-screen flex bg-white">
    <!-- Left Section: Branding -->
    <div class="hidden lg:flex w-1/2 bg-indigo-600 relative overflow-hidden flex-col justify-center items-center text-white p-12">
      <div class="absolute inset-0 bg-gradient-to-br from-indigo-600 to-purple-800 opacity-90"></div>
      
      <!-- Background Pattern -->
      <div class="absolute inset-0 bg-[url('https://images.unsplash.com/photo-1556656793-0275ccb373a2?q=80&w=2070&auto=format&fit=crop')] bg-cover bg-center mix-blend-overlay opacity-30"></div>

      <div class="relative z-10 max-w-lg text-center">
        <h2 class="text-4xl font-bold mb-6">加入我们</h2>
        <p class="text-xl text-indigo-100 mb-8 leading-relaxed">
          注册成为会员，开启您的绿色校园骑行之旅。
          <br>环保、健康、便捷。
        </p>
        
        <ul class="text-left space-y-4 inline-block text-indigo-50">
          <li class="flex items-center">
            <span class="bg-white/20 p-1.5 rounded-full mr-3"><i class="fa-solid fa-check text-xs"></i></span>
            实时查看单车位置与电量
          </li>
          <li class="flex items-center">
             <span class="bg-white/20 p-1.5 rounded-full mr-3"><i class="fa-solid fa-check text-xs"></i></span>
            手机扫码，一键解锁
          </li>
          <li class="flex items-center">
             <span class="bg-white/20 p-1.5 rounded-full mr-3"><i class="fa-solid fa-check text-xs"></i></span>
            透明计费，安全支付
          </li>
        </ul>
      </div>
    </div>

    <!-- Right Section: Register Form -->
    <div class="w-full lg:w-1/2 flex items-center justify-center p-8 lg:p-16 overflow-y-auto">
      <div class="w-full max-w-md">
        <div class="mb-10 text-center lg:text-left">
           <h1 class="text-3xl font-bold text-gray-900 mb-2">创建新账号</h1>
           <p class="text-gray-600">完善以下信息完成注册</p>
        </div>

        <form class="space-y-6" @submit.prevent="submit">
          <div class="grid grid-cols-1 gap-y-6 gap-x-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">用户名</label>
              <input v-model="form.username" class="w-full px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition" placeholder="设置用户名 (登录用)" />
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">密码</label>
              <input v-model="form.password" type="password" class="w-full px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition" placeholder="设置登录密码" />
            </div>
            
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">姓名</label>
              <input v-model="form.name" class="w-full px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition" placeholder="您的真实姓名" />
            </div>

            <div class="grid grid-cols-2 gap-4">
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">学号</label>
                <input v-model="form.studentId" class="w-full px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition" placeholder="可选" />
              </div>
              <div>
                <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
                <input v-model="form.phone" class="w-full px-4 py-3 bg-gray-50 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-indigo-500 focus:bg-white transition" placeholder="可选" />
              </div>
            </div>
          </div>
          
          <div class="pt-2">
            <button :disabled="loading" class="w-full bg-indigo-600 hover:bg-indigo-700 text-white font-bold py-3.5 px-4 rounded-lg shadow-lg shadow-indigo-200 transition duration-200 transform hover:-translate-y-0.5">
              {{ loading ? '注册中...' : '注册并登录' }}
            </button>
          </div>

          <div class="text-center mt-6">
            <span class="text-gray-600">已有账号？</span>
            <button type="button" @click="goLogin" class="text-indigo-600 font-bold hover:text-indigo-800 ml-1">直接登录</button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { api } from '@/lib/api'

const router = useRouter()
const loading = ref(false)
const form = reactive({ username: '', password: '', name: '', studentId: '', phone: '' })

const goLogin = () => router.push('/login')

const submit = async () => {
  if (!form.username || !form.password || !form.name) {
    alert('请填写用户名、密码、姓名')
    return
  }
  loading.value = true
  try {
    await api.register({ ...form })
    alert('注册成功，请登录')
    router.push('/login')
  } catch (e: any) {
    alert(e?.message || '注册失败')
  } finally {
    loading.value = false
  }
}
</script>
