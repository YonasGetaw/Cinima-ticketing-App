import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { movieSchema } from "@/features/movies/schemas";
import {
  isUndefinedColumnError,
  mapMovieRow,
  toMovieBasePayload,
  toMovieDbPayload,
  type MovieRow,
} from "@/features/movies/services/map-movie";

export async function PATCH(
  request: Request,
  context: { params: Promise<{ id: string }> }
) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { id } = await context.params;
  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = movieSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  let { data, error } = await session.supabase
    .from("movies")
    .update(toMovieDbPayload(parsed.data))
    .eq("id", id)
    .select("*")
    .single();

  if (error && isUndefinedColumnError(error.code, error.message)) {
    ({ data, error } = await session.supabase
      .from("movies")
      .update(toMovieBasePayload(parsed.data))
      .eq("id", id)
      .select("*")
      .single());
  }

  if (error || !data) {
    return apiError(error?.message ?? "Movie not found", 404);
  }

  return apiSuccess(mapMovieRow(data as MovieRow));
}

export async function DELETE(
  _request: Request,
  context: { params: Promise<{ id: string }> }
) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { id } = await context.params;
  const { error } = await session.supabase.from("movies").delete().eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
