export type ApiResponse<T> = {
  code: number
  message: string
  data: T
}

export type UserRole = 'user' | 'admin'

export interface UserDto {
  id: number
  username: string
  role: UserRole
  name: string
  studentId?: string
  phone?: string
  avatar?: string
  bio?: string
  balance?: number
  createdAt?: string
}

export type BikeStatus = 'available' | 'rented' | 'maintenance' | 'broken'

export interface Location {
  latitude: number
  longitude: number
  name?: string
  address?: string
}

export interface Bike {
  id: number
  bikeCode: string
  status: BikeStatus
  location: Location
  batteryLevel?: number
  lastMaintenanceDate?: string
  model?: string
}

export interface BikeUsage {
  bike: Bike
  activeOrderId?: number
  activeUserId?: number
  activeUsername?: string
  activeUserName?: string
}

export type OrderStatus = 'active' | 'completed' | 'cancelled'
export type OrderPaymentStatus = 'pending' | 'paid' | 'failed'

export interface Order {
  id: number
  userId: number
  username?: string
  userName?: string
  bikeId: number
  bikeCode?: string
  bikeModel?: string
  startTime: string
  endTime?: string
  duration?: number
  cost?: number
  status: OrderStatus
  startLocation?: Location
  endLocation?: Location
  paymentStatus: OrderPaymentStatus
}

export type MaintenanceStatus = 'pending' | 'processing' | 'completed'
export interface Maintenance {
  id: number
  userId: number
  bikeId: number
  description: string
  status: MaintenanceStatus
  createdAt: string
  updatedAt?: string
  handlerId?: number
  remarks?: string
}

export type PaymentMethod = 'wechat' | 'wallet'
export type PaymentStatus = 'success' | 'failed' | 'pending'

export interface Payment {
  id: number
  orderId: number
  userId: number
  amount: number
  paymentMethod: PaymentMethod
  status: PaymentStatus
  transactionId?: string
  createdAt: string
  wechatParams?: Record<string, string>
}

export type GeofenceType = 'NO_PARK' | 'NO_RIDE'

export interface GeofencePoint {
  latitude: number
  longitude: number
}

export interface Geofence {
  id: number
  name: string
  type: GeofenceType
  points: GeofencePoint[]
  enabled: boolean
  createdAt?: string
}

export interface Statistics {
  totalBikes: number
  availableBikes: number
  rentedBikes: number
  maintenanceBikes: number
  totalOrders: number
  activeOrders: number
  completedOrders: number
  pendingMaintenances: number
  revenueToday: number
  revenueThisWeek: number
  revenueTotal: number
  totalUsers: number
}
