package com.example.cinetix.presentation.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.cinetix.core.network.SupabaseClientModule
import com.example.cinetix.data.repository.MovieRepository
import com.example.cinetix.data.repository.SupabaseMovieRepositoryImpl
import com.example.cinetix.domain.model.ComingSoonMovie
import com.example.cinetix.domain.model.Movie
import com.example.cinetix.domain.model.PopularCinema
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val movieRepository: MovieRepository = SupabaseMovieRepositoryImpl(SupabaseClientModule.client)
) : ViewModel() {

    val movies: StateFlow<List<Movie>> = movieRepository.movies
    val heroSlides: StateFlow<List<Movie>> = movieRepository.heroSlides
    val comingSoonMovies: StateFlow<List<ComingSoonMovie>> = movieRepository.comingSoonMovies
    val popularCinemas: StateFlow<List<PopularCinema>> = movieRepository.popularCinemas
    val isLoading: StateFlow<Boolean> = movieRepository.isLoading
    val errorMessage: StateFlow<String?> = movieRepository.errorMessage

    init {
        refreshHomeData()
    }

    fun refreshHomeData() {
        viewModelScope.launch {
            movieRepository.fetchHomeData()
        }
    }

    class Factory(
        private val repository: MovieRepository = SupabaseMovieRepositoryImpl(SupabaseClientModule.client)
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(repository) as T
        }
    }
}
