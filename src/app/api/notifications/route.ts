import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { createNotificationSchema } from "@/features/notifications/schemas";
import {
  mapNotificationRow,
  type NotificationRow,
} from "@/features/notifications/services/map-notification";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const page = Math.max(1, Number(searchParams.get("page") ?? 1));
  const limit = Math.min(20, Math.max(1, Number(searchParams.get("limit") ?? 8)));
  const from = (page - 1) * limit;
  const to = from + limit;

  const [listRes, unreadRes] = await Promise.all([
    session.supabase
      .from("notifications")
      .select("*")
      .order("created_at", { ascending: false })
      .range(from, to),
    session.supabase
      .from("notifications")
      .select("id", { count: "exact", head: true })
      .eq("is_read", false),
  ]);

  if (listRes.error) {
    return apiError(listRes.error.message, 500);
  }

  const rows = (listRes.data ?? []) as NotificationRow[];
  const hasMore = rows.length > limit;
  const items = rows.slice(0, limit).map(mapNotificationRow);

  return apiSuccess({
    items,
    unreadCount: unreadRes.count ?? 0,
    nextPage: hasMore ? page + 1 : null,
  });
}

export async function POST(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = createNotificationSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `ntf_${crypto.randomUUID().slice(0, 8)}`;
  const { data, error } = await session.supabase
    .from("notifications")
    .insert({
      id,
      title: parsed.data.title,
      message: parsed.data.message,
      target_audience: parsed.data.targetAudience,
      is_read: false,
    })
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Failed to send notification", 500);
  }

  return apiSuccess(mapNotificationRow(data as NotificationRow), 201);
}

export async function PATCH() {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { error } = await session.supabase
    .from("notifications")
    .update({ is_read: true })
    .eq("is_read", false);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ updated: true });
}
