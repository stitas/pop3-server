-- =========================
-- USERS TABLE
-- =========================
CREATE TABLE IF NOT EXISTS users (
    id INTEGER PRIMARY KEY,
    username TEXT NOT NULL,
    password TEXT NOT NULL,
    locked INTEGER NOT NULL
);

INSERT INTO users (id, username, password, locked)
SELECT 1, 'user', 'pass', 0
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 1);

INSERT INTO users (id, username, password, locked)
SELECT 2, 'admin', 'pass', 0
WHERE NOT EXISTS (SELECT 1 FROM users WHERE id = 2);

-- =========================
-- MAIL TABLE
-- =========================
CREATE TABLE IF NOT EXISTS mail (
    id INTEGER PRIMARY KEY,
    owner_username TEXT NOT NULL,
    message TEXT NOT NULL,
    deleted INTEGER NOT NULL
);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 1, 'user', 'Welcome mail', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 1);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 2, 'user', 'Second mail - hello again', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 2);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 3, 'user', 'Third mail - system update', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 3);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 4, 'admin', 'Admin notice: system check', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 4);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 5, 'admin', 'Admin mail: maintenance window', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 5);

INSERT INTO mail (id, owner_username, message, deleted)
SELECT 6, 'user', 'Final test message', 0
WHERE NOT EXISTS (SELECT 1 FROM mail WHERE id = 6);