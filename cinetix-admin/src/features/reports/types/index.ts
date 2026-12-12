export type ReportRange = "7d" | "30d" | "90d" | "all";

export type ReportSummary = {
  totalTicketRevenueEtb: number;
  totalSnackRevenueEtb: number;
  totalRevenueEtb: number;
  totalBookings: number;
  confirmedBookings: number;
  cancelledBookings: number;
  averageOrderEtb: number;
};

export type PaymentBreakdownItem = {
  method: string;
  count: number;
  amountEtb: number;
};

export type TopPerformanceItem = {
  name: string;
  bookings: number;
  revenueEtb: number;
};

export type ReportsData = {
  range: ReportRange;
  generatedAt: string;
  summary: ReportSummary;
  paymentBreakdown: PaymentBreakdownItem[];
  topMovies: TopPerformanceItem[];
  topCinemas: TopPerformanceItem[];
};
