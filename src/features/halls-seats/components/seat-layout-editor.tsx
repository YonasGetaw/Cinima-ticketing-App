"use client";

import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Armchair, Save } from "lucide-react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { cn } from "@/lib/utils";
import { updateHall } from "../services";
import { buildSeatGrid } from "../services/map-hall";
import type { CinemaHall, HallSeat } from "../types";

type EditBrush = "VIP_ROW" | "DISABLED_SEAT";

export function SeatLayoutEditor({ hall }: { hall: CinemaHall }) {
  const queryClient = useQueryClient();
  const [brush, setBrush] = useState<EditBrush>("DISABLED_SEAT");
  const [vipRows, setVipRows] = useState<string[]>(hall.vipRows);
  const [disabledSeats, setDisabledSeats] = useState<string[]>(
    hall.disabledSeats
  );

  const previewHall: CinemaHall = {
    ...hall,
    vipRows,
    disabledSeats,
  };
  const seats = buildSeatGrid(previewHall);

  const rowsMap = new Map<string, HallSeat[]>();
  for (const seat of seats) {
    const existing = rowsMap.get(seat.row) ?? [];
    existing.push(seat);
    rowsMap.set(seat.row, existing);
  }

  const vipCount = seats.filter((s) => s.category === "VIP").length;
  const disabledCount = seats.filter((s) => s.category === "DISABLED").length;
  const standardCount = seats.length - vipCount - disabledCount;

  const { mutate, isPending } = useMutation({
    mutationFn: () => {
      const payload = {
        cinemaId: hall.cinemaId,
        name: hall.name,
        format: hall.format,
        rowsCount: hall.rowsCount,
        colsCount: hall.colsCount,
        vipRows,
        disabledSeats,
      };
      return updateHall(hall.id, payload);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["halls-seats"] });
      toast.success("Seat layout saved");
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to save seat layout"
      );
    },
  });

  const handleSeatClick = (seat: HallSeat) => {
    if (brush === "VIP_ROW") {
      setVipRows((prev) =>
        prev.includes(seat.row)
          ? prev.filter((r) => r !== seat.row)
          : [...prev, seat.row]
      );
      return;
    }

    setDisabledSeats((prev) =>
      prev.includes(seat.id)
        ? prev.filter((id) => id !== seat.id)
        : [...prev, seat.id]
    );
  };

  return (
    <Card className="rounded-none border-border bg-card">
      <CardHeader className="flex flex-col gap-3 border-b border-border pb-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <CardTitle className="flex items-center gap-2 text-base font-semibold">
            <Armchair className="h-4 w-4 text-primary" />
            <span>
              {hall.cinemaName} — {hall.name}
            </span>
          </CardTitle>
          <p className="mt-1 text-xs text-muted-foreground">
            {hall.format} · {hall.rowsCount} rows &times; {hall.colsCount} seats
          </p>
        </div>

        <Button
          type="button"
          size="sm"
          disabled={isPending}
          onClick={() => mutate()}
          className="h-8 rounded-none font-semibold"
        >
          <Save className="mr-1.5 h-3.5 w-3.5" />
          {isPending ? "Saving..." : "Save Layout"}
        </Button>
      </CardHeader>

      <CardContent className="space-y-5 pt-5">
        <div className="flex flex-wrap items-center justify-between gap-3">
          <div className="inline-flex border border-border bg-secondary p-0.5">
            <button
              type="button"
              onClick={() => setBrush("DISABLED_SEAT")}
              className={cn(
                "px-2.5 py-1 text-xs font-medium transition-colors",
                brush === "DISABLED_SEAT"
                  ? "bg-primary text-primary-foreground"
                  : "text-muted-foreground hover:text-foreground"
              )}
            >
              Toggle Seat Disabled
            </button>
            <button
              type="button"
              onClick={() => setBrush("VIP_ROW")}
              className={cn(
                "px-2.5 py-1 text-xs font-medium transition-colors",
                brush === "VIP_ROW"
                  ? "bg-primary text-primary-foreground"
                  : "text-muted-foreground hover:text-foreground"
              )}
            >
              Toggle VIP Row
            </button>
          </div>

          <div className="flex flex-wrap items-center gap-2 text-xs">
            <Badge variant="secondary" className="rounded-none">
              Standard: {standardCount}
            </Badge>
            <Badge
              variant="outline"
              className="rounded-none border-primary/40 bg-primary/15 text-primary"
            >
              VIP: {vipCount}
            </Badge>
            <Badge
              variant="outline"
              className="rounded-none border-destructive/30 bg-destructive/10 text-destructive"
            >
              Disabled: {disabledCount}
            </Badge>
          </div>
        </div>

        <div className="flex flex-col items-center gap-1.5 pt-1">
          <div className="h-1.5 w-4/5 bg-primary" />
          <span className="text-[10px] font-bold tracking-widest text-muted-foreground">
            SCREEN
          </span>
        </div>

        <div className="overflow-x-auto pb-2">
          <div className="mx-auto flex w-fit flex-col gap-1.5">
            {Array.from(rowsMap.entries()).map(([rowLabel, rowSeats]) => (
              <div key={rowLabel} className="flex items-center gap-1.5">
                <span className="w-5 text-center text-xs font-bold text-muted-foreground">
                  {rowLabel}
                </span>
                {rowSeats.map((seat) => (
                  <button
                    key={seat.id}
                    type="button"
                    onClick={() => handleSeatClick(seat)}
                    title={`${seat.id} (${seat.category})`}
                    className={cn(
                      "flex h-7 w-7 items-center justify-center border text-[10px] font-semibold transition-colors",
                      seat.category === "STANDARD" &&
                        "border-border bg-secondary text-foreground hover:border-primary",
                      seat.category === "VIP" &&
                        "border-primary bg-primary/25 text-primary hover:bg-primary/35",
                      seat.category === "DISABLED" &&
                        "border-border/50 bg-muted/40 text-muted-foreground/40 line-through"
                    )}
                  >
                    {seat.number}
                  </button>
                ))}
              </div>
            ))}
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
