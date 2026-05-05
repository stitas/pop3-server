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
                AND m.deleted = 0
            """.trimMargin()
        )
        stmt.setString(1, username)
        val rs = stmt.executeQuery()

        while (rs.next()) {
            val message = rs.getString("message")
            val sizeInOctets = message.toByteArray(Charsets.UTF_8).size

            userMailList.add(Mail(
                rs.getInt("row_id"),
                username,
                sizeInOctets,
                message,
                deleted = false)
            )
        }

        return userMailList
    }
}