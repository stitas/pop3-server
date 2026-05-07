package repositories

import models.Mail
import java.sql.Connection

class MailRepository(
    private val conn: Connection = Database.connection
) {
    fun getMailListForUser(username: String): List<Mail> {
        synchronized(conn) {
            val userMailList = mutableListOf<Mail>()

            val sql = """
                SELECT ROW_NUMBER() OVER (ORDER BY id) AS row_id, *
                FROM mail m
                WHERE m.owner_username = ?
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)

                stmt.executeQuery().use { rs ->
                    while (rs.next()) {
                        val message = rs.getString("message")
                        val sizeInOctets = message.toByteArray(Charsets.UTF_8).size
                        val id = rs.getInt("id")

                        val uidl = ("$id|$username|$sizeInOctets|$message"
                            .hashCode() and 0x7fffffff
                                ).toString()

                        userMailList.add(
                            Mail(
                                rs.getInt("row_id"),
                                id,
                                username,
                                sizeInOctets,
                                message,
                                uidl,
                                rs.getBoolean("deleted")
                            )
                        )
                    }
                }
            }

            return userMailList.filter { !it.deleted }
        }
    }

    fun markMailAtIdDeleted(id: Int): Boolean {
        synchronized(conn) {
            val sql = """
                UPDATE mail
                SET deleted = 1
                WHERE id = ?
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setInt(1, id)
                return stmt.executeUpdate() == 1
            }
        }
    }

    fun unmarkDeletedMail(username: String): Boolean {
        synchronized(conn) {
            val sql = """
                UPDATE mail
                SET deleted = 0
                WHERE owner_username = ?
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)
                return stmt.executeUpdate() > 0
            }
        }
    }

    fun deleteMarkedMail(username: String): Boolean {
        synchronized(conn) {
            val sql = """
                DELETE FROM mail
                WHERE deleted = 1
                AND owner_username = ?
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)
                return stmt.executeUpdate() > 0
            }
        }
    }

    fun existsMailForDeletion(username: String): Boolean {
        synchronized(conn) {
            val sql = """
                SELECT COUNT(*)
                FROM mail
                WHERE owner_username = ?
                AND deleted = 1
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)

                stmt.executeQuery().use { rs ->
                    return rs.next() && rs.getInt(1) > 0
                }
            }
        }
    }
}