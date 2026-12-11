import { z } from "zod";

export const updateSnackOrderStatusSchema = z.object({
  status: z.enum(["PENDING", "PREPARING", "READY", "COMPLETED", "CANCELLED"]),
});

export type UpdateSnackOrderStatusInput = z.infer<
  typeof updateSnackOrderStatusSchema
>;
