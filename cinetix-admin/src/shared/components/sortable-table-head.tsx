"use client";

import { ChevronDown, ChevronUp } from "lucide-react";
import { TableHead } from "@/components/ui/table";
import { cn } from "@/lib/utils";

export type SortDirection = "asc" | "desc" | null;

interface SortableTableHeadProps {
  label: string;
  sortKey: string;
  activeSortKey: string | null;
  direction: SortDirection;
  onSort: (key: string) => void;
  className?: string;
  align?: "left" | "right";
}

export function SortableTableHead({
  label,
  sortKey,
  activeSortKey,
  direction,
  onSort,
  className,
  align = "left",
}: SortableTableHeadProps) {
  const isActive = activeSortKey === sortKey;

  return (
    <TableHead className={className}>
      <button
        type="button"
        onClick={() => onSort(sortKey)}
        className={cn(
          "inline-flex w-full items-center gap-2 font-medium text-muted-foreground transition-colors hover:text-foreground focus:outline-none",
          align === "right" ? "justify-end" : "justify-between"
        )}
      >
        <span>{label}</span>
        <span className="flex flex-col items-center gap-0.5 leading-none">
          <ChevronUp
            className={cn(
              "h-3 w-3",
              isActive && direction === "asc"
                ? "text-primary"
                : "text-muted-foreground/45"
            )}
          />
          <ChevronDown
            className={cn(
              "h-3 w-3",
              isActive && direction === "desc"
                ? "text-primary"
                : "text-muted-foreground/45"
            )}
          />
        </span>
      </button>
    </TableHead>
  );
}
