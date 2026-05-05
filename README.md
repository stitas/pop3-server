# POP3 Protocol Server

This project is a custom **POP3 protocol server implementation** built for a university project.

## About POP3

POP3, or **Post Office Protocol version 3**, is an email retrieval protocol used by mail clients to download messages from a mail server. A POP3 client connects to a server, authenticates with a username and password, lists available messages, retrieves messages, and can optionally mark them for deletion. POP3 is a relatively simple text-based protocol where the client and server communicate using commands and responses.

This project was implemented based on the official POP3 specification:

[POP3 RFC 1939 Documentation](https://www.ietf.org/rfc/rfc1939.txt)

## Technologies Used

The server is implemented using:

- **Kotlin**
- **SQLite** as the database
- **Sockets API** for network communication

No external mail server framework was used. The POP3 protocol communication is handled manually through socket connections.

## Features

The server supports core POP3 functionality, including:

- User authentication
- Listing messages
- Retrieving messages
- Deleting messages
- Resetting deleted messages during a session
- Returning message sizes
- Returning unique message identifiers with `UIDL`

## Database

SQLite is used to store:

- Users
- Passwords
- Mail messages
- Message deletion state

The database allows the server to keep mailbox data persistent between server runs.

## Testing

The server was tested using the **Thunderbird** email client.

Thunderbird was configured to connect to the local POP3 server running on `localhost`. After implementing the necessary POP3 commands, including `UIDL`, the server successfully worked with Thunderbird and was able to retrieve messages from the custom POP3 mailbox.

## Running the Server

Start the Kotlin application. The server will listen for POP3 client connections on the configured host and port.

Example configuration:

```text
Host: localhost
Port: 9999
Username: user
Password: pass
```

The exact port may depend on your project configuration. A non-privileged port such as `1100` or `1110` is recommended during development because the default POP3 port `110` may require administrator/root permissions.

## Example POP3 Session

A simple manual test can be done using `telnet` or `nc`:

```bash
telnet localhost 9999
```

Example session:

```text
+OK POP3 server ready
USER user
+OK mailbox for user user found
PASS pass
+OK user user logged in
STAT
+OK 4 1217
LIST
+OK 4 messages found
1 289
2 293
3 317
4 318
.
LIST 2
+OK 2 293
RETR 2
+OK 293 octets
From: friend@example.com
To: user@localhost
Subject: Hello again
Date: Tue, 05 May 2026 10:05:00 +0300
Message-ID: <mail-2@localhost>
MIME-Version: 1.0
Content-Type: text/plain

Hi user,

This is the second test email.
If you can read this in Thunderbird, RETR is working correctly.
.
DEL 2
-ERR unknown command
DELE 2
+OK 293 octets
LIST
+OK 3 messages found
1 289
3 317
4 318
.
QUIT
+OK 
```