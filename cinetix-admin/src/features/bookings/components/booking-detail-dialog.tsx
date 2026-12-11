"use client";

import { useState } from "react";
import { QrCode } from "lucide-react";
import { QRCodeSVG } from "qrcode.react";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Dialog, DialogContent } from "@/components/ui/dialog";
import { Separator } from "@/components/ui/separator";
import { cn } from "@/lib/utils";
import { CURRENCY_CODE } from "@/shared/constants";
import type { Booking } from "../types";

const STATUS_CLASSES: Record<string, string> = {
  CONFIRMED: "border-success/30 bg-success/15 text-success",
  PENDING: "border-primary/30 bg-primary/15 text-primary",
  CANCELLED: "border-destructive/30 bg-destructive/10 text-destructive",
  REFUNDED: "border-info/30 bg-info/15 text-info",
};

interface BookingDetailDialogProps {
  booking: Booking | null;
  onOpenChange: (open: boolean) => void;
  onVerifyPayment: (booking: Booking) => void;
  onCancelBooking: (booking: Booking) => void;
  isUpdating?: boolean;
}

export function BookingDetailDialog({
  booking,
  onOpenChange,
  onVerifyPayment,
  onCancelBooking,
  isUpdating = false,
}: BookingDetailDialogProps) {
  const [showTicket, setShowTicket] = useState(false);

  if (!booking) {
    return null;
  }

  return (
    <Dialog
      open={Boolean(booking)}
      onOpenChange={(open) => {
        if (!open) {
          setShowTicket(false);
        }
        onOpenChange(open);
      }}
    >
      <DialogContent className="rounded-none p-6 sm:max-w-md">
        <div className="space-y-4">
          <div className="space-y-1">
            <div className="flex items-center justify-between gap-2">
              <span className="font-mono text-xs font-semibold tracking-wider text-primary uppercase">
                BOOKING #{booking.bookingReference}
              </span>
              <Badge
                variant="outline"
                className={cn(
                  "rounded-none px-2.5 py-0.5 text-[11px] font-semibold",
                  STATUS_CLASSES[booking.paymentStatus] ??
                    "border-border bg-secondary text-muted-foreground"
                )}
              >
                {booking.paymentStatus}
              </Badge>
            </div>
            <h3 className="text-xl font-bold tracking-tight text-foreground">
              {booking.customerName}
            </h3>
            {booking.customerContact && (
              <p className="text-xs text-muted-foreground">
                {booking.customerContact}
              </p>
            )}
          </div>

          <Separator />

          <div className="space-y-2.5 text-xs">
            <div className="flex items-center justify-between gap-4">
              <span className="text-muted-foreground">Movie</span>
              <span className="font-medium text-foreground">
                {booking.movieTitle || "—"}
              </span>
            </div>
            <div className="flex items-center justify-between gap-4">
              <span className="text-muted-foreground">Cinema</span>
              <span className="font-medium text-foreground">
                {booking.cinemaName || "—"}
              </span>
            </div>
            <div className="flex items-center justify-between gap-4">
              <span className="text-muted-foreground">Showtime</span>
              <span className="font-medium tabular-nums text-foreground">
                {booking.showDate
                  ? `${booking.showDate} · ${booking.showTime}`
                  : "—"}
              </span>
            </div>
            <div className="flex items-center justify-between gap-4">
              <span className="text-muted-foreground">Seats</span>
              <span className="font-medium text-foreground">
                {booking.seatsSummary}
              </span>
            </div>
            <div className="flex items-center justify-between gap-4">
              <span className="text-muted-foreground">Payment</span>
              <span className="font-medium text-foreground">
                {booking.paymentType} · {booking.paymentStatus}
              </span>
            </div>
          </div>

          <Separator />

          <div className="flex items-center justify-between">
            <span className="text-sm font-medium text-foreground">
              Total Amount
            </span>
            <span className="text-base font-bold tabular-nums text-primary">
              {booking.totalPriceEtb.toLocaleString("en-US")} {CURRENCY_CODE}
            </span>
          </div>

          {showTicket && (
            <div className="flex flex-col items-center justify-center gap-3 border border-border bg-white p-6 text-zinc-950">
              <QRCodeSVG
                value={`CINETIX:${booking.bookingReference}`}
                size={220}
                bgColor="#FFFFFF"
                fgColor="#09090B"
                level="M"
              />
              <span className="font-mono text-xs font-semibold tracking-wider text-zinc-900">
                CINETIX:{booking.bookingReference}
              </span>
            </div>
          )}

          <div className="space-y-2 pt-1">
            <Button
              type="button"
              onClick={() => setShowTicket((prev) => !prev)}
              className="h-10 w-full rounded-none font-semibold"
            >
              <QrCode className="mr-2 h-4 w-4" />
              {showTicket ? "Hide Ticket" : "View Ticket"}
            </Button>

            <div className="grid grid-cols-2 gap-2">
              <Button
                type="button"
                variant="outline"
                disabled={
                  isUpdating || booking.paymentStatus === "CONFIRMED"
                }
                onClick={() => onVerifyPayment(booking)}
                className="h-9 rounded-none"
              >
                Verify Payment
              </Button>
              <Button
                type="button"
                variant="outline"
                disabled={
                  isUpdating || booking.paymentStatus === "CANCELLED"
                }
                onClick={() => onCancelBooking(booking)}
                className="h-9 rounded-none border-destructive/40 text-destructive hover:bg-destructive/10 hover:text-destructive"
              >
                Cancel Booking
              </Button>
            </div>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  );
}
