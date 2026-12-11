import { requestJson } from "@/lib/http";
import type { HallInput } from "../schemas";
import type { CinemaHall, HallFilters } from "../types";

export async function getHalls(
  filters: HallFilters = {}
): Promise<CinemaHall[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.cinemaId && filters.cinemaId !== "ALL") {
    params.set("cinemaId", filters.cinemaId);
  }
  if (filters.format && filters.format !== "ALL") {
    params.set("format", filters.format);
  }
  const query = params.toString();
  return requestJson<CinemaHall[]>(
    `/api/halls-seats${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch halls"
  );
}

export async function createHall(input: HallInput): Promise<CinemaHall> {
  return requestJson<CinemaHall>(
    "/api/halls-seats",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to create hall"
  );
}

export async function updateHall(
  id: string,
  input: HallInput
): Promise<CinemaHall> {
  return requestJson<CinemaHall>(
    `/api/halls-seats/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update hall"
  );
}

export async function deleteHall(id: string): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/halls-seats/${id}`,
    { method: "DELETE" },
    "Failed to delete hall"
  );
}
