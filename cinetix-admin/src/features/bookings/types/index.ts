export type BookingStatus = "CONFIRMED" | "PENDING" | "CANCELLED" | "REFUNDED";

export type Booking = {
  id: string;
  bookingReference: string;
  userId: string;
  customerName: string;
  customerContact: string;
  showtimeId: string;
  movieTitle: string;
  cinemaName: string;
  showDate: string;
  showTime: string;
  seatsSummary: string;
  totalPriceEtb: number;
  paymentStatus: string;
  paymentType: string;
  createdAt: string | null;
};

export type BookingFilters = {
  search?: string;
  status?: string;
  paymentType?: string;
};
