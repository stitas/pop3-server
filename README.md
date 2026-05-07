# POP3 Protocol Server

This project is a custom **POP3 protocol server implementation** built for a university project.

The server allows a mail client such as Thunderbird to connect to a local POP3 server, authenticate users, list mailbox messages, retrieve emails, and delete messages according to the POP3 protocol.

## About POP3

POP3, or **Post Office Protocol version 3**, is an email retrieval protocol used by mail clients to download messages from a mail server. A POP3 client connects to a server, authenticates with a username and password, lists available messages, retrieves messages, and can optionally mark them for deletion.

POP3 is a simple text-based protocol where the client sends commands and the server responds with status lines such as `+OK` or `-ERR`.

This project was implemented based on the official POP3 specification:

[POP3 RFC 1939 Documentation](https://www.ietf.org/rfc/rfc1939.txt)

## Technologies Used

The project is implemented using:

- **Kotlin**
- **SQLite** as the database
- **Sockets API** for POP3 network communication
- **Mailpit** as an external SMTP testing server
- **Java HTTP Client** for importing messages from Mailpit
- **Gmail POP3 access** for Gmail proxy functionality

No external POP3 server framework was used. The POP3 protocol communication is handled manually through socket connections.

## Core POP3 Features

The custom POP3 server supports core POP3 functionality, including:

- User authentication
- Mailbox locking for local users
- `STAT`
- `LIST`
- `RETR`
- `DELE`
- `RSET`
- `NOOP`
- `UIDL`
- `QUIT`
- Dot-terminated message responses
- Dot-stuffing for retrieved messages
- Persistent message storage using SQLite

## Database

SQLite is used to store:

- Users
- Passwords
- Mail messages
- Message deletion state
- Message UIDL values
- Imported SMTP message tracking

The database allows the server to keep mailbox data persistent between server runs.

## Thunderbird Testing

The server was tested using the **Thunderbird** email client.

Thunderbird was configured to connect to the local POP3 server running on `localhost`. After implementing the required POP3 behavior, including `UIDL` and correct deletion handling, the server successfully worked with Thunderbird and was able to retrieve messages from the custom POP3 mailbox.

Example incoming server configuration:

```text
Protocol: POP3
Server: 127.0.0.1
Port: 9999
Connection security: None
Authentication method: Normal password
Username: user
Password: pass
```

The exact port may depend on the project configuration.

## SMTP Support

The project also supports receiving mail through an external SMTP server.

Instead of implementing SMTP manually inside the Kotlin server, the project uses **Mailpit**, an already-built SMTP testing server that can run through Docker. Mailpit receives emails sent by Thunderbird and exposes them through an HTTP API.

The Kotlin application includes a **Mailpit importer** that checks Mailpit for new messages and imports them into the SQLite mailbox database. After that, the messages can be downloaded through the custom POP3 server.

The flow is:

```text
Thunderbird sends email
        |
        v
Mailpit SMTP server
        |
        v
Mailpit HTTP API
        |
        v
Kotlin Mailpit importer
        |
        v
SQLite mail table
        |
        v
Custom POP3 server
        |
        v
Thunderbird downloads email
```

Example Mailpit Docker command:

```bash
docker run --rm -p 1025:1025 -p 8025:8025 axllent/mailpit
```

Example Thunderbird outgoing SMTP configuration:

```text
Server: 127.0.0.1
Port: 1025
Connection security: None
Authentication method: No authentication
```

The Mailpit importer checks whether Mailpit is online before starting. If Mailpit is not running, the importer prints an information message and skips the import loop.

## Gmail Proxy Functionality

The project also includes Gmail proxy functionality.

In this project, Gmail proxying means that the application can retrieve messages from a configured Gmail mailbox and import them into the local server mailbox. The messages are then served to Thunderbird through the custom POP3 server.

The current Gmail proxy flow is:

```text
Configured Gmail mailbox
        |
        v
Gmail POP3 server
        |
        v
Kotlin Gmail sync service
        |
        v
SQLite mail table
        |
        v
Custom POP3 server
        |
        v
Thunderbird
```

The Gmail sync service connects to Gmail using Gmail POP3 access, retrieves messages from the specified Gmail account, stores them in the local SQLite mailbox, and assigns stable UIDL values so the POP3 server can expose them correctly.

The Gmail mailbox credentials are configured in the SERVER class:

```kotlin
try {
    GmailSyncService().sync(
        username = user.username,
        email = "YOUR_EMAIL",
        appPassword = "YOUR_APP_PASSWORD"
    )
} catch (e: Exception) {
    println("Gmail auth failed with err message:")
    println(e.message)
    println("SKIPPING")
}
```

For Gmail access, a Google App Password should be used instead of the normal Gmail account password.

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
+OK 4 1200
LIST
+OK 4 messages found
1 245
2 310
3 290
4 355
.
UIDL
+OK 4 messages found
1 local-1
2 local-2
3 local-3
4 local-4
.
RETR 1
+OK 245 octets
From: welcome@example.com
To: user@localhost
Subject: Welcome

Hello user,

Welcome to your test POP3 mailbox.
.
QUIT
+OK
```

## Running the Project

1. Start Mailpit if SMTP importing is needed:

```bash
docker run --rm -p 1025:1025 -p 8025:8025 axllent/mailpit
```

2. Start the Kotlin application.

3. Configure Thunderbird to use the custom POP3 server as the incoming mail server.

4. Configure Thunderbird to use Mailpit as the outgoing SMTP server if testing SMTP sending.

## Notes

This project is intended for educational purposes. It demonstrates how the POP3 protocol works internally and how a basic mail retrieval server can be implemented using raw sockets.

SMTP receiving is handled through Mailpit and an importer service, while Gmail proxy functionality imports messages from a configured Gmail mailbox into the local SQLite mailbox.
