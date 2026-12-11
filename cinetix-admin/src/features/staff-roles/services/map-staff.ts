import type { StaffMember } from "../types";

export type StaffRow = {
  id: string;
  full_name: string | null;
  phone_or_email: string | null;
  role: string | null;
  created_at?: string | null;
};

export function mapStaffRow(row: StaffRow): StaffMember {
  return {
    id: row.id,
    fullName: row.full_name ?? "Staff Member",
    phoneOrEmail: row.phone_or_email ?? "",
    role: row.role ?? "ADMIN",
    createdAt: row.created_at ?? null,
  };
}
