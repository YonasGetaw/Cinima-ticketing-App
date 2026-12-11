import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapCustomerRow,
  type CustomerRow,
} from "@/features/customers/services/map-customer";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();

  let customersQuery = session.supabase
    .from("profiles")
    .select("*")
    .eq("role", "CUSTOMER")
    .order("created_at", { ascending: false });

  if (search) {
    customersQuery = customersQuery.or(
      `full_name.ilike.%${search}%,phone_or_email.ilike.%${search}%`
    );
  }

  const [customersRes, bookingsRes] = await Promise.all([
    customersQuery,
    session.supabase.from("bookings").select("user_id, total_price_etb"),
  ]);

  if (customersRes.error) {
    return apiError(customersRes.error.message, 500);
  }

  const statsMap = new Map<string, { count: number; spent: number }>();
  for (const row of (bookingsRes.data ?? []) as {
    user_id: string;
    total_price_etb: number;
  }[]) {
    const prev = statsMap.get(row.user_id) ?? { count: 0, spent: 0 };
    statsMap.set(row.user_id, {
      count: prev.count + 1,
      spent: prev.spent + Number(row.total_price_etb ?? 0),
    });
  }

  const mapped = ((customersRes.data ?? []) as CustomerRow[]).map((row) => {
    const stats = statsMap.get(row.id);
    return mapCustomerRow(row, stats?.count ?? 0, stats?.spent ?? 0);
  });

  return apiSuccess(mapped);
}
