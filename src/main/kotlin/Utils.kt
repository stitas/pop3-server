import java.io.PrintWriter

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