import { z } from "zod";

export const createNotificationSchema = z.object({
  title: z.string().trim().min(1, "Title is required"),
  message: z.string().trim().min(1, "Message is required"),
  targetAudience: z.enum(["ALL", "CUSTOMERS", "STAFF"]).default("ALL"),
});

export type CreateNotificationInput = z.infer<typeof createNotificationSchema>;
