"use client";

import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { updateStaffSchema, type UpdateStaffInput } from "../schemas";
import { updateStaffMember } from "../services";
import type { StaffMember } from "../types";

const ROLE_OPTIONS = [
  "ADMIN",
  "MANAGER",
  "CASHIER",
  "SCANNER",
  "CUSTOMER",
] as const;

interface StaffFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  staff: StaffMember;
}

export function StaffFormDialog({
  open,
  onOpenChange,
  staff,
}: StaffFormDialogProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<UpdateStaffInput>(() => ({
    fullName: staff.fullName,
    phoneOrEmail: staff.phoneOrEmail,
    role: (ROLE_OPTIONS.includes(staff.role as (typeof ROLE_OPTIONS)[number])
      ? staff.role
      : "ADMIN") as UpdateStaffInput["role"],
  }));
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: UpdateStaffInput) => updateStaffMember(staff.id, input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["staff-roles"] });
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      toast.success("Staff role updated");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update staff member"
      );
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = updateStaffSchema.safeParse(form);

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
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-md">
        <DialogHeader>
          <DialogTitle>Edit Staff &amp; Role</DialogTitle>
          <DialogDescription>
            Update staff member details and assigned access role.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="staffName">Full Name</Label>
            <Input
              id="staffName"
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
            />
            {errors.fullName && (
              <p className="text-xs text-destructive">{errors.fullName}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="staffContact">Email / Phone</Label>
            <Input
              id="staffContact"
              value={form.phoneOrEmail}
              onChange={(e) =>
                setForm({ ...form, phoneOrEmail: e.target.value })
              }
            />
            {errors.phoneOrEmail && (
              <p className="text-xs text-destructive">{errors.phoneOrEmail}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="staffRole">Role</Label>
            <Select
              value={form.role}
              onValueChange={(value) =>
                setForm({
                  ...form,
                  role: (value ?? "ADMIN") as UpdateStaffInput["role"],
                })
              }
            >
              <SelectTrigger id="staffRole" className="w-full rounded-none">
                <SelectValue>{form.role}</SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {ROLE_OPTIONS.map((role) => (
                  <SelectItem key={role} value={role}>
                    {role}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <DialogFooter>
            <Button
              type="button"
              variant="outline"
              onClick={() => onOpenChange(false)}
            >
              Cancel
            </Button>
            <Button type="submit" disabled={isPending}>
              {isPending ? "Saving..." : "Save Changes"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
