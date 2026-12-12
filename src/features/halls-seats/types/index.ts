export type SeatCategory = "STANDARD" | "VIP" | "DISABLED";

export type HallSeat = {
  id: string;
  row: string;
  number: number;
  category: SeatCategory;
};

export type CinemaHall = {
  id: string;
  cinemaId: string;
  cinemaName: string;
  name: string;
  format: string;
  rowsCount: number;
  colsCount: number;
  vipRows: string[];
  disabledSeats: string[];
  totalSeats: number;
  isDerived?: boolean;
};

export type HallFilters = {
  search?: string;
  cinemaId?: string;
  format?: string;
};
