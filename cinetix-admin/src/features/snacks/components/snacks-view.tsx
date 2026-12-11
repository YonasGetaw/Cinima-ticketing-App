"use client";

import { useState } from "react";
import Image from "next/image";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Pencil, Plus, Popcorn, Search, Trash2 } from "lucide-react";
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
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
  TablePagination,
} from "@/shared/components";
import { CURRENCY_CODE } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { deleteSnack, getSnacks } from "../services";
import type { Snack } from "../types";
import { SnackFormDialog } from "./snack-form-dialog";

const SNACK_CATEGORIES = ["Popcorn", "Beverages", "Combos", "Sweets"] as const;
const PAGE_SIZE = 6;

const SNACK_SORT_ACCESSORS = {
  name: (s: Snack) => s.name,
  category: (s: Snack) => s.category,
  priceEtb: (s: Snack) => s.priceEtb,
};

export function SnacksView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("ALL");
  const [page, setPage] = useState(1);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [editingSnack, setEditingSnack] = useState<Snack | null>(null);
  const [deletingSnack, setDeletingSnack] = useState<Snack | null>(null);

  const { data: snacks, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["snacks", { search, category }],
    queryFn: () => getSnacks({ search, category }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteSnack(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["snacks"] });
      toast.success("Product deleted");
      setDeletingSnack(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete product"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    snacks ?? [],
    SNACK_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedSnacks = sortedItems.slice(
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
            placeholder="Search snack name or description..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={category}
          onValueChange={(val) => {
            setCategory(val);
            setPage(1);
          }}
          options={SNACK_CATEGORIES.map((item) => ({
            value: item,
            label: item,
          }))}
          placeholder="Category"
          searchPlaceholder="Search category..."
          className="w-44"
        />

        <Button
          type="button"
          onClick={() => {
            setEditingSnack(null);
            setDialogOpen(true);
          }}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <Plus className="mr-2 h-4 w-4" />
          Add Product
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
            {error instanceof Error ? error.message : "Failed to load snacks."}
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

      {snacks && snacks.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Popcorn className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No products found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Add snacks, beverages, or combos to your concession menu.
          </p>
          <Button
            type="button"
            onClick={() => {
              setEditingSnack(null);
              setDialogOpen(true);
            }}
            className="mt-4 h-9 rounded-none font-semibold"
          >
            <Plus className="mr-2 h-4 w-4" />
            Add Product
          </Button>
        </Card>
      )}

      {snacks && snacks.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead className="w-16">Image</TableHead>
                  <SortableTableHead
                    label="Product Name"
                    sortKey="name"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Category"
                    sortKey="category"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label={`Price (${CURRENCY_CODE})`}
                    sortKey="priceEtb"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Description</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedSnacks.map((snack) => (
                  <TableRow key={snack.id}>
                    <TableCell>
                      <div className="flex h-10 w-10 shrink-0 items-center justify-center border border-border bg-secondary text-muted-foreground">
                        {snack.imageUrl ? (
                          <Image
                            src={snack.imageUrl}
                            alt={snack.name}
                            width={40}
                            height={40}
                            className="h-full w-full object-cover"
                          />
                        ) : (
                          <Popcorn className="h-4 w-4" />
                        )}
                      </div>
                    </TableCell>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText text={snack.name} query={search} />
                    </TableCell>
                    <TableCell>
                      <Badge variant="secondary" className="rounded-none">
                        {snack.category}
                      </Badge>
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-primary">
                      {snack.priceEtb.toLocaleString("en-US")} {CURRENCY_CODE}
                    </TableCell>
                    <TableCell className="max-w-xs truncate text-muted-foreground">
                      <HighlightText
                        text={snack.description || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => {
                            setEditingSnack(snack);
                            setDialogOpen(true);
                          }}
                          aria-label={`Edit ${snack.name}`}
                        >
                          <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setDeletingSnack(snack)}
                          aria-label={`Delete ${snack.name}`}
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
        <SnackFormDialog
          key={editingSnack?.id ?? "new"}
          open={dialogOpen}
          onOpenChange={setDialogOpen}
          snack={editingSnack}
        />
      )}

      <AlertDialog
        open={Boolean(deletingSnack)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingSnack(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete product?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove &ldquo;{deletingSnack?.name}&rdquo;
              from the concession menu.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingSnack) {
                  deleteMutation.mutate(deletingSnack.id);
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
