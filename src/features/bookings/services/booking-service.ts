import { requestJson } from "@/lib/http";
import type { UpdateBookingStatusInput } from "../schemas";
import type { Booking, BookingFilters } from "../types";

export async function getBookings(
  filters: BookingFilters = {}
): Promise<Booking[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.status && filters.status !== "ALL") {
    params.set("status", filters.status);
  }
  if (filters.paymentType && filters.paymentType !== "ALL") {
    params.set("paymentType", filters.paymentType);
  }
  const query = params.toString();
  return requestJson<Booking[]>(
    `/api/bookings${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch bookings"
  );
}

export async function updateBookingStatus(
  id: string,
  input: UpdateBookingStatusInput
): Promise<Booking> {
  return requestJson<Booking>(
    `/api/bookings/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update booking status"
  );
}

export async function deleteBooking(
  id: string
): Promise<{ deleted: boolean }> {
  return requestJson<{ deleted: boolean }>(
    `/api/bookings/${id}`,
    { method: "DELETE" },
    "Failed to delete booking"
  );
}
