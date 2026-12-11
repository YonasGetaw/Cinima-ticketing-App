import { requestJson } from "@/lib/http";
import type { ShowtimeInput } from "../schemas";
import type { Showtime, ShowtimeFilters } from "../types";

export async function getShowtimes(
  filters: ShowtimeFilters = {}
): Promise<Showtime[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.movieId && filters.movieId !== "ALL") {
    params.set("movieId", filters.movieId);
  }
  if (filters.cinemaId && filters.cinemaId !== "ALL") {
    params.set("cinemaId", filters.cinemaId);
  }
  if (filters.date) {
    params.set("date", filters.date);
  }
  const query = params.toString();
  return requestJson<Showtime[]>(
    `/api/showtimes${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch showtimes"
  );
}

export async function createShowtime(input: ShowtimeInput): Promise<Showtime> {
  return requestJson<Showtime>(
    "/api/showtimes",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to create showtime"
  );
}

export async function updateShowtime(
  id: string,
  input: ShowtimeInput
): Promise<Showtime> {
  return requestJson<Showtime>(
    `/api/showtimes/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update showtime"
  );
}

export async function deleteShowtime(
  id: string
): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/showtimes/${id}`,
    { method: "DELETE" },
    "Failed to delete showtime"
  );
}
