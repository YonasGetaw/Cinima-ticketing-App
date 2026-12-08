package com.example.cinetix.data.repository

import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.components.SeatStatus
import com.example.cinetix.domain.model.Booking
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PaymentType
import com.example.cinetix.domain.model.PopularCinema
import com.example.cinetix.domain.model.Showtime
import com.example.cinetix.domain.model.Snack
import com.example.cinetix.domain.model.SnackOrderItem
import com.example.cinetix.domain.model.Ticket
import com.example.cinetix.domain.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

object MockDataRepository {

    val sampleUser = User(
        id = "usr_001",
        fullName = "Dawit Mekonnen",
        phoneOrEmail = "+251 911 234 567",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=400",
        rewardPoints = 240
    )

    val heroSlides = listOf(
        Movie(
            id = "m_1",
            title = "Yegna Guzo",
            titleAmharic = "የኛ ጉዞ",
            genre = "Adventure",
            category = "Ethiopian Movies",
            rating = 4.9,
            durationMinutes = 134,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "An inspiring journey across Ethiopia's breathtaking landscapes, capturing human resilience, ancient heritage, and friendship.",
            director = "Ermias Tadesse",
            cast = listOf("Girum Ermias", "Mahder Assefa", "Solomon Bogale"),
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600",
            backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1000",
            isFeatured = true,
            isFavorite = true
        ),
        Movie(
            id = "m_2",
            title = "Semayawi",
            titleAmharic = "ሰማያዊ",
            genre = "Action",
            category = "Ethiopian Movies",
            rating = 4.8,
            durationMinutes = 125,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "A high-octane action thriller set in the heart of Addis Ababa following an undercover officer on a perilous mission.",
            director = "Alemayehu Tilahun",
            cast = listOf("Sayat Demissie", "Hana Yohannes"),
            posterUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=600",
            backdropUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=1000",
            isFeatured = true
        ),
        Movie(
            id = "m_3",
            title = "Taza",
            titleAmharic = "ታዛ",
            genre = "Drama",
            category = "Ethiopian Movies",
            rating = 4.7,
            durationMinutes = 118,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "A heartwarming tale of family bonds, traditional coffee ceremonies, and urban romance in Kazanchis.",
            director = "Surafel Fitsum",
            cast = listOf("Meseret Mebrate", "Kaleb Daniel"),
            posterUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=600",
            backdropUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=1000",
            isFeatured = true
        )
    )

    val sampleMovies = listOf(
        heroSlides[0],
        heroSlides[2],
        heroSlides[1],
        Movie(
            id = "m_4",
            title = "Solaris Horizon",
            genre = "Action",
            category = "Hollywood",
            rating = 4.6,
            durationMinutes = 148,
            releaseYear = 2025,
            language = "English",
            synopsis = "An epic interstellar mission to rescue a lost deep-space expedition near a dying star.",
            director = "Ridley Scott",
            cast = listOf("Paul Mescal", "Pedro Pascal", "Denzel Washington"),
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=600",
            backdropUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1000"
        )
    )

    val comingSoonMovies = listOf(
        ComingSoonMovie(
            id = "cs_1",
            title = "Lions of Adwa",
            titleAmharic = "የአድዋ አንበሶች",
            openingDate = "Opens Dec 18",
            posterUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600"
        ),
        ComingSoonMovie(
            id = "cs_2",
            title = "Buna Time",
            titleAmharic = "የቡና ሰዓት",
            openingDate = "Opens Dec 24",
            posterUrl = "https://images.unsplash.com/photo-1514432324607-a09d9b4aefdd?w=600"
        ),
        ComingSoonMovie(
            id = "cs_3",
            title = "Saffron Nights",
            openingDate = "Opens Jan 02",
            posterUrl = "https://images.unsplash.com/photo-1485846234645-a62644f84728?w=600"
        )
    )

    val popularCinemas = listOf(
        PopularCinema(
            id = "pc_1",
            name = "Edna Mall Cinema",
            location = "Bole, Addis Ababa",
            startingPriceEtb = 200.0,
            imageUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=600",
            showtimes = listOf("14:30", "17:45", "20:30")
        ),
        PopularCinema(
            id = "pc_2",
            name = "Century Cinema",
            location = "Kazanchis · Gurd Shola",
            startingPriceEtb = 220.0,
            imageUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=600",
            showtimes = listOf("15:00", "18:15", "21:00")
        ),
        PopularCinema(
            id = "pc_3",
            name = "Empire Cinema",
            location = "Piassa, Addis Ababa",
            startingPriceEtb = 150.0,
            imageUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600",
            showtimes = listOf("13:30", "16:30", "19:30")
        )
    )

    val sampleCinemas = listOf(
        Cinema("c_1", "Edna Mall Cinema", "Bole", "Bole Road, Edna Mall 3rd Floor", listOf("Standard", "VIP 3D")),
        Cinema("c_2", "Century Cinema", "Kazanchis", "Kazanchis Gurd Shola Commercial Center", listOf("IMAX 2D", "Standard")),
        Cinema("c_3", "Empire Cinema", "Piassa", "Churchill Avenue, Piassa", listOf("Standard"))
    )

    val sampleShowtimes = listOf(
        Showtime("st_1", "m_1", "c_1", "Today", "14:30", "Hall 1", "VIP 3D", 200.0),
        Showtime("st_2", "m_1", "c_1", "Today", "17:45", "Hall 1", "VIP 3D", 200.0),
        Showtime("st_3", "m_1", "c_1", "Today", "20:30", "Hall 2", "Standard", 200.0),
        Showtime("st_4", "m_2", "c_2", "Today", "15:00", "IMAX Screen", "IMAX 2D", 220.0),
        Showtime("st_5", "m_3", "c_1", "Today", "18:00", "Hall 3", "3D", 200.0)
    )

    val sampleSnacks = listOf(
        Snack("s_1", "Fresh Golden Popcorn (Large)", "Popcorn", 120.0, "https://images.unsplash.com/photo-1578849278619-e73505e9610f?w=400", "Warm, freshly buttered cinema popcorn."),
        Snack("s_2", "Telebirr Special Combo", "Combos", 220.0, "https://images.unsplash.com/photo-1585647347483-22b66260dfff?w=400", "1 Large Popcorn + 2 Soft Drinks (500ml)."),
        Snack("s_3", "Coca-Cola Zero (500ml)", "Beverages", 50.0, "https://images.unsplash.com/photo-1622483767028-3f66f32aef97?w=400", "Ice-cold refreshing Coca-Cola."),
        Snack("s_4", "Loaded Cheese Nachos", "Sweets", 150.0, "https://images.unsplash.com/photo-1513456852971-30c0b8199d4d?w=400", "Crispy tortilla chips with warm jalapeño cheese dip.")
    )

    val sampleTickets = listOf(
        Ticket(
            id = "tkt_101",
            bookingReference = "CTX-84921",
            movieTitle = "Yegna Guzo (የኛ ጉዞ)",
            cinemaName = "Edna Mall Cinema — Hall 1",
            date = "Today",
            time = "17:45",
            seatsSummary = "Seats: C4, C5",
            totalPriceEtb = 400.0,
            qrCodeData = "CINETIX-TICKET-CTX-84921-BOLE-C4C5"
        )
    )

    val sampleNotifications = listOf(
        NotificationItem("n_1", "Booking Confirmed!", "Your ticket for Yegna Guzo at Edna Mall Cinema is ready.", "10 mins ago", false, com.example.cinetix.navigation.NavRoutes.TICKETS),
        NotificationItem("n_2", "20% Off Telebirr Tuesday", "Book any Ethiopian movie ticket with Telebirr and get instant cashback.", "1 hour ago", false, com.example.cinetix.navigation.NavRoutes.HOME),
        NotificationItem("n_3", "New Release Alert", "Lions of Adwa advance booking is now open!", "1 day ago", true, com.example.cinetix.navigation.NavRoutes.HOME)
    )

    fun getSeatsForShowtime(showtimeId: String): List<SeatItem> {
        val seats = mutableListOf<SeatItem>()
        val rows = listOf("A", "B", "C", "D", "E")
        for (r in rows) {
            for (num in 1..8) {
                val seatId = "$r$num"
                val status = when {
                    seatId in listOf("A3", "B5", "D2", "E7") -> SeatStatus.RESERVED
                    r == "E" -> SeatStatus.VIP
                    else -> SeatStatus.AVAILABLE
                }
                val price = if (r == "E") 300.0 else 200.0
                seats.add(SeatItem(seatId, r, num, status, price))
            }
        }
        return seats
    }

    private val _userBookings = MutableStateFlow<List<Booking>>(emptyList())
    val userBookings: StateFlow<List<Booking>> = _userBookings

    fun addBooking(booking: Booking) {
        _userBookings.value = listOf(booking) + _userBookings.value
    }
}
