import type { SnackOrder, SnackOrderStatus } from "../types";

export type SnackOrderRow = {
  id: string;
  order_reference: string;
  user_id: string;
  booking_reference: string | null;
  items_summary: string;
  total_price_etb: number;
  status: string;
  created_at: string | null;
};

export function mapSnackOrderRow(
  row: SnackOrderRow,
  customerName = "Customer",
  customerContact = ""
): SnackOrder {
  return {
    id: row.id,
    orderReference: row.order_reference,
    userId: row.user_id,
    customerName,
    customerContact,
    bookingReference: row.booking_reference,
    itemsSummary: row.items_summary,
    totalPriceEtb: Number(row.total_price_etb),
    status: row.status as SnackOrderStatus,
    createdAt: row.created_at,
  };
}
