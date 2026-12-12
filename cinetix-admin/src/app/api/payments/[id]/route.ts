import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updatePaymentStatusSchema } from "@/features/payments/schemas";
import {
  mapPaymentRow,
  type PaymentRow,
} from "@/features/payments/services/map-payment";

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

  const parsed = updatePaymentStatusSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("payments")
    .update({
      status: parsed.data.status,
      updated_at: new Date().toISOString(),
    })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Payment not found", 404);
  }

  return apiSuccess(mapPaymentRow(data as PaymentRow));
}
