import { apiError, apiSuccess } from "@/lib/api";
import { createClient } from "@/lib/supabase/server";

export async function POST() {
  const supabase = await createClient();
  const { error } = await supabase.auth.signOut();

  if (error) {
    return apiError(error.message, 500);
  }

  return apiSuccess({ loggedOut: true });
}
