import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { cinemaSchema } from "@/features/cinemas/schemas";
import {
  mapCinemaRow,
  toCinemaDbPayload,
  type CinemaRow,
} from "@/features/cinemas/services/map-cinema";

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

  const parsed = cinemaSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("cinemas")
    .update(toCinemaDbPayload(parsed.data))
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Cinema not found", 404);
  }

  return apiSuccess(mapCinemaRow(data as CinemaRow));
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
  const { error } = await session.supabase.from("cinemas").delete().eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
