package com.example.cinetix.data.repository

import com.example.cinetix.core.components.SeatItem
import com.example.cinetix.core.components.SeatStatus
import com.example.cinetix.domain.model.Booking
import com.example.cinetix.domain.model.Cinema
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.NotificationItem
import com.example.cinetix.domain.model.PaymentType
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
        fullName = "Abebe Bikila",
        phoneOrEmail = "+251 911 234 567",
        rewardPoints = 240
    )

    val sampleMovies = listOf(
        Movie(
            id = "m_1",
            title = "Chala Mewa",
            titleAmharic = "ጫላ መዋ",
            genre = "Ethiopian Drama",
            category = "Ethiopian",
            rating = 4.9,
            durationMinutes = 125,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "A powerful drama set in Addis Ababa portraying life choices, family devotion, and triumph against unexpected odds.",
            director = "Ermias Tadesse",
            cast = listOf("Girum Ermias", "Mahder Assefa", "Solomon Bogale"),
            posterUrl = "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=500",
            backdropUrl = "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1000",
            isFeatured = true,
            isFavorite = true
        ),
        Movie(
            id = "m_2",
            title = "YeEwunet Neger",
            titleAmharic = "የእውነት ነገር",
            genre = "Romance & Comedy",
            category = "Ethiopian",
            rating = 4.7,
            durationMinutes = 110,
            releaseYear = 2025,
            language = "Amharic",
            synopsis = "A heartwarming romantic comedy about two young entrepreneurs navigating modern love and business in Kazanchis.",
            director = "Alemayehu Tilahun",
            cast = listOf("Sayat Demissie", "Hana Yohannes"),
            posterUrl = "https://images.unsplash.com/photo-1478720568477-152d9b164e26?w=500",
            backdropUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=1000",
            isFeatured = true
        ),
        Movie(
            id = "m_3",
            title = "Gladiator II",
            genre = "Action / History",
            category = "Hollywood",
            rating = 4.8,
            durationMinutes = 148,
            releaseYear = 2024,
            language = "English",
            synopsis = "Years after witnessing the death of Maximus at the hands of his uncle, Lucius must enter the Colosseum to restore glory to Rome.",
            director = "Ridley Scott",
            cast = listOf("Paul Mescal", "Pedro Pascal", "Denzel Washington"),
            posterUrl = "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=500",
            backdropUrl = "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=1000",
            isFeatured = true
        ),
        Movie(
            id = "m_4",
            title = "Avengers: Secret Wars",
            genre = "Sci-Fi / Action",
            category = "Action",
            rating = 4.9,
            durationMinutes = 165,
            releaseYear = 2026,
            language = "English",
            synopsis = "Earth's mightiest heroes clash across multiversal realities in an epic battle to protect the universe.",
            director = "Russo Brothers",
            cast = listOf("Robert Downey Jr.", "Chris Evans", "Tom Holland"),
            posterUrl = "https://images.unsplash.com/photo-1607604276583-eef5d076aa5f?w=500",
            backdropUrl = "https://images.unsplash.com/photo-1574267432553-4b4628081c31?w=1000"
        ),
        Movie(
            id = "m_5",
            title = "Pathaan 2",
            genre = "Thriller / Action",
            category = "Bollywood",
            rating = 4.6,
            durationMinutes = 140,
            releaseYear = 2025,
            language = "Hindi",
            synopsis = "RAW agent Pathaan returns for a high-stakes mission spanning global terror networks.",
            director = "Siddharth Anand",
            cast = listOf("Shah Rukh Khan", "Deepika Padukone"),
            posterUrl = "https://images.unsplash.com/photo-1518173946687-a4c8a383392e?w=500",
            backdropUrl = "https://images.unsplash.com/photo-1517604931442-7e0c8ed2963c?w=1000"
        )
    )

    val sampleCinemas = listOf(
        Cinema("c_1", "Bole Century Cinema", "Bole", "Century Mall 4th Floor, Bole Road", listOf("Standard", "VIP 3D")),
        Cinema("c_2", "Kazanchis Multiplex", "Kazanchis", "Kazanchis Commercial Center", listOf("IMAX 2D", "Standard")),
        Cinema("c_3", "Piassa Cinema Hall", "Piassa", "Churchill Avenue, Piassa", listOf("Standard"))
    )

    val sampleShowtimes = listOf(
        Showtime("st_1", "m_1", "c_1", "Today", "14:30", "Hall 1", "VIP 3D", 250.0),
        Showtime("st_2", "m_1", "c_1", "Today", "17:30", "Hall 1", "VIP 3D", 250.0),
        Showtime("st_3", "m_1", "c_1", "Today", "20:00", "Hall 2", "Standard", 200.0),
        Showtime("st_4", "m_2", "c_2", "Today", "15:00", "IMAX Screen", "IMAX 2D", 300.0),
        Showtime("st_5", "m_3", "c_1", "Today", "18:00", "Hall 3", "3D", 280.0)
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
            movieTitle = "Chala Mewa (ጫላ መዋ)",
            cinemaName = "Bole Century Cinema — Hall 1",
            date = "Today",
            time = "17:30",
            seatsSummary = "Seats: C4, C5",
            totalPriceEtb = 500.0,
            qrCodeData = "CINETIX-TICKET-CTX-84921-BOLE-C4C5"
        )
    )

    val sampleNotifications = listOf(
        NotificationItem("n_1", "Booking Confirmed!", "Your ticket for Chala Mewa at Bole Century Cinema is ready.", "10 mins ago", false),
        NotificationItem("n_2", "20% Off Telebirr Tuesday", "Book any Ethiopian movie ticket with Telebirr and get instant cashback.", "1 hour ago", false),
        NotificationItem("n_3", "New Release Alert", "Avengers: Secret Wars advance booking is now open!", "1 day ago", true)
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
                val price = if (r == "E") 350.0 else 250.0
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
