import type {
  Alert,
  KpiSnapshot,
  KpiSummary,
  ProductionOrder,
  Station,
  StationCycleStats,
  StationEvent,
} from "./types";

export const API_BASE =
  process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080";

export const WS_URL =
  process.env.NEXT_PUBLIC_WS_URL ?? "ws://localhost:8080/ws";

async function get<T>(path: string): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, { cache: "no-store" });
  if (!res.ok) {
    throw new Error(`GET ${path} failed with ${res.status}`);
  }
  return res.json();
}

export const api = {
  stations: () => get<Station[]>("/api/stations"),
  orders: () => get<ProductionOrder[]>("/api/orders"),
  alerts: (openOnly = false) => get<Alert[]>(`/api/alerts?openOnly=${openOnly}`),
  kpiSummary: () => get<KpiSummary>("/api/kpis/summary"),
  kpiHistory: (hours = 24) => get<KpiSnapshot[]>(`/api/kpis/history?hours=${hours}`),
  cycleTimes: (hours = 24) =>
    get<StationCycleStats[]>(`/api/analytics/cycle-times?hours=${hours}`),
  recentEvents: () => get<StationEvent[]>("/api/analytics/events/recent"),

  createOrder: async (body: {
    orderNumber: string;
    product: string;
    quantity: number;
  }): Promise<ProductionOrder> => {
    const res = await fetch(`${API_BASE}/api/orders`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body),
    });
    if (res.status === 409) {
      throw new Error("An order with this number already exists.");
    }
    if (!res.ok) {
      throw new Error("Could not create the order.");
    }
    return res.json();
  },

  acknowledgeAlert: async (id: number): Promise<Alert> => {
    const res = await fetch(`${API_BASE}/api/alerts/${id}/ack`, {
      method: "POST",
    });
    if (!res.ok) {
      throw new Error("Could not acknowledge the alert.");
    }
    return res.json();
  },
};
