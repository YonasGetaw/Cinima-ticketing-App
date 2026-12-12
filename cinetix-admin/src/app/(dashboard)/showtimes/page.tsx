import { Suspense } from "react";
import { ShowtimesView } from "@/features/showtimes/components";

export default function ShowtimesPage() {
  return (
    <Suspense fallback={null}>
      <ShowtimesView />
    </Suspense>
  );
}
