'use strict';
// Checks the shop assistant against the real catalogue: right products, no invented
// products, no prices, Egyptian Arabic, short replies.
const assert = require('assert');
const bot = require('../src/bot');
const path = require('path');
const fs = require('fs');
const candidates = [
  process.env.CATALOG,
  path.join(__dirname, '..', '..', '..', 'app', 'catalog.json'),
  path.join(process.env.HOME || '', 'work', 'site', 'app', 'catalog.json')
].filter(Boolean);
const catPath = candidates.find(p => fs.existsSync(p));
if (!catPath) throw new Error('catalog.json not found; set CATALOG=<path>');
const cat = require(catPath);

const ids = new Set(cat.products.map(p => p.id));
let n = 0;
function check(text, want) {
  const a = bot.answer(text, cat, 'ar');
  n += 1;
  assert.ok(a.reply.length > 0, 'no reply for: ' + text);
  assert.ok(a.reply.split('\n').length <= 3, 'reply too long for: ' + text);
  assert.ok(!/\d+\s*(ج\.?م|جنيه|egp)/i.test(a.reply), 'price leaked for: ' + text);
  for (const id of a.productIds) assert.ok(ids.has(id), 'invented product ' + id);
  if (want.ids) assert.deepStrictEqual(a.productIds, want.ids, 'ids for: ' + text + ' -> ' + a.productIds);
  if (want.has) for (const id of want.has) assert.ok(a.productIds.includes(id), 'missing ' + id + ' for: ' + text);
  if (want.kind) assert.strictEqual(a.kind, want.kind, 'kind for: ' + text);
  if (want.human) assert.strictEqual(a.human, true, 'human flag for: ' + text);
  if (want.text) assert.ok(a.reply.includes(want.text), 'expected text for: ' + text);
  return a;
}

// a described need picks real products from the right section
check('عايز شاحن سريع للآيفون', { has: [6], kind: 'products' });
check('عندكم كابل تايب سي 100 واط؟', { has: [1], kind: 'products' });
check('محتاج سماعات بلوتوث', { has: [7, 8], kind: 'products' });
check('عايز باور بانك 20000', { has: [12], kind: 'products' });
check('شاحن لاسلكي للماجسيف', { has: [13], kind: 'products' });
check('عايز اكسسوار للابتوب', { has: [15], kind: 'products' });
check('عايز شاحن 45 واط', { ids: [6], kind: 'products' });

// spare parts are picked by part and model
check('شاشة ايفون 11', { ids: [21], kind: 'products' });
check('بطارية ايفون 13', { has: [18], kind: 'products' });
check('بطارية ايفون 14 برو ماكس', { ids: [16], kind: 'products' });
check('بوردة ايفون 11 برو', { ids: [23], kind: 'products' });
check('مدخل شاحن ايفون 12', { ids: [26], kind: 'products' });
check('محتاج قطع غيار', { kind: 'faq' });

// never a price
const p1 = check('بكام الشاحن السريع؟', { kind: 'products' });
assert.ok(p1.reply.includes('السعر'), 'price question should hand pricing to sales');
const p2 = check('كام سعر الباور بانك', { kind: 'products' });
assert.ok(!/\d/.test(p2.reply.split('\n').pop()), 'last line should not be a number');

// documented policies
check('بتشتغلوا بالقطاعي؟', { kind: 'faq', text: 'الجملة' });
check('اقل كمية كام؟', { kind: 'faq', text: 'أقل كمية' });
check('الشحن بياخد قد ايه؟', { kind: 'faq', text: 'التوصيل' });
check('الدفع ازاي؟', { kind: 'faq', text: 'تحويل' });
check('في ضمان؟', { kind: 'faq', text: 'الضمان' });
check('ازاي اطلب؟', { kind: 'faq', text: 'السلة' });
check('بتعملوا ايه؟', { kind: 'menu' });
check('السلام عليكم', { kind: 'menu' });

// refunds and complaints go to a person
check('عايز ارجع منتج', { human: true });
check('عندي مشكلة في طلبي', { human: true });

// unclear input still gets a useful menu, not an invented product
check('مش عارف', { kind: 'menu' });

// English still works when the app asks for it
const en = bot.answer('how much is the 65w charger', cat, 'en');
assert.strictEqual(en.productIds[0], 5);
assert.ok(/sales/i.test(en.reply), 'english price handoff');

console.log('BOT_PASSED ' + (n + 2) + ' checks');
