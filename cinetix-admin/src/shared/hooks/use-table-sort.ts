"use client";

import { useMemo, useState } from "react";
import type { SortDirection } from "@/shared/components";

export function useTableSort<T>(
  items: T[],
  accessors: Record<string, (item: T) => string | number>
) {
  const [sortKey, setSortKey] = useState<string | null>(null);
  const [direction, setDirection] = useState<SortDirection>(null);

  const handleSort = (key: string) => {
    if (sortKey !== key) {
      setSortKey(key);
      setDirection("asc");
      return;
    }
    if (direction === "asc") {
      setDirection("desc");
      return;
    }
    setSortKey(null);
    setDirection(null);
  };

  const sortedItems = useMemo(() => {
    if (!sortKey || !direction) {
      return items;
    }
    const getter = accessors[sortKey];
    if (!getter) {
      return items;
    }

    return [...items].sort((a, b) => {
      const aVal = getter(a);
      const bVal = getter(b);

      if (typeof aVal === "number" && typeof bVal === "number") {
        return direction === "asc" ? aVal - bVal : bVal - aVal;
      }

      const cmp = String(aVal).localeCompare(String(bVal), undefined, {
        numeric: true,
        sensitivity: "base",
      });
      return direction === "asc" ? cmp : -cmp;
    });
  }, [items, sortKey, direction, accessors]);

  return { sortKey, direction, handleSort, sortedItems };
}
