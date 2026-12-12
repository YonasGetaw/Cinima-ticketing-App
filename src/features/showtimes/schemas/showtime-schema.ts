import { z } from "zod";

export const showtimeSchema = z.object({
  movieId: z.string().trim().min(1, "Movie is required"),
  cinemaId: z.string().trim().min(1, "Cinema is required"),
  date: z.string().trim().min(1, "Date is required"),
  time: z.string().trim().min(1, "Time is required"),
  hallName: z.string().trim().min(1, "Hall name is required").default("Hall 1"),
  format: z.string().trim().min(1, "Format is required").default("Standard"),
  ticketPriceEtb: z.coerce
    .number()
    .positive("Ticket price must be greater than 0"),
});

export type ShowtimeInput = z.infer<typeof showtimeSchema>;
