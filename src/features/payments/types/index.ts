export type PaymentStatus =
  | "PENDING"
  | "SUCCESS"
  | "FAILED"
  | "CANCELLED"
  | "REFUNDED";

export type Payment = {
  id: string;
  bookingReference: string;
  chapaTxRef: string;
  amountEtb: number;
  currency: string;
  paymentMethod: string;
  status: PaymentStatus;
  chapaReference: string | null;
  paidAt: string | null;
  createdAt: string | null;
};

export type PaymentFilters = {
  search?: string;
  status?: string;
  method?: string;
};
