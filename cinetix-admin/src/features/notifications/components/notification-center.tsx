"use client";

import { useEffect, useRef, useState } from "react";
import {
  useInfiniteQuery,
  useMutation,
  useQueryClient,
} from "@tanstack/react-query";
import { Bell, CheckCheck, Loader2, Plus, Send, X } from "lucide-react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from "@/components/ui/popover";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Skeleton } from "@/components/ui/skeleton";
import { Textarea } from "@/components/ui/textarea";
import { cn } from "@/lib/utils";
import { createNotificationSchema } from "../schemas";
import {
  createNotification,
  getNotificationsPage,
  markAllNotificationsRead,
  markNotificationRead,
} from "../services";
import type { NotificationItem } from "../types";

export function NotificationCenter() {
  const queryClient = useQueryClient();
  const [open, setOpen] = useState(false);
  const [composing, setComposing] = useState(false);
  const [title, setTitle] = useState("");
  const [message, setMessage] = useState("");
  const [targetAudience, setTargetAudience] = useState<
    "ALL" | "CUSTOMERS" | "STAFF"
  >("ALL");
  const scrollRootRef = useRef<HTMLDivElement | null>(null);
  const sentinelRef = useRef<HTMLDivElement | null>(null);

  const {
    data,
    isLoading,
    hasNextPage,
    isFetchingNextPage,
    fetchNextPage,
  } = useInfiniteQuery({
    queryKey: ["notifications", "feed"],
    queryFn: ({ pageParam }) => getNotificationsPage(pageParam, 8),
    initialPageParam: 1,
    getNextPageParam: (lastPage) => lastPage.nextPage,
  });

  const items = data?.pages.flatMap((page) => page.items) ?? [];
  const unreadCount = data?.pages[0]?.unreadCount ?? 0;

  useEffect(() => {
    if (!open || !hasNextPage || isFetchingNextPage) {
      return;
    }

    const sentinel = sentinelRef.current;
    const root = scrollRootRef.current;
    if (!sentinel || !root) {
      return;
    }

    const observer = new IntersectionObserver(
      (entries) => {
        if (entries[0]?.isIntersecting) {
          fetchNextPage();
        }
      },
      { root, threshold: 0.1 }
    );

    observer.observe(sentinel);
    return () => observer.disconnect();
  }, [open, hasNextPage, isFetchingNextPage, fetchNextPage]);

  const invalidateFeed = () => {
    queryClient.invalidateQueries({ queryKey: ["notifications"] });
  };

  const readMutation = useMutation({
    mutationFn: markNotificationRead,
    onSuccess: invalidateFeed,
  });

  const readAllMutation = useMutation({
    mutationFn: markAllNotificationsRead,
    onSuccess: () => {
      invalidateFeed();
      toast.success("All notifications marked as read");
    },
  });

  const createMutation = useMutation({
    mutationFn: createNotification,
    onSuccess: () => {
      invalidateFeed();
      setTitle("");
      setMessage("");
      setComposing(false);
      toast.success("Notification sent");
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to send notification"
      );
    },
  });

  const handleSend = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = createNotificationSchema.safeParse({
      title,
      message,
      targetAudience,
    });
    if (!parsed.success) {
      toast.error("Please fill in title and message");
      return;
    }
    createMutation.mutate(parsed.data);
  };

  const handleItemClick = (item: NotificationItem) => {
    if (!item.isRead) {
      readMutation.mutate(item.id);
    }
  };

  return (
    <Popover open={open} onOpenChange={setOpen}>
      <PopoverTrigger
        aria-label="Notifications"
        className="relative inline-flex h-8 w-8 items-center justify-center text-muted-foreground transition-colors hover:bg-accent hover:text-accent-foreground focus:outline-none"
      >
        <Bell className="h-4 w-4" />
        {unreadCount > 0 && (
          <span className="absolute -top-0.5 -right-0.5 flex h-4 min-w-4 items-center justify-center bg-primary px-1 text-[10px] font-bold text-primary-foreground">
            {unreadCount > 9 ? "9+" : unreadCount}
          </span>
        )}
      </PopoverTrigger>

      <PopoverContent
        align="end"
        sideOffset={8}
        className="w-[calc(100vw-1.5rem)] rounded-none border-border bg-card p-0 shadow-xl sm:w-96"
      >
        <div className="flex items-center justify-between border-b border-border px-4 py-3">
          <div className="flex items-center gap-2">
            <span className="text-sm font-semibold text-foreground">
              Notifications
            </span>
            {unreadCount > 0 && (
              <Badge className="rounded-none bg-primary/15 px-1.5 py-0 text-[10px] font-semibold text-primary hover:bg-primary/15">
                {unreadCount} new
              </Badge>
            )}
          </div>

          <div className="flex items-center gap-1">
            {unreadCount > 0 && (
              <Button
                type="button"
                variant="ghost"
                size="icon-sm"
                onClick={() => readAllMutation.mutate()}
                disabled={readAllMutation.isPending}
                aria-label="Mark all as read"
                title="Mark all as read"
              >
                <CheckCheck className="h-4 w-4 text-muted-foreground hover:text-foreground" />
              </Button>
            )}
            <Button
              type="button"
              variant="ghost"
              size="icon-sm"
              onClick={() => setComposing((prev) => !prev)}
              aria-label="New notification"
              title="New notification"
            >
              {composing ? (
                <X className="h-4 w-4" />
              ) : (
                <Plus className="h-4 w-4" />
              )}
            </Button>
          </div>
        </div>

        {composing && (
          <form
            onSubmit={handleSend}
            className="space-y-2.5 border-b border-border bg-secondary/30 p-3"
          >
            <div className="flex gap-2">
              <Input
                value={title}
                onChange={(e) => setTitle(e.target.value)}
                placeholder="Notification title"
                className="h-8 flex-1 bg-card text-xs"
              />
              <Select
                value={targetAudience}
                onValueChange={(val) =>
                  setTargetAudience(
                    (val ?? "ALL") as "ALL" | "CUSTOMERS" | "STAFF"
                  )
                }
              >
                <SelectTrigger className="!h-8 w-28 rounded-none bg-card text-xs">
                  <SelectValue>{targetAudience}</SelectValue>
                </SelectTrigger>
                <SelectContent className="rounded-none">
                  <SelectItem value="ALL">ALL</SelectItem>
                  <SelectItem value="CUSTOMERS">CUSTOMERS</SelectItem>
                  <SelectItem value="STAFF">STAFF</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <Textarea
              rows={2}
              value={message}
              onChange={(e) => setMessage(e.target.value)}
              placeholder="Write a short announcement..."
              className="bg-card text-xs"
            />
            <Button
              type="submit"
              size="sm"
              disabled={createMutation.isPending}
              className="h-8 w-full rounded-none font-semibold"
            >
              <Send className="mr-1.5 h-3.5 w-3.5" />
              {createMutation.isPending ? "Sending..." : "Send Notification"}
            </Button>
          </form>
        )}

        <div ref={scrollRootRef} className="max-h-96 overflow-y-auto">
          {isLoading && (
            <div className="space-y-2 p-3">
              {Array.from({ length: 4 }).map((_, idx) => (
                <Skeleton key={idx} className="h-16 w-full rounded-none" />
              ))}
            </div>
          )}

          {!isLoading && items.length === 0 && (
            <div className="flex flex-col items-center justify-center p-10 text-center">
              <Bell className="h-7 w-7 text-muted-foreground" />
              <p className="mt-2 text-xs font-medium text-foreground">
                No notifications yet
              </p>
            </div>
          )}

          {items.length > 0 && (
            <div className="divide-y divide-border">
              {items.map((item) => (
                <button
                  key={item.id}
                  type="button"
                  onClick={() => handleItemClick(item)}
                  className={cn(
                    "flex w-full items-start gap-3 px-4 py-3 text-left transition-colors hover:bg-accent/60",
                    !item.isRead && "bg-primary/5"
                  )}
                >
                  <span
                    className={cn(
                      "mt-1.5 h-2 w-2 shrink-0 rounded-full",
                      item.isRead ? "bg-transparent" : "bg-primary"
                    )}
                  />
                  <div className="min-w-0 flex-1 space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <p className="truncate text-xs font-semibold text-foreground">
                        {item.title}
                      </p>
                      <Badge
                        variant="secondary"
                        className="shrink-0 rounded-none px-1.5 py-0 text-[10px]"
                      >
                        {item.targetAudience}
                      </Badge>
                    </div>
                    <p className="line-clamp-2 text-xs text-muted-foreground">
                      {item.message}
                    </p>
                    {item.createdAt && (
                      <p className="text-[10px] text-muted-foreground/80">
                        {new Date(item.createdAt).toLocaleString()}
                      </p>
                    )}
                  </div>
                </button>
              ))}
            </div>
          )}

          <div ref={sentinelRef} className="py-2 text-center">
            {isFetchingNextPage && (
              <span className="inline-flex items-center gap-1.5 text-xs text-muted-foreground">
                <Loader2 className="h-3.5 w-3.5 animate-spin" />
                Loading more...
              </span>
            )}
            {!hasNextPage && items.length > 0 && (
              <span className="text-[11px] text-muted-foreground">
                You&apos;re all caught up
              </span>
            )}
          </div>
        </div>
      </PopoverContent>
    </Popover>
  );
}
