"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useMutation } from "@tanstack/react-query";
import {
  Clapperboard,
  Eye,
  EyeOff,
  Headphones,
  Lock,
  Mail,
  MapPin,
  ShieldCheck,
} from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { ThemeToggle } from "@/shared/components";
import { APP_NAME, TIMEZONE } from "@/shared/constants";
import { loginSchema } from "../schemas";
import { loginAdmin } from "../services";
import { useAuthStore } from "../stores";

export function LoginForm() {
  const router = useRouter();
  const setUser = useAuthStore((state) => state.setUser);
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [rememberMe, setRememberMe] = useState(true);
  const [showPassword, setShowPassword] = useState(false);
  const [fieldErrors, setFieldErrors] = useState<{
    email?: string;
    password?: string;
  }>({});

  const currentYear = new Date().getFullYear();

  const { mutate, isPending } = useMutation({
    mutationFn: loginAdmin,
    onSuccess: (user) => {
      setUser(user);
      toast.success(`Welcome back, ${user.fullName}`);
      router.replace("/");
      router.refresh();
    },
    onError: (err) => {
      toast.error(err instanceof Error ? err.message : "Failed to sign in");
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = loginSchema.safeParse({ email, password, rememberMe });

    if (!parsed.success) {
      const flattened = parsed.error.flatten().fieldErrors;
      setFieldErrors({
        email: flattened.email?.[0],
        password: flattened.password?.[0],
      });
      return;
    }

    setFieldErrors({});
    mutate(parsed.data);
  };

  return (
    <div className="grid min-h-screen bg-background text-foreground lg:grid-cols-2">
      <div className="relative hidden flex-col justify-between overflow-hidden bg-zinc-950 p-6 text-white sm:p-10 lg:flex">
        <div
          aria-hidden="true"
          className="pointer-events-none absolute inset-0 bg-[radial-gradient(circle_at_50%_45%,rgba(229,160,0,0.22),transparent_55%),linear-gradient(180deg,rgba(9,9,11,0.5)_0%,rgba(9,9,11,0.95)_100%)]"
        />

        <div />

        <div className="relative z-10 flex flex-col items-center space-y-6 text-center">
          <div className="flex flex-col items-center gap-3">
            <div className="flex h-16 w-16 items-center justify-center bg-primary text-primary-foreground shadow-lg">
              <Clapperboard className="h-8 w-8" />
            </div>
            <span className="text-2xl font-bold tracking-tight">
              {APP_NAME}
            </span>
          </div>

          <h2 className="whitespace-nowrap text-2xl font-bold tracking-tight text-white xl:text-3xl">
            Manage Your Cinema Experience.
          </h2>
        </div>

        <div className="relative z-10 flex flex-wrap items-center justify-center gap-6 text-xs text-zinc-400">
          <span className="inline-flex items-center gap-1.5">
            <MapPin className="h-3.5 w-3.5 text-primary" />
            Addis Ababa · {TIMEZONE}
          </span>
          <span className="inline-flex items-center gap-1.5">
            <ShieldCheck className="h-3.5 w-3.5 text-primary" />
            Enterprise Cinema Portal
          </span>
        </div>
      </div>

      <div className="relative flex flex-col justify-between p-6 sm:p-10">
        <div className="flex items-center justify-between lg:justify-end">
          <div className="flex items-center gap-2 lg:hidden">
            <div className="flex h-9 w-9 items-center justify-center bg-primary text-primary-foreground">
              <Clapperboard className="h-5 w-5" />
            </div>
            <span className="text-base font-semibold">{APP_NAME}</span>
          </div>
          <ThemeToggle className="border border-border bg-card" />
        </div>

        <div className="mx-auto w-full max-w-md py-8">
          <Card className="rounded-none border-border bg-card shadow-lg">
            <CardHeader className="space-y-4 pb-4">
              <div className="flex items-center gap-2.5">
                <div className="flex h-8 w-8 items-center justify-center bg-primary/15 text-primary">
                  <ShieldCheck className="h-4 w-4" />
                </div>
                <h1 className="text-lg font-semibold">Sign In</h1>
              </div>
              <Separator />
            </CardHeader>

            <CardContent>
              <form onSubmit={handleSubmit} className="space-y-4" noValidate>
                <div className="space-y-1.5">
                  <Label htmlFor="email">Email Address</Label>
                  <div className="relative">
                    <Mail className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                    <Input
                      id="email"
                      type="email"
                      autoComplete="email"
                      placeholder="admin@cinetix.et"
                      value={email}
                      onChange={(e) => setEmail(e.target.value)}
                      aria-invalid={Boolean(fieldErrors.email)}
                      className="h-10 bg-secondary/50 pl-9"
                    />
                  </div>
                  {fieldErrors.email && (
                    <p className="text-xs text-destructive">
                      {fieldErrors.email}
                    </p>
                  )}
                </div>

                <div className="space-y-1.5">
                  <Label htmlFor="password">Password</Label>
                  <div className="relative">
                    <Lock className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                    <Input
                      id="password"
                      type={showPassword ? "text" : "password"}
                      autoComplete="current-password"
                      placeholder="Enter your password"
                      value={password}
                      onChange={(e) => setPassword(e.target.value)}
                      aria-invalid={Boolean(fieldErrors.password)}
                      className="h-10 bg-secondary/50 pr-10 pl-9"
                    />
                    <button
                      type="button"
                      onClick={() => setShowPassword((prev) => !prev)}
                      aria-label={
                        showPassword ? "Hide password" : "Show password"
                      }
                      className="absolute top-1/2 right-3 -translate-y-1/2 text-muted-foreground transition-colors hover:text-foreground"
                    >
                      {showPassword ? (
                        <EyeOff className="h-4 w-4" />
                      ) : (
                        <Eye className="h-4 w-4" />
                      )}
                    </button>
                  </div>
                  {fieldErrors.password && (
                    <p className="text-xs text-destructive">
                      {fieldErrors.password}
                    </p>
                  )}
                </div>

                <div className="pt-1">
                  <label
                    htmlFor="rememberMe"
                    className="flex cursor-pointer items-center gap-2 text-xs text-muted-foreground"
                  >
                    <Checkbox
                      id="rememberMe"
                      checked={rememberMe}
                      onCheckedChange={(checked) =>
                        setRememberMe(checked === true)
                      }
                    />
                    <span>Remember Me</span>
                  </label>
                </div>

                <Button
                  type="submit"
                  disabled={isPending}
                  className="mt-2 h-10 w-full font-semibold"
                >
                  {isPending ? "Signing In..." : "Sign In to Dashboard"}
                </Button>
              </form>
            </CardContent>
          </Card>
        </div>

        <footer className="flex flex-wrap items-center justify-between gap-3 text-xs text-muted-foreground">
          <span>
            &copy; {currentYear} {APP_NAME} Admin Portal · Ethiopia
          </span>
          <div className="flex items-center gap-4">
            <span>Terms</span>
            <span>Privacy</span>
            <span className="inline-flex items-center gap-1">
              <Headphones className="h-3.5 w-3.5" />
              Contact Support
            </span>
          </div>
        </footer>
      </div>
    </div>
  );
}
