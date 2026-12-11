"use client";

import { useState } from "react";
import Image from "next/image";
import { useRouter } from "next/navigation";
import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import { Clock, Eye, Film, Pencil, Plus, Search, Trash2 } from "lucide-react";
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
import { Tabs, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { cn } from "@/lib/utils";
import {
  HighlightText,
  SearchableSelect,
  SortableTableHead,
} from "@/shared/components";
import { MOVIE_CATEGORIES } from "@/shared/constants";
import { useTableSort } from "@/shared/hooks";
import { deleteMovie, getMovies } from "../services";
import type { Movie } from "../types";
import { MovieDetailDialog } from "./movie-detail-dialog";
import { MovieFormDialog } from "./movie-form-dialog";

const LANGUAGES = ["Amharic", "English", "Hindi"] as const;
const STATUS_FILTERS = [
  { value: "NOW_SHOWING", label: "Now Showing" },
  { value: "COMING_SOON", label: "Coming Soon" },
  { value: "FEATURED", label: "Featured" },
  { value: "STANDARD", label: "Standard" },
] as const;
const PAGE_SIZE = 6;

const MOVIE_SORT_ACCESSORS = {
  title: (m: Movie) => m.title,
  titleAmharic: (m: Movie) => m.titleAmharic ?? "",
  genre: (m: Movie) => m.genre,
  durationMinutes: (m: Movie) => m.durationMinutes,
  language: (m: Movie) => m.language,
  releaseYear: (m: Movie) => m.releaseYear,
};

function formatDuration(minutes: number): string {
  const h = Math.floor(minutes / 60);
  const m = minutes % 60;
  return `${h}h ${m.toString().padStart(2, "0")}m`;
}

export function MoviesView() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const [search, setSearch] = useState("");
  const [category, setCategory] = useState("ALL");
  const [language, setLanguage] = useState("ALL");
  const [status, setStatus] = useState("ALL");
  const [page, setPage] = useState(1);
  const [dialogOpen, setDialogOpen] = useState(false);
  const [viewingMovie, setViewingMovie] = useState<Movie | null>(null);
  const [editingMovie, setEditingMovie] = useState<Movie | null>(null);
  const [deletingMovie, setDeletingMovie] = useState<Movie | null>(null);

  const { data: movies, isLoading, isError, error, refetch } = useQuery({
    queryKey: ["movies", { search, category, language, status }],
    queryFn: () => getMovies({ search, category, language, status }),
  });

  const deleteMutation = useMutation({
    mutationFn: (id: string) => deleteMovie(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ["movies"] });
      queryClient.invalidateQueries({ queryKey: ["dashboard"] });
      toast.success("Movie deleted");
      setDeletingMovie(null);
    },
    onError: (err) => {
      toast.error(
        err instanceof Error ? err.message : "Failed to delete movie"
      );
    },
  });

  const { sortKey, direction, handleSort, sortedItems } = useTableSort(
    movies ?? [],
    MOVIE_SORT_ACCESSORS
  );

  const totalCount = sortedItems.length;
  const totalPages = Math.max(1, Math.ceil(totalCount / PAGE_SIZE));
  const currentPage = Math.min(page, totalPages);
  const paginatedMovies = sortedItems.slice(
    (currentPage - 1) * PAGE_SIZE,
    currentPage * PAGE_SIZE
  );

  const openCreate = () => {
    setEditingMovie(null);
    setDialogOpen(true);
  };

  const openEdit = (movie: Movie) => {
    setEditingMovie(movie);
    setDialogOpen(true);
  };

  return (
    <div className="space-y-4">
      <Tabs
        value={status}
        onValueChange={(val) => {
          setStatus(val ?? "ALL");
          setPage(1);
        }}
      >
        <TabsList className="rounded-none border border-border bg-card p-1">
          <TabsTrigger value="ALL" className="rounded-none">
            All Movies
          </TabsTrigger>
          {STATUS_FILTERS.map((item) => (
            <TabsTrigger
              key={item.value}
              value={item.value}
              className="rounded-none"
            >
              {item.label}
            </TabsTrigger>
          ))}
        </TabsList>
      </Tabs>

      <div className="flex flex-wrap items-center gap-3 border border-border bg-card p-3">
        <div className="relative min-w-[200px] flex-1">
          <Search className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            type="search"
            placeholder="Search movie title..."
            value={search}
            onChange={(e) => {
              setSearch(e.target.value);
              setPage(1);
            }}
            className="h-9 bg-secondary/40 pl-9"
          />
        </div>

        <SearchableSelect
          value={category}
          onValueChange={(val) => {
            setCategory(val);
            setPage(1);
          }}
          options={MOVIE_CATEGORIES.map((item) => ({
            value: item,
            label: item,
          }))}
          placeholder="Category"
          searchPlaceholder="Search category..."
          className="w-40"
        />

        <SearchableSelect
          value={language}
          onValueChange={(val) => {
            setLanguage(val);
            setPage(1);
          }}
          options={LANGUAGES.map((item) => ({ value: item, label: item }))}
          placeholder="Language"
          searchPlaceholder="Search language..."
          className="w-36"
        />

        <SearchableSelect
          value={status}
          onValueChange={(val) => {
            setStatus(val);
            setPage(1);
          }}
          options={[...STATUS_FILTERS]}
          placeholder="Status"
          searchPlaceholder="Search status..."
          className="w-40"
        />

        <Button
          type="button"
          onClick={openCreate}
          className="h-9 shrink-0 rounded-none font-semibold"
        >
          <Plus className="mr-2 h-4 w-4" />
          Add Movie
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
            {error instanceof Error ? error.message : "Failed to load movies."}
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

      {movies && movies.length === 0 && (
        <Card className="flex flex-col items-center justify-center rounded-none border-border bg-card p-12 text-center">
          <div className="flex h-12 w-12 items-center justify-center border border-border bg-secondary text-primary">
            <Film className="h-6 w-6" />
          </div>
          <h3 className="mt-4 text-base font-semibold">No movies found</h3>
          <p className="mt-1 text-xs text-muted-foreground">
            Add your first movie or adjust the search filters.
          </p>
          <Button
            type="button"
            onClick={openCreate}
            className="mt-4 h-9 rounded-none font-semibold"
          >
            <Plus className="mr-2 h-4 w-4" />
            Add Movie
          </Button>
        </Card>
      )}

      {movies && movies.length > 0 && (
        <>
          <Card className="rounded-none border-border bg-card">
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead className="w-16">Poster</TableHead>
                  <SortableTableHead
                    label="Movie Title"
                    sortKey="title"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Amharic Title"
                    sortKey="titleAmharic"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Genre"
                    sortKey="genre"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Duration"
                    sortKey="durationMinutes"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Language"
                    sortKey="language"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <SortableTableHead
                    label="Release Year"
                    sortKey="releaseYear"
                    activeSortKey={sortKey}
                    direction={direction}
                    onSort={handleSort}
                  />
                  <TableHead>Status</TableHead>
                  <TableHead className="text-right">Actions</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {paginatedMovies.map((movie) => (
                  <TableRow key={movie.id}>
                    <TableCell>
                      <div className="flex h-11 w-9 shrink-0 items-center justify-center border border-border bg-secondary text-muted-foreground">
                        {movie.posterUrl ? (
                          <Image
                            src={movie.posterUrl}
                            alt={movie.title}
                            width={36}
                            height={44}
                            className="h-full w-full object-cover"
                          />
                        ) : (
                          <Film className="h-4 w-4" />
                        )}
                      </div>
                    </TableCell>
                    <TableCell className="font-semibold text-foreground">
                      <HighlightText text={movie.title} query={search} />
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={movie.titleAmharic || "—"}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      <HighlightText
                        text={`${movie.genre} · ${movie.category}`}
                        query={search}
                      />
                    </TableCell>
                    <TableCell className="font-medium tabular-nums">
                      {formatDuration(movie.durationMinutes)}
                    </TableCell>
                    <TableCell className="text-muted-foreground">
                      {movie.language}
                    </TableCell>
                    <TableCell className="tabular-nums text-muted-foreground">
                      {movie.releaseYear}
                    </TableCell>
                    <TableCell>
                      <Badge
                        variant="outline"
                        className={cn(
                          "rounded-none px-2 py-0.5 text-[11px] font-semibold",
                          movie.isNowShowing
                            ? "border-success/30 bg-success/15 text-success"
                            : movie.isComingSoon
                              ? "border-primary/40 bg-primary/15 text-primary"
                              : movie.isFeatured
                                ? "border-info/30 bg-info/15 text-info"
                                : "border-border bg-secondary text-muted-foreground"
                        )}
                      >
                        {movie.isNowShowing
                          ? "Now Showing"
                          : movie.isComingSoon
                            ? "Coming Soon"
                            : movie.isFeatured
                              ? "Featured"
                              : "Standard"}
                      </Badge>
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center justify-end gap-1">
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setViewingMovie(movie)}
                          aria-label={`View ${movie.title}`}
                        >
                          <Eye className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => openEdit(movie)}
                          aria-label={`Edit ${movie.title}`}
                        >
                          <Pencil className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() =>
                            router.push(`/showtimes?movieId=${movie.id}`)
                          }
                          aria-label={`Schedule ${movie.title}`}
                        >
                          <Clock className="h-4 w-4 text-muted-foreground hover:text-foreground" />
                        </Button>
                        <Button
                          type="button"
                          variant="ghost"
                          size="icon-sm"
                          onClick={() => setDeletingMovie(movie)}
                          aria-label={`Delete ${movie.title}`}
                        >
                          <Trash2 className="h-4 w-4 text-muted-foreground hover:text-destructive" />
                        </Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </Card>

          <div className="flex flex-wrap items-center justify-between gap-3 text-xs text-muted-foreground">
            <span>
              Page {currentPage} of {totalPages}
            </span>

            <div className="flex items-center gap-1">
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={currentPage <= 1}
                onClick={() => setPage((p) => Math.max(1, p - 1))}
                className="h-8 rounded-none"
              >
                Previous
              </Button>
              {Array.from({ length: totalPages }).map((_, idx) => {
                const pageNum = idx + 1;
                return (
                  <Button
                    key={pageNum}
                    type="button"
                    variant={pageNum === currentPage ? "default" : "outline"}
                    size="sm"
                    onClick={() => setPage(pageNum)}
                    className="h-8 w-8 rounded-none px-0"
                  >
                    {pageNum}
                  </Button>
                );
              })}
              <Button
                type="button"
                variant="outline"
                size="sm"
                disabled={currentPage >= totalPages}
                onClick={() => setPage((p) => Math.min(totalPages, p + 1))}
                className="h-8 rounded-none"
              >
                Next
              </Button>
            </div>
          </div>
        </>
      )}

      <MovieDetailDialog
        movie={viewingMovie}
        onOpenChange={(open) => {
          if (!open) {
            setViewingMovie(null);
          }
        }}
      />

      {dialogOpen && (
        <MovieFormDialog
          key={editingMovie?.id ?? "new"}
          open={dialogOpen}
          onOpenChange={setDialogOpen}
          movie={editingMovie}
        />
      )}

      <AlertDialog
        open={Boolean(deletingMovie)}
        onOpenChange={(open) => {
          if (!open) {
            setDeletingMovie(null);
          }
        }}
      >
        <AlertDialogContent className="rounded-none">
          <AlertDialogHeader>
            <AlertDialogTitle>Delete movie?</AlertDialogTitle>
            <AlertDialogDescription>
              This will permanently remove &ldquo;{deletingMovie?.title}&rdquo;
              and its scheduled showtimes.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel className="rounded-none">
              Cancel
            </AlertDialogCancel>
            <AlertDialogAction
              onClick={() => {
                if (deletingMovie) {
                  deleteMutation.mutate(deletingMovie.id);
                }
              }}
              className="rounded-none bg-destructive text-white hover:bg-destructive/90"
            >
              {deleteMutation.isPending ? "Deleting..." : "Delete"}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
