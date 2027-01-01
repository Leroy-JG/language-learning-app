// Icônes des badges (dessinées sur une boîte de 100, gravées au centre de la pièce de métal).
// Chaque icône est une liste d'éléments : {d} plein, {d, w} trait arrondi d'épaisseur w, {d, rule:'evenodd'}.
// Usage : node tools/icones_badges.js --planche CATALOGUE.json SORTIE.html   (planche de toutes les icônes)
const fs = require('fs');

const f = n => (Math.round(n * 10) / 10).toString();
const circle = (cx, cy, r) => `M${f(cx - r)} ${f(cy)}A${r} ${r} 0 1 0 ${f(cx + r)} ${f(cy)}A${r} ${r} 0 1 0 ${f(cx - r)} ${f(cy)}Z`;
const rrect = (x, y, w, h, r) =>
  `M${f(x + r)} ${f(y)}H${f(x + w - r)}A${r} ${r} 0 0 1 ${f(x + w)} ${f(y + r)}V${f(y + h - r)}` +
  `A${r} ${r} 0 0 1 ${f(x + w - r)} ${f(y + h)}H${f(x + r)}A${r} ${r} 0 0 1 ${f(x)} ${f(y + h - r)}` +
  `V${f(y + r)}A${r} ${r} 0 0 1 ${f(x + r)} ${f(y)}Z`;
const line = (...p) => 'M' + p.reduce((a, v, i) => a + (i % 2 ? ' ' : (i ? 'L' : '')) + f(v), '');
const poly = (...p) => line(...p) + 'Z';
const ellipse = (cx, cy, rx, ry) => `M${f(cx - rx)} ${f(cy)}A${rx} ${ry} 0 1 0 ${f(cx + rx)} ${f(cy)}A${rx} ${ry} 0 1 0 ${f(cx - rx)} ${f(cy)}Z`;
const T = (els, dx, dy, s = 1) => els.map(e => ({ ...e, t: `translate(${dx} ${dy}) scale(${s})${e.t ? ' ' + e.t : ''}`, w: e.w }));
const S = W => d => ({ d, w: W });
const P = d => ({ d });

// ---------- Motifs réutilisés ----------
const flamme = (cx, base, k = 1) => ({
  d: `M${f(cx)} ${f(base - 70 * k)}C${f(cx)} ${f(base - 70 * k)} ${f(cx - 28 * k)} ${f(base - 44 * k)} ${f(cx - 28 * k)} ${f(base - 22 * k)}` +
     `A${f(28 * k)} ${f(28 * k)} 0 0 0 ${f(cx + 28 * k)} ${f(base - 22 * k)}C${f(cx + 28 * k)} ${f(base - 36 * k)} ${f(cx + 18 * k)} ${f(base - 48 * k)} ${f(cx + 12 * k)} ${f(base - 54 * k)}` +
     `C${f(cx + 12 * k)} ${f(base - 44 * k)} ${f(cx + 8 * k)} ${f(base - 38 * k)} ${f(cx + 2 * k)} ${f(base - 36 * k)}C${f(cx + 6 * k)} ${f(base - 48 * k)} ${f(cx)} ${f(base - 70 * k)} ${f(cx)} ${f(base - 70 * k)}Z` +
     `M${f(cx)} ${f(base - 26 * k)}C${f(cx)} ${f(base - 26 * k)} ${f(cx - 10 * k)} ${f(base - 17 * k)} ${f(cx - 10 * k)} ${f(base - 9 * k)}A${f(10 * k)} ${f(10 * k)} 0 0 0 ${f(cx + 10 * k)} ${f(base - 9 * k)}C${f(cx + 10 * k)} ${f(base - 17 * k)} ${f(cx)} ${f(base - 26 * k)} ${f(cx)} ${f(base - 26 * k)}Z`,
  rule: 'evenodd',
});
const flammePleine = (cx, base, k = 1) => ({ d: flamme(cx, base, k).d.split('Z')[0] + 'Z' });
const eclat = (cx, cy, r) => P(`M${f(cx)} ${f(cy - r)}Q${f(cx + r * .18)} ${f(cy - r * .18)} ${f(cx + r)} ${f(cy)}Q${f(cx + r * .18)} ${f(cy + r * .18)} ${f(cx)} ${f(cy + r)}Q${f(cx - r * .18)} ${f(cy + r * .18)} ${f(cx - r)} ${f(cy)}Q${f(cx - r * .18)} ${f(cy - r * .18)} ${f(cx)} ${f(cy - r)}Z`);
const goutte = (cx, cy, k = 1) => P(`M${f(cx)} ${f(cy - 34 * k)}C${f(cx)} ${f(cy - 34 * k)} ${f(cx - 24 * k)} ${f(cy - 6 * k)} ${f(cx - 24 * k)} ${f(cy + 8 * k)}A${f(24 * k)} ${f(24 * k)} 0 0 0 ${f(cx + 24 * k)} ${f(cy + 8 * k)}C${f(cx + 24 * k)} ${f(cy - 6 * k)} ${f(cx)} ${f(cy - 34 * k)} ${f(cx)} ${f(cy - 34 * k)}Z`);
const vague = (x1, x2, y, a) => { const m = (x1 + x2) / 2, q = (x2 - x1) / 4; return `M${f(x1)} ${f(y)}C${f(x1 + q * .6)} ${f(y - a)} ${f(m - q * .6)} ${f(y - a)} ${f(m)} ${f(y)}S${f(x2 - q * .6)} ${f(y + a)} ${f(x2)} ${f(y)}`; };
const etoile = (cx, cy, R, r = R * .45, n = 5) => { let d = ''; for (let i = 0; i < 2 * n; i++) { const a = -Math.PI / 2 + i * Math.PI / n, k = i % 2 ? r : R; d += (i ? 'L' : 'M') + f(cx + k * Math.cos(a)) + ' ' + f(cy + k * Math.sin(a)); } return P(d + 'Z'); };
const palme = (x, base, h, k = 1) => {
  const top = base - h, els = [S(7 * k)(`M${f(x)} ${f(base)}C${f(x + 3 * k)} ${f(base - h * .5)} ${f(x - 3 * k)} ${f(top + 10 * k)} ${f(x)} ${f(top)}`)];
  for (const [dx, dy] of [[-30, 14], [-26, -6], [0, -22], [26, -6], [30, 14]]) {
    const ex = x + dx * k, ey = top + dy * k, mx = x + dx * k * .5, my = top + dy * k * .5;
    els.push(P(`M${f(x)} ${f(top)}Q${f(mx - (dy > 0 ? 0 : dx * .1) * k)} ${f(my - 13 * k)} ${f(ex)} ${f(ey)}Q${f(mx)} ${f(my - 1 * k)} ${f(x)} ${f(top + 3 * k)}Z`));
  }
  return els;
};
const livreDebout = (x, base, w, h, r = 4) => P(rrect(x, base - h, w, h, r));
const sol = (x1, x2, y, w = 6) => S(w)(line(x1, y, x2, y));
const brique = (x, y, w, h) => P(rrect(x, y, w, h, 2.5));
const calendrier = () => [S(6)(rrect(20, 24, 60, 56, 9)), S(6)(line(20, 40, 80, 40)), S(6)(line(36, 16, 36, 30)), S(6)(line(64, 16, 64, 30))];
const coeur = (cx, cy, k = 1) => P(`M${f(cx)} ${f(cy + 26 * k)}C${f(cx - 6 * k)} ${f(cy + 20 * k)} ${f(cx - 30 * k)} ${f(cy + 4 * k)} ${f(cx - 30 * k)} ${f(cy - 10 * k)}A${f(15 * k)} ${f(15 * k)} 0 0 1 ${f(cx)} ${f(cy - 16 * k)}A${f(15 * k)} ${f(15 * k)} 0 0 1 ${f(cx + 30 * k)} ${f(cy - 10 * k)}C${f(cx + 30 * k)} ${f(cy + 4 * k)} ${f(cx + 6 * k)} ${f(cy + 20 * k)} ${f(cx)} ${f(cy + 26 * k)}Z`);
const coche = (x, y, k = 1, w = 7) => S(w)(line(x - 12 * k, y, x - 4 * k, y + 8 * k, x + 12 * k, y - 9 * k));
const laurier = () => {
  const els = [];
  for (const s of [-1, 1]) {
    els.push(S(4)(`M${f(50 + s * 10)} 88C${f(50 + s * 34)} 82 ${f(50 + s * 40)} 56 ${f(50 + s * 34)} 30`));
    for (let i = 0; i < 4; i++) {
      const t = i / 4, x = 50 + s * (16 + 22 * Math.sin(t * 1.9)), y = 82 - 50 * t;
      els.push(P(ellipse(0, 0, 6, 3).replace(/^/, ''))); els[els.length - 1].t = `translate(${f(x + s * 5)} ${f(y)}) rotate(${s * (-40 + t * 30)})`;
    }
  }
  return els;
};

// Icônes des cours (reprises de tools/icones_cours.js, boîte de 200 ramenée à 100)
function medine(n, toutDroits = false) {
  const H = [78, 88, 74, 84], BW = 20, GAP = 6, BASE = 144, lean = 13;
  let x = 0; const items = [];
  H.forEach((h, i) => { const sel = i === n && !toutDroits; items.push({ x, h, sel }); x += BW + GAP + (sel ? h * Math.sin(lean * Math.PI / 180) - 2 : 0); });
  const total = x - GAP, off = 100 - total / 2;
  const els = items.map(b => { const X = off + b.x; const el = P(rrect(X, BASE - b.h, BW, b.h, 6)); if (b.sel) el.t = `rotate(${lean} ${f(X + BW)} ${BASE})`; return el; });
  els.push(S(9)(`M${f(off - 8)} 150H${f(off + total + 8)}`));
  return T(els, -20, -22, .7);
}
function sarf(leaves) {
  const els = [S(13)(leaves === 1 ? 'M100 124V84' : 'M100 124V76'), P('M100 96C90 78 72 72 58 76C62 92 80 102 100 96Z')];
  if (leaves === 2) els.push(P('M100 84C108 68 124 62 140 66C136 82 120 90 100 84Z'));
  for (const d of ['M100 124C100 136 88 142 78 152', 'M100 124V156', 'M100 124C100 136 112 142 122 152']) els.push(S(10)(d));
  return T(els, -25, -32, .75);
}
const ajroumiya = () => T([S(12)(rrect(60, 58, 80, 86, 12)), S(14)('M48 56H152'), S(14)('M48 146H152'), S(8)('M78 84H122'), S(8)('M78 102H122'), S(8)('M78 120H100'), P(circle(120, 122, 10))], -20, -20, .7);
const avecLaurier = els => [...T(els, 16, 8, .68), ...laurier()];

const LAM = JSON.parse(fs.existsSync(__dirname + '/../app/src/main/res/drawable/ic_launcher_foreground.xml') ?
  JSON.stringify([...fs.readFileSync(__dirname + '/../app/src/main/res/drawable/ic_launcher_foreground.xml', 'utf8').matchAll(/android:pathData="([^"]+)"/g)].map(m => m[1])) : '[]');

const ICONES = {
  // ---- Série de leçons : la flamme grandit ----
  etincelle: [eclat(50, 52, 30), eclat(76, 26, 9), eclat(26, 74, 7)],
  braise: [flamme(50, 84, .62), P(circle(32, 30, 4)), P(circle(64, 22, 3.2)), P(circle(48, 14, 2.6))],
  feu_camp: [flamme(50, 72, .75), S(7)(line(24, 86, 76, 72)), S(7)(line(24, 72, 76, 86))],
  brasier: [flamme(50, 86, 1), flammePleine(22, 86, .48), flammePleine(78, 86, .48)],
  grand_feu: [flamme(50, 80, .95), flammePleine(24, 80, .6), flammePleine(76, 80, .6), sol(16, 84, 88, 7)],
  phare: [P('M40 36H60L66 84H34Z'), { d: 'M37.5 54H62.5V60H37.5ZM35.6 70H64.4V76H35.6Z', fill: 'trou' }, P(rrect(38, 20, 24, 14, 3)), P('M36 20L50 10L64 20Z'), S(4)(line(30, 26, 12, 20)), S(4)(line(30, 30, 12, 36)), S(4)(line(70, 26, 88, 20)), S(4)(line(70, 30, 88, 36)), sol(20, 80, 88, 6)],
  // ---- Série de révisions : l'eau grossit ----
  goutte: [goutte(50, 52, 1.05)],
  source: [goutte(50, 42, .72), S(5)(ellipse(50, 80, 24, 6)), S(4)(ellipse(50, 80, 36, 10))],
  ruisseau: [S(7)(vague(16, 84, 40, 9)), S(7)(vague(16, 84, 62, 9))],
  riviere: [S(7)(vague(14, 86, 30, 8)), S(7)(vague(14, 86, 50, 8)), S(7)(vague(14, 86, 70, 8))],
  fleuve: [P('M28 58H72L64 68H36Z'), P('M50 20L50 54L30 54Z'), S(4)(line(50, 18, 50, 58)), S(6)(vague(12, 88, 78, 6)), S(5)(vague(22, 78, 90, 4))],
  ocean: [P('M14 76C14 50 34 26 60 26C76 26 86 38 86 50C86 60 78 66 70 66C62 66 56 60 58 52C60 44 70 44 70 44C64 38 56 38 50 42C38 50 38 66 46 76Z'), S(6)(vague(10, 90, 86, 5))],
  // ---- Jours d'étude : la graine devient oasis ----
  graine: [P(ellipse(0, 0, 14, 22)), S(3.5)('M50 32C46 44 46 58 52 70'), sol(26, 74, 84, 6)].map((e, i) => i === 0 ? { ...e, t: 'translate(50 52) rotate(28)' } : e),
  pousse: [S(7)('M50 84V46'), P('M50 60C42 44 28 40 16 44C20 58 34 64 50 60Z'), P('M50 50C56 34 70 28 84 32C80 46 66 52 50 50Z'), sol(26, 74, 86, 6)],
  jeune_palmier: [...palme(50, 84, 38, .8), sol(26, 74, 86, 6)],
  palmier: [...palme(50, 86, 56, 1.05), P(circle(44, 40, 3.5)), P(circle(52, 42, 3.5)), sol(24, 76, 88, 6)],
  palmeraie: [...palme(36, 86, 50, .85), ...palme(66, 86, 38, .7), sol(14, 86, 88, 6)],
  oasis: [...palme(40, 70, 46, .8), P(ellipse(56, 82, 32, 7)), P(circle(78, 26, 8))],
  // ---- Chapitres terminés : de la feuille à la grande bibliothèque ----
  feuillet: [S(6)('M30 16H58L72 30V84H30Z'), S(5)('M58 16V30H72'), S(5)(line(40, 46, 62, 46)), S(5)(line(40, 58, 62, 58)), S(5)(line(40, 70, 54, 70))],
  cahier: [S(6)(rrect(30, 16, 44, 68, 6)), ...[28, 42, 56, 70].map(y => P(circle(30, y, 4.5))), S(5)(line(42, 34, 62, 34)), S(5)(line(42, 48, 62, 48))],
  livre: [P('M14 26C26 20 40 20 48 28V82C40 74 26 74 14 80Z'), P('M86 26C74 20 60 20 52 28V82C60 74 74 74 86 80Z')],
  rayonnage: [livreDebout(20, 82, 13, 52), livreDebout(37, 82, 13, 60), livreDebout(54, 82, 13, 46), { ...livreDebout(70, 82, 12, 54), t: 'rotate(14 82 82)' }, sol(14, 88, 88, 7)],
  bibliotheque: [S(6)(rrect(16, 14, 68, 74, 6)), S(6)(line(16, 50, 84, 50)), ...[[24, 9, 28], [36, 9, 24], [48, 9, 30], [60, 9, 26]].map(([x, w, h]) => livreDebout(x, 46, w, h, 2.5)), ...[[24, 9, 26], [36, 9, 30], [64, 9, 28]].map(([x, w, h]) => livreDebout(x, 84, w, h, 2.5)), { ...livreDebout(48, 84, 9, 28, 2.5), t: 'rotate(-12 48 84)' }],
  sagesse: [P('M50 10L88 30H12Z'), P(rrect(12, 32, 76, 6, 2)), ...[18, 34, 58, 74].map(x => P(rrect(x, 42, 8, 34, 2))), P(rrect(12, 78, 76, 6, 2)), P(rrect(6, 86, 88, 6, 2)), { d: 'M42 20C46 18 49 19 50 21C51 19 54 18 58 20V27C54 25 51 26 50 28C49 26 46 25 42 27Z', fill: 'trou' }],
  // ---- Leçons terminées : les outils de l'écriture ----
  crayon: [{ d: 'M26 66L62 30L72 40L36 76L22 80Z', w: 6 }, S(6)(line(56, 36, 66, 46)), P('M22 80L26 66L36 76Z')],
  plume: [P('M78 14C52 18 34 38 30 70L36 70C44 54 56 44 70 40C60 40 52 44 46 48C52 34 64 24 78 14Z'), S(5)(line(30, 70, 22, 86))],
  calame: [S(8)(line(72, 16, 32, 70)), P('M32 70L22 86L36 76Z'), P('M70 70C70 70 62 80 62 85A8 8 0 0 0 78 85C78 80 70 70 70 70Z')],
  encrier: [P('M28 56H72V80A6 6 0 0 1 66 86H34A6 6 0 0 1 28 80Z'), P(rrect(38, 46, 24, 12, 3)), S(6)(line(54, 50, 76, 14)), P('M74 18L80 10L80 20Z')],
  manuscrit: [S(6)(rrect(24, 24, 52, 54, 4)), P(rrect(16, 16, 68, 12, 6)), P(rrect(16, 72, 68, 12, 6)), S(5)(line(34, 40, 66, 40)), S(5)(line(34, 52, 66, 52)), S(5)(line(34, 64, 54, 64))],
  calligraphe: [S(6)(rrect(14, 30, 48, 50, 4)), P(rrect(8, 24, 60, 11, 5.5)), P(rrect(8, 74, 60, 11, 5.5)), S(5)(line(24, 46, 50, 46)), S(5)(line(24, 58, 44, 58)), S(8)(line(88, 14, 56, 62)), P('M56 62L48 76L60 68Z'), eclat(80, 74, 9)],
  // ---- Grammaire solide : de la pierre à la citadelle ----
  pierre: [P(rrect(30, 50, 40, 26, 5)), S(4)(line(38, 58, 52, 58)), sol(18, 82, 84, 6)],
  fondations: [brique(16, 56, 21, 16), brique(40, 56, 21, 16), brique(64, 56, 21, 16), brique(28, 38, 21, 16), sol(12, 88, 80, 6)],
  murs: [...[0, 1, 2, 3].flatMap(r => (r % 2 ? [[16, 14], [32, 21], [55, 21], [78, 8]] : [[16, 21], [39, 21], [62, 22]]).map(([x, w]) => brique(x, 22 + r * 15, w, 12)))],
  maison: [P('M50 16L86 46H76V84H24V46H14Z'), { d: rrect(42, 60, 16, 24, 3), fill: 'trou' }],
  palais: [P('M14 84V40L22 32L30 40V52H70V40L78 32L86 40V84Z'), P('M36 52V36H64V52Z'), P('M42 36L50 22L58 36Z'), { d: 'M42 84V70A8 8 0 0 1 58 70V84Z', fill: 'trou' }],
  citadelle: [P('M12 86V30H16V24H22V30H26V24H32V30H36V86Z'), P('M64 86V30H68V24H74V30H78V24H84V30H88V86Z'), P('M36 86V46H40V40H46V46H54V40H60V46H64V86Z'), { d: 'M44 86V72A6 6 0 0 1 56 72V86Z', fill: 'trou' }, S(3.5)(line(24, 24, 24, 10)), P('M24 10L34 14L24 18Z')],
  // ---- Familles à icône fixe ----
  ailes: [{ d: 'M47 54C40 36 24 22 6 18C8 28 14 34 20 38C12 38 8 40 6 44C14 48 22 48 28 48C22 52 20 56 20 60C30 62 40 60 47 54Z', t: 'rotate(-30 47 54)' },
    { d: 'M53 54C60 36 76 22 94 18C92 28 86 34 80 38C88 38 92 40 94 44C86 48 78 48 72 48C78 52 80 56 80 60C70 62 60 60 53 54Z', t: 'rotate(30 53 54)' }, P(ellipse(50, 60, 6, 12))],
  // ---- Les deux ailes : un oiseau différent à chaque niveau ----
  oisillon: [P(circle(50, 34, 15)), P(ellipse(50, 58, 21, 16)), P('M64 31L76 35L64 40Z'), S(3.5)('M46 20C45 14 49 10 54 10'),
    { d: 'M22 62L31 53L40 61L50 51L60 61L69 53L78 62', w: 6, fill: 'trou' },
    P('M22 62L31 53L40 61L50 51L60 61L69 53L78 62V68A28 22 0 0 1 22 68Z')],
  hirondelle: [P('M50 24C54 24 56 28 56 32C56 35 55 38 54 40C66 30 82 30 96 50C82 48 68 48 57 53C58 62 60 72 68 92C60 86 55 78 50 70C45 78 40 86 32 92C40 72 42 62 43 53C32 48 18 48 4 50C18 30 34 30 46 40C45 38 44 35 44 32C44 28 46 24 50 24Z')],
  colombe: [P('M14 72L22 64C24 54 36 46 52 46C58 46 62 47 66 48C68 40 74 36 80 38C84 39 86 42 86 45L94 48L86 50C84 58 78 64 70 68C62 74 48 76 36 74L22 80Z'), P('M42 50C40 34 50 18 70 10C68 22 66 34 60 48Z'), { d: 'M34 56C42 52 52 52 60 58', w: 3.5, fill: 'trou' }],
  faucon: [P('M50 22C53 22 55 25 55 28C55 30 54.6 32 54 34C66 36 80 38 94 44C80 48 68 50 56 52C57 60 58 68 59 80L50 78L41 80C42 68 43 60 44 52C32 50 20 48 6 44C20 38 34 36 46 34C45.4 32 45 30 45 28C45 25 47 22 50 22Z')],
  aigle: [P('M50 18C54 18 56 22 56 26C56 28 55.6 30 55 32C64 28 76 28 88 32L96 38L88 40L94 45L86 47L90 52L81 54C72 54 63 54 57 56C59 62 62 68 63 74L56 77L50 74L44 77L37 74C38 68 41 62 43 56C37 54 28 54 19 54L10 52L14 47L6 45L12 40L4 38L12 32C24 28 36 28 45 32C44.4 30 44 28 44 26C44 22 46 18 50 18Z')],
  nuages: [...[[30, 60, 15], [52, 52, 19], [74, 60, 14], [20, 72, 11], [38, 76, 12], [58, 77, 12], [78, 72, 11], [50, 68, 18]].map(([x, y, r]) => P(circle(x, y, r))),
    ...[[34, 18, 1.25], [60, 24, .85], [76, 13, .7]].map(([x, y, k]) => P(`M${f(x - 12 * k)} ${f(y + 2 * k)}C${f(x - 9 * k)} ${f(y - 5 * k)} ${f(x - 4 * k)} ${f(y - 5 * k)} ${f(x)} ${f(y)}C${f(x + 4 * k)} ${f(y - 5 * k)} ${f(x + 9 * k)} ${f(y - 5 * k)} ${f(x + 12 * k)} ${f(y + 2 * k)}C${f(x + 8 * k)} ${f(y - 1 * k)} ${f(x + 3 * k)} ${f(y + 1 * k)} ${f(x)} ${f(y + 4 * k)}C${f(x - 3 * k)} ${f(y + 1 * k)} ${f(x - 8 * k)} ${f(y - 1 * k)} ${f(x - 12 * k)} ${f(y + 2 * k)}Z`))],
  bulles: [P('M14 22H60A8 8 0 0 1 68 30V52A8 8 0 0 1 60 60H32L20 70V60H14A8 8 0 0 1 6 52V30A8 8 0 0 1 14 22Z'), S(6)('M70 40H86A8 8 0 0 1 94 48V66A8 8 0 0 1 86 74H84V84L74 74H50A8 8 0 0 1 42 66V64')],
  bouclier: [P('M50 12L84 24V48C84 68 70 82 50 90C30 82 16 68 16 48V24Z'), { ...etoile(50, 50, 18), fill: 'trou' }],
  ancre: [S(7)(circle(50, 20, 7)), S(7)(line(50, 27, 50, 86)), S(7)(line(34, 40, 66, 40)), S(7)('M18 58C18 76 34 86 50 86C66 86 82 76 82 58'), P('M10 62L18 50L26 62Z'), P('M74 62L82 50L90 62Z')],
  paquet: [{ d: rrect(20, 24, 40, 56, 6), w: 5, t: 'rotate(-16 40 52)' }, { d: rrect(34, 20, 40, 56, 6), w: 5, t: 'rotate(-2 54 48)' }, P(rrect(44, 22, 40, 58, 6)), { d: 'M54 44H74M54 56H70', w: 5, fill: 'trou' }],
  cible: [S(6)(circle(46, 54, 32)), S(6)(circle(46, 54, 19)), P(circle(46, 54, 7)), S(6)(line(46, 54, 82, 18)), P('M74 14L90 10L86 26L80 20Z')],
  vitrine: [P(circle(50, 60, 20)), P('M38 14H50L44 42H34Z'), P('M62 14H50L56 42H66Z'), { ...etoile(50, 60, 11), fill: 'trou' }, eclat(18, 42, 7), eclat(82, 42, 7)],
  // ---- Parcours ----
  boussole: [S(6)(circle(50, 50, 34)), P('M50 22L58 50L50 78L42 50Z'), { d: circle(50, 50, 4), fill: 'trou' }, P('M50 22L58 50H42Z')],
  t1: medine(0), t2: medine(1), t3: medine(2), t4: medine(3), s1: sarf(1), s2: sarf(2), aj: ajroumiya(),
  t1_v: avecLaurier(medine(0)), t2_v: avecLaurier(medine(1)), t3_v: avecLaurier(medine(2)), t4_v: avecLaurier(medine(3)),
  s1_v: avecLaurier(sarf(1)), s2_v: avecLaurier(sarf(2)), aj_v: avecLaurier(ajroumiya()),
  medine: [...T(medine(0, true), 6, 14, .88), etoile(50, 16, 11)],
  au_dela: [etoile(66, 32, 18), S(5)('M14 84C26 70 36 60 50 50'), S(4)('M20 66C28 58 34 54 40 50'), S(3.5)('M34 86C40 78 46 72 52 66')],
  lam: LAM.map(d => ({ d, t: 'translate(25 15) scale(.42)' })),
  // ---- Défis et examens ----
  saut: [P(rrect(10, 72, 40, 8, 3)), S(5)(line(20, 80, 20, 90)), S(6)('M44 66C52 34 70 24 84 30'), P('M80 20L92 32L76 38Z')],
  bouclier_check: [P('M50 12L84 24V48C84 68 70 82 50 90C30 82 16 68 16 48V24Z'), { ...coche(50, 46, 1.2, 8), fill: 'trou' }],
  premier_coup: [P('M44 18H58V82H44V34L34 40V27Z'), S(7)(line(26, 82, 74, 82))],
  etoile: [etoile(50, 52, 38)],
  rosette: [etoile(50, 40, 28, 20, 12), P('M36 56L28 90L40 82L46 92L50 64Z'), P('M64 56L72 90L60 82L54 92L50 64Z'), { d: circle(50, 40, 12), fill: 'trou' }],
  couronne: [P('M14 32L32 52L50 22L68 52L86 32L80 76H20Z'), P(rrect(20, 80, 60, 8, 3))],
  couronne_or: [P('M14 40L32 58L50 30L68 58L86 40L80 80H20Z'), P(rrect(20, 82, 60, 7, 3)), eclat(50, 14, 9), eclat(20, 20, 6), eclat(80, 20, 6), { d: circle(50, 66, 5), fill: 'trou' }],
  // ---- Premières fois ----
  pas: [{ d: ellipse(0, 0, 9, 15), t: 'translate(34 62) rotate(-12)' }, P(circle(26, 41, 3.5)), P(circle(33, 38, 3.5)), P(circle(40, 40, 3.5)), { d: ellipse(0, 0, 9, 15), t: 'translate(64 40) rotate(12)' }, P(circle(58, 19, 3.5)), P(circle(65, 16, 3.5)), P(circle(72, 18, 3.5))].map(e => ({ ...e })),
  refresh: [S(8)('M76 40A28 28 0 1 0 78 58'), P('M66 34L84 26L84 46Z')],
  casque: [S(8)('M18 62V50A32 32 0 0 1 82 50V62'), P(rrect(12, 54, 18, 30, 7)), P(rrect(70, 54, 18, 30, 7))],
  coeur: [coeur(50, 50, 1.15)],
  cloche: [P('M50 14C34 14 26 28 26 42V60L18 70H82L74 60V42C74 28 66 14 50 14Z'), P(circle(50, 78, 8))],
  // ---- Beaux moments ----
  releve: [S(7)(line(14, 34, 38, 66, 58, 52, 86, 24)), P('M72 20H90V38Z'), sol(14, 86, 86, 5)],
  repeter: [S(7)('M24 46V40A10 10 0 0 1 34 30H72'), P('M68 20L82 30L68 40Z'), S(7)('M76 54V60A10 10 0 0 1 66 70H28'), P('M32 60L18 70L32 80Z')],
  weekend: [...calendrier(), P(rrect(30, 50, 16, 18, 3)), P(rrect(54, 50, 16, 18, 3))],
  carte_check: [P(rrect(22, 14, 56, 72, 9)), { ...coche(50, 48, 1.3, 8), fill: 'trou' }],
  drapeau: [S(7)(line(28, 88, 28, 14)), P('M32 16C46 10 56 24 74 18V50C56 56 46 42 32 48Z')],
  eclair: [P('M58 8L22 56H46L38 92L78 40H54Z')],
  soleil: [P(circle(50, 50, 18)), ...[0, 45, 90, 135, 180, 225, 270, 315].map(a => S(6)(line(50 + 27 * Math.cos(a * Math.PI / 180), 50 + 27 * Math.sin(a * Math.PI / 180), 50 + 38 * Math.cos(a * Math.PI / 180), 50 + 38 * Math.sin(a * Math.PI / 180))))],
  haut_parleur: [P('M14 40H28L46 24V76L28 60H14Z'), S(6)('M58 38A16 16 0 0 1 58 62'), S(6)('M68 28A30 30 0 0 1 68 72'), eclat(84, 22, 8)],
  fusee: [P('M50 10C66 22 70 42 66 64H34C30 42 34 22 50 10Z'), { d: circle(50, 38, 7), fill: 'trou' }, P('M34 52L20 72L34 68Z'), P('M66 52L80 72L66 68Z'), P('M42 68H58L54 86L50 80L46 86Z')],
  oreille: [S(8)('M30 40A22 22 0 1 1 70 52C70 62 62 64 58 72C55 79 50 86 42 86C36 86 32 82 32 78'), S(6)('M42 44A9 9 0 1 1 58 50C56 56 50 56 50 62')],
  livre_etoile: [P('M14 32C26 26 40 26 48 34V86C40 78 26 78 14 84Z'), P('M86 32C74 26 60 26 52 34V86C60 78 74 78 86 84Z'), etoile(50, 16, 10)],
  // ---- Moments rares ----
  lever: [P('M22 66A28 28 0 0 1 78 66Z'), ...[-60, -30, 0, 30, 60].map(a => S(6)(line(50 + 34 * Math.sin(a * Math.PI / 180), 66 - 34 * Math.cos(a * Math.PI / 180), 50 + 44 * Math.sin(a * Math.PI / 180), 66 - 44 * Math.cos(a * Math.PI / 180)))), sol(10, 90, 76, 6), sol(26, 74, 88, 5)],
  chouette: [P('M50 22C66 22 74 34 74 52C74 70 64 82 50 82C36 82 26 70 26 52C26 34 34 22 50 22Z'), P('M29 34L25 12L42 25Z'), P('M71 34L75 12L58 25Z'),
    { d: 'M46 40L50 49L54 40Z', fill: 'trou' },
    { d: 'M30 56C32 68 38 76 46 80', w: 3, fill: 'trou' }, { d: 'M70 56C68 68 62 76 54 80', w: 3, fill: 'trou' },
    S(6)(line(12, 88, 88, 88)), S(5)(line(42, 82, 40, 88)), S(5)(line(58, 82, 60, 88)), etoile(12, 40, 6), etoile(88, 50, 5)],
  main: [P('M30 52V30A6 6 0 0 1 42 30V48V22A6 6 0 0 1 54 22V48V26A6 6 0 0 1 66 26V50V38A6 6 0 0 1 78 38V62C78 78 66 90 52 90C40 90 32 82 26 72L16 56A6 6 0 0 1 26 50Z'), S(4)('M84 18C88 22 90 28 88 34'), S(4)('M14 22C16 18 20 14 26 12')],
  enveloppe: [P(rrect(12, 26, 76, 52, 7)), { d: 'M16 32L50 56L84 32', w: 6, fill: 'trou' }],
  ampoule: [P('M50 12A26 26 0 0 1 66 58V66H34V58A26 26 0 0 1 50 12Z'), P(rrect(36, 70, 28, 7, 3)), P(rrect(40, 80, 20, 7, 3)), { d: 'M44 50L50 40L56 50', w: 4, fill: 'trou' }],
  montagne: [P('M8 86L38 36L52 56L62 44L92 86Z'), S(4)(line(62, 44, 62, 16)), P('M64 16L80 22L64 28Z'), { d: 'M30 50L38 44L44 50', w: 4, fill: 'trou' }],
  calendrier_etoile: [...calendrier(), etoile(50, 60, 15)],
  gateau: [P(rrect(18, 52, 64, 32, 6)), { d: vague(18, 82, 64, 5), w: 5, fill: 'trou' }, P(rrect(46, 30, 8, 22, 3)), P('M50 12C50 12 42 22 42 26A8 8 0 0 0 58 26C58 22 50 12 50 12Z')],
  // ---- Idées ----
  partage: [P(circle(70, 24, 11)), P(circle(30, 50, 11)), P(circle(70, 76, 11)), S(6)(line(30, 50, 70, 24)), S(6)(line(30, 50, 70, 76))],
  coeurs: [coeur(42, 54, .9), { ...coeur(70, 30, .5) }],
  presse_papier: [S(6)(rrect(20, 20, 60, 68, 8)), P(rrect(36, 12, 28, 16, 5)), coche(50, 54, 1.3, 8)],
  calendrier_coches: [...calendrier(), coche(36, 56, .55, 5), coche(64, 56, .55, 5), coche(36, 72, .55, 5), coche(64, 72, .55, 5)],
  demi_tour: [S(8)('M30 86V44A20 20 0 0 1 70 44V60'), P('M58 56L70 74L82 56Z'), eclat(22, 22, 8)],
  chaine: [{ d: rrect(10, 36, 40, 26, 13), w: 7, t: 'rotate(-30 30 49)' }, { d: rrect(50, 38, 40, 26, 13), w: 7, t: 'rotate(-30 70 51)' }, S(7)(line(40, 52, 60, 46))],
  saisons: [S(4)(line(50, 12, 50, 88)), S(4)(line(12, 50, 88, 50)), P(circle(30, 30, 9)), P('M70 18C82 20 84 34 78 42C70 40 64 30 70 18Z'), ...[0, 60, 120].map(a => S(4)(line(30 + 11 * Math.cos(a * Math.PI / 180), 70 + 11 * Math.sin(a * Math.PI / 180), 30 - 11 * Math.cos(a * Math.PI / 180), 70 - 11 * Math.sin(a * Math.PI / 180)))), P('M70 60C70 60 62 70 62 75A8 8 0 0 0 78 75C78 70 70 60 70 60Z')],
  // ---- Deuxième série d'idées ----
  ecriture_ar: [S(7)(line(80, 12, 50, 52)), P('M50 52L42 64L54 58Z'), S(5)('M12 80C20 70 28 70 32 78C36 86 44 86 50 76C54 70 60 70 64 76'), P(circle(70, 66, 3.5)), P(circle(24, 64, 3.5)), P(circle(31, 64, 3.5))],
  analyse: [S(5)(line(12, 22, 56, 22)), S(5)(line(12, 36, 44, 36)), S(5)(line(12, 50, 36, 50)), S(5)(line(12, 64, 30, 64)), S(7)(circle(60, 56, 18)), S(9)(line(73, 69, 88, 84))],
  etoile1: [etoile(50, 50, 24), eclat(78, 24, 6)],
  constellation: [S(3.5)(line(18, 70, 38, 44, 62, 52, 82, 24)), S(3.5)(line(62, 52, 70, 80)), ...[[18, 70], [38, 44], [62, 52], [82, 24], [70, 80]].map(([x, y]) => etoile(x, y, 8))],
  ciel_etoile: [...[[22, 26, 9], [56, 18, 6], [80, 40, 10], [36, 56, 12], [68, 74, 7], [20, 82, 6], [50, 86, 4]].map(([x, y, r]) => etoile(x, y, r))],
  voie_lactee: [...Array.from({ length: 15 }, (_, i) => { const t = i / 14, x = 10 + 80 * t, y = 80 - 62 * t + 10 * Math.sin(t * Math.PI), o = (i % 3 - 1) * 6; return P(circle(x + o * .6, y + o, [3, 2, 4][i % 3])); }), etoile(50, 46, 9), etoile(20, 26, 6), etoile(82, 76, 6)],
  galaxie: [S(6)('M50 50C50 42 58 40 62 46C68 54 60 66 48 66C34 66 28 52 34 40C42 26 64 24 76 36C88 50 84 72 68 82'), S(6)('M50 50C50 58 42 60 38 54C32 46 40 34 52 34C66 34 72 48 66 60C58 74 36 76 24 64C12 50 16 28 32 18'), P(circle(50, 50, 5))],
  univers: [P(circle(50, 50, 20)), { d: ellipse(0, 0, 40, 11), w: 5, t: 'translate(50 50) rotate(-20)' }, etoile(16, 18, 7), etoile(86, 84, 6), eclat(84, 16, 6), eclat(16, 84, 5)],
  bouclier_fleche: [P('M50 12L84 24V48C84 68 70 82 50 90C30 82 16 68 16 48V24Z'), { d: 'M50 70V36M36 48L50 34L64 48', w: 8, fill: 'trou' }],
  loupe: [S(8)(circle(42, 42, 24)), S(11)(line(60, 60, 84, 84)), { d: 'M30 36A14 14 0 0 1 40 28', w: 4, fill: 'trou' }],
  livre_fleche: [P('M14 36C26 30 40 30 48 38V86C40 78 26 78 14 84Z'), P('M86 36C74 30 60 30 52 38V86C60 78 74 78 86 84Z'), S(6)('M50 28V8'), P('M40 16L50 4L60 16Z')],
  bulle_arabe: [P('M18 18H82A10 10 0 0 1 92 28V62A10 10 0 0 1 82 72H44L28 86V72H18A10 10 0 0 1 8 62V28A10 10 0 0 1 18 18Z'), { d: 'M24 50C30 42 36 42 38 50C40 56 48 56 52 48C54 44 58 44 62 50H76', w: 5, fill: 'trou' }, { d: circle(46, 34, 3.5), fill: 'trou' }, { d: circle(66, 36, 3.5), fill: 'trou' }],
  bulles_arabe: [P('M18 18H82A10 10 0 0 1 92 28V62A10 10 0 0 1 82 72H44L28 86V72H18A10 10 0 0 1 8 62V28A10 10 0 0 1 18 18Z'), { d: 'M24 50C30 42 36 42 38 50C40 56 48 56 52 48C54 44 58 44 62 50H76', w: 5, fill: 'trou' }, { ...etoile(70, 32, 7), fill: 'trou' }],
  pansement: [{ d: rrect(8, 36, 84, 28, 14), t: 'rotate(-35 50 50)' }, { d: rrect(34, 38, 32, 24, 3), fill: 'trou', t: 'rotate(-35 50 50)' }, ...[[44, 46], [56, 46], [44, 54], [56, 54]].map(([x, y]) => ({ d: circle(x, y, 2.4), t: 'rotate(-35 50 50)' }))],
  sablier: [S(6)(line(24, 14, 76, 14)), S(6)(line(24, 86, 76, 86)), S(6)('M30 14C30 34 50 42 50 50C50 58 30 66 30 86M70 14C70 34 50 42 50 50C50 58 70 66 70 86'), P('M38 80C40 70 50 64 50 64C50 64 60 70 62 80Z'), P('M40 28H60C58 36 50 42 50 42C50 42 42 36 40 28Z')],
  sablier_etoile: [S(6)(line(18, 14, 62, 14)), S(6)(line(18, 86, 62, 86)), S(6)('M24 14C24 34 40 42 40 50C40 58 24 66 24 86M56 14C56 34 40 42 40 50C40 58 56 66 56 86'), P('M30 80C32 70 40 64 40 64C40 64 48 70 50 80Z'), etoile(78, 30, 14)],
  deux_drapeaux: [S(6)(line(22, 88, 22, 16)), P('M26 18C36 12 44 24 58 18V44C44 50 36 38 26 44Z'), S(6)(line(56, 88, 56, 40)), P('M60 42C68 38 74 46 86 42V62C74 66 68 58 60 62Z')],
  progres: [P(rrect(14, 64, 16, 22, 3)), P(rrect(38, 48, 16, 38, 3)), P(rrect(62, 30, 16, 56, 3)), S(6)(line(14, 46, 38, 30, 56, 22, 78, 10)), P('M72 8L86 6L82 20Z')],
  horloge: [S(7)(circle(50, 52, 34)), S(7)(line(50, 52, 50, 32)), S(7)(line(50, 52, 64, 60)), P(circle(50, 52, 4)), S(6)(line(22, 14, 12, 24)), S(6)(line(78, 14, 88, 24))],
  puzzle: [P('M16 30H38A8 8 0 1 1 54 30H76V48A8 8 0 1 1 76 64V82H54A8 8 0 1 0 38 82H16V64A8 8 0 1 0 16 48Z')],
  clavier: [P(rrect(8, 30, 84, 46, 8)), ...[0, 1, 2, 3, 4, 5].flatMap(i => [[16 + i * 12.4, 38], [16 + i * 12.4, 50]]).map(([x, y]) => ({ d: rrect(x, y, 9, 8, 2), fill: 'trou' })), { d: rrect(28, 62, 44, 7, 2), fill: 'trou' }, eclat(82, 16, 9)],
  douze_mois: [...Array.from({ length: 12 }, (_, i) => P(circle(50 + 34 * Math.cos((i * 30 - 90) * Math.PI / 180), 50 + 34 * Math.sin((i * 30 - 90) * Math.PI / 180), i === 0 ? 7 : 5))), etoile(50, 50, 14)],
  pieces: [...[[30, 66], [50, 66], [70, 66], [40, 44], [60, 44]].flatMap(([x, y]) => [P(circle(x, y, 10)), { d: circle(x, y, 6.5), w: 2.5, fill: 'trou' }]), etoile(50, 20, 10)],
  matn_coeur: [...T(ajroumiya(), -4, 10, .8), coeur(82, 72, .38)],
};

// Celles de « L'alphabet arabe » portent de vraies lettres : tools/icones_badges_alphabet.py.
Object.assign(ICONES, JSON.parse(fs.readFileSync(__dirname + '/icones_badges_alphabet.json', 'utf8')));
// Dessinées autour du centre de la pièce (un anneau) : les recentrer sur leurs bords les décalerait.
const DEJA_CENTREES = new Set(['demi_alphabet', 'alphabet', 'sabliers']);
module.exports = { ICONES, DEJA_CENTREES, iconeSvg: (...a) => iconeSvg(...a) };

// ---------- Rendu SVG (pièce gravée, style A) ----------
const NIV = {
  1: { nom: 'Bronze', clair: '#F3C08A', moyen: '#C47F43', sombre: '#7A4520', grave: '#5E3214', et: '#A86A35' },
  2: { nom: 'Argent', clair: '#F2F4F6', moyen: '#B7BFC8', sombre: '#717B87', grave: '#4D5661', et: '#828B95' },
  3: { nom: 'Or', clair: '#FFF1B8', moyen: '#E8B93A', sombre: '#A87A12', grave: '#7A570B', et: '#C9971C' },
  4: { nom: 'Platine', clair: '#FFFFFF', moyen: '#DCDDEA', sombre: '#8F93AD', grave: '#555A75', et: '#767C99' },
  5: { nom: 'Diamant', clair: '#FFFFFF', moyen: '#C4EEF8', sombre: '#5FA8C2', grave: '#2B6A82', et: '#4A98B5' },
  6: { nom: 'Émeraude', clair: '#A9F2C8', moyen: '#17A060', sombre: '#0B5E36', grave: '#064028', et: '#0B7A4B' },
};
let uid = 0;
// Décalage qui centre chaque icône dans sa boîte (calculé sur le dessin réel par tools/centrer_icones_badges.js).
const CENTRAGE_FICHIER = __dirname + '/icones_badges_centrage.json';
const CENTRAGE = fs.existsSync(CENTRAGE_FICHIER) ? JSON.parse(fs.readFileSync(CENTRAGE_FICHIER, 'utf8')) : {};
function iconeSvg(nom, couleur, fondTrou, brut = false) {
  const [dx, dy] = brut ? [0, 0] : (CENTRAGE[nom] || [0, 0]);
  return `<g transform="translate(${dx} ${dy})">` + (ICONES[nom] || []).map(e => {
    const t = e.t ? ` transform="${e.t}"` : '';
    const c = e.fill === 'trou' ? fondTrou : couleur;
    if (e.w) return `<path d="${e.d}" fill="none" stroke="${c}" stroke-width="${e.w}" stroke-linecap="round" stroke-linejoin="round"${t}/>`;
    return `<path d="${e.d}" fill="${c}"${e.rule ? ` fill-rule="${e.rule}"` : ''}${t}/>`;
  }).join('') + '</g>';
}
function piece(nom, n) {
  const id = 'b' + (++uid);
  const grav = (dx, dy, c, op, trou) => `<g transform="translate(${29 + dx} ${29 + dy}) scale(.42)" opacity="${op}">${iconeSvg(nom, c, trou)}</g>`;
  return `<svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg"><defs>
<linearGradient id="${id}m" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${n.clair}"/><stop offset=".45" stop-color="${n.moyen}"/><stop offset="1" stop-color="${n.sombre}"/></linearGradient>
<linearGradient id="${id}r" x1="1" y1="1" x2="0" y2="0"><stop offset="0" stop-color="${n.clair}"/><stop offset=".5" stop-color="${n.moyen}"/><stop offset="1" stop-color="${n.sombre}"/></linearGradient>
<linearGradient id="${id}s" x1="0" y1="0" x2="1" y2="1"><stop offset=".25" stop-color="#fff" stop-opacity="0"/><stop offset=".36" stop-color="#fff" stop-opacity=".5"/><stop offset=".44" stop-color="#fff" stop-opacity="0"/><stop offset=".52" stop-color="#fff" stop-opacity=".22"/><stop offset=".57" stop-color="#fff" stop-opacity="0"/></linearGradient>
<filter id="${id}o" x="-20%" y="-20%" width="140%" height="140%"><feDropShadow dx="0" dy="1.8" stdDeviation="1.6" flood-opacity=".28"/></filter>
<clipPath id="${id}c"><circle cx="50" cy="50" r="46"/></clipPath></defs>
<g filter="url(#${id}o)"><circle cx="50" cy="50" r="46" fill="url(#${id}r)"/><circle cx="50" cy="50" r="42" fill="url(#${id}m)"/><circle cx="50" cy="50" r="36" fill="url(#${id}r)"/><circle cx="50" cy="50" r="34" fill="url(#${id}m)"/></g>
${grav(.9, .9, n.clair, .85, n.clair)}${grav(-.7, -.7, '#000', .3, '#000')}${grav(0, 0, n.grave, 1, n.moyen)}
<rect width="100" height="100" fill="url(#${id}s)" clip-path="url(#${id}c)"/></svg>`;
}

if (require.main === module && process.argv[2] === '--planche') {
  const cat = JSON.parse(fs.readFileSync(process.argv[3], 'utf8'));
  const esc = s => s.replace(/&/g, '&amp;').replace(/</g, '&lt;');
  let h = `<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><title>Loura — icônes des badges</title><style>
body{margin:0;font-family:"Baloo 2",system-ui,sans-serif;background:#F7F5EF;color:#1F2A24}header{background:#0B7A4B;color:#fff;padding:18px 20px}header h1{margin:0;font-size:22px}header p{margin:4px 0 0;opacity:.9}
main{max-width:1100px;margin:0 auto;padding:4px 14px 30px}h2{color:#0B7A4B;margin:22px 0 2px}h3{font-size:15px;margin:12px 0 4px;color:#4B544F}
.g{display:grid;grid-template-columns:repeat(auto-fill,minmax(118px,1fr));gap:10px}.c{background:#fff;border-radius:14px;padding:8px 6px;text-align:center}
.c svg{width:92px;height:92px;display:block;margin:0 auto}.c b{display:block;font-size:13.5px;line-height:1.2}.c small{font-size:11.5px;font-weight:700}.c i{display:block;font-size:11px;color:#0B7A4B;font-style:normal}
.idee{border:2px dashed #E5BE5C}</style></head><body><header><h1>Les icônes de tous les badges</h1><p>${cat.length} badges · ${new Set(cat.map(b => b.icone)).size} icônes. Dans une famille, l'icône évolue quand ça a du sens.</p></header><main>`;
  let catPrec = null, famPrec = undefined, ouvert = false;
  for (const b of cat) {
    if (!b.icone) continue;
    if (b.categorie !== catPrec) { if (catPrec !== null) h += '</div>'; h += `<h2>${esc(b.categorie)}</h2>`; catPrec = b.categorie; famPrec = undefined; ouvert = false; }
    if (b.famille !== famPrec || !ouvert) { if (ouvert && b.famille !== famPrec) h += '</div>'; h += `<h3>${esc(b.famille || 'Badges uniques')}</h3><div class="g">`; famPrec = b.famille; ouvert = true; }
    const n = NIV[b.niveau];
    h += `<div class="c${b.idee ? ' idee' : ''}">${piece(b.icone, n)}<b>${esc(b.nom)}</b><small style="color:${n.et}">${n.nom}</small>${b.secret ? '<i>secret</i>' : ''}</div>`;
  }
  h += '</div></main></body></html>';
  fs.writeFileSync(process.argv[4], h);
  const manquent = [...new Set(cat.map(b => b.icone))].filter(k => !ICONES[k]);
  console.log('icônes manquantes :', manquent);
}

// ---------- Export pour l'app : app/src/main/assets/badges/icones.json ----------
// Chaque élément : tracé SVG `d`, matrice [a, b, c, d, e, f] (transformations et centrage déjà appliqués, boîte
// de 100), `w` épaisseur du trait (0 : forme pleine), `trou` (dessiné couleur du métal), `pair` (règle pair-impair).
function matrice(t) {
  const mul = (m, n) => [m[0] * n[0] + m[2] * n[1], m[1] * n[0] + m[3] * n[1], m[0] * n[2] + m[2] * n[3], m[1] * n[2] + m[3] * n[3],
    m[0] * n[4] + m[2] * n[5] + m[4], m[1] * n[4] + m[3] * n[5] + m[5]];
  let m = [1, 0, 0, 1, 0, 0];
  for (const [, op, args] of (t || '').matchAll(/(translate|scale|rotate)\(([^)]*)\)/g)) {
    const v = args.trim().split(/[\s,]+/).filter(Boolean).map(Number);
    if (op === 'translate') m = mul(m, [1, 0, 0, 1, v[0], v[1] || 0]);
    else if (op === 'scale') m = mul(m, [v[0], 0, 0, v.length > 1 ? v[1] : v[0], 0, 0]);
    else {
      const a = v[0] * Math.PI / 180, cx = v[1] || 0, cy = v[2] || 0, c = Math.cos(a), s = Math.sin(a);
      m = mul(m, [1, 0, 0, 1, cx, cy]); m = mul(m, [c, s, -s, c, 0, 0]); m = mul(m, [1, 0, 0, 1, -cx, -cy]);
    }
  }
  return m;
}
if (require.main === module && process.argv[2] === '--app') {
  const cat = JSON.parse(fs.readFileSync(__dirname + '/../app/src/main/assets/badges/catalogue.json', 'utf8')).badges;
  const noms = [...new Set(cat.map(b => b.icone))];
  const manquent = noms.filter(n => !ICONES[n]);
  if (manquent.length) throw new Error('icônes manquantes : ' + manquent);
  const sortie = {};
  for (const nom of noms) {
    const [dx, dy] = CENTRAGE[nom] || [0, 0];
    sortie[nom] = ICONES[nom].map(e => {
      const m = matrice(`translate(${dx} ${dy}) ${e.t || ''}`).map(v => Math.round(v * 10000) / 10000);
      const o = { d: e.d, m };
      if (e.w) o.w = e.w;
      if (e.fill === 'trou') o.trou = true;
      if (e.rule === 'evenodd') o.pair = true;
      return o;
    });
  }
  fs.writeFileSync(__dirname + '/../app/src/main/assets/badges/icones.json', JSON.stringify(sortie) + '\n');
  console.log(noms.length + ' icônes écrites');
}
