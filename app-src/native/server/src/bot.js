'use strict';
// The shop assistant: Egyptian Arabic, short, grounded in the shop's own catalogue.
// No model, no API key, no per-message cost. It never invents a product and never states a price.
//
// answer(text, catalogue, lang) -> { reply, kind, productIds, human }
//   kind: 'products' | 'faq' | 'menu' | 'none'
//   'none' means: a human should take this one (the server pings the shop once).

// ---------------------------------------------------------------- normalising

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

// Words that carry no product meaning in a customer's message.
const STOP = new Set(['عايز','عاوز','محتاج','ممكن','فيه','في','من','علي','على','لو','ايه','كام','بكام',
  'هل','عندكم','عندك','انا','هو','هي','ده','دي','دا','بس','و','او','مع','عن','الي','اللي','التي',
  'بتاع','بتاعت','علي','كمان','شويه','حاجه','حاجه','يا','ريت','ممكن','the','a','an','for','of','to',
  'do','you','have','i','want','need','is','are','and','or','my','me','please','any','some','with']);

function tokens(s) {
  return norm(s).split(' ').filter(w => w.length > 1 && !STOP.has(w));
}

/** Crude Arabic stem: "سماعة" / "سماعات" / "سماعه" are one word for matching. */
function stem(w) {
  let x = String(w || '');
  x = x.replace(/^ال/u, '');
  x = x.replace(/(ات|ين|ون|ها|هم|ه)$/u, '');
  return x;
}

/** "الشاحن" / "بالقطاعي" / "للشواحن" -> the bare word, so phrases match the way people write. */
function flat(s) {
  return norm(s).split(' ').map(w => w.replace(/^(وال|بال|كال|فال|لل|ال)/u, '')).join(' ').trim();
}

function hasPhrase(q, phrase) {
  const p = norm(phrase);
  if (!p) return false;
  return (' ' + q + ' ').includes(' ' + p + ' ');
}

// ------------------------------------------------------------ shop knowledge

// Section words. Multi-word phrases are checked before single words, and the
// longest match wins, so "شاحن لاسلكي" is a wireless charger and not a charger.
const CAT_WORDS = [
  ['c5', ['شاحن لاسلكي', 'شاحن وايرلس', 'شاحن مغناطيسي', 'لاسلكي', 'وايرلس', 'wireless charger', 'wireless', 'ماجسيف', 'magsafe']],
  ['c4', ['باور بانك', 'باوربانك', 'بطاريه متنقله', 'بطارية متنقلة', 'شاحن متنقل', 'باور', 'power bank', 'powerbank']],
  ['c7', ['قطع غيار', 'شاشه', 'بطاريه', 'بطارية', 'بورده', 'لوحه ام', 'ماذر بورد', 'مدخل شاحن', 'مدخل الشحن', 'سبير', 'spare parts', 'screen', 'battery']],
  ['c3', ['سماعه', 'سماعات', 'هيدفون', 'هيدفونات', 'ايربودز', 'ايربود', 'ايرفون', 'اذن', 'headphone', 'earbuds', 'earphones', 'tws', 'buds']],
  ['c2', ['شاحن', 'شواحن', 'شاحن جداري', 'charger', 'chargers', 'adapter', 'محول']],
  ['c1', ['كابل', 'كابلات', 'كبل', 'وصله', 'وصلة', 'سلك', 'كورد', 'cable', 'cables']],
  ['c6', ['اكسسوار', 'اكسسوارات', 'hub', 'موزع', 'كفر', 'جراب', 'حامل', 'accessory', 'accessories']]
];

const ATTR_WORDS = {
  fast: ['سريع', 'سريعه', 'fast', 'quick', 'pd', 'gan', 'power delivery', 'شحن سريع', 'كويك'],
  wireless: ['لاسلكي', 'وايرلس', 'wireless', 'مغناطيسي', 'magnetic', 'qi', 'ماجسيف', 'magsafe'],
  laptop: ['لابتوب', 'لاب توب', 'laptop', 'كمبيوتر', 'ماك بوك', 'macbook'],
  iphone: ['ايفون', 'iphone'],
  multi: ['منافذ', 'منفذ', 'موزع', 'hub', 'multiport', '3 منافذ'],
  braided: ['مضفر', 'مضفره', 'braid', 'braided', 'سيليكون', 'silicone'],
  earbuds: ['بلوتوث', 'bluetooth', 'لاسلكيه']
};

// Spare-part kinds inside the catalogue's spare-parts section.
const PART_WORDS = [
  ['screen', ['شاشه', 'شاشة', 'screen', 'display', 'lcd']],
  ['battery', ['بطاريه', 'بطارية', 'battery']],
  ['board', ['بورده', 'بوردة', 'لوحه ام', 'ماذر بورد', 'motherboard', 'board']],
  ['port', ['مدخل شاحن', 'مدخل الشحن', 'منفذ الشحن', 'charging port', 'port']]
];

// Documented shop policies. Anything not here is "I will confirm with the team".
const POLICY = {
  shipping: {
    ar: 'التوصيل لكل المحافظات، ومدة التوصيل من يوم لثلاثة أيام عمل. تكلفة الشحن بتتحدد حسب الكمية والمحافظة.',
    en: 'We deliver to all governorates in 1-3 working days. Shipping cost depends on quantity and governorate.'
  },
  payment: {
    ar: 'الدفع تحويل بنكي أو كاش عند الاستلام حسب الاتفاق، ومفيش دفع جوه التطبيق.',
    en: 'Payment is by bank transfer or cash on delivery by agreement. There is no payment inside the app.'
  },
  wholesale: {
    ar: 'احنا بالجملة بس، ومفيش بيع قطاعي. الحد الأدنى للطلب مكتوب على كل منتج.',
    en: 'We sell wholesale only, no retail. The minimum order is shown on each product.'
  },
  minOrder: {
    ar: 'الحد الأدنى للطلب مكتوب على كل منتج (مثلاً 10 قطع للشواحن والسماعات و20 قطعة للكابلات).',
    en: 'The minimum order is shown on each product (for example 10 pieces for chargers, 20 for cables).'
  },
  warranty: {
    ar: 'الضمان بيختلف حسب المنتج والماركة، وبنتأكد منه معاك قبل ما نأكد الطلب.',
    en: 'Warranty depends on the product and the brand, and we confirm it with you before the order.'
  },
  hours: {
    ar: 'مواعيد العمل من السبت للخميس، من 9 الصبح لـ 6 المغرب.',
    en: 'We work Saturday to Thursday, 9am to 6pm.'
  }
};

const POLICY_KEYS = [
  ['shipping', ['الشحن', 'توصيل', 'التوصيل', 'بيوصل', 'شحن', 'delivery', 'shipping', 'كوريير', 'courier']],
  ['payment', ['دفع', 'الدفع', 'تحويل', 'فيزا', 'كاش', 'payment', 'bank', 'instapay', 'فودافون كاش']],
  ['wholesale', ['قطاعي', 'جملة', 'بالجمله', 'retail', 'wholesale']],
  ['minOrder', ['اقل كميه', 'اقل كمية', 'الحد الادني', 'الحد الأدنى', 'minimum', 'min order', 'اقل طلب']],
  ['warranty', ['ضمان', 'warranty', 'guarantee']],
  ['hours', ['مواعيد', 'مفتوح', 'بتقفلوا', 'hours', 'open']]
];

// Requests the shop's team should handle personally.
const HUMAN_WORDS = ['اتكلم مع حد', 'اكلم حد', 'موظف', 'حد بشري', 'مشكله في طلبي', 'شكوي', 'شكوى',
  'مرتجع', 'استرجاع', 'ارجاع', 'ارجع', 'ترجيع', 'استبدال', 'فلوسي', 'فاتوره', 'فاتورة',
  'human', 'refund', 'return', 'exchange'];

// --------------------------------------------------------------- understanding

function detectCats(q) {
  const found = new Set();
  let rest = ' ' + q + ' ';
  for (const [cat, words] of CAT_WORDS) {
    const sorted = words.slice().sort((a, b) => norm(b).length - norm(a).length);
    for (const w of sorted) {
      const p = norm(w);
      if (p && rest.includes(' ' + p + ' ')) {
        found.add(cat);
        rest = rest.split(' ' + p + ' ').join(' ');
      }
    }
  }
  return found;
}

function detectAttrs(q) {
  const out = new Set();
  for (const [k, words] of Object.entries(ATTR_WORDS)) {
    if (words.some(w => hasPhrase(q, w))) out.add(k);
  }
  return out;
}

function detectPart(q) {
  for (const [kind, words] of PART_WORDS) {
    if (words.some(w => hasPhrase(q, w))) return kind;
  }
  return null;
}

/** Wattage the customer asked for: "65 واط", "45w", "100 وات". */
function detectWatts(q) {
  const out = [];
  const re = /(\d{1,3})\s*(واط|وات|watt|watts|w)/g;
  let m;
  while ((m = re.exec(q))) out.push(Number(m[1]));
  return out;
}

/** iPhone model the customer named: 11, 12, 13, 14 (+ pro / max). */
function detectModel(q) {
  const m = q.match(/(?:ايفون|iphone)\s*(\d{1,2})(?:\s*(برو|pro))?(?:\s*(ماكس|max))?/);
  if (!m) return null;
  return { num: Number(m[1]), pro: !!(m[2]), max: !!(m[3]) };
}

function productPart(p) {
  const t = norm((p.ar || '') + ' ' + (p.descAr || ''));
  if (/^بطاريه| بطاريه|بطارية/.test(t) || t.includes('بطاريه')) return 'battery';
  if (t.includes('شاشه')) return 'screen';
  if (t.includes('بورده') || t.includes('لوحه ام')) return 'board';
  if (t.includes('مدخل شاحن') || t.includes('مدخل الشحن')) return 'port';
  return null;
}

function productText(p) {
  return norm([p.ar, p.en, p.brand, p.descAr, p.descEn].filter(Boolean).join(' '));
}

/** Rank real catalogue products against what the customer described. */
function searchProducts(text, catalogue) {
  const q = flat(text);
  const cats = detectCats(q);
  const attrs = detectAttrs(q);
  const watts = detectWatts(q);
  const model = detectModel(q);
  const part = detectPart(q);
  const qTok = tokens(flat(text)).map(stem).filter(w => w.length > 2);
  const brands = new Set(((catalogue && catalogue.products) || []).map(p => norm(p.brand || '')).filter(Boolean));

  const products = (catalogue && catalogue.products) || [];
  const scored = [];

  for (const p of products) {
    const t = productText(p);
    let s = 0;
    const why = [];

    if (cats.size && cats.has(p.cat)) { s += 3; why.push('cat'); }
    if (attrs.has('iphone') && t.includes('ايفون')) { s += 1; why.push('iphone'); }
    if (brands.has(norm(p.brand || '')) && q.includes(norm(p.brand))) { s += 2.5; why.push('brand'); }

    for (const [k, words] of Object.entries(ATTR_WORDS)) {
      if (!attrs.has(k) || k === 'iphone') continue;
      if (words.some(w => t.includes(norm(w)))) { s += 1.2; why.push(k); }
    }
    if (watts.length && watts.some(w => t.includes(String(w)))) { s += 2; why.push('watts'); }

    let tok = 0;
    for (const w of qTok) {
      if (w.length < 3) continue;
      if (t.includes(w)) { tok += 1; if (tok >= 3) break; }
    }
    s += tok; if (tok) why.push('words');

    // Spare parts are chosen by part + model, not by loose words.
    if (p.cat === 'c7') {
      const pp = productPart(p);
      if (part && pp !== part) continue;
      if (model) {
        const has = new RegExp('ايفون\\s*' + model.num + '\\b').test(t) || t.includes('ايفون ' + model.num);
        if (!has) continue;
        if (model.pro && !/برو|pro/.test(t)) continue;
        if (model.max && !/ماكس|max/.test(t)) continue;
        s += 4; why.push('model');
        // "بطارية ايفون 13" should put the plain 13 before the 13 Pro Max
        if (!model.pro && !model.max && !/برو|pro|ماكس|max/.test(t)) { s += 1.5; why.push('exact'); }
      } else if (part) {
        s += 1;
      }
    } else if (model && model.num >= 11 && part) {
      continue; // they asked for an iPhone part but this is an accessory
    }

    if (s > 0) scored.push({ p, s, why });
  }

  scored.sort((a, b) => b.s - a.s || a.p.id - b.p.id);
  const top = scored.filter(x => x.s >= 3).slice(0, 3);
  return { top: top.length ? top : [], cats: [...cats], attrs, part, model };
}

// ------------------------------------------------------------------ language

const T = {
  ar: {
    yes: 'أيوه عندنا',
    and: 'وكمان',
    order: 'تحب أجهزلك طلب؟ اكتب لي الكمية.',
    number: 'ابعتلي رقمك وفريق المبيعات يبعتلك السعر.',
    priceNo: 'السعر بيأكده فريق المبيعات، ومش بنكتب أسعار هنا.',
    priceAsk: 'السعر بيتأكد من فريق المبيعات. تحب أعملك طلب أو أبعت رقمك؟',
    confirmTeam: 'الحتة دي مش موثقة عندي، فهستأكد من الفريق وأرد عليك.',
    menu: 'بنورد كابلات وشواحن وسماعات وباور بانك وشواحن لاسلكية وقطع غيار آيفون بالجملة. تحب تشوف قسم معين؟',
    greet: 'أهلاً بيك في يقين. تحب تشوف إيه؟ عندنا كابلات وشواحن وسماعات وباور بانك وقطع غيار آيفون.',
    thanks: 'تحت أمرك في أي وقت.',
    human: 'تمام، هخلي فريق المبيعات يكلمك. ابعتلي رقمك لو مش موجود.',
    orderHow: 'الطلب من التطبيق: حط المنتج في السلة، اكتب الاسم والرقم والعنوان، والطلب بيتبعت لواتساب المبيعات على طول.',
    avail: 'متوفر، والبيع بالجملة.'
  },
  en: {
    yes: 'Yes, we have',
    and: 'also',
    order: 'Want me to prepare an order? Tell me the quantity.',
    number: 'Send me your number and sales will send the price.',
    priceNo: 'Sales confirms the price, we do not list prices here.',
    priceAsk: 'Sales confirms the price. Want me to prepare an order, or shall I take your number?',
    confirmTeam: 'That one is not documented on my side, so I will confirm with the team and come back to you.',
    menu: 'We supply cables, chargers, earbuds, power banks, wireless chargers and iPhone spare parts, wholesale. Which section do you want?',
    greet: 'Welcome to Yaqeen. What are you after? Cables, chargers, earbuds, power banks or iPhone parts.',
    thanks: 'Any time.',
    human: 'Sure, I will have sales call you. Send your number if I do not have it.',
    orderHow: 'Ordering in the app: add the item to the cart, enter name, phone and address, and the order goes straight to the shop on WhatsApp.',
    avail: 'In stock, wholesale.'
  }
};

// A useful next step for each documented answer.
const POLICY_NEXT = {
  shipping: { ar: 'ابعتلي المحافظة والكمية وأنا أرد عليك بتفاصيل الشحن.', en: 'Send me the governorate and quantity and I will come back with the shipping details.' },
  payment: { ar: 'تحب أجهزلك الطلب؟ اكتب لي الكمية.', en: 'Want me to prepare the order? Tell me the quantity.' },
  wholesale: { ar: 'تحب أجهزلك طلب جملة؟ اكتب لي المنتج والكمية.', en: 'Want a wholesale order? Tell me the product and quantity.' },
  minOrder: { ar: 'تحب أجهزلك طلب؟ اكتب لي المنتج والكمية.', en: 'Want me to prepare an order? Tell me the product and quantity.' },
  warranty: { ar: 'ابعتلي اسم المنتج وأنا أتأكدلك من الضمان.', en: 'Send me the product name and I will confirm the warranty.' },
  hours: { ar: 'لو تحب، اكتب لي اللي محتاجه في أي وقت.', en: 'Write to me any time with what you need.' }
};

function brandsIn(q, catalogue) {
  const out = new Set();
  for (const p of ((catalogue && catalogue.products) || [])) {
    const b = norm(p.brand || '');
    if (b && (' ' + q + ' ').includes(' ' + b + ' ')) out.add(b);
  }
  return out;
}

function name(p, ar) {
  return ar ? (p.ar || p.en || '') : (p.en || p.ar || '');
}

/**
 * The unit written the way the number needs it. The catalogue stores both forms as
 * "قطعة|قطع"; 3-10 takes the plural, everything else the singular. This is the same rule the
 * Android app uses (Model.unitFor), so the bot and the app say the same thing.
 */
function unitForm(n, raw, ar) {
  const parts = String(raw || '').split('|');
  const one = (parts[0] || (ar ? 'قطعة' : 'piece')).trim();
  const many = (parts[1] || one).trim();
  if (!ar) return n === 1 ? one : many;
  return n >= 3 && n <= 10 ? many : one;
}

/** The one place the minimum-order wording lives, so it can never drift again. */
function minOrderLine(p, ar) {
  const u = unitForm(p.min, ar ? p.unitAr : p.unitEn, ar);
  return ar ? `الحد الأدنى للطلب: ${p.min} ${u}` : `Minimum order: ${p.min} ${u}`;
}

/** One short line describing a real product, without any price. */
function line(p, ar, lead) {
  const head = lead ? lead + ' ' : '';
  return `${head}${name(p, ar)} — ${minOrderLine(p, ar)}`;
}

// ------------------------------------------------------------------- answers

function answer(text, catalogue, lang) {
  const ar = lang !== 'en';
  const t = T[ar ? 'ar' : 'en'];
  const q = flat(text);
  if (!q) return { reply: '', kind: 'none', productIds: [], human: false };

  const wantsPrice = /بكام|كام|سعر|اسعار|price|how much|cost/.test(q);
  const wantsOrderHow = /ازاي اشتري|ازاي اشتري|ازاي اطلب|اعمل طلب|كيف اطلب|طريقه الطلب|how to order|order how|how do i order/.test(q);
  const wantsAvail = /متوفر|موجود|available|in stock|عندكم منه/.test(q);
  const isGreet = /^(السلام عليكم|سلام عليكم|هاي|هلا|ازيك|اهلا|مساء الخير|صباح الخير|hi|hello|hey)\b/.test(q);
  const isThanks = /^(شكرا|متشكر|تسلم|thanks|thank you|thx)\b/.test(q);
  const wantsHuman = HUMAN_WORDS.some(w => hasPhrase(q, w));
  const policy = POLICY_KEYS.find(([, words]) => words.some(w => hasPhrase(q, w)));
  const overview = /بتعملوا ايه|بتشتغلوا في ايه|عندكم ايه|بيعوا ايه|what do you sell|what do you have/.test(q);

  const res = searchProducts(text, catalogue);
  const top = res.top;
  const ids = top.map(x => x.p.id);

  // The shop's own team takes refunds, complaints and anything personal.
  if (wantsHuman) return { reply: t.human, kind: 'none', productIds: [], human: true };

  const out = [];

  // Spare parts need a part and a model before a useful answer is possible.
  if (res.cats.includes('c7') && !res.part && !res.model) {
    return {
      reply: (ar
        ? 'عندنا قطع غيار آيفون: بطاريات وشاشات وبوردات ومداخل شحن. قوللي الموديل والقطعة اللي محتاجها.'
        : 'We carry iPhone spare parts: batteries, screens, boards and charging ports. Tell me the model and the part you need.'),
      kind: 'faq', productIds: [], human: false
    };
  }

  if (top.length) {
    // A second suggestion helps a broad question ("عايز سماعات") but clutters a precise one ("45 واط").
    const specific = res.model || detectWatts(q).length > 0 || [...brandsIn(q, catalogue)].length > 0;
    const shown = [top[0]];
    if (!wantsPrice && top[1] && !specific && top[0].s - top[1].s < 2.5) shown.push(top[1]);
    out.push(line(shown[0].p, ar, t.yes));
    if (shown[1]) out.push(line(shown[1].p, ar, t.and));
    out.push(wantsPrice ? t.priceAsk : t.order);
    return { reply: out.join('\n'), kind: 'products', productIds: shown.map(x => x.p.id), human: false };
  }

  if (policy) {
    const p = POLICY[policy[0]];
    const body = ar ? p.ar : p.en;
    const next = POLICY_NEXT[policy[0]][ar ? 'ar' : 'en'];
    return { reply: `${body}\n${next}`, kind: 'faq', productIds: [], human: false };
  }

  if (wantsPrice) {
    return { reply: `${t.priceAsk}`, kind: 'faq', productIds: [], human: false };
  }

  if (wantsOrderHow) return { reply: t.orderHow, kind: 'faq', productIds: [], human: false };

  if (overview) return { reply: t.menu, kind: 'menu', productIds: [], human: false };

  if (wantsAvail) return { reply: `${t.menu}`, kind: 'menu', productIds: [], human: false };

  if (isGreet) return { reply: t.greet, kind: 'menu', productIds: [], human: false };

  if (isThanks) return { reply: t.thanks, kind: 'faq', productIds: [], human: false };

  // Nothing understood well enough to answer: name the sections and offer a human.
  if (q.length < 4) return { reply: '', kind: 'none', productIds: [], human: false };
  return { reply: `${t.menu}`, kind: 'menu', productIds: [], human: false };
}

module.exports = { answer, norm, searchProducts, POLICY, minOrderLine, unitForm };
