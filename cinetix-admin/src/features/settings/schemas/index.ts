import { z } from "zod";

export const updateProfileSchema = z.object({
  fullName: z.string().trim().min(1, "Full name is required"),
  phoneOrEmail: z.string().trim().min(1, "Email or phone is required"),
});

export type UpdateProfileInput = z.infer<typeof updateProfileSchema>;
