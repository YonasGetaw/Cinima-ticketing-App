export type CastMember = {
  name: string;
  imageUrl?: string;
};

export type Movie = {
  id: string;
  title: string;
  titleAmharic: string | null;
  subtitle: string | null;
  production: string | null;
  casts: CastMember[];
  genre: string;
  category: string;
  rating: number;
  durationMinutes: number;
  releaseYear: number;
  language: string;
  synopsis: string | null;
  director: string | null;
  posterUrl: string | null;
  backdropUrl: string | null;
  trailerUrl: string | null;
  isFeatured: boolean;
  isNowShowing: boolean;
  isComingSoon: boolean;
  createdAt: string | null;
};

export type MovieFilters = {
  search?: string;
  category?: string;
  language?: string;
  status?: string;
};
