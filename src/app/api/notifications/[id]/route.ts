import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import {
  mapNotificationRow,
  type NotificationRow,
} from "@/features/notifications/services/map-notification";

export async function PATCH(
  _request: Request,
  context: { params: Promise<{ id: string }> }
) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { id } = await context.params;
  const { data, error } = await session.supabase
    .from("notifications")
    .update({ is_read: true })
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Notification not found", 404);
  }

  return apiSuccess(mapNotificationRow(data as NotificationRow));
}
