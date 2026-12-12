import { requestJson } from "@/lib/http";
import type { CreateNotificationInput } from "../schemas";
import type { NotificationItem, NotificationsPageData } from "../types";

export async function getNotificationsPage(
  page = 1,
  limit = 8
): Promise<NotificationsPageData> {
  return requestJson<NotificationsPageData>(
    `/api/notifications?page=${page}&limit=${limit}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch notifications"
  );
}

export async function createNotification(
  input: CreateNotificationInput
): Promise<NotificationItem> {
  return requestJson<NotificationItem>(
    "/api/notifications",
    { method: "POST", body: JSON.stringify(input) },
    "Failed to send notification"
  );
}

export async function markNotificationRead(
  id: string
): Promise<NotificationItem> {
  return requestJson<NotificationItem>(
    `/api/notifications/${id}`,
    { method: "PATCH" },
    "Failed to mark notification as read"
  );
}

export async function markAllNotificationsRead(): Promise<{ updated: boolean }> {
  return requestJson<{ updated: boolean }>(
    "/api/notifications",
    { method: "PATCH" },
    "Failed to mark notifications as read"
  );
}
