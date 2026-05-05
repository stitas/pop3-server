package services

import DELIMITER
import err
import models.User
import ok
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
            val lineParts = line.split(DELIMITER, limit = 2)

            when (lineParts[0]) {
                Command.USER.name -> {
                    if (assertTwoArgs(lineParts, output)) {
                        user = processUserCmd(lineParts[1], output)
                    }
                }
                Command.PASS.name -> {
                    if (assertTwoArgs(lineParts, output)) {
                        user = processPassCmd(user, lineParts[1], output)
                        if (user != null) return user
                    }
                }
                Command.QUIT.name -> {
                    output.ok("quiting auth state")
                    return null
                }
                else -> output.err("unknown command")
            }
        }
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

        output.ok("user ${user.username} logged in")
        return user
    }

    private fun assertTwoArgs(parts: List<String>, output: PrintWriter): Boolean {
        if (parts.size != 2) {
            output.err("command expects 1 argument")
            return false
        }
        return true
    }
}