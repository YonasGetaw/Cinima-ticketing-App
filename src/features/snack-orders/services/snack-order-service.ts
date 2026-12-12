import { requestJson } from "@/lib/http";
import type { UpdateSnackOrderStatusInput } from "../schemas";
import type { SnackOrder, SnackOrderFilters } from "../types";

export async function getSnackOrders(
  filters: SnackOrderFilters = {}
): Promise<SnackOrder[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.status && filters.status !== "ALL") {
    params.set("status", filters.status);
  }
  const query = params.toString();
  return requestJson<SnackOrder[]>(
    `/api/snack-orders${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch snack orders"
  );
}

export async function updateSnackOrderStatus(
  id: string,
  input: UpdateSnackOrderStatusInput
): Promise<SnackOrder> {
  return requestJson<SnackOrder>(
    `/api/snack-orders/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update snack order"
  );
}

export async function deleteSnackOrder(
  id: string
): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/snack-orders/${id}`,
    { method: "DELETE" },
    "Failed to delete snack order"
  );
}
