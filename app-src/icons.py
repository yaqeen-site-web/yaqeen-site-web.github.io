from PIL import Image,ImageDraw,ImageFont
import os,glob
fs=glob.glob('/usr/share/fonts/**/*.ttf',recursive=True); f=fs[0] if fs else None
for d,sz in [('mdpi',48),('hdpi',72),('xhdpi',96),('xxhdpi',144),('xxxhdpi',192)]:
    im=Image.new('RGB',(sz,sz),(8,12,22));dr=ImageDraw.Draw(im)
    dr.rectangle([sz*.06,sz*.06,sz*.94,sz*.94],outline=(217,180,95),width=max(2,sz//32))
    ft=ImageFont.truetype(f,int(sz*.6)) if f else ImageFont.load_default()
    dr.text((sz/2,sz/2),'Y',font=ft,fill=(217,180,95),anchor='mm')
    o=f'main-src/res/mipmap-{d}';os.makedirs(o,exist_ok=True);im.save(o+'/ic_launcher.png')
