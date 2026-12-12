import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapPaymentRow,
  type PaymentRow,
} from "@/features/payments/services/map-payment";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const status = searchParams.get("status")?.trim();
  const method = searchParams.get("method")?.trim();

  let query = session.supabase
    .from("payments")
    .select("*")
    .order("created_at", { ascending: false });

  if (status && status !== "ALL") {
    query = query.eq("status", status);
  }

  if (method && method !== "ALL") {
    query = query.eq("payment_method", method);
  }

  if (search) {
    query = query.or(
      `booking_reference.ilike.%${search}%,chapa_tx_ref.ilike.%${search}%,chapa_reference.ilike.%${search}%`
    );
  }

  const { data, error } = await query;
  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess(((data ?? []) as PaymentRow[]).map(mapPaymentRow));
}
