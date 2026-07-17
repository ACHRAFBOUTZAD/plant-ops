"use client";

import { StatusDot } from "@/components/status";
import { formatMs, formatTime } from "@/lib/format";
import { useLiveData } from "@/lib/live-data";
import type { StationEvent } from "@/lib/types";

function eventLabel(e: StationEvent): string {
  switch (e.eventType) {
    case "CYCLE_COMPLETED":
      return `cycle finished in ${formatMs(e.cycleTimeMs)}${
        e.orderNumber ? ` on ${e.orderNumber}` : ""
      }`;
    case "STATUS_CHANGED":
      return `status changed to ${e.stationStatus?.toLowerCase()}`;
    case "ORDER_STARTED":
      return `started ${e.orderNumber ?? "an order"}`;
    case "ORDER_COMPLETED":
      return `completed ${e.orderNumber ?? "an order"}`;
  }
}

export default function OverviewPage() {
  const { stations, events, kpis } = useLiveData();

  const kpiItems = [
    { label: "Units / last hour", value: kpis ? String(kpis.throughputLastHour) : "—" },
    { label: "Avg cycle time", value: kpis ? formatMs(kpis.avgCycleTimeMsLastHour) : "—" },
    { label: "Stations running", value: kpis ? `${kpis.runningStations} / ${stations.length}` : "—" },
    { label: "Active orders", value: kpis ? String(kpis.activeOrders) : "—" },
    { label: "Open alerts", value: kpis ? String(kpis.openAlerts) : "—", alert: kpis ? kpis.openAlerts > 0 : false },
  ];

  return (
    <div className="grid gap-10 lg:grid-cols-[1fr_minmax(280px,340px)]">
      <div>
        <section aria-label="Key performance indicators">
          <dl className="grid grid-cols-2 gap-x-8 gap-y-6 border-y border-line py-5 sm:grid-cols-5">
            {kpiItems.map((item) => (
              <div key={item.label}>
                <dt className="text-xs uppercase tracking-widest text-ink-faint">
                  {item.label}
                </dt>
                <dd
                  className={`font-display mt-1 text-3xl font-700 ${
                    item.alert ? "text-down" : "text-ink"
                  }`}
                >
                  {item.value}
                </dd>
              </div>
            ))}
          </dl>
        </section>

        <section className="mt-10" aria-label="Stations">
          <h2 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
            Stations
          </h2>
          {stations.length === 0 ? (
            <p className="mt-4 text-sm text-ink-faint">
              Waiting for the backend. Stations appear here as soon as the feed
              is up.
            </p>
          ) : (
            <ul className="mt-4 grid gap-px overflow-hidden rounded-sm border border-line bg-line sm:grid-cols-2 xl:grid-cols-3">
              {stations.map((s) => (
                <li
                  key={s.code}
                  className={`bg-raised p-4 ${
                    s.status === "DOWN" ? "outline outline-1 -outline-offset-1 outline-down/60" : ""
                  }`}
                >
                  <div className="flex items-start justify-between gap-2">
                    <div>
                      <p className="font-display text-xl font-600">{s.name}</p>
                      <p className="mt-0.5 text-xs uppercase tracking-widest text-ink-faint">
                        {s.code} · {s.zone}
                      </p>
                    </div>
                    <StatusDot status={s.status} />
                  </div>
                  <div className="mt-4 flex justify-between text-sm text-ink-dim">
                    <span>Last cycle {formatMs(s.lastCycleTimeMs)}</span>
                    <span>{formatTime(s.lastEventAt)}</span>
                  </div>
                </li>
              ))}
            </ul>
          )}
        </section>
      </div>

      <aside
        aria-label="Live event feed"
        className="lg:sticky lg:top-8 lg:self-start lg:border-l lg:border-line lg:pl-8"
      >
        <h2 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
          Live feed
        </h2>
        {events.length === 0 ? (
          <p className="mt-4 text-sm text-ink-faint">
            No events yet. The feed fills up as stations report cycles and
            status changes.
          </p>
        ) : (
          <ol className="mt-4 max-h-96 overflow-y-auto pr-2 [mask-image:linear-gradient(to_bottom,black_calc(100%-2rem),transparent)] lg:max-h-[calc(100dvh-11rem)]">
            {events.map((e) => (
              <li
                key={e.id ?? `${e.stationCode}-${e.timestamp}`}
                className="feed-in border-b border-line/60 py-2.5 text-sm"
              >
                <span className="text-ink-faint">{formatTime(e.timestamp)}</span>{" "}
                <span className="font-medium text-amber">{e.stationCode}</span>{" "}
                <span className="text-ink-dim">{eventLabel(e)}</span>
              </li>
            ))}
          </ol>
        )}
      </aside>
    </div>
  );
}
