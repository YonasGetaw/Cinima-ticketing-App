import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updateSnackOrderStatusSchema } from "@/features/snack-orders/schemas";
import {
  mapSnackOrderRow,
  type SnackOrderRow,
} from "@/features/snack-orders/services/map-snack-order";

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

  const parsed = updateSnackOrderStatusSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("snack_orders")
    .update({ status: parsed.data.status })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Snack order not found", 404);
  }

  return apiSuccess(mapSnackOrderRow(data as SnackOrderRow));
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
    .from("snack_orders")
    .delete()
    .eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
