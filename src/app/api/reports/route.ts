import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { reportQuerySchema } from "@/features/reports/schemas";
import type {
  PaymentBreakdownItem,
  ReportsData,
  TopPerformanceItem,
} from "@/features/reports/types";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const parsed = reportQuerySchema.safeParse({
    range: searchParams.get("range") ?? "30d",
  });

  if (!parsed.success) {
    return apiError("Invalid query parameter", 400, parsed.error.flatten());
  }

  const range = parsed.data.range;
  const sinceIso =
    range === "all"
      ? null
      : new Date(
          Date.now() -
            (range === "7d" ? 7 : range === "90d" ? 90 : 30) *
              24 *
              60 *
              60 *
              1000
        ).toISOString();

  let bookingsQuery = session.supabase
    .from("bookings")
    .select("id, showtime_id, total_price_etb, payment_status, payment_type");
  let paymentsQuery = session.supabase
    .from("payments")
    .select("amount_etb, payment_method, status");
  let snackOrdersQuery = session.supabase
    .from("snack_orders")
    .select("total_price_etb, status");

  if (sinceIso) {
    bookingsQuery = bookingsQuery.gte("created_at", sinceIso);
    paymentsQuery = paymentsQuery.gte("created_at", sinceIso);
    snackOrdersQuery = snackOrdersQuery.gte("created_at", sinceIso);
  }

  const [bookingsRes, paymentsRes, snackOrdersRes, showtimesRes, moviesRes, cinemasRes] =
    await Promise.all([
      bookingsQuery,
      paymentsQuery,
      snackOrdersQuery,
      session.supabase.from("showtimes").select("id, movie_id, cinema_id"),
      session.supabase.from("movies").select("id, title"),
      session.supabase.from("cinemas").select("id, name"),
    ]);

  if (bookingsRes.error) {
    return apiError(bookingsRes.error.message, 500);
  }

  const bookings = (bookingsRes.data ?? []) as {
    id: string;
    showtime_id: string;
    total_price_etb: number;
    payment_status: string | null;
    payment_type: string | null;
  }[];

  const payments = (paymentsRes.data ?? []) as {
    amount_etb: number;
    payment_method: string;
    status: string;
  }[];

  const snackOrders = (snackOrdersRes.error ? [] : (snackOrdersRes.data ?? [])) as {
    total_price_etb: number;
    status: string;
  }[];

  const movieMap = new Map(
    ((moviesRes.data ?? []) as { id: string; title: string }[]).map((m) => [
      m.id,
      m.title,
    ])
  );
  const cinemaMap = new Map(
    ((cinemasRes.data ?? []) as { id: string; name: string }[]).map((c) => [
      c.id,
      c.name,
    ])
  );
  const showtimeMap = new Map(
    (
      (showtimesRes.data ?? []) as {
        id: string;
        movie_id: string;
        cinema_id: string;
      }[]
    ).map((s) => [s.id, s])
  );

  const confirmedBookings = bookings.filter(
    (b) => (b.payment_status ?? "CONFIRMED") === "CONFIRMED"
  );
  const cancelledBookings = bookings.filter(
    (b) => b.payment_status === "CANCELLED"
  ).length;

  const totalTicketRevenueEtb = confirmedBookings.reduce(
    (sum, b) => sum + Number(b.total_price_etb ?? 0),
    0
  );

  const totalSnackRevenueEtb = snackOrders
    .filter((o) => o.status !== "CANCELLED")
    .reduce((sum, o) => sum + Number(o.total_price_etb ?? 0), 0);

  const totalRevenueEtb = totalTicketRevenueEtb + totalSnackRevenueEtb;
  const averageOrderEtb =
    confirmedBookings.length > 0
      ? Math.round(totalTicketRevenueEtb / confirmedBookings.length)
      : 0;

  const methodAgg = new Map<string, { count: number; amountEtb: number }>();
  for (const p of payments) {
    if (p.status !== "SUCCESS") {
      continue;
    }
    const prev = methodAgg.get(p.payment_method) ?? { count: 0, amountEtb: 0 };
    methodAgg.set(p.payment_method, {
      count: prev.count + 1,
      amountEtb: prev.amountEtb + Number(p.amount_etb ?? 0),
    });
  }

  const paymentBreakdown: PaymentBreakdownItem[] = Array.from(
    methodAgg.entries()
  )
    .map(([method, stats]) => ({ method, ...stats }))
    .sort((a, b) => b.amountEtb - a.amountEtb);

  const movieAgg = new Map<string, { bookings: number; revenueEtb: number }>();
  const cinemaAgg = new Map<string, { bookings: number; revenueEtb: number }>();

  for (const b of confirmedBookings) {
    const showtime = showtimeMap.get(b.showtime_id);
    if (!showtime) {
      continue;
    }
    const amount = Number(b.total_price_etb ?? 0);

    const movieName = movieMap.get(showtime.movie_id) ?? "Unknown Movie";
    const mPrev = movieAgg.get(movieName) ?? { bookings: 0, revenueEtb: 0 };
    movieAgg.set(movieName, {
      bookings: mPrev.bookings + 1,
      revenueEtb: mPrev.revenueEtb + amount,
    });

    const cinemaName = cinemaMap.get(showtime.cinema_id) ?? "Unknown Cinema";
    const cPrev = cinemaAgg.get(cinemaName) ?? { bookings: 0, revenueEtb: 0 };
    cinemaAgg.set(cinemaName, {
      bookings: cPrev.bookings + 1,
      revenueEtb: cPrev.revenueEtb + amount,
    });
  }

  const toTopList = (
    map: Map<string, { bookings: number; revenueEtb: number }>
  ): TopPerformanceItem[] =>
    Array.from(map.entries())
      .map(([name, stats]) => ({ name, ...stats }))
      .sort((a, b) => b.revenueEtb - a.revenueEtb)
      .slice(0, 6);

  const result: ReportsData = {
    range,
    generatedAt: new Date().toISOString(),
    summary: {
      totalTicketRevenueEtb,
      totalSnackRevenueEtb,
      totalRevenueEtb,
      totalBookings: bookings.length,
      confirmedBookings: confirmedBookings.length,
      cancelledBookings,
      averageOrderEtb,
    },
    paymentBreakdown,
    topMovies: toTopList(movieAgg),
    topCinemas: toTopList(cinemaAgg),
  };

  return apiSuccess(result);
}
