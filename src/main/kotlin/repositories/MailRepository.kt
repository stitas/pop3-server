package repositories

import models.Mail
import java.sql.Connection

class MailRepository(
    private val conn: Connection = Database.connection
) {
    fun getMailListForUser(username: String): List<Mail> {
        val userMailList = mutableListOf<Mail>()

        val stmt = conn.prepareStatement(
            """
            SELECT ROW_NUMBER() OVER (ORDER BY id) AS row_id, * 
            FROM mail m 
            WHERE m.owner_username = ? 
            """.trimMargin()
        )
        stmt.setString(1, username)
        val rs = stmt.executeQuery()

        while (rs.next()) {
            val message = rs.getString("message")
            val sizeInOctets = message.toByteArray(Charsets.UTF_8).size
            val id = rs.getInt("id")
            val uidl = ("$id|$username|$sizeInOctets|$message".hashCode() and 0x7fffffff).toString()

            userMailList.add(Mail(
                rs.getInt("row_id"),
                id,
                username,
                sizeInOctets,
                message,
                uidl,
                rs.getBoolean("deleted"),
            ))
        }

        // Filter by deleted here not in SQL to not keep row_id and not reset it every time
        return userMailList.filter { !it.deleted }
    }

    fun markMailAtIdDeleted(id: Int): Boolean {
        val stmt = conn.prepareStatement(
            """
            UPDATE mail
            SET deleted = 1
            WHERE id = ?
            """.trimMargin()
        )
        stmt.setInt(1, id)
        val rowsUpdated = stmt.executeUpdate()
        return rowsUpdated == 1
    }

    fun unmarkDeletedMail(username: String): Boolean {
        val stmt = conn.prepareStatement(
            """
            UPDATE mail
            SET deleted = 0
            WHERE owner_username = ?
            """.trimMargin()
        )
        stmt.setString(1, username)
        val rowsUpdated = stmt.executeUpdate()
        return rowsUpdated > 0
    }

    fun deleteMarkedMail(username: String): Boolean {
        val stmt = conn.prepareStatement(
            """
            DELETE FROM mail
            WHERE deleted = 1
            AND owner_username = ?
            """.trimMargin()
        )
        stmt.setString(1, username)
        val rowsUpdated = stmt.executeUpdate()
        return rowsUpdated > 0
    }

    fun existsMailForDeletion(username: String): Boolean {
        val stmt = conn.prepareStatement(
            """
            SELECT COUNT(*)
            FROM mail
            WHERE owner_username = ?
            AND deleted = 1
            """.trimIndent()
        )
        stmt.setString(1, username)
        val rs = stmt.executeQuery()

        return if (rs.next()) {
            rs.getInt(1) > 0
        } else {
            false
        }
    }
}