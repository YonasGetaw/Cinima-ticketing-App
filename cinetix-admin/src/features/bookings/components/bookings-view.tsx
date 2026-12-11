"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import {
  CheckCircle2,
  Eye,
  QrCode,
  Search,
  Ticket,
  Trash2,
  XCircle,
} from "lucide-react";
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
import {
  deleteBooking,
  getBookings,
  updateBookingStatus,
} from "../services";
import type { Booking, BookingStatus } from "../types";
import { BookingDetailDialog } from "./booking-detail-dialog";
import { TicketScannerDialog } from "./ticket-scanner-dialog";

const STATUS_OPTIONS: BookingStatus[] = [
  "CONFIRMED",
  "PENDING",
  "CANCELLED",
  "REFUNDED",
];

const PAYMENT_TYPE_OPTIONS = [
  "CHAPA",
  "TELEBIRR",
  "CBE_BIRR",
  "BANK_CARD",
  "BANK_TRANSFER",
] as const;

const STATUS_CLASSES: Record<string, string> = {
  CONFIRMED: "border-success/30 bg-success/15 text-success",
  PENDING: "border-primary/30 bg-primary/15 text-primary",
  CANCELLED: "border-destructive/30 bg-destructive/10 text-destructive",
  REFUNDED: "border-info/30 bg-info/15 text-info",
};

const PAGE_SIZE = 6;

const BOOKING_SORT_ACCESSORS = {
  bookingReference: (b: Booking) => b.bookingReference,
  customerName: (b: Booking) => b.customerName,
  movieTitle: (b: Booking) => b.movieTitle,
  showDate: (b: Booking) => `${b.showDate} ${b.showTime}`,
  totalPriceEtb: (b: Booking) => b.totalPriceEtb,
  paymentStatus: (b: Booking) => b.paymentStatus,
};

export function BookingsView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [status, setStatus] = useState("ALL");
  const [paymentType, setPaymentType] = useState("ALL");
  const [page, setPage] = useState(1);
  const [scannerOpen, setScannerOpen] = useState(false);
  const [viewingBooking, setViewingBooking] = useState<Booking | null>(null);
  const [deletingBooking, setDeletingBooking] = useState<Booking | null>(null);

  const { data: bookings, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["bookings", { search, status, paymentType }],
    queryFn: () => getBookings({ search, status, paymentType }),
  });

  const statusMutation = useMutation({
    mutationFn: ({
      id,
      paymentStatus,
    }: {
      id: string;
      paymentStatus: BookingStatus;
    }) => updateBookingStatus(id, { paymentStatus }),
    onSuccess: (updated) => {
      queryClient.invalidateQueries({ queryKey: ["bookings"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      setViewingBooking((prev) =>
        prev?.id === updated.id
          ? { ...prev, paymentStatus: updated.paymentStatus }
          : prev
      );
      toast.success("Booking status updated");
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update booking"
      );
    },
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteBooking(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["bookings"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success("Booking deleted");
      setDeletingBooking(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete booking"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    bookings ?? [],
    BOOKING_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedBookings = sortedItems.slice(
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
            placeholder="Search reference, customer, movie..."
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
          value={paymentType}
          onValueChange={(val) => {
            setPaymentType(val);
            setPage(1);
          }}
          options={PAYMENT_TYPE_OPTIONS.map((item) => ({
            value: item,
            label: item,
          }))}
          placeholder="Payment Method"
          searchPlaceholder="Search method..."
          className="w-44"
        />

        <Button
          type="button"
          onClick={() => setScannerOpen(true)}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <QrCode className="mr-2 h-4 w-4" />
          Scan Ticket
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
              : "Failed to load bookings."}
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

      {bookings && bookings.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Ticket className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No bookings found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Customer reservations will appear here once booked.
          </p>
        </Card>
      )}

      {bookings && bookings.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Reference"
                    sortKey="bookingReference"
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
                    label="Movie & Cinema"
                    sortKey="movieTitle"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Showtime"
                    sortKey="showDate"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Seats</TableHead>
                  <SortableTableHead
                    label={`Total (${CURRENCY_CODE})`}
                    sortKey="totalPriceEtb"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Payment</TableHead>
                  <SortableTableHead
                    label="Status"
                    sortKey="paymentStatus"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedBookings.map((booking) => (
                  <TableRow key={booking.id}>
                    <TableCell className="font-mono text-xs font-semibold text-foreground">
                      <HighlightText
                        text={booking.bookingReference}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <p className="font-medium text-foreground">
                        <HighlightText
                          text={booking.customerName}
                          query={search}
                        />
                      </p>
                      {booking.customerContact && (
                        <p className="text-xs text-muted-foreground">
                          <HighlightText
                            text={booking.customerContact}
                            query={search}
                          />
                        </p>
                      )}
                    </TableCell>
                    <TableCell>
                      <p className="font-medium text-foreground">
                        <HighlightText
                          text={booking.movieTitle || "—"}
                          query={search}
                        />
                      </p>
                      <p className="text-xs text-muted-foreground">
                        <HighlightText
                          text={booking.cinemaName || "—"}
                          query={search}
                        />
                      </p>
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {booking.showDate
                        ? `${booking.showDate} ${booking.showTime}`
                        : "—"}
                    </TableCell>
                    <TableCell className="font-medium">
                      <HighlightText
                        text={booking.seatsSummary}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-primary">
                      {booking.totalPriceEtb.toLocaleString("en-US")}{" "}
                      {CURRENCY_CODE}
                    </TableCell>
                    <TableCell className="text-xs text-muted-foreground">
                      {booking.paymentType}
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className={cn(
                          "rounded-none px-2 py-0.5 text-[11px] font-semibold",
                          STATUS_CLASSES[booking.paymentStatus] ??
                            "border-border bg-secondary text-muted-foreground"
                        )}
                      >
                        {booking.paymentStatus}
                      </Badge>
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setViewingBooking(booking)}
                          aria-label={`View booking ${booking.bookingReference}`}
                        >
                          <Eye className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        {booking.paymentStatus !== "CONFIRMED" && (
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon-sm"
                            onClick={() =>
                              statusMutation.mutate({
                                id: booking.id,
                                paymentStatus: "CONFIRMED",
                              })
                            }
                            aria-label={`Confirm booking ${booking.bookingReference}`}
                          >
                            <CheckCircle2 className="h-4 w-4 text-muted-foreground hover:text-success" />
                          </Button>
                        )}
                        {booking.paymentStatus !== "CANCELLED" && (
                          <Button
                            type="button"
                            variant="ghost"
                            size="icon-sm"
                            onClick={() =>
                              statusMutation.mutate({
                                id: booking.id,
                                paymentStatus: "CANCELLED",
                              })
                            }
                            aria-label={`Cancel booking ${booking.bookingReference}`}
                          >
                            <XCircle className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                          </Button>
                        )}
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setDeletingBooking(booking)}
                          aria-label={`Delete booking ${booking.bookingReference}`}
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

      <TicketScannerDialog
        open={scannerOpen}
        onOpenChange={setScannerOpen}
        bookings={bookings ?? []}
        onSelectBooking={(booking) => setViewingBooking(booking)}
      />

      <BookingDetailDialog
        booking={viewingBooking}
        onOpenChange={(open) => {
          if (!open) {
            setViewingBooking(null);
          }
        }}
        isUpdating={statusMutation.isPending}
        onVerifyPayment={(booking) =>
          statusMutation.mutate({
            id: booking.id,
            paymentStatus: "CONFIRMED",
          })
        }
        onCancelBooking={(booking) =>
          statusMutation.mutate({
            id: booking.id,
            paymentStatus: "CANCELLED",
          })
        }
      />

      <AlertDialog
        open={Boolean(deletingBooking)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingBooking(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete booking?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove booking{" "}
              {deletingBooking?.bookingReference}.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingBooking) {
                  deleteMutation.mutate(deletingBooking.id);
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
