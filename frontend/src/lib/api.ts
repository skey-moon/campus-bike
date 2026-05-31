import { http, unwrap } from '@/lib/http'
import type { Bike, BikeUsage, Geofence, Maintenance, Order, Payment, Statistics, UserDto } from '@/types'

export const api = {
  async login(username: string, password: string): Promise<{ token: string; user: UserDto }> {
    return unwrap(http.post('/api/auth/login', { username, password }))
  },
  async register(payload: { username: string; password: string; name: string; studentId?: string; phone?: string; avatar?: string }): Promise<UserDto> {
    return unwrap(http.post('/api/auth/register', payload))
  },
  async getStatistics(): Promise<Statistics> {
    return unwrap(http.get('/api/public/statistics'))
  },
  async getBikes(): Promise<Bike[]> {
    return unwrap(http.get('/api/bikes'))
  },
  async getBikeUsage(): Promise<BikeUsage[]> {
    return unwrap(http.get('/api/bikes/usage'))
  },
  async updateBikeStatus(bikeId: number, status: Bike['status']): Promise<Bike> {
    return unwrap(http.patch(`/api/bikes/${bikeId}/status`, { status }))
  },
  async getOrders(userId?: number): Promise<Order[]> {
    return unwrap(http.get('/api/orders', { params: userId ? { userId } : undefined }))
  },
  async getActiveOrder(userId?: number): Promise<Order | null> {
    return unwrap(http.get('/api/orders/active', { params: userId ? { userId } : undefined }))
  },
  async createOrder(
    bikeId: number,
    startLocation: { latitude: number; longitude: number },
    startTime?: string
  ): Promise<Order> {
    return unwrap(http.post('/api/orders', { bikeId, startLocation, startTime }))
  },
  async completeOrder(orderId: number, endLocation: { latitude: number; longitude: number }): Promise<Order> {
    return unwrap(http.post(`/api/orders/${orderId}/complete`, { endLocation }))
  },
  async adminCompleteOrder(orderId: number, endLocation: { latitude: number; longitude: number }): Promise<Order> {
    return unwrap(http.post(`/api/orders/${orderId}/admin-complete`, { endLocation }))
  },
  async deleteOrder(orderId: number): Promise<void> {
    await unwrap(http.delete(`/api/orders/${orderId}`))
  },
  async getMaintenances(userId?: number): Promise<Maintenance[]> {
    return unwrap(http.get('/api/maintenances', { params: userId ? { userId } : undefined }))
  },
  async createMaintenance(bikeId: number, description: string): Promise<Maintenance> {
    return unwrap(http.post('/api/maintenances', { bikeId, description }))
  },
  async updateMaintenanceStatus(id: number, status: Maintenance['status'], remarks?: string): Promise<Maintenance> {
    return unwrap(http.patch(`/api/maintenances/${id}/status`, { status, remarks }))
  },
  async createPayment(orderId: number, amount: number, paymentMethod: Payment['paymentMethod']): Promise<Payment> {
    return unwrap(http.post('/api/payments', { orderId, amount, paymentMethod }))
  },
  async confirmPaymentSuccess(orderId: number, transactionId: string): Promise<Payment> {
    return unwrap(http.post('/api/payments/confirm-wechat', { orderId, transactionId }))
  },
  async updateProfile(data: { name?: string; studentId?: string; phone?: string; avatar?: string; bio?: string }): Promise<UserDto> {
    return unwrap(http.patch('/api/users/profile', data))
  },
  async getUserStats(): Promise<{ todaySpent: number; todayOrders: number; monthSpent: number; monthOrders: number }> {
    return unwrap(http.get('/api/users/stats'))
  },
  async getWallet(): Promise<{ balance: number }> {
    return unwrap(http.get('/api/users/wallet'))
  },
  async rechargeWallet(amount: number): Promise<{ balance: number }> {
    return unwrap(http.post('/api/users/recharge', { amount }))
  },
  async getUsers(): Promise<UserDto[]> {
    return unwrap(http.get('/api/users'))
  },
  async getUser(id: number): Promise<UserDto> {
    return unwrap(http.get(`/api/users/${id}`))
  },
  async updateUser(id: number, data: { name?: string; studentId?: string; phone?: string; avatar?: string; bio?: string; role?: string }): Promise<UserDto> {
    return unwrap(http.patch(`/api/users/${id}`, data))
  },
  async deleteUser(id: number): Promise<void> {
    return unwrap(http.delete(`/api/users/${id}`))
  },
  async getGeofences(): Promise<Geofence[]> {
    return unwrap(http.get('/api/geofences'))
  },
  async createGeofence(data: { name: string; type: Geofence['type']; points: Geofence['points']; enabled?: boolean }): Promise<Geofence> {
    return unwrap(http.post('/api/geofences', data))
  },
  async updateGeofence(id: number, data: { name?: string; type?: Geofence['type']; points?: Geofence['points']; enabled?: boolean }): Promise<Geofence> {
    return unwrap(http.patch(`/api/geofences/${id}`, data))
  },
  async deleteGeofence(id: number): Promise<void> {
    return unwrap(http.delete(`/api/geofences/${id}`))
  }
}

export function formatDate(dateString: string | null | undefined): string {
  if (!dateString) return '-'
  const d = new Date(dateString)
  if (isNaN(d.getTime())) return '-'
  return new Intl.DateTimeFormat('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit'
  }).format(d)
}

export function formatDuration(minutes: number): string {
  if (!minutes) return '0分钟'
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  if (hours > 0) return `${hours}小时${mins > 0 ? `${mins}分钟` : ''}`
  return `${mins}分钟`
}
