import sys,os
sys.path.insert(0,'/tmp/claude-0/s/371909457787/scratchpad/venv/lib/python3.11/site-packages')
from PIL import Image
D='out/'; O='/tmp/claude-0/s/371909457787/scratchpad/page/img/'; FOND='#F6F4EE'
def o(n): return Image.open(D+n+'.png').convert('RGB')
def c(n,y0,y1,x0=0,x1=822): return o(n).crop((x0,y0,x1,y1))
def pile(*I,vide=0,fond=FOND):
    h=sum(i.height for i in I)+vide*(len(I)-1); P=Image.new('RGB',(max(i.width for i in I),h),fond); y=0
    for i in I: P.paste(i,(0,y)); y+=i.height+vide
    return P
def g(i,n,w=760,q=84):
    k=min(1,w/i.width); i=i.resize((round(i.width*k),round(i.height*k)),Image.LANCZOS) if k<1 else i; i.save(O+n+'.webp',quality=q,method=6); print(n,i.size,os.path.getsize(O+n+'.webp')//1024,'Ko')
T='_v.titre_bhai_v.texte_moyen_v.couleurs_deux_v.bouton_bec_v.barre_point_v.images_loura_v.correction_maitre_v.blocs_trait'
# avant / après
for n,s in (('accueil','accueil'),('correction','medine-t1.l01.vocab-1_4_faux'),('mot','medine-t1.l01.vocab-1_1')):
    g(o(s),f'avant-{n}',560); g(o(s+T),f'apres-{n}',560)
g(o('reviser-1-mots'),'avant-reviser',560); g(o('reviser'+T+'-1-mots'),'apres-reviser',560)
# 1 écriture
for l,s in (('a',''),('b','_v.titre_bhai_v.texte_moyen'),('c','_v.texte_sche')): g(c('ecriture_h360'+s,0,650),'1'+l)
# 2 couleurs
for l,s in (('a',''),('b','_v.couleurs_deux'),('c','_v.couleurs_manuscrit')): g(c('liste_medine-t1.l04_h2700'+s,3768,4636),'2'+l)
# 3 bouton
M='medine-t1.l01.vocab-1_4_h520_choisi'
for l,s in (('a',''),('b','_v.bouton_bec'),('c','_v.bouton_calame')): g(c(M+s,372,1040),'3'+l)
# 4 barre
for l,s in (('a',''),('b','_v.barre_point'),('c','_v.barre_trait')): g(c('accueil'+s,1478,1782),'4'+l)
# 5 images : une carte de mot, puis huit dessins
def grille(d,noms):
    P=Image.new('RGB',(822,452),'#FFFFFF')
    for k,n in enumerate(noms):
        i=Image.open(d(n)).convert('RGBA').resize((168,168),Image.LANCZOS); P.paste(i,(24+(k%4)*201,38+(k//4)*204),i)
    return P
N='mosque key book pen door bed man girl'.split()
R='/home/user/language-learning-app/app/src/main/res/drawable-nodpi/icon_'
for l,s,d in (('a','',lambda n:R+n+'.png'),('b','_v.images_encre',lambda n:f'images/encre/{n}.png'),('c','_v.images_loura',lambda n:f'images/loura/{n}.png')):
    g(pile(c('medine-t1.l01.vocab-1_1'+s,150,738),grille(d,N)),'5'+l)
# 6 correction
K='medine-t1.l01.vocab-1_4'
for l,s in (('a',''),('b','_v.correction_maitre'),('c','_v.correction_surligne')):
    j=c(K+'_juste'+s,1262,1500); g(pile(j,c(K+'_faux'+s,1210,1782)),'6'+l)
# 7 Réviser
for l,s in (('a',''),('b','_v.blocs_trait'),('c','_v.blocs_points')): g(c('reviser'+s+'-1-mots',462,940),'7'+l)
