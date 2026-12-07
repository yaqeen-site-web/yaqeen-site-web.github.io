#!/usr/bin/env python3
"""Publish the app catalogue for the website: app/catalog.json + app/img/p<id>.jpg.

Reads js/config.v2.js (products) and js/images-a.v2.js + js/images-b.v2.js (base64
photos), writes a versioned catalogue the Android app refreshes from. Run from the
repository root:

    python3 app-src/native/tools/site_catalog.py

The app only applies the file when its `version` is newer than what it has stored, so
running this twice with no change is harmless.
"""
import base64
import hashlib
import io
import json
import os
import re
import sys
import time
import urllib.request

from PIL import Image

ROOT = os.getcwd()
JS = os.path.join(ROOT, 'js')
OUT_JSON = os.path.join(ROOT, 'app', 'catalog.json')
OUT_IMG = os.path.join(ROOT, 'app', 'img')
MAX_PX = 720


def js_object_block(text, marker):
    i = text.index(marker) + len(marker)
    depth, j = 1, i
    while depth > 0 and j < len(text):
        c = text[j]
        if c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
        elif c == '"':
            j += 1
            while j < len(text) and text[j] != '"':
                if text[j] == '\\':
                    j += 1
                j += 1
        j += 1
    return text[i:j - 1]


def field(pat, line, default=''):
    m = re.search(pat, line)
    return m.group(1) if m else default


def parse_sizes(line):
    """sizes:[{ar:"1 متر",en:"1 m",price:120}, ...] - price 0 means "use the product price".
    Plain strings are accepted too: sizes:["1 m","2 m"]."""
    m = re.search(r'sizes:\[(.*?)\]\s*[,}]', line)
    if not m:
        return []
    body = m.group(1)
    out = []
    for sm in re.finditer(r'\{ar:"((?:[^"\\]|\\.)*)"\s*,\s*en:"((?:[^"\\]|\\.)*)"'
                          r'(?:\s*,\s*price:(\d+))?\s*\}', body):
        out.append({'ar': sm.group(1), 'en': sm.group(2),
                    'price': int(sm.group(3) or 0)})
    if out:
        return out
    for part in body.split(','):
        s = part.strip().strip('"\'')
        if s:
            out.append({'ar': s, 'en': s, 'price': 0})
    return out


def normalise(raw):
    im = Image.open(io.BytesIO(raw))
    if im.mode in ('RGBA', 'LA', 'P'):
        im = im.convert('RGBA')
        bg = Image.new('RGB', im.size, (255, 255, 255))
        bg.paste(im, mask=im.split()[3])
        im = bg
    else:
        im = im.convert('RGB')
    im.thumbnail((MAX_PX, MAX_PX), Image.LANCZOS)
    buf = io.BytesIO()
    im.save(buf, 'JPEG', quality=82, optimize=True)
    return buf.getvalue()


def main():
    cfg = open(os.path.join(JS, 'config.v2.js'), encoding='utf8').read()
    spimg = {}
    for fname, marker in (('images-a.v2.js', 'SPIMG={'), ('images-b.v2.js', 'Object.assign(SPIMG,{')):
        body = js_object_block(open(os.path.join(JS, fname), encoding='utf8').read(), marker)
        for m in re.finditer(r'(\d+)\s*:\s*"data:image/(jpeg|png|webp);base64,([^"]+)"', body):
            spimg[int(m.group(1))] = m.group(3)

    cats = [{'id': m.group(1), 'ar': m.group(2), 'en': m.group(3)}
            for m in re.finditer(r'\{id:"(c\d+)",ar:"([^"]*)",en:"([^"]*)"\}', cfg)]

    os.makedirs(OUT_IMG, exist_ok=True)
    products, problems = [], []
    for line in cfg.splitlines():
        m = re.match(r'\s*\{id:(\d+),cat:"(c\d+)",', line)
        if not m:
            continue
        pid, cat = int(m.group(1)), m.group(2)
        p = {'id': pid, 'cat': cat,
             'ar': field(r',ar:"((?:[^"\\]|\\.)*)"', line),
             'en': field(r',en:"((?:[^"\\]|\\.)*)"', line),
             'brand': field(r',brand:"((?:[^"\\]|\\.)*)"', line),
             'min': int(field(r',min:(\d+)', line, '1')),
             'price': int(field(r',price:(\d+)', line, '0')),
             'old': int(field(r',old:(\d+)', line, '0')),
             'sizes': parse_sizes(line)}
        u = re.search(r'unit:\{ar:"([^"]*)",en:"([^"]*)"\}', line)
        p['unitAr'] = u.group(1) if u else 'قطعة'
        p['unitEn'] = u.group(2) if u else 'piece'
        d = re.search(r'desc:\{ar:"((?:[^"\\]|\\.)*)",en:"((?:[^"\\]|\\.)*)"\}', line)
        p['descAr'] = d.group(1) if d else p['ar']
        p['descEn'] = d.group(2) if d else p['en']
        expr = field(r'img:([^,}]+)', line).strip()
        try:
            if expr.startswith('"http'):
                raw = urllib.request.urlopen(urllib.request.Request(
                    expr.strip('"'), headers={'User-Agent': 'Mozilla/5.0'}), timeout=45).read()
            else:
                mm = re.match(r'SPIMG\[(\d+)\]', expr)
                if not mm or int(mm.group(1)) not in spimg:
                    raise ValueError('unknown image %r' % expr)
                raw = base64.b64decode(spimg[int(mm.group(1))])
            data = normalise(raw)
            rel = 'img/p%d.jpg' % pid
            open(os.path.join(ROOT, 'app', rel), 'wb').write(data)
            p['img'] = rel
            p['imgUrl'] = 'https://yaqeen-site-web.github.io/app/%s' % rel
            p['imgv'] = hashlib.sha1(data).hexdigest()[:12]
        except Exception as e:
            problems.append('product %d: %s' % (pid, e))
            p['img'] = 'img/p%d.jpg' % pid
            p['imgUrl'] = ''
            p['imgv'] = ''
        products.append(p)

    if problems:
        for pr in problems:
            print('PHOTO PROBLEM: ' + pr, file=sys.stderr)
        sys.exit(1)

    doc = {'version': int(os.environ.get('CATALOG_VERSION') or time.time()),
           'updated': time.strftime('%Y-%m-%dT%H:%M:%SZ', time.gmtime()),
           'whatsapp': '201273474911',
           'categories': cats,
           'products': products}
    open(OUT_JSON, 'w', encoding='utf8').write(json.dumps(doc, ensure_ascii=False, indent=1))
    print('wrote %s: %d products, %d photos, version %d'
          % (OUT_JSON, len(products), len(products), doc['version']))


if __name__ == '__main__':
    main()
