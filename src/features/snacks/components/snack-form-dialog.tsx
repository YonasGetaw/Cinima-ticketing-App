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
import { Textarea } from "@/components/ui/textarea";
import { CURRENCY_CODE } from "@/shared/constants";
import { snackSchema, type SnackInput } from "../schemas";
import { createSnack, updateSnack } from "../services";
import type { Snack } from "../types";

const SNACK_CATEGORIES = ["Popcorn", "Beverages", "Combos", "Sweets"] as const;

interface SnackFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  snack: Snack | null;
}

function toInitialState(snack: Snack | null): SnackInput {
  return {
    name: snack?.name ?? "",
    category: snack?.category ?? SNACK_CATEGORIES[0],
    priceEtb: snack?.priceEtb ?? 150,
    imageUrl: snack?.imageUrl ?? "",
    description: snack?.description ?? "",
  };
}

export function SnackFormDialog({
  open,
  onOpenChange,
  snack,
}: SnackFormDialogProps) {
  const queryClient = useQueryClient();
  const isEditing = Boolean(snack);
  const [form, setForm] = useState<SnackInput>(() => toInitialState(snack));
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: SnackInput) =>
      snack ? updateSnack(snack.id, input) : createSnack(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["snacks"] });
      toast.success(isEditing ? "Product updated" : "Product added");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to save product"
      );
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = snackSchema.safeParse(form);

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
      <DialogContent className="rounded-none sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{isEditing ? "Edit Product" : "Add Product"}</DialogTitle>
          <DialogDescription>
            Manage cinema concession snacks, beverages, and combos.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="snackName">Product Name</Label>
            <Input
              id="snackName"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="e.g. Large Caramel Popcorn"
            />
            {errors.name && (
              <p className="text-xs text-destructive">{errors.name}</p>
            )}
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div className="space-y-1.5">
              <Label htmlFor="snackCategory">Category</Label>
              <Select
                value={form.category}
                onValueChange={(value) =>
                  setForm({ ...form, category: value ?? SNACK_CATEGORIES[0] })
                }
              >
                <SelectTrigger id="snackCategory" className="w-full rounded-none">
                  <SelectValue>{form.category}</SelectValue>
                </SelectTrigger>
                <SelectContent className="rounded-none">
                  {SNACK_CATEGORIES.map((category) => (
                    <SelectItem key={category} value={category}>
                      {category}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="snackPrice">Price ({CURRENCY_CODE})</Label>
              <Input
                id="snackPrice"
                type="number"
                min={1}
                step="10"
                value={form.priceEtb}
                onChange={(e) =>
                  setForm({ ...form, priceEtb: Number(e.target.value) })
                }
              />
              {errors.priceEtb && (
                <p className="text-xs text-destructive">{errors.priceEtb}</p>
              )}
            </div>
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="snackImage">Image URL</Label>
            <Input
              id="snackImage"
              value={form.imageUrl}
              onChange={(e) => setForm({ ...form, imageUrl: e.target.value })}
              placeholder="https://..."
            />
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="snackDescription">Description</Label>
            <Textarea
              id="snackDescription"
              rows={3}
              value={form.description}
              onChange={(e) =>
                setForm({ ...form, description: e.target.value })
              }
            />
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
              {isPending
                ? "Saving..."
                : isEditing
                  ? "Save Changes"
                  : "Create Product"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
