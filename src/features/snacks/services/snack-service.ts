import { requestJson } from "@/lib/http";
import type { SnackInput } from "../schemas";
import type { Snack, SnackFilters } from "../types";

export async function getSnacks(filters: SnackFilters = {}): Promise<Snack[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.category && filters.category !== "ALL") {
    params.set("category", filters.category);
  }
  const query = params.toString();
  return requestJson<Snack[]>(
    `/api/snacks${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch snacks"
  );
}

export async function createSnack(input: SnackInput): Promise<Snack> {
  return requestJson<Snack>(
    "/api/snacks",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to create snack"
  );
}

export async function updateSnack(
  id: string,
  input: SnackInput
): Promise<Snack> {
  return requestJson<Snack>(
    `/api/snacks/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update snack"
  );
}

export async function deleteSnack(id: string): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/snacks/${id}`,
    { method: "DELETE" },
    "Failed to delete snack"
  );
}
