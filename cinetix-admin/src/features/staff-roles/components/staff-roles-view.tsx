"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Pencil, Search, Shield, UserMinus, UserPlus } from "lucide-react";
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
import { useTableSort } from "@/shared/hooks";
import { getStaffMembers, updateStaffMember } from "../services";
import type { StaffMember, StaffRole } from "../types";
import { AssignRoleDialog } from "./assign-role-dialog";
import { StaffFormDialog } from "./staff-form-dialog";

const STAFF_ROLES: StaffRole[] = ["ADMIN", "MANAGER", "CASHIER", "SCANNER"];
const PAGE_SIZE = 6;

const STAFF_SORT_ACCESSORS = {
  fullName: (s: StaffMember) => s.fullName,
  phoneOrEmail: (s: StaffMember) => s.phoneOrEmail,
  role: (s: StaffMember) => s.role,
  createdAt: (s: StaffMember) => s.createdAt ?? "",
};

export function StaffRolesView() {
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [role, setRole] = useState("ALL");
  const [page, setPage] = useState(1);
  const [assignOpen, setAssignOpen] = useState(false);
  const [editingStaff, setEditingStaff] = useState<StaffMember | null>(null);
  const [revokingStaff, setRevokingStaff] = useState<StaffMember | null>(null);

  const { data: staff, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["staff-roles", { search, role }],
    queryFn: () => getStaffMembers({ search, role }),
  });

  const reassignMutation = useMutation({
    mutationFn: ({
      member,
      nextRole,
    }: {
      member: StaffMember;
      nextRole: StaffRole | "CUSTOMER";
    }) =>
      updateStaffMember(member.id, {
        fullName: member.fullName,
        phoneOrEmail: member.phoneOrEmail || "staff@cinetix.et",
        role: nextRole,
      }),
    onSuccess: (_data, variables) => {
      queryClient.invalidateQueries({ queryKey: ["staff-roles"] });
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      toast.success(
        variables.nextRole === "CUSTOMER"
          ? "Staff role revoked"
          : `Role reassigned to ${variables.nextRole}`
      );
      setRevokingStaff(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to update role"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    staff ?? [],
    STAFF_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedStaff = sortedItems.slice(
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
            placeholder="Search staff name, email, phone..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={role}
          onValueChange={(val) => {
            setRole(val);
            setPage(1);
          }}
          options={STAFF_ROLES.map((item) => ({ value: item, label: item }))}
          placeholder="Role"
          searchPlaceholder="Search role..."
          className="w-40"
        />

        <Button
          type="button"
          onClick={() => setAssignOpen(true)}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <UserPlus className="mr-2 h-4 w-4" />
          Assign Role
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
            {error instanceof Error ? error.message : "Failed to load staff."}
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

      {staff && staff.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Shield className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No staff found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Assign a role to an existing user account to add staff.
          </p>
          <Button
            type="button"
            onClick={() => setAssignOpen(true)}
            className="mt-4 h-9 rounded-none font-semibold"
          >
            <UserPlus className="mr-2 h-4 w-4" />
            Assign Role
          </Button>
        </Card>
      )}

      {staff && staff.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <SortableTableHead
                    label="Staff Member"
                    sortKey="fullName"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Email / Phone"
                    sortKey="phoneOrEmail"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Reassign Role"
                    sortKey="role"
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
                {paginatedStaff.map((member) => (
                  <TableRow key={member.id}>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText text={member.fullName} query={search} />
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={member.phoneOrEmail || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell>
                      <Select
                        value={member.role}
                        onValueChange={(nextVal) => {
                          if (nextVal && nextVal !== member.role) {
                            reassignMutation.mutate({
                              member,
                              nextRole: nextVal as StaffRole,
                            });
                          }
                        }}
                      >
                        <SelectTrigger className="!h-8 w-36 rounded-none bg-secondary/40 text-xs font-semibold">
                          <SelectValue>{member.role}</SelectValue>
                        </SelectTrigger>
                        <SelectContent className="rounded-none">
                          {STAFF_ROLES.map((item) => (
                            <SelectItem key={item} value={item}>
                              {item}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {member.createdAt
                        ? new Date(member.createdAt).toLocaleDateString()
                        : "—"}
                    </TableCell>
                    <TableCell className="text-right">
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setEditingStaff(member)}
                          aria-label={`Edit ${member.fullName}`}
                        >
                          <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setRevokingStaff(member)}
                          aria-label={`Revoke role for ${member.fullName}`}
                        >
                          <UserMinus className="h-4 w-4 text-muted-foreground hover:text-destructive" />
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

      <AssignRoleDialog open={assignOpen} onOpenChange={setAssignOpen} />

      {editingStaff && (
        <StaffFormDialog
          key={editingStaff.id}
          open={Boolean(editingStaff)}
          onOpenChange={(open) => {
            if (!open) {
              setEditingStaff(null);
            }
          }}
          staff={editingStaff}
        />
      )}

      <AlertDialog
        open={Boolean(revokingStaff)}
        onOpenChange={(open) => {
          if (!open) {
            setRevokingStaff(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Revoke staff role?</AlertDialogTitle>
            <AlertDialogDescription>
              This will reassign &ldquo;{revokingStaff?.fullName}&rdquo; back to
              the CUSTOMER role.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (revokingStaff) {
                  reassignMutation.mutate({
                    member: revokingStaff,
                    nextRole: "CUSTOMER",
                  });
                }
              }}
              className="rounded-none bg-destructive text-white hover:bg-destructive/90"
            >
              {reassignMutation.isPending ? "Revoking..." : "Revoke Role"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
