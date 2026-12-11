export type NotificationItem = {
  id: string;
  title: string;
  message: string;
  targetAudience: string;
  isRead: boolean;
  createdAt: string | null;
};

export type NotificationsPageData = {
  items: NotificationItem[];
  unreadCount: number;
  nextPage: number | null;
};
