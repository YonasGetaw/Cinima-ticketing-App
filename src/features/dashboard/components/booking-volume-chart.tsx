"use client";

import {
  Bar,
  BarChart,
  CartesianGrid,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import type { ChartPoint } from "../types";
import { CHART_AXIS_TICK, CHART_TOOLTIP_STYLE } from "./chart-styles";

export function BookingVolumeChart({ data }: { data: ChartPoint[] }) {
  return (
    <Card className="rounded-none border-border bg-card">
      <CardHeader className="pb-2">
        <CardTitle className="text-base font-semibold">
          Booking Volume
        </CardTitle>
        <p className="mt-0.5 text-xs text-muted-foreground">
          Daily confirmed reservations
        </p>
      </CardHeader>

      <CardContent className="pt-2">
        <div className="h-56 w-full">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart
              data={data}
              margin={{ top: 10, right: 8, left: -16, bottom: 0 }}
            >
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
                width={40}
              />
              <Tooltip
                cursor={{ fill: "var(--secondary)", opacity: 0.45 }}
                contentStyle={CHART_TOOLTIP_STYLE}
                formatter={(val) => [
                  Number(val).toLocaleString("en-US"),
                  "Bookings",
                ]}
              />
              <Bar dataKey="value" fill="var(--primary)" radius={[0, 0, 0, 0]} />
            </BarChart>
          </ResponsiveContainer>
        </div>
      </CardContent>
    </Card>
  );
}
