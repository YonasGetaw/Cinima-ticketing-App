"use client";

import Image from "next/image";
import { Film, Star, User } from "lucide-react";
import { Badge } from "@/components/ui/badge";
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import type { Movie } from "../types";

interface MovieDetailDialogProps {
  movie: Movie | null;
  onOpenChange: (open: boolean) => void;
}

export function MovieDetailDialog({
  movie,
  onOpenChange,
}: MovieDetailDialogProps) {
  if (!movie) {
    return null;
  }

  const hours = Math.floor(movie.durationMinutes / 60);
  const mins = movie.durationMinutes % 60;

  return (
    <Dialog open={Boolean(movie)} onOpenChange={onOpenChange}>
      <DialogContent className="rounded-none sm:max-w-lg">
        <DialogHeader>
          <DialogTitle>{movie.title}</DialogTitle>
        </DialogHeader>

        <div className="space-y-4">
          <div className="flex flex-col gap-4 sm:flex-row">
            <div className="flex h-40 w-28 shrink-0 items-center justify-center border border-border bg-secondary text-muted-foreground">
              {movie.posterUrl ? (
                <Image
                  src={movie.posterUrl}
                  alt={movie.title}
                  width={112}
                  height={160}
                  className="h-full w-full object-cover"
                />
              ) : (
                <Film className="h-6 w-6" />
              )}
            </div>

            <div className="flex-1 space-y-2 text-sm">
              {movie.titleAmharic && (
                <p className="text-muted-foreground">{movie.titleAmharic}</p>
              )}
              <div className="flex flex-wrap items-center gap-2">
                <Badge variant="secondary" className="rounded-none">
                  {movie.category}
                </Badge>
                <Badge
                  variant="outline"
                  className="rounded-none border-primary/40 text-primary"
                >
                  {movie.isFeatured ? "Featured" : "Standard"}
                </Badge>
                <span className="inline-flex items-center gap-1 text-xs font-semibold">
                  <Star className="h-3.5 w-3.5 fill-primary text-primary" />
                  {movie.rating.toFixed(1)}
                </span>
              </div>
              <p className="text-xs text-muted-foreground">
                {movie.genre} · {hours}h {mins}m · {movie.language} ·{" "}
                {movie.releaseYear}
              </p>
              {movie.director && (
                <p className="text-xs">
                  <span className="text-muted-foreground">Director: </span>
                  <span className="font-medium">{movie.director}</span>
                </p>
              )}
              {movie.production && (
                <p className="text-xs">
                  <span className="text-muted-foreground">Production: </span>
                  <span className="font-medium">{movie.production}</span>
                </p>
              )}
              {movie.subtitle && (
                <p className="text-xs">
                  <span className="text-muted-foreground">Subtitle: </span>
                  <span className="font-medium">{movie.subtitle}</span>
                </p>
              )}
              {movie.synopsis && (
                <p className="pt-1 text-xs leading-relaxed text-muted-foreground">
                  {movie.synopsis}
                </p>
              )}
            </div>
          </div>

          {movie.casts.length > 0 && (
            <div className="space-y-2 border-t border-border pt-3">
              <p className="text-xs font-semibold text-foreground">Cast</p>
              <div className="flex flex-wrap gap-3">
                {movie.casts.map((cast, idx) => (
                  <div
                    key={`${cast.name}-${idx}`}
                    className="flex items-center gap-2 border border-border bg-secondary/40 px-2.5 py-1.5 text-xs"
                  >
                    <div className="flex h-6 w-6 shrink-0 items-center justify-center border border-border bg-secondary text-muted-foreground">
                      {cast.imageUrl ? (
                        <Image
                          src={cast.imageUrl}
                          alt={cast.name}
                          width={24}
                          height={24}
                          className="h-full w-full object-cover"
                        />
                      ) : (
                        <User className="h-3.5 w-3.5" />
                      )}
                    </div>
                    <span className="font-medium">{cast.name}</span>
                  </div>
                ))}
              </div>
            </div>
          )}
        </div>
      </DialogContent>
    </Dialog>
  );
}
