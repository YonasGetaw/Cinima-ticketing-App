import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updateBookingStatusSchema } from "@/features/bookings/schemas";
import {
  mapBookingRow,
  type BookingRow,
} from "@/features/bookings/services/map-booking";

export async function PATCH(
  request: Request,
  context: { params: Promise<{ id: string }> }
) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { id } = await context.params;
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = updateBookingStatusSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("bookings")
    .update({ payment_status: parsed.data.paymentStatus })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Booking not found", 404);
  }

  return apiSuccess(mapBookingRow(data as BookingRow));
}

export async function DELETE(
  _request: Request,
  context: { params: Promise<{ id: string }> }
) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { id } = await context.params;
  const { error } = await session.supabase
    .from("bookings")
    .delete()
    .eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
