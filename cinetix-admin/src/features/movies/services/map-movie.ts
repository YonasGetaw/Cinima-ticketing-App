import type { MovieInput } from "../schemas";
import type { CastMember, Movie } from "../types";

export type MovieRow = {
  id: string;
  title: string;
  title_amharic: string | null;
  subtitle?: string | null;
  production?: string | null;
  casts?: CastMember[] | null;
  genre: string;
  category: string;
  rating: number | null;
  duration_minutes: number | null;
  release_year: number | null;
  language: string | null;
  synopsis: string | null;
  director: string | null;
  poster_url: string | null;
  backdrop_url: string | null;
  trailer_url: string | null;
  is_featured: boolean | null;
  is_now_showing?: boolean | null;
  is_coming_soon?: boolean | null;
  created_at?: string | null;
};

export function mapMovieRow(row: MovieRow): Movie {
  return {
    id: row.id,
    title: row.title,
    titleAmharic: row.title_amharic,
    subtitle: row.subtitle ?? null,
    production: row.production ?? null,
    casts: Array.isArray(row.casts) ? row.casts : [],
    genre: row.genre,
    category: row.category,
    rating: Number(row.rating ?? 4.5),
    durationMinutes: Number(row.duration_minutes ?? 120),
    releaseYear: Number(row.release_year ?? 2025),
    language: row.language ?? "Amharic",
    synopsis: row.synopsis,
    director: row.director,
    posterUrl: row.poster_url,
    backdropUrl: row.backdrop_url,
    trailerUrl: row.trailer_url,
    isFeatured: Boolean(row.is_featured),
    isNowShowing: Boolean(row.is_now_showing),
    isComingSoon:
      row.is_coming_soon != null
        ? Boolean(row.is_coming_soon)
        : !row.is_now_showing && row.category === "Coming Soon",
    createdAt: row.created_at ?? null,
  };
}

export function toMovieBasePayload(input: MovieInput) {
  return {
    title: input.title,
    title_amharic: input.titleAmharic || null,
    genre: input.genre,
    category: input.category,
    rating: input.rating,
    duration_minutes: input.durationMinutes,
    release_year: input.releaseYear,
    language: input.language,
    synopsis: input.synopsis || null,
    director: input.director || null,
    poster_url: input.posterUrl || null,
    backdrop_url: input.backdropUrl || null,
    trailer_url: input.trailerUrl || null,
    is_featured: input.isFeatured,
  };
}

export function toMovieDbPayload(input: MovieInput) {
  const category = input.isComingSoon
    ? "Coming Soon"
    : input.isNowShowing && input.category === "Coming Soon"
      ? "Ethiopian Movies"
      : input.category;

  return {
    ...toMovieBasePayload({ ...input, category }),
    subtitle: input.subtitle || null,
    production: input.production || null,
    casts: input.casts ?? [],
    is_now_showing: input.isNowShowing,
  };
}

export function isUndefinedColumnError(code?: string, message?: string): boolean {
  return (
    code === "42703" ||
    code === "PGRST204" ||
    Boolean(message?.toLowerCase().includes("column"))
  );
}
