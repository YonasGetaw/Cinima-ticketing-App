"use client";

import { useState } from "react";
import { useQuery } from "@tanstack/react-query";
import { Award, Pencil, Search, Users } from "lucide-react";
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
  SortableTableHead,
  TablePagination,
} from "@/shared/components";
import { CURRENCY_CODE } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { getCustomers } from "../services";
import type { Customer } from "../types";
import { CustomerFormDialog } from "./customer-form-dialog";

const PAGE_SIZE = 6;

const CUSTOMER_SORT_ACCESSORS = {
  fullName: (c: Customer) => c.fullName,
  phoneOrEmail: (c: Customer) => c.phoneOrEmail,
  rewardPoints: (c: Customer) => c.rewardPoints,
  totalBookings: (c: Customer) => c.totalBookings,
  totalSpentEtb: (c: Customer) => c.totalSpentEtb,
  createdAt: (c: Customer) => c.createdAt ?? "",
};

export function CustomersView() {
  const [search, setSearch] = useState("");
  const [page, setPage] = useState(1);
  const [editingCustomer, setEditingCustomer] = useState<Customer | null>(null);

  const { data: customers, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["customers", { search }],
    queryFn: () => getCustomers({ search }),
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    customers ?? [],
    CUSTOMER_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedCustomers = sortedItems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-3 border border-border bg-card p-3">
        <div className="relative min-w-[220px] flex-1 sm:max-w-md">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            type="search"
            placeholder="Search customer name, phone, email..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>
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
              : "Failed to load customers."}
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

      {customers && customers.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Users className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No customers found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Registered mobile app customers will appear here.
          </p>
        </Card>
      )}

      {customers && customers.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Customer"
                    sortKey="fullName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Phone / Email"
                    sortKey="phoneOrEmail"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Reward Points"
                    sortKey="rewardPoints"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Bookings"
                    sortKey="totalBookings"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label={`Total Spent (${CURRENCY_CODE})`}
                    sortKey="totalSpentEtb"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Joined"
                    sortKey="createdAt"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedCustomers.map((customer) => (
                  <TableRow key={customer.id}>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText text={customer.fullName} query={search} />
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={customer.phoneOrEmail || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className="rounded-none border-primary/40 bg-primary/15 text-primary"
                      >
                        <Award className="mr-1 h-3 w-3" />
                        {customer.rewardPoints.toLocaleString("en-US")}
                      </Badge>
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {customer.totalBookings}
                    </TableCell>
                    <TableCell className="font-semibold tabular-nums text-foreground">
                      {customer.totalSpentEtb.toLocaleString("en-US")}{" "}
                      {CURRENCY_CODE}
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {customer.createdAt
                        ? new Date(customer.createdAt).toLocaleDateString()
                        : "—"}
                    </TableCell>
                    <TableCell className="text-right">
                      <Button
                        type="button"
                        variant="ghost"
                        size="icon-sm"
                        onClick={() => setEditingCustomer(customer)}
                        aria-label={`Edit ${customer.fullName}`}
                      >
                        <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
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

      {editingCustomer && (
        <CustomerFormDialog
          key={editingCustomer.id}
          open={Boolean(editingCustomer)}
          onOpenChange={(open) => {
            if (!open) {
              setEditingCustomer(null);
            }
          }}
          customer={editingCustomer}
        />
      )}
    </div>
  );
}
