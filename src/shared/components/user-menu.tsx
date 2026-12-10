"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useQueryClient } from "@tanstack/react-query";
import { ChevronDown, KeyRound, LogOut, Mail, Settings } from "lucide-react";
import { toast } from "sonner";
import { Avatar, AvatarFallback, AvatarImage } from "@/components/ui/avatar";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuGroup,
  DropdownMenuItem,
  DropdownMenuLabel,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import { ChangePasswordDialog } from "@/features/auth/components";
import { logoutAdmin } from "@/features/auth/services";
import { useAuthStore } from "@/features/auth/stores";

export function UserMenu() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const { user, clearUser } = useAuthStore();
  const [passwordDialogOpen, setPasswordDialogOpen] = useState(false);

  const handleLogout = async () => {
    try {
      await logoutAdmin();
      clearUser();
      queryClient.clear();
      router.replace("/login");
      router.refresh();
    } catch {
      toast.error("Failed to sign out");
    }
  };

  const fullName = user?.fullName ?? "Admin";
  const email = user?.email ?? "admin@cinetix.et";

  const initials = fullName
    .split(" ")
    .map((part) => part[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();

  return (
    <>
      <DropdownMenu>
        <DropdownMenuTrigger className="flex items-center gap-2.5 px-2 py-1.5 transition-colors hover:bg-accent focus:outline-none">
          <Avatar className="h-8 w-8 border border-border">
            {user?.avatarUrl && (
              <AvatarImage src={user.avatarUrl} alt={fullName} />
            )}
            <AvatarFallback className="bg-primary text-xs font-semibold text-primary-foreground">
              {initials}
            </AvatarFallback>
          </Avatar>
          <div className="hidden text-left sm:block">
            <p className="text-xs font-semibold leading-none text-foreground">
              {fullName}
            </p>
            <p className="mt-1 text-[11px] leading-none text-muted-foreground">
              {user?.role ?? "ADMIN"}
            </p>
          </div>
          <ChevronDown className="hidden h-3.5 w-3.5 text-muted-foreground sm:block" />
        </DropdownMenuTrigger>

        <DropdownMenuContent
          align="end"
          sideOffset={8}
          className="w-60 rounded-none p-1.5"
        >
          <DropdownMenuGroup>
            <DropdownMenuLabel className="flex items-center gap-2.5 px-2.5 py-2 font-normal">
              <Mail className="h-4 w-4 shrink-0 text-muted-foreground" />
              <span className="truncate text-xs font-medium text-foreground">
                {email}
              </span>
            </DropdownMenuLabel>
          </DropdownMenuGroup>
          <DropdownMenuSeparator className="my-1.5" />
          <DropdownMenuGroup className="space-y-1">
            <DropdownMenuItem
              onClick={() => setPasswordDialogOpen(true)}
              className="gap-2.5 px-2.5 py-2"
            >
              <KeyRound className="h-4 w-4 shrink-0" />
              <span>Change Password</span>
            </DropdownMenuItem>
            <DropdownMenuItem
              onClick={() => router.push("/settings")}
              className="gap-2.5 px-2.5 py-2"
            >
              <Settings className="h-4 w-4 shrink-0" />
              <span>Settings</span>
            </DropdownMenuItem>
          </DropdownMenuGroup>
          <DropdownMenuSeparator className="my-1.5" />
          <DropdownMenuItem
            variant="destructive"
            onClick={handleLogout}
            className="gap-2.5 px-2.5 py-2"
          >
            <LogOut className="h-4 w-4 shrink-0" />
            <span>Logout</span>
          </DropdownMenuItem>
        </DropdownMenuContent>
      </DropdownMenu>

      <ChangePasswordDialog
        open={passwordDialogOpen}
        onOpenChange={setPasswordDialogOpen}
      />
    </>
  );
}
