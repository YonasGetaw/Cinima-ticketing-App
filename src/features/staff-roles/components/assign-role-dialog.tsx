"use client";

import { useState } from "react";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { UserPlus } from "lucide-react";
import { toast } from "sonner";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { getCustomers } from "@/features/customers/services";
import { updateStaffMember } from "../services";
import type { StaffRole } from "../types";

const ASSIGNABLE_ROLES: StaffRole[] = [
  "ADMIN",
  "MANAGER",
  "CASHIER",
  "SCANNER",
];

interface AssignRoleDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
}

export function AssignRoleDialog({
  open,
  onOpenChange,
}: AssignRoleDialogProps) {
  const queryClient = useQueryClient();
  const [selectedUserId, setSelectedUserId] = useState("");
  const [role, setRole] = useState<StaffRole>("CASHIER");

  const { data: candidates = [], isLoading } = useQuery({
    queryKey: ["customers", "candidates"],
    queryFn: () => getCustomers(),
    enabled: open,
  });

  const activeUserId = selectedUserId || candidates[0]?.id || "";
  const selectedUser = candidates.find((c) => c.id === activeUserId);

  const { mutate, isPending } = useMutation({
    mutationFn: () => {
      if (!selectedUser) {
        throw new Error("Please select a user");
      }
      return updateStaffMember(selectedUser.id, {
        fullName: selectedUser.fullName,
        phoneOrEmail: selectedUser.phoneOrEmail || "staff@cinetix.et",
        role,
      });
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["staff-roles"] });
      queryClient.invalidateQueries({ queryKey: ["customers"] });
      toast.success("Role assigned");
      setSelectedUserId("");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to assign role"
      );
    },
  });

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <UserPlus className="h-4 w-4 text-primary" />
            <span>Assign Staff Role</span>
          </DialogTitle>
          <DialogDescription>
            Promote an existing user account to a staff or admin role.
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4">
          <div className="space-y-1.5">
            <Label htmlFor="assignUser">User Account</Label>
            <Select
              value={activeUserId}
              onValueChange={(val) => setSelectedUserId(val ?? "")}
              disabled={isLoading || candidates.length === 0}
            >
              <SelectTrigger id="assignUser" className="w-full rounded-none">
                <SelectValue>
                  {isLoading
                    ? "Loading users..."
                    : selectedUser
                      ? `${selectedUser.fullName} (${selectedUser.phoneOrEmail})`
                      : "No available users"}
                </SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {candidates.map((user) => (
                  <SelectItem key={user.id} value={user.id}>
                    {user.fullName} ({user.phoneOrEmail})
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="assignRole">Assign Role</Label>
            <Select
              value={role}
              onValueChange={(val) => setRole((val ?? "CASHIER") as StaffRole)}
            >
              <SelectTrigger id="assignRole" className="w-full rounded-none">
                <SelectValue>{role}</SelectValue>
              </SelectTrigger>
              <SelectContent className="rounded-none">
                {ASSIGNABLE_ROLES.map((item) => (
                  <SelectItem key={item} value={item}>
                    {item}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </div>

        <DialogFooter>
          <Button
            type="button"
            variant="outline"
            onClick={() => onOpenChange(false)}
          >
            Cancel
          </Button>
          <Button
            type="button"
            disabled={isPending || !selectedUser}
            onClick={() => mutate()}
          >
            {isPending ? "Assigning..." : "Assign Role"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
