import services.AuthService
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

            println("CONNECTED")
            // Step 1 after opening TCP connection send OK message
            output.ok("connection success")

            // Step 2 authentication state
            var currentState = State.AUTHENTICATION
            output.debug("$currentState")
            val authService = AuthService()
            val user = authService.runAuthFlow(input, output) ?: return

            output.debug("LOGGED IN ${user.username}")
            output.debug("PASSWORD ${user.password}")
            output.debug("$currentState")

        } catch (e: Exception) {
            println("Client error: $e")
        } finally {
            clientSocket.close()
            println("Client ${clientSocket.inetAddress} disconnected")
        }
    }

    companion object {
        private const val PORT = 9999
    }
}