// « encre » sans visage : on retire du contour les petits traits posés dans la figure (yeux, bouche, nez).
const {chromium}=require('playwright'),fs=require('fs');
const src=fs.readFileSync('images.js','utf8'); const head=src.slice(0,src.indexOf('(async()=>'));
eval(head.replace("const {chromium}=require('playwright'),fs=require('fs');",'').replace(/const (S|txt|noms|P|teinte|encre|plat)\b/g,'globalThis.$1'));
(async()=>{const b=await chromium.launch();const p=await (await b.newContext({viewport:{width:256,height:256}})).newPage();
for(const nom of ['boy','man','doctor','student','teacher','elder','girl','woman','cat','fish','rooster','dog','camel','horse','donkey']){ if(!noms[nom]) {console.log('absent',nom);continue}
 const svg=encre(fs.readFileSync(S+noms[nom]+'.svg','utf8')).replace(/<svg /,'<svg width="256" height="256" ');
 await p.setContent(`<body style="margin:0;background:transparent"><div style="width:256px;height:256px">${svg}</div>`);
 const n=await p.evaluate(()=>{let n=0;for(const e of document.querySelectorAll('#line circle,#line path,#line ellipse,#line line,#line polyline')){const r=e.getBBox();const f=getComputedStyle(e).fill;if(r.width<11&&r.height<7&&r.x>24&&r.x+r.width<49&&r.y>14&&r.y+r.height<46){e.remove();n++}}return n});
 await p.screenshot({path:`images/encre/${nom}.png`,omitBackground:true}); process.stdout.write(nom+':'+n+' ')} console.log(); await b.close()})()
