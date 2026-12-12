import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { snackSchema } from "@/features/snacks/schemas";
import {
  mapSnackRow,
  toSnackDbPayload,
  type SnackRow,
} from "@/features/snacks/services/map-snack";

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const category = searchParams.get("category")?.trim();

  let query = session.supabase
    .from("snacks")
    .select("*")
    .order("name", { ascending: true });

  if (category && category !== "ALL") {
    query = query.eq("category", category);
  }

  if (search) {
    query = query.or(
      `name.ilike.%${search}%,description.ilike.%${search}%,category.ilike.%${search}%`
    );
  }

  const { data, error } = await query;
  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess(((data ?? []) as SnackRow[]).map(mapSnackRow));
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

  const parsed = snackSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `snk_${crypto.randomUUID().slice(0, 8)}`;
  const payload = { id, ...toSnackDbPayload(parsed.data) };

  const { data, error } = await session.supabase
    .from("snacks")
    .insert(payload)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Failed to create snack", 500);
  }

  return apiSuccess(mapSnackRow(data as SnackRow), 201);
}
