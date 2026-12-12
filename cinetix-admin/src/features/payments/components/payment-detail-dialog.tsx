"use client";

import { Badge } from "@/components/ui/badge";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Separator } from "@/components/ui/separator";
import type { Payment } from "../types";

interface PaymentDetailDialogProps {
  payment: Payment | null;
  onOpenChange: (open: boolean) => void;
}

export function PaymentDetailDialog({
  payment,
  onOpenChange,
}: PaymentDetailDialogProps) {
  if (!payment) {
    return null;
  }

  return (
    <Dialog open={Boolean(payment)} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="flex items-center justify-between gap-2">
            <span>{payment.chapaTxRef}</span>
            <Badge variant="secondary" className="rounded-none">
              {payment.status}
            </Badge>
          </DialogTitle>
        </DialogHeader>

        <div className="space-y-3 text-xs">
          <div className="grid grid-cols-2 gap-2">
            <span className="text-muted-foreground">Booking Reference</span>
            <span className="text-right font-mono font-medium">
              {payment.bookingReference}
            </span>
            <span className="text-muted-foreground">Payment Method</span>
            <span className="text-right font-medium">
              {payment.paymentMethod}
            </span>
            <span className="text-muted-foreground">Chapa Reference</span>
            <span className="text-right font-mono">
              {payment.chapaReference || "—"}
            </span>
          </div>

          <Separator />

          <div className="grid grid-cols-2 gap-2">
            <span className="text-muted-foreground">Paid At</span>
            <span className="text-right tabular-nums">
              {payment.paidAt
                ? new Date(payment.paidAt).toLocaleString()
                : "—"}
            </span>
            <span className="text-muted-foreground">Amount</span>
            <span className="text-right text-sm font-bold text-primary tabular-nums">
              {payment.amountEtb.toLocaleString("en-US")} {payment.currency}
            </span>
          </div>
        </div>
      </DialogContent>
    </Dialog>
  );
}
