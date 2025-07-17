package com.example.infinitescrolling.ui

import com.example.infinitescrolling.data.model.LocationData
import com.example.infinitescrolling.data.model.Name
import com.example.infinitescrolling.data.model.Picture
import com.example.infinitescrolling.data.model.User
import com.example.infinitescrolling.data.model.UserResult
import com.example.infinitescrolling.data.model.toUser
import com.example.infinitescrolling.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserListViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    /**
     * Mock repository that returns predictable data or throws on demand.
     * This replaces the old MockApiService since the ViewModel now
     * depends on [UserRepository] instead of [ApiService] directly.
     */
    private class MockUserRepository : UserRepository(
        apiService = object : com.example.infinitescrolling.data.network.ApiService {
            override suspend fun getUsers(page: Int, results: Int) =
                throw UnsupportedOperationException("Not used directly")
        }
    ) {
        var shouldFail = false
        var callCount = 0

        override suspend fun getUsers(page: Int, pageSize: Int): List<User> {
            callCount++
            if (shouldFail) throw RuntimeException("Network error")

            return (1..pageSize).map { i ->
                UserResult(
                    name = Name("Mr", "User$i", "Page$page"),
                    email = "user$i.page$page@test.com",
                    location = LocationData("City$i", "Country$i"),
                    picture = Picture("l", "m", "https://thumb/$i"),
                    nat = "US"
                ).toUser()
            }
        }
    }

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // ──────────────────────────────────────────────
    //  Initial load
    // ──────────────────────────────────────────────

    @Test
    fun `init fetches first page of users`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(20, state.users.size)
        assertEquals(1, state.currentPage)
        assertTrue(state.refreshState is LoadState.Idle)
        assertTrue(state.paginationState is LoadState.Idle)
        assertEquals(1, mockRepo.callCount)
    }

    @Test
    fun `init sets error state on failure`() = runTest {
        val mockRepo = MockUserRepository().apply { shouldFail = true }
        val viewModel = UserListViewModel(repository = mockRepo)

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state.users.isEmpty())
        assertTrue(state.refreshState is LoadState.Error)
        assertEquals("Network error", (state.refreshState as LoadState.Error).message)
    }

    // ──────────────────────────────────────────────
    //  Pagination
    // ──────────────────────────────────────────────

    @Test
    fun `loadMoreUsers appends next page`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle() // initial load

        viewModel.loadMoreUsers()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(40, state.users.size)
        assertEquals(2, state.currentPage)
        assertTrue(state.paginationState is LoadState.Idle)
        assertEquals(2, mockRepo.callCount)
    }

    @Test
    fun `loadMoreUsers does not fire when already loading`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle()

        // Call twice rapidly — second should be ignored
        viewModel.loadMoreUsers()
        viewModel.loadMoreUsers()
        advanceUntilIdle()

        assertEquals(2, mockRepo.callCount) // init + 1 loadMore
    }

    @Test
    fun `loadMoreUsers preserves existing users on error`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle()

        mockRepo.shouldFail = true
        viewModel.loadMoreUsers()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(20, state.users.size) // original page still there
        assertTrue(state.paginationState is LoadState.Error)
        assertEquals("Network error", (state.paginationState as LoadState.Error).message)
    }

    // ──────────────────────────────────────────────
    //  Pull-to-refresh
    // ──────────────────────────────────────────────

    @Test
    fun `refreshUsers resets list and fetches page 1`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle()

        // Load a second page first
        viewModel.loadMoreUsers()
        advanceUntilIdle()
        assertEquals(40, viewModel.uiState.value.users.size)

        // Refresh
        viewModel.refreshUsers()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(20, state.users.size) // fresh 20, not 40
        assertEquals(1, state.currentPage)
        assertTrue(state.refreshState is LoadState.Idle)
    }

    @Test
    fun `refreshUsers clears error on success`() = runTest {
        val mockRepo = MockUserRepository().apply { shouldFail = true }
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.refreshState is LoadState.Error)

        mockRepo.shouldFail = false
        viewModel.refreshUsers()
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.refreshState is LoadState.Idle)
        assertEquals(20, viewModel.uiState.value.users.size)
    }

    // ──────────────────────────────────────────────
    //  User mapping correctness
    // ──────────────────────────────────────────────

    @Test
    fun `fetched users have correct name format`() = runTest {
        val mockRepo = MockUserRepository()
        val viewModel = UserListViewModel(repository = mockRepo)
        advanceUntilIdle()

        val firstUser = viewModel.uiState.value.users.first()
        assertEquals("Mr User1 Page1", firstUser.fullName)
        assertEquals("user1.page1@test.com", firstUser.email)
        assertEquals("City1, Country1", firstUser.location)
    }
}
