import { requestJson } from "@/lib/http";
import type { UpdateProfileInput } from "../schemas";
import type { AdminProfileSettings } from "../types";

export async function getAdminSettings(): Promise<AdminProfileSettings> {
  return requestJson<AdminProfileSettings>(
    "/api/settings",
    { method: "GET", cache: "no-store" },
    "Failed to load settings"
  );
}

export async function updateAdminProfile(
  input: UpdateProfileInput
): Promise<AdminProfileSettings> {
  return requestJson<AdminProfileSettings>(
    "/api/settings",
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update profile"
  );
}
