package models

data class Mail(
    val id: Int,
    val ownerUsername: String,
    val sizeInOctets: Int,
    val message: String,
    val deleted: Boolean,
)
