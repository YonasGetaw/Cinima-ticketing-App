import { apiError, apiSuccess, requireAdminSession } from "@/lib/api";
import { hallSchema } from "@/features/halls-seats/schemas";
import {
  computeTotalSeats,
  mapHallRow,
  toHallDbPayload,
  type HallRow,
} from "@/features/halls-seats/services/map-hall";
import type { CinemaHall } from "@/features/halls-seats/types";

type CinemaLookup = {
  id: string;
  name: string;
  hall_types: string[] | null;
};

export function isMissingHallsTable(code?: string, message?: string): boolean {
  return (
    code === "42P01" ||
    code === "PGRST205" ||
    Boolean(message?.toLowerCase().includes("halls"))
  );
}

function filterHalls(
  items: CinemaHall[],
  search?: string,
  cinemaId?: string,
  format?: string
): CinemaHall[] {
  return items.filter((item) => {
    if (cinemaId && cinemaId !== "ALL" && item.cinemaId !== cinemaId) {
      return false;
    }
    if (format && format !== "ALL" && item.format !== format) {
      return false;
    }
    if (search) {
      const q = search.toLowerCase();
      return (
        item.name.toLowerCase().includes(q) ||
        item.cinemaName.toLowerCase().includes(q) ||
        item.format.toLowerCase().includes(q)
      );
    }
    return true;
  });
}

export async function GET(request: Request) {
  const session = await requireAdminSession();
  if ("error" in session && session.error) {
    return session.error;
  }

  const { searchParams } = new URL(request.url);
  const search = searchParams.get("search")?.trim();
  const cinemaId = searchParams.get("cinemaId")?.trim();
  const format = searchParams.get("format")?.trim();

  const { data: cinemasData, error: cinemasError } = await session.supabase
    .from("cinemas")
    .select("id, name, hall_types")
    .order("name", { ascending: true });

  if (cinemasError) {
    return apiError(cinemasError.message, 500);
  }

  const cinemas = (cinemasData ?? []) as CinemaLookup[];
  const cinemaMap = new Map(cinemas.map((c) => [c.id, c.name]));

  const { data: hallsData, error: hallsError } = await session.supabase
    .from("halls")
    .select("*")
    .order("name", { ascending: true });

  if (hallsError) {
    if (!isMissingHallsTable(hallsError.code, hallsError.message)) {
      return apiError(hallsError.message, 500);
    }

    const derived: CinemaHall[] = cinemas.flatMap((cinema) =>
      (cinema.hall_types ?? ["Standard"]).map((hallFormat, idx) => ({
        id: `${cinema.id}_hall_${idx + 1}`,
        cinemaId: cinema.id,
        cinemaName: cinema.name,
        name: `Hall ${idx + 1}`,
        format: hallFormat,
        rowsCount: 8,
        colsCount: 10,
        vipRows: ["G", "H"],
        disabledSeats: [],
        totalSeats: computeTotalSeats(8, 10, []),
        isDerived: true,
      }))
    );

    return apiSuccess(filterHalls(derived, search, cinemaId, format));
  }

  const mapped = ((hallsData ?? []) as HallRow[]).map((row) =>
    mapHallRow(row, cinemaMap.get(row.cinema_id) ?? "")
  );

  return apiSuccess(filterHalls(mapped, search, cinemaId, format));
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

  const parsed = hallSchema.safeParse(body);
  if (!parsed.success) {
    return apiError("Validation failed", 400, parsed.error.flatten());
  }

  const id = `hall_${crypto.randomUUID().slice(0, 8)}`;
  const payload = { id, ...toHallDbPayload(parsed.data) };

  const { data, error } = await session.supabase
    .from("halls")
    .insert(payload)
    .select("*")
    .single();

  if (!error && data) {
    return apiSuccess(mapHallRow(data as HallRow), 201);
  }

  if (!isMissingHallsTable(error?.code, error?.message)) {
    return apiError(error?.message ?? "Failed to create hall", 500);
  }

  const { data: cinema, error: cinemaError } = await session.supabase
    .from("cinemas")
    .select("id, name, hall_types")
    .eq("id", parsed.data.cinemaId)
    .single();

  if (cinemaError || !cinema) {
    return apiError("Cinema not found", 404);
  }

  const currentTypes = (cinema.hall_types as string[] | null) ?? [];
  const nextTypes = [...currentTypes, parsed.data.format];

  const { error: updateError } = await session.supabase
    .from("cinemas")
    .update({ hall_types: nextTypes })
    .eq("id", cinema.id);

  if (updateError) {
    return apiError(updateError.message, 500);
  }

  const createdHall: CinemaHall = {
    id: `${cinema.id}_hall_${nextTypes.length}`,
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

  return apiSuccess(createdHall, 201);
}
