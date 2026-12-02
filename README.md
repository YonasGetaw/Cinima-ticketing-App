# 🎬 CineTix — Cinema Ticketing Platform

A complete cinema ticket booking system made of **two parts**:

1. **Mobile App** (customers) — browse movies, pick seats, pay, get a QR ticket.
2. **Admin Dashboard** (cinema staff/owners) — manage movies, halls, showtimes, bookings, pricing, and view reports.

Both parts talk to a single **Backend REST API** and one shared database.

> Project name is a placeholder — rename `CineTix` to whatever you like.

---

## 📑 Table of Contents

1. [Project Overview](#-project-overview)
2. [Tech Stack](#-tech-stack)
3. [System Architecture](#-system-architecture)
4. [Mobile App Features](#-mobile-app-features-customer)
5. [Admin Dashboard Features](#-admin-dashboard-features)
6. [Backend API Features](#-backend-api-features)
7. [Database Design](#-database-design)
8. [API Endpoints](#-api-endpoints)
9. [Booking & Payment Flow](#-booking--payment-flow)
10. [Folder Structure](#-folder-structure)
11. [Getting Started](#-getting-started)
12. [Environment Variables](#-environment-variables)

---

## 🎯 Project Overview

**Problem:** People waste time queuing at cinemas, and cinemas lose money to manual ticketing, double-booked seats, and no sales data.

**Solution:** A mobile app where users book seats in real time, plus an admin dashboard where the cinema controls everything and sees live sales.

**Users / Roles**

| Role | Uses | Can do |
|------|------|--------|
| Customer | Mobile app | Browse, book, pay, view tickets, cancel |
| Cashier / Ticket Scanner | Mobile app (staff mode) or dashboard | Scan QR codes at the door, sell walk-in tickets |
| Manager | Admin dashboard | Manage movies, showtimes, prices, view reports |
| Super Admin | Admin dashboard | Everything + manage staff, cinemas, system settings |

---

## 🧰 Tech Stack

> These are recommended defaults. You can swap any piece.

| Layer | Recommended | Alternatives |
|-------|-------------|--------------|
| Mobile App | **Kotlin** + Jetpack Compose (Android) | Kotlin Multiplatform (to add iOS later), XML Views |
| Admin Dashboard | **React + Vite + TypeScript** + Tailwind + shadcn/ui | Next.js, Vue, Angular |
| Backend API | **Node.js + Express (TypeScript)** | NestJS, Django REST, Laravel, Spring Boot |
| Database | **PostgreSQL** | MySQL, MongoDB |
| Cache / Seat Locks | **Redis** | In-DB lock with expiry |
| Auth | **JWT** (access + refresh tokens) | Firebase Auth, Auth0 |
| Payments | **Stripe** / local mobile-money gateway | PayPal, Flutterwave, Chapa, etc. |
| Push Notifications | **Firebase Cloud Messaging (FCM)** | OneSignal |
| File Storage | **Cloudinary** / AWS S3 (posters, banners) | Firebase Storage |
| Email / SMS | **SendGrid** + Twilio / local SMS provider | Nodemailer |
| Real-time | **Socket.IO / WebSockets** (live seat map) | Polling, Firebase Realtime DB |
| Maps | Google Maps / Mapbox (cinema location) | OpenStreetMap |
| Hosting | **Docker** + VPS / Render / Railway / AWS | Vercel (dashboard), Fly.io |
| CI/CD | GitHub Actions | GitLab CI |


### Mobile App (Kotlin) — Recommended Libraries

| Purpose | Library |
|---------|---------|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture (ViewModel, StateFlow) |
| Dependency Injection | Hilt |
| Networking | Retrofit + OkHttp + Kotlinx Serialization (or Moshi) |
| Real-time seats | OkHttp WebSocket / Socket.IO client |
| Local storage | Room (cache) + DataStore (tokens, settings) |
| Navigation | Navigation Compose |
| Images | Coil |
| Trailer / video | Media3 ExoPlayer or YouTube Player library |
| QR display | ZXing / `qrcode-kotlin` |
| QR scanning (staff mode) | CameraX + ML Kit Barcode Scanning |
| Push notifications | Firebase Cloud Messaging |
| Payments | Stripe Android SDK / gateway SDK |
| Maps | Google Maps Compose |
| Background work | WorkManager (reminders, offline sync) |
| Async | Kotlin Coroutines + Flow |
| Min SDK | Android 7.0 (API 24)+ |

---

## 🏗 System Architecture

```
┌──────────────────┐        ┌──────────────────────┐
│   Mobile App     │        │   Admin Dashboard    │
│   (Kotlin)       │        │   (React Web)        │
└────────┬─────────┘        └──────────┬───────────┘
         │  HTTPS / REST + WebSocket   │
         └──────────────┬──────────────┘
                        ▼
              ┌───────────────────┐
              │   Backend API     │
              │ (Node/Express)    │
              └───┬─────┬─────┬───┘
                  │     │     │
        ┌─────────▼┐ ┌──▼───┐ ┌▼────────────┐
        │PostgreSQL│ │Redis │ │ 3rd-party   │
        │ (data)   │ │(locks│ │ Payment,    │
        │          │ │cache)│ │ FCM, S3,    │
        └──────────┘ └──────┘ │ Email/SMS   │
                              └─────────────┘
```

---

## 📱 Mobile App Features (Customer)

### 1. Onboarding & Authentication
- [ ] Splash screen + onboarding slides (first launch only)
- [ ] Sign up with email / phone number + password
- [ ] OTP verification (SMS or email)
- [ ] Login, logout, "Remember me"
- [ ] Social login (Google) — optional
- [ ] Forgot / reset password
- [ ] Guest browsing (login required only at checkout)
- [ ] Biometric login (fingerprint / face unlock) — optional

### 2. Home Screen
- [ ] Featured banner carousel (promos, trailers)
- [ ] Tabs: **Now Showing** / **Coming Soon**
- [ ] Genre chips (Action, Comedy, Drama, Horror, Animation…)
- [ ] Trending / Top rated sections
- [ ] Pull-to-refresh, skeleton loaders

### 3. Movie Search & Filters
- [ ] Search by title, actor, director
- [ ] Filter by genre, language, rating, format (2D / 3D / IMAX), date
- [ ] Sort by popularity, release date, rating
- [ ] Recent searches

### 4. Movie Details
- [ ] Poster, title, synopsis, duration, release date
- [ ] Genre, language, age rating (PG, 13+, 18+)
- [ ] Cast & crew
- [ ] Trailer player (YouTube / video URL)
- [ ] User ratings & reviews
- [ ] "Add to Watchlist" / favorite
- [ ] Share movie
- [ ] **Book Now** button

### 5. Cinema, Date & Showtime Selection
- [ ] Select city / cinema branch
- [ ] Horizontal date picker (next 7–14 days)
- [ ] Showtimes grouped by cinema and hall
- [ ] Show format badge (2D/3D/IMAX/VIP) and language/subtitles
- [ ] "Seats filling fast" indicator

### 6. Seat Selection ⭐ (core feature)
- [ ] Interactive seat map (rows A–Z, columns 1–N)
- [ ] Seat states: **Available / Selected / Booked / Locked (held by others) / Disabled (accessible)**
- [ ] Seat categories & prices (Standard, Premium, VIP, Couple seat)
- [ ] Max seats per booking (e.g., 8)
- [ ] Real-time seat updates (WebSocket)
- [ ] Seat **hold timer** (e.g., 5–10 minutes countdown)
- [ ] Running total price

### 7. Food & Snacks (optional add-on)
- [ ] Popcorn, drinks, combos menu with images
- [ ] Add to cart with quantities
- [ ] Pick up at counter with the same QR

### 8. Checkout & Payment
- [ ] Booking summary (movie, cinema, hall, time, seats, price breakdown)
- [ ] Promo code / coupon / voucher input
- [ ] Loyalty points redemption — optional
- [ ] Payment methods: card, mobile money, wallet, pay at cinema (optional)
- [ ] Taxes / service fee breakdown
- [ ] Payment success & failure screens
- [ ] Auto-release seats if payment fails or times out

### 9. E-Ticket
- [ ] Ticket with **QR code** + booking ID
- [ ] Works **offline** once downloaded
- [ ] Add to Google Wallet — optional
- [ ] Share / download as PDF or image
- [ ] Email + SMS confirmation

### 10. My Bookings
- [ ] Upcoming and Past tabs
- [ ] Ticket details view
- [ ] Cancel booking (within cancellation policy) + refund status
- [ ] Reschedule — optional

### 11. Profile & Settings
- [ ] Edit profile (name, photo, phone, email)
- [ ] Saved payment methods
- [ ] Favorite cinemas, watchlist
- [ ] Notification preferences
- [ ] Language (e.g., English, Amharic, Arabic…) & dark mode
- [ ] Help / FAQ / Contact support
- [ ] Terms, Privacy Policy
- [ ] Delete account

### 12. Notifications
- [ ] Booking confirmed
- [ ] Reminder before the show (e.g., 2 hours)
- [ ] New movie releases, promotions
- [ ] Cancellation / refund updates

### 13. Extra (nice-to-have)
- [ ] Reviews & ratings after watching
- [ ] Loyalty / rewards points
- [ ] Gift cards
- [ ] Group booking & invite friends
- [ ] Nearby cinemas with map and directions
- [ ] Offline-friendly caching of movie lists

### 14. Staff Mode (Ticket Scanner) — optional
- [ ] Staff login
- [ ] Camera QR scanner → validates ticket instantly
- [ ] Shows "Valid / Already used / Wrong show / Invalid"

---

## 🖥 Admin Dashboard Features

### 1. Authentication & Roles
- [ ] Secure login (email + password, optional 2FA)
- [ ] Role-based access control (Super Admin, Manager, Cashier, Scanner)
- [ ] Activity / audit logs (who changed what, when)

### 2. Dashboard Overview
- [ ] KPI cards: today's revenue, tickets sold, active shows, occupancy %
- [ ] Revenue chart (daily / weekly / monthly)
- [ ] Top movies, busiest showtimes
- [ ] Recent bookings list
- [ ] Alerts (failed payments, low-occupancy shows)

### 3. Movie Management
- [ ] Add / edit / delete movies
- [ ] Fields: title, synopsis, genre, language, duration, rating, release date, poster, banner, trailer URL, cast, crew
- [ ] Status: Coming Soon / Now Showing / Archived
- [ ] Bulk import (CSV) — optional
- [ ] Import from TMDB API — optional

### 4. Cinema & Hall Management
- [ ] Manage cinema branches (name, address, map location, contact, photos)
- [ ] Manage halls/screens (name, capacity, format 2D/3D/IMAX)
- [ ] **Visual seat-layout editor** (drag/click to design rows, aisles, VIP, couple seats, disabled seats)
- [ ] Seat category pricing per hall

### 5. Showtime Scheduling
- [ ] Create showtime: movie + hall + date + time + language + format
- [ ] Prevent overlapping shows in the same hall (auto-validate with cleaning buffer)
- [ ] Bulk / recurring schedule (e.g., repeat daily for 2 weeks)
- [ ] Edit / cancel showtime (auto-notify and refund affected customers)
- [ ] Calendar view

### 6. Pricing & Promotions
- [ ] Price by seat category, day of week, time (matinee/peak), format
- [ ] Coupons / promo codes (percentage, fixed, usage limit, expiry)
- [ ] Special offers (e.g., Tuesday discount, student discount)
- [ ] Banner / promotion manager for the app home screen

### 7. Booking & Ticket Management
- [ ] View, search, filter all bookings (by date, movie, status, user)
- [ ] Booking details + payment info
- [ ] Manual / walk-in booking (counter sales)
- [ ] Cancel / refund booking
- [ ] Resend ticket (email/SMS)
- [ ] QR ticket validation page
- [ ] Block / release specific seats manually

### 8. Customer Management
- [ ] Customer list with search
- [ ] Customer profile + booking history
- [ ] Block / unblock users
- [ ] Reviews moderation (approve / delete)

### 9. Food & Snacks Management (if enabled)
- [ ] Categories, items, prices, images, availability
- [ ] Food orders list and status (Pending → Ready → Delivered)

### 10. Payments & Finance
- [ ] Transaction list with statuses (Paid / Pending / Failed / Refunded)
- [ ] Refund management
- [ ] Revenue by movie, cinema, payment method
- [ ] Export to CSV / Excel / PDF

### 11. Reports & Analytics
- [ ] Sales report (daily, weekly, monthly, custom range)
- [ ] Occupancy report per show/hall
- [ ] Movie performance report
- [ ] Customer growth & retention
- [ ] Promo code usage report

### 12. Notifications & Communication
- [ ] Send push notifications (all users / segment)
- [ ] Email campaigns — optional
- [ ] In-app announcements

### 13. Staff Management
- [ ] Add / edit / deactivate staff accounts
- [ ] Assign roles & cinema branches
- [ ] Shift / activity logs

### 14. System Settings
- [ ] General: app name, logo, currency, timezone, tax %, service fee
- [ ] Booking rules: seat hold time, max seats per booking, cancellation window
- [ ] Payment gateway keys
- [ ] Email / SMS templates
- [ ] Terms & Privacy Policy editor
- [ ] Multi-language content management

---

## ⚙️ Backend API Features

- [ ] RESTful API with versioning (`/api/v1`)
- [ ] JWT authentication + refresh tokens
- [ ] Role-based authorization middleware
- [ ] Input validation (Zod / Joi)
- [ ] **Seat locking with TTL** (Redis) to prevent double booking
- [ ] **Database transactions** when confirming bookings
- [ ] Payment webhooks (verify signature, idempotent handling)
- [ ] Background jobs (BullMQ): release expired holds, send reminders, send emails
- [ ] WebSocket gateway for live seat updates
- [ ] QR code generation (signed token, not guessable)
- [ ] Rate limiting, CORS, Helmet, request logging
- [ ] Pagination, sorting, filtering on all list endpoints
- [ ] Centralized error handling + consistent response format
- [ ] Swagger / OpenAPI docs at `/api/docs`
- [ ] Database migrations + seed scripts

---

## 🗄 Database Design

### Main Tables

| Table | Key Fields |
|-------|-----------|
| `users` | id, name, email, phone, password_hash, role, avatar, is_verified, is_blocked, created_at |
| `cinemas` | id, name, address, city, latitude, longitude, phone, image |
| `halls` | id, cinema_id, name, format, total_seats, layout_json |
| `seats` | id, hall_id, row_label, seat_number, category (standard/premium/vip/couple), is_active |
| `movies` | id, title, synopsis, duration_min, genre, language, age_rating, release_date, poster_url, banner_url, trailer_url, status |
| `movie_cast` | id, movie_id, name, role, photo |
| `showtimes` | id, movie_id, hall_id, start_time, end_time, language, format, base_price, status |
| `showtime_prices` | id, showtime_id, seat_category, price |
| `bookings` | id, booking_code, user_id, showtime_id, total_amount, discount, status (pending/confirmed/cancelled/refunded/used), qr_token, created_at |
| `booking_seats` | id, booking_id, seat_id, showtime_id, price — **UNIQUE(showtime_id, seat_id)** |
| `payments` | id, booking_id, provider, transaction_ref, amount, currency, status, paid_at |
| `refunds` | id, payment_id, amount, reason, status |
| `coupons` | id, code, type, value, min_amount, usage_limit, used_count, valid_from, valid_to, is_active |
| `reviews` | id, user_id, movie_id, rating, comment, is_approved |
| `watchlist` | id, user_id, movie_id |
| `food_items` | id, name, category, price, image, is_available |
| `booking_food` | id, booking_id, food_item_id, quantity, price |
| `notifications` | id, user_id, title, body, type, is_read, created_at |
| `device_tokens` | id, user_id, fcm_token, platform |
| `promotions` | id, title, image, link, start_date, end_date, is_active |
| `audit_logs` | id, admin_id, action, entity, entity_id, meta_json, created_at |
| `settings` | key, value |

> ⚠️ The `UNIQUE(showtime_id, seat_id)` constraint is your last line of defense against double booking, so keep it even if you use Redis locks.

### Relationships (summary)
```
Cinema 1─* Hall 1─* Seat
Movie  1─* Showtime *─1 Hall
User   1─* Booking *─1 Showtime
Booking 1─* BookingSeat *─1 Seat
Booking 1─1 Payment 1─* Refund
```

---

## 🔌 API Endpoints

Base URL: `/api/v1`

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/register` | Register user |
| POST | `/auth/verify-otp` | Verify phone/email OTP |
| POST | `/auth/login` | Login |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/forgot-password` | Send reset link/OTP |
| POST | `/auth/reset-password` | Reset password |
| POST | `/auth/logout` | Logout |

### Movies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/movies?status=now_showing&genre=&q=` | List/search movies |
| GET | `/movies/:id` | Movie details |
| GET | `/movies/:id/showtimes?date=&cinemaId=` | Showtimes for a movie |
| POST | `/movies/:id/reviews` | Add review |
| POST/DELETE | `/movies/:id/watchlist` | Add/remove watchlist |

### Cinemas
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/cinemas` | List cinemas |
| GET | `/cinemas/:id` | Cinema details |

### Showtimes & Seats
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/showtimes/:id` | Showtime details |
| GET | `/showtimes/:id/seats` | Seat map with live status |
| POST | `/showtimes/:id/hold` | Hold selected seats (starts timer) |
| POST | `/showtimes/:id/release` | Release held seats |

### Bookings & Payments
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/bookings` | Create booking from held seats |
| POST | `/bookings/:id/pay` | Start payment (returns payment intent/URL) |
| POST | `/payments/webhook` | Payment provider webhook |
| GET | `/bookings/me` | My bookings |
| GET | `/bookings/:id` | Booking + ticket details |
| POST | `/bookings/:id/cancel` | Cancel booking |
| POST | `/coupons/validate` | Validate promo code |

### Ticket Validation (staff)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/tickets/validate` | Scan QR → mark as used |

### Profile & Notifications
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET/PUT | `/users/me` | View/update profile |
| POST | `/users/me/device-token` | Register FCM token |
| GET | `/notifications` | List notifications |

### Admin (all require admin role)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/admin/dashboard/stats` | KPI data |
| CRUD | `/admin/movies` | Manage movies |
| CRUD | `/admin/cinemas` | Manage cinemas |
| CRUD | `/admin/halls` | Manage halls + seat layout |
| CRUD | `/admin/showtimes` | Manage showtimes |
| CRUD | `/admin/coupons` | Manage coupons |
| CRUD | `/admin/promotions` | Manage banners |
| GET | `/admin/bookings` | All bookings |
| POST | `/admin/bookings/walk-in` | Counter sale |
| POST | `/admin/bookings/:id/refund` | Refund |
| GET | `/admin/users` | Customers |
| PATCH | `/admin/users/:id/block` | Block/unblock |
| CRUD | `/admin/staff` | Staff accounts |
| GET | `/admin/reports/sales` | Sales report |
| GET | `/admin/reports/occupancy` | Occupancy report |
| POST | `/admin/notifications/broadcast` | Send push |
| GET/PUT | `/admin/settings` | System settings |

---

## 🔄 Booking & Payment Flow

```
1. User selects showtime → opens seat map (GET /showtimes/:id/seats)
2. User taps seats → POST /showtimes/:id/hold
      └─ Backend locks seats in Redis (TTL = 5–10 min) and broadcasts via WebSocket
3. User reviews summary, applies coupon → POST /bookings (status = pending)
4. User pays → POST /bookings/:id/pay → payment provider
5. Provider calls POST /payments/webhook
      ├─ Success → DB transaction: confirm booking, insert booking_seats,
      │            generate QR token, send push + email/SMS
      └─ Failure/Timeout → release seats, mark booking cancelled
6. User sees E-Ticket with QR
7. At the cinema → staff scans QR → POST /tickets/validate → status = used
```

**Rules to remember**
- Never trust the client for prices. Always recompute on the server.
- Webhooks must be **idempotent** (same event twice must not create two bookings).
- A background job releases expired holds and unpaid bookings every minute.

---

## 📁 Folder Structure

```
cinetix/
├── README.md
├── docker-compose.yml
├── .github/workflows/          # CI/CD
│
├── backend/
│   ├── src/
│   │   ├── config/             # env, db, redis, payment, fcm
│   │   ├── modules/
│   │   │   ├── auth/
│   │   │   ├── users/
│   │   │   ├── movies/
│   │   │   ├── cinemas/
│   │   │   ├── halls/
│   │   │   ├── showtimes/
│   │   │   ├── seats/
│   │   │   ├── bookings/
│   │   │   ├── payments/
│   │   │   ├── coupons/
│   │   │   ├── notifications/
│   │   │   ├── reports/
│   │   │   └── admin/
│   │   ├── middleware/         # auth, roles, validate, errorHandler, rateLimit
│   │   ├── jobs/               # releaseExpiredHolds, sendReminders
│   │   ├── sockets/            # live seat updates
│   │   ├── utils/
│   │   └── app.ts / server.ts
│   ├── prisma/ (or migrations/)
│   ├── tests/
│   ├── .env.example
│   └── package.json
│
├── mobile/                     # Kotlin (Android) — Jetpack Compose
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/cinetix/app/
│   │   │   │   ├── core/           # theme, constants, utils, extensions
│   │   │   │   ├── data/
│   │   │   │   │   ├── remote/     # Retrofit services, DTOs, WebSocket client
│   │   │   │   │   ├── local/      # Room database, DataStore (tokens, settings)
│   │   │   │   │   └── repository/ # repository implementations
│   │   │   │   ├── domain/         # models, repository interfaces, use cases
│   │   │   │   ├── di/             # Hilt modules
│   │   │   │   ├── ui/
│   │   │   │   │   ├── navigation/
│   │   │   │   │   ├── components/ # reusable composables
│   │   │   │   │   ├── auth/
│   │   │   │   │   ├── home/
│   │   │   │   │   ├── moviedetails/
│   │   │   │   │   ├── showtimes/
│   │   │   │   │   ├── seatselection/
│   │   │   │   │   ├── checkout/
│   │   │   │   │   ├── tickets/
│   │   │   │   │   ├── profile/
│   │   │   │   │   └── notifications/
│   │   │   │   ├── service/        # FCM messaging service
│   │   │   │   └── MainActivity.kt
│   │   │   └── res/                # icons, strings, themes
│   │   ├── google-services.json
│   │   └── build.gradle.kts
│   ├── gradle/libs.versions.toml
│   └── build.gradle.kts
│
└── admin-dashboard/            # React + Vite
    ├── src/
    │   ├── api/
    │   ├── components/
    │   ├── features/
    │   │   ├── dashboard/
    │   │   ├── movies/
    │   │   ├── cinemas-halls/
    │   │   ├── showtimes/
    │   │   ├── bookings/
    │   │   ├── customers/
    │   │   ├── coupons/
    │   │   ├── reports/
    │   │   ├── staff/
    │   │   └── settings/
    │   ├── hooks/
    │   ├── routes/
    │   ├── store/
    │   └── main.tsx
    ├── .env.example
    └── package.json
```

---

## 🚀 Getting Started

### Prerequisites
- Node.js 20+
- PostgreSQL 15+ and Redis 7+ (or Docker)
- Android Studio (latest stable) with JDK 17 and Android SDK 34+
- A Firebase project (for push notifications)
- A payment gateway sandbox account

### 1. Clone
```bash
git clone https://github.com/<your-username>/cinetix.git
cd cinetix
```

### 2. Start database & Redis (Docker)
```bash
docker compose up -d postgres redis
```

### 3. Backend
```bash
cd backend
cp .env.example .env        # fill in values
npm install
npm run migrate             # create tables
npm run seed                # sample movies, cinemas, admin user
npm run dev                 # http://localhost:5000
```
API docs: `http://localhost:5000/api/docs`

### 4. Admin Dashboard
```bash
cd admin-dashboard
cp .env.example .env
npm install
npm run dev                 # http://localhost:5173
```
Default seeded admin (change immediately!):
```
email: admin@cinetix.com
password: Admin@12345
```

### 5. Mobile App (Kotlin)
1. Open the `mobile/` folder in **Android Studio** and let Gradle sync.
2. Put your Firebase `google-services.json` inside `mobile/app/`.
3. Add your keys to `mobile/local.properties` (see below).
4. Run on an emulator or a physical device, or from the terminal:
```bash
cd mobile
./gradlew installDebug
```
> For the Android emulator, use `http://10.0.2.2:5000` as the API base URL instead of `localhost`.
> For a physical phone, use your computer's local IP (e.g. `http://192.168.1.10:5000`) on the same Wi-Fi.

---

## 🔐 Environment Variables

### `backend/.env`
```env
NODE_ENV=development
PORT=5000

DATABASE_URL=postgresql://user:password@localhost:5432/cinetix
REDIS_URL=redis://localhost:6379

JWT_ACCESS_SECRET=change_me
JWT_REFRESH_SECRET=change_me_too
JWT_ACCESS_EXPIRES=15m
JWT_REFRESH_EXPIRES=7d

SEAT_HOLD_MINUTES=7
MAX_SEATS_PER_BOOKING=8

PAYMENT_PROVIDER=stripe
STRIPE_SECRET_KEY=sk_test_xxx
STRIPE_WEBHOOK_SECRET=whsec_xxx

FCM_PROJECT_ID=xxx
FCM_CLIENT_EMAIL=xxx
FCM_PRIVATE_KEY="xxx"

CLOUDINARY_URL=cloudinary://key:secret@cloud

SMTP_HOST=smtp.sendgrid.net
SMTP_USER=apikey
SMTP_PASS=xxx
SMS_API_KEY=xxx

QR_SIGNING_SECRET=long_random_string
CORS_ORIGINS=http://localhost:5173
```

### `admin-dashboard/.env`
```env
VITE_API_URL=http://localhost:5000/api/v1
```

### `mobile/local.properties` (read through `BuildConfig`)
```properties
API_BASE_URL=http://10.0.2.2:5000/api/v1/
WS_URL=ws://10.0.2.2:5000
STRIPE_PUBLISHABLE_KEY=pk_test_xxx
MAPS_API_KEY=xxx
```

> Never commit real `.env` files. Commit only `.env.example`.

---

## 👤 Author

**Your Name** — [GitHub](https://github.com/<your-username>) · [LinkedIn](https://linkedin.com/in/<your-profile>) · your@email.com

⭐ If this project helps you, give it a star!
