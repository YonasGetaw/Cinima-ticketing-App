import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { snackSchema } from "@/features/snacks/schemas";
import {
  mapSnackRow,
  toSnackDbPayload,
  type SnackRow,
} from "@/features/snacks/services/map-snack";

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

  const parsed = snackSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("snacks")
    .update(toSnackDbPayload(parsed.data))
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Snack not found", 404);
  }

  return apiSuccess(mapSnackRow(data as SnackRow));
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
  const { error } = await session.supabase.from("snacks").delete().eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
