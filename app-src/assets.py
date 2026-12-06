import re,urllib.request,os,shutil
from PIL import Image
W=os.path.expanduser('~/work'); A=W+'/proj/app/src/main/assets'; S=W+'/site'
for d in ('js','css','img'): os.makedirs(f'{A}/{d}',exist_ok=True)
s=open(S+'/js/config.v2.js',encoding='utf8').read(); out=s
for m in re.finditer(r'\{id:(\d+),[^\n]*?img:"(https://[^"]+)"',s):
    i,u=m.group(1),m.group(2)
    d=urllib.request.urlopen(urllib.request.Request(u,headers={'User-Agent':'Mozilla/5.0'}),timeout=30).read()
    open(f'/tmp/raw{i}','wb').write(d)
    im=Image.open(f'/tmp/raw{i}')
    if im.mode in('RGBA','LA','P'):
        im=im.convert('RGBA'); bg=Image.new('RGB',im.size,(255,255,255)); bg.paste(im,mask=im.split()[3]); im=bg
    else: im=im.convert('RGB')
    im.thumbnail((700,700)); im.save(f'{A}/img/p{i}.jpg','JPEG',quality=80,optimize=True)
    out=out.replace('img:"'+u+'"','img:"img/p%s.jpg"'%i)
open(A+'/js/config.v2.js','w',encoding='utf8').write(out)
for f in 'index.html checkout.html quote.html app.v4.js checkout.v3.js quote.v3.js lang.v4.js strip.v4.js zoom.v4.js motion.v3.js v3.css v4.css'.split(): shutil.copy(f'{S}/{f}',A)
for f in 'images-a.v2.js images-b.v2.js extra.js animations.v2.js animations-hero.js menu.js brand-strip.js owner.js'.split(): shutil.copy(f'{S}/js/{f}',A+'/js')
shutil.copy(S+'/css/style.v2.css',A+'/css')
for f in ('index.html','checkout.html','quote.html'):
    p=f'{A}/{f}'; h=open(p,encoding='utf8').read()
    h=re.sub(r'<meta http-equiv="Content-Security-Policy"[^>]*>','',h)
    h=re.sub(r'<script defer src="https://cloud.umami.is[^>]*></script>','',h)
    h=re.sub(r'<link rel="preconnect"[^>]*>','',h)
    open(p,'w',encoding='utf8').write(h)
print('ASSETS_DONE')
