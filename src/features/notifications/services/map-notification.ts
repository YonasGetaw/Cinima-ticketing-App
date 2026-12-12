import type { NotificationItem } from "../types";

export type NotificationRow = {
  id: string;
  title: string;
  message: string;
  target_audience: string | null;
  is_read: boolean | null;
  created_at: string | null;
};

export function mapNotificationRow(row: NotificationRow): NotificationItem {
  return {
    id: row.id,
    title: row.title,
    message: row.message,
    targetAudience: row.target_audience ?? "ALL",
    isRead: Boolean(row.is_read),
    createdAt: row.created_at,
  };
}
