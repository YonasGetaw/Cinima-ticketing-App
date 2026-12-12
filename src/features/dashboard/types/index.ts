export type DashboardRange = "7d" | "30d" | "90d";
export type AnalyticsPeriod = "daily" | "weekly" | "monthly";

export type DashboardMetric = {
  id: string;
  label: string;
  value: string;
  badgeText: string;
  badgeTone: "success" | "info" | "warning";
  subtitle: string;
  icon: "revenue" | "bookings" | "tickets" | "movies" | "customers" | "cinemas";
};

export type ChartPoint = {
  label: string;
  value: number;
};

export type DashboardOverviewData = {
  isDemoData: boolean;
  metrics: DashboardMetric[];
  revenueAnalytics: Record<AnalyticsPeriod, ChartPoint[]>;
  bookingVolume: ChartPoint[];
};
