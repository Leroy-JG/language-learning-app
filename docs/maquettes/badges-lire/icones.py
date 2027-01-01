"""Les icônes proposées pour les badges de « Lire l'arabe » (docs/badges.md § 11) : écrit icones.json, au format de assets/badges/icones.json.

    python3 docs/maquettes/badges-lire/icones.py        (depuis la racine du dépôt ; demande fonttools et uharfbuzz)
"""
import json,math,uharfbuzz as hb
from fontTools.ttLib import TTFont
from fontTools.pens.svgPathPen import SVGPathPen
from fontTools.pens.transformPen import TransformPen
from fontTools.pens.boundsPen import BoundsPen
R='app/src/main/res/font/'
def glyphes(texte,police,boite):
    """Le contour d'un texte, centré dans la boîte (x, y, largeur, hauteur)."""
    ft=TTFont(R+police); gs=ft.getGlyphSet(); go=ft.getGlyphOrder(); face=hb.Face(hb.Blob.from_file_path(R+police)); font=hb.Font(face)
    b=hb.Buffer(); b.add_str(texte); b.guess_segment_properties(); hb.shape(font,b)
    def dessine(pen,k=1,dx=0,dy=0):
        x=0
        for i,p in zip(b.glyph_infos,b.glyph_positions):
            gs[go[i.codepoint]].draw(TransformPen(pen,(k,0,0,-k,dx+(x+p.x_offset)*k,dy-p.y_offset*k))); x+=p.x_advance
    bp=BoundsPen(gs); dessine(bp); x0,y0,x1,y1=bp.bounds
    X,Y,L,H=boite; k=min(L/(x1-x0),H/(y1-y0)); sp=SVGPathPen(gs,ntos=lambda v:f'{v:.1f}'); dessine(sp,k,X+(L-(x1-x0)*k)/2-x0*k,Y+(H-(y1-y0)*k)/2-y0*k); return sp.getCommands()
I=[1,0,0,1,0,0]
def plein(d,trou=False,pair=False): return {'d':d,'m':I,**({'trou':True} if trou else {}),**({'pair':True} if pair else {})}
def trait(d,w): return {'d':d,'m':I,'w':w}
def point(x,y,r,a=0.35):
    return 'M'+'L'.join(f'{x+r*math.cos(a+k*math.pi/2):.1f} {y+r*math.sin(a+k*math.pi/2):.1f}' for k in range(4))+'Z'
def anneau(n,garde=None,R=60,r=4.4,petit=1.8): return [plein(' '.join(point(50-R*math.sin(2*math.pi*(i+.5)/n),50-R*math.cos(2*math.pi*(i+.5)/n),r if garde is None or i<garde else petit) for i in range(n)))]
d=json.load(open('app/src/main/assets/badges/icones.json',encoding='utf8'))
def petit(parts,k,dx,dy): return [{**p,'m':[k*p['m'][0],k*p['m'][1],k*p['m'][2],k*p['m'][3],k*p['m'][4]+dx,k*p['m'][5]+dy],**({'w':p['w']} if 'w' in p else {})} for p in parts]
NN='noto_naskh_arabic_bold.ttf'
coeur='M50 88C50 88 12 64 12 38C12 24 22 15 33 15C41 15 47 20 50 26C53 20 59 15 67 15C78 15 88 24 88 38C88 64 50 88 50 88Z'
out={
 'mots_lus':[plein(glyphes('باب',NN,(10,24,80,46))),trait('M16 84C34 80 66 80 84 84',6)],
 'sablier':d['sablier'],
 'demi_alphabet':anneau(28,14)+[plein(glyphes('ب',NN,(17,24,66,56)))],
 'alphabet':anneau(28)+[plein(glyphes('ا ي',NN,(14,20,72,62)))],
 'vingt':[plein(glyphes('20','baloo2_extrabold.ttf',(14,20,72,46))),plein(' '.join(point(50+(i-2)*15,82,4.6) for i in range(5)))],
 'je_lis':[plein(d['livre'][0]['d']),plein(d['livre'][1]['d']),plein(glyphes('ا ب',NN,(56,33,27,32)),trou=True),plein(glyphes('ت ج',NN,(16,33,28,34)),trou=True)],
 'sabliers':anneau(27)+petit(d['sablier'],0.84,8,8),
 'alphabet_coeur':[plein(coeur),plein(glyphes('ب',NN,(28,30,44,34)),trou=True)],
}
json.dump(out,open('docs/maquettes/badges-lire/icones.json','w')); print({k:len(v) for k,v in out.items()})
