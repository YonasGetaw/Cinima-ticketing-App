import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updateStaffSchema } from "@/features/staff-roles/schemas";
import {
  mapStaffRow,
  type StaffRow,
} from "@/features/staff-roles/services/map-staff";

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

  const parsed = updateStaffSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { data, error } = await session.supabase
    .from("profiles")
    .update({
      full_name: parsed.data.fullName,
      phone_or_email: parsed.data.phoneOrEmail,
      role: parsed.data.role,
    })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Staff member not found", 404);
  }

  return apiSuccess(mapStaffRow(data as StaffRow));
}
