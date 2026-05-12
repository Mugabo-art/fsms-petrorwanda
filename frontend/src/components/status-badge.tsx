import { cn } from "@/lib/utils";

type Status = "good" | "warning" | "critical" | "neutral";

const map: Record<Status, string> = {
  good: "bg-success/15 text-success border-success/30",
  warning: "bg-warning/15 text-warning border-warning/30",
  critical: "bg-destructive/15 text-destructive border-destructive/30",
  neutral: "bg-muted text-muted-foreground border-border",
};

export function StatusBadge({ status, children, className }: { status: Status; children: React.ReactNode; className?: string }) {
  return (
    <span className={cn("inline-flex items-center gap-1.5 rounded-full border px-2.5 py-0.5 text-xs font-medium", map[status], className)}>
      <span className={cn("h-1.5 w-1.5 rounded-full",
        status === "good" && "bg-success",
        status === "warning" && "bg-warning",
        status === "critical" && "bg-destructive",
        status === "neutral" && "bg-muted-foreground")}/>
      {children}
    </span>
  );
}
