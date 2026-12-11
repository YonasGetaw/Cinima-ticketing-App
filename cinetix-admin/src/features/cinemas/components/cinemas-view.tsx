"use client";

import { useState } from "react";
import { useRouter } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Building2, Clock, MapPin, Pencil, Plus, Search, Trash2 } from "lucide-react";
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
import { CINEMA_LOCATIONS } from "@/shared/constants";
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
} from "@/shared/components";
import { useTableSort } from "@/shared/hooks";
import { deleteCinema, getCinemas } from "../services";
import type { Cinema } from "../types";
import { CinemaFormDialog } from "./cinema-form-dialog";

const PAGE_SIZE = 6;

const CINEMA_SORT_ACCESSORS = {
  name: (c: Cinema) => c.name,
  locationName: (c: Cinema) => c.locationName,
  address: (c: Cinema) => c.address ?? "",
};

export function CinemasView() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [location, setLocation] = useState("ALL");
  const [page, setPage] = useState(1);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingCinema, setEditingCinema] = useState<Cinema | null>(null);
  const [deletingCinema, setDeletingCinema] = useState<Cinema | null>(null);

  const { data: cinemas, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["cinemas", { search, location }],
    queryFn: () => getCinemas({ search, location }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteCinema(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["cinemas"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success("Cinema deleted");
      setDeletingCinema(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete cinema"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    cinemas ?? [],
    CINEMA_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedCinemas = sortedItems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  const openCreate = () => {
    setEditingCinema(null);
    setDialogOpen(true);
  };

  const openEdit = (cinema: Cinema) => {
    setEditingCinema(cinema);
    setDialogOpen(true);
  };

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3 border border-border bg-card p-3">
        <div className="relative min-w-[200px] flex-1">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            type="search"
            placeholder="Search cinema name or address..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={location}
          onValueChange={(val) => {
            setLocation(val);
            setPage(1);
          }}
          options={CINEMA_LOCATIONS.map((item) => ({
            value: item,
            label: item,
          }))}
          placeholder="Location"
          searchPlaceholder="Search location..."
          className="w-44"
        />

        <Button
          type="button"
          onClick={openCreate}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <Plus className="mr-2 h-4 w-4" />
          Add Cinema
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
            {error instanceof Error ? error.message : "Failed to load cinemas."}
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

      {cinemas && cinemas.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Building2 className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No cinemas found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Add your first cinema venue or adjust the location filter.
          </p>
          <Button
            type="button"
            onClick={openCreate}
            className="mt-4 h-9 rounded-none font-semibold"
          >
            <Plus className="mr-2 h-4 w-4" />
            Add Cinema
          </Button>
        </Card>
      )}

      {cinemas && cinemas.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Cinema Name"
                    sortKey="name"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Location"
                    sortKey="locationName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Address"
                    sortKey="address"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Hall Types</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedCinemas.map((cinema) => (
                  <TableRow key={cinema.id}>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText text={cinema.name} query={search} />
                    </TableCell>
                    <TableCell>
                      <span className="inline-flex items-center gap-1.5 text-muted-foreground">
                        <MapPin className="h-3.5 w-3.5 text-primary" />
                        <HighlightText
                          text={cinema.locationName}
                          query={search}
                        />
                      </span>
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={cinema.address || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <div className="flex flex-wrap gap-1.5">
                        {cinema.hallTypes.map((hall) => (
                          <Badge
                            key={hall}
                            variant="secondary"
                            className="rounded-none text-[11px]"
                          >
                            {hall}
                          </Badge>
                        ))}
                      </div>
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => openEdit(cinema)}
                          aria-label={`Edit ${cinema.name}`}
                        >
                          <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() =>
                            router.push(`/showtimes?cinemaId=${cinema.id}`)
                          }
                          aria-label={`Showtimes for ${cinema.name}`}
                        >
                          <Clock className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setDeletingCinema(cinema)}
                          aria-label={`Delete ${cinema.name}`}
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

          <div className="flex flex-wrap items-center justify-between gap-3 text-xs text-muted-foreground">
            <span>
              Page {currentPage} of {totalPages}
            </span>

            <div className="flex items-center gap-1">
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={currentPage <= 1}
                onClick={() => setPage((p) => Math.max(1, p - 1))}
                className="h-8 rounded-none"
              >
                Previous
              </Button>
              {Array.from({ length: totalPages }).map((_, idx) => {
                const pageNum = idx + 1;
                return (
                  <Button
                    key={pageNum}
                    type="button"
                    variant={pageNum === currentPage ? "default" : "outline"}
                    size="sm"
                    onClick={() => setPage(pageNum)}
                    className="h-8 w-8 rounded-none px-0"
                  >
                    {pageNum}
                  </Button>
                );
              })}
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={currentPage >= totalPages}
                onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                className="h-8 rounded-none"
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}

      {dialogOpen && (
        <CinemaFormDialog
          key={editingCinema?.id ?? "new"}
          open={dialogOpen}
          onOpenChange={setDialogOpen}
          cinema={editingCinema}
        />
      )}

      <AlertDialog
        open={Boolean(deletingCinema)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingCinema(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete cinema?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove &ldquo;{deletingCinema?.name}&rdquo;
              and its scheduled showtimes.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingCinema) {
                  deleteMutation.mutate(deletingCinema.id);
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
