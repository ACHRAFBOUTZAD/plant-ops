"use client";

import { useEffect, useState } from "react";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Line,
  LineChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { api } from "@/lib/api";
import { formatClock } from "@/lib/format";
import type { KpiSnapshot, StationCycleStats } from "@/lib/types";

const CHART_INK = "oklch(0.68 0.015 82)";
const CHART_LINE = "oklch(0.32 0.012 80)";
const CHART_AMBER = "oklch(0.78 0.16 75)";
const CHART_GREEN = "oklch(0.72 0.17 150)";

export default function AnalyticsPage() {
  const [history, setHistory] = useState<KpiSnapshot[]>([]);
  const [cycleStats, setCycleStats] = useState<StationCycleStats[]>([]);
  const [hours, setHours] = useState(24);
  const [loaded, setLoaded] = useState(false);

  useEffect(() => {
    let cancelled = false;
    async function load() {
      const [h, c] = await Promise.allSettled([
        api.kpiHistory(hours),
        api.cycleTimes(hours),
      ]);
      if (cancelled) return;
      if (h.status === "fulfilled") setHistory(h.value);
      if (c.status === "fulfilled") setCycleStats(c.value);
      setLoaded(true);
    }
    load();
    const id = setInterval(load, 60000);
    return () => {
      cancelled = true;
      clearInterval(id);
    };
  }, [hours]);

  const historyData = history.map((s) => ({
    time: formatClock(s.capturedAt),
    throughput: s.throughput,
    cycleTime: Math.round(s.avgCycleTimeMs / 100) / 10,
  }));

  const cycleData = cycleStats.map((s) => ({
    station: s.stationCode,
    avg: s.avgCycleTimeMs ? Math.round(s.avgCycleTimeMs / 100) / 10 : 0,
    cycles: s.cycles,
  }));

  return (
    <div>
      <div className="flex flex-wrap items-end justify-between gap-4">
        <h1 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
          Historical KPIs
        </h1>
        <div className="flex gap-1 text-xs uppercase tracking-wider">
          {[6, 24, 72].map((h) => (
            <button
              key={h}
              onClick={() => setHours(h)}
              className={`border px-3 py-1.5 transition-colors ${
                hours === h
                  ? "border-amber text-amber"
                  : "border-line text-ink-dim hover:text-ink"
              }`}
            >
              {h}h
            </button>
          ))}
        </div>
      </div>

      {loaded && history.length === 0 && (
        <p className="mt-6 text-sm text-ink-faint">
          No snapshots recorded in this window yet. The backend captures one
          KPI snapshot per minute while it runs.
        </p>
      )}

      <div className="mt-8 grid gap-12 xl:grid-cols-2">
        <section aria-label="Throughput over time">
          <h2 className="text-xs uppercase tracking-widest text-ink-faint">
            Throughput — units in the previous hour
          </h2>
          <div className="mt-4 h-64">
            <ResponsiveContainer>
              <LineChart data={historyData}>
                <CartesianGrid stroke={CHART_LINE} strokeDasharray="2 6" vertical={false} />
                <XAxis dataKey="time" stroke={CHART_INK} fontSize={11} tickLine={false} />
                <YAxis stroke={CHART_INK} fontSize={11} tickLine={false} axisLine={false} width={36} />
                <Tooltip
                  contentStyle={{
                    background: "oklch(0.155 0.008 80)",
                    border: `1px solid ${CHART_LINE}`,
                    fontSize: 12,
                  }}
                  labelStyle={{ color: CHART_INK }}
                />
                <Line
                  type="monotone"
                  dataKey="throughput"
                  stroke={CHART_AMBER}
                  strokeWidth={2}
                  dot={false}
                  name="Units"
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section aria-label="Cycle time over time">
          <h2 className="text-xs uppercase tracking-widest text-ink-faint">
            Average cycle time (seconds)
          </h2>
          <div className="mt-4 h-64">
            <ResponsiveContainer>
              <LineChart data={historyData}>
                <CartesianGrid stroke={CHART_LINE} strokeDasharray="2 6" vertical={false} />
                <XAxis dataKey="time" stroke={CHART_INK} fontSize={11} tickLine={false} />
                <YAxis stroke={CHART_INK} fontSize={11} tickLine={false} axisLine={false} width={36} />
                <Tooltip
                  contentStyle={{
                    background: "oklch(0.155 0.008 80)",
                    border: `1px solid ${CHART_LINE}`,
                    fontSize: 12,
                  }}
                  labelStyle={{ color: CHART_INK }}
                />
                <Line
                  type="monotone"
                  dataKey="cycleTime"
                  stroke={CHART_GREEN}
                  strokeWidth={2}
                  dot={false}
                  name="Seconds"
                />
              </LineChart>
            </ResponsiveContainer>
          </div>
        </section>

        <section aria-label="Cycle time by station" className="xl:col-span-2">
          <h2 className="text-xs uppercase tracking-widest text-ink-faint">
            Cycle time by station — last {hours}h (seconds, with cycle counts)
          </h2>
          <div className="mt-4 h-72">
            <ResponsiveContainer>
              <BarChart data={cycleData}>
                <CartesianGrid stroke={CHART_LINE} strokeDasharray="2 6" vertical={false} />
                <XAxis dataKey="station" stroke={CHART_INK} fontSize={11} tickLine={false} />
                <YAxis stroke={CHART_INK} fontSize={11} tickLine={false} axisLine={false} width={36} />
                <Tooltip
                  cursor={{ fill: "oklch(0.225 0.01 80)" }}
                  contentStyle={{
                    background: "oklch(0.155 0.008 80)",
                    border: `1px solid ${CHART_LINE}`,
                    fontSize: 12,
                  }}
                  labelStyle={{ color: CHART_INK }}
                />
                <Bar dataKey="avg" fill={CHART_AMBER} name="Avg cycle (s)" maxBarSize={48} />
              </BarChart>
            </ResponsiveContainer>
          </div>
        </section>
      </div>
    </div>
  );
}
