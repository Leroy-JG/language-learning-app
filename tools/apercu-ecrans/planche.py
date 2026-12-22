#!/usr/bin/env python3
"""planche.py sortie.png largeur image1 image2 … : met des images côte à côte."""
import sys

from PIL import Image
out,wmax,*names=sys.argv[1:]
ims=[Image.open(n).convert('RGB') for n in names]
h=max(i.height for i in ims); w=sum(i.width for i in ims)+16*(len(ims)-1)
o=Image.new('RGB',(w,h),'#777'); x=0
for i in ims: o.paste(i,(x,0)); x+=i.width+16
r=int(wmax)/w
if r<1: o=o.resize((int(w*r),int(h*r)),Image.LANCZOS)
o.save(out); print(o.size)
