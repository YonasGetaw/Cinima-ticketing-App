"use client";

import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import {
  Bar,
  BarChart,
  CartesianGrid,
  Cell,
  Pie,
  PieChart,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from "recharts";
import {
  Calendar,
  FileDown,
  FileSpreadsheet,
  Popcorn,
  Ticket,
  TrendingUp,
  Wallet,
} from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import { Card, CardContent, CardHeader, CardTitle } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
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
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import {
  CHART_AXIS_TICK,
  CHART_TOOLTIP_STYLE,
} from "@/features/dashboard/components/chart-styles";
import { SortableTableHead, TablePagination } from "@/shared/components";
import { CURRENCY_CODE } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { exportReportPdf, exportReportXls, getReportsData } from "../services";
import type {
  PaymentBreakdownItem,
  ReportRange,
  TopPerformanceItem,
} from "../types";

const RANGE_LABELS: Record<ReportRange, string> = {
  "7d": "Last 7 Days",
  "30d": "Last 30 Days",
  "90d": "Last 90 Days",
  all: "All Time",
};

const PIE_COLORS = ["#E5A000", "#22C55E", "#3B82F6", "#F59E0B", "#A1A1AA"];
const PAGE_SIZE = 5;

const PAYMENT_SORT_ACCESSORS = {
  method: (i: PaymentBreakdownItem) => i.method,
  count: (i: PaymentBreakdownItem) => i.count,
  amountEtb: (i: PaymentBreakdownItem) => i.amountEtb,
};

const PERFORMANCE_SORT_ACCESSORS = {
  name: (i: TopPerformanceItem) => i.name,
  bookings: (i: TopPerformanceItem) => i.bookings,
  revenueEtb: (i: TopPerformanceItem) => i.revenueEtb,
};

function toggleSetItem(prev: Set<string>, key: string, checked: boolean) {
  const next = new Set(prev);
  if (checked) {
    next.add(key);
  } else {
    next.delete(key);
  }
  return next;
}

export function ReportsView() {
  const [range, setRange] = useState<ReportRange>("30d");
  const [paymentsPage, setPaymentsPage] = useState(1);
  const [moviesPage, setMoviesPage] = useState(1);
  const [cinemasPage, setCinemasPage] = useState(1);
  const [selectedMethods, setSelectedMethods] = useState<Set<string>>(
    () => new Set()
  );
  const [selectedCinemas, setSelectedCinemas] = useState<Set<string>>(
    () => new Set()
  );

  const { data, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["reports", range],
    queryFn: () => getReportsData(range),
  });

  const handleExportPdf = () => {
    if (!data) {
      return;
    }
    exportReportPdf(data, selectedMethods, selectedCinemas);
    toast.success("PDF report downloaded");
  };

  const handleExportXls = () => {
    if (!data) {
      return;
    }
    exportReportXls(data, selectedMethods, selectedCinemas);
    toast.success("Excel report downloaded");
  };

  const summaryCards = data
    ? [
        {
          label: `Total Revenue (${CURRENCY_CODE})`,
          value: `${data.summary.totalRevenueEtb.toLocaleString("en-US")} ${CURRENCY_CODE}`,
          icon: Wallet,
        },
        {
          label: `Ticket Revenue (${CURRENCY_CODE})`,
          value: `${data.summary.totalTicketRevenueEtb.toLocaleString("en-US")} ${CURRENCY_CODE}`,
          icon: Ticket,
        },
        {
          label: `Snack Revenue (${CURRENCY_CODE})`,
          value: `${data.summary.totalSnackRevenueEtb.toLocaleString("en-US")} ${CURRENCY_CODE}`,
          icon: Popcorn,
        },
        {
          label: "Confirmed Bookings",
          value: data.summary.confirmedBookings.toLocaleString("en-US"),
          icon: TrendingUp,
        },
      ]
    : [];

  const paymentItems = data?.paymentBreakdown ?? [];
  const paymentSort = useTableSort(paymentItems, PAYMENT_SORT_ACCESSORS);
  const paymentTotalPages = Math.max(
    1,
    Math.ceil(paymentSort.sortedItems.length / PAGE_SIZE)
  );
  const currentPaymentsPage = Math.min(paymentsPage, paymentTotalPages);
  const paginatedPayments = paymentSort.sortedItems.slice(
    (currentPaymentsPage - 1) * PAGE_SIZE,
    currentPaymentsPage * PAGE_SIZE
  );

  const movieItems = data?.topMovies ?? [];
  const movieSort = useTableSort(movieItems, PERFORMANCE_SORT_ACCESSORS);
  const movieTotalPages = Math.max(
    1,
    Math.ceil(movieSort.sortedItems.length / PAGE_SIZE)
  );
  const currentMoviesPage = Math.min(moviesPage, movieTotalPages);
  const paginatedMovies = movieSort.sortedItems.slice(
    (currentMoviesPage - 1) * PAGE_SIZE,
    currentMoviesPage * PAGE_SIZE
  );

  const cinemaItems = data?.topCinemas ?? [];
  const cinemaSort = useTableSort(cinemaItems, PERFORMANCE_SORT_ACCESSORS);
  const cinemaTotalPages = Math.max(
    1,
    Math.ceil(cinemaSort.sortedItems.length / PAGE_SIZE)
  );
  const currentCinemasPage = Math.min(cinemasPage, cinemaTotalPages);
  const paginatedCinemas = cinemaSort.sortedItems.slice(
    (currentCinemasPage - 1) * PAGE_SIZE,
    currentCinemasPage * PAGE_SIZE
  );

  const allMethodsSelected =
    paymentItems.length > 0 &&
    paymentItems.every((item) => selectedMethods.has(item.method));
  const allCinemasSelected =
    cinemaItems.length > 0 &&
    cinemaItems.every((item) => selectedCinemas.has(item.name));

  return (
    <div className="space-y-6">
      <div className="flex flex-wrap items-center justify-between gap-3 border border-border bg-card p-3">
        <Select
          value={range}
          onValueChange={(val) => {
            setRange((val ?? "30d") as ReportRange);
            setPaymentsPage(1);
            setMoviesPage(1);
            setCinemasPage(1);
          }}
        >
          <SelectTrigger className="!h-9 w-44 rounded-none bg-secondary/40">
            <Calendar className="mr-2 h-3.5 w-3.5 text-muted-foreground" />
            <SelectValue>{RANGE_LABELS[range]}</SelectValue>
          </SelectTrigger>
          <SelectContent className="rounded-none">
            <SelectItem value="7d">Last 7 Days</SelectItem>
            <SelectItem value="30d">Last 30 Days</SelectItem>
            <SelectItem value="90d">Last 90 Days</SelectItem>
            <SelectItem value="all">All Time</SelectItem>
          </SelectContent>
        </Select>

        <div className="flex items-center gap-2">
          <Button
            type="button"
            variant="outline"
            onClick={handleExportXls}
            disabled={!data}
            className="h-9 shrink-0 rounded-none font-semibold"
          >
            <FileSpreadsheet className="mr-2 h-4 w-4" />
            Export XLS
          </Button>

          <Button
            type="button"
            onClick={handleExportPdf}
            disabled={!data}
            className="h-9 shrink-0 rounded-none font-semibold"
          >
            <FileDown className="mr-2 h-4 w-4" />
            Export PDF
          </Button>
        </div>
      </div>

      {isLoading && (
        <div className="space-y-4">
          <div className="flex flex-row gap-3 overflow-x-auto">
            {Array.from({ length: 4 }).map((_, idx) => (
              <Skeleton
                key={idx}
                className="h-24 min-w-[190px] flex-1 rounded-none"
              />
            ))}
          </div>
          <Skeleton className="h-72 w-full rounded-none" />
        </div>
      )}

      {isError && (
        <div className="flex items-center justify-between border border-destructive/40 bg-destructive/10 p-4 text-sm text-destructive">
          <span>
            {error instanceof Error ? error.message : "Failed to load reports."}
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

      {data && (
        <>
          <div className="flex flex-row gap-3 overflow-x-auto">
            {summaryCards.map((item) => {
              const Icon = item.icon;
              return (
                <Card
                  key={item.label}
                  className="min-w-[190px] flex-1 rounded-none border-border bg-card"
                >
                  <CardContent className="flex flex-col gap-3 p-4">
                    <div className="flex items-center justify-between gap-2">
                      <span className="truncate text-xs font-medium text-muted-foreground">
                        {item.label}
                      </span>
                      <div className="flex h-7 w-7 shrink-0 items-center justify-center border border-border bg-secondary text-primary">
                        <Icon className="h-3.5 w-3.5" />
                      </div>
                    </div>
                    <span className="truncate text-xl font-bold tracking-tight tabular-nums text-foreground">
                      {item.value}
                    </span>
                  </CardContent>
                </Card>
              );
            })}
          </div>

          <Tabs defaultValue="charts" className="space-y-4">
            <TabsList className="rounded-none border border-border bg-card p-1">
              <TabsTrigger value="charts" className="rounded-none">
                Analytics Charts
              </TabsTrigger>
              <TabsTrigger value="payments" className="rounded-none">
                Payment Breakdown
              </TabsTrigger>
              <TabsTrigger value="movies" className="rounded-none">
                Top Movies
              </TabsTrigger>
              <TabsTrigger value="cinemas" className="rounded-none">
                Top Cinemas
              </TabsTrigger>
            </TabsList>

            <TabsContent value="charts">
              <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
                <Card className="rounded-none border-border bg-card">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Revenue by Payment Method
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    {paymentItems.length === 0 ? (
                      <div className="flex h-56 items-center justify-center text-xs text-muted-foreground">
                        No payment data for this range.
                      </div>
                    ) : (
                      <div className="h-56 w-full">
                        <ResponsiveContainer width="100%" height="100%">
                          <PieChart>
                            <Pie
                              data={paymentItems}
                              dataKey="amountEtb"
                              nameKey="method"
                              innerRadius={52}
                              outerRadius={82}
                              paddingAngle={2}
                            >
                              {paymentItems.map((entry, idx) => (
                                <Cell
                                  key={entry.method}
                                  fill={PIE_COLORS[idx % PIE_COLORS.length]}
                                />
                              ))}
                            </Pie>
                            <Tooltip
                              contentStyle={CHART_TOOLTIP_STYLE}
                              formatter={(val) => [
                                `${Number(val).toLocaleString("en-US")} ${CURRENCY_CODE}`,
                                "Amount",
                              ]}
                            />
                          </PieChart>
                        </ResponsiveContainer>
                      </div>
                    )}
                  </CardContent>
                </Card>

                <Card className="rounded-none border-border bg-card">
                  <CardHeader className="pb-2">
                    <CardTitle className="text-base font-semibold">
                      Top Movies Revenue ({CURRENCY_CODE})
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    {movieItems.length === 0 ? (
                      <div className="flex h-56 items-center justify-center text-xs text-muted-foreground">
                        No movie revenue data for this range.
                      </div>
                    ) : (
                      <div className="h-56 w-full">
                        <ResponsiveContainer width="100%" height="100%">
                          <BarChart
                            data={movieItems}
                            margin={{ top: 10, right: 8, left: 0, bottom: 0 }}
                          >
                            <CartesianGrid
                              stroke="var(--border)"
                              strokeDasharray="3 3"
                              vertical={false}
                            />
                            <XAxis
                              dataKey="name"
                              tickLine={false}
                              axisLine={false}
                              tick={CHART_AXIS_TICK}
                            />
                            <YAxis
                              tickLine={false}
                              axisLine={false}
                              tick={CHART_AXIS_TICK}
                              width={48}
                            />
                            <Tooltip
                              cursor={{
                                fill: "var(--secondary)",
                                opacity: 0.45,
                              }}
                              contentStyle={CHART_TOOLTIP_STYLE}
                              formatter={(val) => [
                                `${Number(val).toLocaleString("en-US")} ${CURRENCY_CODE}`,
                                "Revenue",
                              ]}
                            />
                            <Bar
                              dataKey="revenueEtb"
                              fill="var(--primary)"
                              radius={[0, 0, 0, 0]}
                            />
                          </BarChart>
                        </ResponsiveContainer>
                      </div>
                    )}
                  </CardContent>
                </Card>
              </div>
            </TabsContent>

            <TabsContent value="payments" className="space-y-4">
              <Card className="rounded-none border-border bg-card">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead className="w-10">
                        <Checkbox
                          checked={allMethodsSelected}
                          onCheckedChange={(checked) => {
                            if (checked === true) {
                              setSelectedMethods(
                                new Set(paymentItems.map((i) => i.method))
                              );
                            } else {
                              setSelectedMethods(new Set());
                            }
                          }}
                          aria-label="Select all payment methods"
                        />
                      </TableHead>
                      <SortableTableHead
                        label="Method"
                        sortKey="method"
                        activeSortKey={paymentSort.sortKey}
                        direction={paymentSort.direction}
                        onSort={paymentSort.handleSort}
                      />
                      <SortableTableHead
                        label="Transactions"
                        sortKey="count"
                        activeSortKey={paymentSort.sortKey}
                        direction={paymentSort.direction}
                        onSort={paymentSort.handleSort}
                      />
                      <SortableTableHead
                        label={`Amount (${CURRENCY_CODE})`}
                        sortKey="amountEtb"
                        activeSortKey={paymentSort.sortKey}
                        direction={paymentSort.direction}
                        onSort={paymentSort.handleSort}
                        align="right"
                      />
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {paginatedPayments.length === 0 ? (
                      <TableRow>
                        <TableCell
                          colSpan={4}
                          className="text-center text-xs text-muted-foreground"
                        >
                          No records
                        </TableCell>
                      </TableRow>
                    ) : (
                      paginatedPayments.map((item) => (
                        <TableRow key={item.method}>
                          <TableCell>
                            <Checkbox
                              checked={selectedMethods.has(item.method)}
                              onCheckedChange={(checked) =>
                                setSelectedMethods((prev) =>
                                  toggleSetItem(
                                    prev,
                                    item.method,
                                    checked === true
                                  )
                                )
                              }
                              aria-label={`Select ${item.method}`}
                            />
                          </TableCell>
                          <TableCell className="font-medium">
                            {item.method}
                          </TableCell>
                          <TableCell className="tabular-nums text-muted-foreground">
                            {item.count}
                          </TableCell>
                          <TableCell className="text-right font-semibold tabular-nums text-primary">
                            {item.amountEtb.toLocaleString("en-US")}{" "}
                            {CURRENCY_CODE}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </Card>
              <TablePagination
                currentPage={currentPaymentsPage}
                totalPages={paymentTotalPages}
                onPageChange={setPaymentsPage}
              />
            </TabsContent>

            <TabsContent value="movies" className="space-y-4">
              <Card className="rounded-none border-border bg-card">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <SortableTableHead
                        label="Movie"
                        sortKey="name"
                        activeSortKey={movieSort.sortKey}
                        direction={movieSort.direction}
                        onSort={movieSort.handleSort}
                      />
                      <SortableTableHead
                        label="Bookings"
                        sortKey="bookings"
                        activeSortKey={movieSort.sortKey}
                        direction={movieSort.direction}
                        onSort={movieSort.handleSort}
                      />
                      <SortableTableHead
                        label={`Revenue (${CURRENCY_CODE})`}
                        sortKey="revenueEtb"
                        activeSortKey={movieSort.sortKey}
                        direction={movieSort.direction}
                        onSort={movieSort.handleSort}
                        align="right"
                      />
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {paginatedMovies.length === 0 ? (
                      <TableRow>
                        <TableCell
                          colSpan={3}
                          className="text-center text-xs text-muted-foreground"
                        >
                          No records
                        </TableCell>
                      </TableRow>
                    ) : (
                      paginatedMovies.map((item) => (
                        <TableRow key={item.name}>
                          <TableCell className="font-medium">
                            {item.name}
                          </TableCell>
                          <TableCell className="tabular-nums text-muted-foreground">
                            {item.bookings}
                          </TableCell>
                          <TableCell className="text-right font-semibold tabular-nums text-primary">
                            {item.revenueEtb.toLocaleString("en-US")}{" "}
                            {CURRENCY_CODE}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </Card>
              <TablePagination
                currentPage={currentMoviesPage}
                totalPages={movieTotalPages}
                onPageChange={setMoviesPage}
              />
            </TabsContent>

            <TabsContent value="cinemas" className="space-y-4">
              <Card className="rounded-none border-border bg-card">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead className="w-10">
                        <Checkbox
                          checked={allCinemasSelected}
                          onCheckedChange={(checked) => {
                            if (checked === true) {
                              setSelectedCinemas(
                                new Set(cinemaItems.map((i) => i.name))
                              );
                            } else {
                              setSelectedCinemas(new Set());
                            }
                          }}
                          aria-label="Select all cinemas"
                        />
                      </TableHead>
                      <SortableTableHead
                        label="Cinema"
                        sortKey="name"
                        activeSortKey={cinemaSort.sortKey}
                        direction={cinemaSort.direction}
                        onSort={cinemaSort.handleSort}
                      />
                      <SortableTableHead
                        label="Bookings"
                        sortKey="bookings"
                        activeSortKey={cinemaSort.sortKey}
                        direction={cinemaSort.direction}
                        onSort={cinemaSort.handleSort}
                      />
                      <SortableTableHead
                        label={`Revenue (${CURRENCY_CODE})`}
                        sortKey="revenueEtb"
                        activeSortKey={cinemaSort.sortKey}
                        direction={cinemaSort.direction}
                        onSort={cinemaSort.handleSort}
                        align="right"
                      />
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {paginatedCinemas.length === 0 ? (
                      <TableRow>
                        <TableCell
                          colSpan={4}
                          className="text-center text-xs text-muted-foreground"
                        >
                          No records
                        </TableCell>
                      </TableRow>
                    ) : (
                      paginatedCinemas.map((item) => (
                        <TableRow key={item.name}>
                          <TableCell>
                            <Checkbox
                              checked={selectedCinemas.has(item.name)}
                              onCheckedChange={(checked) =>
                                setSelectedCinemas((prev) =>
                                  toggleSetItem(
                                    prev,
                                    item.name,
                                    checked === true
                                  )
                                )
                              }
                              aria-label={`Select ${item.name}`}
                            />
                          </TableCell>
                          <TableCell className="font-medium">
                            {item.name}
                          </TableCell>
                          <TableCell className="tabular-nums text-muted-foreground">
                            {item.bookings}
                          </TableCell>
                          <TableCell className="text-right font-semibold tabular-nums text-primary">
                            {item.revenueEtb.toLocaleString("en-US")}{" "}
                            {CURRENCY_CODE}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </Card>
              <TablePagination
                currentPage={currentCinemasPage}
                totalPages={cinemaTotalPages}
                onPageChange={setCinemasPage}
              />
            </TabsContent>
          </Tabs>
        </>
      )}
    </div>
  );
}
