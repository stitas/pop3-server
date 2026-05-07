-- =========================
-- USERS TABLE
-- =========================
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    username TEXT NOT NULL,
    password TEXT NOT NULL,
    locked INTEGER NOT NULL
);

INSERT OR REPLACE INTO users (id, username, password, locked)
VALUES (1, 'user', 'pass', 0);

INSERT OR REPLACE INTO users (id, username, password, locked)
VALUES (2, 'admin', 'pass', 0);

-- =========================
-- SMTP TABLE
-- =========================

CREATE TABLE IF NOT EXISTS smtp_imports (
    mailpit_id TEXT PRIMARY KEY
);

-- =========================
-- MAIL TABLE
-- =========================
CREATE TABLE IF NOT EXISTS mail (
    id INTEGER PRIMARY KEY,
    owner_username TEXT NOT NULL,
    message TEXT NOT NULL,
    deleted INTEGER NOT NULL,
    uidl TEXT
);

CREATE UNIQUE INDEX IF NOT EXISTS idx_mail_owner_uidl
    ON mail(owner_username, uidl);

-- =========================
-- USER MAIL
-- =========================

INSERT OR REPLACE INTO mail (id, owner_username, message, deleted)
VALUES (
   1,
   'user',
   'From: welcome@example.com' || char(13) || char(10) ||
   'To: user@localhost' || char(13) || char(10) ||
   'Subject: Welcome to your mailbox' || char(13) || char(10) ||
   'Date: Tue, 05 May 2026 10:00:00 +0300' || char(13) || char(10) ||
   'Message-ID: <mail-1@localhost>' || char(13) || char(10) ||
   'MIME-Version: 1.0' || char(13) || char(10) ||
   'Content-Type: text/plain' || char(13) || char(10) ||
   char(13) || char(10) ||
   'Hello user,' || char(13) || char(10) ||
   char(13) || char(10) ||
   'Welcome to your test POP3 mailbox.' || char(13) || char(10) ||
   'This is your first dummy email message.',
   0
);

-- =========================
-- ADMIN MAIL
-- =========================

INSERT OR REPLACE INTO mail (id, owner_username, message, deleted)
VALUES (
   4,
   'admin',
   'From: monitor@example.com' || char(13) || char(10) ||
   'To: admin@localhost' || char(13) || char(10) ||
   'Subject: Admin notice: system check' || char(13) || char(10) ||
   'Date: Tue, 05 May 2026 10:15:00 +0300' || char(13) || char(10) ||
   'Message-ID: <mail-4@localhost>' || char(13) || char(10) ||
   'MIME-Version: 1.0' || char(13) || char(10) ||
   'Content-Type: text/plain' || char(13) || char(10) ||
   char(13) || char(10) ||
   'Hello admin,' || char(13) || char(10) ||
   char(13) || char(10) ||
   'This is a dummy system check email for the admin account.',
   0
);

INSERT OR REPLACE INTO mail (id, owner_username, message, deleted)
VALUES (
   5,
   'admin',
   'From: maintenance@example.com' || char(13) || char(10) ||
   'To: admin@localhost' || char(13) || char(10) ||
   'Subject: Maintenance window' || char(13) || char(10) ||
   'Date: Tue, 05 May 2026 10:20:00 +0300' || char(13) || char(10) ||
   'Message-ID: <mail-5@localhost>' || char(13) || char(10) ||
   'MIME-Version: 1.0' || char(13) || char(10) ||
   'Content-Type: text/plain' || char(13) || char(10) ||
   char(13) || char(10) ||
   'Maintenance notice:' || char(13) || char(10) ||
   char(13) || char(10) ||
   'The test mail server will be checked during the maintenance window.' || char(13) || char(10) ||
   'No real emails are being sent.',
   0
);