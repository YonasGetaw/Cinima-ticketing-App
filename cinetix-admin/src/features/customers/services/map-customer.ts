import type { Customer } from "../types";

export type CustomerRow = {
  id: string;
  full_name: string | null;
  phone_or_email: string | null;
  role: string | null;
  reward_points: number | null;
  created_at?: string | null;
};

export function mapCustomerRow(
  row: CustomerRow,
  totalBookings = 0,
  totalSpentEtb = 0
): Customer {
  return {
    id: row.id,
    fullName: row.full_name ?? "Customer",
    phoneOrEmail: row.phone_or_email ?? "",
    role: row.role ?? "CUSTOMER",
    rewardPoints: Number(row.reward_points ?? 0),
    totalBookings,
    totalSpentEtb,
    createdAt: row.created_at ?? null,
  };
}
