# CineTix — Cinema Ticketing Platform

CineTix is a cinema ticketing and operations platform consisting of a customer **Android mobile application** and a web **Admin Dashboard**, backed by **Supabase** and **Chapa v2**.

- **Live Admin Dashboard:** https://cinetex.netlify.app
- **Android App Download (`v1.0.0`):** [Download CineTix-v1.0.0.zip (contains APK)](https://github.com/YonasGetaw/Cinima-ticketing-App/releases/download/v1.0.0/CineTix-v1.0.0.zip) · [Release Page](https://github.com/YonasGetaw/Cinima-ticketing-App/releases/tag/v1.0.0)
- **Release Checksum (`SHA-256`):** `c8b991c1510cd1c20ca8f53edb1de0e03f90662128afafd894595181aaf85064` *(extract `CineTix-v1.0.0.apk` from the ZIP and install on Android)*

### Test Accounts (For Validation)

| App | Email | Password | Role |
|---|---|---|---|
| **Mobile App** (`Cinima-ticketing-App`) | `letakasahun2@gmail.com` | `123456` | Customer |
| **Admin Dashboard** (`cinetex.netlify.app`) | `admin@gmail.com` | `Admin@123` | Admin |

---

## About the Project

CineTix provides an end-to-end digital cinema booking workflow for moviegoers and cinema staff:
- **Customers (Android App):** Browse movies and cinemas, watch trailers in-app, choose showtimes and seats, pay in ETB via **Chapa v2**, order cinema snacks, receive **QR-code tickets**, rate movies as verified ticket buyers, and get real-time booking updates.
- **Administrators (Web Dashboard):** Manage movies, cinemas, hall seat layouts, showtimes, bookings, payments, snack inventory, snack orders, customers, staff roles, analytics reports, and real-time notifications.

---

## Key Features

### Mobile Application (`Cinima-ticketing-App`)
- **Authentication:** Registration and sign-in with Email or Phone Number, Google Sign-In (Credential Manager / Google Identity), password reset, and persistent session storage via Jetpack DataStore.
- **Dual Language Support:** Instant runtime switching between **English** and **Amharic (`አማርኛ`)** persisted in DataStore across navigation, home, tickets, profile, and settings.
- **Dual Theme Support:** Switch between **Dark Mode**, **Light Mode**, and **System Default** persisted locally in DataStore.
- **Home & Movie Discovery:** Auto-scrolling featured hero carousel, Now Showing & Coming Soon lists, search, category/genre and language filters, cinema location selector, and in-app trailer playback (`WebView`).
- **Cinema, Showtime & Live Seat Selection:** Date/time slot selection per cinema hall and an interactive seat grid (`Available`, `VIP`, `Reserved`, `Disabled`) synced from Supabase `halls` and `bookings`.
- **Chapa v2 Checkout:** In-app Chapa v2 hosted payment (`https://api.chapa.global/v2/payments/hosted`) via `WebView`, transaction verification (`/v2/payments/{reference}/verify`), and webhook-safe database upserts to `bookings`, `tickets`, and `payments`.
- **Digital QR E-Tickets:** Client-side QR code generation using **ZXing Core (`com.google.zxing:core` 3.5.3)** encoding full booking and snack details, with PNG QR download (`Pictures/CineTix` via `MediaStore`), system share intent, Upcoming / Used / Cancelled tabs, and Booking History.
- **Snacks & Order Delivery:** Browse snacks by category, manage a shared cart with a live top-bar badge, choose Counter Pickup or Express Seat Delivery linked to an active ticket, and pay with **Chapa v2**.
- **Favorites, Verified Reviews & Notifications:** Save favorite movies (DataStore + Supabase `user_favorites` sync), submit verified-buyer ratings & reviews (`movie_reviews`), and receive two-way live notifications via Supabase Realtime, in-app banners, and Android system tray notifications (`NotificationCompat`).

### Admin Dashboard (`cinetix-admin`)
- **Live Site:** https://cinetex.netlify.app
- **Dual Theme:** Dark and Light modes powered by `next-themes`.
- **Catalog & Operations:** Full CRUD and status management for Movies, Cinemas, Halls & Seats, Showtimes, Snacks, Bookings, Payments, Snack Orders, Customers, and Staff Roles.
- **Analytics & Exports:** Dashboard KPIs and charts (`Recharts`), plus PDF (`jsPDF`) and Excel (`xlsx`) report exports.
- **Real-Time Two-Way Notifications:** Header Notification Center listening to Supabase Realtime (`postgres_changes`) for incoming mobile bookings, payments, snack orders, and reviews, while emitting customer and admin notifications on status and catalog updates.

---

## Tech Stack

### Mobile Application (`Cinima-ticketing-App`)
| Layer | Technology |
|---|---|
| Language & UI | Kotlin 2.0.21, Jetpack Compose, Material 3 (`minSdk 24`, `compileSdk 37`, `targetSdk 37`) |
| Architecture & State | MVVM, ViewModel, Navigation Compose, Coroutines & `StateFlow`, Jetpack DataStore |
| Backend & Realtime | Supabase Kotlin SDK (`supabase-kt` 3.0.3: `postgrest-kt`, `auth-kt`, `realtime-kt`), Ktor Android 3.0.1 |
| Authentication | Supabase Auth, Android Credential Manager, Google Identity (`googleid`, `play-services-auth`) |
| Networking & Payments | Retrofit 2.11.0 + Gson, OkHttp 4.12.0, **Chapa v2** (`WebView` hosted checkout + `chapa-webhook`) |
| QR Code Generation | **ZXing Core (`com.google.zxing:core` 3.5.3)** |
| Media & Notifications | Coil (`coil-compose` 2.7.0), in-app `WebView` trailer player, Android `NotificationCompat` |

### Admin Dashboard (`cinetix-admin`)
| Layer | Technology |
|---|---|
| Framework & UI | Next.js 16.5.1 (App Router), React 19.3.1, TypeScript 5, Tailwind CSS 4, shadcn/ui (`@base-ui/react`), Lucide Icons, Sonner |
| Data, State & Validation | `@supabase/ssr`, `@supabase/supabase-js`, TanStack React Query 5, Zustand 5, Zod 4 |
| Charts, QR & Exports | Recharts 3, `qrcode.react` 4.2.0, `jsPDF` + `jspdf-autotable`, `xlsx` |
| Hosting | Netlify (`https://cinetex.netlify.app`, Node.js 22) |

### Backend & Payments
- **Backend:** Supabase (PostgreSQL with Row Level Security, Supabase Auth, Supabase Realtime, Edge Function `chapa-webhook`)
- **Payment Gateway:** **Chapa v2** (`ETB`)

---

## System Architecture

Both the **Android Mobile App** (`Cinima-ticketing-App`) and the **Next.js Admin Dashboard** (`cinetix-admin`) connect directly to a shared **Supabase** platform (PostgreSQL, Auth, Realtime, and the `chapa-webhook` Edge Function), while payments process through **Chapa v2**.

```mermaid
flowchart TB
    subgraph Clients["Client Applications"]
        Mobile["Android Mobile App (Kotlin + Jetpack Compose)"]
        Admin["Admin Dashboard (Next.js 16 on Netlify)"]
    end

    subgraph MobileCore["Mobile Capabilities"]
        MUI["Jetpack Compose + Dual Theme + EN/AM L10n"]
        MQR["ZXing Core QR Generator + NotificationCompat"]
        MWeb["In-App WebView (Chapa v2 Checkout & Trailers)"]
    end

    subgraph AdminCore["Admin Capabilities"]
        AUI["Dashboard UI + Recharts + jsPDF / xlsx"]
        AAPI["Next.js API Routes + Middleware Guard"]
        ANotif["Realtime Notification Center"]
    end

    subgraph Supabase["Supabase Platform"]
        Auth["Supabase Auth (Email, Phone & Google)"]
        DB["PostgreSQL + Row Level Security"]
        RT["Supabase Realtime (notifications)"]
        Edge["Edge Function (chapa-webhook)"]
    end

    Chapa["Chapa v2 API (api.chapa.global/v2)"]

    Mobile --- MobileCore
    Admin --- AdminCore

    Mobile -->|"Auth & Google ID Token"| Auth
    Mobile -->|"PostgREST Queries & Upserts"| DB
    Mobile -->|"Realtime Subscription"| RT
    Mobile -->|"POST /v2/payments/hosted & Verify"| Chapa

    Admin -->|"SSR Auth Session"| Auth
    Admin -->|"Server API Route Queries & Mutations"| DB
    Admin -->|"Realtime Subscription"| RT

    Chapa -->|"Signed Webhook Callback"| Edge
    Edge -->|"Update Payment Status"| DB
```

---

## Core System Workflows

### 1. Movie Booking, Chapa v2 Checkout & QR Ticket Workflow

```mermaid
sequenceDiagram
    actor User as Customer
    participant DB as Supabase PostgreSQL
    participant Chapa as Chapa v2 Gateway
    participant Hook as Edge Function chapa-webhook

    User->>DB: Load movies, cinemas, showtimes & hall layout
    DB-->>User: Return showtimes, hall config & reserved seats
    User->>Chapa: POST /v2/payments/hosted (ETB minor units + merchant_reference)
    Chapa-->>User: Return hosted checkout_url
    User->>Chapa: Complete payment inside in-app WebView
    Chapa-->>Hook: POST signed webhook event
    Hook->>DB: Upsert payment record by chapa_tx_ref
    Chapa-->>User: Redirect WebView to return_url
    User->>Chapa: GET /v2/payments/{reference}/verify
    Chapa-->>User: Status SUCCESS + chapa_reference
    User->>DB: Upsert booking, ticket & payment records
    User->>User: Generate QR ticket with ZXing Core
    User->>DB: Emit USER and ADMIN notifications
```

### 2. Two-Way Real-Time Notification Workflow

```mermaid
sequenceDiagram
    actor Customer as Customer
    participant DB as Supabase Notifications & Realtime
    actor Admin as Admin

    Customer->>DB: Booking, snack order, review, or profile action
    DB-->>Admin: Push ADMIN notification via Realtime + Toast + Bell badge
    Admin->>DB: Update booking/payment/snack status or publish movie/showtime
    DB-->>Customer: Push USER or CUSTOMERS notification via Realtime + 15s sync
    Customer->>Customer: Show in-app banner + Android NotificationCompat tray alert
```

---

## Project Structure

```text
Cinima-ticketing-App/        # Android customer mobile app
├── app/
│   ├── src/main/java/com/example/cinetix/
│   │   ├── core/            # Theme, L10n, DataStore, DI container, UI components, QR & error utils
│   │   ├── data/            # Chapa v2 Retrofit API, Supabase DTOs, repositories
│   │   ├── domain/          # Domain models
│   │   ├── navigation/      # Compose NavGraph & routes
│   │   └── presentation/    # Auth, Home, Booking, Snacks, Tickets, and Profile screens
│   └── src/test/            # Unit tests
└── gradle/

cinetix-admin/               # Next.js admin dashboard (https://cinetex.netlify.app)
├── src/
│   ├── app/                 # Dashboard pages & API route handlers
│   ├── features/            # Feature UI, Zod schemas, mappers & services
│   ├── lib/                 # Supabase server/browser clients & API helpers
│   └── shared/              # Sidebar, header, stores, constants & shared UI
└── netlify.toml
```

---

## Getting Started

### 1. Mobile App (`Cinima-ticketing-App`)
Create or update `Cinima-ticketing-App/local.properties` (excluded from Git):

```properties
sdk.dir=<path-to-android-sdk>
SUPABASE_URL=https://your-project.supabase.co
SUPABASE_ANON_KEY=your-supabase-publishable-key
GOOGLE_WEB_CLIENT_ID=your-google-oauth-web-client-id
CHAPA_SECRET_KEY=your-chapa-v2-secret-key
CHAPA_WEBHOOK_SECRET=your-chapa-webhook-secret
```

Build and run unit tests:

```powershell
cd Cinima-ticketing-App
.\gradlew.bat testDebugUnitTest assembleDebug
```

### 2. Admin Dashboard (`cinetix-admin`)
Configure `.env.local` (or Netlify environment variables):

```env
NEXT_PUBLIC_SUPABASE_URL=https://your-project.supabase.co
NEXT_PUBLIC_SUPABASE_ANON_KEY=your-supabase-publishable-key
SUPABASE_SERVICE_ROLE_KEY=your-supabase-service-role-key
```

Run locally or build for production:

```bash
cd cinetix-admin
npm install
npm run dev
npm run build
```
