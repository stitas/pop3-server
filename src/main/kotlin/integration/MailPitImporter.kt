package integration

import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.sql.DriverManager
import java.time.Duration

class MailpitImporter(
    private val mailpitBaseUrl: String = "http://127.0.0.1:8025",
    private val databaseUrl: String = "jdbc:sqlite:app.db"
) {
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(Duration.ofSeconds(2))
        .build()

    fun run() {
        println("Checking Mailpit availability at $mailpitBaseUrl")

        if (!isMailpitOnline()) {
            println("Mailpit is not online. Mailpit importer will not start.")
            println("Start Mailpit first, for example:")
            println("docker run --rm -p 1025:1025 -p 8025:8025 axllent/mailpit")
            return
        }

        println("Mailpit is online")
        println("Mailpit importer started")

        while (true) {
            try {
                importMessages()
            } catch (e: Exception) {
                println("Mailpit importer error: ${e.message}")
            }

            Thread.sleep(2000)
        }
    }

    private fun isMailpitOnline(): Boolean {
        return try {
            val request = HttpRequest.newBuilder()
                .uri(URI.create("$mailpitBaseUrl/api/v1/messages?limit=1"))
                .timeout(Duration.ofSeconds(2))
                .GET()
                .build()

            val response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
            )

            response.statusCode() in 200..299
        } catch (_: Exception) {
            false
        }
    }

    private fun importMessages() {
        val messagesJson = httpGet("$mailpitBaseUrl/api/v1/messages?limit=50")

        val ids = Regex("\"ID\"\\s*:\\s*\"([^\"]+)\"")
            .findAll(messagesJson)
            .map { it.groupValues[1] }
            .toList()

        for (mailpitId in ids) {
            if (alreadyImported(mailpitId)) {
                continue
            }

            val rawMessage = httpGet("$mailpitBaseUrl/api/v1/message/$mailpitId/raw")
                .replace("\r\n", "\n")
                .replace("\n", "\r\n")

            val ownerUsername = extractOwnerUsername(rawMessage)

            if (!userExists(ownerUsername)) {
                println("Skipping message $mailpitId because user '$ownerUsername' does not exist")
                markImported(mailpitId)
                continue
            }

            saveMessage(ownerUsername, rawMessage)
            markImported(mailpitId)

            println("Imported Mailpit message $mailpitId for user $ownerUsername")
        }
    }

    private fun httpGet(url: String): String {
        val request = HttpRequest.newBuilder()
            .uri(URI.create(url))
            .timeout(Duration.ofSeconds(5))
            .GET()
            .build()

        val response = httpClient.send(
            request,
            HttpResponse.BodyHandlers.ofString()
        )

        if (response.statusCode() !in 200..299) {
            throw RuntimeException("HTTP ${response.statusCode()} from $url")
        }

        return response.body()
    }

    private fun extractOwnerUsername(rawMessage: String): String {
        val toHeader = Regex("(?im)^To:\\s*(.+)$")
            .find(rawMessage)
            ?.groupValues
            ?.get(1)
            ?: return "user"

        val email = Regex("([A-Za-z0-9._%+\\-]+)@([A-Za-z0-9.\\-]+)")
            .find(toHeader)
            ?.groupValues
            ?.get(0)
            ?: return "user"

        return email.substringBefore("@")
    }

    private fun alreadyImported(mailpitId: String): Boolean {
        DriverManager.getConnection(databaseUrl).use { connection ->
            val sql = "SELECT 1 FROM smtp_imports WHERE mailpit_id = ?"

            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, mailpitId)

                statement.executeQuery().use { result ->
                    return result.next()
                }
            }
        }
    }

    private fun markImported(mailpitId: String) {
        DriverManager.getConnection(databaseUrl).use { connection ->
            val sql = "INSERT OR IGNORE INTO smtp_imports (mailpit_id) VALUES (?)"

            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, mailpitId)
                statement.executeUpdate()
            }
        }
    }

    private fun userExists(username: String): Boolean {
        DriverManager.getConnection(databaseUrl).use { connection ->
            val sql = "SELECT 1 FROM users WHERE username = ? AND locked = 0"

            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, username)

                statement.executeQuery().use { result ->
                    return result.next()
                }
            }
        }
    }

    private fun saveMessage(ownerUsername: String, rawMessage: String) {
        DriverManager.getConnection(databaseUrl).use { connection ->
            val sql = """
                INSERT INTO mail (owner_username, message, deleted)
                VALUES (?, ?, 0)
            """.trimIndent()

            connection.prepareStatement(sql).use { statement ->
                statement.setString(1, ownerUsername)
                statement.setString(2, rawMessage)
                statement.executeUpdate()
            }
        }
    }
}