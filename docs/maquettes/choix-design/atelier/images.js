// Deux déclinaisons automatiques des images OpenMoji : « encre » (contour vert de Loura, couleurs adoucies) et « plat » (sans contour).
const {chromium}=require('playwright'),fs=require('fs');
const S='/tmp/claude-0/s/371909457787/scratchpad/polices/npm/node_modules/openmoji/color/svg/';
const txt=fs.readFileSync('/home/user/language-learning-app/docs/licenses/OpenMoji.txt','utf8');
const noms={}; for(const m of txt.matchAll(/([a-z][a-z-]*) ([0-9A-F]{4,5}(?:-[0-9A-F]{4,5})*)(?= ·|\s|$|,|\))/g)) noms[m[1]]=m[2];
// Palette de Loura : ivoire, émeraude, or, et trois encres de manuscrit (vermillon, bleu, brun).
const P={ 'ffffff':'FFFDF6','f4aa41':'E3B24A','fcea2b':'F0D27A','f1b31c':'DDA62F','e27022':'C98A22','ea5a47':'CF6147','d22f27':'A9402C','ffa7c0':'EBB6A2','e67a94':'D98F78',
 '92d3f5':'A9D3CB','61b2e4':'5FA79C','1e50a0':'1F5F78','b1cc33':'8DB97A','5c9e31':'0B7A4B','a57939':'A9793F','6a462f':'6E4A2D','d0cfce':'DDD8CB','9b9b9a':'B3AD9E','3f3f3f':'3B4A42','fadcbc':'F0CFA9','debb90':'D9AE7E','c19a65':'B98A54','a57c52':'9A6E45','000000':'0B4A30','000':'0B4A30','b399c8':'9C8FB0','8967aa':'7C6C97','61b2e4':'5FA79C','186648':'0A5B39'};
const teinte=s=>s.replace(/#([0-9a-fA-F]{6}|[0-9a-fA-F]{3})\b/g,(m,h)=>{let k=h.toLowerCase(); if(k.length===3&&k!=='000')k=[...k].map(c=>c+c).join(''); return '#'+(P[k]||h)});
const encre=s=>teinte(s).replace(/<svg /,'<svg fill="#0B4A30" ');
const plat=s=>teinte(s.replace(/<g id="line"[\s\S]*?<\/g>\s*(?=<\/svg>|<g id=)/,''));
(async()=>{const b=await chromium.launch();const c=await b.newContext({viewport:{width:256,height:256}});const p=await c.newPage();
 const L=process.argv.slice(2).length?process.argv.slice(2):Object.keys(noms); let n=0,inconnues=new Set();
 for(const nom of L){const f=S+noms[nom]+'.svg'; if(!noms[nom]||!fs.existsSync(f)){console.log('absent',nom,noms[nom]);continue}
  const svg=fs.readFileSync(f,'utf8'); for(const m of svg.matchAll(/#([0-9a-fA-F]{6})\b/g)) if(!P[m[1].toLowerCase()]) inconnues.add(m[1].toLowerCase());
  for(const [v,g] of [['encre',encre],['plat',plat]]){await p.setContent(`<body style="margin:0;background:transparent"><div style="width:256px;height:256px">${g(svg).replace(/<svg /,'<svg width="256" height="256" ')}</div>`);await p.screenshot({path:`images/${v}/${nom}.png`,omitBackground:true})} n++}
 console.log(n,'images ; couleurs sans correspondance :',[...inconnues].join(' ')); await b.close()})()
