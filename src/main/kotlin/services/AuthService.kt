package services

import DELIMITER
import assertArgCount
import err
import models.User
import ok
import printCmd
import repositories.UserRepository
import java.io.BufferedReader
import java.io.PrintWriter

class AuthService(
    private val userRepository: UserRepository = UserRepository()
) {
    fun runAuthFlow(input: BufferedReader, output: PrintWriter): User? {
        var user: User? = null

        while (true) {
            val line = input.readLine() ?: continue
            printCmd(line)
            val lineParts = line.split(DELIMITER, limit = 2)

            when (lineParts[0]) {
                Command.USER.name -> {
                    if (assertArgCount(lineParts, output, listOf(1))) continue
                    user = processUserCmd(lineParts[1], output)
                }
                Command.PASS.name -> {
                    if (assertArgCount(lineParts, output, listOf(1))) continue
                    user = processPassCmd(user, lineParts[1], output)
                    if (user != null) return user
                }
                Command.QUIT.name -> {
                    output.ok("quiting auth state")
                    return null
                }
                else -> output.err("unknown command")
            }
        }
    }

    fun unlockUser(username: String): Boolean {
        return userRepository.unlockUser(username)
    }

    private fun processUserCmd(username: String, output: PrintWriter): User? {
        val user = userRepository.findByUsername(username)

        if (user == null) {
            output.err("sorry no mailbox for user $username here")
            return null
        }

        output.ok("mailbox for user $username found")
        return user
    }

    private fun processPassCmd(user:User?, password: String, output: PrintWriter): User? {
        if (user == null) {
            output.err("can't enter PASS before USER")
            return null
        }

        if (user.password != password) {
            output.err("PASS for ${user.username} incorrect")
            return null
        }

        if (user.locked) {
            output.err("user already in active session")
            return null
        }

        if (!userRepository.lockUser(user.username)) {
            output.err("failed to lock user")
            return null
        }

        output.ok("user ${user.username} logged in")
        return user
    }
}