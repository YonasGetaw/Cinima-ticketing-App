import { z } from "zod";

export const castMemberSchema = z.object({
  name: z.string().trim().min(1, "Cast name is required"),
  imageUrl: z.string().trim().optional().default(""),
});

export const movieSchema = z.object({
  title: z.string().trim().min(1, "Movie title is required"),
  titleAmharic: z.string().trim().optional().default(""),
  subtitle: z.string().trim().optional().default(""),
  production: z.string().trim().optional().default(""),
  casts: z.array(castMemberSchema).optional().default([]),
  genre: z.string().trim().min(1, "Genre is required"),
  category: z.string().trim().min(1, "Category is required"),
  rating: z.coerce.number().min(0).max(10).default(4.5),
  durationMinutes: z.coerce.number().int().min(1).max(600).default(120),
  releaseYear: z.coerce.number().int().min(1900).max(2100).default(2025),
  language: z.string().trim().min(1, "Language is required").default("Amharic"),
  synopsis: z.string().trim().optional().default(""),
  director: z.string().trim().optional().default(""),
  posterUrl: z.string().trim().optional().default(""),
  backdropUrl: z.string().trim().optional().default(""),
  trailerUrl: z.string().trim().optional().default(""),
  isFeatured: z.boolean().default(false),
  isNowShowing: z.boolean().default(false),
  isComingSoon: z.boolean().default(false),
});

export type MovieInput = z.infer<typeof movieSchema>;
