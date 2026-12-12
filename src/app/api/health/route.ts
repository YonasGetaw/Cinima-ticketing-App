import { apiError, apiSuccess } from "@/lib/api";
import { createClient } from "@/lib/supabase/server";

export async function GET() {
  try {
    const supabase = await createClient();
    const { error } = await supabase.auth.getSession();

    if (error) {
      return apiError("Supabase connection failed", 502, error.message);
    }

    return apiSuccess({
      status: "ok",
      supabase: "connected",
      timestamp: new Date().toISOString(),
    });
  } catch (err) {
    const message = err instanceof Error ? err.message : "Unknown error";
    return apiError("Supabase connection failed", 502, message);
  }
}
