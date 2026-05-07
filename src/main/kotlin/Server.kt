import services.AuthService
import services.GmailSyncService
import services.TransactionService
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.PrintWriter
import java.net.ServerSocket
import java.net.Socket
import kotlin.concurrent.thread

class Server {

    private val serverSocket = ServerSocket(PORT)

    fun run() {
        println("SERVER STARTED")

        while (true) {
            val clientSocket = serverSocket.accept()

            thread {
                handleClient(clientSocket)
            }
        }
    }

    private fun handleClient(clientSocket: Socket) {
        try {
            val input = BufferedReader(InputStreamReader(clientSocket.getInputStream()))
            val output = PrintWriter(clientSocket.getOutputStream(), true)

            // Step 1 after opening TCP connection send OK message
            output.ok("POP3 server ready")

            // Step 2 authentication state
            val authService = AuthService()
            val user = authService.runAuthFlow(input, output) ?: return

            try {
                GmailSyncService().sync(
                    username = user.username,
                    email = "YOU@EMAIL.MAIL",
                    appPassword = "YOUR_APP_PASSWORD"
                )
            } catch (e: Exception) {
                println("Gmail auth failed with err message:")
                println(e.message)
                println("SKIPPING")
            }

            // Step 3 transaction state
            val transactionService = TransactionService(user)
            transactionService.handleTransactions(input, output)

            // Step 4 release lock
            if (!authService.unlockUser(user.username)) {
                output.err("failed to release lock user")
            }
        } catch (e: Exception) {
            println("Client error: $e")
        } finally {
            clientSocket.close()
            println("Client ${clientSocket.inetAddress} disconnected")
        }
    }
}