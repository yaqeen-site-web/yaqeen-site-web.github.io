'use strict';
/**
 * Yaqeen backend. One small Fastify service plus one SQLite file.
 *
 *   GET  /health
 *   GET  /catalog                       the same JSON the app already refreshes from
 *   POST /threads                       {phone, name} -> {threadId, token}
 *   GET  /threads/:id/messages          customer, Bearer token
 *   POST /threads/:id/messages          customer, Bearer token, {body}
 *   POST /orders                        {name, phone, address, notes, items[]}
 *   POST /admin/login                   {password, code?} -> {token}
 *   GET  /admin/threads                 admin
 *   GET  /admin/threads/:id/messages    admin
 *   POST /admin/threads/:id/reply       admin, {body}  (switches the thread to human mode)
 *   POST /admin/threads/:id/takeover    admin, {on}    end or start human takeover by hand
 *   POST /admin/retention               admin: delete messages older than RETENTION_DAYS
 *
 * Nothing here logs a message body, a phone number or a password.
 */
const path = require('node:path');
const fs = require('node:fs');
const crypto = require('node:crypto');
const Fastify = require('fastify');
const { openDb } = require('./db');
const { newToken, sha256, verifyPassword, verifyTotp, hashPassword } = require('./auth');
const bot = require('./bot');
const llm = require('./llm');

const PORT = Number(process.env.PORT || 8080);
const HOST = process.env.HOST || '0.0.0.0';
const DB_PATH = process.env.DB_PATH || path.join(__dirname, '..', 'data', 'yaqeen.db');
const CATALOG_PATH = process.env.CATALOG_PATH || path.join(__dirname, '..', '..', '..', 'app', 'catalog.json');
const ADMIN_PASSWORD = process.env.ADMIN_PASSWORD || '';
const ADMIN_TOTP_SECRET = process.env.ADMIN_TOTP_SECRET || '';
const RETENTION_DAYS = Number(process.env.RETENTION_DAYS || 365);
// How long a thread stays with a human before the bot may answer again on its own.
const HUMAN_IDLE_HOURS = Number(process.env.HUMAN_IDLE_HOURS || 6);
const VERSION = '0.1.0';
const ADMIN_SESSION_HOURS = 12;

fs.mkdirSync(path.dirname(DB_PATH), { recursive: true });
const db = openDb(DB_PATH);
const adminHash = ADMIN_PASSWORD ? hashPassword(ADMIN_PASSWORD) : '';

const q = {
  threadByPhone: db.prepare('SELECT * FROM threads WHERE phone = ?'),
  threadById: db.prepare('SELECT * FROM threads WHERE id = ?'),
  insertThread: db.prepare('INSERT INTO threads (id, phone, name, created, last, human_ping) VALUES (?,?,?,?,?,0)'),
  touchThread: db.prepare('UPDATE threads SET last = ? WHERE id = ?'),
  pingThread: db.prepare('UPDATE threads SET human_ping = ? WHERE id = ?'),
  insertToken: db.prepare('INSERT INTO tokens (hash, thread, created) VALUES (?,?,?)'),
  deleteMessages: db.prepare('DELETE FROM messages WHERE thread = ?'),
  deleteTokens: db.prepare('DELETE FROM tokens WHERE thread = ?'),
  deleteThread: db.prepare('DELETE FROM threads WHERE id = ?'),
  tokenByHash: db.prepare('SELECT * FROM tokens WHERE hash = ?'),
  insertMessage: db.prepare('INSERT INTO messages (id, thread, author, body, ts) VALUES (?,?,?,?,?)'),
  messagesOf: db.prepare('SELECT id, author, body, ts FROM messages WHERE thread = ? ORDER BY ts ASC LIMIT 500'),
  recentFromAdmin: db.prepare("SELECT COUNT(*) AS n FROM messages WHERE thread = ? AND author = 'admin' AND ts > ?"),
  insertOrder: db.prepare('INSERT INTO orders (id, thread, phone, name, body, ts) VALUES (?,?,?,?,?,?)'),
  threads: db.prepare('SELECT id, phone, name, last, human_mode, human_since FROM threads ORDER BY last DESC LIMIT 200'),
  setHuman: db.prepare('UPDATE threads SET human_mode = ?, human_since = ?, human_last = ? WHERE id = ?'),
  insertSession: db.prepare('INSERT INTO admin_sessions (hash, created, expires) VALUES (?,?,?)'),
  sessionByHash: db.prepare('SELECT * FROM admin_sessions WHERE hash = ?'),
  purgeMessages: db.prepare('DELETE FROM messages WHERE ts < ?'),
  purgeSessions: db.prepare('DELETE FROM admin_sessions WHERE expires < ?')
};

const now = () => Date.now();
const id = () => crypto.randomBytes(12).toString('hex');

function clean(v, max) {
  return String(v == null ? '' : v)
    .replace(/[\u0000-\u001f\u007f]/g, ' ')
    .replace(/\s+/g, ' ')
    .trim()
    .slice(0, max);
}
const digits = v => String(v || '').replace(/[^0-9]/g, '');

// ---- rate limit: a small token bucket per IP, in memory. Good enough for one small shop.
const buckets = new Map();
function rateLimited(ip, limit = 60, windowMs = 60000) {
  const t = now();
  const b = buckets.get(ip);
  if (!b || t - b.start > windowMs) { buckets.set(ip, { start: t, n: 1 }); return false; }
  b.n += 1;
  return b.n > limit;
}

const CATALOG_URL = process.env.CATALOG_URL || 'https://yaqeen-site-web.github.io/app/catalog.json';

let catalogCache = { mtime: 0, body: null };
let urlBody = null;

// The site rebuilds app/catalog.json on every push, so the running server follows that file
// instead of shipping its own copy: prices and sizes reach the app and the chat without a redeploy.
async function refreshFromUrl() {
  if (!CATALOG_URL || CATALOG_URL === 'none') return;
  try {
    const res = await fetch(CATALOG_URL, { headers: { 'cache-control': 'no-cache' } });
    if (!res.ok) return;
    const body = await res.json();
    if (body && Array.isArray(body.products) && body.products.length) urlBody = body;
  } catch (e) {
    // keep whatever we had: the last good copy, or the local file
  }
}

function readCatalog() {
  if (urlBody) return urlBody;
  try {
    const st = fs.statSync(CATALOG_PATH);
    if (st.mtimeMs !== catalogCache.mtime) {
      catalogCache = { mtime: st.mtimeMs, body: JSON.parse(fs.readFileSync(CATALOG_PATH, 'utf8')) };
    }
  } catch (e) {
    // no local copy: we rely on the version fetched from CATALOG_URL
  }
  return catalogCache.body;
}

function whatsappText(order, catalogue) {
  const lines = ['طلب جديد من تطبيق يقين', ''];
  let i = 1;
  for (const it of order.items) {
    const p = ((catalogue && catalogue.products) || []).find(x => x.id === it.id);
    const name = p ? p.ar : 'منتج ' + it.id;
    const size = it.size ? ' — ' + it.size : '';
    const price = p && p.price > 0 ? ' — ' + p.price + ' ج.م' : '';
    lines.push(i++ + ') ' + name + size + ' — ' + it.qty + ' ' + (p ? p.unitAr : '') + price);
  }
  lines.push('');
  lines.push('الاسم: ' + order.name);
  lines.push('الموبايل: ' + order.phone);
  lines.push('العنوان: ' + order.address);
  if (order.notes) lines.push('ملاحظات: ' + order.notes);
  return lines.join('\n');
}

const app = Fastify({ bodyLimit: 32768, logger: false, trustProxy: false });

app.addHook('onRequest', async (req, reply) => {
  reply.header('x-content-type-options', 'nosniff');
  reply.header('referrer-policy', 'no-referrer');
  reply.header('cache-control', 'no-store');
  if (rateLimited(req.ip)) return reply.code(429).send({ error: 'slow_down' });
});

function customerThread(req, reply, done) {
  const auth = String(req.headers.authorization || '');
  const token = auth.startsWith('Bearer ') ? auth.slice(7) : '';
  const row = token ? q.tokenByHash.get(sha256(token)) : null;
  if (!row) { reply.code(401).send({ error: 'unauthorized' }); return; }
  const thread = q.threadById.get(row.thread);
  if (!thread) { reply.code(401).send({ error: 'unauthorized' }); return; }
  req.thread = thread;
  done();
}

function adminOnly(req, reply, done) {
  const auth = String(req.headers.authorization || '');
  const token = auth.startsWith('Bearer ') ? auth.slice(7) : '';
  const row = token ? q.sessionByHash.get(sha256(token)) : null;
  if (!row || row.expires < now()) { reply.code(401).send({ error: 'unauthorized' }); return; }
  done();
}

refreshFromUrl();
setInterval(refreshFromUrl, 5 * 60 * 1000).unref();

app.get('/', async (req, reply) => {
  // A plain page for the person who opens the URL in a browser. It must never throw:
  // if the catalogue is missing it still renders and says so.
  let count = '\u2014';
  let ok = false;
  try {
    const cat = readCatalog();
    if (cat && Array.isArray(cat.products) && cat.products.length) { count = String(cat.products.length); ok = true; }
  } catch (e) {
    count = '\u2014';
  }
  const colour = ok ? '#1f9d55' : '#b7791f';
  const status = ok ? '\u0634\u063a\u0627\u0644' : '\u0634\u063a\u0627\u0644 \u00b7 \u0627\u0644\u0643\u062a\u0627\u0644\u0648\u062c \u0645\u0634 \u0645\u062a\u0627\u062d \u062f\u0644\u0648\u0642\u062a\u064a';
  const html = '<!doctype html><html lang="ar" dir="rtl"><head><meta charset="utf-8">'
    + '<meta name="viewport" content="width=device-width,initial-scale=1">'
    + '<title>\u064a\u0642\u064a\u0646 API</title><style>'
    + 'body{margin:0;background:#0b0b0c;color:#f5f2ea;font-family:system-ui,-apple-system,"Segoe UI",Tahoma,sans-serif;'
    + 'display:flex;min-height:100vh;align-items:center;justify-content:center}'
    + '.card{width:min(92vw,460px);background:#141416;border:1px solid #26262a;border-radius:16px;padding:28px}'
    + 'h1{font-size:22px;margin:0 0 4px;letter-spacing:.04em}'
    + '.sub{color:#9a9a9f;font-size:13px;margin:0 0 20px}'
    + '.row{display:flex;justify-content:space-between;padding:12px 0;border-top:1px solid #222226;font-size:14px}'
    + '.k{color:#9a9a9f}.v{font-weight:600}'
    + '.dot{display:inline-block;width:8px;height:8px;border-radius:50%;background:' + colour + ';margin-inline-end:8px}'
    + 'a{color:#d9b46a;text-decoration:none;border-bottom:1px solid #4a3d22}'
    + '</style></head><body><div class="card">'
    + '<h1>\u064a\u0642\u064a\u0646 API</h1><p class="sub">\u062e\u062f\u0645\u0629 \u0627\u0644\u0645\u062a\u062c\u0631 \u0648\u0627\u0644\u0634\u0627\u062a</p>'
    + '<div class="row"><span class="k">\u0627\u0644\u062d\u0627\u0644\u0629</span><span class="v"><span class="dot"></span>' + status + '</span></div>'
    + '<div class="row"><span class="k">\u0639\u062f\u062f \u0627\u0644\u0645\u0646\u062a\u062c\u0627\u062a</span><span class="v">' + count + '</span></div>'
    + '<div class="row"><span class="k">\u0627\u0644\u0625\u0635\u062f\u0627\u0631</span><span class="v">' + VERSION + '</span></div>'
    + '<div class="row"><span class="k">\u0641\u062d\u0635 \u0627\u0644\u0633\u0631\u064a\u0639</span><span class="v"><a href="/health">/health</a></span></div>'
    + '<div class="row"><span class="k">\u0627\u0644\u0643\u062a\u0627\u0644\u0648\u062c</span><span class="v"><a href="/catalog">/catalog</a></span></div>'
    + '</div></body></html>';
  reply.header('content-type', 'text/html; charset=utf-8');
  return reply.send(html);
});

app.delete('/admin/threads/:id', { preHandler: adminOnly }, async (req, reply) => {
  const id = String(req.params.id || '');
  if (!id) return reply.code(400).send({ error: 'bad_id' });
  q.deleteMessages.run(id);
  q.deleteTokens.run(id);
  q.deleteThread.run(id);
  return { ok: true };
});

app.get('/health', async () => ({ ok: true, ts: now() }));

app.get('/catalog', async (req, reply) => {
  const body = readCatalog();
  if (!body) return reply.code(503).send({ error: 'catalog_unavailable' });
  const etag = '"' + (body.version || 0) + '"';
  if (req.headers['if-none-match'] === etag) return reply.code(304).send();
  reply.header('etag', etag);
  reply.header('cache-control', 'public, max-age=60');
  return body;
});

app.post('/threads', async (req, reply) => {
  const phone = digits(req.body && req.body.phone);
  const name = clean(req.body && req.body.name, 60);
  if (phone.length < 10 || phone.length > 15) return reply.code(400).send({ error: 'bad_phone' });
  if (name.length < 2) return reply.code(400).send({ error: 'bad_name' });
  let thread = q.threadByPhone.get(phone);
  const t = now();
  if (!thread) {
    thread = { id: id(), phone, name, created: t, last: t };
    q.insertThread.run(thread.id, phone, name, t, t);
  } else {
    q.touchThread.run(t, thread.id);
  }
  const token = newToken();
  q.insertToken.run(sha256(token), thread.id, t);
  return { threadId: thread.id, token, name: thread.name };
});

app.get('/threads/:id/messages', { preHandler: customerThread }, async (req, reply) => {
  if (req.params.id !== req.thread.id) return reply.code(403).send({ error: 'forbidden' });
  return { messages: q.messagesOf.all(req.thread.id) };
});

app.post('/threads/:id/messages', { preHandler: customerThread }, async (req, reply) => {
  if (req.params.id !== req.thread.id) return reply.code(403).send({ error: 'forbidden' });
  const body = clean(req.body && req.body.body, 1000);
  if (!body) return reply.code(400).send({ error: 'empty' });
  const t = now();
  q.insertMessage.run(id(), req.thread.id, 'customer', body, t);
  q.touchThread.run(t, req.thread.id);

  // Human takeover. Once a human has answered in this thread the bot stays out of it: the
  // message is stored and shown to the admin, but nothing is generated. The bot comes back
  // only when the admin hands the thread back, or after HUMAN_IDLE_HOURS with no human
  // message at all in the thread.
  if (req.thread.human_mode) {
    const idleMs = HUMAN_IDLE_HOURS * 3600 * 1000;
    if (t - (req.thread.human_last || 0) > idleMs) {
      q.setHuman.run(0, 0, 0, req.thread.id);
    } else {
      return { ok: true, bot: false, human: true };
    }
  }

  // The bot answers when it is confident. Otherwise the customer hears from a human once,
  // not on every message.
  // A language model answers when it is switched on and healthy; the rules engine answers
  // whenever it is off, slow, rate-limited or broken. No customer is ever left without a reply.
  // The rules engine runs first for the things that must not be left to a model: refunds,
  // complaints and anything it is not sure about go to a human, and a model never overrides that.
  const rules = bot.answer(body, readCatalog(), req.body && req.body.lang);
  let a = rules;
  if (llm.enabled() && !rules.human && rules.kind !== 'none') {
    const r = await llm.reply(body, readCatalog(), req.body && req.body.lang);
    if (r.ok) a = { reply: r.reply, kind: 'llm', productIds: [], human: false };
    else app.log.warn({ err: r.error, ms: r.ms }, 'llm fallback to rules');
  }
  if (a.reply) q.insertMessage.run(id(), req.thread.id, 'bot', a.reply, now());
  const needsHuman = a.kind === 'none' || a.human === true;
  if (!needsHuman) return { ok: true, bot: true };
  const recentAdmin = q.recentFromAdmin.get(req.thread.id, t - 24 * 3600 * 1000).n;
  const lastPing = req.thread.human_ping || 0;
  if (recentAdmin === 0 && t - lastPing > 3600 * 1000) {
    if (!a.reply) {
      q.insertMessage.run(id(), req.thread.id, 'bot',
        'استلمنا رسالتك وهنرد عليك في أقرب وقت. لو مستعجل، ابعت لنا على واتساب.', now());
    }
    q.pingThread.run(t, req.thread.id);
  }
  return { ok: true, bot: false };
});

app.post('/orders', async (req, reply) => {
  const b = req.body || {};
  const name = clean(b.name, 60);
  const phone = digits(b.phone);
  const address = clean(b.address, 200);
  const notes = clean(b.notes, 300);
  const items = Array.isArray(b.items) ? b.items.slice(0, 60) : [];
  if (name.length < 2) return reply.code(400).send({ error: 'bad_name' });
  if (phone.length < 10 || phone.length > 15) return reply.code(400).send({ error: 'bad_phone' });
  if (address.length < 5) return reply.code(400).send({ error: 'bad_address' });
  if (!items.length) return reply.code(400).send({ error: 'empty_cart' });
  const cleanItems = items
    .map(it => ({ id: Number(it.id), qty: Math.max(1, Math.min(9999, Number(it.qty) || 1)), size: clean(it.size, 40) }))
    .filter(it => it.id > 0);
  if (!cleanItems.length) return reply.code(400).send({ error: 'empty_cart' });

  const order = { name, phone, address, notes, items: cleanItems };
  const text = whatsappText(order, readCatalog());
  const thread = q.threadByPhone.get(phone);
  q.insertOrder.run(id(), thread ? thread.id : null, phone, name, text, now());
  const wa = (readCatalog() && readCatalog().whatsapp) || '201273474911';
  return { ok: true, whatsappUrl: 'https://wa.me/' + wa + '?text=' + encodeURIComponent(text) };
});

app.post('/admin/login', async (req, reply) => {
  if (!adminHash) return reply.code(503).send({ error: 'admin_not_configured' });
  const password = String((req.body && req.body.password) || '');
  if (!verifyPassword(password, adminHash)) return reply.code(401).send({ error: 'unauthorized' });
  if (ADMIN_TOTP_SECRET && !verifyTotp(ADMIN_TOTP_SECRET, req.body && req.body.code)) {
    return reply.code(401).send({ error: 'bad_code' });
  }
  const token = newToken();
  const t = now();
  q.insertSession.run(sha256(token), t, t + ADMIN_SESSION_HOURS * 3600 * 1000);
  return { token, expires: t + ADMIN_SESSION_HOURS * 3600 * 1000 };
});

app.get('/admin/threads', { preHandler: adminOnly }, async () => ({ threads: q.threads.all() }));

app.get('/admin/threads/:id/messages', { preHandler: adminOnly }, async (req, reply) => {
  const thread = q.threadById.get(req.params.id);
  if (!thread) return reply.code(404).send({ error: 'not_found' });
  return { thread, messages: q.messagesOf.all(thread.id) };
});

app.post('/admin/threads/:id/reply', { preHandler: adminOnly }, async (req, reply) => {
  const thread = q.threadById.get(req.params.id);
  if (!thread) return reply.code(404).send({ error: 'not_found' });
  const body = clean(req.body && req.body.body, 1000);
  if (!body) return reply.code(400).send({ error: 'empty' });
  const t = now();
  q.insertMessage.run(id(), thread.id, 'admin', body, t);
  q.touchThread.run(t, thread.id);
  // Answering here takes the thread over: from now on the bot does not answer it.
  q.setHuman.run(1, thread.human_mode ? (thread.human_since || t) : t, t, thread.id);
  return { ok: true, human: true };
});

app.post('/admin/threads/:id/takeover', { preHandler: adminOnly }, async (req, reply) => {
  const thread = q.threadById.get(req.params.id);
  if (!thread) return reply.code(404).send({ error: 'not_found' });
  const on = !(req.body && req.body.on === false);
  const t = now();
  if (on) {
    q.setHuman.run(1, t, t, thread.id);
    return { ok: true, human: true, since: t };
  }
  q.setHuman.run(0, 0, 0, thread.id);
  return { ok: true, human: false };
});

function purge() {
  const cutoff = now() - RETENTION_DAYS * 24 * 3600 * 1000;
  q.purgeMessages.run(cutoff);
  q.purgeSessions.run(now());
  return cutoff;
}

app.post('/admin/retention', { preHandler: adminOnly }, async () => ({ purgedBefore: purge() }));

if (require.main === module) {
  purge();
  setInterval(purge, 24 * 3600 * 1000).unref();
  app.listen({ port: PORT, host: HOST }).then(() => {
    process.stdout.write('yaqeen-server listening on ' + PORT + '\n');
  }).catch(err => {
    process.stderr.write('listen failed: ' + err.message + '\n');
    process.exit(1);
  });
}

module.exports = { app, db, purge, whatsappText };
