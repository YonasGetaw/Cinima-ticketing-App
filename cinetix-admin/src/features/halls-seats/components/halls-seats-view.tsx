"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Armchair, Pencil, Plus, Search, Trash2 } from "lucide-react";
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
import { cn } from "@/lib/utils";
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
  TablePagination,
} from "@/shared/components";
import { useTableSort } from "@/shared/hooks";
import { deleteHall, getHalls } from "../services";
import type { CinemaHall } from "../types";
import { HallFormDialog } from "./hall-form-dialog";
import { SeatLayoutEditor } from "./seat-layout-editor";

const FORMAT_FILTERS = [
  "Standard",
  "2D",
  "VIP 3D",
  "IMAX 2D",
  "IMAX",
] as const;

const PAGE_SIZE = 6;

const HALL_SORT_ACCESSORS = {
  name: (h: CinemaHall) => h.name,
  format: (h: CinemaHall) => h.format,
  totalSeats: (h: CinemaHall) => h.totalSeats,
};

export function HallsSeatsView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [cinemaId, setCinemaId] = useState("ALL");
  const [format, setFormat] = useState("ALL");
  const [page, setPage] = useState(1);
  const [selectedHallId, setSelectedHallId] = useState<string | null>(null);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingHall, setEditingHall] = useState<CinemaHall | null>(null);
  const [deletingHall, setDeletingHall] = useState<CinemaHall | null>(null);

  const { data: cinemas = [] } = useQuery({
    queryKey: ["cinemas", "all"],
    queryFn: () => getCinemas(),
  });

  const { data: halls, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["halls-seats", { search, cinemaId, format }],
    queryFn: () => getHalls({ search, cinemaId, format }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteHall(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["halls-seats"] });
      queryClient.invalidateQueries({ queryKey: ["cinemas"] });
      toast.success("Hall deleted");
      setDeletingHall(null);
    },
    onError: (err) => {
      toast.error(err instanceof Error ? err.message : "Failed to delete hall");
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    halls ?? [],
    HALL_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedHalls = sortedItems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  const activeHall =
    paginatedHalls.find((h) => h.id === selectedHallId) ??
    paginatedHalls[0] ??
    null;

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3 border border-border bg-card p-3">
        <div className="relative min-w-[200px] flex-1">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            type="search"
            placeholder="Search hall or cinema..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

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
          className="w-48"
        />

        <SearchableSelect
          value={format}
          onValueChange={(val) => {
            setFormat(val);
            setPage(1);
          }}
          options={FORMAT_FILTERS.map((fmt) => ({ value: fmt, label: fmt }))}
          placeholder="Format"
          searchPlaceholder="Search format..."
          className="w-36"
        />

        <Button
          type="button"
          onClick={() => {
            setEditingHall(null);
            setDialogOpen(true);
          }}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <Plus className="mr-2 h-4 w-4" />
          Add Hall
        </Button>
      </div>

      {isLoading && (
        <div className="grid grid-cols-1 gap-4 xl:grid-cols-2">
          <Skeleton className="h-80 w-full rounded-none" />
          <Skeleton className="h-80 w-full rounded-none" />
        </div>
      )}

      {isError && (
        <div className="flex items-center justify-between border border-destructive/40 bg-destructive/10 p-4 text-sm text-destructive">
          <span>
            {error instanceof Error ? error.message : "Failed to load halls."}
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

      {halls && halls.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Armchair className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No halls found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Add a hall or adjust your cinema and format filters.
          </p>
        </Card>
      )}

      {halls && halls.length > 0 && (
        <div className="grid grid-cols-1 gap-4 xl:grid-cols-12">
          <div className="space-y-4 xl:col-span-5">
            <Card className="rounded-none border-border bg-card">
              <Table>
                <TableHeader>
                  <TableRow>
                    <SortableTableHead
                      label="Hall"
                      sortKey="name"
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
                      label="Seats"
                      sortKey="totalSeats"
                      activeSortKey={sortKey}
                      direction={direction}
                      onSort={handleSort}
                    />
                    <TableHead className="text-right">Actions</TableHead>
                  </TableRow>
                </TableHeader>
                <TableBody>
                  {paginatedHalls.map((hall) => {
                    const isSelected = activeHall?.id === hall.id;
                    return (
                      <TableRow
                        key={hall.id}
                        onClick={() => setSelectedHallId(hall.id)}
                        className={cn(
                          "cursor-pointer",
                          isSelected && "bg-primary/10"
                        )}
                      >
                        <TableCell>
                          <p className="font-semibold text-foreground">
                            <HighlightText text={hall.name} query={search} />
                          </p>
                          <p className="text-xs text-muted-foreground">
                            <HighlightText
                              text={hall.cinemaName}
                              query={search}
                            />
                          </p>
                        </TableCell>
                        <TableCell>
                          <Badge variant="secondary" className="rounded-none">
                            <HighlightText text={hall.format} query={search} />
                          </Badge>
                        </TableCell>
                        <TableCell className="tabular-nums text-muted-foreground">
                          {hall.totalSeats}
                        </TableCell>
                        <TableCell
                          className="text-right"
                          onClick={(e) => e.stopPropagation()}
                        >
                          <div className="flex items-center justify-end gap-1">
                            <Button
                              type="button"
                              variant="ghost"
                              size="icon-sm"
                              onClick={() => {
                                setEditingHall(hall);
                                setDialogOpen(true);
                              }}
                              aria-label={`Edit ${hall.name}`}
                            >
                              <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                            </Button>
                            <Button
                              type="button"
                              variant="ghost"
                              size="icon-sm"
                              onClick={() => setDeletingHall(hall)}
                              aria-label={`Delete ${hall.name}`}
                            >
                              <Trash2 className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                            </Button>
                          </div>
                        </TableCell>
                      </TableRow>
                    );
                  })}
                </TableBody>
              </Table>
            </Card>

            <TablePagination
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={setPage}
            />
          </div>

          <div className="xl:col-span-7">
            {activeHall && (
              <SeatLayoutEditor key={activeHall.id} hall={activeHall} />
            )}
          </div>
        </div>
      )}

      {dialogOpen && (
        <HallFormDialog
          key={editingHall?.id ?? "new"}
          open={dialogOpen}
          onOpenChange={setDialogOpen}
          hall={editingHall}
          cinemas={cinemas}
        />
      )}

      <AlertDialog
        open={Boolean(deletingHall)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingHall(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete hall?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove &ldquo;{deletingHall?.name}&rdquo;
              from {deletingHall?.cinemaName}.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingHall) {
                  deleteMutation.mutate(deletingHall.id);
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
