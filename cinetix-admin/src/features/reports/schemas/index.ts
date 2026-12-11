import { z } from "zod";

export const reportQuerySchema = z.object({
  range: z.enum(["7d", "30d", "90d", "all"]).default("30d"),
});

export type ReportQueryInput = z.infer<typeof reportQuerySchema>;
