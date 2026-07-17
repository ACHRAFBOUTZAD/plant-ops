"use client";

import { useState, type FormEvent } from "react";
import { api } from "@/lib/api";
import { formatTime } from "@/lib/format";
import { useLiveData } from "@/lib/live-data";
import type { OrderStatus } from "@/lib/types";

const ORDER_STATUS_STYLES: Record<OrderStatus, string> = {
  QUEUED: "text-ink-dim",
  IN_PROGRESS: "text-amber",
  COMPLETED: "text-run",
  ON_HOLD: "text-maint",
};

export default function OrdersPage() {
  const { orders, refreshOrders } = useLiveData();
  const [form, setForm] = useState({ orderNumber: "", product: "", quantity: 10 });
  const [error, setError] = useState<string | null>(null);
  const [saving, setSaving] = useState(false);

  async function submit(e: FormEvent) {
    e.preventDefault();
    setError(null);
    setSaving(true);
    try {
      await api.createOrder(form);
      await refreshOrders();
      setForm({ orderNumber: "", product: "", quantity: 10 });
    } catch (err) {
      setError(err instanceof Error ? err.message : "Something went wrong.");
    } finally {
      setSaving(false);
    }
  }

  return (
    <div className="grid gap-10 lg:grid-cols-[1fr_minmax(280px,340px)]">
      <section aria-label="Production orders">
        <h1 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
          Production orders
        </h1>
        {orders.length === 0 ? (
          <p className="mt-4 text-sm text-ink-faint">
            No orders yet — create the first one from the panel on the right.
          </p>
        ) : (
          <div className="mt-4 overflow-x-auto">
            <table className="w-full min-w-[640px] border-collapse text-sm">
              <thead>
                <tr className="border-b border-line text-left text-xs uppercase tracking-widest text-ink-faint">
                  <th className="py-2 pr-4 font-medium">Order</th>
                  <th className="py-2 pr-4 font-medium">Product</th>
                  <th className="py-2 pr-4 font-medium">Progress</th>
                  <th className="py-2 pr-4 font-medium">Station</th>
                  <th className="py-2 pr-4 font-medium">Status</th>
                  <th className="py-2 font-medium">Updated</th>
                </tr>
              </thead>
              <tbody>
                {orders.map((o) => {
                  const pct =
                    o.quantity > 0
                      ? Math.round((o.completedQuantity / o.quantity) * 100)
                      : 0;
                  return (
                    <tr key={o.orderNumber} className="border-b border-line/60">
                      <td className="py-3 pr-4 font-medium text-amber">
                        {o.orderNumber}
                      </td>
                      <td className="py-3 pr-4">{o.product}</td>
                      <td className="py-3 pr-4">
                        <div className="flex items-center gap-3">
                          <div className="h-1.5 w-28 overflow-hidden rounded-full bg-inset">
                            <div
                              className={`h-full ${
                                o.status === "COMPLETED" ? "bg-run" : "bg-amber"
                              }`}
                              style={{ width: `${pct}%` }}
                            />
                          </div>
                          <span className="tabular-nums text-ink-dim">
                            {o.completedQuantity}/{o.quantity}
                          </span>
                        </div>
                      </td>
                      <td className="py-3 pr-4 text-ink-dim">
                        {o.currentStationCode ?? "—"}
                      </td>
                      <td
                        className={`py-3 pr-4 text-xs uppercase tracking-wider ${ORDER_STATUS_STYLES[o.status]}`}
                      >
                        {o.status.replace("_", " ").toLowerCase()}
                      </td>
                      <td className="py-3 text-ink-faint">
                        {formatTime(o.updatedAt)}
                      </td>
                    </tr>
                  );
                })}
              </tbody>
            </table>
          </div>
        )}
      </section>

      <aside className="lg:border-l lg:border-line lg:pl-8">
        <h2 className="font-display text-lg font-600 uppercase tracking-wider text-ink-dim">
          New order
        </h2>
        <form onSubmit={submit} className="mt-4 space-y-4">
          <label className="block">
            <span className="text-xs uppercase tracking-widest text-ink-faint">
              Order number
            </span>
            <input
              required
              value={form.orderNumber}
              onChange={(e) => setForm({ ...form, orderNumber: e.target.value })}
              placeholder="ORD-1050"
              className="mt-1 w-full rounded-sm border border-line bg-inset px-3 py-2 text-sm outline-none focus:border-amber"
            />
          </label>
          <label className="block">
            <span className="text-xs uppercase tracking-widest text-ink-faint">
              Product
            </span>
            <input
              required
              value={form.product}
              onChange={(e) => setForm({ ...form, product: e.target.value })}
              placeholder="Gearbox Housing"
              className="mt-1 w-full rounded-sm border border-line bg-inset px-3 py-2 text-sm outline-none focus:border-amber"
            />
          </label>
          <label className="block">
            <span className="text-xs uppercase tracking-widest text-ink-faint">
              Quantity
            </span>
            <input
              required
              type="number"
              min={1}
              value={form.quantity}
              onChange={(e) =>
                setForm({ ...form, quantity: Number(e.target.value) })
              }
              className="mt-1 w-full rounded-sm border border-line bg-inset px-3 py-2 text-sm outline-none focus:border-amber"
            />
          </label>
          {error && <p className="text-sm text-down">{error}</p>}
          <button
            type="submit"
            disabled={saving}
            className="w-full rounded-sm bg-amber px-4 py-2 text-sm font-semibold uppercase tracking-wider text-black transition-opacity hover:opacity-90 disabled:opacity-50"
          >
            {saving ? "Creating…" : "Queue order"}
          </button>
        </form>
      </aside>
    </div>
  );
}
