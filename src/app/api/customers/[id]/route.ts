import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updateCustomerSchema } from "@/features/customers/schemas";
import {
  mapCustomerRow,
  type CustomerRow,
} from "@/features/customers/services/map-customer";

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

  const parsed = updateCustomerSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("profiles")
    .update({
      full_name: parsed.data.fullName,
      phone_or_email: parsed.data.phoneOrEmail,
      reward_points: parsed.data.rewardPoints,
    })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Customer not found", 404);
  }

  return apiSuccess(mapCustomerRow(data as CustomerRow));
}
