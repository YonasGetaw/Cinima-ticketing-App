import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { showtimeSchema } from "@/features/showtimes/schemas";
import {
  mapShowtimeRow,
  toShowtimeDbPayload,
  type ShowtimeRow,
} from "@/features/showtimes/services/map-showtime";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim().toLowerCase();
  const movieId = searchParams.get("movieId")?.trim();
  const cinemaId = searchParams.get("cinemaId")?.trim();
  const date = searchParams.get("date")?.trim();

  let showtimesQuery = session.supabase
    .from("showtimes")
    .select("*")
    .order("date", { ascending: true })
    .order("time", { ascending: true });

  if (movieId && movieId !== "ALL") {
    showtimesQuery = showtimesQuery.eq("movie_id", movieId);
  }
  if (cinemaId && cinemaId !== "ALL") {
    showtimesQuery = showtimesQuery.eq("cinema_id", cinemaId);
  }
  if (date) {
    showtimesQuery = showtimesQuery.eq("date", date);
  }

  const [showtimesRes, moviesRes, cinemasRes] = await Promise.all([
    showtimesQuery,
    session.supabase.from("movies").select("id, title"),
    session.supabase.from("cinemas").select("id, name"),
  ]);

  if (showtimesRes.error) {
    return apiError(showtimesRes.error.message, 500);
  }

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

  const mapped = ((showtimesRes.data ?? []) as ShowtimeRow[])
    .map((row) =>
      mapShowtimeRow(
        row,
        movieMap.get(row.movie_id) ?? "",
        cinemaMap.get(row.cinema_id) ?? ""
      )
    )
    .filter((item) => {
      if (!search) {
        return true;
      }
      return (
        item.movieTitle.toLowerCase().includes(search) ||
        item.cinemaName.toLowerCase().includes(search) ||
        item.hallName.toLowerCase().includes(search) ||
        item.format.toLowerCase().includes(search)
      );
    });

  return apiSuccess(mapped);
}

export async function POST(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = showtimeSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `st_${crypto.randomUUID().slice(0, 8)}`;
  const payload = { id, ...toShowtimeDbPayload(parsed.data) };

  const { data, error } = await session.supabase
    .from("showtimes")
    .insert(payload)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Failed to create showtime", 500);
  }

  return apiSuccess(mapShowtimeRow(data as ShowtimeRow), 201);
}
