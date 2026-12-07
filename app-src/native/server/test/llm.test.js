'use strict';
// Synthetic conversations against the language-model layer. Never touches a real customer.
// Run: LLM_MODE=on LLM_API_KEY=... node test/llm.test.js
const path = require('path');
const fs = require('fs');
const llm = require('../src/llm');
const bot = require('../src/bot');

const candidates = [
  process.env.CATALOG,
  path.join(__dirname, '..', '..', '..', 'app', 'catalog.json'),
  path.join(process.env.HOME || '', 'work', 'site', 'app', 'catalog.json')
].filter(Boolean);
const cat = require(candidates.find(p => fs.existsSync(p)));
const names = cat.products.map(p => p.ar);

const CONVERSATIONS = [
  'عايز شاحن سريع للآيفون',
  'بكام الشاحن ده؟',
  'عندكم شاشة ايفون 12؟',
  'بتشتغلوا بالقطاعي ولا قطاعي وجملة؟',
  'الشحن بياخد قد ايه للمنصورة؟',
  'محتاج باور بانك يشحن لابتوب',
  'في ضمان على السماعات؟',
  'عايز أرجّع منتج'
];

(async () => {
  if (!llm.enabled()) {
    console.log('LLM_DISABLED (set LLM_MODE=on and LLM_API_KEY)');
    process.exit(0);
  }
  let fails = 0;
  for (const q of CONVERSATIONS) {
    const t0 = Date.now();
    const r = await llm.reply(q, cat, 'ar');
    const fallback = r.ok ? null : bot.answer(q, cat, 'ar');
    const text = r.ok ? r.reply : (fallback && fallback.reply) || '';
    const price = /\d+\s*(ج\.?م|جنيه|egp)/i.test(text);
    const lines = text.split('\n').filter(Boolean).length;
    const invented = r.ok && /iPhone 1[5-9]|آيفون 1[5-9]/.test(text) && !cat.products.some(p => /1[5-9]/.test(p.ar));
    const ok = !!text && !price && !invented;
    if (!ok) fails += 1;
    console.log('\nQ: ' + q);
    console.log('  [' + (r.ok ? 'model ' + r.ms + 'ms' : 'FALLBACK ' + r.error) + ']');
    console.log('  ' + text.replace(/\n/g, '\n  '));
    if (price) console.log('  !! price leak');
    if (invented) console.log('  !! invented product');
    if (lines > 5) console.log('  !! too long (' + lines + ' lines)');
  }
  console.log('\n' + (fails ? 'LLM_FAILED ' + fails : 'LLM_PASSED') + ' (' + CONVERSATIONS.length + ' conversations)');
  process.exit(fails ? 1 : 0);
})();
