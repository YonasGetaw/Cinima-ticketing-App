import { requestJson } from "@/lib/http";
import type { UpdatePaymentStatusInput } from "../schemas";
import type { Payment, PaymentFilters } from "../types";

export async function getPayments(
  filters: PaymentFilters = {}
): Promise<Payment[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.status && filters.status !== "ALL") {
    params.set("status", filters.status);
  }
  if (filters.method && filters.method !== "ALL") {
    params.set("method", filters.method);
  }
  const query = params.toString();
  return requestJson<Payment[]>(
    `/api/payments${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch payments"
  );
}

export async function updatePaymentStatus(
  id: string,
  input: UpdatePaymentStatusInput
): Promise<Payment> {
  return requestJson<Payment>(
    `/api/payments/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update payment status"
  );
}
