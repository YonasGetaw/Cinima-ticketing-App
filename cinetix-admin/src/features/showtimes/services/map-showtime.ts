import type { ShowtimeInput } from "../schemas";
import type { Showtime } from "../types";

export type ShowtimeRow = {
  id: string;
  movie_id: string;
  cinema_id: string;
  date: string;
  time: string;
  hall_name: string | null;
  format: string | null;
  ticket_price_etb: number;
};

export function mapShowtimeRow(
  row: ShowtimeRow,
  movieTitle = "",
  cinemaName = ""
): Showtime {
  return {
    id: row.id,
    movieId: row.movie_id,
    movieTitle,
    cinemaId: row.cinema_id,
    cinemaName,
    date: row.date,
    time: row.time,
    hallName: row.hall_name ?? "Hall 1",
    format: row.format ?? "Standard",
    ticketPriceEtb: Number(row.ticket_price_etb),
  };
}

export function toShowtimeDbPayload(input: ShowtimeInput) {
  return {
    movie_id: input.movieId,
    cinema_id: input.cinemaId,
    date: input.date,
    time: input.time,
    hall_name: input.hallName,
    format: input.format,
    ticket_price_etb: input.ticketPriceEtb,
  };
}
