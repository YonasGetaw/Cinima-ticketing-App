import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { hallSchema } from "@/features/halls-seats/schemas";
import {
  computeTotalSeats,
  mapHallRow,
  toHallDbPayload,
  type HallRow,
} from "@/features/halls-seats/services/map-hall";
import type { CinemaHall } from "@/features/halls-seats/types";

function parseDerivedHallId(id: string): { cinemaId: string; index: number } | null {
  const match = /^(.+)_hall_(\d+)$/.exec(id);
  if (!match) {
    return null;
  }
  return { cinemaId: match[1], index: Number(match[2]) - 1 };
}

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

  const parsed = hallSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const derived = parseDerivedHallId(id);
  if (derived) {
    const { data: cinema, error: cinemaError } = await session.supabase
      .from("cinemas")
      .select("id, name, hall_types")
      .eq("id", derived.cinemaId)
      .single();

    if (cinemaError || !cinema) {
      return apiError("Cinema not found", 404);
    }

    const currentTypes = [...((cinema.hall_types as string[] | null) ?? [])];
    if (derived.index < 0 || derived.index >= currentTypes.length) {
      return apiError("Hall not found", 404);
    }

    currentTypes[derived.index] = parsed.data.format;

    const { error: updateError } = await session.supabase
      .from("cinemas")
      .update({ hall_types: currentTypes })
      .eq("id", cinema.id);

    if (updateError) {
      return apiError(updateError.message, 500);
    }

    const updated: CinemaHall = {
      id,
      cinemaId: cinema.id,
      cinemaName: cinema.name,
      name: parsed.data.name,
      format: parsed.data.format,
      rowsCount: parsed.data.rowsCount,
      colsCount: parsed.data.colsCount,
      vipRows: parsed.data.vipRows,
      disabledSeats: parsed.data.disabledSeats,
      totalSeats: computeTotalSeats(
        parsed.data.rowsCount,
        parsed.data.colsCount,
        parsed.data.disabledSeats
      ),
      isDerived: true,
    };

    return apiSuccess(updated);
  }

  const { data, error } = await session.supabase
    .from("halls")
    .update(toHallDbPayload(parsed.data))
    .eq("id", id)
    .select("*")
    .single();

  if (error || !data) {
    return apiError(error?.message ?? "Hall not found", 404);
  }

  return apiSuccess(mapHallRow(data as HallRow));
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
  const derived = parseDerivedHallId(id);

  if (derived) {
    const { data: cinema, error: cinemaError } = await session.supabase
      .from("cinemas")
      .select("id, hall_types")
      .eq("id", derived.cinemaId)
      .single();

    if (cinemaError || !cinema) {
      return apiError("Cinema not found", 404);
    }

    const currentTypes = [...((cinema.hall_types as string[] | null) ?? [])];
    if (derived.index < 0 || derived.index >= currentTypes.length) {
      return apiError("Hall not found", 404);
    }

    currentTypes.splice(derived.index, 1);

    const { error: updateError } = await session.supabase
      .from("cinemas")
      .update({ hall_types: currentTypes })
      .eq("id", cinema.id);

    if (updateError) {
      return apiError(updateError.message, 500);
    }

    return apiSuccess({ deleted: true, id });
  }

  const { error } = await session.supabase.from("halls").delete().eq("id", id);

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ deleted: true, id });
}
