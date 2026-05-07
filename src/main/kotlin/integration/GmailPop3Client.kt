package integration

import GMAIL_POP3_PORT
import OK
import models.Mail
import java.io.BufferedReader
import java.io.BufferedWriter
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import javax.net.ssl.SSLSocket
import javax.net.ssl.SSLSocketFactory
import kotlin.collections.iterator

class GmailPop3Client(
    private val email: String,
    private val password: String
) {
    private lateinit var socket: SSLSocket
    private lateinit var reader: BufferedReader
    private lateinit var writer: BufferedWriter

    fun connectAndLogin() {
        socket = SSLSocketFactory
            .getDefault()
            .createSocket("pop.gmail.com", GMAIL_POP3_PORT) as SSLSocket

        socket.startHandshake()

        reader = BufferedReader(InputStreamReader(socket.inputStream))
        writer = BufferedWriter(OutputStreamWriter(socket.outputStream))

        requireOk(readLine(), "Gmail welcome failed")

        sendLine("USER $email")
        requireOk(readLine(), "Gmail USER failed")

        sendLine("PASS $password")
        requireOk(readLine(), "Gmail PASS failed")
    }

    fun fetchMessages(): List<Mail> {
        val uidlMap = getUidlList()
        val messages = mutableListOf<Mail>()

        for ((messageNumber, gmailUidl) in uidlMap) {
            val rawMessage = retrieveMessage(messageNumber)
            val sizeInOctets = rawMessage.toByteArray(Charsets.UTF_8).size

            messages.add(
                Mail(
                    rowId = messageNumber,
                    id = messageNumber,
                    ownerUsername = email,
                    sizeInOctets = sizeInOctets,
                    message = rawMessage,
                    uidl = "gmail:$gmailUidl",
                    deleted = false
                )
            )
        }

        return messages
    }

    fun quit() {
        try {
            sendLine("QUIT")
            readLine()
        } catch (_: Exception) {
        }

        try {
            socket.close()
        } catch (_: Exception) {
        }
    }

    private fun getUidlList(): Map<Int, String> {
        sendLine("UIDL")

        val firstLine = readLine()
        requireOk(firstLine, "Gmail UIDL failed")

        val result = linkedMapOf<Int, String>()

        while (true) {
            val line = readLine()

            if (line == ".") {
                break
            }

            val parts = line.split(" ", limit = 2)

            if (parts.size == 2) {
                val messageNumber = parts[0].toIntOrNull()
                val uidl = parts[1].trim()

                if (messageNumber != null) {
                    result[messageNumber] = uidl
                }
            }
        }

        return result
    }

    private fun retrieveMessage(messageNumber: Int): String {
        sendLine("RETR $messageNumber")

        val firstLine = readLine()
        requireOk(firstLine, "Gmail RETR $messageNumber failed")

        val messageBuilder = StringBuilder()

        while (true) {
            val line = readLine()

            if (line == ".") {
                break
            }

            val fixedLine = if (line.startsWith("..")) {
                line.substring(1)
            } else {
                line
            }

            messageBuilder.append(fixedLine).append("\r\n")
        }

        return messageBuilder.toString()
    }

    private fun sendLine(line: String) {
        writer.write(line)
        writer.write("\r\n")
        writer.flush()
    }

    private fun readLine(): String {
        return reader.readLine()
            ?: throw RuntimeException("Gmail closed the connection")
    }

    private fun requireOk(line: String, errorMessage: String) {
        if (!line.startsWith(OK)) {
            throw RuntimeException("$errorMessage: $line")
        }
    }
}