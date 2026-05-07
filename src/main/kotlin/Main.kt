import integration.MailpitImporter
import repositories.Database
import kotlin.concurrent.thread

fun main() {
    Database.initDatabase()

    thread {
        val pop3Server = Server()
        pop3Server.run()
    }

    thread {
        val importer = MailpitImporter(
            mailpitBaseUrl = "http://127.0.0.1:8025",
            databaseUrl = "jdbc:sqlite:app.db"
        )

        importer.run()
    }
}