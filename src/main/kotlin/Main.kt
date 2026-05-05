import repositories.Database

fun main() {
    Database.initDatabase()

    val server = Server()
    server.run()
}