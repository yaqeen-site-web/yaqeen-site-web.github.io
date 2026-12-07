'use strict';
// End-to-end smoke test: starts the real server on a random port against a throwaway database.
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');

const tmp = fs.mkdtempSync(path.join(os.tmpdir(), 'yaqeen-test-'));
process.env.DB_PATH = path.join(tmp, 'test.db');
process.env.CATALOG_PATH = path.join(__dirname, '..', '..', 'assets', 'catalog.json');
process.env.CATALOG_URL = 'none'; // tests read the local file, no network
process.env.ADMIN_PASSWORD = 'test-password-123';
process.env.ADMIN_TOTP_SECRET = '';

const { app, db, purge } = require('../src/server.js');

let pass = 0, fail = 0;
function check(name, ok, extra) {
  if (ok) { pass++; console.log('  ok   ' + name); }
  else { fail++; console.log('  FAIL ' + name + (extra ? ' -> ' + JSON.stringify(extra) : '')); }
}

(async () => {
  await app.listen({ port: 0, host: '127.0.0.1' });
  const base = 'http://127.0.0.1:' + app.server.address().port;
  const call = async (method, url, body, token) => {
    const res = await fetch(base + url, {
      method,
      headers: Object.assign({ 'content-type': 'application/json' },
        token ? { authorization: 'Bearer ' + token } : {}),
      body: body === undefined ? undefined : JSON.stringify(body)
    });
    let json = null;
    try { json = await res.json(); } catch (e) { json = null; }
    return { status: res.status, json };
  };

  const h = await call('GET', '/health');
  check('health answers', h.status === 200 && h.json.ok === true);

  const cat = await call('GET', '/catalog');
  check('catalog serves the app catalogue', cat.status === 200 && (cat.json.products || []).length === 27);

  const badThread = await call('POST', '/threads', { phone: '12', name: 'x' });
  check('bad phone rejected', badThread.status === 400);

  const th = await call('POST', '/threads', { phone: '01001234567', name: 'أحمد' });
  check('thread created with a token', th.status === 200 && !!th.json.token && !!th.json.threadId);

  const noAuth = await call('GET', '/threads/' + th.json.threadId + '/messages');
  check('messages need the token', noAuth.status === 401);

  const wrongThread = await call('GET', '/threads/other-id/messages', undefined, th.json.token);
  check('a token cannot read another thread', wrongThread.status === 403);

  const m1 = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'عايز كابل usb c', lang: 'ar' }, th.json.token);
  check('customer message accepted and answered by the bot', m1.status === 200 && m1.json.bot === true);

  const m2 = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'الشحن بكام؟', lang: 'ar' }, th.json.token);
  check('faq question answered by the bot', m2.status === 200 && m2.json.bot === true);

  const m3 = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'عايز ارجع منتج', lang: 'ar' }, th.json.token);
  check('refund request is handed to a human', m3.status === 200 && m3.json.bot === false);

  const msgs = await call('GET', '/threads/' + th.json.threadId + '/messages', undefined, th.json.token);
  const bodies = (msgs.json.messages || []).map(m => m.body).join('\n');
  check('bot reply is stored', bodies.includes('أيوه عندنا') || bodies.includes('التوصيل'));
  check('the bot never states a price', !/\d+\s*(ج\.?م|جنيه|egp)/i.test(bodies));
  check('human ping stored once', (msgs.json.messages || []).filter(m => m.author === 'bot').length === 3);

  const order = await call('POST', '/orders', {
    name: 'أحمد', phone: '01001234567', address: 'شارع الجمهورية، دمنهور',
    notes: '', items: [{ id: 1, qty: 20, size: '1 متر' }]
  });
  check('order accepted', order.status === 200 && order.json.ok === true);
  check('order builds a WhatsApp link to the shop number',
    String(order.json.whatsappUrl).startsWith('https://wa.me/201273474911?text='));

  const badOrder = await call('POST', '/orders', { name: 'أ', phone: '1', address: '', items: [] });
  check('invalid order rejected', badOrder.status === 400);

  const badLogin = await call('POST', '/admin/login', { password: 'nope' });
  check('admin login rejects a wrong password', badLogin.status === 401);

  const login = await call('POST', '/admin/login', { password: 'test-password-123' });
  check('admin login returns a session token', login.status === 200 && !!login.json.token);

  const threads = await call('GET', '/admin/threads', undefined, login.json.token);
  check('admin sees the thread', threads.status === 200 && threads.json.threads.length === 1);
  check('admin list does not include message bodies',
    JSON.stringify(threads.json.threads[0]).indexOf('كابل') === -1);

  const reply = await call('POST', '/admin/threads/' + th.json.threadId + '/reply',
    { body: 'أهلاً، متوفر.' }, login.json.token);
  check('admin can reply', reply.status === 200 && reply.json.ok === true);

  const after = await call('GET', '/threads/' + th.json.threadId + '/messages', undefined, th.json.token);
  check('customer sees the admin reply', (after.json.messages || []).some(m => m.author === 'admin'));

  const noAdmin = await call('GET', '/admin/threads');
  check('admin routes need a session', noAdmin.status === 401);

  // ---- human takeover -------------------------------------------------------------------
  const listAfterReply = await call('GET', '/admin/threads', undefined, login.json.token);
  check('answering takes the thread over: admin list shows human mode',
    listAfterReply.json.threads[0].human_mode === 1 && listAfterReply.json.threads[0].human_since > 0);

  const botBefore = (await call('GET', '/threads/' + th.json.threadId + '/messages', undefined, th.json.token))
    .json.messages.filter(m => m.author === 'bot').length;

  const inHuman = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'طب في ضمان؟', lang: 'ar' }, th.json.token);
  check('in human mode the bot does not answer', inHuman.status === 200 && inHuman.json.bot === false && inHuman.json.human === true);

  const stored = (await call('GET', '/threads/' + th.json.threadId + '/messages', undefined, th.json.token)).json.messages;
  check('the customer message is still stored for the admin', stored.some(m => m.body === 'طب في ضمان؟' && m.author === 'customer'));
  check('no bot message is added while a human has the thread',
    stored.filter(m => m.author === 'bot').length === botBefore);

  const release = await call('POST', '/admin/threads/' + th.json.threadId + '/takeover',
    { on: false }, login.json.token);
  check('admin can hand the thread back to the bot', release.status === 200 && release.json.human === false);

  const backToBot = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'عايز كابل تاني', lang: 'ar' }, th.json.token);
  check('after handover the bot answers again', backToBot.status === 200 && backToBot.json.bot === true);

  await call('POST', '/admin/threads/' + th.json.threadId + '/takeover', { on: true }, login.json.token);
  const quiet = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'الطلب وصل؟', lang: 'ar' }, th.json.token);
  check('takeover by hand also silences the bot', quiet.json.bot === false && quiet.json.human === true);

  // An idle thread (no human message for longer than HUMAN_IDLE_HOURS) goes back to the bot.
  db.prepare('UPDATE threads SET human_last = ? WHERE id = ?')
    .run(Date.now() - 7 * 3600 * 1000, th.json.threadId);
  const idle = await call('POST', '/threads/' + th.json.threadId + '/messages',
    { body: 'لو سمحت رد', lang: 'ar' }, th.json.token);
  check('after the idle window the bot resumes on its own', idle.json.bot === true);

  const purgeRes = purge();
  check('retention purge runs and returns a cutoff', typeof purgeRes === 'number' && purgeRes < Date.now());

  await app.close();
  fs.rmSync(tmp, { recursive: true, force: true });
  console.log(fail === 0 ? 'SMOKE_PASSED (' + pass + ' checks)' : 'SMOKE_FAILED (' + fail + ' of ' + (pass + fail) + ')');
  process.exit(fail === 0 ? 0 : 1);
})().catch(e => { console.error('SMOKE_ERROR', e); process.exit(1); });
