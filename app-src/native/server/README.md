# Yaqeen server

The backend for the Yaqeen app: the catalogue the app already refreshes from, orders, customer
chat, and a catalogue bot that answers without any paid AI service.

One small Node service, one SQLite file, no other moving parts. No secrets, keys or passwords are
in this repository: everything sensitive comes from environment variables at run time.

## Run it locally

```bash
npm install
ADMIN_PASSWORD='choose-one-at-runtime' CATALOG_PATH=../../../app/catalog.json npm start
```

`npm test` starts the real server on a random port against a throwaway database and checks the
whole flow end to end (22 checks: catalogue, threads, tokens, bot answers, orders, admin login,
admin reply, retention).

## Endpoints

| Method | Path | Who | What |
| --- | --- | --- | --- |
| GET | `/health` | anyone | liveness |
| GET | `/catalog` | anyone | the same `catalog.json` the app refreshes from, with an ETag |
| POST | `/threads` | anyone | `{phone, name}` creates (or reuses) a thread and returns a device token |
| GET | `/threads/:id/messages` | customer token | the conversation, oldest first |
| POST | `/threads/:id/messages` | customer token | `{body, lang}`; the bot answers when it is sure |
| POST | `/orders` | anyone | `{name, phone, address, notes, items[]}`; returns the WhatsApp link to hand off |
| POST | `/admin/login` | Ali | `{password, code}` -> a 12-hour admin session token |
| GET | `/admin/threads` | admin | threads, newest activity first |
| GET | `/admin/threads/:id/messages` | admin | one conversation |
| POST | `/admin/threads/:id/reply` | admin | `{body}` |
| POST | `/admin/retention` | admin | delete messages older than `RETENTION_DAYS` (also runs daily) |

## Environment

| Name | Default | Meaning |
| --- | --- | --- |
| `PORT` | 8080 | listen port |
| `DB_PATH` | `server/data/yaqeen.db` | SQLite file (put it on a persistent volume) |
| `CATALOG_PATH` | `app/catalog.json` in the site repo | what `/catalog` serves |
| `ADMIN_PASSWORD` | none | Ali's password. If unset, admin login is disabled, not open |
| `ADMIN_TOTP_SECRET` | none | base32 authenticator secret; when set, the 6-digit code is required |
| `RETENTION_DAYS` | 365 | how long messages are kept |

## The bot

`src/bot.js` answers from the shop's own catalogue plus a small FAQ table (delivery, minimum
order, payment, hours, warranty). Arabic is normalised before matching (diacritics, alef/ya/
ta-marbuta, punctuation) and words are stemmed, so "كابل" matches the section "كابلات" and
"سماعة" matches "سماعات". When nothing scores above the threshold it says a human will reply and
flags the thread instead of guessing. No model, no API key, no per-message cost. If a real LLM is
wanted later it slots in behind the same `answer()` function.

## Security

- Customer access is a random 32-byte device token; only its SHA-256 is stored, and a token can
  only read its own thread.
- Ali's password is stored as scrypt with a per-password salt; the optional TOTP code follows
  RFC 6238 with a one-window drift allowance.
- Every input is length-capped and stripped of control characters before it is stored.
- Request bodies are never logged; there is no analytics and no third-party call in this service.
- Per-IP rate limit (60 requests a minute), 32 KB body limit, `nosniff` and `no-referrer` headers.
- Messages are deleted after `RETENTION_DAYS`.

## Not built yet

Push notifications, file/photo attachments in chat, WhatsApp Business API integration, and the
admin screens inside the app. The server is ready for all four; none of them exist yet.
