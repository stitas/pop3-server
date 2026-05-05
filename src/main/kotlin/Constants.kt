import java.io.PrintWriter

const val PORT = 9999
const val SQL_PATH = "/init.sql"
const val DELIMITER = " "

private const val CRLF = "\r\n"
private const val OK = "+OK"
private const val ERR = "-ERR"

enum class Command() {
    USER,
    PASS,
    QUIT,
    STAT,
    LIST,
    RETR,
    DELE,
    RSET,
    NOOP,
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

fun assertArgCount(parts: List<String>, output: PrintWriter, expectedArgCount: List<Int>): Boolean {
    if (!expectedArgCount.contains(parts.size - 1)) {
        output.err("invalid number of args")
        return true
    }
    return false
}
