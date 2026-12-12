"use client";

import { cn } from "@/lib/utils";

interface HighlightTextProps {
  text: string;
  query?: string;
  className?: string;
  highlightClassName?: string;
}

function escapeRegExp(value: string): string {
  return value.replace(/[.*+?^${}()|[\]\\]/g, "\\$&");
}

export function HighlightText({
  text,
  query,
  className,
  highlightClassName,
}: HighlightTextProps) {
  const trimmed = query?.trim();
  if (!trimmed) {
    return <span className={className}>{text}</span>;
  }

  const regex = new RegExp(`(${escapeRegExp(trimmed)})`, "gi");
  const parts = text.split(regex);

  return (
    <span className={className}>
      {parts.map((part, index) => {
        const isMatch = part.toLowerCase() === trimmed.toLowerCase();
        if (!isMatch) {
          return <span key={index}>{part}</span>;
        }
        return (
          <mark
            key={index}
            className={cn(
              "bg-primary/20 px-0.5 font-semibold text-[crimson] transition-colors duration-150 dark:bg-primary/25 dark:text-[#ff4d6a]",
              highlightClassName
            )}
          >
            {part}
          </mark>
        );
      })}
    </span>
  );
}
