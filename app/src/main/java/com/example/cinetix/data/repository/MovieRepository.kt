package com.example.cinetix.data.repository

import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.MovieReview
import com.example.cinetix.domain.model.PopularCinema
import kotlinx.coroutines.flow.StateFlow

interface MovieRepository {
    val movies: StateFlow<List<Movie>>
    val heroSlides: StateFlow<List<Movie>>
    val comingSoonMovies: StateFlow<List<ComingSoonMovie>>
    val popularCinemas: StateFlow<List<PopularCinema>>
    val isLoading: StateFlow<Boolean>
    val errorMessage: StateFlow<String?>

    suspend fun fetchHomeData(): Result<Unit>
    suspend fun fetchMovieReviews(movieId: String): Result<List<MovieReview>>
    suspend fun submitMovieReview(movieId: String, rating: Double, reviewText: String, bookingRef: String): Result<Unit>
}
