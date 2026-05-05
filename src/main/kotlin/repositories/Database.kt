package repositories

import java.sql.Connection
import java.sql.DriverManager

object Database {
    private const val URL = "jdbc:sqlite:app.db"
    val connection: Connection by lazy {
        DriverManager.getConnection(URL)
    }

    fun initDatabase() {
        connection.createStatement().use { stmt ->
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS users (
                    id INTEGER PRIMARY KEY,
                    username VARCHAR(255) NOT NULL,
                    password VARCHAR(255) NOT NULL
                )
            """.trimIndent())

            stmt.executeUpdate("""
                INSERT INTO users (id, username, password)
                SELECT 1, 'user', 'pass'
                WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 1)
            """.trimIndent())

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS mail (
                    id INTEGER PRIMARY KEY,
                    owner_username VARCHAR(255) NOT NULL,
                    message TEXT NOT NULL,
                    size_in_octets INT,
                    deleted BOOLEAN NOT NULL,
                    locked BOOLEAN NOT NULL
                )
            """.trimIndent())

            stmt.executeUpdate("""
                INSERT INTO mail (id, owner_username, message, size_in_octets, deleted, locked)
                SELECT 1, 'user', 'Welcome mail', NULL, 0, 0
                WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 1)
            """.trimIndent())
        }
    }
}