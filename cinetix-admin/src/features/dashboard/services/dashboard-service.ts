import type { ApiResponse } from "@/shared/types";
import type { DashboardOverviewData, DashboardRange } from "../types";

export async function getDashboardOverview(
  range: DashboardRange
): Promise<DashboardOverviewData> {
  const response = await fetch(`/api/dashboard?range=${range}`, {
    method: "GET",
    cache: "no-store",
  });

  const payload = (await response.json()) as ApiResponse<DashboardOverviewData>;
  if (!response.ok || !payload.success || !payload.data) {
    throw new Error(payload.error ?? "Failed to load dashboard overview");
  }

  return payload.data;
}
