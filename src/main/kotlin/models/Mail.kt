package models

data class Mail(
    val rowId: Int,
    val id: Int,
    val ownerUsername: String,
    val sizeInOctets: Int,
    val message: String,
    val uidl: String,
    val deleted: Boolean,
)
