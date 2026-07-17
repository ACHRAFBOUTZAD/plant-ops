"use client";

import { useState } from "react";
import { SEVERITY_STYLES } from "@/components/status";
import { formatTime } from "@/lib/format";
import { useLiveData } from "@/lib/live-data";

export default function AlertsPage() {
  const { alerts, acknowledgeAlert } = useLiveData();
  const [showAcked, setShowAcked] = useState(false);
  const [busyId, setBusyId] = useState<number | null>(null);

  const visible = showAcked ? alerts : alerts.filter((a) => !a.acknowledged);

  async function ack(id: number) {
    setBusyId(id);
    try {
      await acknowledgeAlert(id);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="max-w-3xl">
      <div className="flex flex-wrap items-center justify-between gap-4">
        <h1 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
          Alerts
        </h1>
        <label className="flex cursor-pointer items-center gap-2 text-xs uppercase tracking-wider text-ink-dim">
          <input
            type="checkbox"
            checked={showAcked}
            onChange={(e) => setShowAcked(e.target.checked)}
            className="accent-[var(--amber)]"
          />
          Show acknowledged
        </label>
      </div>

      {visible.length === 0 ? (
        <p className="mt-6 text-sm text-ink-faint">
          {showAcked
            ? "No alerts recorded yet."
            : "All clear — no open alerts on the line."}
        </p>
      ) : (
        <ul className="mt-6 space-y-3">
          {visible.map((a) => (
            <li
              key={a.id}
              className={`feed-in flex flex-wrap items-center gap-x-4 gap-y-2 border-l-2 bg-raised px-4 py-3 ${SEVERITY_STYLES[a.severity]} ${
                a.acknowledged ? "opacity-50" : ""
              }`}
            >
              <span className="text-xs font-semibold uppercase tracking-widest">
                {a.severity}
              </span>
              <span className="text-sm text-ink">{a.message}</span>
              <span className="ml-auto text-xs text-ink-faint">
                {formatTime(a.createdAt)}
              </span>
              {!a.acknowledged && (
                <button
                  onClick={() => ack(a.id)}
                  disabled={busyId === a.id}
                  className="rounded-sm border border-line px-3 py-1 text-xs uppercase tracking-wider text-ink-dim transition-colors hover:border-amber hover:text-amber disabled:opacity-50"
                >
                  {busyId === a.id ? "…" : "Acknowledge"}
                </button>
              )}
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
