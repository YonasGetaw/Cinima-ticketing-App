import {
  Building2,
  CalendarCheck,
  Film,
  Ticket,
  TrendingUp,
  Users,
  Wallet,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Card, CardContent } from "@/components/ui/card";
import { cn } from "@/lib/utils";
import type { DashboardMetric } from "../types";

const METRIC_ICONS: Record<
  DashboardMetric["icon"],
  React.ComponentType<{ className?: string }>
> = {
  revenue: Wallet,
  bookings: Ticket,
  tickets: CalendarCheck,
  movies: Film,
  customers: Users,
  cinemas: Building2,
};

const TONE_CLASSES: Record<DashboardMetric["badgeTone"], string> = {
  success: "bg-success/15 text-success border-success/30",
  info: "bg-info/15 text-info border-info/30",
  warning: "bg-primary/15 text-primary border-primary/30",
};

export function StatCard({ metric }: { metric: DashboardMetric }) {
  const Icon = METRIC_ICONS[metric.icon];

  return (
    <Card className="min-w-[155px] flex-1 rounded-none border-border bg-card">
      <CardContent className="flex flex-col gap-3 p-4">
        <div className="flex items-center justify-between gap-2">
          <span className="truncate text-xs font-medium text-muted-foreground">
            {metric.label}
          </span>
          <div className="flex h-7 w-7 shrink-0 items-center justify-center border border-border bg-secondary text-primary">
            <Icon className="h-3.5 w-3.5" />
          </div>
        </div>

        <div className="flex items-baseline justify-between gap-2">
          <span className="truncate text-lg font-bold tracking-tight tabular-nums text-foreground">
            {metric.value}
          </span>
          <Badge
            variant="outline"
            className={cn(
              "shrink-0 rounded-none px-1.5 py-0 text-[10px] font-semibold",
              TONE_CLASSES[metric.badgeTone]
            )}
          >
            {metric.badgeTone === "success" && (
              <TrendingUp className="mr-0.5 h-2.5 w-2.5" />
            )}
            {metric.badgeText}
          </Badge>
        </div>
      </CardContent>
    </Card>
  );
}
