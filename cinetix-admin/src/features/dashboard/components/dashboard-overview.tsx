"use client";

import { useQuery } from "@tanstack/react-query";
import { Button } from "@/components/ui/button";
import { Skeleton } from "@/components/ui/skeleton";
import { getDashboardOverview } from "../services";
import { BookingVolumeChart } from "./booking-volume-chart";
import { RevenueChart } from "./revenue-chart";
import { StatCard } from "./stat-card";

export function DashboardOverview() {
  const { data, isLoading, isError, refetch } = useQuery({
    queryKey: ["dashboard", "overview", "30d"],
    queryFn: () => getDashboardOverview("30d"),
  });

  return (
    <div className="space-y-6">
      {isLoading && (
        <div className="space-y-6">
          <div className="flex flex-row gap-3 overflow-x-auto">
            {Array.from({ length: 4 }).map((_, idx) => (
              <Skeleton
                key={idx}
                className="h-24 min-w-[180px] flex-1 rounded-none"
              />
            ))}
          </div>
          <div className="grid grid-cols-1 gap-4 lg:grid-cols-3">
            <Skeleton className="h-72 w-full rounded-none lg:col-span-2" />
            <Skeleton className="h-72 w-full rounded-none" />
          </div>
        </div>
      )}

      {isError && (
        <div className="flex items-center justify-between border border-destructive/40 bg-destructive/10 p-4 text-sm text-destructive">
          <span>Failed to load dashboard metrics.</span>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => refetch()}
            className="rounded-none"
          >
            Retry
          </Button>
        </div>
      )}

      {data && (
        <>
          <div className="flex flex-row gap-3 overflow-x-auto">
            {data.metrics.map((metric) => (
              <StatCard key={metric.id} metric={metric} />
            ))}
          </div>

          <div className="grid grid-cols-1 gap-4 lg:grid-cols-3">
            <RevenueChart series={data.revenueAnalytics} />
            <BookingVolumeChart data={data.bookingVolume} />
          </div>
        </>
      )}
    </div>
  );
}
