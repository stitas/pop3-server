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
                handleClient(clientSocket);
            }
        }
    }

    private fun handleClient(clientSocket: Socket) {
        try {
            val input = BufferedReader(InputStreamReader(clientSocket.getInputStream()))
            val output = PrintWriter(clientSocket.getOutputStream(), true)

            while (true) {
                val message = input.readLine()
                output.println("Client says: $message")

                if (message.lowercase() == "exit") {
                    break
                }
            }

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