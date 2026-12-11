"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { CreditCard, Eye, RotateCcw, Search } from "lucide-react";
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
import { cn } from "@/lib/utils";
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
  TablePagination,
} from "@/shared/components";
import { CURRENCY_CODE } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { getPayments, updatePaymentStatus } from "../services";
import type { Payment, PaymentStatus } from "../types";
import { PaymentDetailDialog } from "./payment-detail-dialog";

const STATUS_OPTIONS: PaymentStatus[] = [
  "SUCCESS",
  "PENDING",
  "FAILED",
  "CANCELLED",
  "REFUNDED",
];

const METHOD_OPTIONS = [
  "CHAPA",
  "TELEBIRR",
  "CBE_BIRR",
  "BANK_CARD",
  "BANK_TRANSFER",
] as const;

const STATUS_CLASSES: Record<PaymentStatus, string> = {
  SUCCESS: "border-success/30 bg-success/15 text-success",
  PENDING: "border-primary/30 bg-primary/15 text-primary",
  FAILED: "border-destructive/30 bg-destructive/10 text-destructive",
  CANCELLED: "border-border bg-secondary text-muted-foreground",
  REFUNDED: "border-info/30 bg-info/15 text-info",
};

const PAGE_SIZE = 6;

const PAYMENT_SORT_ACCESSORS = {
  bookingReference: (p: Payment) => p.bookingReference,
  chapaTxRef: (p: Payment) => p.chapaTxRef,
  paymentMethod: (p: Payment) => p.paymentMethod,
  amountEtb: (p: Payment) => p.amountEtb,
  status: (p: Payment) => p.status,
  paidAt: (p: Payment) => p.paidAt ?? "",
};

export function PaymentsView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("ALL");
  const [method, setMethod] = useState("ALL");
  const [page, setPage] = useState(1);
  const [viewingPayment, setViewingPayment] = useState<Payment | null>(null);
  const [refundingPayment, setRefundingPayment] = useState<Payment | null>(
    null
  );

  const { data: payments, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["payments", { search, status, method }],
    queryFn: () => getPayments({ search, status, method }),
  });

  const refundMutation = useMutation({
    mutationFn: (id: string) => updatePaymentStatus(id, { status: "REFUNDED" }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["payments"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success("Payment marked as refunded");
      setRefundingPayment(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to refund payment"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    payments ?? [],
    PAYMENT_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedPayments = sortedItems.slice(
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
            placeholder="Search booking ref, tx ref..."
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
          options={STATUS_OPTIONS.map((item) => ({ value: item, label: item }))}
          placeholder="Status"
          searchPlaceholder="Search status..."
          className="w-40"
        />

        <SearchableSelect
          value={method}
          onValueChange={(val) => {
            setMethod(val);
            setPage(1);
          }}
          options={METHOD_OPTIONS.map((item) => ({ value: item, label: item }))}
          placeholder="Payment Method"
          searchPlaceholder="Search method..."
          className="w-44"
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
              : "Failed to load payments."}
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

      {payments && payments.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <CreditCard className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No payments found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Payment transactions will appear here once processed.
          </p>
        </Card>
      )}

      {payments && payments.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Booking Ref"
                    sortKey="bookingReference"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Transaction Ref"
                    sortKey="chapaTxRef"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Method"
                    sortKey="paymentMethod"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label={`Amount (${CURRENCY_CODE})`}
                    sortKey="amountEtb"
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
                  <SortableTableHead
                    label="Paid At"
                    sortKey="paidAt"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedPayments.map((payment) => (
                  <TableRow key={payment.id}>
                    <TableCell className="font-mono text-xs font-semibold text-foreground">
                      <HighlightText
                        text={payment.bookingReference}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="font-mono text-xs text-muted-foreground">
                      <HighlightText
                        text={payment.chapaTxRef}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="text-xs font-medium">
                      {payment.paymentMethod}
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-primary">
                      {payment.amountEtb.toLocaleString("en-US")}{" "}
                      {payment.currency}
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className={cn(
                          "rounded-none px-2 py-0.5 text-[11px] font-semibold",
                          STATUS_CLASSES[payment.status]
                        )}
                      >
                        {payment.status}
                      </Badge>
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {payment.paidAt
                        ? new Date(payment.paidAt).toLocaleDateString()
                        : "—"}
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setViewingPayment(payment)}
                          aria-label={`View payment ${payment.chapaTxRef}`}
                        >
                          <Eye className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        {payment.status === "SUCCESS" && (
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon-sm"
                            onClick={() => setRefundingPayment(payment)}
                            aria-label={`Refund payment ${payment.chapaTxRef}`}
                          >
                            <RotateCcw className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                          </Button>
                        )}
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

      <PaymentDetailDialog
        payment={viewingPayment}
        onOpenChange={(open) => {
          if (!open) {
            setViewingPayment(null);
          }
        }}
      />

      <AlertDialog
        open={Boolean(refundingPayment)}
        onOpenChange={(open) => {
          if (!open) {
            setRefundingPayment(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Mark payment as refunded?</AlertDialogTitle>
            <AlertDialogDescription>
              This will update transaction {refundingPayment?.chapaTxRef} (
              {refundingPayment?.amountEtb.toLocaleString("en-US")}{" "}
              {CURRENCY_CODE}) to REFUNDED.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (refundingPayment) {
                  refundMutation.mutate(refundingPayment.id);
                }
              }}
              className="rounded-none bg-destructive text-white hover:bg-destructive/90"
            >
              {refundMutation.isPending ? "Updating..." : "Confirm Refund"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
