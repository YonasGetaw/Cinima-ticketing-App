import type { Payment, PaymentStatus } from "../types";

export type PaymentRow = {
  id: string;
  booking_reference: string;
  chapa_tx_ref: string;
  amount_etb: number;
  currency: string;
  payment_method: string;
  status: string;
  chapa_reference: string | null;
  paid_at: string | null;
  created_at: string | null;
};

export function mapPaymentRow(row: PaymentRow): Payment {
  return {
    id: row.id,
    bookingReference: row.booking_reference,
    chapaTxRef: row.chapa_tx_ref,
    amountEtb: Number(row.amount_etb),
    currency: row.currency ?? "ETB",
    paymentMethod: row.payment_method,
    status: row.status as PaymentStatus,
    chapaReference: row.chapa_reference,
    paidAt: row.paid_at,
    createdAt: row.created_at,
  };
}
