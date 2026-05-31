<template>
  <div v-if="loading" class="flex items-center justify-center bg-gray-50" :class="isEmbedded ? 'w-full h-full' : 'min-h-screen'">
    <div class="text-center">
      <i class="fa-solid fa-spinner fa-spin text-5xl text-blue-500 mb-4"></i>
      <p class="text-xl text-gray-600">加载中...</p>
    </div>
  </div>

  <div v-else :class="[isEmbedded ? 'w-full h-full flex flex-col overflow-hidden' : 'min-h-screen', 'bg-gray-50 relative']">
    <header v-if="!isEmbedded" class="bg-white shadow-md">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex justify-between h-16">
          <div class="flex items-center">
            <button class="mr-2" @click="router.back()">
              <i class="fa-solid fa-arrow-left text-gray-600"></i>
            </button>
            <h1 class="text-xl font-bold text-gray-800">{{ actionType === 'rent' ? '查找单车' : '还车' }}</h1>
          </div>
          <div class="flex items-center space-x-2">
            <button
              class="text-gray-600 hover:text-blue-600 transition duration-200 px-3 py-1"
              @click="locate"
            >
              <i class="fa-solid fa-crosshairs"></i>
              <span class="ml-1 text-sm">定位</span>
            </button>
          </div>
        </div>
      </div>
    </header>

    <div :class="isEmbedded ? 'flex-1 relative' : 'fixed top-16 bottom-48 left-0 right-0 relative'" style="min-height: 400px;">
      <div ref="mapEl" class="w-full h-full" />

      <div class="absolute top-4 left-4 bg-white/90 backdrop-blur-sm rounded-lg shadow-lg px-3 py-2 z-20">
        <div class="flex items-center space-x-2">
          <i class="fa-solid fa-university text-blue-600"></i>
          <span class="text-sm font-semibold text-gray-700">校园地图</span>
        </div>
      </div>

      <div class="absolute top-4 right-4 bg-white rounded-lg shadow-lg p-3 z-20">
        <h4 class="text-xs font-bold text-gray-700 mb-2">图例</h4>
        <div class="space-y-2">
          <div class="flex items-center text-xs">
            <div class="w-4 h-4 bg-blue-500 rounded-full border-2 border-white mr-2"></div>
            <span class="text-gray-600">我的位置</span>
          </div>
          <div class="flex items-center text-xs">
            <div class="w-4 h-4 bg-green-500 rounded-full border-2 border-white mr-2"></div>
            <span class="text-gray-600">可用单车</span>
          </div>
          <div class="flex items-center text-xs">
            <div class="w-4 h-4 bg-amber-500 rounded-full border-2 border-white mr-2"></div>
            <span class="text-gray-600">待还单车</span>
          </div>
        </div>
      </div>

      <div class="absolute bottom-4 right-4 bg-white rounded-lg shadow-lg z-20 flex flex-col">
        <button class="px-3 py-2 hover:bg-gray-100 border-b text-gray-600" type="button" @click="zoomIn">
          <i class="fa-solid fa-plus"></i>
        </button>
        <button class="px-3 py-2 hover:bg-gray-100 text-gray-600" type="button" @click="zoomOut">
          <i class="fa-solid fa-minus"></i>
        </button>
      </div>
    </div>

    <div :class="isEmbedded ? 'bg-white border-t border-gray-200 p-4 shadow-lg' : 'bg-white border-t border-gray-200 p-4 fixed bottom-0 left-0 right-0 shadow-lg'">
      <div v-if="selectedBike && actionType === 'rent'" class="mb-4 p-4 bg-blue-50 rounded-lg border border-blue-200">
        <div class="flex justify-between items-start mb-2">
          <div>
            <h3 class="font-semibold text-gray-800">单车编号: {{ selectedBike.bikeCode }}</h3>
            <p class="text-sm text-gray-500">型号: {{ selectedBike.model }}</p>
          </div>
          <div class="bg-green-100 text-green-800 text-xs font-medium px-2.5 py-0.5 rounded">可用</div>
        </div>
        <div class="flex items-center text-sm text-gray-500">
          <i class="fa-solid fa-battery-three-quarters mr-1 text-green-500"></i>
          <span>电量: {{ selectedBike.batteryLevel }}%</span>
          <span class="mx-2">|</span>
          <i class="fa-solid fa-location-dot mr-1"></i>
          <span>
            距离:
            {{
              calculateDistance(
                currentLocation.latitude,
                currentLocation.longitude,
                selectedBike.location.latitude,
                selectedBike.location.longitude
              )
            }}米
          </span>
        </div>
      </div>

      <button
        v-if="actionType === 'rent' && auth.currentUser?.role !== 'admin'"
        :disabled="!selectedBike"
        class="w-full py-3 rounded-lg font-medium transition duration-200"
        :class="selectedBike ? 'bg-blue-600 hover:bg-blue-700 text-white' : 'bg-gray-300 text-gray-500 cursor-not-allowed'"
        @click="rentBike"
      >
        {{ selectedBike ? '立即租用' : '请选择单车' }}
      </button>

      <div
        v-else-if="actionType === 'rent' && auth.currentUser?.role === 'admin'"
        class="w-full py-3 text-center text-gray-500 bg-gray-100 rounded-lg"
      >
        <i class="fa-solid fa-info-circle mr-2"></i>管理员无法租车，请在单车管理中修改车辆状态
      </div>

      <button
        v-else-if="actionType === 'return'"
        class="w-full py-3 bg-blue-600 hover:bg-blue-700 text-white rounded-lg font-medium transition duration-200"
        @click="returnBike"
      >
        确认还车
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, nextTick, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { api } from '@/lib/api'
import { useAuthStore } from '@/stores/auth'
import type { Bike, Location } from '@/types'

import L from 'leaflet'
import 'leaflet/dist/leaflet.css'

const props = defineProps<{
  isEmbedded?: boolean
  initialAction?: string
  initialOrderId?: number
  initialBikeId?: number
}>()

const emit = defineEmits<{
  (e: 'navigate', module: string, params?: Record<string, any>): void
}>()

const route = useRoute()
const router = useRouter()

const auth = useAuthStore()
auth.hydrate()

const bikes = ref<Bike[]>([])
const selectedBike = ref<Bike | null>(null)
const loading = ref(true)
const currentLocation = ref<Location>({ latitude: 39.9042, longitude: 116.4074 })
const actionType = ref<'rent' | 'return'>('rent')
const orderId = ref<number | null>(null)

const mapEl = ref<HTMLDivElement | null>(null)
const map = ref<L.Map | null>(null)
const markerLayer = ref<L.LayerGroup | null>(null)

const isMapReady = computed(() => !loading.value && !!mapEl.value)

const locate = () => {
  currentLocation.value = { latitude: 39.9042, longitude: 116.4074 }
  if (map.value) {
    map.value.setView([currentLocation.value.latitude, currentLocation.value.longitude], Math.max(map.value.getZoom(), 16))
  }
}

const zoomIn = () => {
  map.value?.zoomIn()
}

const zoomOut = () => {
  map.value?.zoomOut()
}

const calculateDistance = (lat1: number, lon1: number, lat2: number, lon2: number) => {
  const R = 6371e3
  const φ1 = (lat1 * Math.PI) / 180
  const φ2 = (lat2 * Math.PI) / 180
  const Δφ = ((lat2 - lat1) * Math.PI) / 180
  const Δλ = ((lon2 - lon1) * Math.PI) / 180

  const a =
    Math.sin(Δφ / 2) * Math.sin(Δφ / 2) +
    Math.cos(φ1) * Math.cos(φ2) * Math.sin(Δλ / 2) * Math.sin(Δλ / 2)
  const c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
  return Math.round(R * c)
}

const selectBike = (bike: Bike) => {
  if (actionType.value === 'rent') selectedBike.value = bike
}

const bikeMarkerHtml = (bike: Bike) => {
  const colorClass = actionType.value === 'rent' ? 'bg-green-500' : 'bg-amber-500'
  return `
    <div class="relative flex items-center justify-center rounded-full w-10 h-10 border-2 border-white shadow-lg ${colorClass}" style="border-width: 3px;">
      <i class="fa-solid fa-bicycle text-white text-lg"></i>
    </div>
  `
}

const currentLocationMarkerHtml = () => {
  return `
    <div class="relative">
      <div class="w-8 h-8 bg-blue-500 rounded-full flex items-center justify-center border-2 border-white shadow-lg" style="border-width: 3px;">
        <i class="fa-solid fa-location-dot text-white"></i>
      </div>
    </div>
  `
}

const renderMarkers = () => {
  if (!map.value) return
  if (!markerLayer.value) {
    markerLayer.value = L.layerGroup().addTo(map.value)
  }

  markerLayer.value.clearLayers()

  // Current location marker
  L.marker([currentLocation.value.latitude, currentLocation.value.longitude], {
    icon: L.divIcon({
      className: '',
      html: currentLocationMarkerHtml(),
      iconSize: [32, 32],
      iconAnchor: [16, 16],
    }),
  }).addTo(markerLayer.value)

  for (const bike of bikes.value) {
    const marker = L.marker([bike.location.latitude, bike.location.longitude], {
      icon: L.divIcon({
        className: '',
        html: bikeMarkerHtml(bike),
        iconSize: [40, 40],
        iconAnchor: [20, 20],
      }),
    })

    marker.on('click', () => {
      selectBike(bike)
    })

    marker.addTo(markerLayer.value)
  }
}

const initMapIfNeeded = async () => {
  console.log('initMapIfNeeded called', { hasMap: !!map.value, hasMapEl: !!mapEl.value })
  
  if (map.value) {
    console.log('Map already initialized')
    return
  }
  
  if (!mapEl.value) {
    console.error('mapEl is not available')
    return
  }

  await nextTick()

  console.log('Creating Leaflet map...')
  try {
    map.value = L.map(mapEl.value, {
      zoomControl: false,
      attributionControl: true,
    }).setView([currentLocation.value.latitude, currentLocation.value.longitude], 16)

    console.log('Adding tile layer...')
    L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
      maxZoom: 19,
      attribution: '&copy; OpenStreetMap contributors',
    }).addTo(map.value)

    setTimeout(() => {
      map.value?.invalidateSize()
      renderMarkers()
      console.log('Map initialized successfully')
    }, 100)
  } catch (error) {
    console.error('Error initializing map:', error)
  }
}

const rentBike = async () => {
  if (!auth.currentUser || !selectedBike.value) return
  try {
    await api.createOrder(selectedBike.value.id, { latitude: currentLocation.value.latitude, longitude: currentLocation.value.longitude })
    alert('租车成功！')
    if (props.isEmbedded) {
      emit('navigate', 'order')
    } else {
      router.push('/user-dashboard')
    }
  } catch (e: any) {
    alert(e?.message || '租车失败，请稍后重试')
  }
}

const returnBike = async () => {
  if (!auth.currentUser || !orderId.value) return
  try {
    const updated = await api.completeOrder(orderId.value, { latitude: currentLocation.value.latitude, longitude: currentLocation.value.longitude })
    alert('还车成功！')
    if (updated.cost && updated.cost > 0) {
      router.push(`/payment/${orderId.value}`)
    } else {
      if (props.isEmbedded) {
        emit('navigate', 'order')
      } else {
        router.push('/user-dashboard')
      }
    }
  } catch (e: any) {
    alert(e?.message || '还车失败，请稍后重试')
  }
}

const loadBikes = async () => {
  if (!auth.isAuthenticated || !auth.currentUser) {
    router.push('/login')
    return
  }

  loading.value = true
  try {
    const action = props.initialAction || String(route.query.action || '')
    const queryOrder = route.query.orderId
    const orderVal = props.initialOrderId ?? queryOrder

    if (action === 'return' && orderVal) {
      actionType.value = 'return'
      const asNumber = Number(orderVal)
      orderId.value = Number.isFinite(asNumber) ? asNumber : null
    } else {
      actionType.value = 'rent'
      orderId.value = null
    }

    const bikeList = await api.getBikes()
    if (actionType.value === 'rent') {
      bikes.value = bikeList.filter((b) => b.status === 'available')
      
      const queryBikeId = route.query.bikeId
      const bikeIdVal = props.initialBikeId ?? queryBikeId
      
      if (bikeIdVal) {
        const id = Number(bikeIdVal)
        const found = bikes.value.find((b) => b.id === id)
        selectedBike.value = found || null
      } else {
        selectedBike.value = null
      }
      return
    }

    const orders = await api.getOrders(auth.currentUser.id)
    const activeOrder = orders.find((o) => o.id === orderId.value && o.status === 'active')
    if (!activeOrder) {
      alert('未找到有效的订单信息')
      router.push('/order-list')
      return
    }

    const bike = bikeList.find((b) => b.id === activeOrder.bikeId)
    if (!bike) {
      alert('未找到对应的单车信息')
      router.push('/order-list')
      return
    }

    bikes.value = [bike]
    selectedBike.value = bike
  } catch {
    alert('加载单车信息失败')
  } finally {
    loading.value = false
    await nextTick()
    await nextTick() // Double nextTick to ensure DOM is ready
    initMapIfNeeded()
  }
}

onMounted(() => {
  locate()
  loadBikes()
})

onBeforeUnmount(() => {
  markerLayer.value?.clearLayers()
  markerLayer.value = null
  map.value?.remove()
  map.value = null
})

watch(
  () => route.fullPath,
  () => {
    loadBikes()
  }
)

watch(
  () => bikes.value,
  () => {
    renderMarkers()
  },
  { deep: true }
)

watch(
  () => currentLocation.value,
  () => {
    renderMarkers()
  },
  { deep: true }
)
</script>

<style scoped>
/* Ensure Leaflet map container has proper height */
:deep(.leaflet-container) {
  width: 100%;
  height: 100%;
  min-height: 400px;
  z-index: 1;
  background: #e5e7eb;
}

:deep(.leaflet-tile-container) {
  z-index: 1;
}

/* Fix for missing marker icons */
:deep(.leaflet-marker-icon) {
  border: none !important;
  background: transparent !important;
}

:deep(.leaflet-pane) {
  z-index: 1;
}
</style>
