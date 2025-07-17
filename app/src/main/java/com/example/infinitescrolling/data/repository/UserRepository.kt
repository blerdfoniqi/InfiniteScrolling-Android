package com.example.infinitescrolling.data.repository

import com.example.infinitescrolling.data.model.User
import com.example.infinitescrolling.data.model.toUser
import com.example.infinitescrolling.data.network.ApiService

/**
 * Repository that abstracts data access from the ViewModel.
 * Currently backed by the remote API, but can be extended to add
 * caching, offline support, or alternative data sources.
 */
open class UserRepository(private val apiService: ApiService) {

    /**
     * Fetches a page of users from the remote API and maps them
     * to domain [User] models.
     *
     * @param page The 1-based page number to fetch.
     * @param pageSize Number of results per page.
     * @return A list of [User] domain objects.
     */
    open suspend fun getUsers(page: Int, pageSize: Int = 20): List<User> {
        val response = apiService.getUsers(page = page, results = pageSize)
        return response.results.map { it.toUser() }
    }
}
