export type StaffRole = "ADMIN" | "MANAGER" | "CASHIER" | "SCANNER";

export type StaffMember = {
  id: string;
  fullName: string;
  phoneOrEmail: string;
  role: string;
  createdAt: string | null;
};

export type StaffFilters = {
  search?: string;
  role?: string;
};
