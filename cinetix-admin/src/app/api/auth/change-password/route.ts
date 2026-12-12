import { apiError, apiSuccess } from "@/lib/api";
import { createClient } from "@/lib/supabase/server";
import { changePasswordSchema } from "@/features/auth/schemas";
import { resolveAuthenticatedAdmin } from "@/features/auth/services/map-auth-user";

export async function POST(request: Request) {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = changePasswordSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const supabase = await createClient();
  const {
    data: { user },
    error: userError,
  } = await supabase.auth.getUser();

  if (userError || !user || !user.email) {
    return apiError("Unauthorized", 401);
  }

  const adminUser = await resolveAuthenticatedAdmin(supabase, user);
  if (!adminUser) {
    return apiError("Admin privileges required", 403);
  }

  const { error: verifyError } = await supabase.auth.signInWithPassword({
    email: user.email,
    password: parsed.data.currentPassword,
  });

  if (verifyError) {
    return apiError("Current password is incorrect", 400);
  }

  const { error: updateError } = await supabase.auth.updateUser({
    password: parsed.data.newPassword,
  });

  if (updateError) {
    return apiError(updateError.message, 400);
  }

  return apiSuccess({ updated: true });
}
