import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { showtimeSchema } from "@/features/showtimes/schemas";
import {
  mapShowtimeRow,
  toShowtimeDbPayload,
  type ShowtimeRow,
} from "@/features/showtimes/services/map-showtime";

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

  const parsed = showtimeSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("showtimes")
    .update(toShowtimeDbPayload(parsed.data))
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Showtime not found", 404);
  }

  return apiSuccess(mapShowtimeRow(data as ShowtimeRow));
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
    .from("showtimes")
    .delete()
    .eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
