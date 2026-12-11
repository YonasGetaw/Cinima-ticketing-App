import { z } from "zod";

export const hallSchema = z.object({
  cinemaId: z.string().trim().min(1, "Cinema is required"),
  name: z.string().trim().min(1, "Hall name is required"),
  format: z.string().trim().min(1, "Format is required"),
  rowsCount: z.coerce.number().int().min(1).max(20).default(8),
  colsCount: z.coerce.number().int().min(1).max(24).default(10),
  vipRows: z.array(z.string().trim()).default(["G", "H"]),
  disabledSeats: z.array(z.string().trim()).default([]),
});

export type HallInput = z.infer<typeof hallSchema>;
