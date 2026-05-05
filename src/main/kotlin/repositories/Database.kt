package repositories

import SQL_PATH
import java.sql.Connection
import java.sql.DriverManager

object Database {
    private const val URL = "jdbc:sqlite:app.db"
    val connection: Connection by lazy {
        DriverManager.getConnection(URL)
    }

    fun initDatabase() {
        val sql = javaClass.getResource(SQL_PATH)!!.readText()

        val statements = sql
            .split(";")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

        connection.createStatement().use { stmt ->
            for (s in statements) {
                stmt.executeUpdate(s)
            }
        }
    }
}