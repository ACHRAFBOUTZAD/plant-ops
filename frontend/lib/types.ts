export type StationStatus = "RUNNING" | "IDLE" | "DOWN" | "MAINTENANCE";
export type OrderStatus = "QUEUED" | "IN_PROGRESS" | "COMPLETED" | "ON_HOLD";
export type EventType =
  | "CYCLE_COMPLETED"
  | "STATUS_CHANGED"
  | "ORDER_STARTED"
  | "ORDER_COMPLETED";
export type AlertSeverity = "INFO" | "WARNING" | "CRITICAL";

export interface Station {
  code: string;
  name: string;
  zone: string;
  status: StationStatus;
  lastEventAt: string | null;
  lastCycleTimeMs: number | null;
}

export interface ProductionOrder {
  id: number;
  orderNumber: string;
  product: string;
  quantity: number;
  completedQuantity: number;
  status: OrderStatus;
  currentStationCode: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface StationEvent {
  id: number;
  stationCode: string;
  orderNumber: string | null;
  eventType: EventType;
  stationStatus: StationStatus | null;
  cycleTimeMs: number | null;
  timestamp: string;
}

export interface Alert {
  id: number;
  stationCode: string;
  severity: AlertSeverity;
  message: string;
  acknowledged: boolean;
  createdAt: string;
}

export interface KpiSummary {
  throughputLastHour: number;
  avgCycleTimeMsLastHour: number | null;
  runningStations: number;
  downStations: number;
  openAlerts: number;
  activeOrders: number;
  capturedAt: string;
}

export interface KpiSnapshot {
  id: number;
  throughput: number;
  avgCycleTimeMs: number;
  runningStations: number;
  downStations: number;
  openAlerts: number;
  activeOrders: number;
  capturedAt: string;
}

export interface StationCycleStats {
  stationCode: string;
  avgCycleTimeMs: number | null;
  cycles: number;
}
