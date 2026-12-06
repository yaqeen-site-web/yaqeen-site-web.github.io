#!/usr/bin/env python3
"""Build gate: every product in assets/catalog.json must have its own real photo.

Fails (exit 1) when a product has no img, the file is missing/empty/unreadable,
two products point at the same file, or two products use byte-identical photos.
Run from build.sh before the APK is packaged.
"""
import hashlib
import json
import os
import sys

from PIL import Image

assets = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(__file__), '..', 'assets')
assets = os.path.abspath(assets)
doc = json.load(open(os.path.join(assets, 'catalog.json'), encoding='utf8'))
products = doc.get('products', [])
errors, seen_files, seen_hashes = [], {}, {}

if not products:
    errors.append('catalog has no products')

for p in products:
    pid = p.get('id')
    rel = (p.get('img') or '').strip()
    if not rel:
        errors.append('product %s (%s): no image' % (pid, p.get('en', '')[:40]))
        continue
    path = os.path.join(assets, rel)
    if not os.path.isfile(path):
        errors.append('product %s: missing file %s' % (pid, rel))
        continue
    if os.path.getsize(path) < 2000:
        errors.append('product %s: %s is only %d bytes' % (pid, rel, os.path.getsize(path)))
        continue
    if rel in seen_files:
        errors.append('products %s and %s share the file %s' % (seen_files[rel], pid, rel))
    seen_files[rel] = pid
    try:
        im = Image.open(path)
        im.load()
    except Exception as e:
        errors.append('product %s: %s does not decode (%s)' % (pid, rel, e))
        continue
    if min(im.size) < 200:
        errors.append('product %s: %s is only %dx%d' % (pid, rel, im.size[0], im.size[1]))
    h = hashlib.sha256(open(path, 'rb').read()).hexdigest()
    if h in seen_hashes:
        errors.append('products %s and %s use identical photos' % (seen_hashes[h], pid))
    seen_hashes[h] = pid

print('asset check: %d products, %d unique photo files, %d unique images'
      % (len(products), len(seen_files), len(seen_hashes)))
if errors:
    print('ASSET CHECK FAILED:', file=sys.stderr)
    for e in errors:
        print('  ' + e, file=sys.stderr)
    sys.exit(1)
print('ASSET_CHECK_OK')
