'use strict';
// The catalogue bot: answers from the shop's own catalogue plus a short FAQ table.
// No model, no API key, no per-message cost. When it is not sure it says a human will reply.

const FAQ = [
  { k: ['توصيل', 'الشحن', 'شحن', 'delivery', 'shipping'],
    ar: 'التوصيل لكل المحافظات، ومدة التوصيل من يوم إلى ثلاثة أيام عمل. تكلفة الشحن بتتحدد حسب الكمية والمحافظة.',
    en: 'Delivery covers all governorates, usually 1-3 working days. Shipping cost depends on quantity and governorate.' },
  { k: ['اقل كمية', 'الحد الادنى', 'minimum', 'min order'],
    ar: 'الحد الأدنى للطلب مكتوب على كل منتج (مثال: 20 قطعة). البيع بالجملة فقط.',
    en: 'The minimum order is shown on every product (for example 20 pieces). Wholesale only.' },
  { k: ['دفع', 'تحويل', 'فيزا', 'payment', 'bank', 'cash'],
    ar: 'الدفع بالتحويل البنكي أو كاش عند الاستلام حسب الاتفاق. مفيش دفع داخل التطبيق.',
    en: 'Payment is by bank transfer or cash on delivery by agreement. There is no payment inside the app.' },
  { k: ['مواعيد', 'مفتوح', 'hours', 'open'],
    ar: 'مواعيد العمل من السبت للخميس، من 9 الصبح لـ 6 المغرب.',
    en: 'Working hours are Saturday to Thursday, 9am to 6pm.' },
  { k: ['ضمان', 'warranty'],
    ar: 'الضمان حسب المنتج والماركة، وبنتأكد منه معاك قبل الطلب.',
    en: 'Warranty depends on the product and brand, and we confirm it with you before the order.' }
];

/** Arabic is written several ways: strip diacritics, unify alef/ya/ta-marbuta, drop punctuation. */
function norm(s) {
  return String(s || '')
    .toLowerCase()
    .replace(/[\u064B-\u0652\u0670\u0640]/g, '')
    .replace(/[أإآا]/g, 'ا')
    .replace(/[ىي]/g, 'ي')
    .replace(/ة/g, 'ه')
    .replace(/[^\p{L}\p{N} ]+/gu, ' ')
    .replace(/\s+/g, ' ')
    .trim();
}

// Words that carry no product meaning in an Egyptian Arabic message.
const STOP = new Set(['عايز','عاوز','محتاج','ممكن','فيه','في','من','علي','على','لو','ايه','ايه؟','كام','بكام','هل','عندكم','عندك','انا','هو','هي','the','a','an','for','of','to','do','you','have','i','want','need','is','are','and']);

function tokens(s) {
  return norm(s).split(' ').filter(w => w.length > 1 && !STOP.has(w));
}

/** Crude Arabic stem: "سماعة" and "سماعات" are the same word for matching. */
function stem(w) {
  return w.replace(/(ات|ين|ون|ه)$/u, '').replace(/(^| )ال/u, '$1');
}

function score(query, target) {
  const q = tokens(query).map(stem);
  const t = new Set(tokens(target).map(stem));
  if (!q.length || !t.size) return 0;
  let hit = 0;
  for (const w of q) {
    if (t.has(w)) { hit += 1; continue; }
    for (const tw of t) {
      if (tw.length > 3 && (tw.startsWith(w) || w.startsWith(tw))) { hit += 0.6; break; }
    }
  }
  return hit / q.length;
}

/**
 * answer(text, catalogue, lang) -> {reply, kind, productIds}
 * kind is 'faq', 'products' or 'none'. 'none' means: let a human answer.
 */
function answer(text, catalogue, lang) {
  const ar = lang !== 'en';
  const q = norm(text);
  if (!q) return { reply: '', kind: 'none', productIds: [] };

  for (const f of FAQ) {
    for (const k of f.k) {
      if (q.includes(norm(k))) return { reply: ar ? f.ar : f.en, kind: 'faq', productIds: [] };
    }
  }

  const products = (catalogue && catalogue.products) || [];
  const cats = (catalogue && catalogue.categories) || [];
  const catName = id => { const c = cats.find(x => x.id === id); return c ? (ar ? c.ar : c.en) : ''; };

  // A section word ("كابل" vs the section "كابلات") is a strong signal on its own.
  const ranked = products
    .map(p => {
      const prod = Math.max(score(text, p.ar), score(text, p.en), score(text, p.brand || '') * 0.9);
      const cat = score(text, catName(p.cat));
      return { p, s: Math.max(prod, cat > 0 ? 0.75 : 0) };
    })
    .filter(x => x.s >= 0.4)
    .sort((a, b) => b.s - a.s)
    .slice(0, 3);

  if (!ranked.length) return { reply: '', kind: 'none', productIds: [] };

  const lines = ranked.map(({ p }) => {
    const name = ar ? p.ar : p.en;
    const price = p.price > 0
      ? `${p.price} ${ar ? 'ج.م' : 'EGP'}`
      : (ar ? 'السعر قريباً' : 'price coming soon');
    const sizes = (p.sizes || []).length
      ? ` — ${(p.sizes || []).map(s => (ar ? s.ar : s.en)).join(' / ')}` : '';
    const min = ar ? `أقل كمية ${p.min} ${p.unitAr || ''}` : `min ${p.min} ${p.unitEn || ''}`;
    return `• ${name}${sizes} — ${price} — ${min}`;
  });
  const head = ar ? 'لقيت لك:' : 'I found:';
  const tail = ar ? '\nلو تحب أعمل لك طلب أو تعرف تفاصيل أكتر، اكتب لي.'
                  : '\nTell me if you want to order or need more details.';
  return { reply: `${head}\n${lines.join('\n')}${tail}`, kind: 'products', productIds: ranked.map(x => x.p.id) };
}

module.exports = { answer, norm };
