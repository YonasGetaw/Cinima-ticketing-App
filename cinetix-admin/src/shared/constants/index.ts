export const APP_NAME = "CineTix";
export const APP_ROLE_BADGE = "Admin";
export const DEFAULT_PAGE_SIZE = 20;

export const CURRENCY_CODE = "ETB";
export const CURRENCY_SYMBOL = "Br";
export const PHONE_COUNTRY_CODE = "+251";
export const TIMEZONE = "Africa/Addis_Ababa";
export const PRIMARY_LANGUAGE = "en";
export const SECONDARY_LANGUAGE = "am";

export const CINEMA_LOCATIONS = [
  "Addis Ababa",
  "Bole",
  "Kazanchis",
  "Piassa",
] as const;

export const PAYMENT_METHODS = [
  "Telebirr",
  "CBE Birr",
  "Bank Transfer",
  "Bank Card",
] as const;

export const MOVIE_CATEGORIES = [
  "Ethiopian",
  "Ethiopian Movies",
  "Hollywood",
  "Bollywood",
  "Coming Soon",
  "Popular Cinema",
  "Action",
  "Drama",
  "Comedy",
  "Romance",
] as const;

export type AdminNavItem = {
  label: string;
  href: string;
  feature:
    | "dashboard"
    | "movies"
    | "cinemas"
    | "halls-seats"
    | "showtimes"
    | "bookings"
    | "customers"
    | "staff-roles"
    | "payments"
    | "snacks"
    | "snack-orders"
    | "reports"
    | "settings";
};

export const ADMIN_NAV_ITEMS: AdminNavItem[] = [
  { label: "Dashboard", href: "/", feature: "dashboard" },
  { label: "Movies", href: "/movies", feature: "movies" },
  { label: "Cinemas", href: "/cinemas", feature: "cinemas" },
  { label: "Halls & Seats", href: "/halls-seats", feature: "halls-seats" },
  { label: "Showtimes", href: "/showtimes", feature: "showtimes" },
  { label: "Bookings", href: "/bookings", feature: "bookings" },
  { label: "Customers", href: "/customers", feature: "customers" },
  { label: "Staff & Roles", href: "/staff-roles", feature: "staff-roles" },
  { label: "Payments", href: "/payments", feature: "payments" },
  { label: "Snacks & Products", href: "/snacks", feature: "snacks" },
  { label: "Snack Orders", href: "/snack-orders", feature: "snack-orders" },
  { label: "Reports & Analytics", href: "/reports", feature: "reports" },
  { label: "Settings", href: "/settings", feature: "settings" },
];
