import type { CinemaInput } from "../schemas";
import type { Cinema } from "../types";

export type CinemaRow = {
  id: string;
  name: string;
  location_name: string;
  address: string | null;
  hall_types: string[] | null;
  created_at?: string | null;
};

export function mapCinemaRow(row: CinemaRow): Cinema {
  return {
    id: row.id,
    name: row.name,
    locationName: row.location_name,
    address: row.address,
    hallTypes: row.hall_types ?? ["Standard"],
    createdAt: row.created_at ?? null,
  };
}

export function toCinemaDbPayload(input: CinemaInput) {
  return {
    name: input.name,
    location_name: input.locationName,
    address: input.address || null,
    hall_types: input.hallTypes,
  };
}
