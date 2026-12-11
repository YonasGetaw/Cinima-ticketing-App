import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { updateProfileSchema } from "@/features/settings/schemas";

export async function GET() {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  return apiSuccess(session.adminUser);
}

export async function PATCH(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = updateProfileSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const { error: profileError } = await session.supabase
    .from("profiles")
    .update({
      full_name: parsed.data.fullName,
      phone_or_email: parsed.data.phoneOrEmail,
    })
    .eq("id", session.adminUser.id);

  if (profileError) {
    return apiError(profileError.message, 500);
  }

  await session.supabase.auth.updateUser({
    data: { full_name: parsed.data.fullName },
  });

  return apiSuccess({
    ...session.adminUser,
    fullName: parsed.data.fullName,
  });
}
