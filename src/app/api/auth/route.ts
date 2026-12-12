import { apiError, apiSuccess } from "@/lib/api";
import { createClient } from "@/lib/supabase/server";
import { resolveAuthenticatedAdmin } from "@/features/auth/services/map-auth-user";

export async function GET() {
  const supabase = await createClient();
  const {
    data: { user },
    error,
  } = await supabase.auth.getUser();

  if (error || !user) {
    return apiError("Unauthorized", 401);
  }

  const adminUser = await resolveAuthenticatedAdmin(supabase, user);
  if (!adminUser) {
    return apiError("Admin privileges required", 403);
  }

  return apiSuccess(adminUser);
}
