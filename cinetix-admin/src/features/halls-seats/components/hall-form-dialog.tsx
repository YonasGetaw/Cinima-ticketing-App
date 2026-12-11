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
import type { Cinema } from "@/features/cinemas/types";
import { hallSchema, type HallInput } from "../schemas";
import { createHall, updateHall } from "../services";
import type { CinemaHall } from "../types";

const FORMAT_OPTIONS = [
  "Standard",
  "2D",
  "VIP 3D",
  "IMAX 2D",
  "IMAX",
] as const;

interface HallFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  hall: CinemaHall | null;
  cinemas: Cinema[];
}

function toInitialState(hall: CinemaHall | null, cinemas: Cinema[]): HallInput {
  return {
    cinemaId: hall?.cinemaId ?? cinemas[0]?.id ?? "",
    name: hall?.name ?? "",
    format: hall?.format ?? "Standard",
    rowsCount: hall?.rowsCount ?? 8,
    colsCount: hall?.colsCount ?? 10,
    vipRows: hall?.vipRows ?? ["G", "H"],
    disabledSeats: hall?.disabledSeats ?? [],
  };
}

export function HallFormDialog({
  open,
  onOpenChange,
  hall,
  cinemas,
}: HallFormDialogProps) {
  const queryClient = useQueryClient();
  const isEditing = Boolean(hall);
  const [form, setForm] = useState<HallInput>(() =>
    toInitialState(hall, cinemas)
  );
  const [vipRowsText, setVipRowsText] = useState(
    () => (hall?.vipRows ?? ["G", "H"]).join(", ")
  );
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: HallInput) =>
      hall ? updateHall(hall.id, input) : createHall(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["halls-seats"] });
      toast.success(isEditing ? "Hall updated" : "Hall saved");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(err instanceof Error ? err.message : "Failed to save hall");
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const vipRows = vipRowsText
      .split(",")
      .map((s) => s.trim().toUpperCase())
      .filter(Boolean);

    const parsed = hallSchema.safeParse({ ...form, vipRows });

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

  const selectedCinemaName =
    cinemas.find((c) => c.id === form.cinemaId)?.name ?? "Select cinema";

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{isEditing ? "Edit Hall" : "Add Hall"}</DialogTitle>
          <DialogDescription>
            Configure screening hall dimensions and VIP rows.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="hallCinema">Cinema</Label>
            <Select
              value={form.cinemaId}
              onValueChange={(value) =>
                setForm({ ...form, cinemaId: value ?? "" })
              }
            >
              <SelectTrigger id="hallCinema" className="w-full rounded-none">
                <SelectValue>{selectedCinemaName}</SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {cinemas.map((cinema) => (
                  <SelectItem key={cinema.id} value={cinema.id}>
                    {cinema.name}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {errors.cinemaId && (
              <p className="text-xs text-destructive">{errors.cinemaId}</p>
            )}
          </div>

          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div className="space-y-1.5">
              <Label htmlFor="hallName">Hall Name</Label>
              <Input
                id="hallName"
                value={form.name}
                onChange={(e) => setForm({ ...form, name: e.target.value })}
                placeholder="e.g. Hall 1"
              />
              {errors.name && (
                <p className="text-xs text-destructive">{errors.name}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="hallFormat">Format</Label>
              <Select
                value={form.format}
                onValueChange={(value) =>
                  setForm({ ...form, format: value ?? "Standard" })
                }
              >
                <SelectTrigger id="hallFormat" className="w-full rounded-none">
                  <SelectValue>{form.format}</SelectValue>
                </SelectTrigger>
                <SelectContent className="rounded-none">
                  {FORMAT_OPTIONS.map((fmt) => (
                    <SelectItem key={fmt} value={fmt}>
                      {fmt}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="rowsCount">Rows (1 - 20)</Label>
              <Input
                id="rowsCount"
                type="number"
                min={1}
                max={20}
                value={form.rowsCount}
                onChange={(e) =>
                  setForm({ ...form, rowsCount: Number(e.target.value) })
                }
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="colsCount">Seats per Row (1 - 24)</Label>
              <Input
                id="colsCount"
                type="number"
                min={1}
                max={24}
                value={form.colsCount}
                onChange={(e) =>
                  setForm({ ...form, colsCount: Number(e.target.value) })
                }
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="vipRows">VIP Rows (comma separated)</Label>
            <Input
              id="vipRows"
              value={vipRowsText}
              onChange={(e) => setVipRowsText(e.target.value)}
              placeholder="G, H"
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
              {isPending ? "Saving..." : isEditing ? "Save Changes" : "Save Hall"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
