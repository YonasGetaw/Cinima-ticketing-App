import { jsPDF } from "jspdf";
import autoTable from "jspdf-autotable";
import { APP_NAME, CURRENCY_CODE, TIMEZONE } from "@/shared/constants";
import type { ReportsData } from "../types";

const RANGE_LABELS: Record<ReportsData["range"], string> = {
  "7d": "Last 7 Days",
  "30d": "Last 30 Days",
  "90d": "Last 90 Days",
  all: "All Time",
};

function formatCurrency(value: number): string {
  return `${value.toLocaleString("en-US")} ${CURRENCY_CODE}`;
}

export function exportReportPdf(
  data: ReportsData,
  selectedMethods?: Set<string>,
  selectedCinemas?: Set<string>
): void {
  const paymentRows =
    selectedMethods && selectedMethods.size > 0
      ? data.paymentBreakdown.filter((item) => selectedMethods.has(item.method))
      : data.paymentBreakdown;

  const cinemaRows =
    selectedCinemas && selectedCinemas.size > 0
      ? data.topCinemas.filter((item) => selectedCinemas.has(item.name))
      : data.topCinemas;

  const doc = new jsPDF({ orientation: "portrait", unit: "pt", format: "a4" });

  doc.setFillColor(17, 17, 20);
  doc.rect(0, 0, doc.internal.pageSize.getWidth(), 78, "F");

  doc.setTextColor(229, 160, 0);
  doc.setFontSize(18);
  doc.setFont("helvetica", "bold");
  doc.text(`${APP_NAME} Admin — Financial & Operations Report`, 40, 36);

  doc.setTextColor(200, 200, 205);
  doc.setFontSize(9);
  doc.setFont("helvetica", "normal");
  doc.text(
    `Range: ${RANGE_LABELS[data.range]}   |   Generated: ${new Date(data.generatedAt).toLocaleString()}   |   ${TIMEZONE}`,
    40,
    56
  );

  autoTable(doc, {
    startY: 98,
    head: [["Metric", "Value"]],
    body: [
      ["Total Revenue", formatCurrency(data.summary.totalRevenueEtb)],
      ["Ticket Revenue", formatCurrency(data.summary.totalTicketRevenueEtb)],
      ["Snack Revenue", formatCurrency(data.summary.totalSnackRevenueEtb)],
      ["Total Bookings", String(data.summary.totalBookings)],
      ["Confirmed Bookings", String(data.summary.confirmedBookings)],
      ["Cancelled Bookings", String(data.summary.cancelledBookings)],
      ["Average Ticket Order", formatCurrency(data.summary.averageOrderEtb)],
    ],
    theme: "grid",
    headStyles: { fillColor: [229, 160, 0], textColor: [9, 9, 11] },
    styles: { fontSize: 9 },
  });

  const afterSummaryY =
    (doc as unknown as { lastAutoTable?: { finalY: number } }).lastAutoTable
      ?.finalY ?? 260;

  autoTable(doc, {
    startY: afterSummaryY + 20,
    head: [["Payment Method", "Transactions", `Amount (${CURRENCY_CODE})`]],
    body:
      paymentRows.length > 0
        ? paymentRows.map((item) => [
            item.method,
            String(item.count),
            formatCurrency(item.amountEtb),
          ])
        : [["No transactions", "0", formatCurrency(0)]],
    theme: "grid",
    headStyles: { fillColor: [24, 24, 27], textColor: [255, 255, 255] },
    styles: { fontSize: 9 },
  });

  const afterPaymentsY =
    (doc as unknown as { lastAutoTable?: { finalY: number } }).lastAutoTable
      ?.finalY ?? 400;

  autoTable(doc, {
    startY: afterPaymentsY + 20,
    head: [["Top Movies", "Bookings", `Revenue (${CURRENCY_CODE})`]],
    body:
      data.topMovies.length > 0
        ? data.topMovies.map((item) => [
            item.name,
            String(item.bookings),
            formatCurrency(item.revenueEtb),
          ])
        : [["No movie bookings", "0", formatCurrency(0)]],
    theme: "grid",
    headStyles: { fillColor: [24, 24, 27], textColor: [255, 255, 255] },
    styles: { fontSize: 9 },
  });

  const afterMoviesY =
    (doc as unknown as { lastAutoTable?: { finalY: number } }).lastAutoTable
      ?.finalY ?? 540;

  autoTable(doc, {
    startY: afterMoviesY + 20,
    head: [["Top Cinemas", "Bookings", `Revenue (${CURRENCY_CODE})`]],
    body:
      cinemaRows.length > 0
        ? cinemaRows.map((item) => [
            item.name,
            String(item.bookings),
            formatCurrency(item.revenueEtb),
          ])
        : [["No cinema bookings", "0", formatCurrency(0)]],
    theme: "grid",
    headStyles: { fillColor: [24, 24, 27], textColor: [255, 255, 255] },
    styles: { fontSize: 9 },
  });

  doc.save(`cinetix-report-${data.range}.pdf`);
}
