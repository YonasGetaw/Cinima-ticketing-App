import type { SupabaseClient, User } from "@supabase/supabase-js";
import type { AuthUser } from "../types";

export function isCustomerRole(role: unknown): boolean {
  return typeof role === "string" && role.trim().toUpperCase() === "CUSTOMER";
}

export async function resolveAuthenticatedAdmin(
  supabase: SupabaseClient,
  user: User
): Promise<AuthUser | null> {
  const { data: profile } = await supabase
    .from("profiles")
    .select("full_name, role")
    .eq("id", user.id)
    .maybeSingle();

  const role =
    profile?.role ?? user.app_metadata?.role ?? user.user_metadata?.role;

  if (isCustomerRole(role)) {
    return null;
  }

  const fullName =
    (typeof profile?.full_name === "string" && profile.full_name.trim()
      ? profile.full_name
      : null) ??
    (typeof user.user_metadata?.full_name === "string" &&
    user.user_metadata.full_name.trim()
      ? user.user_metadata.full_name
      : null) ??
    user.email?.split("@")[0] ??
    "Admin";

  return {
    id: user.id,
    fullName,
    email: user.email ?? "",
    role: "ADMIN",
    avatarUrl:
      typeof user.user_metadata?.avatar_url === "string"
        ? user.user_metadata.avatar_url
        : null,
  };
}
