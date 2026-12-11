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
import type { Movie } from "@/features/movies/types";
import { CURRENCY_CODE } from "@/shared/constants";
import { showtimeSchema, type ShowtimeInput } from "../schemas";
import { createShowtime, updateShowtime } from "../services";
import type { Showtime } from "../types";

const FORMAT_OPTIONS = [
  "Standard",
  "2D",
  "VIP 3D",
  "IMAX 2D",
  "IMAX",
] as const;

interface ShowtimeFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  showtime: Showtime | null;
  movies: Movie[];
  cinemas: Cinema[];
}

function toInitialState(
  showtime: Showtime | null,
  movies: Movie[],
  cinemas: Cinema[]
): ShowtimeInput {
  return {
    movieId: showtime?.movieId ?? movies[0]?.id ?? "",
    cinemaId: showtime?.cinemaId ?? cinemas[0]?.id ?? "",
    date: showtime?.date ?? new Date().toISOString().slice(0, 10),
    time: showtime?.time ?? "18:00",
    hallName: showtime?.hallName ?? "Hall 1",
    format: showtime?.format ?? "Standard",
    ticketPriceEtb: showtime?.ticketPriceEtb ?? 250,
  };
}

export function ShowtimeFormDialog({
  open,
  onOpenChange,
  showtime,
  movies,
  cinemas,
}: ShowtimeFormDialogProps) {
  const queryClient = useQueryClient();
  const isEditing = Boolean(showtime);
  const [form, setForm] = useState<ShowtimeInput>(() =>
    toInitialState(showtime, movies, cinemas)
  );
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: ShowtimeInput) =>
      showtime ? updateShowtime(showtime.id, input) : createShowtime(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["showtimes"] });
      toast.success(isEditing ? "Showtime updated" : "Showtime scheduled");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to save showtime"
      );
    },
  });

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const parsed = showtimeSchema.safeParse(form);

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

  const selectedMovieTitle =
    movies.find((m) => m.id === form.movieId)?.title ?? "Select movie";
  const selectedCinemaName =
    cinemas.find((c) => c.id === form.cinemaId)?.name ?? "Select cinema";

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? "Edit Showtime" : "Schedule Showtime"}
          </DialogTitle>
          <DialogDescription>
            Assign a movie, cinema venue, screening time, and ticket price.
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="space-y-1.5">
            <Label htmlFor="showtimeMovie">Movie</Label>
            <Select
              value={form.movieId}
              onValueChange={(value) =>
                setForm({ ...form, movieId: value ?? "" })
              }
            >
              <SelectTrigger id="showtimeMovie" className="w-full rounded-none">
                <SelectValue>{selectedMovieTitle}</SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {movies.map((movie) => (
                  <SelectItem key={movie.id} value={movie.id}>
                    {movie.title}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {errors.movieId && (
              <p className="text-xs text-destructive">{errors.movieId}</p>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="showtimeCinema">Cinema</Label>
            <Select
              value={form.cinemaId}
              onValueChange={(value) =>
                setForm({ ...form, cinemaId: value ?? "" })
              }
            >
              <SelectTrigger
                id="showtimeCinema"
                className="w-full rounded-none"
              >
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
              <Label htmlFor="showtimeDate">Date</Label>
              <Input
                id="showtimeDate"
                type="date"
                value={form.date}
                onChange={(e) => setForm({ ...form, date: e.target.value })}
              />
              {errors.date && (
                <p className="text-xs text-destructive">{errors.date}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="showtimeTime">Time</Label>
              <Input
                id="showtimeTime"
                type="time"
                value={form.time}
                onChange={(e) => setForm({ ...form, time: e.target.value })}
              />
              {errors.time && (
                <p className="text-xs text-destructive">{errors.time}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="hallName">Hall Name</Label>
              <Input
                id="hallName"
                value={form.hallName}
                onChange={(e) =>
                  setForm({ ...form, hallName: e.target.value })
                }
                placeholder="Hall 1"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="showtimeFormat">Format</Label>
              <Select
                value={form.format}
                onValueChange={(value) =>
                  setForm({ ...form, format: value ?? "Standard" })
                }
              >
                <SelectTrigger
                  id="showtimeFormat"
                  className="w-full rounded-none"
                >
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
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="ticketPriceEtb">
              Ticket Price ({CURRENCY_CODE})
            </Label>
            <Input
              id="ticketPriceEtb"
              type="number"
              min={1}
              step="10"
              value={form.ticketPriceEtb}
              onChange={(e) =>
                setForm({ ...form, ticketPriceEtb: Number(e.target.value) })
              }
            />
            {errors.ticketPriceEtb && (
              <p className="text-xs text-destructive">
                {errors.ticketPriceEtb}
              </p>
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
                  : "Create Showtime"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
