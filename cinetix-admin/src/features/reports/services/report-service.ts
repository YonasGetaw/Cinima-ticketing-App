import { requestJson } from "@/lib/http";
import type { ReportRange, ReportsData } from "../types";

export async function getReportsData(
  range: ReportRange
): Promise<ReportsData> {
  return requestJson<ReportsData>(
    `/api/reports?range=${range}`,
    { method: "GET", cache: "no-store" },
    "Failed to fetch reports"
  );
}
