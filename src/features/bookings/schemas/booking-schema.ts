import { z } from "zod";

export const updateBookingStatusSchema = z.object({
  paymentStatus: z.enum(["CONFIRMED", "PENDING", "CANCELLED", "REFUNDED"]),
});

export type UpdateBookingStatusInput = z.infer<
  typeof updateBookingStatusSchema
>;
