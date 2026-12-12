// Logo de Loura (lām « F1 », le biseau net) : calcule les deux tracés du logo, le corps et le bec
// doré, recadrés sur leur boîte. Ils sont recopiés dans `LamLogo` (app/.../ui/Decor.kt) et dans
// l'icône `app/src/main/res/drawable/ic_launcher_foreground.xml` (lām haut de 48 dp, centré).
// Usage : node tools/logo_lam.js  (affiche W, H et les deux tracés en JSON)
// Le lām est une ligne centrale (courbes de Bézier, boîte de 200) épaissie (32 à 37, queue qui
// s'affine) ; le haut est coupé en biais (bec doré) avec une fente parallèle.
const cub=(p0,p1,p2,p3,t)=>{const u=1-t;return [u*u*u*p0[0]+3*u*u*t*p1[0]+3*u*t*t*p2[0]+t*t*t*p3[0],u*u*u*p0[1]+3*u*u*t*p1[1]+3*u*t*t*p2[1]+t*t*t*p3[1]]};
const lam=[[[127,8],[128.5,56],[134,94],[134,124]],[[134,124],[134,160],[113,172],[84,172]],[[84,172],[54,172],[34,156],[31,128]],[[31,128],[30,118],[32,108],[37,98]]];
const sm=x=>(1-Math.cos(Math.PI*Math.min(1,Math.max(0,x))))/2;
const w=t=>t<0.4?32:t<0.62?32+5*sm((t-0.4)/0.22):37-29*sm((t-0.62)/0.38);
// même échantillonnage que bold.js (80 points par segment), longueur relative
const P=[];lam.forEach((s,i)=>{for(let k=(i?1:0);k<=80;k++)P.push(cub(...s,k/80))});
const L0=[0];for(let i=1;i<P.length;i++)L0.push(L0[i-1]+Math.hypot(P[i][0]-P[i-1][0],P[i][1]-P[i-1][1]));const T=L0.map(x=>x/L0[L0.length-1]);
const Ls=[],Rs=[];
P.forEach((p,i)=>{const q=P[Math.min(i+1,P.length-1)],o=P[Math.max(i-1,0)];let dx=q[0]-o[0],dy=q[1]-o[1];const d=Math.hypot(dx,dy);dx/=d;dy/=d;const h=w(T[i])/2;Ls.push([p[0]-dy*h,p[1]+dx*h]);Rs.push([p[0]+dy*h,p[1]-dx*h]);});
// bout arrondi de la queue : demi-cercle de Ls[fin] à Rs[fin] autour du point final
const e=P[P.length-1],he=w(1)/2,a0=Math.atan2(Ls.at(-1)[1]-e[1],Ls.at(-1)[0]-e[0]);
const cap=[];for(let k=1;k<12;k++){const a=a0-Math.PI*k/12;cap.push([e[0]+he*Math.cos(a),e[1]+he*Math.sin(a)])}
// vérifier le sens : le cap doit passer par l'extérieur (devant le point final)
const dir=[P.at(-1)[0]-P.at(-2)[0],P.at(-1)[1]-P.at(-2)[1]];
const mid=cap[5];const ok=(mid[0]-e[0])*dir[0]+(mid[1]-e[1])*dir[1]>0;
if(!ok){cap.length=0;for(let k=1;k<12;k++){const a=a0+Math.PI*k/12;cap.push([e[0]+he*Math.cos(a),e[1]+he*Math.sin(a)])}}
// lignes de coupe : y = y1 + (x-x1)*pente
const line=(x1,y1,x2,y2)=>({x1,y1,m:(y2-y1)/(x2-x1)});
const top=line(112,36,144,22),gold=line(112,60,144,46),body=line(112,65,144,51);
const side=(ln,p)=>p[1]-(ln.y1+(p[0]-ln.x1)*ln.m); // >0 : sous la ligne
function cross(poly,ln){ // premier segment qui passe de dessus (<0) à dessous (>0)
 for(let i=1;i<poly.length;i++){const a=side(ln,poly[i-1]),b=side(ln,poly[i]);if(a<=0&&b>0){const t=a/(a-b);return {i,pt:[poly[i-1][0]+t*(poly[i][0]-poly[i-1][0]),poly[i-1][1]+t*(poly[i][1]-poly[i-1][1])]}}}
 throw new Error('pas de croisement');
}
function between(ln1,ln2){ // morceau de trait entre deux coupes (ln2 = null : jusqu'au bout)
 const l1=cross(Ls,ln1),r1=cross(Rs,ln1);
 let left,right,end=[];
 if(ln2){const l2=cross(Ls,ln2),r2=cross(Rs,ln2);left=[l1.pt,...Ls.slice(l1.i,l2.i),l2.pt];right=[r1.pt,...Rs.slice(r1.i,r2.i),r2.pt];}
 else{left=[l1.pt,...Ls.slice(l1.i)];right=[r1.pt,...Rs.slice(r1.i)];end=cap;}
 return [...left,...end,...right.reverse()];
}
let nib=between(top,gold),bod=between(body,null);
// simplification (Ramer-Douglas-Peucker)
function rdp(pts,eps){if(pts.length<3)return pts;let dm=0,id=0;const [a,b]=[pts[0],pts.at(-1)];const L=Math.hypot(b[0]-a[0],b[1]-a[1])||1;for(let i=1;i<pts.length-1;i++){const d=Math.abs((b[0]-a[0])*(a[1]-pts[i][1])-(a[0]-pts[i][0])*(b[1]-a[1]))/L;if(d>dm){dm=d;id=i}}if(dm>eps){return [...rdp(pts.slice(0,id+1),eps).slice(0,-1),...rdp(pts.slice(id),eps)]}return [a,b]}
nib=rdp(nib,0.08);bod=rdp(bod,0.08);
const all=[...nib,...bod];const minX=Math.min(...all.map(p=>p[0])),maxX=Math.max(...all.map(p=>p[0])),minY=Math.min(...all.map(p=>p[1])),maxY=Math.max(...all.map(p=>p[1]));
const f=n=>(Math.round(n*10)/10).toString();
const d=pts=>'M'+pts.map(p=>f(p[0]-minX)+' '+f(p[1]-minY)).join('L')+'Z';
const out={W:+(maxX-minX).toFixed(1),H:+(maxY-minY).toFixed(1),body:d(bod),nib:d(nib),nb:[bod.length,nib.length],bbox:[minX,minY,maxX,maxY]};
console.log(JSON.stringify({W:out.W,H:out.H,body:out.body,nib:out.nib},null,1));
