import { z } from "zod";

export const cinemaSchema = z.object({
  name: z.string().trim().min(1, "Cinema name is required"),
  locationName: z.string().trim().min(1, "Location is required"),
  address: z.string().trim().optional().default(""),
  hallTypes: z
    .array(z.string().trim().min(1))
    .min(1, "Select at least one hall type"),
});

export type CinemaInput = z.infer<typeof cinemaSchema>;
