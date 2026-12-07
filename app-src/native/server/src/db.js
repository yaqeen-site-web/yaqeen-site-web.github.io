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

  // Older databases were created before human takeover existed; add the columns in place
  // instead of asking anyone to migrate by hand.
  addColumn(db, 'threads', 'human_mode', 'human_mode INTEGER NOT NULL DEFAULT 0');
  addColumn(db, 'threads', 'human_since', 'human_since INTEGER NOT NULL DEFAULT 0');
  addColumn(db, 'threads', 'human_last', 'human_last INTEGER NOT NULL DEFAULT 0');

  return db;
}

function addColumn(db, table, name, ddl) {
  try {
    const cols = db.prepare("SELECT name FROM pragma_table_info('" + table + "')").all();
    if (cols.some(c => c.name === name)) return;
    db.exec('ALTER TABLE ' + table + ' ADD COLUMN ' + ddl);
  } catch (e) {
    // A database that cannot be altered still works for everything except the new column.
  }
}

module.exports = { openDb };
