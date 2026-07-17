import type { AlertSeverity, StationStatus } from "@/lib/types";

export const STATUS_STYLES: Record<
  StationStatus,
  { dot: string; text: string; label: string }
> = {
  RUNNING: { dot: "bg-run", text: "text-run", label: "Running" },
  IDLE: { dot: "bg-idle", text: "text-ink-dim", label: "Idle" },
  DOWN: { dot: "bg-down", text: "text-down", label: "Down" },
  MAINTENANCE: { dot: "bg-maint", text: "text-maint", label: "Maintenance" },
};

export function StatusDot({ status }: { status: StationStatus }) {
  const style = STATUS_STYLES[status];
  return (
    <span className="inline-flex items-center gap-1.5">
      <span
        className={`size-2 rounded-full ${style.dot} ${
          status === "RUNNING" ? "pulse-dot" : ""
        }`}
      />
      <span className={`text-xs uppercase tracking-wider ${style.text}`}>
        {style.label}
      </span>
    </span>
  );
}

export const SEVERITY_STYLES: Record<AlertSeverity, string> = {
  INFO: "text-maint border-maint/40",
  WARNING: "text-amber border-amber/40",
  CRITICAL: "text-down border-down/50",
};
