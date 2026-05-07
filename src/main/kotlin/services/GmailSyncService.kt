package services

import integration.GmailPop3Client
import repositories.MailRepository

class GmailSyncService(
    private val mailRepository: MailRepository = MailRepository()
) {
    fun sync(username: String, email: String, appPassword: String) {
        val gmailClient = GmailPop3Client(email, appPassword)

        try {
            gmailClient.connectAndLogin()

            val gmailMessages = gmailClient.fetchMessages()

            for (mail in gmailMessages) {
                mailRepository.insertMailIfMissing(
                    ownerUsername = username,
                    uidl = mail.uidl,
                    message = mail.message
                )
            }

            println("Synced ${gmailMessages.size} Gmail messages for $email")
        } finally {
            gmailClient.quit()
        }
    }
}