"use client";

import { useState } from "react";
import {
  Area,
  AreaChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { cn } from "@/lib/utils";
import { CURRENCY_CODE } from "@/shared/constants";
import type { AnalyticsPeriod, ChartPoint } from "../types";
import { CHART_AXIS_TICK, CHART_TOOLTIP_STYLE } from "./chart-styles";

const PERIODS: { key: AnalyticsPeriod; label: string }[] = [
  { key: "daily", label: "Daily" },
  { key: "weekly", label: "Weekly" },
  { key: "monthly", label: "Monthly" },
];

export function RevenueChart({
  series,
}: {
  series: Record<AnalyticsPeriod, ChartPoint[]>;
}) {
  const [period, setPeriod] = useState<AnalyticsPeriod>("daily");
  const points = series[period];

  return (
    <Card className="rounded-none border-border bg-card lg:col-span-2">
      <CardHeader className="flex flex-col gap-3 pb-2 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <CardTitle className="text-base font-semibold">
            Revenue Analytics ({CURRENCY_CODE})
          </CardTitle>
          <p className="mt-0.5 text-xs text-muted-foreground">
            Ticket &amp; concession revenue across Ethiopian venues
          </p>
        </div>

        <div className="inline-flex border border-border bg-secondary p-0.5">
          {PERIODS.map((item) => (
            <button
              key={item.key}
              type="button"
              onClick={() => setPeriod(item.key)}
              className={cn(
                "px-3 py-1 text-xs font-medium transition-colors",
                period === item.key
                  ? "bg-primary text-primary-foreground"
                  : "text-muted-foreground hover:text-foreground"
              )}
            >
              {item.label}
            </button>
          ))}
        </div>
      </CardHeader>

      <CardContent className="pt-2">
        <div className="h-56 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart
              data={points}
              margin={{ top: 10, right: 12, left: 0, bottom: 0 }}
            >
              <defs>
                <linearGradient id="revenueArea" x1="0" y1="0" x2="0" y2="1">
                  <stop
                    offset="5%"
                    stopColor="var(--primary)"
                    stopOpacity={0.35}
                  />
                  <stop
                    offset="95%"
                    stopColor="var(--primary)"
                    stopOpacity={0}
                  />
                </linearGradient>
              </defs>
              <CartesianGrid
                stroke="var(--border)"
                strokeDasharray="3 3"
                vertical={false}
              />
              <XAxis
                dataKey="label"
                tickLine={false}
                axisLine={false}
                tick={CHART_AXIS_TICK}
              />
              <YAxis
                tickLine={false}
                axisLine={false}
                tick={CHART_AXIS_TICK}
                width={52}
                tickFormatter={(val: number) =>
                  val >= 1000 ? `${Math.round(val / 1000)}k` : String(val)
                }
              />
              <Tooltip
                contentStyle={CHART_TOOLTIP_STYLE}
                formatter={(val) => [
                  `${Number(val).toLocaleString("en-US")} ${CURRENCY_CODE}`,
                  "Revenue",
                ]}
              />
              <Area
                type="monotone"
                dataKey="value"
                stroke="var(--primary)"
                strokeWidth={2.5}
                fillOpacity={1}
                fill="url(#revenueArea)"
                activeDot={{ r: 5, fill: "var(--primary)" }}
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      </CardContent>
    </Card>
  );
}
