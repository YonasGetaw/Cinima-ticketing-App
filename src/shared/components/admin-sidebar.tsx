"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import {
  Armchair,
  BarChart3,
  Building2,
  Clapperboard,
  Clock,
  CreditCard,
  Film,
  LayoutGrid,
  PanelLeftClose,
  PanelLeftOpen,
  Popcorn,
  Settings,
  Shield,
  ShoppingBag,
  Ticket,
  Users,
} from "lucide-react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { ScrollArea } from "@/components/ui/scroll-area";
import {
  Tooltip,
  TooltipContent,
  TooltipTrigger,
} from "@/components/ui/tooltip";
import { cn } from "@/lib/utils";
import {
  ADMIN_NAV_ITEMS,
  APP_NAME,
  APP_ROLE_BADGE,
  type AdminNavItem,
} from "@/shared/constants";
import { useAdminUiStore } from "@/shared/stores";

const FEATURE_ICONS: Record<
  AdminNavItem["feature"],
  React.ComponentType<{ className?: string }>
> = {
  dashboard: LayoutGrid,
  movies: Film,
  cinemas: Building2,
  "halls-seats": Armchair,
  showtimes: Clock,
  bookings: Ticket,
  customers: Users,
  "staff-roles": Shield,
  payments: CreditCard,
  snacks: Popcorn,
  "snack-orders": ShoppingBag,
  reports: BarChart3,
  settings: Settings,
};

interface AdminSidebarProps {
  className?: string;
  collapsible?: boolean;
  onNavigate?: () => void;
}

export function AdminSidebar({
  className,
  collapsible = true,
  onNavigate,
}: AdminSidebarProps) {
  const pathname = usePathname();
  const { sidebarCollapsed, toggleSidebar } = useAdminUiStore();
  const collapsed = collapsible && sidebarCollapsed;

  return (
    <aside
      className={cn(
        "flex h-full flex-col border-r border-sidebar-border bg-sidebar text-sidebar-foreground transition-[width] duration-200",
        collapsed ? "w-16" : "w-64",
        className
      )}
    >
      <div
        className={cn(
          "flex h-16 shrink-0 items-center border-b border-sidebar-border px-3",
          collapsed ? "justify-center" : "justify-between"
        )}
      >
        <Link
          href="/"
          onClick={onNavigate}
          className="flex items-center gap-2.5 overflow-hidden"
        >
          <div className="flex h-8 w-8 shrink-0 items-center justify-center bg-sidebar-primary text-sidebar-primary-foreground">
            <Clapperboard className="h-4 w-4" />
          </div>
          {!collapsed && (
            <div className="flex items-center gap-2">
              <span className="text-base font-semibold tracking-tight text-sidebar-foreground">
                {APP_NAME}
              </span>
              <Badge
                variant="secondary"
                className="bg-sidebar-accent px-1.5 py-0 text-[10px] font-medium text-primary hover:bg-sidebar-accent"
              >
                {APP_ROLE_BADGE}
              </Badge>
            </div>
          )}
        </Link>

        {collapsible && !collapsed && (
          <Button
            type="button"
            variant="ghost"
            size="icon-sm"
            onClick={toggleSidebar}
            aria-label="Collapse sidebar"
          >
            <PanelLeftClose className="h-4 w-4" />
          </Button>
        )}
      </div>

      <ScrollArea className="flex-1 px-2 py-3">
        <nav className="flex flex-col gap-1">
          {ADMIN_NAV_ITEMS.map((item) => {
            const Icon = FEATURE_ICONS[item.feature];
            const isActive =
              item.href === "/"
                ? pathname === "/"
                : pathname === item.href ||
                  pathname.startsWith(`${item.href}/`);

            const link = (
              <Link
                key={item.feature}
                href={item.href}
                onClick={onNavigate}
                className={cn(
                  "group relative flex items-center gap-3 px-3 py-2 text-sm font-medium transition-all duration-200 ease-out",
                  collapsed && "justify-center px-0",
                  isActive
                    ? "bg-sidebar-primary text-sidebar-primary-foreground"
                    : "text-muted-foreground before:absolute before:top-1/2 before:left-0 before:h-0 before:w-0.5 before:-translate-y-1/2 before:bg-primary before:transition-all before:duration-200 hover:bg-sidebar-accent hover:text-sidebar-accent-foreground hover:before:h-5"
                )}
              >
                <Icon className="h-4 w-4 shrink-0 transition-transform duration-200 ease-out group-hover:scale-110" />
                {!collapsed && (
                  <span className="transition-transform duration-200 ease-out group-hover:translate-x-1.5">
                    {item.label}
                  </span>
                )}
              </Link>
            );

            if (!collapsed) {
              return link;
            }

            return (
              <Tooltip key={item.feature}>
                <TooltipTrigger render={link} />
                <TooltipContent side="right">{item.label}</TooltipContent>
              </Tooltip>
            );
          })}
        </nav>
      </ScrollArea>

      {collapsible && collapsed && (
        <div className="flex justify-center border-t border-sidebar-border p-2">
          <Button
            type="button"
            variant="ghost"
            size="icon-sm"
            onClick={toggleSidebar}
            aria-label="Expand sidebar"
          >
            <PanelLeftOpen className="h-4 w-4" />
          </Button>
        </div>
      )}
    </aside>
  );
}
