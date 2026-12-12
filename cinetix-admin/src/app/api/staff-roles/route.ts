import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapStaffRow,
  type StaffRow,
} from "@/features/staff-roles/services/map-staff";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const role = searchParams.get("role")?.trim();

  let query = session.supabase
    .from("profiles")
    .select("*")
    .neq("role", "CUSTOMER")
    .order("created_at", { ascending: false });

  if (role && role !== "ALL") {
    query = query.eq("role", role);
  }

  if (search) {
    query = query.or(
      `full_name.ilike.%${search}%,phone_or_email.ilike.%${search}%`
    );
  }

  const { data, error } = await query;
  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess(((data ?? []) as StaffRow[]).map(mapStaffRow));
}
