package services

import Command
import DELIMITER
import err
import models.User
import ok
import repositories.MailRepository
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
                else -> output.err("unknown command")
            }
        }
    }

    private fun handleStatCmd(output: PrintWriter) {
        val mail = mailRepository.getMailListForUser(user.username)
        val octetSizeSum = mail.sumOf { it.sizeInOctets }
        output.ok("${mail.size}${DELIMITER}${octetSizeSum}")
    }
}