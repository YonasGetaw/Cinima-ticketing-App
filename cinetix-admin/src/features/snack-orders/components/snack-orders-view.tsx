"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Search, ShoppingBag, Trash2 } from "lucide-react";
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
import { Button } from "@/components/ui/button";
import { Card } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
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
import {
  deleteSnackOrder,
  getSnackOrders,
  updateSnackOrderStatus,
} from "../services";
import type { SnackOrder, SnackOrderStatus } from "../types";

const ORDER_STATUSES: SnackOrderStatus[] = [
  "PENDING",
  "PREPARING",
  "READY",
  "COMPLETED",
  "CANCELLED",
];

const PAGE_SIZE = 6;

const SNACK_ORDER_SORT_ACCESSORS = {
  orderReference: (o: SnackOrder) => o.orderReference,
  customerName: (o: SnackOrder) => o.customerName,
  bookingReference: (o: SnackOrder) => o.bookingReference ?? "",
  totalPriceEtb: (o: SnackOrder) => o.totalPriceEtb,
  status: (o: SnackOrder) => o.status,
};

export function SnackOrdersView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("ALL");
  const [page, setPage] = useState(1);
  const [deletingOrder, setDeletingOrder] = useState<SnackOrder | null>(null);

  const { data: orders, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["snack-orders", { search, status }],
    queryFn: () => getSnackOrders({ search, status }),
  });

  const statusMutation = useMutation({
    mutationFn: ({
      id,
      nextStatus,
    }: {
      id: string;
      nextStatus: SnackOrderStatus;
    }) => updateSnackOrderStatus(id, { status: nextStatus }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["snack-orders"] });
      toast.success("Order status updated");
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update order status"
      );
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteSnackOrder(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["snack-orders"] });
      toast.success("Order deleted");
      setDeletingOrder(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete order"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    orders ?? [],
    SNACK_ORDER_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedOrders = sortedItems.slice(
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
            placeholder="Search order ref, booking ref, items..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={status}
          onValueChange={(val) => {
            setStatus(val);
            setPage(1);
          }}
          options={ORDER_STATUSES.map((item) => ({ value: item, label: item }))}
          placeholder="Status"
          searchPlaceholder="Search status..."
          className="w-40"
        />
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
              : "Failed to load snack orders."}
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

      {orders && orders.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <ShoppingBag className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No snack orders found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Customer snack &amp; concession orders will appear here.
          </p>
        </Card>
      )}

      {orders && orders.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Order Ref"
                    sortKey="orderReference"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Customer"
                    sortKey="customerName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Booking Ref"
                    sortKey="bookingReference"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Items</TableHead>
                  <SortableTableHead
                    label={`Total (${CURRENCY_CODE})`}
                    sortKey="totalPriceEtb"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Status"
                    sortKey="status"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedOrders.map((order) => (
                  <TableRow key={order.id}>
                    <TableCell className="font-mono text-xs font-semibold text-foreground">
                      <HighlightText
                        text={order.orderReference}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <p className="font-medium text-foreground">
                        <HighlightText
                          text={order.customerName}
                          query={search}
                        />
                      </p>
                      {order.customerContact && (
                        <p className="text-xs text-muted-foreground">
                          <HighlightText
                            text={order.customerContact}
                            query={search}
                          />
                        </p>
                      )}
                    </TableCell>
                    <TableCell className="font-mono text-xs text-muted-foreground">
                      <HighlightText
                        text={order.bookingReference || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="max-w-xs truncate text-muted-foreground">
                      <HighlightText
                        text={order.itemsSummary}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-primary">
                      {order.totalPriceEtb.toLocaleString("en-US")}{" "}
                      {CURRENCY_CODE}
                    </TableCell>
                    <TableCell>
                      <Select
                        value={order.status}
                        onValueChange={(nextVal) => {
                          if (nextVal && nextVal !== order.status) {
                            statusMutation.mutate({
                              id: order.id,
                              nextStatus: nextVal as SnackOrderStatus,
                            });
                          }
                        }}
                      >
                        <SelectTrigger className="!h-8 w-36 rounded-none bg-secondary/40 text-xs font-semibold">
                          <SelectValue>{order.status}</SelectValue>
                        </SelectTrigger>
                        <SelectContent className="rounded-none">
                          {ORDER_STATUSES.map((item) => (
                            <SelectItem key={item} value={item}>
                              {item}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </TableCell>
                    <TableCell className="text-right">
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon-sm"
                        onClick={() => setDeletingOrder(order)}
                        aria-label={`Delete order ${order.orderReference}`}
                      >
                        <Trash2 className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                      </Button>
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

      <AlertDialog
        open={Boolean(deletingOrder)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingOrder(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete snack order?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove order{" "}
              {deletingOrder?.orderReference}.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingOrder) {
                  deleteMutation.mutate(deletingOrder.id);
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
