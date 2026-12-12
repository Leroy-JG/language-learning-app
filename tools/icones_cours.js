// Icônes des cours (menu des cours, pastille du cours choisi, écran Grammaire de Réviser) :
// pastille ronde émeraude, traits blancs arrondis, une touche d'or (boîte de 200).
//  - Tomes de Médine : quatre livres, celui du tome doré et penché (un fichier par tome) ;
//  - Morphologie (sarf) : une pousse et ses trois racines dorées (la racine de trois lettres),
//    une feuille pour Morphologie 1, deux pour Morphologie 2 ;
//  - Al-Ajroumiya : le matn, un rouleau de manuscrit scellé d'or.
// Usage : node tools/icones_cours.js  -> écrit app/src/main/res/drawable/course_*.xml
//         node tools/icones_cours.js --svg DOSSIER  -> écrit aussi un aperçu SVG de chaque icône
const fs = require('fs');
const path = require('path');
const W = '#FFFFFFFF', G = '#FFE5BE5C';
const f = n => (Math.round(n * 10) / 10).toString();

// Éléments : {d, fill} ou {d, stroke, width} ; rotation optionnelle {rot, px, py}
const rrect = (x, y, w, h, r) =>
  `M${f(x + r)} ${f(y)}H${f(x + w - r)}A${r} ${r} 0 0 1 ${f(x + w)} ${f(y + r)}V${f(y + h - r)}` +
  `A${r} ${r} 0 0 1 ${f(x + w - r)} ${f(y + h)}H${f(x + r)}A${r} ${r} 0 0 1 ${f(x)} ${f(y + h - r)}` +
  `V${f(y + r)}A${r} ${r} 0 0 1 ${f(x + r)} ${f(y)}Z`;
const circle = (cx, cy, r) => `M${f(cx - r)} ${f(cy)}A${r} ${r} 0 1 0 ${f(cx + r)} ${f(cy)}A${r} ${r} 0 1 0 ${f(cx - r)} ${f(cy)}Z`;

function medine(n) {
  const H = [78, 88, 74, 84], BW = 20, GAP = 6, BASE = 144, lean = 13;
  let x = 0; const items = [];
  H.forEach((h, i) => {
    const sel = i === n;
    items.push({ x, h, sel });
    x += BW + GAP + (sel ? h * Math.sin(lean * Math.PI / 180) - 2 : 0);
  });
  const total = x - GAP, off = 100 - total / 2;
  const els = items.map(b => {
    const X = off + b.x;
    const el = { d: rrect(X, BASE - b.h, BW, b.h, 6), fill: b.sel ? G : W };
    if (b.sel) Object.assign(el, { rot: lean, px: X + BW, py: BASE });
    return el;
  });
  els.push({ d: `M${f(off - 8)} 150H${f(off + total + 8)}`, stroke: W, width: 9 });
  return els;
}

function sarf(leaves) {
  const els = [{ d: leaves === 1 ? 'M100 124V84' : 'M100 124V76', stroke: W, width: 13 }];
  els.push({ d: 'M100 96C90 78 72 72 58 76C62 92 80 102 100 96Z', fill: W });
  if (leaves === 2) els.push({ d: 'M100 84C108 68 124 62 140 66C136 82 120 90 100 84Z', fill: W });
  for (const d of ['M100 124C100 136 88 142 78 152', 'M100 124V156', 'M100 124C100 136 112 142 122 152'])
    els.push({ d, stroke: G, width: 10 });
  return els;
}

function ajroumiya() {
  return [
    { d: rrect(60, 58, 80, 86, 12), stroke: W, width: 12 },
    { d: 'M48 56H152', stroke: W, width: 14 },
    { d: 'M48 146H152', stroke: W, width: 14 },
    { d: 'M78 84H122', stroke: W, width: 8 },
    { d: 'M78 102H122', stroke: W, width: 8 },
    { d: 'M78 120H100', stroke: W, width: 8 },
    { d: circle(120, 122, 10), fill: G },
  ];
}

const icons = {
  course_medine_1: ['Tome de Médine 1', medine(0)],
  course_medine_2: ['Tome de Médine 2', medine(1)],
  course_medine_3: ['Tome de Médine 3', medine(2)],
  course_medine_4: ['Tome de Médine 4', medine(3)],
  course_sarf_1: ['Morphologie 1', sarf(1)],
  course_sarf_2: ['Morphologie 2', sarf(2)],
  course_ajroumiya: ['Al-Ajroumiya', ajroumiya()],
};

function xmlPath(e, indent) {
  const attrs = e.stroke
    ? [`android:pathData="${e.d}"`, 'android:fillColor="#00000000"', `android:strokeColor="${e.stroke}"`,
       `android:strokeWidth="${e.width}"`, 'android:strokeLineCap="round"', 'android:strokeLineJoin="round"']
    : [`android:pathData="${e.d}"`, `android:fillColor="${e.fill}"`];
  const p = `${indent}<path\n${attrs.map(a => indent + '    ' + a).join('\n')} />`;
  if (e.rot === undefined) return p;
  return `${indent}<group\n${indent}    android:rotation="${e.rot}"\n${indent}    android:pivotX="${f(e.px)}"\n` +
    `${indent}    android:pivotY="${f(e.py)}">\n${p.replace(/^/gm, '    ')}\n${indent}</group>`;
}

function xml(name, label, els) {
  return `<?xml version="1.0" encoding="utf-8"?>
<!-- Icône du cours « ${label} » : généré par tools/icones_cours.js, ne pas modifier à la main. -->
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:aapt="http://schemas.android.com/aapt"
    android:width="48dp"
    android:height="48dp"
    android:viewportWidth="200"
    android:viewportHeight="200">
    <path android:pathData="${circle(100, 100, 100)}">
        <aapt:attr name="android:fillColor">
            <gradient
                android:type="linear"
                android:startX="0"
                android:startY="0"
                android:endX="200"
                android:endY="200"
                android:startColor="#FF0B7A4B"
                android:endColor="#FF064A2E" />
        </aapt:attr>
    </path>
${els.map(e => xmlPath(e, '    ')).join('\n')}
</vector>
`;
}

function svg(els) {
  const c = s => '#' + s.slice(3);
  return `<svg xmlns="http://www.w3.org/2000/svg" width="200" height="200" viewBox="0 0 200 200">` +
    `<defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="#0B7A4B"/><stop offset="1" stop-color="#064A2E"/></linearGradient></defs>` +
    `<circle cx="100" cy="100" r="100" fill="url(#g)"/>` +
    els.map(e => {
      const p = e.stroke
        ? `<path d="${e.d}" fill="none" stroke="${c(e.stroke)}" stroke-width="${e.width}" stroke-linecap="round" stroke-linejoin="round"/>`
        : `<path d="${e.d}" fill="${c(e.fill)}"/>`;
      return e.rot === undefined ? p : `<g transform="rotate(${e.rot} ${f(e.px)} ${f(e.py)})">${p}</g>`;
    }).join('') + '</svg>';
}

const res = path.join(__dirname, '..', 'app', 'src', 'main', 'res', 'drawable');
const svgDir = process.argv[2] === '--svg' ? process.argv[3] : null;
for (const [name, [label, els]] of Object.entries(icons)) {
  fs.writeFileSync(path.join(res, name + '.xml'), xml(name, label, els));
  if (svgDir) fs.writeFileSync(path.join(svgDir, name + '.svg'), svg(els));
}
console.log(Object.keys(icons).join(' '));
