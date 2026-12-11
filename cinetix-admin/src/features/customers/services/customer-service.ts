import { requestJson } from "@/lib/http";
import type { UpdateCustomerInput } from "../schemas";
import type { Customer, CustomerFilters } from "../types";

export async function getCustomers(
  filters: CustomerFilters = {}
): Promise<Customer[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  const query = params.toString();
  return requestJson<Customer[]>(
    `/api/customers${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch customers"
  );
}

export async function updateCustomer(
  id: string,
  input: UpdateCustomerInput
): Promise<Customer> {
  return requestJson<Customer>(
    `/api/customers/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update customer"
  );
}
