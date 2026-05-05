package repositories

import models.User
import java.sql.Connection

class UserRepository(
    private val conn: Connection = Database.connection
) {

    fun findByUsername(username: String): User? {
        val stmt = conn.prepareStatement(
            "SELECT username, password FROM users WHERE username = ?"
        )

        stmt.setString(1, username)
        val rs = stmt.executeQuery()

        if (!rs.next()) {
            return null
        }

        return User(
            rs.getString("username"),
            rs.getString("password")
        )
    }

}