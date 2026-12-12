import { z } from "zod";

export const dashboardQuerySchema = z.object({
  range: z.enum(["7d", "30d", "90d"]).default("30d"),
});

export type DashboardQueryInput = z.infer<typeof dashboardQuerySchema>;
