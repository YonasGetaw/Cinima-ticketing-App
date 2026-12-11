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
import { updateCustomerSchema, type UpdateCustomerInput } from "../schemas";
import { updateCustomer } from "../services";
import type { Customer } from "../types";

interface CustomerFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  customer: Customer;
}

export function CustomerFormDialog({
  open,
  onOpenChange,
  customer,
}: CustomerFormDialogProps) {
  const queryClient = useQueryClient();
  const [form, setForm] = useState<UpdateCustomerInput>(() => ({
    fullName: customer.fullName,
    phoneOrEmail: customer.phoneOrEmail,
    rewardPoints: customer.rewardPoints,
  }));
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: UpdateCustomerInput) =>
      updateCustomer(customer.id, input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      toast.success("Customer updated");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update customer"
      );
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = updateCustomerSchema.safeParse(form);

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
          <DialogTitle>Edit Customer</DialogTitle>
          <DialogDescription>
            Update customer profile details and reward points.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="fullName">Full Name</Label>
            <Input
              id="fullName"
              value={form.fullName}
              onChange={(e) => setForm({ ...form, fullName: e.target.value })}
            />
            {errors.fullName && (
              <p className="text-xs text-destructive">{errors.fullName}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="phoneOrEmail">Phone / Email</Label>
            <Input
              id="phoneOrEmail"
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
            <Label htmlFor="rewardPoints">Reward Points</Label>
            <Input
              id="rewardPoints"
              type="number"
              min={0}
              value={form.rewardPoints}
              onChange={(e) =>
                setForm({ ...form, rewardPoints: Number(e.target.value) })
              }
            />
            {errors.rewardPoints && (
              <p className="text-xs text-destructive">{errors.rewardPoints}</p>
            )}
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
