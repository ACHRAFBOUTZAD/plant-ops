"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import type { ReactNode } from "react";
import { useLiveData } from "@/lib/live-data";

const NAV = [
  { href: "/", label: "Overview" },
  { href: "/orders", label: "Orders" },
  { href: "/analytics", label: "Analytics" },
  { href: "/alerts", label: "Alerts" },
];

export function Shell({ children }: { children: ReactNode }) {
  const pathname = usePathname();
  const { connected, alerts } = useLiveData();
  const openAlerts = alerts.filter((a) => !a.acknowledged).length;

  return (
    <div className="min-h-dvh">
      <header className="border-b border-line bg-inset">
        <div className="hazard h-1.5" aria-hidden />
        <div className="mx-auto flex max-w-7xl flex-wrap items-center gap-x-8 gap-y-2 px-4 py-3 sm:px-6">
          <Link href="/" className="flex items-baseline gap-2">
            <span className="font-display text-2xl font-800 uppercase tracking-wide text-amber">
              Plant Ops
            </span>
            <span className="hidden text-xs uppercase tracking-widest text-ink-faint sm:inline">
              Line 3 — Casablanca
            </span>
          </Link>

          <nav className="flex items-center gap-1 text-sm">
            {NAV.map((item) => {
              const active = pathname === item.href;
              return (
                <Link
                  key={item.href}
                  href={item.href}
                  className={`relative px-3 py-1.5 uppercase tracking-wider transition-colors ${
                    active
                      ? "text-amber"
                      : "text-ink-dim hover:text-ink"
                  }`}
                >
                  {item.label}
                  {item.href === "/alerts" && openAlerts > 0 && (
                    <span className="ml-1.5 inline-flex min-w-5 items-center justify-center rounded-full bg-down px-1 text-xs font-semibold text-white">
                      {openAlerts}
                    </span>
                  )}
                  {active && (
                    <span className="absolute inset-x-3 -bottom-[13px] h-0.5 bg-amber" />
                  )}
                </Link>
              );
            })}
          </nav>

          <div className="ml-auto flex items-center gap-2 text-xs uppercase tracking-widest">
            <span
              className={`size-2 rounded-full ${
                connected ? "bg-run pulse-dot" : "bg-down"
              }`}
            />
            <span className={connected ? "text-ink-dim" : "text-down"}>
              {connected ? "Live feed" : "Reconnecting"}
            </span>
          </div>
        </div>
      </header>

      <main className="mx-auto max-w-7xl px-4 py-8 sm:px-6">{children}</main>
    </div>
  );
}
