'use strict';
const { DatabaseSync } = require('node:sqlite');

/** Opens (and creates) the SQLite database. One file, no server, no ORM. */
function openDb(path) {
  const db = new DatabaseSync(path);
  db.exec(`
    PRAGMA journal_mode = WAL;
    PRAGMA foreign_keys = ON;

    CREATE TABLE IF NOT EXISTS threads (
      id       TEXT PRIMARY KEY,
      phone    TEXT NOT NULL,
      name     TEXT NOT NULL,
      created  INTEGER NOT NULL,
      last     INTEGER NOT NULL,
      human_ping INTEGER NOT NULL DEFAULT 0
    );
    CREATE UNIQUE INDEX IF NOT EXISTS threads_phone ON threads(phone);

    CREATE TABLE IF NOT EXISTS tokens (
      hash   TEXT PRIMARY KEY,
      thread TEXT NOT NULL REFERENCES threads(id) ON DELETE CASCADE,
      created INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS messages (
      id      TEXT PRIMARY KEY,
      thread  TEXT NOT NULL REFERENCES threads(id) ON DELETE CASCADE,
      author  TEXT NOT NULL,
      body    TEXT NOT NULL,
      ts      INTEGER NOT NULL
    );
    CREATE INDEX IF NOT EXISTS messages_thread ON messages(thread, ts);

    CREATE TABLE IF NOT EXISTS orders (
      id     TEXT PRIMARY KEY,
      thread TEXT,
      phone  TEXT NOT NULL,
      name   TEXT NOT NULL,
      body   TEXT NOT NULL,
      ts     INTEGER NOT NULL
    );

    CREATE TABLE IF NOT EXISTS admin_sessions (
      hash    TEXT PRIMARY KEY,
      created INTEGER NOT NULL,
      expires INTEGER NOT NULL
    );
  `);
  return db;
}

module.exports = { openDb };
