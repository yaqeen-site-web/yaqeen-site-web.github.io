#!/usr/bin/env python3
"""Build assets/catalog.json + assets/img/*.jpg for the native app from the site source.

Product photos come from two places in the website's js/ folder:
  * an https URL in js/config.v2.js  (brand CDN)
  * img:SPIMG[k]  -> base64 in js/images-a.v2.js / js/images-b.v2.js
Every product must end up with its own photo file, otherwise this exits non-zero.

Usage: make_catalog.py [assets_dir]
"""
import base64
import io
import json
import os
import re
import sys
import urllib.request

from PIL import Image

SITE = os.path.expanduser('~/work/site')
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser('~/work/proj/app/src/main/assets')
IMGDIR = os.path.join(OUT, 'img')
MAX_PX = 720
os.makedirs(IMGDIR, exist_ok=True)

cfg = open(os.path.join(SITE, 'js/config.v2.js'), encoding='utf8').read()


def js_object_block(text, marker):
    """Return the body of the object literal that starts right after `marker`."""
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


SPIMG = {}
for fname, marker in (('images-a.v2.js', 'SPIMG={'), ('images-b.v2.js', 'Object.assign(SPIMG,{')):
    src = open(os.path.join(SITE, 'js', fname), encoding='utf8').read()
    body = js_object_block(src, marker)
    for m in re.finditer(r'(\d+)\s*:\s*"data:image/(jpeg|png|webp);base64,([^"]+)"', body):
        SPIMG[int(m.group(1))] = (m.group(2), m.group(3))

categories = []
for m in re.finditer(r'\{id:"(c\d+)",ar:"([^"]*)",en:"([^"]*)"\}', cfg):
    categories.append({'id': m.group(1), 'ar': m.group(2), 'en': m.group(3)})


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


def save_image(im, dest):
    if im.mode in ('RGBA', 'LA', 'P'):
        im = im.convert('RGBA')
        bg = Image.new('RGB', im.size, (255, 255, 255))
        bg.paste(im, mask=im.split()[3])
        im = bg
    else:
        im = im.convert('RGB')
    im.thumbnail((MAX_PX, MAX_PX), Image.LANCZOS)
    im.save(dest, 'JPEG', quality=82, optimize=True)
    return im.size


products, manifest, problems = [], [], []
for line in cfg.splitlines():
    m = re.match(r'\s*\{id:(\d+),cat:"(c\d+)",', line)
    if not m:
        continue
    pid, cat = int(m.group(1)), m.group(2)
    p = {
        'id': pid, 'cat': cat,
        'ar': field(r',ar:"((?:[^"\\]|\\.)*)"', line),
        'en': field(r',en:"((?:[^"\\]|\\.)*)"', line),
        'brand': field(r',brand:"((?:[^"\\]|\\.)*)"', line),
        'min': int(field(r',min:(\d+)', line, '1')),
        'price': int(field(r',price:(\d+)', line, '0')),
        'old': int(field(r',old:(\d+)', line, '0')),
        'sizes': parse_sizes(line),
    }
    u = re.search(r'unit:\{ar:"([^"]*)",en:"([^"]*)"\}', line)
    p['unitAr'] = u.group(1) if u else 'قطعة'
    p['unitEn'] = u.group(2) if u else 'piece'
    d = re.search(r'desc:\{ar:"((?:[^"\\]|\\.)*)",en:"((?:[^"\\]|\\.)*)"\}', line)
    p['descAr'] = d.group(1) if d else p['ar']
    p['descEn'] = d.group(2) if d else p['en']

    expr = field(r'img:([^,}]+)', line).strip()
    dest_rel = 'img/p%d.jpg' % pid
    dest = os.path.join(OUT, dest_rel)
    source = 'missing'
    try:
        if expr.startswith('"http'):
            url = expr.strip('"')
            req = urllib.request.Request(url, headers={'User-Agent': 'Mozilla/5.0'})
            raw = urllib.request.urlopen(req, timeout=45).read()
            size = save_image(Image.open(io.BytesIO(raw)), dest)
            source = 'cdn'
        else:
            mm = re.match(r'SPIMG\[(\d+)\]', expr)
            if not mm or int(mm.group(1)) not in SPIMG:
                raise ValueError('unknown image expression %r' % expr)
            fmt, b64 = SPIMG[int(mm.group(1))]
            raw = base64.b64decode(b64)
            size = save_image(Image.open(io.BytesIO(raw)), dest)
            source = 'spimg[%s]' % mm.group(1)
        p['img'] = dest_rel
        manifest.append({'id': pid, 'file': dest_rel, 'w': size[0], 'h': size[1],
                         'bytes': os.path.getsize(dest), 'source': source,
                         'ar': p['ar'], 'en': p['en']})
    except Exception as e:
        p['img'] = ''
        problems.append('product %d: %s (%s)' % (pid, e, expr))
    products.append(p)

doc = {'whatsapp': '201273474911', 'categories': categories, 'products': products}
open(os.path.join(OUT, 'catalog.json'), 'w', encoding='utf8').write(
    json.dumps(doc, ensure_ascii=False, indent=1))
open(os.path.join(OUT, 'image_manifest.json'), 'w', encoding='utf8').write(
    json.dumps(manifest, ensure_ascii=False, indent=1))

print('categories %d, products %d, with photo %d' % (len(categories), len(products), len(manifest)))
for row in manifest:
    print('  %2d  %-12s %4dx%-4d %6dB  %s' % (row['id'], row['file'], row['w'], row['h'],
                                               row['bytes'], row['source']))
if problems:
    print('MISSING PHOTOS:', file=sys.stderr)
    for pr in problems:
        print('  ' + pr, file=sys.stderr)
    sys.exit(1)
if len(manifest) != len(products):
    print('photo count mismatch', file=sys.stderr)
    sys.exit(1)
print('ALL_PRODUCTS_HAVE_PHOTOS')
