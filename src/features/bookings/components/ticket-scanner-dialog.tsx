"use client";

import { useEffect, useRef, useState } from "react";
import { Camera, CameraOff, CheckCircle2, QrCode, Search } from "lucide-react";
import { toast } from "sonner";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Input } from "@/components/ui/input";
import { CURRENCY_CODE } from "@/shared/constants";
import type { Booking } from "../types";

interface TicketScannerDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  bookings: Booking[];
  onSelectBooking: (booking: Booking) => void;
}

type BarcodeDetectorResult = { rawValue?: string };
type BarcodeDetectorInstance = {
  detect: (source: HTMLVideoElement) => Promise<BarcodeDetectorResult[]>;
};
type BarcodeDetectorConstructor = new (options?: {
  formats?: string[];
}) => BarcodeDetectorInstance;

export function TicketScannerDialog({
  open,
  onOpenChange,
  bookings,
  onSelectBooking,
}: TicketScannerDialogProps) {
  const [code, setCode] = useState("");
  const [cameraActive, setCameraActive] = useState(false);
  const videoRef = useRef<HTMLVideoElement | null>(null);
  const streamRef = useRef<MediaStream | null>(null);

  const normalizedCode = code.trim().replace(/^CINETIX:/i, "").toLowerCase();
  const matchedBooking = normalizedCode
    ? bookings.find(
        (b) => b.bookingReference.toLowerCase() === normalizedCode
      )
    : undefined;

  const stopTracks = () => {
    streamRef.current?.getTracks().forEach((track) => track.stop());
    streamRef.current = null;
  };

  const stopCamera = () => {
    stopTracks();
    setCameraActive(false);
  };

  useEffect(() => {
    if (!cameraActive) {
      return;
    }

    const Detector = (
      window as unknown as { BarcodeDetector?: BarcodeDetectorConstructor }
    ).BarcodeDetector;

    if (!Detector) {
      return;
    }

    const detector = new Detector({ formats: ["qr_code"] });
    const interval = setInterval(async () => {
      if (!videoRef.current || videoRef.current.readyState < 2) {
        return;
      }
      try {
        const results = await detector.detect(videoRef.current);
        const raw = results[0]?.rawValue;
        if (raw) {
          setCode(raw);
          stopTracks();
          setCameraActive(false);
          toast.success("QR code scanned");
        }
      } catch {
        return;
      }
    }, 400);

    return () => {
      clearInterval(interval);
      stopTracks();
    };
  }, [cameraActive]);

  const startCamera = async () => {
    const Detector = (
      window as unknown as { BarcodeDetector?: BarcodeDetectorConstructor }
    ).BarcodeDetector;

    if (!Detector) {
      toast.error(
        "Camera QR detector not supported in this browser. Enter or scan code into the field."
      );
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: { facingMode: "environment" },
      });
      streamRef.current = stream;
      if (videoRef.current) {
        videoRef.current.srcObject = stream;
      }
      setCameraActive(true);
    } catch {
      toast.error("Unable to access camera");
    }
  };

  const handleOpenChange = (nextOpen: boolean) => {
    if (!nextOpen) {
      stopCamera();
    }
    onOpenChange(nextOpen);
  };

  return (
    <Dialog open={open} onOpenChange={handleOpenChange}>
      <DialogContent className="rounded-none sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <QrCode className="h-4 w-4 text-primary" />
            <span>Scan Ticket</span>
          </DialogTitle>
        </DialogHeader>

        <div className="space-y-4">
          <div className="flex gap-2">
            <div className="relative flex-1">
              <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                value={code}
                onChange={(e) => setCode(e.target.value)}
                placeholder="Scan or enter booking reference..."
                className="h-9 bg-secondary/40 pl-9"
              />
            </div>

            <Button
              type="button"
              variant="outline"
              onClick={cameraActive ? stopCamera : startCamera}
              className="h-9 shrink-0 rounded-none"
            >
              {cameraActive ? (
                <>
                  <CameraOff className="mr-2 h-4 w-4" />
                  Stop
                </>
              ) : (
                <>
                  <Camera className="mr-2 h-4 w-4" />
                  Camera
                </>
              )}
            </Button>
          </div>

          {cameraActive && (
            <div className="border border-border bg-black">
              <video
                ref={videoRef}
                autoPlay
                playsInline
                muted
                className="h-52 w-full object-cover"
              />
            </div>
          )}

          {normalizedCode && !matchedBooking && (
            <div className="border border-destructive/40 bg-destructive/10 p-3 text-xs text-destructive">
              No booking found for &ldquo;{code.trim()}&rdquo;.
            </div>
          )}

          {matchedBooking && (
            <div className="space-y-3 border border-border bg-secondary/40 p-4 text-xs">
              <div className="flex items-center justify-between">
                <span className="inline-flex items-center gap-1.5 font-semibold text-success">
                  <CheckCircle2 className="h-4 w-4" />
                  {matchedBooking.bookingReference}
                </span>
                <Badge variant="secondary" className="rounded-none">
                  {matchedBooking.paymentStatus}
                </Badge>
              </div>
              <div className="space-y-1">
                <p className="font-semibold text-foreground">
                  {matchedBooking.customerName}
                </p>
                <p className="text-muted-foreground">
                  {matchedBooking.movieTitle} · {matchedBooking.cinemaName}
                </p>
                <p className="text-muted-foreground">
                  Seats: {matchedBooking.seatsSummary} ·{" "}
                  {matchedBooking.totalPriceEtb.toLocaleString("en-US")}{" "}
                  {CURRENCY_CODE}
                </p>
              </div>
              <Button
                type="button"
                onClick={() => {
                  handleOpenChange(false);
                  onSelectBooking(matchedBooking);
                }}
                className="h-9 w-full rounded-none font-semibold"
              >
                Open Booking
              </Button>
            </div>
          )}
        </div>
      </DialogContent>
    </Dialog>
  );
}
