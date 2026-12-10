import type { ApiResponse } from "@/shared/types";
import type { ChangePasswordInput, LoginInput } from "../schemas";
import type { AuthUser } from "../types";

async function parseApiResponse<T>(
  response: Response,
  fallbackError: string
): Promise<T> {
  const payload = (await response.json()) as ApiResponse<T>;
  if (!response.ok || !payload.success || payload.data === undefined) {
    throw new Error(payload.error ?? fallbackError);
  }
  return payload.data;
}

export async function getCurrentAdmin(): Promise<AuthUser> {
  const response = await fetch("/api/auth", {
    method: "GET",
    cache: "no-store",
  });
  return parseApiResponse<AuthUser>(response, "Unauthorized");
}

export async function loginAdmin(input: LoginInput): Promise<AuthUser> {
  const response = await fetch("/api/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
  return parseApiResponse<AuthUser>(response, "Failed to sign in");
}

export async function changeAdminPassword(
  input: ChangePasswordInput
): Promise<{ updated: boolean }> {
  const response = await fetch("/api/auth/change-password", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(input),
  });
  return parseApiResponse<{ updated: boolean }>(
    response,
    "Failed to change password"
  );
}

export async function logoutAdmin(): Promise<void> {
  const response = await fetch("/api/auth/logout", {
    method: "POST",
  });
  if (!response.ok) {
    throw new Error("Failed to sign out");
  }
}
