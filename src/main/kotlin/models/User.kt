package models

data class User(
    val username: String,
    val password: String,
    val locked: Boolean,
)
