#!/usr/bin/env python3
"""Build assets/catalog.json + assets/img/*.jpg for the native app from the site's
js/config.v2.js. Run from anywhere; writes into the given assets dir."""
import re, sys, os, json, urllib.request, io
from PIL import Image

SRC = os.path.expanduser('~/work/site/js/config.v2.js')
OUT = sys.argv[1] if len(sys.argv) > 1 else os.path.expanduser('~/work/proj/app/src/main/assets')
IMGDIR = os.path.join(OUT, 'img')
os.makedirs(IMGDIR, exist_ok=True)
s = open(SRC, encoding='utf8').read()

def field(pat, line, default=''):
    m = re.search(pat, line)
    return m.group(1) if m else default

cats = []
for m in re.finditer(r'\{id:"(c\d+)",ar:"([^"]*)",en:"([^"]*)"\}', s):
    cats.append({'id': m.group(1), 'ar': m.group(2), 'en': m.group(3)})

products = []
for line in s.splitlines():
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
    }
    u = re.search(r'unit:\{ar:"([^"]*)",en:"([^"]*)"\}', line)
    p['unitAr'] = u.group(1) if u else 'قطعة'
    p['unitEn'] = u.group(2) if u else 'piece'
    d = re.search(r'desc:\{ar:"((?:[^"\\]|\\.)*)",en:"((?:[^"\\]|\\.)*)"\}', line)
    p['descAr'] = d.group(1) if d else p['ar']
    p['descEn'] = d.group(2) if d else p['en']
    img = field(r',img:"([^"]*)"', line)
    p['img'] = ''
    if img.startswith('http'):
        dest = 'img/p%d.jpg' % pid
        try:
            req = urllib.request.Request(img, headers={'User-Agent': 'Mozilla/5.0'})
            raw = urllib.request.urlopen(req, timeout=40).read()
            im = Image.open(io.BytesIO(raw))
            if im.mode in ('RGBA', 'LA', 'P'):
                im = im.convert('RGBA')
                bg = Image.new('RGB', im.size, (255, 255, 255))
                bg.paste(im, mask=im.split()[3])
                im = bg
            else:
                im = im.convert('RGB')
            im.thumbnail((720, 720))
            im.save(os.path.join(OUT, dest), 'JPEG', quality=82, optimize=True)
            p['img'] = dest
        except Exception as e:
            print('IMG FAIL', pid, e, file=sys.stderr)
    products.append(p)

doc = {'whatsapp': '201273474911', 'categories': cats, 'products': products}
open(os.path.join(OUT, 'catalog.json'), 'w', encoding='utf8').write(
    json.dumps(doc, ensure_ascii=False, indent=1))
print('cats', len(cats), 'products', len(products),
      'with_img', sum(1 for p in products if p['img']))
