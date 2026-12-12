import type { Booking } from "../types";

export type BookingRow = {
  id: string;
  booking_reference: string;
  user_id: string;
  showtime_id: string;
  seats_summary: string;
  total_price_etb: number;
  payment_status: string | null;
  payment_type: string | null;
  created_at?: string | null;
};

export type BookingEnrichment = {
  customerName: string;
  customerContact: string;
  movieTitle: string;
  cinemaName: string;
  showDate: string;
  showTime: string;
};

export function mapBookingRow(
  row: BookingRow,
  enrichment?: Partial<BookingEnrichment>
): Booking {
  return {
    id: row.id,
    bookingReference: row.booking_reference,
    userId: row.user_id,
    customerName: enrichment?.customerName ?? "Customer",
    customerContact: enrichment?.customerContact ?? "",
    showtimeId: row.showtime_id,
    movieTitle: enrichment?.movieTitle ?? "",
    cinemaName: enrichment?.cinemaName ?? "",
    showDate: enrichment?.showDate ?? "",
    showTime: enrichment?.showTime ?? "",
    seatsSummary: row.seats_summary,
    totalPriceEtb: Number(row.total_price_etb),
    paymentStatus: row.payment_status ?? "CONFIRMED",
    paymentType: row.payment_type ?? "CHAPA",
    createdAt: row.created_at ?? null,
  };
}
