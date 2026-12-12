import { z } from "zod";

export const updateCustomerSchema = z.object({
  fullName: z.string().trim().min(1, "Full name is required"),
  phoneOrEmail: z.string().trim().min(1, "Phone or email is required"),
  rewardPoints: z.coerce.number().int().min(0, "Reward points cannot be negative"),
});

export type UpdateCustomerInput = z.infer<typeof updateCustomerSchema>;
