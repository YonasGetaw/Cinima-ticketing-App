export type Customer = {
  id: string;
  fullName: string;
  phoneOrEmail: string;
  role: string;
  rewardPoints: number;
  totalBookings: number;
  totalSpentEtb: number;
  createdAt: string | null;
};

export type CustomerFilters = {
  search?: string;
};
