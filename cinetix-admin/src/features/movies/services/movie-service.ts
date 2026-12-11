import { requestJson } from "@/lib/http";
import type { MovieInput } from "../schemas";
import type { Movie, MovieFilters } from "../types";

export async function getMovies(filters: MovieFilters = {}): Promise<Movie[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.category && filters.category !== "ALL") {
    params.set("category", filters.category);
  }
  if (filters.language && filters.language !== "ALL") {
    params.set("language", filters.language);
  }
  if (filters.status && filters.status !== "ALL") {
    params.set("status", filters.status);
  }
  const query = params.toString();
  return requestJson<Movie[]>(
    `/api/movies${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch movies"
  );
}

export async function createMovie(input: MovieInput): Promise<Movie> {
  return requestJson<Movie>(
    "/api/movies",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to create movie"
  );
}

export async function updateMovie(
  id: string,
  input: MovieInput
): Promise<Movie> {
  return requestJson<Movie>(
    `/api/movies/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update movie"
  );
}

export async function deleteMovie(id: string): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/movies/${id}`,
    { method: "DELETE" },
    "Failed to delete movie"
  );
}
