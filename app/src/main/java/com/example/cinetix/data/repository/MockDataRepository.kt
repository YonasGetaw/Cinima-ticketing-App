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
        avatarUrl = "https://lh3.googleusercontent.com/aida/ALJJyrAVma0mP2l59HITAuh_XjucGOjChKEKAUI348f2th6Sixt6oeqN0PHUF4jK4vGZ48SIlad0qnt1puf81sthgQLLxoCb77ZmHBq99tUkYqEjiaEXBS5OgaTKYurVxttymzIKHxtXPPhIM4CkzbdNShGZl47CUjBpbvyMtgtJKwm8ymUwAAvg28wJYFgs6W2xzXipZLsoCobCc7wCzhklSfoEofeqikWHPttSz_4RaxcidCsUQ0nWBw",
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
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrD55wwTrMG_s08jkBCveFTmXkmSU1AZg3bPIdncsGi75KS9RIZAT02K3N44SLQi5EGpnMbaqPT0dYThBGOZ5O3zZgF_lZrslOHYakR0Rcji1NCtuSNl2pvr5ftS2lJbFc_NcumGHvu7dvBD-Hu9Bgcz1y3Q8Q9dM0FCNZmbaV81CYW9WjD1Zj1reIgy8lwEB180mI-qKh4SOcaO21HnXYoAsgpW4nyD-oIIxZBuI5ePEhhkraDCfuid6_iH",
            backdropUrl = "https://lh3.googleusercontent.com/aida/ALJJyrD0egGQOd6BOQyn8YkO8yOoE3hZAalA-MyeLPUdvvLX-5wG3vGFRrbSoDqa7ZA2ObqwGSXO0kESWfoJCerZRcptZYZ7JL0HRbdnXc_5bCouTLkD9flTA8STQMsvMvkmHBpx1S0gCc7PR13z8jP6mBv1p6dyWHgxzEwGL-YJuE3LN94OuEuX3Wr6wM7P3UtF3IzYY1AwrN5SEv0Yi8oY1MU95t4hKpTGd_Yh883AgdqTbv9U7J9DUqqnSu8",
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
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCP1mHdf5DIz8LlIHlNWdjLRGRy5fKe9-U2DuxybWbTL18CnPhESXILdbIyoRMk5U4Ro4oG9Nk2acrF-KL2Ofzv6sj8I02N2k7qWvi1mfJOfKJQ3s4hLQRcOzAm0Pjxt_dgu9irli7yip0iIH8dz3tdYrLdIBVuGX4_bUld4e55leSEpaRsR6QtRhqMwHC5AjdU86ku04lzNgi4hyVBBwfTxt_kyJdLV9MIUgKtwgKe0gQ88nf4mQfHnzk",
            backdropUrl = "https://lh3.googleusercontent.com/aida/ALJJyrCP1mHdf5DIz8LlIHlNWdjLRGRy5fKe9-U2DuxybWbTL18CnPhESXILdbIyoRMk5U4Ro4oG9Nk2acrF-KL2Ofzv6sj8I02N2k7qWvi1mfJOfKJQ3s4hLQRcOzAm0Pjxt_dgu9irli7yip0iIH8dz3tdYrLdIBVuGX4_bUld4e55leSEpaRsR6QtRhqMwHC5AjdU86ku04lzNgi4hyVBBwfTxt_kyJdLV9MIUgKtwgKe0gQ88nf4mQfHnzk",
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
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrB7QLVD30ogned1HrAvjI-cm3qWHdWlBTUVvyCWksdKIky5-Us7xyTo6GrWEWXrsqUGLFj4hLXbtBR9dKz1q0y3c0-2NqB20DekZWbulbeDEQ4vKHKLCLxzJeZKc81inQDL_uSpp5vA80g2XM7rnhfm6ju3ha6HhBzml_Uf28owDqGnxyG97KUNukFZcAcEOXD08xWsOrEMOemk09cwn96lud08LxnYC3E_Z7DZnMDh1Y3Z-yiB",
            backdropUrl = "https://lh3.googleusercontent.com/aida/ALJJyrB7QLVD30ogned1HrAvjI-cm3qWHdWlBTUVvyCWksdKIky5-Us7xyTo6GrWEWXrsqUGLFj4hLXbtBR9dKz1q0y3c0-2NqB20DekZWbulbeDEQ4vKHKLCLxzJeZKc81inQDL_uSpp5vA80g2XM7rnhfm6ju3ha6HhBzml_Uf28owDqGnxyG97KUNukFZcAcEOXD08xWsOrEMOemk09cwn96lud08LxnYC3E_Z7DZnMDh1Y3Z-yiB",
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
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrAtjzGpT_KmCehtDdF0wfONoFxwJbdZYwNfBm3whhYJsSLXqVzKzH8LLPwenI1Ojh42hhEC-NmD1kVGMwMI464ddtF30WMsxp43omzYL5VqUsj1m7WR809Nt-RpfVUlDxDypqn4WxcKzRCZt8VjyZhrawKGWRSrzdKxS2PkL8XWbePoV1zxtW_sSi6xV9fw3uLEdo73tEF0dhcjf6lKzlWua7e5vYyNkhtFP0DLTXA9cxuoEwV3kagDhCWLkGY",
            backdropUrl = "https://lh3.googleusercontent.com/aida/ALJJyrAtjzGpT_KmCehtDdF0wfONoFxwJbdZYwNfBm3whhYJsSLXqVzKzH8LLPwenI1Ojh42hhEC-NmD1kVGMwMI464ddtF30WMsxp43omzYL5VqUsj1m7WR809Nt-RpfVUlDxDypqn4WxcKzRCZt8VjyZhrawKGWRSrzdKxS2PkL8XWbePoV1zxtW_sSi6xV9fw3uLEdo73tEF0dhcjf6lKzlWua7e5vYyNkhtFP0DLTXA9cxuoEwV3kagDhCWLkGY"
        )
    )

    val comingSoonMovies = listOf(
        ComingSoonMovie(
            id = "cs_1",
            title = "Lions of Adwa",
            titleAmharic = "የአድዋ አንበሶች",
            openingDate = "Opens Dec 18",
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrAqGWy200mSkxMwANBG1ZOo5WUWUCje4y8z1aI2N3E4T8O1T5X4gPkze-d9kjqtjm4UYr7bNnlRdvXl3NAiWU57j1t4s_47KIH6q31_TxWzidPvo69G7St-w0d587AJtJhv0bNIEtkEvJsdp5YEIx-iNtNPVceAT4Xeg-IRJN-qEc6CDT2MMO66xKB5kLay_qacSmC5lFpDbuchmLpELx6j5dBe00zqCI4_0sWQGmUVoefJ011GIn0rBcidEYg"
        ),
        ComingSoonMovie(
            id = "cs_2",
            title = "Buna Time",
            titleAmharic = "የቡና ሰዓት",
            openingDate = "Opens Dec 24",
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrA_bFRD4Hbru3NgIcBGNY-An_S_QoxCOjMaRrb5DOS5EyX1Y5060SJ4unsHNE2NypC7ya0EKmC0K_k_AqigF9AWRo5ex1Pgwe_fehPtxHZPkXPnV3VO42wtOtW7GeMSShbTHsdYQw5QrzDUkZsAOWeX73-y_Gj5w7bQvecD8xgxHGUmd3q11GQ3PGO6HOnqo0QCI9YhaWqVPJdUR4dNX_Dx23fPkZzYuHIY7XJuETDjmoRg8f5o4dL-5_i2Iwo"
        ),
        ComingSoonMovie(
            id = "cs_3",
            title = "Saffron Nights",
            openingDate = "Opens Jan 02",
            posterUrl = "https://lh3.googleusercontent.com/aida/ALJJyrC_AaZtSurQmp-P_FeG7KCrxfjEuBjXtaeAsMu5Cg2HmINfLbwU8YRGIfuTHPmyGpZzSjHBVPPCMY2ePbmAZLnO0_PFkA0wh7NzFE5JwhVrNGlte5-CJ4rtoDABr2WnvLHQY4anKBm3X8XdohyoqUBCxdkOqSPku-tUho9NxB5P5RI4aPdN8iS3FOikPClWq3iDi-ocm9UC0fDepVdOKTF4ltVS10ePmlF-zgAcOm4d4YGf7aj3Gp2lEN04k7GwGg"
        )
    )

    val popularCinemas = listOf(
        PopularCinema(
            id = "pc_1",
            name = "Edna Mall Cinema",
            location = "Bole, Addis Ababa",
            startingPriceEtb = 200.0,
            imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrBWUXeQQg4Sdepj61gHFRuSIn_uAxZn3x22WxVfQNEzyZl_NPZeNMR_vwbqZMD1m06DS3EGhxxHpnaMfff_KihdGRx0PO2k2QY18p5_x_S4tiAetw-0WWCXJyTp2KOY9llXcr4c_Zzi6PnycU-KqPg_fajXOz9lJw0P5qVVcwwGWvsnrbSqSeMtscnu5UeKG1UU8dWMNCqm_GfCR8dQ7fgmpVMDrGO7BJW038IkH4NCJKRdl1yL-jsq8mms",
            showtimes = listOf("14:30", "17:45", "20:30")
        ),
        PopularCinema(
            id = "pc_2",
            name = "Century Cinema",
            location = "Kazanchis · Gurd Shola",
            startingPriceEtb = 220.0,
            imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrC6tqywtrLxxgU1C3qTLHNtfFz__zSuxs133IqU3pGC-DG9JTjpCy8R0w8Yidd9_I0dn0u5B6agGqeGooK_qtuApxNowiaKvXewwOkzww7qYDmdn2pzMgHKpdaO5GpOsQ4Vjz3t436O4Ezu4xrag8PFZrqzZ0GkiRXfadW2LDl3qIJAxwdQygURauB0IkLmD9IbwImCBTaY-jU3cJaLCgqHJERkf5DXu2pYddcupBm5ucxuS5cvcqJbCg",
            showtimes = listOf("15:00", "18:15", "21:00")
        ),
        PopularCinema(
            id = "pc_3",
            name = "Empire Cinema",
            location = "Piassa, Addis Ababa",
            startingPriceEtb = 150.0,
            imageUrl = "https://lh3.googleusercontent.com/aida/ALJJyrC5EojdlW9MoHaNoHmkLRouCinvw4llQAYpIpXw0nJEQZ2BddQNtBEPaFAgIhEhF8Vd85NGkC4iNFs-nuYz5aFjV5Ob--e97yrmRgaxImY0mz-Vk7m_Gi9ZAxdPlvA-v3fNlEqzAqv5FLWbjldzRhsdaGChr-c0rsT4TsTmDQ89n1DyaxntL88Vm3G0NNb9FGqrHG6L4oHWp1kmp9g4OSAa1Ld5IhzoK6iWLjCQRoqUUktSWna0wfHX",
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
        NotificationItem("n_1", "Booking Confirmed!", "Your ticket for Yegna Guzo at Edna Mall Cinema is ready.", "10 mins ago", false),
        NotificationItem("n_2", "20% Off Telebirr Tuesday", "Book any Ethiopian movie ticket with Telebirr and get instant cashback.", "1 hour ago", false),
        NotificationItem("n_3", "New Release Alert", "Lions of Adwa advance booking is now open!", "1 day ago", true)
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
