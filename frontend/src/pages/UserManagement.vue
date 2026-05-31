<template>
  <div v-if="loading" class="flex items-center justify-center bg-gray-50 w-full h-full">
    <div class="text-center">
      <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
      <p class="text-xl text-gray-600">加载中...</p>
    </div>
  </div>

  <div v-else class="bg-gray-50 w-full h-full flex flex-col overflow-hidden">
    <main class="flex-1 overflow-y-auto max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-6 w-full">
      <div class="bg-white rounded-xl shadow-sm p-4 mb-6">
        <div class="flex items-center justify-between">
          <h2 class="text-xl font-bold text-gray-800">用户管理</h2>
          <div class="text-sm text-gray-600">
            共 <span class="font-bold text-blue-600">{{ users.length }}</span> 个用户
          </div>
        </div>
      </div>

      <div class="bg-white rounded-xl shadow-sm overflow-hidden">
        <div class="overflow-x-auto">
          <table class="min-w-full divide-y divide-gray-200">
            <thead class="bg-gray-50">
              <tr>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">ID</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">用户名</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">姓名</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">学号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">手机号</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">角色</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">创建时间</th>
                <th scope="col" class="px-6 py-3 text-left text-xs font-medium text-gray-500 uppercase tracking-wider">操作</th>
              </tr>
            </thead>
            <tbody class="bg-white divide-y divide-gray-200">
              <tr v-for="user in users" :key="user.id" class="hover:bg-gray-50 transition-colors">
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.id }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <div class="flex items-center">
                    <div class="h-8 w-8 rounded-full bg-gradient-to-br from-blue-400 to-blue-600 flex items-center justify-center text-white font-semibold text-sm mr-3">
                      {{ user.name?.charAt(0) || 'U' }}
                    </div>
                    <span class="text-sm font-medium text-gray-900">{{ user.username }}</span>
                  </div>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-900">{{ user.name || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ user.studentId || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">{{ user.phone || '-' }}</td>
                <td class="px-6 py-4 whitespace-nowrap">
                  <span 
                    :class="[
                      'px-2 py-1 inline-flex text-xs leading-5 font-semibold rounded-full',
                      user.role === 'admin' ? 'bg-purple-100 text-purple-800' : 'bg-green-100 text-green-800'
                    ]"
                  >
                    {{ user.role === 'admin' ? '管理员' : '用户' }}
                  </span>
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm text-gray-500">
                  {{ formatDate(user.createdAt || '') }}
                </td>
                <td class="px-6 py-4 whitespace-nowrap text-sm font-medium">
                  <button 
                    @click="openEditModal(user)"
                    class="text-blue-600 hover:text-blue-900 mr-4 transition-colors"
                  >
                    <i class="fa-solid fa-edit"></i> 编辑
                  </button>
                  <button 
                    @click="deleteUser(user.id)"
                    class="text-red-600 hover:text-red-900 transition-colors"
                  >
                    <i class="fa-solid fa-trash"></i> 删除
                  </button>
                </td>
              </tr>
              <tr v-if="users.length === 0">
                <td colspan="8" class="px-6 py-12 text-center text-gray-500">
                  <i class="fa-solid fa-users text-4xl mb-3 text-gray-300"></i>
                  <p>暂无用户数据</p>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </main>

    <!-- Edit Modal -->
    <div v-if="showEditModal" class="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
      <div class="bg-white rounded-xl shadow-xl max-w-md w-full mx-4">
        <div class="flex items-center justify-between p-6 border-b border-gray-200">
          <h3 class="text-lg font-bold text-gray-900">编辑用户</h3>
          <button 
            @click="showEditModal = false"
            class="text-gray-400 hover:text-gray-600 transition-colors"
          >
            <i class="fa-solid fa-times text-xl"></i>
          </button>
        </div>
        
        <div class="p-6 space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">姓名</label>
            <input 
              v-model="editForm.name"
              type="text" 
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">学号</label>
            <input 
              v-model="editForm.studentId"
              type="text" 
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">手机号</label>
            <input 
              v-model="editForm.phone"
              type="tel" 
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            />
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">简介</label>
            <textarea 
              v-model="editForm.bio"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
              rows="3"
            ></textarea>
          </div>
          
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">角色</label>
            <select 
              v-model="editForm.role"
              class="w-full px-3 py-2 border border-gray-300 rounded-lg focus:outline-none focus:ring-2 focus:ring-blue-500"
            >
              <option value="user">用户</option>
              <option value="admin">管理员</option>
            </select>
          </div>
        </div>
        
        <div class="flex items-center justify-end gap-3 p-6 border-t border-gray-200">
          <button 
            @click="showEditModal = false"
            class="px-4 py-2 text-gray-700 bg-gray-100 hover:bg-gray-200 rounded-lg transition-colors font-medium"
          >
            取消
          </button>
          <button 
            @click="saveUser"
            :disabled="editLoading"
            class="px-4 py-2 text-white bg-blue-600 hover:bg-blue-700 disabled:bg-gray-400 rounded-lg transition-colors font-medium"
          >
            <i v-if="editLoading" class="fa-solid fa-spinner fa-spin mr-2"></i>
            {{ editLoading ? '保存中...' : '保存' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { api, formatDate } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { UserDto } from '@/types'

const auth = useAuthStore()
auth.hydrate()

const loading = ref(true)
const users = ref<UserDto[]>([])
const showEditModal = ref(false)
const editLoading = ref(false)
const editingUser = ref<UserDto | null>(null)
const editForm = ref({
  name: '',
  studentId: '',
  phone: '',
  bio: '',
  avatar: '',
  role: 'user'
})

const loadUsers = async () => {
  loading.value = true
  try {
    users.value = await api.getUsers()
  } catch (e: any) {
    console.error('加载用户列表失败', e)
  } finally {
    loading.value = false
  }
}

const openEditModal = (user: UserDto) => {
  editingUser.value = user
  editForm.value = {
    name: user.name || '',
    studentId: user.studentId || '',
    phone: user.phone || '',
    bio: user.bio || '',
    avatar: user.avatar || '',
    role: user.role || 'user'
  }
  showEditModal.value = true
}

const saveUser = async () => {
  if (!editingUser.value?.id) return
  
  editLoading.value = true
  try {
    const updated = await api.updateUser(editingUser.value.id, editForm.value)
    const index = users.value.findIndex(u => u.id === updated.id)
    if (index >= 0) {
      users.value[index] = updated
    }
    showEditModal.value = false
  } catch (e: any) {
    console.error('更新用户失败', e)
    alert('更新用户失败: ' + (e.message || '未知错误'))
  } finally {
    editLoading.value = false
  }
}

const deleteUser = async (id: number) => {
  if (!confirm('确定要删除这个用户吗？此操作无法撤销。')) return
  
  try {
    await api.deleteUser(id)
    users.value = users.value.filter(u => u.id !== id)
  } catch (e: any) {
    console.error('删除用户失败', e)
    alert('删除用户失败: ' + (e.message || '未知错误'))
  }
}

onMounted(async () => {
  await loadUsers()
})
</script>
