"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useQuery } from "@tanstack/react-query";
import { Sheet, SheetContent } from "@/components/ui/sheet";
import { getCurrentAdmin } from "@/features/auth/services";
import { useAuthStore } from "@/features/auth/stores";
import { cn } from "@/lib/utils";
import { useAdminUiStore } from "@/shared/stores";
import { AdminHeader } from "./admin-header";
import { AdminSidebar } from "./admin-sidebar";

export function AdminShell({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const { sidebarCollapsed, mobileSidebarOpen, setMobileSidebarOpen } =
    useAdminUiStore();
  const { user, setUser, clearUser } = useAuthStore();

  const { data, isError } = useQuery({
    queryKey: ["auth", "current-admin"],
    queryFn: getCurrentAdmin,
    retry: false,
  });

  useEffect(() => {
    if (data && data.id !== user?.id) {
      setUser(data);
    }
  }, [data, user?.id, setUser]);

  useEffect(() => {
    if (isError) {
      clearUser();
      router.replace("/login");
    }
  }, [isError, clearUser, router]);

  return (
    <div className="min-h-screen bg-background text-foreground">
      <AdminSidebar className="fixed inset-y-0 left-0 z-30 hidden lg:flex" />

      <Sheet open={mobileSidebarOpen} onOpenChange={setMobileSidebarOpen}>
        <SheetContent side="left" className="w-64 p-0">
          <AdminSidebar
            collapsible={false}
            onNavigate={() => setMobileSidebarOpen(false)}
          />
        </SheetContent>
      </Sheet>

      <div
        className={cn(
          "flex min-h-screen flex-col transition-[padding] duration-200",
          sidebarCollapsed ? "lg:pl-16" : "lg:pl-64"
        )}
      >
        <AdminHeader />
        <main className="flex-1 p-4 lg:p-6">{children}</main>
      </div>
    </div>
  );
}
