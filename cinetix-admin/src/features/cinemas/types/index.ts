export type Cinema = {
  id: string;
  name: string;
  locationName: string;
  address: string | null;
  hallTypes: string[];
  createdAt: string | null;
};

export type CinemaFilters = {
  search?: string;
  location?: string;
};
