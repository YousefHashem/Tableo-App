package com.yousefh.tableo.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yousefh.tableo.core.network.ApiFailure
import com.yousefh.tableo.core.network.NetworkResult
import com.yousefh.tableo.data.repository.RestaurantRepository
import com.yousefh.tableo.domain.model.Restaurant
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HomeUiState(
    val restaurants: List<Restaurant> = emptyList(),
    val categories: List<String> = listOf("All"),
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val isSyncing: Boolean = false,
    val syncErrorMessage: String? = null,
    val hasCachedRestaurants: Boolean = false,
)

private data class SyncState(
    val isSyncing: Boolean = false,
    val errorMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val restaurantRepository: RestaurantRepository,
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedCategory = MutableStateFlow("All")
    private val syncState = MutableStateFlow(SyncState(isSyncing = true))

    val uiState: StateFlow<HomeUiState> = combine(
        restaurantRepository.observeRestaurants(),
        searchQuery,
        selectedCategory,
        syncState,
    ) { allRestaurants, query, category, sync ->
        val dynamicCategories = buildList {
            add("All")
            addAll(allRestaurants.map { it.category }.distinct())
        }
        val effectiveCategory = if (category in dynamicCategories) category else "All"

        val filtered = allRestaurants.filter { restaurant ->
            val matchesCategory = effectiveCategory == "All" || restaurant.category == effectiveCategory
            val trimmedQuery = query.trim()
            val matchesQuery = trimmedQuery.isEmpty() ||
                    restaurant.name.contains(trimmedQuery, ignoreCase = true) ||
                    restaurant.category.contains(trimmedQuery, ignoreCase = true) ||
                    restaurant.address.contains(trimmedQuery, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        HomeUiState(
            restaurants = filtered,
            categories = dynamicCategories,
            searchQuery = query,
            selectedCategory = effectiveCategory,
            isSyncing = sync.isSyncing,
            syncErrorMessage = sync.errorMessage,
            hasCachedRestaurants = allRestaurants.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(isSyncing = true),
    )

    init {
        refreshRestaurants()
    }

    fun onSearchQueryChanged(newQuery: String) {
        searchQuery.value = newQuery
    }

    fun onCategorySelected(category: String) {
        selectedCategory.value = category
    }

    fun refreshRestaurants() {
        viewModelScope.launch {
            syncState.value = syncState.value.copy(isSyncing = true, errorMessage = null)
            when (val result = restaurantRepository.refreshRestaurants()) {
                is NetworkResult.Success -> {
                    syncState.value = SyncState(isSyncing = false, errorMessage = null)
                }
                is NetworkResult.Failure -> {
                    syncState.value = SyncState(
                        isSyncing = false,
                        errorMessage = result.error.toHomeErrorMessage(),
                    )
                }
            }
        }
    }

    private fun ApiFailure.toHomeErrorMessage(): String = when (this) {
        is ApiFailure.Network -> "You appear to be offline. Showing saved restaurants."
        is ApiFailure.Http -> when (httpCode) {
            429 -> "Too many requests. Please wait a moment and try again."
            in 500..599 -> "Server is temporarily unavailable. Please try again."
            else -> serverMessage ?: "Could not refresh restaurants."
        }
        is ApiFailure.Unexpected -> "Could not load restaurants. Please try again."
    }
}