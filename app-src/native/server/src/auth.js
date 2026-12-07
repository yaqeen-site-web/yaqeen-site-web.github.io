'use strict';
const crypto = require('node:crypto');

/** A random opaque token: 32 bytes, hex. Only its SHA-256 is ever stored. */
function newToken() { return crypto.randomBytes(32).toString('hex'); }
function sha256(s) { return crypto.createHash('sha256').update(String(s)).digest('hex'); }

/** Constant-time compare of two strings of equal length. */
function safeEqual(a, b) {
  const x = Buffer.from(String(a));
  const y = Buffer.from(String(b));
  return x.length === y.length && crypto.timingSafeEqual(x, y);
}

/** scrypt password hash, stored as "scrypt$<salt hex>$<hash hex>". */
function hashPassword(password) {
  const salt = crypto.randomBytes(16);
  const hash = crypto.scryptSync(String(password), salt, 64, { N: 16384, r: 8, p: 1 });
  return 'scrypt$' + salt.toString('hex') + '$' + hash.toString('hex');
}

function verifyPassword(password, stored) {
  try {
    const parts = String(stored).split('$');
    if (parts[0] !== 'scrypt') return false;
    const hash = crypto.scryptSync(String(password), Buffer.from(parts[1], 'hex'), 64, { N: 16384, r: 8, p: 1 });
    return safeEqual(hash.toString('hex'), parts[2]);
  } catch (e) { return false; }
}

function base32Decode(s) {
  const alphabet = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ234567';
  let bits = 0, value = 0;
  const out = [];
  for (const ch of String(s).toUpperCase().replace(/=+$/, '')) {
    const idx = alphabet.indexOf(ch);
    if (idx === -1) continue;
    value = (value << 5) | idx;
    bits += 5;
    if (bits >= 8) { out.push((value >>> (bits - 8)) & 0xff); bits -= 8; }
  }
  return Buffer.from(out);
}

/** RFC 6238 TOTP, 6 digits, 30s step, SHA-1: the same code an authenticator app shows. */
function totp(secretBase32, atMs) {
  const key = base32Decode(secretBase32);
  const counter = Math.floor((atMs || Date.now()) / 30000);
  const buf = Buffer.alloc(8);
  buf.writeUInt32BE(Math.floor(counter / 4294967296), 0);
  buf.writeUInt32BE(counter >>> 0, 4);
  const hmac = crypto.createHmac('sha1', key).update(buf).digest();
  const off = hmac[hmac.length - 1] & 0x0f;
  const code = ((hmac.readUInt32BE(off) & 0x7fffffff) % 1000000).toString().padStart(6, '0');
  return code;
}

/** Accepts the current 30s window and the one before it, for clock drift. */
function verifyTotp(secretBase32, code, atMs) {
  if (!secretBase32) return false;
  const now = atMs || Date.now();
  const c = String(code || '').trim();
  return safeEqual(totp(secretBase32, now), c) || safeEqual(totp(secretBase32, now - 30000), c);
}

module.exports = { newToken, sha256, safeEqual, hashPassword, verifyPassword, totp, verifyTotp };
