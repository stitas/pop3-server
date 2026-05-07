const val PORT = 9999
const val GMAIL_POP3_PORT = 995
const val SQL_PATH = "/init.sql"
const val DELIMITER = " "
const val CRLF = "\r\n"
const val OK = "+OK"
const val ERR = "-ERR"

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
    UIDL,
}
