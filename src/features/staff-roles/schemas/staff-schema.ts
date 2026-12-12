import { z } from "zod";

export const updateStaffSchema = z.object({
  fullName: z.string().trim().min(1, "Full name is required"),
  phoneOrEmail: z.string().trim().min(1, "Phone or email is required"),
  role: z.enum(["ADMIN", "MANAGER", "CASHIER", "SCANNER", "CUSTOMER"]),
});

export type UpdateStaffInput = z.infer<typeof updateStaffSchema>;
