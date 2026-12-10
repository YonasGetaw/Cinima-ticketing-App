import { apiError, apiSuccess } from "@/lib/api";
import { createClient } from "@/lib/supabase/server";
import { loginSchema } from "@/features/auth/schemas";
import { resolveAuthenticatedAdmin } from "@/features/auth/services/map-auth-user";

export async function POST(request: Request) {
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = loginSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const supabase = await createClient();
  const { data, error } = await supabase.auth.signInWithPassword({
    email: parsed.data.email,
    password: parsed.data.password,
  });

  if (error || !data.user) {
    return apiError(error?.message ?? "Invalid email or password", 401);
  }

  const adminUser = await resolveAuthenticatedAdmin(supabase, data.user);
  if (!adminUser) {
    await supabase.auth.signOut();
    return apiError("Access denied. Admin account required.", 403);
  }

  return apiSuccess(adminUser);
}
