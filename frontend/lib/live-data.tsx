"use client";

import { Client } from "@stomp/stompjs";
import {
  createContext,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from "react";
import { api, WS_URL } from "./api";
import type {
  Alert,
  KpiSummary,
  ProductionOrder,
  Station,
  StationEvent,
} from "./types";

interface LiveData {
  connected: boolean;
  stations: Station[];
  orders: ProductionOrder[];
  alerts: Alert[];
  events: StationEvent[];
  kpis: KpiSummary | null;
  acknowledgeAlert: (id: number) => Promise<void>;
  refreshOrders: () => Promise<void>;
}

const LiveDataContext = createContext<LiveData | null>(null);

const MAX_EVENTS = 60;

export function LiveDataProvider({ children }: { children: ReactNode }) {
  const [connected, setConnected] = useState(false);
  const [stations, setStations] = useState<Station[]>([]);
  const [orders, setOrders] = useState<ProductionOrder[]>([]);
  const [alerts, setAlerts] = useState<Alert[]>([]);
  const [events, setEvents] = useState<StationEvent[]>([]);
  const [kpis, setKpis] = useState<KpiSummary | null>(null);
  const clientRef = useRef<Client | null>(null);

  useEffect(() => {
    let cancelled = false;

    async function seed() {
      const results = await Promise.allSettled([
        api.stations(),
        api.orders(),
        api.alerts(),
        api.recentEvents(),
        api.kpiSummary(),
      ]);
      if (cancelled) return;
      if (results[0].status === "fulfilled") setStations(results[0].value);
      if (results[1].status === "fulfilled") setOrders(results[1].value);
      if (results[2].status === "fulfilled") setAlerts(results[2].value);
      if (results[3].status === "fulfilled") setEvents(results[3].value);
      if (results[4].status === "fulfilled") setKpis(results[4].value);
    }
    seed();

    const client = new Client({
      brokerURL: WS_URL,
      reconnectDelay: 4000,
      onConnect: () => {
        setConnected(true);
        client.subscribe("/topic/stations", (msg) => {
          const station: Station = JSON.parse(msg.body);
          setStations((prev) => {
            const next = prev.filter((s) => s.code !== station.code);
            next.push(station);
            return next.sort((a, b) => a.code.localeCompare(b.code));
          });
        });
        client.subscribe("/topic/orders", (msg) => {
          const order: ProductionOrder = JSON.parse(msg.body);
          setOrders((prev) => {
            const idx = prev.findIndex((o) => o.orderNumber === order.orderNumber);
            if (idx === -1) return [order, ...prev];
            const next = [...prev];
            next[idx] = order;
            return next;
          });
        });
        client.subscribe("/topic/alerts", (msg) => {
          const alert: Alert = JSON.parse(msg.body);
          setAlerts((prev) => [alert, ...prev].slice(0, 100));
        });
        client.subscribe("/topic/events", (msg) => {
          const event: StationEvent = JSON.parse(msg.body);
          setEvents((prev) => [event, ...prev].slice(0, MAX_EVENTS));
        });
        client.subscribe("/topic/kpis", (msg) => {
          setKpis(JSON.parse(msg.body));
        });
      },
      onDisconnect: () => setConnected(false),
      onWebSocketClose: () => setConnected(false),
    });
    client.activate();
    clientRef.current = client;

    return () => {
      cancelled = true;
      client.deactivate();
    };
  }, []);

  const value = useMemo<LiveData>(
    () => ({
      connected,
      stations,
      orders,
      alerts,
      events,
      kpis,
      acknowledgeAlert: async (id: number) => {
        const updated = await api.acknowledgeAlert(id);
        setAlerts((prev) => prev.map((a) => (a.id === id ? updated : a)));
      },
      refreshOrders: async () => {
        setOrders(await api.orders());
      },
    }),
    [connected, stations, orders, alerts, events, kpis],
  );

  return (
    <LiveDataContext.Provider value={value}>{children}</LiveDataContext.Provider>
  );
}

export function useLiveData(): LiveData {
  const ctx = useContext(LiveDataContext);
  if (!ctx) throw new Error("useLiveData must be used within LiveDataProvider");
  return ctx;
}
