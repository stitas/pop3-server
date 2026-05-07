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

fun printCmd(cmd: String) {
    println("RECEIVED COMMAND: $cmd")
}

fun PrintWriter.sendDotTerminatedMessage(message: String) {
    val normalizedMessage = message
        .replace("\r\n", "\n")
        .replace("\r", "\n")

    val lines = normalizedMessage.split("\n")

    for (line in lines) {
        val safeLine = if (line.startsWith(".")) {
            ".$line"
        } else {
            line
        }

        print(safeLine)
        print("\r\n")
    }

    print(".\r\n")
    flush()
}