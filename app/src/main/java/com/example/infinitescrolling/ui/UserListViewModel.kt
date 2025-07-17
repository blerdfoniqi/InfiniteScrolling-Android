package com.example.infinitescrolling.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.infinitescrolling.data.model.User
import com.example.infinitescrolling.data.network.RetrofitClient
import com.example.infinitescrolling.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Represents the possible states of an async load operation.
 * Using a sealed interface makes impossible state combinations unrepresentable.
 */
sealed interface LoadState {
    /** No operation in progress. */
    data object Idle : LoadState

    /** An operation is currently in progress. */
    data object Loading : LoadState

    /** The operation failed with an error message. */
    data class Error(val message: String) : LoadState
}

/**
 * UI state for the user list screen.
 *
 * [refreshState] tracks pull-to-refresh / initial load status.
 * [paginationState] tracks load-more-at-bottom status.
 * These are independent sealed states, so you can never accidentally have
 * `isRefreshing = true` and `errorMessage != null` simultaneously.
 */
data class UserListUiState(
    val users: List<User> = emptyList(),
    val refreshState: LoadState = LoadState.Idle,
    val paginationState: LoadState = LoadState.Idle,
    val currentPage: Int = 1
)

class UserListViewModel(
    private val repository: UserRepository = UserRepository(RetrofitClient.apiService)
) : ViewModel() {

    private val _uiState = MutableStateFlow(UserListUiState())
    val uiState: StateFlow<UserListUiState> = _uiState.asStateFlow()

    init {
        fetchUsers(page = 1)
    }

    /**
     * Loads the next page of users (appends to the existing list).
     */
    fun loadMoreUsers() {
        val state = _uiState.value
        if (state.paginationState is LoadState.Loading ||
            state.refreshState is LoadState.Loading
        ) return

        val nextPage = state.currentPage + 1
        _uiState.update { it.copy(paginationState = LoadState.Loading) }
        fetchUsers(page = nextPage, append = true)
    }

    /**
     * Clears the current list and fetches fresh data from page 1.
     */
    fun refreshUsers() {
        _uiState.update {
            it.copy(refreshState = LoadState.Loading)
        }
        fetchUsers(page = 1, append = false)
    }

    private fun fetchUsers(page: Int, append: Boolean = false) {
        viewModelScope.launch {
            try {
                val newUsers = repository.getUsers(page = page)

                _uiState.update { current ->
                    current.copy(
                        users = if (append) current.users + newUsers else newUsers,
                        currentPage = page,
                        refreshState = LoadState.Idle,
                        paginationState = LoadState.Idle
                    )
                }
            } catch (e: Exception) {
                val errorState = LoadState.Error(
                    e.message ?: "An unknown error occurred"
                )
                _uiState.update { current ->
                    if (append) {
                        current.copy(paginationState = errorState)
                    } else {
                        current.copy(refreshState = errorState)
                    }
                }
            }
        }
    }
}
