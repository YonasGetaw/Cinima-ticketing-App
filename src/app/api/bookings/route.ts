import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapBookingRow,
  type BookingRow,
} from "@/features/bookings/services/map-booking";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim().toLowerCase();
  const status = searchParams.get("status")?.trim();
  const paymentType = searchParams.get("paymentType")?.trim();

  let bookingsQuery = session.supabase
    .from("bookings")
    .select("*")
    .order("created_at", { ascending: false });

  if (status && status !== "ALL") {
    bookingsQuery = bookingsQuery.eq("payment_status", status);
  }
  if (paymentType && paymentType !== "ALL") {
    bookingsQuery = bookingsQuery.eq("payment_type", paymentType);
  }

  const [bookingsRes, profilesRes, showtimesRes, moviesRes, cinemasRes] =
    await Promise.all([
      bookingsQuery,
      session.supabase.from("profiles").select("id, full_name, phone_or_email"),
      session.supabase
        .from("showtimes")
        .select("id, movie_id, cinema_id, date, time"),
      session.supabase.from("movies").select("id, title"),
      session.supabase.from("cinemas").select("id, name"),
    ]);

  if (bookingsRes.error) {
    return apiError(bookingsRes.error.message, 500);
  }

  const profileMap = new Map(
    (
      (profilesRes.data ?? []) as {
        id: string;
        full_name: string | null;
        phone_or_email: string | null;
      }[]
    ).map((p) => [
      p.id,
      {
        name: p.full_name ?? "Customer",
        contact: p.phone_or_email ?? "",
      },
    ])
  );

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
        date: string;
        time: string;
      }[]
    ).map((s) => [s.id, s])
  );

  const mapped = ((bookingsRes.data ?? []) as BookingRow[])
    .map((row) => {
      const profile = profileMap.get(row.user_id);
      const showtime = showtimeMap.get(row.showtime_id);

      return mapBookingRow(row, {
        customerName: profile?.name ?? "Customer",
        customerContact: profile?.contact ?? "",
        movieTitle: showtime ? (movieMap.get(showtime.movie_id) ?? "") : "",
        cinemaName: showtime ? (cinemaMap.get(showtime.cinema_id) ?? "") : "",
        showDate: showtime?.date ?? "",
        showTime: showtime?.time ?? "",
      });
    })
    .filter((item) => {
      if (!search) {
        return true;
      }
      return (
        item.bookingReference.toLowerCase().includes(search) ||
        item.customerName.toLowerCase().includes(search) ||
        item.customerContact.toLowerCase().includes(search) ||
        item.movieTitle.toLowerCase().includes(search) ||
        item.cinemaName.toLowerCase().includes(search) ||
        item.seatsSummary.toLowerCase().includes(search)
      );
    });

  return apiSuccess(mapped);
}
