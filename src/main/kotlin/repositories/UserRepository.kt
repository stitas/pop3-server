package repositories

import models.User
import java.sql.Connection

class UserRepository(
    private val conn: Connection = Database.connection
) {

    fun findByUsername(username: String): User? {
        val stmt = conn.prepareStatement(
            "SELECT * FROM users WHERE username = ?"
        )

        stmt.setString(1, username)
        val rs = stmt.executeQuery()

        if (!rs.next()) {
            return null
        }

        return User(
            rs.getString("username"),
            rs.getString("password"),
            rs.getBoolean("locked"),
        )
    }

    fun lockUser(username: String): Boolean {
        return manageUserLock(username, 1)
    }

    fun unlockUser(username: String): Boolean {
        return manageUserLock(username, 0)
    }

    private fun manageUserLock(username: String, lock: Int): Boolean {
        val stmt = conn.prepareStatement(
            """
            UPDATE users
            SET locked = ?
            WHERE username = ?
            """.trimMargin()
        )
        stmt.setInt(1, lock)
        stmt.setString(2, username)
        val rowsUpdated = stmt.executeUpdate()
        return rowsUpdated == 1
    }

}