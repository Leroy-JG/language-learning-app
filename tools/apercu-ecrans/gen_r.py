"""Fabrique le « R » d'Android (les numéros des textes, images et polices) à partir de app/src/main/res."""
import os
import xml.etree.ElementTree as ET

os.chdir(os.path.dirname(os.path.abspath(__file__)))
res = '../../app/src/main/res'
out=['package io.github.leroyjg.arabe','','@Suppress("ClassName", "unused")','object R {']
n=0; table=[]
def add(kind,names):
    global n
    out.append(f'    object {kind} {{')
    for nm in names:
        n+=1; out.append(f'        const val {nm} = {n}'); table.append((n,kind,nm))
    out.append('    }')
root=ET.parse(res+'/values/strings.xml').getroot()
add('string',[e.get('name') for e in root if e.tag=='string'])
add('plurals',[e.get('name') for e in root if e.tag=='plurals'])
add('array',[e.get('name') for e in root if e.tag=='string-array'])
add('drawable',sorted({os.path.splitext(f)[0] for d in ('drawable','drawable-nodpi') for f in os.listdir(f'{res}/{d}')}))
add('font',sorted(os.path.splitext(f)[0] for f in os.listdir(res+'/font')))
add('raw',sorted(os.path.splitext(f)[0] for f in os.listdir(res+'/raw')))
add('mipmap',['ic_launcher'])
out.append('}')
def write(p,t):
    os.makedirs(os.path.dirname(p) or '.', exist_ok=True)
    if not os.path.exists(p) or open(p).read()!=t: open(p,'w').write(t)
write('gen/io/github/leroyjg/arabe/R.kt','\n'.join(out)+'\n')
write('restable.tsv','\n'.join(f'{a}\t{b}\t{c}' for a,b,c in table))
write('gen/io/github/leroyjg/arabe/BuildConfig.kt', 'package io.github.leroyjg.arabe\n\nobject BuildConfig {\n    const val VERSION_NAME = "0.1.0"\n    const val DEBUG = false\n}\n')
