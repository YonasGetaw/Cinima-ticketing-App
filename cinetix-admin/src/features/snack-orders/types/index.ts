export type SnackOrderStatus =
  | "PENDING"
  | "PREPARING"
  | "READY"
  | "COMPLETED"
  | "CANCELLED";

export type SnackOrder = {
  id: string;
  orderReference: string;
  userId: string;
  customerName: string;
  customerContact: string;
  bookingReference: string | null;
  itemsSummary: string;
  totalPriceEtb: number;
  status: SnackOrderStatus;
  createdAt: string | null;
};

export type SnackOrderFilters = {
  search?: string;
  status?: string;
};
