package repositories

import SQL_PATH
import java.sql.Connection
import java.sql.DriverManager

object Database {
    private const val URL = "jdbc:sqlite:app.db"

    val connection: Connection by lazy {
        DriverManager.getConnection(URL).also { conn ->
            conn.createStatement().use { stmt ->
                stmt.execute("PRAGMA busy_timeout = 5000")
                stmt.execute("PRAGMA journal_mode = WAL")
            }
        }
    }

    fun initDatabase() {
        val sql = javaClass.getResource(SQL_PATH)!!.readText()

        val statements = sql
            .split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        synchronized(connection) {
            connection.createStatement().use { stmt ->
                for (s in statements) {
                    stmt.executeUpdate(s)
                }
            }
        }
    }
}