export type Showtime = {
  id: string;
  movieId: string;
  movieTitle: string;
  cinemaId: string;
  cinemaName: string;
  date: string;
  time: string;
  hallName: string;
  format: string;
  ticketPriceEtb: number;
};

export type ShowtimeFilters = {
  search?: string;
  movieId?: string;
  cinemaId?: string;
  date?: string;
};
