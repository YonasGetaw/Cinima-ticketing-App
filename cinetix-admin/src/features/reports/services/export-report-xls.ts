import * as XLSX from "xlsx";
import { CURRENCY_CODE } from "@/shared/constants";
import type { ReportsData } from "../types";

export function exportReportXls(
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

  const workbook = XLSX.utils.book_new();

  const summarySheet = XLSX.utils.json_to_sheet([
    { Metric: `Total Revenue (${CURRENCY_CODE})`, Value: data.summary.totalRevenueEtb },
    { Metric: `Ticket Revenue (${CURRENCY_CODE})`, Value: data.summary.totalTicketRevenueEtb },
    { Metric: `Snack Revenue (${CURRENCY_CODE})`, Value: data.summary.totalSnackRevenueEtb },
    { Metric: "Total Bookings", Value: data.summary.totalBookings },
    { Metric: "Confirmed Bookings", Value: data.summary.confirmedBookings },
    { Metric: "Cancelled Bookings", Value: data.summary.cancelledBookings },
    { Metric: `Average Ticket Order (${CURRENCY_CODE})`, Value: data.summary.averageOrderEtb },
  ]);
  XLSX.utils.book_append_sheet(workbook, summarySheet, "Summary");

  const paymentsSheet = XLSX.utils.json_to_sheet(
    paymentRows.map((p) => ({
      "Payment Method": p.method,
      Transactions: p.count,
      [`Amount (${CURRENCY_CODE})`]: p.amountEtb,
    }))
  );
  XLSX.utils.book_append_sheet(workbook, paymentsSheet, "Payments");

  const moviesSheet = XLSX.utils.json_to_sheet(
    data.topMovies.map((m) => ({
      Movie: m.name,
      Bookings: m.bookings,
      [`Revenue (${CURRENCY_CODE})`]: m.revenueEtb,
    }))
  );
  XLSX.utils.book_append_sheet(workbook, moviesSheet, "Top Movies");

  const cinemasSheet = XLSX.utils.json_to_sheet(
    cinemaRows.map((c) => ({
      Cinema: c.name,
      Bookings: c.bookings,
      [`Revenue (${CURRENCY_CODE})`]: c.revenueEtb,
    }))
  );
  XLSX.utils.book_append_sheet(workbook, cinemasSheet, "Top Cinemas");

  XLSX.writeFile(workbook, `cinetix-report-${data.range}.xlsx`);
}
