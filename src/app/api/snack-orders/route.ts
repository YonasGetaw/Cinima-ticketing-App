import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapSnackOrderRow,
  type SnackOrderRow,
} from "@/features/snack-orders/services/map-snack-order";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim().toLowerCase();
  const status = searchParams.get("status")?.trim();

  let ordersQuery = session.supabase
    .from("snack_orders")
    .select("*")
    .order("created_at", { ascending: false });

  if (status && status !== "ALL") {
    ordersQuery = ordersQuery.eq("status", status);
  }

  const [ordersRes, profilesRes] = await Promise.all([
    ordersQuery,
    session.supabase.from("profiles").select("id, full_name, phone_or_email"),
  ]);

  if (ordersRes.error) {
    return apiError(ordersRes.error.message, 500);
  }

  const profileMap = new Map(
    (
      (profilesRes.data ?? []) as {
        id: string;
        full_name: string | null;
        phone_or_email: string | null;
      }[]
    ).map((p) => [
      p.id,
      { name: p.full_name ?? "Customer", contact: p.phone_or_email ?? "" },
    ])
  );

  const mapped = ((ordersRes.data ?? []) as SnackOrderRow[])
    .map((row) => {
      const profile = profileMap.get(row.user_id);
      return mapSnackOrderRow(
        row,
        profile?.name ?? "Customer",
        profile?.contact ?? ""
      );
    })
    .filter((item) => {
      if (!search) {
        return true;
      }
      return (
        item.orderReference.toLowerCase().includes(search) ||
        item.customerName.toLowerCase().includes(search) ||
        item.itemsSummary.toLowerCase().includes(search) ||
        (item.bookingReference?.toLowerCase().includes(search) ?? false)
      );
    });

  return apiSuccess(mapped);
}
