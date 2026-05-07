package repositories

import models.User
import java.sql.Connection

class UserRepository(
    private val conn: Connection = Database.connection
) {
    fun findByUsername(username: String): User? {
        synchronized(conn) {
            val sql = "SELECT * FROM users WHERE username = ?"

            conn.prepareStatement(sql).use { stmt ->
                stmt.setString(1, username)

                stmt.executeQuery().use { rs ->
                    if (!rs.next()) {
                        return null
                    }

                    return User(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getBoolean("locked")
                    )
                }
            }
        }
    }

    fun lockUser(username: String): Boolean {
        return manageUserLock(username, 1)
    }

    fun unlockUser(username: String): Boolean {
        return manageUserLock(username, 0)
    }

    private fun manageUserLock(username: String, lock: Int): Boolean {
        synchronized(conn) {
            val sql = """
                UPDATE users
                SET locked = ?
                WHERE username = ?
            """.trimIndent()

            conn.prepareStatement(sql).use { stmt ->
                stmt.setInt(1, lock)
                stmt.setString(2, username)
                return stmt.executeUpdate() == 1
            }
        }
    }
}