import type { HallInput } from "../schemas";
import type { CinemaHall, HallSeat } from "../types";

export type HallRow = {
  id: string;
  cinema_id: string;
  name: string;
  format: string;
  rows_count: number;
  cols_count: number;
  vip_rows: string[] | null;
  disabled_seats: string[] | null;
};

export function computeTotalSeats(
  rowsCount: number,
  colsCount: number,
  disabledSeats: string[]
): number {
  return Math.max(0, rowsCount * colsCount - disabledSeats.length);
}

export function mapHallRow(row: HallRow, cinemaName = ""): CinemaHall {
  const vipRows = row.vip_rows ?? [];
  const disabledSeats = row.disabled_seats ?? [];

  return {
    id: row.id,
    cinemaId: row.cinema_id,
    cinemaName,
    name: row.name,
    format: row.format,
    rowsCount: row.rows_count,
    colsCount: row.cols_count,
    vipRows,
    disabledSeats,
    totalSeats: computeTotalSeats(row.rows_count, row.cols_count, disabledSeats),
  };
}

export function toHallDbPayload(input: HallInput) {
  return {
    cinema_id: input.cinemaId,
    name: input.name,
    format: input.format,
    rows_count: input.rowsCount,
    cols_count: input.colsCount,
    vip_rows: input.vipRows,
    disabled_seats: input.disabledSeats,
  };
}

export function buildSeatGrid(hall: CinemaHall): HallSeat[] {
  const vipSet = new Set(hall.vipRows);
  const disabledSet = new Set(hall.disabledSeats);
  const seats: HallSeat[] = [];

  for (let r = 0; r < hall.rowsCount; r++) {
    const rowLabel = String.fromCharCode(65 + r);
    for (let c = 1; c <= hall.colsCount; c++) {
      const id = `${rowLabel}${c}`;
      const category = disabledSet.has(id)
        ? "DISABLED"
        : vipSet.has(rowLabel)
          ? "VIP"
          : "STANDARD";
      seats.push({ id, row: rowLabel, number: c, category });
    }
  }

  return seats;
}
