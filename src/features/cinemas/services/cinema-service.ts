import { requestJson } from "@/lib/http";
import type { CinemaInput } from "../schemas";
import type { Cinema, CinemaFilters } from "../types";

export async function getCinemas(
  filters: CinemaFilters = {}
): Promise<Cinema[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.location && filters.location !== "ALL") {
    params.set("location", filters.location);
  }
  const query = params.toString();
  return requestJson<Cinema[]>(
    `/api/cinemas${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch cinemas"
  );
}

export async function createCinema(input: CinemaInput): Promise<Cinema> {
  return requestJson<Cinema>(
    "/api/cinemas",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to create cinema"
  );
}

export async function updateCinema(
  id: string,
  input: CinemaInput
): Promise<Cinema> {
  return requestJson<Cinema>(
    `/api/cinemas/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update cinema"
  );
}

export async function deleteCinema(id: string): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/cinemas/${id}`,
    { method: "DELETE" },
    "Failed to delete cinema"
  );
}
