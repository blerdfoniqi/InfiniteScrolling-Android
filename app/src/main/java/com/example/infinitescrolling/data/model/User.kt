package com.example.infinitescrolling.data.model

/**
 * Domain model representing a user displayed in the list.
 */
data class User(
    val fullName: String,
    val email: String,
    val thumbnailUrl: String,
    val city: String,
    val country: String,
    val countryCode: String,
    val location: String,
    val flagEmoji: String
)

/**
 * Converts an API [UserResult] into a domain [User].
 */
fun UserResult.toUser(): User {
    val fullName = "${name.title} ${name.first} ${name.last}"
    val city = location.city
    val country = location.country
    val flagEmoji = countryCodeToFlagEmoji(nat)

    return User(
        fullName = fullName,
        email = email,
        thumbnailUrl = picture.thumbnail,
        city = city,
        country = country,
        countryCode = nat,
        location = "$city, $country",
        flagEmoji = flagEmoji
    )
}

/**
 * Converts a 2-letter ISO country code (e.g. "US") into its corresponding flag emoji.
 *
 * Each letter is mapped to its Regional Indicator Symbol, which when paired
 * renders as a flag emoji on supported platforms.
 */
fun countryCodeToFlagEmoji(countryCode: String): String {
    if (countryCode.length != 2) return ""
    val upper = countryCode.uppercase()
    val first = Character.toChars(0x1F1E6 + (upper[0] - 'A'))
    val second = Character.toChars(0x1F1E6 + (upper[1] - 'A'))
    return String(first) + String(second)
}
