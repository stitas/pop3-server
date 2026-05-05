package services

import Command
import DELIMITER
import err
import models.User
import ok
import repositories.MailRepository
import sendLine
import java.io.BufferedReader
import java.io.PrintWriter

class TransactionService(
    private val user: User,
    private val mailRepository: MailRepository = MailRepository()
) {

    fun handleTransactions(input: BufferedReader, output: PrintWriter) {
        while (true) {
            val line = input.readLine() ?: continue
            val lineParts = line.split(DELIMITER, limit = 2)

            when (lineParts[0]) {
                Command.STAT.name -> handleStatCmd(output)
                Command.LIST.name -> handleListCmd(output, lineParts.getOrNull(1)?.toIntOrNull())
                else -> output.err("unknown command")
            }
        }
    }

    private fun handleStatCmd(output: PrintWriter) {
        val mail = mailRepository.getMailListForUser(user.username)
        val octetSizeSum = mail.sumOf { it.sizeInOctets }
        output.ok("${mail.size}${DELIMITER}${octetSizeSum}")
    }

    private fun handleListCmd(output: PrintWriter, messageId: Int?) {
        val mail = mailRepository.getMailListForUser(user.username)

        if (messageId != null) {
            val mailAtId = mail.find { it.id == messageId }

            if (mailAtId == null) {
                output.err("no such message, only ${mail.size} messages in maildrop")
                return
            }

            output.ok("${mailAtId.id}${DELIMITER}${mailAtId.sizeInOctets}")
            return
        }

        output.ok("${mail.size} messages found")
        mail.forEach { output.sendLine("${it.id}${DELIMITER}${it.sizeInOctets}") }
        output.sendLine(".")
    }
}