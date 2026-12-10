import type { ApiResponse } from "@/shared/types";

export async function requestJson<T>(
  url: string,
  options?: RequestInit,
  fallbackError = "Request failed"
): Promise<T> {
  const response = await fetch(url, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...options?.headers,
    },
  });

  const payload = (await response.json()) as ApiResponse<T>;
  if (!response.ok || !payload.success || payload.data === undefined) {
    throw new Error(payload.error ?? fallbackError);
  }

  return payload.data;
}
