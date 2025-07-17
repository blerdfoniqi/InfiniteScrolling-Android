package com.example.infinitescrolling.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class UserModelTest {

    // ──────────────────────────────────────────────
    //  countryCodeToFlagEmoji
    // ──────────────────────────────────────────────

    @Test
    fun `countryCodeToFlagEmoji converts US to flag emoji`() {
        val flag = countryCodeToFlagEmoji("US")
        assertEquals("\uD83C\uDDFA\uD83C\uDDF8", flag) // 🇺🇸
    }

    @Test
    fun `countryCodeToFlagEmoji converts DE to flag emoji`() {
        val flag = countryCodeToFlagEmoji("DE")
        assertEquals("\uD83C\uDDE9\uD83C\uDDEA", flag) // 🇩🇪
    }

    @Test
    fun `countryCodeToFlagEmoji handles lowercase input`() {
        val flag = countryCodeToFlagEmoji("gb")
        assertEquals("\uD83C\uDDEC\uD83C\uDDE7", flag) // 🇬🇧
    }

    @Test
    fun `countryCodeToFlagEmoji returns empty for invalid length`() {
        assertEquals("", countryCodeToFlagEmoji(""))
        assertEquals("", countryCodeToFlagEmoji("A"))
        assertEquals("", countryCodeToFlagEmoji("USA"))
    }

    // ──────────────────────────────────────────────
    //  UserResult.toUser()
    // ──────────────────────────────────────────────

    @Test
    fun `toUser maps all fields correctly`() {
        val apiResult = UserResult(
            name = Name(title = "Mr", first = "John", last = "Doe"),
            email = "john.doe@example.com",
            location = LocationData(city = "Berlin", country = "Germany"),
            picture = Picture(
                large = "https://example.com/large.jpg",
                medium = "https://example.com/medium.jpg",
                thumbnail = "https://example.com/thumb.jpg"
            ),
            nat = "DE"
        )

        val user = apiResult.toUser()

        assertEquals("Mr John Doe", user.fullName)
        assertEquals("john.doe@example.com", user.email)
        assertEquals("https://example.com/thumb.jpg", user.thumbnailUrl)
        assertEquals("Berlin", user.city)
        assertEquals("Germany", user.country)
        assertEquals("DE", user.countryCode)
        assertEquals("Berlin, Germany", user.location)
        assertEquals("\uD83C\uDDE9\uD83C\uDDEA", user.flagEmoji) // 🇩🇪
    }

    @Test
    fun `toUser combines name parts with spaces`() {
        val apiResult = UserResult(
            name = Name(title = "Ms", first = "Jane", last = "Smith"),
            email = "jane@test.com",
            location = LocationData(city = "Paris", country = "France"),
            picture = Picture("l", "m", "t"),
            nat = "FR"
        )

        val user = apiResult.toUser()
        assertEquals("Ms Jane Smith", user.fullName)
    }
}
