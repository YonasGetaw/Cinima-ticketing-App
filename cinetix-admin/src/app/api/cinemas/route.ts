import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { cinemaSchema } from "@/features/cinemas/schemas";
import {
  mapCinemaRow,
  toCinemaDbPayload,
  type CinemaRow,
} from "@/features/cinemas/services/map-cinema";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const location = searchParams.get("location")?.trim();

  let query = session.supabase
    .from("cinemas")
    .select("*")
    .order("name", { ascending: true });

  if (location && location !== "ALL") {
    query = query.eq("location_name", location);
  }

  if (search) {
    query = query.or(
      `name.ilike.%${search}%,location_name.ilike.%${search}%,address.ilike.%${search}%`
    );
  }

  const { data, error } = await query;
  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess(((data ?? []) as CinemaRow[]).map(mapCinemaRow));
}

export async function POST(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  let body: unknown;
  try {
    body = await request.json();
  } catch {
    return apiError("Invalid JSON request body", 400);
  }

  const parsed = cinemaSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `cin_${crypto.randomUUID().slice(0, 8)}`;
  const payload = { id, ...toCinemaDbPayload(parsed.data) };

  const { data, error } = await session.supabase
    .from("cinemas")
    .insert(payload)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Failed to create cinema", 500);
  }

  return apiSuccess(mapCinemaRow(data as CinemaRow), 201);
}
