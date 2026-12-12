"use client";

import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Checkbox } from "@/components/ui/checkbox";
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
import { CINEMA_LOCATIONS } from "@/shared/constants";
import { cinemaSchema, type CinemaInput } from "../schemas";
import { createCinema, updateCinema } from "../services";
import type { Cinema } from "../types";

const HALL_TYPE_OPTIONS = [
  "Standard",
  "2D",
  "VIP 3D",
  "IMAX 2D",
  "IMAX",
] as const;

interface CinemaFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  cinema: Cinema | null;
}

function toInitialState(cinema: Cinema | null): CinemaInput {
  return {
    name: cinema?.name ?? "",
    locationName: cinema?.locationName ?? CINEMA_LOCATIONS[0],
    address: cinema?.address ?? "",
    hallTypes: cinema?.hallTypes ?? ["Standard", "VIP 3D"],
  };
}

export function CinemaFormDialog({
  open,
  onOpenChange,
  cinema,
}: CinemaFormDialogProps) {
  const queryClient = useQueryClient();
  const isEditing = Boolean(cinema);
  const [form, setForm] = useState<CinemaInput>(() => toInitialState(cinema));
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: CinemaInput) =>
      cinema ? updateCinema(cinema.id, input) : createCinema(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cinemas"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success(isEditing ? "Cinema updated" : "Cinema added");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to save cinema"
      );
    },
  });

  const toggleHallType = (hallType: string, checked: boolean) => {
    setForm((prev) => ({
      ...prev,
      hallTypes: checked
        ? [...prev.hallTypes, hallType]
        : prev.hallTypes.filter((item) => item !== hallType),
    }));
  };

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = cinemaSchema.safeParse(form);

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
          <DialogTitle>{isEditing ? "Edit Cinema" : "Add Cinema"}</DialogTitle>
          <DialogDescription>
            {isEditing
              ? "Update cinema branch details and hall formats."
              : "Register a new cinema venue in Ethiopia."}
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="cinemaName">Cinema Name</Label>
            <Input
              id="cinemaName"
              value={form.name}
              onChange={(e) => setForm({ ...form, name: e.target.value })}
              placeholder="e.g. Century Mall Cinema"
            />
            {errors.name && (
              <p className="text-xs text-destructive">{errors.name}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="locationName">Location</Label>
            <Select
              value={form.locationName}
              onValueChange={(value) =>
                setForm({
                  ...form,
                  locationName: value ?? CINEMA_LOCATIONS[0],
                })
              }
            >
              <SelectTrigger id="locationName" className="w-full rounded-none">
                <SelectValue>{form.locationName}</SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {CINEMA_LOCATIONS.map((loc) => (
                  <SelectItem key={loc} value={loc}>
                    {loc}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {errors.locationName && (
              <p className="text-xs text-destructive">{errors.locationName}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="address">Address</Label>
            <Input
              id="address"
              value={form.address}
              onChange={(e) => setForm({ ...form, address: e.target.value })}
              placeholder="e.g. Bole Medhanialem, Addis Ababa"
            />
          </div>

          <div className="space-y-2">
            <Label>Hall Types</Label>
            <div className="grid grid-cols-2 gap-2 border border-border bg-secondary/30 p-3 sm:grid-cols-3">
              {HALL_TYPE_OPTIONS.map((hallType) => {
                const isChecked = form.hallTypes.includes(hallType);
                return (
                  <label
                    key={hallType}
                    className="flex cursor-pointer items-center gap-2 text-xs"
                  >
                    <Checkbox
                      checked={isChecked}
                      onCheckedChange={(checked) =>
                        toggleHallType(hallType, checked === true)
                      }
                    />
                    <span>{hallType}</span>
                  </label>
                );
              })}
            </div>
            {errors.hallTypes && (
              <p className="text-xs text-destructive">{errors.hallTypes}</p>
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
              {isPending
                ? "Saving..."
                : isEditing
                  ? "Save Changes"
                  : "Create Cinema"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
