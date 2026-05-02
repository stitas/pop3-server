import java.io.PrintWriter

const val USER_DATAFILE = "users.txt"

const val DELIMITER = " "
private const val CRLF = "\r\n"
private const val OK = "+OK"
private const val ERR = "-ERR"
private const val DEBUG = "~DEB"

enum class Command() {
    USER,
    PASS,
    QUIT
}

enum class State() {
    AUTHENTICATION,
    TRANSACTION,
    UPDATE
}

fun PrintWriter.sendLine(message: String) {
    printf("$message$CRLF")
    flush()
}

fun PrintWriter.ok(message: String) {
    sendLine("$OK$DELIMITER$message")
}

fun PrintWriter.err(message: String) {
    sendLine("$ERR$DELIMITER$message")
}

fun PrintWriter.debug(message: String) {
    sendLine("$DEBUG$DELIMITER$message")
}
