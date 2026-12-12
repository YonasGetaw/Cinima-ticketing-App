export type Snack = {
  id: string;
  name: string;
  category: string;
  priceEtb: number;
  imageUrl: string | null;
  description: string | null;
};

export type SnackFilters = {
  search?: string;
  category?: string;
};
