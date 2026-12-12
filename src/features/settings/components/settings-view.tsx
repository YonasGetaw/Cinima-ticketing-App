"use client";

import { useState } from "react";
import { useTheme } from "next-themes";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Globe, KeyRound, Palette, Save, User } from "lucide-react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { Skeleton } from "@/components/ui/skeleton";
import { ChangePasswordDialog } from "@/features/auth/components";
import { useAuthStore } from "@/features/auth/stores";
import { cn } from "@/lib/utils";
import {
  CURRENCY_CODE,
  CURRENCY_SYMBOL,
  PAYMENT_METHODS,
  PHONE_COUNTRY_CODE,
  TIMEZONE,
} from "@/shared/constants";
import { useAdminUiStore, type ThemeMode } from "@/shared/stores";
import { updateProfileSchema } from "../schemas";
import { getAdminSettings, updateAdminProfile } from "../services";
import type { AdminProfileSettings } from "../types";

const THEME_OPTIONS: { value: ThemeMode; label: string }[] = [
  { value: "dark", label: "Dark" },
  { value: "light", label: "Light" },
  { value: "system", label: "System" },
];

function ProfileForm({ profile }: { profile: AdminProfileSettings }) {
  const queryClient = useQueryClient();
  const setUser = useAuthStore((state) => state.setUser);
  const [fullName, setFullName] = useState(profile.fullName);
  const [phoneOrEmail, setPhoneOrEmail] = useState(profile.email);
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: updateAdminProfile,
    onSuccess: (updated) => {
      setUser(updated);
      queryClient.invalidateQueries({ queryKey: ["settings"] });
      toast.success("Profile updated");
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update profile"
      );
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = updateProfileSchema.safeParse({ fullName, phoneOrEmail });
    if (!parsed.success) {
      const nextErrors: Record<string, string> = {};
      for (const [key, messages] of Object.entries(
        parsed.error.flatten().fieldErrors
      )) {
        if (messages?.[0]) {
          nextErrors[key] = messages[0];
        }
      }
      setErrors(nextErrors);
      return;
    }
    setErrors({});
    mutate(parsed.data);
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4" noValidate>
      <div className="space-y-1.5">
        <Label htmlFor="adminFullName">Full Name</Label>
        <Input
          id="adminFullName"
          value={fullName}
          onChange={(e) => setFullName(e.target.value)}
        />
        {errors.fullName && (
          <p className="text-xs text-destructive">{errors.fullName}</p>
        )}
      </div>

      <div className="space-y-1.5">
        <Label htmlFor="adminEmail">Email</Label>
        <Input
          id="adminEmail"
          value={phoneOrEmail}
          onChange={(e) => setPhoneOrEmail(e.target.value)}
        />
        {errors.phoneOrEmail && (
          <p className="text-xs text-destructive">{errors.phoneOrEmail}</p>
        )}
      </div>

      <Button
        type="submit"
        disabled={isPending}
        className="h-9 rounded-none font-semibold"
      >
        <Save className="mr-2 h-4 w-4" />
        {isPending ? "Saving..." : "Save Profile"}
      </Button>
    </form>
  );
}

export function SettingsView() {
  const { setTheme } = useTheme();
  const { theme, setTheme: setUiTheme } = useAdminUiStore();
  const [passwordOpen, setPasswordOpen] = useState(false);

  const { data: profile, isLoading } = useQuery({
    queryKey: ["settings"],
    queryFn: getAdminSettings,
  });

  const handleThemeSelect = (mode: ThemeMode) => {
    setTheme(mode);
    setUiTheme(mode);
    toast.success(`Theme set to ${mode}`);
  };

  return (
    <div className="space-y-6">
      <div className="grid grid-cols-1 gap-6 lg:grid-cols-2">
        <Card className="rounded-none border-border bg-card">
          <CardHeader className="border-b border-border pb-4">
            <CardTitle className="flex items-center gap-2 text-base font-semibold">
              <User className="h-4 w-4 text-primary" />
              <span>Admin Profile</span>
            </CardTitle>
          </CardHeader>
          <CardContent className="space-y-4 pt-5">
            {isLoading || !profile ? (
              <div className="space-y-3">
                <Skeleton className="h-10 w-full rounded-none" />
                <Skeleton className="h-10 w-full rounded-none" />
                <Skeleton className="h-9 w-32 rounded-none" />
              </div>
            ) : (
              <ProfileForm key={profile.id} profile={profile} />
            )}

            <Separator />

            <div className="flex items-center justify-between gap-4">
              <div>
                <p className="text-sm font-medium text-foreground">Password</p>
                <p className="text-xs text-muted-foreground">
                  Update your administrator account password.
                </p>
              </div>
              <Button
                type="button"
                variant="outline"
                onClick={() => setPasswordOpen(true)}
                className="h-9 shrink-0 rounded-none"
              >
                <KeyRound className="mr-2 h-4 w-4" />
                Change Password
              </Button>
            </div>
          </CardContent>
        </Card>

        <div className="space-y-6">
          <Card className="rounded-none border-border bg-card">
            <CardHeader className="border-b border-border pb-4">
              <CardTitle className="flex items-center gap-2 text-base font-semibold">
                <Palette className="h-4 w-4 text-primary" />
                <span>Appearance</span>
              </CardTitle>
            </CardHeader>
            <CardContent className="pt-5">
              <div className="grid grid-cols-3 gap-2">
                {THEME_OPTIONS.map((option) => (
                  <button
                    key={option.value}
                    type="button"
                    onClick={() => handleThemeSelect(option.value)}
                    className={cn(
                      "border px-3 py-2.5 text-xs font-semibold transition-colors",
                      theme === option.value
                        ? "border-primary bg-primary text-primary-foreground"
                        : "border-border bg-secondary/40 text-foreground hover:bg-secondary"
                    )}
                  >
                    {option.label}
                  </button>
                ))}
              </div>
            </CardContent>
          </Card>

          <Card className="rounded-none border-border bg-card">
            <CardHeader className="border-b border-border pb-4">
              <CardTitle className="flex items-center gap-2 text-base font-semibold">
                <Globe className="h-4 w-4 text-primary" />
                <span>Regional &amp; Platform Configuration</span>
              </CardTitle>
            </CardHeader>
            <CardContent className="space-y-3 pt-5 text-xs">
              <div className="flex items-center justify-between">
                <span className="text-muted-foreground">Currency</span>
                <span className="font-semibold">
                  {CURRENCY_CODE} ({CURRENCY_SYMBOL})
                </span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-muted-foreground">Timezone</span>
                <span className="font-semibold">{TIMEZONE}</span>
              </div>
              <div className="flex items-center justify-between">
                <span className="text-muted-foreground">Phone Code</span>
                <span className="font-semibold">{PHONE_COUNTRY_CODE}</span>
              </div>
              <Separator />
              <div className="space-y-2">
                <span className="text-muted-foreground">Payment Methods</span>
                <div className="flex flex-wrap gap-1.5">
                  {PAYMENT_METHODS.map((method) => (
                    <Badge
                      key={method}
                      variant="secondary"
                      className="rounded-none"
                    >
                      {method}
                    </Badge>
                  ))}
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      </div>

      <ChangePasswordDialog
        open={passwordOpen}
        onOpenChange={setPasswordOpen}
      />
    </div>
  );
}
