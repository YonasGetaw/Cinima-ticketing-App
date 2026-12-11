import type { SnackInput } from "../schemas";
import type { Snack } from "../types";

export type SnackRow = {
  id: string;
  name: string;
  category: string;
  price_etb: number;
  image_url: string | null;
  description: string | null;
};

export function mapSnackRow(row: SnackRow): Snack {
  return {
    id: row.id,
    name: row.name,
    category: row.category,
    priceEtb: Number(row.price_etb),
    imageUrl: row.image_url,
    description: row.description,
  };
}

export function toSnackDbPayload(input: SnackInput) {
  return {
    name: input.name,
    category: input.category,
    price_etb: input.priceEtb,
    image_url: input.imageUrl || null,
    description: input.description || null,
  };
}
