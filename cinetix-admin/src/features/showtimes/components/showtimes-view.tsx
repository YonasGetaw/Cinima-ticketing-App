"use client";

import { useState } from "react";
import { useSearchParams } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Clock, Pencil, Plus, Search, Trash2 } from "lucide-react";
import { toast } from "sonner";
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from "@/components/ui/alert-dialog";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Skeleton } from "@/components/ui/skeleton";
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from "@/components/ui/table";
import { getCinemas } from "@/features/cinemas/services";
import { getMovies } from "@/features/movies/services";
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
  TablePagination,
} from "@/shared/components";
import { CURRENCY_CODE } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { deleteShowtime, getShowtimes } from "../services";
import type { Showtime } from "../types";
import { ShowtimeFormDialog } from "./showtime-form-dialog";

const PAGE_SIZE = 6;

const SHOWTIME_SORT_ACCESSORS = {
  movieTitle: (s: Showtime) => s.movieTitle || s.movieId,
  cinemaName: (s: Showtime) => s.cinemaName || s.cinemaId,
  date: (s: Showtime) => s.date,
  time: (s: Showtime) => s.time,
  hallName: (s: Showtime) => s.hallName,
  format: (s: Showtime) => s.format,
  ticketPriceEtb: (s: Showtime) => s.ticketPriceEtb,
};

export function ShowtimesView() {
  const searchParams = useSearchParams();
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [movieId, setMovieId] = useState(
    () => searchParams.get("movieId") ?? "ALL"
  );
  const [cinemaId, setCinemaId] = useState(
    () => searchParams.get("cinemaId") ?? "ALL"
  );
  const [date, setDate] = useState("");
  const [page, setPage] = useState(1);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingShowtime, setEditingShowtime] = useState<Showtime | null>(null);
  const [deletingShowtime, setDeletingShowtime] = useState<Showtime | null>(
    null
  );

  const { data: movies = [] } = useQuery({
    queryKey: ["movies", "all"],
    queryFn: () => getMovies(),
  });

  const { data: cinemas = [] } = useQuery({
    queryKey: ["cinemas", "all"],
    queryFn: () => getCinemas(),
  });

  const { data: showtimes, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["showtimes", { search, movieId, cinemaId, date }],
    queryFn: () => getShowtimes({ search, movieId, cinemaId, date }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteShowtime(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["showtimes"] });
      toast.success("Showtime deleted");
      setDeletingShowtime(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete showtime"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    showtimes ?? [],
    SHOWTIME_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedShowtimes = sortedItems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3 border border-border bg-card p-3">
        <div className="relative min-w-[200px] flex-1">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            type="search"
            placeholder="Search movie, cinema, hall..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={movieId}
          onValueChange={(val) => {
            setMovieId(val);
            setPage(1);
          }}
          options={movies.map((movie) => ({
            value: movie.id,
            label: movie.title,
          }))}
          placeholder="Movie"
          searchPlaceholder="Search movie..."
          className="w-44"
        />

        <SearchableSelect
          value={cinemaId}
          onValueChange={(val) => {
            setCinemaId(val);
            setPage(1);
          }}
          options={cinemas.map((cinema) => ({
            value: cinema.id,
            label: cinema.name,
          }))}
          placeholder="Cinema"
          searchPlaceholder="Search cinema..."
          className="w-44"
        />

        <Input
          type="date"
          value={date}
          onChange={(e) => {
            setDate(e.target.value);
            setPage(1);
          }}
          className="h-9 w-40 bg-secondary/40"
        />

        <Button
          type="button"
          onClick={() => {
            setEditingShowtime(null);
            setDialogOpen(true);
          }}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <Plus className="mr-2 h-4 w-4" />
          Add Showtime
        </Button>
      </div>

      {isLoading && (
        <div className="space-y-2">
          {Array.from({ length: 5 }).map((_, idx) => (
            <Skeleton key={idx} className="h-14 w-full rounded-none" />
          ))}
        </div>
      )}

      {isError && (
        <div className="flex items-center justify-between border border-destructive/40 bg-destructive/10 p-4 text-sm text-destructive">
          <span>
            {error instanceof Error
              ? error.message
              : "Failed to load showtimes."}
          </span>
          <Button
            type="button"
            variant="outline"
            size="sm"
            onClick={() => refetch()}
          >
            Retry
          </Button>
        </div>
      )}

      {showtimes && showtimes.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Clock className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No showtimes found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Schedule a screening or adjust your filters.
          </p>
          <Button
            type="button"
            onClick={() => {
              setEditingShowtime(null);
              setDialogOpen(true);
            }}
            className="mt-4 h-9 rounded-none font-semibold"
          >
            <Plus className="mr-2 h-4 w-4" />
            Add Showtime
          </Button>
        </Card>
      )}

      {showtimes && showtimes.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Movie"
                    sortKey="movieTitle"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Cinema"
                    sortKey="cinemaName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Date"
                    sortKey="date"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Time"
                    sortKey="time"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Hall"
                    sortKey="hallName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Format"
                    sortKey="format"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label={`Price (${CURRENCY_CODE})`}
                    sortKey="ticketPriceEtb"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedShowtimes.map((item) => (
                  <TableRow key={item.id}>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText
                        text={item.movieTitle || item.movieId}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={item.cinemaName || item.cinemaId}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {item.date}
                    </TableCell>
                    <TableCell className="font-medium tabular-nums">
                      {item.time}
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText text={item.hallName} query={search} />
                    </TableCell>
                    <TableCell>
                      <Badge variant="secondary" className="rounded-none">
                        <HighlightText text={item.format} query={search} />
                      </Badge>
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-primary">
                      {item.ticketPriceEtb.toLocaleString("en-US")}{" "}
                      {CURRENCY_CODE}
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => {
                            setEditingShowtime(item);
                            setDialogOpen(true);
                          }}
                          aria-label={`Edit showtime ${item.id}`}
                        >
                          <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setDeletingShowtime(item)}
                          aria-label={`Delete showtime ${item.id}`}
                        >
                          <Trash2 className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Card>

          <TablePagination
            currentPage={currentPage}
            totalPages={totalPages}
            onPageChange={setPage}
          />
        </>
      )}

      {dialogOpen && (
        <ShowtimeFormDialog
          key={editingShowtime?.id ?? "new"}
          open={dialogOpen}
          onOpenChange={setDialogOpen}
          showtime={editingShowtime}
          movies={movies}
          cinemas={cinemas}
        />
      )}

      <AlertDialog
        open={Boolean(deletingShowtime)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingShowtime(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete showtime?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove the {deletingShowtime?.date}{" "}
              {deletingShowtime?.time} screening for{" "}
              {deletingShowtime?.movieTitle}.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingShowtime) {
                  deleteMutation.mutate(deletingShowtime.id);
                }
              }}
              className="rounded-none bg-destructive text-white hover:bg-destructive/90"
            >
              {deleteMutation.isPending ? "Deleting..." : "Delete"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
