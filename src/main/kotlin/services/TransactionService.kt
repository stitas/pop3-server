package services

import Command
import DELIMITER
import assertArgCount
import err
import models.Mail
import models.User
import ok
import printCmd
import repositories.MailRepository
import sendDotTerminatedMessage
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
            printCmd(line)
            val lineParts = line.split(DELIMITER, limit = 2)

            when (lineParts[0]) {
                Command.STAT.name -> {
                    if (assertArgCount(lineParts, output, listOf(0))) continue
                    handleStatCmd(output)
                }
                Command.LIST.name -> {
                    if (assertArgCount(lineParts, output, listOf(0, 1))) continue
                    handleListOrUidlCmd(output, lineParts.getOrNull(1), true)
                }
                Command.RETR.name -> {
                    if (assertArgCount(lineParts, output, listOf(1))) continue
                    handleRetrCmd(output, lineParts.getOrNull(1)?.toIntOrNull())
                }
                Command.DELE.name -> {
                    if (assertArgCount(lineParts, output, listOf(1))) continue
                    handleDeleCmd(output, lineParts.getOrNull(1)?.toIntOrNull())
                }
                Command.RSET.name -> {
                    if (assertArgCount(lineParts, output, listOf(0))) continue
                    handleRsetCmd(output)
                }
                Command.NOOP.name -> {
                    if (assertArgCount(lineParts, output, listOf(0))) continue
                    output.ok("")
                }
                Command.UIDL.name -> {
                    if (assertArgCount(lineParts, output, listOf(0, 1))) continue
                    handleListOrUidlCmd(output, lineParts.getOrNull(1), false)
                }
                Command.QUIT.name -> {
                    if (assertArgCount(lineParts, output, listOf(0))) continue
                    handleQuitCmd(output)
                    return
                }
                else -> output.err("unknown command")
            }
        }
    }

    private fun handleStatCmd(output: PrintWriter) {
        val mail = mailRepository.getMailListForUser(user.username)
        val octetSizeSum = mail.sumOf { it.sizeInOctets }
        output.ok("${mail.size}${DELIMITER}${octetSizeSum}")
    }

    private fun handleListOrUidlCmd(output: PrintWriter, mailIdStr: String?, isList: Boolean) {
        val mail = mailRepository.getMailListForUser(user.username)

        if (mailIdStr == null) {
            output.ok("${mail.size} messages found")
            mail.forEach { output.sendLine("${it.rowId}${DELIMITER}${if (isList) it.sizeInOctets else it.uidl}") }
            output.sendLine(".")
            return
        }

        val mailAtId = getMailAtId(mail, mailIdStr.toIntOrNull(), output) ?: return
        output.ok("${mailAtId.rowId}${DELIMITER}${if (isList) mailAtId.sizeInOctets else mailAtId.uidl}")
    }

    private fun handleRetrCmd(output: PrintWriter, mailId: Int?) {
        val mail = mailRepository.getMailListForUser(user.username)
        val mailAtId = getMailAtId(mail, mailId, output) ?: return
        output.ok("${mailAtId.sizeInOctets} octets")
        output.sendDotTerminatedMessage(mailAtId.message)
    }

    private fun handleDeleCmd(output: PrintWriter, mailId: Int?) {
        val mail = mailRepository.getMailListForUser(user.username)
        val mailAtId = getMailAtId(mail, mailId, output) ?: return
        val success = mailRepository.markMailAtIdDeleted(mailAtId.id)

        if (success) {
            output.ok("${mailAtId.sizeInOctets} octets")
        } else {
            output.err("failed to delete mail at id ${mailAtId.rowId}")
        }
    }

    private fun handleRsetCmd(output: PrintWriter) {
        val success = mailRepository.unmarkDeletedMail(user.username)

        if (success) {
            output.ok("")
        } else {
            output.err("failed to unmark deleted mail")
        }
    }

    private fun handleQuitCmd(output: PrintWriter) {
        if (!mailRepository.existsMailForDeletion(user.username)) {
            output.ok("")
            return
        }

        val success = mailRepository.deleteMarkedMail(user.username)
        if (success) {
            output.ok("")
        } else {
            output.err("failed to remove mail marked for deletion")
        }
    }

    private fun getMailAtId(mail: List<Mail>, mailId: Int?, output: PrintWriter): Mail? {
        return mail.firstOrNull { it.rowId == mailId }
            ?: run {
                output.err("no such message, only ${mail.size} messages in maildrop")
                null
            }
    }
}