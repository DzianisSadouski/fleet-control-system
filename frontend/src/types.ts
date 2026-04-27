export type PageResponse<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

export type RoleName = 'ROLE_ADMIN' | 'ROLE_DISPATCHER' | 'ROLE_ANALYST' | 'ROLE_DRIVER';

export type User = {
  id: number;
  email: string;
  fullName: string;
  role: RoleName | string;
  active: boolean;
};

export type AuthResponse = {
  accessToken: string;
  refreshToken: string;
  tokenType: string;
  user: User;
};

export type Vehicle = {
  id: number;
  plateNumber: string;
  vin: string;
  model: string;
  manufactureYear: number;
  fuelType: 'DIESEL' | 'GASOLINE' | 'LPG' | 'ELECTRIC' | 'HYBRID';
  tankCapacityLiters: number;
  averageConsumptionPer100km: number;
  odometerKm: number;
  status: 'ACTIVE' | 'IN_SERVICE' | 'MAINTENANCE' | 'DECOMMISSIONED';
  assignedDriverId?: number;
  assignedDriverName?: string;
};

export type Driver = {
  id: number;
  fullName: string;
  licenseNumber: string;
  phone?: string;
  status: 'AVAILABLE' | 'ON_ROUTE' | 'VACATION' | 'BLOCKED';
};

export type Telemetry = {
  id: number;
  vehicleId: number;
  plateNumber: string;
  recordedAt: string;
  latitude: number;
  longitude: number;
  speedKmh: number;
  odometerKm: number;
  fuelLevelLiters: number;
  engineOn: boolean;
  externalTempC?: number;
};

export type FuelTransaction = {
  id: number;
  vehicleId: number;
  plateNumber: string;
  driverId?: number;
  driverName?: string;
  fuelCardId?: number;
  transactionTime: string;
  liters: number;
  amount: number;
  stationName?: string;
  odometerKm: number;
};

export type FuelReport = {
  vehicleId: number;
  plateNumber: string;
  from: string;
  to: string;
  totalLiters: number;
  totalAmount: number;
  distanceKm: number;
  actualConsumptionPer100km: number;
  expectedConsumptionPer100km: number;
  deviationPercent: number;
  anomalyDetected: boolean;
};

export type RouteAssignment = {
  id: number;
  vehicleId: number;
  plateNumber: string;
  driverId?: number;
  driverName?: string;
  originAddress: string;
  destinationAddress: string;
  plannedDistanceKm: number;
  plannedDurationMinutes: number;
  weatherSummary?: string;
  status: 'PLANNED' | 'IN_PROGRESS' | 'COMPLETED' | 'CANCELLED';
};

export type MaintenanceTask = {
  id: number;
  vehicleId: number;
  plateNumber: string;
  title: string;
  dueAt?: string;
  odometerDue?: number;
  status: 'PLANNED' | 'IN_PROGRESS' | 'DONE' | 'CANCELLED';
  cost?: number;
  description?: string;
};

export type Alert = {
  id: number;
  vehicleId?: number;
  plateNumber?: string;
  type: string;
  severity: 'INFO' | 'WARNING' | 'CRITICAL';
  message: string;
  createdAt: string;
  resolvedAt?: string;
  resolvedBy?: string;
};

export type Dashboard = {
  vehiclesTotal: number;
  vehiclesActive: number;
  driversAvailable: number;
  openAlerts: number;
  fuelSpentMonth: number;
  fuelLitersMonth: number;
  averageFleetConsumption: number;
  vehicleHealth: Array<{
    vehicleId: number;
    plateNumber: string;
    model: string;
    fuelLevelLiters: number;
    odometerKm: number;
    status: string;
    lastSeen: string;
  }>;
};

export type FleetAnalytics = {
  telemetryRecords24h: number;
  activeVehicles: number;
  criticalOpenAlerts: number;
  totalFuelLiters: number;
  totalFuelAmount: number;
  averageRecordedFuelLevel: number;
  topFuelConsumers: Array<{
    vehicleId: number;
    plateNumber: string;
    model: string;
    liters: number;
    amount: number;
  }>;
};

export type UseCaseInfo = {
  beanName: string;
  name: string;
  description: string;
  className: string;
};
