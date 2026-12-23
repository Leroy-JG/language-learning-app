from PIL import Image
import os
D='ATELIER/lab3/out/'; O='ATELIER/page2/img/'
def o(n): return Image.open(D+n+'.png').convert('RGB')
def c(n,y0,y1): return o(n).crop((0,y0,822,y1))
def pile(*I,vide=0,fond='#F6F4EE'):
    P=Image.new('RGB',(822,sum(i.height for i in I)+vide*(len(I)-1)),fond); y=0
    for i in I: P.paste(i,(0,y)); y+=i.height+vide
    return P
def g(i,n,w=760,q=84):
    k=min(1,w/i.width); i=i.resize((round(i.width*k),round(i.height*k)),Image.LANCZOS); i.save(O+n+'.webp',quality=q,method=6); print(n,i.size,os.path.getsize(O+n+'.webp')//1024,'Ko')
T='_v.chemin_leger_v.avance_bec_v.ecoute_or_v.maitrise_trait'
V='medine-t1.l01.vocab-1_1'
for n,a,b in (('accueil','chemin','chemin'+T),('mot',V+'_v.part_0.45',V+'_v.part_0.45'+T),('nuit','chemin_nuit','chemin_nuit_v.nuit_emeraude'+T),('reviser','reviser-1-mots','reviser'+T+'-1-mots')):
    g(o(a),'avant-'+n,560); g(o(b),'apres-'+n,560)
for l,s in (('a',''),('b','_v.nuit_emeraude'),('c','_v.nuit_encre')): g(pile(c('chemin_nuit'+s,210,900),c(V+'_nuit'+s,1590,1782)),'2'+l)
for l,s in (('a',''),('b','_v.chemin_leger'),('c','_v.chemin_fil')): g(c('chemin'+s,640,1580),'3'+l)
for l,s in (('a',''),('b','_v.avance_bec'),('c','_v.avance_points')): g(c(V+'_v.part_0.45'+s,0,640),'4'+l)
for l,s in (('a',''),('b','_v.ecoute_or'),('c','_v.ecoute_plein')): g(c(V+'_v.part_0.45'+s,410,1240),'5'+l)
for l,s in (('a',''),('b','_v.maitrise_trait'),('c','_v.maitrise_points')): g(pile(c('reviser'+s+'-1-mots',1134,1312),c('niveaux'+s+'-2',938,1122),c('niveaux'+s+'-3',938,1122)),'6'+l)
G='medine-t1.l13.grammar-1_7'; K='medine-t1.l16.grammar-1_8'
for l,s in (('a',''),('b','_v.titres_souligne'),('c','_v.titres_icone')): g(c(G+s,852,1380),'7'+l)
