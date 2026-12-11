"use client";

import { useState } from "react";
import { useMutation, useQueryClient } from "@tanstack/react-query";
import { Plus, Trash2 } from "lucide-react";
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
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from "@/components/ui/select";
import { Switch } from "@/components/ui/switch";
import { Textarea } from "@/components/ui/textarea";
import { MOVIE_CATEGORIES } from "@/shared/constants";
import { movieSchema, type MovieInput } from "../schemas";
import { createMovie, updateMovie } from "../services";
import type { Movie } from "../types";

interface MovieFormDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  movie: Movie | null;
}

function toInitialState(movie: Movie | null): MovieInput {
  return {
    title: movie?.title ?? "",
    titleAmharic: movie?.titleAmharic ?? "",
    subtitle: movie?.subtitle ?? "",
    production: movie?.production ?? "",
    casts: (movie?.casts ?? []).map((c) => ({
      name: c.name,
      imageUrl: c.imageUrl ?? "",
    })),
    genre: movie?.genre ?? "",
    category: movie?.category ?? MOVIE_CATEGORIES[0],
    rating: movie?.rating ?? 4.5,
    durationMinutes: movie?.durationMinutes ?? 120,
    releaseYear: movie?.releaseYear ?? 2025,
    language: movie?.language ?? "Amharic",
    synopsis: movie?.synopsis ?? "",
    director: movie?.director ?? "",
    posterUrl: movie?.posterUrl ?? "",
    backdropUrl: movie?.backdropUrl ?? "",
    trailerUrl: movie?.trailerUrl ?? "",
    isFeatured: movie?.isFeatured ?? false,
    isNowShowing: movie?.isNowShowing ?? false,
    isComingSoon: movie?.isComingSoon ?? false,
  };
}

export function MovieFormDialog({
  open,
  onOpenChange,
  movie,
}: MovieFormDialogProps) {
  const queryClient = useQueryClient();
  const isEditing = Boolean(movie);
  const [form, setForm] = useState<MovieInput>(() => toInitialState(movie));
  const [errors, setErrors] = useState<Record<string, string>>({});

  const { mutate, isPending } = useMutation({
    mutationFn: (input: MovieInput) =>
      movie ? updateMovie(movie.id, input) : createMovie(input),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["movies"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success(isEditing ? "Movie updated" : "Movie added");
      onOpenChange(false);
    },
    onError: (err) => {
      toast.error(err instanceof Error ? err.message : "Failed to save movie");
    },
  });

  const addCastMember = () => {
    setForm((prev) => ({
      ...prev,
      casts: [...(prev.casts ?? []), { name: "", imageUrl: "" }],
    }));
  };

  const updateCastMember = (
    index: number,
    field: "name" | "imageUrl",
    value: string
  ) => {
    setForm((prev) => ({
      ...prev,
      casts: (prev.casts ?? []).map((item, idx) =>
        idx === index ? { ...item, [field]: value } : item
      ),
    }));
  };

  const removeCastMember = (index: number) => {
    setForm((prev) => ({
      ...prev,
      casts: (prev.casts ?? []).filter((_, idx) => idx !== index),
    }));
  };

  const handleSubmit = (event: React.FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    const cleanedCasts = (form.casts ?? []).filter((c) => c.name.trim());
    const parsed = movieSchema.safeParse({ ...form, casts: cleanedCasts });

    if (!parsed.success) {
      const nextErrors: Record<string, string> = {};
      for (const [key, messages] of Object.entries(
        parsed.error.flatten().fieldErrors
      )) {
        if (messages?.[0]) {
          nextErrors[key] = messages[0];
        }
      }
      setErrors(nextErrors);
      return;
    }

    setErrors({});
    mutate(parsed.data);
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[90vh] overflow-y-auto rounded-none sm:max-w-2xl">
        <DialogHeader>
          <DialogTitle>{isEditing ? "Edit Movie" : "Add Movie"}</DialogTitle>
          <DialogDescription>
            {isEditing
              ? "Update movie details in the CineTix catalog."
              : "Add a new movie to the CineTix catalog."}
          </DialogDescription>
        </DialogHeader>

        <form onSubmit={handleSubmit} className="space-y-4" noValidate>
          <div className="grid grid-cols-1 gap-4 sm:grid-cols-2">
            <div className="space-y-1.5">
              <Label htmlFor="title">Title</Label>
              <Input
                id="title"
                value={form.title}
                onChange={(e) => setForm({ ...form, title: e.target.value })}
                placeholder="e.g. Lamb"
              />
              {errors.title && (
                <p className="text-xs text-destructive">{errors.title}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="titleAmharic">Title (Amharic)</Label>
              <Input
                id="titleAmharic"
                value={form.titleAmharic}
                onChange={(e) =>
                  setForm({ ...form, titleAmharic: e.target.value })
                }
                placeholder="አማርኛ ርዕስ"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="subtitle">Subtitle</Label>
              <Input
                id="subtitle"
                value={form.subtitle}
                onChange={(e) =>
                  setForm({ ...form, subtitle: e.target.value })
                }
                placeholder="e.g. English & Amharic Subtitles"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="production">Production</Label>
              <Input
                id="production"
                value={form.production}
                onChange={(e) =>
                  setForm({ ...form, production: e.target.value })
                }
                placeholder="e.g. Addis Film Studios"
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="category">Category</Label>
              <Select
                value={form.category}
                onValueChange={(value) =>
                  setForm({ ...form, category: value ?? MOVIE_CATEGORIES[0] })
                }
              >
                <SelectTrigger id="category" className="w-full rounded-none">
                  <SelectValue>{form.category}</SelectValue>
                </SelectTrigger>
                <SelectContent className="rounded-none">
                  {MOVIE_CATEGORIES.map((category) => (
                    <SelectItem key={category} value={category}>
                      {category}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="genre">Genre</Label>
              <Input
                id="genre"
                value={form.genre}
                onChange={(e) => setForm({ ...form, genre: e.target.value })}
                placeholder="Drama, Adventure"
              />
              {errors.genre && (
                <p className="text-xs text-destructive">{errors.genre}</p>
              )}
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="language">Language</Label>
              <Input
                id="language"
                value={form.language}
                onChange={(e) => setForm({ ...form, language: e.target.value })}
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="director">Director</Label>
              <Input
                id="director"
                value={form.director}
                onChange={(e) => setForm({ ...form, director: e.target.value })}
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="durationMinutes">Duration (Minutes)</Label>
              <Input
                id="durationMinutes"
                type="number"
                value={form.durationMinutes}
                onChange={(e) =>
                  setForm({ ...form, durationMinutes: Number(e.target.value) })
                }
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="releaseYear">Release Year</Label>
              <Input
                id="releaseYear"
                type="number"
                value={form.releaseYear}
                onChange={(e) =>
                  setForm({ ...form, releaseYear: Number(e.target.value) })
                }
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="rating">Rating (0 - 10)</Label>
              <Input
                id="rating"
                type="number"
                step="0.1"
                value={form.rating}
                onChange={(e) =>
                  setForm({ ...form, rating: Number(e.target.value) })
                }
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="posterUrl">Poster URL</Label>
              <Input
                id="posterUrl"
                value={form.posterUrl}
                onChange={(e) =>
                  setForm({ ...form, posterUrl: e.target.value })
                }
                placeholder="https://..."
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="backdropUrl">Backdrop URL</Label>
              <Input
                id="backdropUrl"
                value={form.backdropUrl}
                onChange={(e) =>
                  setForm({ ...form, backdropUrl: e.target.value })
                }
                placeholder="https://..."
              />
            </div>

            <div className="space-y-1.5">
              <Label htmlFor="trailerUrl">Trailer URL</Label>
              <Input
                id="trailerUrl"
                value={form.trailerUrl}
                onChange={(e) =>
                  setForm({ ...form, trailerUrl: e.target.value })
                }
                placeholder="https://..."
              />
            </div>
          </div>

          <div className="space-y-2 border border-border bg-secondary/20 p-3">
            <div className="flex items-center justify-between">
              <Label>Casts</Label>
              <Button
                type="button"
                variant="outline"
                size="sm"
                onClick={addCastMember}
                className="h-8 rounded-none"
              >
                <Plus className="mr-1.5 h-3.5 w-3.5" />
                Add Cast
              </Button>
            </div>

            {(form.casts ?? []).length === 0 ? (
              <p className="text-xs text-muted-foreground">
                No cast members added yet.
              </p>
            ) : (
              <div className="space-y-2">
                {(form.casts ?? []).map((cast, index) => (
                  <div
                    key={index}
                    className="grid grid-cols-1 items-center gap-2 sm:grid-cols-[1fr_1fr_auto]"
                  >
                    <Input
                      value={cast.name}
                      onChange={(e) =>
                        updateCastMember(index, "name", e.target.value)
                      }
                      placeholder="Actor name"
                    />
                    <Input
                      value={cast.imageUrl ?? ""}
                      onChange={(e) =>
                        updateCastMember(index, "imageUrl", e.target.value)
                      }
                      placeholder="Image URL (https://...)"
                    />
                    <Button
                      type="button"
                      variant="ghost"
                      size="icon-sm"
                      onClick={() => removeCastMember(index)}
                      aria-label="Remove cast member"
                    >
                      <Trash2 className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                    </Button>
                  </div>
                ))}
              </div>
            )}
          </div>

          <div className="space-y-1.5">
            <Label htmlFor="synopsis">Synopsis</Label>
            <Textarea
              id="synopsis"
              rows={3}
              value={form.synopsis}
              onChange={(e) => setForm({ ...form, synopsis: e.target.value })}
            />
          </div>

          <div className="grid grid-cols-1 gap-3 sm:grid-cols-3">
            <div className="flex items-center justify-between border border-border bg-secondary/40 px-3 py-2.5">
              <Label htmlFor="isFeatured" className="cursor-pointer">
                Featured
              </Label>
              <Switch
                id="isFeatured"
                checked={form.isFeatured}
                onCheckedChange={(checked) =>
                  setForm({ ...form, isFeatured: checked })
                }
              />
            </div>

            <div className="flex items-center justify-between border border-border bg-secondary/40 px-3 py-2.5">
              <Label htmlFor="isNowShowing" className="cursor-pointer">
                Now Showing
              </Label>
              <Switch
                id="isNowShowing"
                checked={form.isNowShowing}
                onCheckedChange={(checked) =>
                  setForm({
                    ...form,
                    isNowShowing: checked,
                    isComingSoon: checked ? false : form.isComingSoon,
                    category:
                      checked && form.category === "Coming Soon"
                        ? "Ethiopian Movies"
                        : form.category,
                  })
                }
              />
            </div>

            <div className="flex items-center justify-between border border-border bg-secondary/40 px-3 py-2.5">
              <Label htmlFor="isComingSoon" className="cursor-pointer">
                Coming Soon
              </Label>
              <Switch
                id="isComingSoon"
                checked={form.isComingSoon}
                onCheckedChange={(checked) =>
                  setForm({
                    ...form,
                    isComingSoon: checked,
                    isNowShowing: checked ? false : form.isNowShowing,
                    category: checked ? "Coming Soon" : form.category,
                  })
                }
              />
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
            <Button type="submit" disabled={isPending}>
              {isPending
                ? "Saving..."
                : isEditing
                  ? "Save Changes"
                  : "Create Movie"}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
