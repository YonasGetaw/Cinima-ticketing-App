import { createClient } from "@/lib/supabase/server";
import { resolveAuthenticatedAdmin } from "@/features/auth/services/map-auth-user";
import { apiError } from "./response";

export async function requireAdminSession() {
  const supabase = await createClient();
  const {
    data: { user },
    error,
  } = await supabase.auth.getUser();

  if (error || !user) {
    return { error: apiError("Unauthorized", 401) };
  }

  const adminUser = await resolveAuthenticatedAdmin(supabase, user);
  if (!adminUser) {
    return { error: apiError("Admin privileges required", 403) };
  }

  return { supabase, adminUser };
}
