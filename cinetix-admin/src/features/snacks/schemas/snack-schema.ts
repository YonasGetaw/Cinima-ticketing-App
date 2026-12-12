import { z } from "zod";

export const snackSchema = z.object({
  name: z.string().trim().min(1, "Snack name is required"),
  category: z.string().trim().min(1, "Category is required"),
  priceEtb: z.coerce.number().positive("Price must be greater than 0"),
  imageUrl: z.string().trim().optional().default(""),
  description: z.string().trim().optional().default(""),
});

export type SnackInput = z.infer<typeof snackSchema>;
