'use strict';
// Optional language-model layer for the shop assistant.
//
// Off by default. The rules engine in bot.js answers every customer until LLM_MODE=on is set,
// and it answers again whenever the model call fails, times out or comes back empty, so a
// customer is never left without a reply.
//
// Provider: OpenRouter free models (OpenAI-compatible chat completions, no card needed).
// Groq stays available as a second endpoint. The key lives in the environment (LLM_API_KEY),
// never in this repo.
//
// What leaves this process: the one customer message being answered, the catalogue and the shop's
// documented policies. No thread history, no other customers, no names, phones, addresses or orders.

const POLICY = require('./bot').POLICY;

const PROVIDER = process.env.LLM_PROVIDER || 'openrouter';
// Free, no-card models first. Groq is kept as a second option because it may be reachable
// again later; OpenRouter's :free models need no card and are rate limited per day.
const DEFAULT_MODEL = {
  openrouter: 'nvidia/nemotron-3-ultra-550b-a55b:free',
  groq: 'llama-3.3-70b-versatile'
};
const MODEL = process.env.LLM_MODEL || DEFAULT_MODEL[PROVIDER] || 'nvidia/nemotron-3-ultra-550b-a55b:free';
const API_KEY = process.env.LLM_API_KEY || '';
const MODE = process.env.LLM_MODE || 'off';
const TIMEOUT_MS = Number(process.env.LLM_TIMEOUT_MS || 9000);
const MAX_TOKENS = Number(process.env.LLM_MAX_TOKENS || 260);

const ENDPOINTS = {
  openrouter: 'https://openrouter.ai/api/v1/chat/completions',
  groq: 'https://api.groq.com/openai/v1/chat/completions'
};

function enabled() {
  return MODE === 'on' && API_KEY.length > 10;
}

/** The catalogue as compact lines the model can quote from, never invent from. */
function catalogueContext(catalogue) {
  const cats = (catalogue && catalogue.categories) || [];
  const catName = id => {
    const c = cats.find(x => x.id === id);
    return c ? c.ar : id;
  };
  const products = ((catalogue && catalogue.products) || []).map(p => {
    const unit = String(p.unitAr || 'قطعة').split('|')[0];
    const sizes = (p.sizes || []).length ? ` | مقاسات: ${(p.sizes || []).map(s => s.ar).join(' / ')}` : '';
    return `- ${p.ar} | ${p.brand || ''} | ${catName(p.cat)} | الحد الأدنى للطلب: ${p.min} ${unit} | ${p.descAr || ''}${sizes}`;
  });
  return products.join('\n');
}

function policyContext() {
  return [
    `- الشحن: ${POLICY.shipping.ar}`,
    `- الدفع: ${POLICY.payment.ar}`,
    `- البيع: ${POLICY.wholesale.ar}`,
    `- أقل كمية: ${POLICY.minOrder.ar}`,
    `- الضمان: ${POLICY.warranty.ar}`,
    `- المواعيد: ${POLICY.hours.ar}`
  ].join('\n');
}

function systemPrompt(ar, catalogue) {
  if (!ar) {
    return [
      'You are the wholesale sales assistant for Yaqeen, an Egyptian supplier of phone and laptop',
      'accessories and iPhone spare parts. Answer in English, warm and brief: two or three short',
      'lines at most, ending with one useful next step.',
      '',
      'Rules you never break:',
      '1. Never state, guess or imply a price. If asked, say the sales team confirms prices and offer',
      '   to take the order or the customer number.',
      '2. Recommend only products from the catalogue below. Never invent a product, brand or spec.',
      '3. Wholesale only, minimum order as shown per product.',
      '4. If something is not in the policies below, say you will confirm with the team.',
      '5. Ask at most one follow-up question.',
      '',
      'CATALOGUE:',
      catalogueContext(catalogue),
      '',
      'POLICIES:',
      policyContext()
    ].join('\n');
  }
  return [
    'انت مساعد المبيعات في شركة يقين، شركة جملة مصرية بتورد إكسسوارات الموبايل واللابتوب وقطع غيار الآيفون.',
    'اتكلم بالمصري، دافي ومختصر ومحترف: سطرين أو تلاتة بالكتير، وفي الآخر خطوة عملية واحدة.',
    '',
    'قواعد ممنوع تتخطاها:',
    '1. ممنوع تقول أو تخمن سعر. لو حد سأل عن السعر، قول إن فريق المبيعات بيأكد السعر، واعرض عليه نجهزله الطلب أو ناخد رقمه.',
    '2. رشح منتجات من الكتالوج اللي تحت بس. ممنوع تخترع منتج أو ماركة أو مواصفة.',
    '3. البيع بالجملة بس، والحد الأدنى للطلب مكتوب على كل منتج.',
    '4. أي حاجة مش موجودة في السياسات اللي تحت، قول إنك هتتأكد من الفريق.',
    '5. اسأل سؤال متابعة واحد بس، ولو ينفع متسألش خالص متسألش.',
    '6. مفيش حجز أو دفع في الشات. الطلب بيتم من التطبيق أو على واتساب المبيعات.',
    '7. اكتب نص عادي زي رسالة واتساب: ممنوع أي تنسيق ماركداون (ممنوع ** أو # أو عناوين).',
    '8. استخدم الأرقام الإنجليزية (10 مش ١٠) في الكميات والأسعار والمواعيد.',
    '',
    'الكتالوج:',
    catalogueContext(catalogue),
    '',
    'السياسات:',
    policyContext()
  ].join('\n');
}


/**
 * Models sometimes ignore the plain-text rule, and the app shows asterisks literally.
 * Strip the common markup so every reply reads like a WhatsApp message.
 */
function plain(s) {
  return String(s || '')
    .replace(/\*\*([^*]+)\*\*/g, '$1')
    .replace(/__([^_]+)__/g, '$1')
    .replace(/`([^`]+)`/g, '$1')
    .replace(/^#{1,6}\s+/gm, '')
    .replace(/^\s*[-*\u2022]\s+/gm, '')
    .replace(/^\s*\d+[.)]\s+/gm, '')
    .replace(/\n{2,}/g, '\n')
    .trim();
}

/**
 * Ask the model for one reply. Returns { ok, reply, ms, error }.
 * Never throws: the caller falls back to the rules engine on ok:false.
 */
async function reply(message, catalogue, lang) {
  if (!enabled()) return { ok: false, error: 'disabled' };
  const ar = lang !== 'en';
  const url = ENDPOINTS[PROVIDER];
  if (!url) return { ok: false, error: 'unknown_provider' };

  const body = {
    model: MODEL,
    temperature: 0.4,
    max_tokens: MAX_TOKENS,
    messages: [
      { role: 'system', content: systemPrompt(ar, catalogue) },
      { role: 'user', content: String(message || '').slice(0, 1000) }
    ]
  };

  const started = Date.now();
  const ctrl = new AbortController();
  const timer = setTimeout(() => ctrl.abort(), TIMEOUT_MS);
  try {
    const res = await fetch(url, {
      method: 'POST',
      headers: {
        'content-type': 'application/json',
        authorization: 'Bearer ' + API_KEY
      },
      body: JSON.stringify(body),
      signal: ctrl.signal
    });
    const text = await res.text();
    if (!res.ok) return { ok: false, error: 'http_' + res.status, detail: text.slice(0, 200), ms: Date.now() - started };
    const json = JSON.parse(text);
    const raw = json && json.choices && json.choices[0] && json.choices[0].message
      ? String(json.choices[0].message.content || '') : '';
    const out = plain(raw);
    if (!out) return { ok: false, error: 'empty', ms: Date.now() - started };
    return { ok: true, reply: out, ms: Date.now() - started, model: MODEL };
  } catch (e) {
    return { ok: false, error: e && e.name === 'AbortError' ? 'timeout' : String(e && e.message || e), ms: Date.now() - started };
  } finally {
    clearTimeout(timer);
  }
}

module.exports = { enabled, reply, plain, systemPrompt, catalogueContext, policyContext, MODEL, PROVIDER };
