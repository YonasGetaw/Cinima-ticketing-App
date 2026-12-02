# 🎬 CineTix — Cinema Ticketing Platform

A complete cinema ticket booking system consisting of an **Android Mobile Application**, an **Admin Dashboard**, and a centralized **Backend REST API**.

CineTix simplifies cinema ticket booking by allowing customers to browse movies, select seats in real time, make payments, and receive QR-code tickets. Cinema administrators can manage movies, cinemas, halls, showtimes, bookings, staff, payments, and reports from a centralized dashboard.

## 📑 Table of Contents

1. [Project Overview](#-project-overview)
2. [Tech Stack](#-tech-stack)
3. [System Architecture](#-system-architecture)
4. [Mobile Application Features](#-mobile-application-features)
5. [Admin Dashboard Features](#-admin-dashboard-features)
6. [Backend API Features](#-backend-api-features)
7. [Database Design](#-database-design)
8. [API Endpoints](#-api-endpoints)
9. [Booking and Payment Flow](#-booking-and-payment-flow)
10. [Project Structure](#-project-structure)
11. [Getting Started](#-getting-started)
12. [Environment Variables](#-environment-variables)

---

## 🎯 Project Overview

### Problem Statement

Traditional cinema ticket booking systems often involve:

- Long queues at cinema ticket counters.
- Manual ticket management.
- Double-booked seats.
- Limited access to movie and showtime information.
- Lack of centralized sales and performance reports.

### Proposed Solution

CineTix provides a digital cinema management and ticket booking platform with two main applications:

**1. Customer Mobile Application**
- Browse available and upcoming movies.
- Select cinemas, showtimes, and seats.
- Book tickets and make online payments.
- Receive digital tickets with QR codes.
- Manage bookings and personal profiles.

**2. Admin Dashboard**
- Manage movies, cinemas, and halls.
- Create and schedule movie showtimes.
- Configure seat layouts and ticket prices.
- Manage customers, staff, and bookings.
- Monitor payments, revenue, and reports.

### User Roles

| Role | Platform | Responsibilities |
|---|---|---|
| Customer | Mobile App | Browse movies, book tickets, make payments |
| Cashier | Dashboard / Staff Mode | Sell walk-in tickets and manage counter sales |
| Ticket Scanner | Mobile App / Dashboard | Scan and validate QR tickets |
| Manager | Admin Dashboard | Manage cinema operations and view reports |
| Super Admin | Admin Dashboard | Full system administration |

---

## 🧰 Tech Stack

| Layer | Technology |
|---|---|
| Mobile Application | Kotlin |
| Mobile UI | Jetpack Compose |
| Admin Dashboard | React.js + Vite + TypeScript |
| Styling | Tailwind CSS + shadcn/ui |
| Backend | Node.js + Express.js + TypeScript |
| Database | PostgreSQL |
| Caching & Seat Locking | Redis |
| Authentication | JWT |
| Payment Gateway | Chapa |
| Push Notifications | Firebase Cloud Messaging |
| File Storage | Cloudinary / AWS S3 |
| Email Service | Nodemailer |
| Maps | Leaflet |
| Hosting | Railway / Vercel |

### Mobile Application Libraries

| Purpose | Technology |
|---|---|
| UI | Jetpack Compose + Material 3 |
| Architecture | MVVM + Clean Architecture |
| Dependency Injection | Hilt |
| Networking | Retrofit + OkHttp |
| Real-time Updates | WebSocket |
| Local Database | Room |
| Preferences | DataStore |
| Navigation | Navigation Compose |
| Image Loading | Coil |
| Video Playback | Media3 ExoPlayer |
| QR Generation | ZXing |
| QR Scanning | CameraX + ML Kit |
| Notifications | Firebase Cloud Messaging |
| Background Tasks | WorkManager |
| Asynchronous Operations | Kotlin Coroutines + Flow |
| Minimum Android Version | Android 7.0 (API 24) |

---

## 🏗 System Architecture

The system follows a centralized backend architecture where both the mobile application and admin dashboard communicate with a shared REST API.

```text
          CUSTOMER MOBILE APP
               (Kotlin)
                  |
                  |
             HTTPS / REST
             WebSocket
                  |
                  |
          +------------------+
          |                  |
          |   BACKEND API    |
          |  Node + Express  |
          |                  |
          +------------------+
             |      |      |
             |      |      |
       PostgreSQL  Redis  External
          DB       Cache   Services
                           |
                    +------+------+
                    |      |      |
                  Chapa   FCM   Cloudinary
                    |
                    |
             Payment Gateway


          ADMIN DASHBOARD
           (React + Vite)
                  |
                  |
             HTTPS / REST
                  |
             BACKEND API
```

### Architecture Components

- **Mobile Application:** Customer-facing Android application.
- **Admin Dashboard:** Web-based cinema management interface.
- **Backend API:** Handles authentication, business logic, booking operations, and integrations.
- **PostgreSQL:** Stores application data and relationships.
- **Redis:** Handles temporary seat reservations and caching.
- **External Services:** Payment processing, notifications, and file storage.

---

## 📱 Mobile Application Features

### 1. Onboarding & Authentication

- [ ] Splash screen and onboarding slides.
- [ ] User registration with email or phone number.
- [ ] OTP verification.
- [ ] Login and logout.
- [ ] Google authentication (optional).
- [ ] Forgot and reset password.
- [ ] Guest movie browsing.

### 2. Home Screen

- [ ] Featured movie banners.
- [ ] Now Showing and Coming Soon sections.
- [ ] Movie genres.
- [ ] Trending and top-rated movies.
- [ ] Pull-to-refresh.
- [ ] Loading indicators.

### 3. Movie Search & Filters

- [ ] Search by movie title, actor, or director.
- [ ] Filter by genre, language, rating, and format.
- [ ] Filter by date.
- [ ] Sort by popularity, release date, and rating.
- [ ] Recent searches.

### 4. Movie Details

- [ ] Movie poster and banner.
- [ ] Movie title and description.
- [ ] Duration and release date.
- [ ] Genre and language.
- [ ] Cast and crew information.
- [ ] Movie trailer.
- [ ] User ratings and reviews.
- [ ] Add to watchlist.
- [ ] Share movie.
- [ ] Book Now functionality.

### 5. Cinema & Showtime Selection

- [ ] Select city and cinema branch.
- [ ] Select booking date.
- [ ] View available showtimes.
- [ ] Display cinema halls.
- [ ] Display movie formats (2D, 3D, IMAX, VIP).
- [ ] Show available languages and subtitles.
- [ ] Display seat availability indicators.

### 6. Seat Selection ⭐

- [ ] Interactive cinema seat map.
- [ ] Rows and columns seat arrangement.
- [ ] Available, selected, booked, locked, and disabled seats.
- [ ] Standard, Premium, VIP, and Couple seats.
- [ ] Maximum seats per booking.
- [ ] Real-time seat availability.
- [ ] Temporary seat reservation timer.
- [ ] Automatic total price calculation.

### 7. Food & Snacks (Optional)

- [ ] Browse food and drinks.
- [ ] View product images and prices.
- [ ] Add items to cart.
- [ ] Select quantities.
- [ ] Pick up orders at the cinema counter.

### 8. Checkout & Payment

- [ ] Booking summary.
- [ ] Promo code and coupon support.
- [ ] Payment method selection.
- [ ] Mobile money and card payments.
- [ ] Tax and service fee calculation.
- [ ] Payment success and failure screens.
- [ ] Automatic seat release after payment timeout.

### 9. Electronic Ticket (E-Ticket)

- [ ] Generate QR-code tickets.
- [ ] Display booking ID.
- [ ] Download tickets as PDF or image.
- [ ] Offline ticket access.
- [ ] Share tickets.
- [ ] Email and SMS confirmation.

### 10. My Bookings

- [ ] Upcoming bookings.
- [ ] Past bookings.
- [ ] View ticket details.
- [ ] Cancel bookings according to policy.
- [ ] View refund status.
- [ ] Reschedule bookings (optional).

### 11. Profile & Settings

- [ ] Edit personal information.
- [ ] Update profile photo.
- [ ] Manage favorite cinemas.
- [ ] Manage watchlist.
- [ ] Notification preferences.
- [ ] Language settings.
- [ ] Dark mode.
- [ ] Help and support.
- [ ] Terms and privacy policy.
- [ ] Delete account.

### 12. Notifications

- [ ] Booking confirmation.
- [ ] Upcoming movie reminders.
- [ ] New movie releases.
- [ ] Promotional notifications.
- [ ] Cancellation and refund updates.

### 13. Additional Features

- [ ] Movie reviews and ratings.
- [ ] Loyalty and reward points.
- [ ] Gift cards.
- [ ] Group booking.
- [ ] Nearby cinema locations.
- [ ] Offline movie information caching.

### 14. Staff Mode (Optional)

- [ ] Staff authentication.
- [ ] QR-code ticket scanning.
- [ ] Validate ticket status.
- [ ] Detect already-used tickets.
- [ ] Detect invalid tickets.
- [ ] Verify correct movie and showtime.

---

## 🖥 Admin Dashboard Features

### 1. Authentication & Role Management

- [ ] Secure administrator login.
- [ ] Role-based access control.
- [ ] Super Admin, Manager, Cashier, and Scanner roles.
- [ ] Activity and audit logs.

### 2. Dashboard Overview

- [ ] Total revenue.
- [ ] Tickets sold.
- [ ] Active showtimes.
- [ ] Cinema occupancy percentage.
- [ ] Revenue charts.
- [ ] Top-performing movies.
- [ ] Recent bookings.
- [ ] Payment alerts.

### 3. Movie Management

- [ ] Add movies.
- [ ] Edit movie information.
- [ ] Delete movies.
- [ ] Manage movie posters and banners.
- [ ] Manage trailers.
- [ ] Manage cast and crew.
- [ ] Manage movie genres and languages.
- [ ] Manage release dates.
- [ ] Movie status management.
- [ ] CSV import (optional).
- [ ] TMDB integration (optional).

### 4. Cinema & Hall Management

- [ ] Add and manage cinema branches.
- [ ] Manage cinema addresses and locations.
- [ ] Add and manage halls.
- [ ] Configure hall capacity.
- [ ] Configure movie formats.
- [ ] Visual seat-layout editor.
- [ ] Drag-and-drop seat arrangement.
- [ ] Manage seat categories.
- [ ] Configure seat prices.

### 5. Showtime Scheduling

- [ ] Create movie showtimes.
- [ ] Assign movies to cinema halls.
- [ ] Configure dates and times.
- [ ] Prevent overlapping showtimes.
- [ ] Configure cleaning buffers.
- [ ] Create recurring schedules.
- [ ] Edit and cancel showtimes.
- [ ] Calendar-based scheduling.

### 6. Pricing & Promotions

- [ ] Configure seat category prices.
- [ ] Configure weekday and weekend pricing.
- [ ] Configure peak-hour pricing.
- [ ] Manage coupons and promo codes.
- [ ] Configure discounts.
- [ ] Manage promotional banners.
- [ ] Student discount support.

### 7. Booking & Ticket Management

- [ ] View all bookings.
- [ ] Search and filter bookings.
- [ ] View booking details.
- [ ] Manage walk-in bookings.
- [ ] Cancel bookings.
- [ ] Process refunds.
- [ ] Resend tickets.
- [ ] Validate QR tickets.
- [ ] Block and release seats.

### 8. Customer Management

- [ ] View customer lists.
- [ ] Search customers.
- [ ] View customer profiles.
- [ ] View booking history.
- [ ] Block and unblock customers.
- [ ] Moderate movie reviews.

### 9. Food & Snacks Management (Optional)

- [ ] Manage food categories.
- [ ] Add and edit food items.
- [ ] Manage prices and images.
- [ ] Manage product availability.
- [ ] Track food orders.
- [ ] Update order statuses.

### 10. Payments & Finance

- [ ] View all transactions.
- [ ] Track payment statuses.
- [ ] Manage refunds.
- [ ] Calculate cinema revenue.
- [ ] Revenue by movie.
- [ ] Revenue by cinema.
- [ ] Revenue by payment method.
- [ ] Export financial reports.

### 11. Reports & Analytics

- [ ] Daily sales reports.
- [ ] Weekly sales reports.
- [ ] Monthly sales reports.
- [ ] Custom date-range reports.
- [ ] Cinema occupancy reports.
- [ ] Movie performance reports.
- [ ] Customer growth reports.
- [ ] Coupon usage reports.

### 12. Notifications & Communication

- [ ] Send push notifications.
- [ ] Send notifications to all customers.
- [ ] Send targeted notifications.
- [ ] Manage in-app announcements.
- [ ] Email campaigns (optional).

### 13. Staff Management

- [ ] Add staff accounts.
- [ ] Edit staff accounts.
- [ ] Deactivate staff accounts.
- [ ] Assign staff roles.
- [ ] Assign cinema branches.
- [ ] Track staff activity.

### 14. System Settings

- [ ] Configure application name and logo.
- [ ] Configure currency and timezone.
- [ ] Configure tax and service fees.
- [ ] Configure seat reservation duration.
- [ ] Configure maximum seats per booking.
- [ ] Configure cancellation policies.
- [ ] Configure payment gateway.
- [ ] Manage email and SMS templates.
- [ ] Manage terms and privacy policies.
- [ ] Manage multilingual content.

---

## ⚙️ Backend API Features

- [ ] RESTful API architecture.
- [ ] API versioning (`/api/v1`).
- [ ] JWT authentication.
- [ ] Access and refresh tokens.
- [ ] Role-based authorization.
- [ ] Input validation using Zod or Joi.
- [ ] Redis-based temporary seat locking.
- [ ] Database transactions for bookings.
- [ ] Payment gateway integration.
- [ ] Payment webhook verification.
- [ ] Idempotent payment processing.
- [ ] Background jobs using BullMQ.
- [ ] Automatic expired seat release.
- [ ] WebSocket real-time seat updates.
- [ ] Secure QR-code generation.
- [ ] API rate limiting.
- [ ] CORS configuration.
- [ ] Helmet security middleware.
- [ ] Request logging.
- [ ] Pagination, filtering, and sorting.
- [ ] Centralized error handling.
- [ ] Swagger / OpenAPI documentation.
- [ ] Database migrations and seed scripts.

---

## 🗄 Database Design

### Main Database Tables

| Table | Description |
|---|---|
| `users` | Customer and staff accounts |
| `cinemas` | Cinema branches and locations |
| `halls` | Cinema halls and screen information |
| `seats` | Hall seat configurations |
| `movies` | Movie information |
| `movie_cast` | Movie cast and crew |
| `showtimes` | Scheduled movie screenings |
| `showtime_prices` | Showtime seat pricing |
| `bookings` | Customer booking records |
| `booking_seats` | Seats associated with bookings |
| `payments` | Payment transactions |
| `refunds` | Refund records |
| `coupons` | Promotional codes and discounts |
| `reviews` | Customer movie reviews |
| `watchlist` | Customer favorite movies |
| `food_items` | Food and beverage products |
| `booking_food` | Food items associated with bookings |
| `notifications` | Customer notifications |
| `device_tokens` | Firebase device tokens |
| `promotions` | Promotional banners |
| `audit_logs` | Administrative activity records |
| `settings` | Application configuration |

### Database Relationships

```text
Cinema
  |
  | 1-to-Many
  |
  v
Halls
  |
  | 1-to-Many
  |
  v
Seats


Movie
  |
  | 1-to-Many
  |
  v
Showtimes
  |
  | Many-to-1
  |
  v
Halls


User
  |
  | 1-to-Many
  |
  v
Bookings
  |
  | 1-to-Many
  |
  v
Booking Seats
  |
  | Many-to-1
  |
  v
Seats


Booking
  |
  | 1-to-1
  |
  v
Payment
  |
  | 1-to-Many
  |
  v
Refunds
```

### Important Database Constraint

To prevent double booking, the `booking_seats` table must enforce:

```sql
UNIQUE (showtime_id, seat_id)
```

This database constraint provides an important final protection against duplicate seat reservations, even when Redis is used for temporary seat locking.

---

## 🔌 API Endpoints

**Base URL:** `/api/v1`

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register user |
| POST | `/auth/verify-otp` | Verify OTP |
| POST | `/auth/login` | Login |
| POST | `/auth/refresh` | Refresh access token |
| POST | `/auth/forgot-password` | Request password reset |
| POST | `/auth/reset-password` | Reset password |
| POST | `/auth/logout` | Logout |

### Movies

| Method | Endpoint | Description |
|---|---|---|
| GET | `/movies` | List and search movies |
| GET | `/movies/:id` | Get movie details |
| GET | `/movies/:id/showtimes` | Get movie showtimes |
| POST | `/movies/:id/reviews` | Add movie review |
| POST | `/movies/:id/watchlist` | Add to watchlist |
| DELETE | `/movies/:id/watchlist` | Remove from watchlist |

### Cinemas

| Method | Endpoint | Description |
|---|---|---|
| GET | `/cinemas` | List cinemas |
| GET | `/cinemas/:id` | Get cinema details |

### Showtimes & Seats

| Method | Endpoint | Description |
|---|---|---|
| GET | `/showtimes/:id` | Get showtime details |
| GET | `/showtimes/:id/seats` | Get seat map |
| POST | `/showtimes/:id/hold` | Temporarily hold seats |
| POST | `/showtimes/:id/release` | Release held seats |

### Bookings & Payments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/bookings` | Create booking |
| POST | `/bookings/:id/pay` | Initiate payment |
| POST | `/payments/webhook` | Handle payment webhook |
| GET | `/bookings/me` | Get customer bookings |
| GET | `/bookings/:id` | Get booking details |
| POST | `/bookings/:id/cancel` | Cancel booking |
| POST | `/coupons/validate` | Validate coupon |

### Ticket Validation

| Method | Endpoint | Description |
|---|---|---|
| POST | `/tickets/validate` | Validate QR ticket |

### Profile & Notifications

| Method | Endpoint | Description |
|---|---|---|
| GET | `/users/me` | Get profile |
| PUT | `/users/me` | Update profile |
| POST | `/users/me/device-token` | Register FCM token |
| GET | `/notifications` | Get notifications |

### Admin Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/admin/dashboard/stats` | Dashboard statistics |
| CRUD | `/admin/movies` | Manage movies |
| CRUD | `/admin/cinemas` | Manage cinemas |
| CRUD | `/admin/halls` | Manage halls |
| CRUD | `/admin/showtimes` | Manage showtimes |
| CRUD | `/admin/coupons` | Manage coupons |
| CRUD | `/admin/promotions` | Manage promotions |
| GET | `/admin/bookings` | View all bookings |
| POST | `/admin/bookings/walk-in` | Create walk-in booking |
| POST | `/admin/bookings/:id/refund` | Process refund |
| GET | `/admin/users` | Manage customers |
| PATCH | `/admin/users/:id/block` | Block or unblock user |
| CRUD | `/admin/staff` | Manage staff |
| GET | `/admin/reports/sales` | Sales reports |
| GET | `/admin/reports/occupancy` | Occupancy reports |
| POST | `/admin/notifications/broadcast` | Send notifications |
| GET / PUT | `/admin/settings` | Manage system settings |

---

## 🔄 Booking and Payment Flow

The booking process uses temporary seat locking to prevent multiple customers from booking the same seats.

```text
1. Customer selects a movie and showtime.
                  |
                  v
2. Customer views available seats.
                  |
                  v
3. Customer selects seats.
                  |
                  v
4. Backend temporarily locks seats
   using Redis (5–10 minutes).
                  |
                  v
5. Customer reviews booking details.
                  |
                  v
6. Customer proceeds to payment.
                  |
                  v
7. Payment gateway processes transaction.
                  |
          +-------+-------+
          |               |
       SUCCESS           FAILURE
          |               |
          v               v
   Confirm Booking    Release Seats
          |               |
          v               v
   Generate QR Code  Cancel Booking
          |
          v
   Send Confirmation
          |
          v
   Customer Receives E-Ticket
          |
          v
   Cinema Staff Scans QR Code
          |
          v
   Validate Ticket and Mark as Used
```

---

## 🛣️ Development Roadmap

- [ ] Phase 1 — Project initialization and architecture.
- [ ] Phase 2 — Database design and backend configuration.
- [ ] Phase 3 — Authentication and authorization.
- [ ] Phase 4 — Movie and cinema management.
- [ ] Phase 5 — Showtime and seat management.
- [ ] Phase 6 — Customer mobile application.
- [ ] Phase 7 — Admin dashboard.
- [ ] Phase 8 — Booking and payment integration.
- [ ] Phase 9 — QR ticket generation and validation.
- [ ] Phase 10 — Notifications and reporting.
- [ ] Phase 11 — Testing and security improvements.
- [ ] Phase 12 — Deployment.

---
