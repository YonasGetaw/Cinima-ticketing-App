import { requestJson } from "@/lib/http";
import type { UpdateStaffInput } from "../schemas";
import type { StaffFilters, StaffMember } from "../types";

export async function getStaffMembers(
  filters: StaffFilters = {}
): Promise<StaffMember[]> {
  const params = new URLSearchParams();
  if (filters.search?.trim()) {
    params.set("search", filters.search.trim());
  }
  if (filters.role && filters.role !== "ALL") {
    params.set("role", filters.role);
  }
  const query = params.toString();
  return requestJson<StaffMember[]>(
    `/api/staff-roles${query ? `?${query}` : ""}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch staff members"
  );
}

export async function updateStaffMember(
  id: string,
  input: UpdateStaffInput
): Promise<StaffMember> {
  return requestJson<StaffMember>(
    `/api/staff-roles/${id}`,
    { method: "PATCH", body: JSON.stringify(input) },
    "Failed to update staff member"
  );
}
