import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { movieSchema } from "@/features/movies/schemas";
import {
  isUndefinedColumnError,
  mapMovieRow,
  toMovieBasePayload,
  toMovieDbPayload,
  type MovieRow,
} from "@/features/movies/services/map-movie";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const category = searchParams.get("category")?.trim();
  const language = searchParams.get("language")?.trim();
  const status = searchParams.get("status")?.trim();

  let query = session.supabase
    .from("movies")
    .select("*")
    .order("release_year", { ascending: false });

  if (category && category !== "ALL") {
    query = query.eq("category", category);
  }

  if (language && language !== "ALL") {
    query = query.eq("language", language);
  }

  if (search) {
    query = query.or(
      `title.ilike.%${search}%,title_amharic.ilike.%${search}%,director.ilike.%${search}%,genre.ilike.%${search}%`
    );
  }

  const { data, error } = await query;
  if (error) {
    return apiError(error.message, 500);
  }

  const mapped = ((data ?? []) as MovieRow[]).map(mapMovieRow).filter((m) => {
    if (!status || status === "ALL") {
      return true;
    }
    if (status === "NOW_SHOWING") {
      return m.isNowShowing;
    }
    if (status === "COMING_SOON") {
      return m.isComingSoon;
    }
    if (status === "FEATURED") {
      return m.isFeatured;
    }
    if (status === "STANDARD") {
      return !m.isNowShowing && !m.isComingSoon && !m.isFeatured;
    }
    return true;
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

  const parsed = movieSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `mov_${crypto.randomUUID().slice(0, 8)}`;
  let { data, error } = await session.supabase
    .from("movies")
    .insert({ id, ...toMovieDbPayload(parsed.data) })
    .select("*")
    .single();

  if (error && isUndefinedColumnError(error.code, error.message)) {
    ({ data, error } = await session.supabase
      .from("movies")
      .insert({ id, ...toMovieBasePayload(parsed.data) })
      .select("*")
      .single());
  }

  if (error || !data) {
    return apiError(error?.message ?? "Failed to create movie", 500);
  }

  return apiSuccess(mapMovieRow(data as MovieRow), 201);
}
