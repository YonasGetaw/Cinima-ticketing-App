import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { dashboardQuerySchema } from "@/features/dashboard/schemas";
import type {
  ChartPoint,
  DashboardOverviewData,
} from "@/features/dashboard/types";
import { CURRENCY_CODE } from "@/shared/constants";

const DAY_NAMES = ["Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"] as const;
const MONTH_NAMES = [
  "Jan",
  "Feb",
  "Mar",
  "Apr",
  "May",
  "Jun",
  "Jul",
  "Aug",
  "Sep",
  "Oct",
  "Nov",
  "Dec",
] as const;

function buildLastDaysSeries(
  rows: { date: string; amount: number }[],
  days: number,
  shortLabel = false
): ChartPoint[] {
  const buckets = new Map<string, { label: string; value: number }>();
  const now = new Date();

  for (let i = days - 1; i >= 0; i--) {
    const d = new Date(now);
    d.setDate(now.getDate() - i);
    const key = d.toISOString().slice(0, 10);
    const dayName = DAY_NAMES[d.getDay()];
    buckets.set(key, {
      label: shortLabel ? dayName[0] : dayName,
      value: 0,
    });
  }

  for (const row of rows) {
    const key = row.date.slice(0, 10);
    const bucket = buckets.get(key);
    if (bucket) {
      bucket.value += row.amount;
    }
  }

  return Array.from(buckets.values());
}

function buildWeeklySeries(
  rows: { date: string; amount: number }[]
): ChartPoint[] {
  const now = Date.now();
  const msPerWeek = 7 * 24 * 60 * 60 * 1000;
  const totals = [0, 0, 0, 0];

  for (const row of rows) {
    const diff = now - new Date(row.date).getTime();
    const weekIdx = Math.floor(diff / msPerWeek);
    if (weekIdx >= 0 && weekIdx < 4) {
      totals[3 - weekIdx] += row.amount;
    }
  }

  return totals.map((value, idx) => ({
    label: `Wk ${idx + 1}`,
    value,
  }));
}

function buildMonthlySeries(
  rows: { date: string; amount: number }[]
): ChartPoint[] {
  const buckets = new Map<string, { label: string; value: number }>();
  const now = new Date();

  for (let i = 5; i >= 0; i--) {
    const d = new Date(now.getFullYear(), now.getMonth() - i, 1);
    const key = `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}`;
    buckets.set(key, { label: MONTH_NAMES[d.getMonth()], value: 0 });
  }

  for (const row of rows) {
    const key = row.date.slice(0, 7);
    const bucket = buckets.get(key);
    if (bucket) {
      bucket.value += row.amount;
    }
  }

  return Array.from(buckets.values());
}

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const parsed = dashboardQuerySchema.safeParse({
    range: searchParams.get("range") ?? "30d",
  });

  if (!parsed.success) {
    return apiError("Invalid query parameter", 400, parsed.error.flatten());
  }

  const [moviesCountRes, customersCountRes, bookingsRes, paymentsRes] =
    await Promise.all([
      session.supabase
        .from("movies")
        .select("id", { count: "exact", head: true }),
      session.supabase
        .from("profiles")
        .select("id", { count: "exact", head: true })
        .eq("role", "CUSTOMER"),
      session.supabase.from("bookings").select("id, created_at"),
      session.supabase
        .from("payments")
        .select("amount_etb, paid_at, created_at")
        .eq("status", "SUCCESS"),
    ]);

  if (bookingsRes.error) {
    return apiError(bookingsRes.error.message, 500);
  }
  if (paymentsRes.error) {
    return apiError(paymentsRes.error.message, 500);
  }

  const paymentRows = (
    (paymentsRes.data ?? []) as {
      amount_etb: number;
      paid_at: string | null;
      created_at: string | null;
    }[]
  ).map((p) => ({
    date: p.paid_at ?? p.created_at ?? new Date().toISOString(),
    amount: Number(p.amount_etb ?? 0),
  }));

  const bookingRows = (
    (bookingsRes.data ?? []) as { id: string; created_at: string | null }[]
  ).map((b) => ({
    date: b.created_at ?? new Date().toISOString(),
    amount: 1,
  }));

  const totalRevenue = paymentRows.reduce((sum, p) => sum + p.amount, 0);
  const totalBookings = bookingRows.length;
  const activeMovies = moviesCountRes.count ?? 0;
  const registeredCustomers = customersCountRes.count ?? 0;

  const overview: DashboardOverviewData = {
    isDemoData: false,
    metrics: [
      {
        id: "revenue",
        label: `Total Revenue (${CURRENCY_CODE})`,
        value: `${totalRevenue.toLocaleString("en-US")} ${CURRENCY_CODE}`,
        badgeText: "Live",
        badgeTone: "success",
        subtitle: "Verified payments",
        icon: "revenue",
      },
      {
        id: "bookings",
        label: "Total Bookings",
        value: totalBookings.toLocaleString("en-US"),
        badgeText: "Live",
        badgeTone: "success",
        subtitle: "Confirmed & pending",
        icon: "bookings",
      },
      {
        id: "movies",
        label: "Active Movies",
        value: activeMovies.toLocaleString("en-US"),
        badgeText: "Catalog",
        badgeTone: "info",
        subtitle: "Active titles",
        icon: "movies",
      },
      {
        id: "customers",
        label: "Registered Customers",
        value: registeredCustomers.toLocaleString("en-US"),
        badgeText: "Accounts",
        badgeTone: "warning",
        subtitle: "Mobile app users",
        icon: "customers",
      },
    ],
    revenueAnalytics: {
      daily: buildLastDaysSeries(paymentRows, 7),
      weekly: buildWeeklySeries(paymentRows),
      monthly: buildMonthlySeries(paymentRows),
    },
    bookingVolume: buildLastDaysSeries(bookingRows, 7, true),
  };

  return apiSuccess(overview);
}
