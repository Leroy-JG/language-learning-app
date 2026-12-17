#!/usr/bin/env node
/*
 * Illustrations des dialogues (tomes 1 et 2) : une bannière large et basse qui montre la scène, dessinée en formes
 * simples et arrondies, aux couleurs de Loura. Règle de l'utilisateur (16 décembre) : aucun visage (les têtes sont
 * pleines, sans traits). Pas de prophète ni d'idole dessinés (histoire d'Ibrāhīm : des paysages seulement).
 *
 * Chaque scène est décrite dans tools/scenes_dialogues.json : { "<id de l'écran dialogue>": { "decor": "classe",
 * "gens": ["prof", "h", "h"], "objets": [...] } }. Ce script écrit les SVG, puis les rend en PNG (Chromium de
 * Playwright) ; tools/scenes_dialogues.py les convertit en WebP dans app/src/main/assets/scenes/.
 *
 *   node tools/scenes_dialogues.js [sortie_png] [id…]
 */
const fs = require('fs');
const path = require('path');

const W = 1200, H = 460;
// Couleurs : celles d'une vraie scène (demande de l'utilisateur, 17 décembre) ; l'identité de Loura passe par les
// formes arrondies et simples, pas par sa palette.
const R = {
  leaf: '#5E9B4C', leafDark: '#3F7A3A', brass: '#C9A043', brassDark: '#9C7A2B', maroon: '#8E2F37', navy: '#283B5B',
  rugRed: '#A0362F', beige: '#D8C3A0', sofa: '#9A6B4E', sofaLight: '#B98A68', awningRed: '#C9473D',
  awningBlue: '#3D72A8', orange: '#F08A24', apple: '#C93A30', banana: '#EDCB45', grape: '#6E3E78', lime: '#7FB24E',
  dome: '#E9E2D2', domeGreen: '#3E8E5E', crescentRed: '#D2382B', busYellow: '#F2C230', busYellowDark: '#C99A16',
  bookBrown: '#7A4E2D', bookGreen: '#2F6B4A', bookBlue: '#2E5C8A', bookRed: '#9E3434', grass: '#9CC97A',
  abaya: '#2A2A2E', thobe: '#F7F7F4', sheet: '#E8EEF4', tile: '#D9D4CB',
};
const C = {
  wall: '#F4ECDF', wall2: '#EFE3D0', floor: '#E4D2B4', floor2: '#D9C29E', green: '#0B7A4B', greenSoft: '#CDEBDB',
  greenMid: '#5FB98C', gold: '#E5BE5C', goldDeep: '#C9982F', sand: '#F6E7C1', sky: '#D7ECF3', skyDeep: '#A9D3E5',
  wood: '#C99A6B', woodDeep: '#9A6E47', terra: '#E3A07A', terraDeep: '#C77B55', white: '#FFFFFF', cream: '#FBF6EC',
  ink: '#2E3A33', board: '#2F6B52', boardFrame: '#B98A5C', blue: '#7FB2DE', blueDeep: '#4F87B8', grey: '#C9C4B8',
  night: '#24384F', nightDeep: '#16263A', star: '#FCE7A6', plum: '#B49BDB', teal: '#3FC7B2', rose: '#E9A6A0',
};
const SKIN = ['#E8B994', '#C98E62', '#A86F45', '#F1CBA5', '#8C5A36'];

// ---------------------------------------------------------------- formes
const rect = (x, y, w, h, fill, r = 0, extra = '') => `<rect x="${x}" y="${y}" width="${w}" height="${h}" rx="${r}" fill="${fill}" ${extra}/>`;
const circle = (cx, cy, r, fill, extra = '') => `<circle cx="${cx}" cy="${cy}" r="${r}" fill="${fill}" ${extra}/>`;
const ellipse = (cx, cy, rx, ry, fill, extra = '') => `<ellipse cx="${cx}" cy="${cy}" rx="${rx}" ry="${ry}" fill="${fill}" ${extra}/>`;
const pathd = (d, fill, extra = '') => `<path d="${d}" fill="${fill}" ${extra}/>`;
const g = (inner, tr = '') => `<g ${tr ? `transform="${tr}"` : ''}>${inner}</g>`;

/** Fenêtre en arc (style de Médine). */
function archWindow(x, y, w, h, glass = C.sky, frame = C.white) {
  const r = w / 2;
  const d = `M${x},${y + h} L${x},${y + r} A${r},${r} 0 0 1 ${x + w},${y + r} L${x + w},${y + h} Z`;
  const inner = 9;
  const ri = r - inner;
  const di = `M${x + inner},${y + h - inner} L${x + inner},${y + r} A${ri},${ri} 0 0 1 ${x + w - inner},${y + r} L${x + w - inner},${y + h - inner} Z`;
  return pathd(d, frame) + pathd(di, glass) + rect(x + w / 2 - 3, y + r - ri + inner, 6, h - r + ri - inner * 2, frame);
}

function palm(x, y, s = 1) {
  const leaves = [-70, -35, 0, 35, 70, 110, -110].map(a =>
    `<path d="M0,0 C${30 * s},${-20 * s} ${70 * s},${-10 * s} ${95 * s},${18 * s} C${60 * s},${4 * s} ${30 * s},${4 * s} 0,0 Z" fill="${R.leaf}" transform="rotate(${a})"/>`).join('');
  return g(pathd(`M${-7 * s},0 C${-4 * s},${60 * s} ${-10 * s},${120 * s} ${-14 * s},${170 * s} L${10 * s},${170 * s} C${8 * s},${120 * s} ${8 * s},${60 * s} ${7 * s},0 Z`, C.woodDeep)
    + g(leaves, `translate(0,0)`), `translate(${x},${y})`);
}

function plant(x, y) {
  return rect(x - 22, y - 40, 44, 40, C.terra, 10) +
    ellipse(x, y - 70, 30, 40, R.leaf) + ellipse(x - 22, y - 58, 18, 26, R.leafDark) + ellipse(x + 22, y - 60, 18, 26, R.leafDark);
}

function cloud(x, y, s = 1, fill = C.white) {
  return g(ellipse(0, 0, 46, 20, fill) + ellipse(-30, 6, 30, 16, fill) + ellipse(34, 6, 30, 15, fill), `translate(${x},${y}) scale(${s})`);
}

function sun(x, y, r = 34) {
  return circle(x, y, r + 14, '#F7C948', 'opacity="0.25"') + circle(x, y, r, '#F7C948');
}

function crescent(x, y, r = 30, fill = C.star) {
  return `<mask id="m${x}${y}"><rect x="${x - r - 2}" y="${y - r - 2}" width="${2 * r + 4}" height="${2 * r + 4}" fill="white"/><circle cx="${x + r * 0.45}" cy="${y - r * 0.25}" r="${r * 0.85}" fill="black"/></mask>` +
    circle(x, y, r, fill, `mask="url(#m${x}${y})"`);
}

function star(x, y, r = 8, fill = C.star) {
  const pts = [];
  for (let i = 0; i < 10; i++) {
    const a = Math.PI / 5 * i - Math.PI / 2;
    const rr = i % 2 ? r * 0.45 : r;
    pts.push(`${x + rr * Math.cos(a)},${y + rr * Math.sin(a)}`);
  }
  return `<polygon points="${pts.join(' ')}" fill="${fill}" stroke="${fill}" stroke-width="2" stroke-linejoin="round"/>`;
}

function mosque(x, y, s = 1, body = C.cream, dome = R.domeGreen) {
  return g(
    rect(-110, -90, 220, 90, body, 10) +
    pathd('M-60,-90 C-60,-160 60,-160 60,-90 Z', dome) + circle(0, -168, 6, R.brass) + rect(-2, -166, 4, 14, R.brass) +
    rect(130, -230, 34, 230, body, 10) + pathd('M126,-230 L168,-230 L147,-268 Z', dome) + rect(124, -180, 46, 10, R.beige, 5) +
    archWindow(-80, -70, 40, 60, C.skyDeep, C.white) + archWindow(-20, -70, 40, 60, C.skyDeep, C.white) + archWindow(40, -70, 40, 60, C.skyDeep, C.white),
    `translate(${x},${y}) scale(${s})`);
}

function house(x, y, w, h, color, opts = {}) {
  let s = rect(x, y - h, w, h, color, 12);
  const winW = 34, winH = 50;
  const n = Math.max(1, Math.floor((w - 30) / 70));
  for (let i = 0; i < n; i++) {
    const wx = x + 22 + i * ((w - 44 - winW) / Math.max(1, n - 1));
    s += archWindow(n === 1 ? x + w / 2 - winW / 2 : wx, y - h + 26, winW, winH, opts.glass || C.sky, C.white);
  }
  if (opts.door) s += pathd(`M${x + w / 2 - 22},${y} L${x + w / 2 - 22},${y - 48} A22,22 0 0 1 ${x + w / 2 + 22},${y - 48} L${x + w / 2 + 22},${y} Z`, C.woodDeep);
  return s;
}

function desk(x, y, w = 150) {
  return rect(x, y - 60, w, 16, C.wood, 8) + rect(x + 10, y - 46, 12, 46, C.woodDeep, 5) + rect(x + w - 22, y - 46, 12, 46, C.woodDeep, 5);
}
function chair(x, y, color = C.woodDeep) {
  return rect(x, y - 95, 12, 95, color, 6) + rect(x, y - 45, 52, 12, color, 6) + rect(x + 40, y - 45, 12, 45, color, 6);
}
function book(x, y, color = R.bookGreen, w = 46, h = 12) {
  return rect(x, y - h, w, h, color, 3) + rect(x + 4, y - h + 3, w - 8, 3, C.white, 1.5);
}
function bookshelf(x, y, w = 220, h = 230) {
  let s = rect(x, y - h, w, h, C.woodDeep, 14) + rect(x + 10, y - h + 10, w - 20, h - 20, C.wood, 8);
  const rows = 3;
  const colors = [R.bookBrown, R.bookGreen, R.bookBlue, R.bookRed, R.navy, R.beige, R.maroon];
  for (let r = 0; r < rows; r++) {
    const by = y - h + 18 + (r + 1) * ((h - 30) / rows);
    s += rect(x + 10, by - 6, w - 20, 8, C.woodDeep, 3);
    let bx = x + 18;
    let k = r * 3;
    while (bx < x + w - 36) {
      const bw = 14 + ((k * 7) % 9);
      const bh = 44 + ((k * 13) % 18);
      s += rect(bx, by - 6 - bh, bw, bh, colors[k % colors.length], 3);
      bx += bw + 4;
      k++;
    }
  }
  return s;
}
function blackboard(x, y, w = 360, h = 170) {
  let s = rect(x - 10, y - 10, w + 20, h + 20, C.boardFrame, 16) + rect(x, y, w, h, C.board, 10);
  // Lignes d'écriture (sans vrai texte).
  [[40, 40, 220], [40, 72, 270], [40, 104, 180], [40, 136, 240]].forEach(([lx, ly, lw]) => {
    s += rect(x + w - lx - lw, y + ly, lw, 7, '#FFFFFF', 3.5, 'opacity="0.55"');
  });
  return s + rect(x + 30, y + h + 2, 60, 8, C.white, 4);
}
function clock(x, y, r = 26) {
  return circle(x, y, r, C.white) + circle(x, y, r, 'none', `stroke="${C.ink}" stroke-width="4"`) +
    rect(x - 2, y - r + 8, 4, r - 8, C.ink, 2) + rect(x - 2, y - 2, r - 10, 4, C.ink, 2);
}
function rug(x, y, w, h, c1 = R.rugRed, c2 = R.beige) {
  return rect(x, y, w, h, c1, 16) + rect(x + 14, y + 10, w - 28, h - 20, 'none', 10, `stroke="${c2}" stroke-width="6"`) +
    ellipse(x + w / 2, y + h / 2, w / 7, h / 4, c2, 'opacity="0.8"');
}
function lowTable(x, y, w = 220) {
  return ellipse(x + w / 2, y - 34, w / 2, 18, C.woodDeep) + ellipse(x + w / 2, y - 40, w / 2, 18, C.wood) + rect(x + 20, y - 36, 14, 36, C.woodDeep, 6) + rect(x + w - 34, y - 36, 14, 36, C.woodDeep, 6);
}
function teaSet(x, y) {
  return pathd(`M${x},${y} q2,-22 14,-22 h20 q12,0 14,22 z`, R.brass) + rect(x + 46, y - 18, 16, 6, R.brass, 3) + circle(x + 24, y - 26, 5, R.brassDark) +
    rect(x + 72, y - 16, 12, 16, C.white, 3, 'opacity="0.9"') + rect(x + 92, y - 16, 12, 16, C.white, 3, 'opacity="0.9"');
}
function dish(x, y, w = 90) {
  return ellipse(x, y, w / 2, 12, C.white) + ellipse(x, y - 8, w / 2 - 14, 14, '#E8C27A') + ellipse(x - 10, y - 14, 8, 5, '#B5532E') + ellipse(x + 12, y - 12, 7, 5, R.leaf);
}
function stall(x, y, w = 260, stripes = [R.awningRed, C.white]) {
  let s = rect(x + 10, y - 180, 12, 180, C.woodDeep, 6) + rect(x + w - 22, y - 180, 12, 180, C.woodDeep, 6);
  const n = 6;
  for (let i = 0; i < n; i++) {
    s += pathd(`M${x + i * w / n},${y - 190} h${w / n} v34 q${-w / n / 2},22 ${-w / n},0 z`, stripes[i % 2]);
  }
  s += rect(x, y - 80, w, 80, C.wood, 10) + rect(x, y - 86, w, 12, C.woodDeep, 6);
  const fruit = [R.orange, R.apple, R.banana, R.lime, R.grape];
  for (let i = 0; i < 9; i++) s += circle(x + 30 + i * (w - 60) / 8, y - 96 - (i % 2) * 10, 13, fruit[i % fruit.length]);
  return s;
}
function bus(x, y, w = 420, color = R.busYellow) {
  let s = rect(x, y - 150, w, 130, color, 28) + rect(x, y - 52, w, 18, R.busYellowDark, 6);
  for (let i = 0; i < 5; i++) s += rect(x + 24 + i * 76, y - 132, 60, 48, C.sky, 10);
  s += rect(x + w - 70, y - 132, 50, 96, C.skyDeep, 10);
  return s + circle(x + 80, y - 18, 26, C.ink) + circle(x + 80, y - 18, 11, C.grey) + circle(x + w - 90, y - 18, 26, C.ink) + circle(x + w - 90, y - 18, 11, C.grey);
}
function car(x, y, color = C.blue, s = 1) {
  return g(pathd('M0,-30 q0,-26 26,-26 h40 q20,-34 52,-34 h46 q30,0 46,34 h22 q24,0 24,26 v14 h-210 z', color) +
    pathd('M74,-58 q16,-26 42,-26 h24 v26 z', C.sky) + pathd('M150,-84 h12 q22,0 34,26 h-46 z', C.sky) +
    circle(52, -14, 20, C.ink) + circle(52, -14, 8, C.grey) + circle(170, -14, 20, C.ink) + circle(170, -14, 8, C.grey), `translate(${x},${y}) scale(${s})`);
}
function bicycle(x, y, color = R.awningBlue) {
  return circle(x, y - 34, 32, 'none', `stroke="${C.ink}" stroke-width="7"`) + circle(x + 110, y - 34, 32, 'none', `stroke="${C.ink}" stroke-width="7"`) +
    pathd(`M${x},${y - 34} L${x + 40},${y - 90} L${x + 80},${y - 90} L${x + 110},${y - 34} L${x + 50},${y - 34} Z`, 'none', `stroke="${color}" stroke-width="9" stroke-linejoin="round"`) +
    rect(x + 30, y - 104, 30, 9, C.ink, 4) + rect(x + 74, y - 108, 26, 8, C.ink, 4);
}
function bed(x, y, w = 260, color = C.blue) {
  return rect(x, y - 70, w, 50, color, 16) + rect(x, y - 130, 26, 130, C.woodDeep, 10) + rect(x + 34, y - 90, 70, 30, C.white, 14) + rect(x + w - 16, y - 90, 16, 90, C.woodDeep, 8);
}
function frameOnWall(x, y, w = 120, h = 90, inner = C.sky) {
  return rect(x, y, w, h, C.woodDeep, 10) + rect(x + 10, y + 10, w - 20, h - 20, inner, 6) +
    pathd(`M${x + 14},${y + h - 14} l${(w - 28) * 0.35},-${(h - 28) * 0.55} l${(w - 28) * 0.25},${(h - 28) * 0.3} l${(w - 28) * 0.2},-${(h - 28) * 0.25} l${(w - 28) * 0.2},${(h - 28) * 0.5} z`, C.greenMid);
}
function watch(x, y) {
  return rect(x - 12, y - 44, 24, 88, C.ink, 10) + circle(x, y, 26, '#B8BDC4') + circle(x, y, 19, C.white) + rect(x - 2, y - 14, 4, 14, C.ink, 2) + rect(x - 2, y - 2, 12, 4, C.ink, 2);
}
function cross(x, y, s = 34, color = R.crescentRed) {
  return rect(x - s / 2, y - s / 6, s, s / 3, color, 4) + rect(x - s / 6, y - s / 2, s / 3, s, color, 4);
}
function suitcase(x, y, color = C.terra) {
  return rect(x, y - 70, 90, 70, color, 12) + rect(x + 30, y - 86, 30, 20, 'none', 8, `stroke="${C.woodDeep}" stroke-width="7"`) + rect(x + 10, y - 44, 70, 6, C.terraDeep, 3);
}
function plane(x, y, s = 1, color = C.white) {
  return g(pathd('M0,0 q0,-14 18,-14 h150 q30,0 46,14 q-16,14 -46,14 h-150 q-18,0 -18,-14 z', color) +
    pathd('M70,-12 l40,-52 h22 l-24,52 z', color) + pathd('M70,12 l40,52 h22 l-24,-52 z', color) + pathd('M6,-12 l12,-30 h14 l-6,30 z', color), `translate(${x},${y}) scale(${s})`);
}
function globe(x, y, r = 60) {
  return circle(x, y, r, C.skyDeep) + pathd(`M${x - r * 0.6},${y - r * 0.3} q${r * 0.3},${-r * 0.4} ${r * 0.6},${-r * 0.1} q${r * 0.2},${r * 0.3} ${-r * 0.1},${r * 0.5} q${-r * 0.4},${r * 0.1} ${-r * 0.5},${-r * 0.4} z`, C.greenMid) +
    pathd(`M${x + r * 0.2},${y + r * 0.1} q${r * 0.4},${-r * 0.2} ${r * 0.6},${r * 0.2} q${-r * 0.1},${r * 0.4} ${-r * 0.4},${r * 0.4} q${-r * 0.3},${-r * 0.2} ${-r * 0.2},${-r * 0.6} z`, C.greenMid) +
    rect(x - 4, y + r, 8, 24, C.woodDeep, 3) + rect(x - 34, y + r + 22, 68, 10, C.woodDeep, 5);
}
function hay(x, y) {
  return ellipse(x, y - 34, 60, 40, '#E3C163') + ellipse(x - 20, y - 50, 30, 20, '#B8923A', 'opacity="0.35"');
}
function fence(x, y, w) {
  let s = rect(x, y - 52, w, 10, C.wood, 5) + rect(x, y - 26, w, 10, C.wood, 5);
  for (let i = 0; i <= w; i += 46) s += rect(x + i, y - 70, 14, 70, C.woodDeep, 6);
  return s;
}
function stairs(x, y) {
  let s = '';
  for (let i = 0; i < 6; i++) s += rect(x + i * 40, y - (i + 1) * 34, 220 - i * 40 + 40, 34, i % 2 ? C.wall2 : C.floor2, 4);
  return s + rect(x + 10, y - 230, 10, 230, C.woodDeep, 5);
}
function ironingBoard(x, y) {
  return pathd(`M${x},${y - 80} h200 q20,0 20,10 q0,10 -20,10 h-200 z`, C.blue) + rect(x + 60, y - 70, 8, 70, C.ink, 4, 'transform="rotate(14 ' + (x + 64) + ' ' + (y - 35) + ')"') +
    rect(x + 130, y - 70, 8, 70, C.ink, 4, 'transform="rotate(-14 ' + (x + 134) + ' ' + (y - 35) + ')"') + pathd(`M${x + 140},${y - 82} q8,-22 36,-22 h10 v22 z`, C.grey);
}
function wallet(x, y) {
  return rect(x, y - 40, 70, 40, C.woodDeep, 8) + rect(x + 40, y - 30, 30, 18, C.wood, 6);
}
function counter(x, y, w = 400) {
  return rect(x, y - 110, w, 110, C.white, 12) + rect(x, y - 120, w, 18, C.wood, 8) +
    rect(x + 30, y - 90, 80, 70, C.wall2, 10) + rect(x + 140, y - 90, 80, 70, C.wall2, 10) + rect(x + 250, y - 90, 80, 70, C.wall2, 10);
}
function pot(x, y) {
  return pathd(`M${x},${y} q0,-46 46,-46 h20 q46,0 46,46 z`, C.ink) + rect(x - 10, y - 50, 132, 10, C.ink, 5) + rect(x + 40, y - 62, 32, 12, C.ink, 6);
}

// ---------------------------------------------------------------- personnages (sans visage)
/**
 * Un personnage debout ou assis : tête pleine (sans traits), coiffe (calotte, keffieh, voile), longue robe arrondie.
 * k : 'h' (homme), 'f' (femme), 'g' (garçon), 'j' (jeune fille), 'prof' (enseignant : livre), 'v' (vieil homme).
 */
function shade(hex, f) {
  const n = parseInt(hex.slice(1), 16);
  const ch = [(n >> 16) & 255, (n >> 8) & 255, n & 255].map(c => Math.max(0, Math.min(255, Math.round(c * f))));
  return '#' + ch.map(c => c.toString(16).padStart(2, '0')).join('');
}

function person(kind, x, y, opt = {}) {
  const child = kind === 'g' || kind === 'j';
  const s = (opt.scale || 1) * (child ? 0.74 : 1);
  const female = kind === 'f' || kind === 'j';
  const k = opt.skin ?? 0;
  const skin = SKIN[k % SKIN.length];
  const robe = opt.robe || (female ? [R.abaya, R.navy, '#5B4636', '#3E4A3D', '#4B3B52'][k % 5] : [R.thobe, '#E9E4D8', '#DCE6EE', '#CFC7B8', '#E4E1DA'][k % 5]);
  const dark = shade(robe, 0.86);
  const seated = opt.seated;
  const H1 = seated ? 118 : 182; // hauteur du corps, des pieds aux épaules
  let out = ellipse(0, 2, 66, 12, '#000', 'opacity="0.10"');
  // Robe : épaules arrondies, s'élargit vers le bas ; un pan d'ombre à droite.
  const robeD = `M-40,${-H1} q-6,0 -10,10 l-14,${H1 - 18} q-2,8 8,8 h112 q10,0 8,-8 l-14,${-H1 + 18} q-4,-10 -10,-10 q-20,-10 -40,-10 q-20,0 -40,10 z`;
  out += pathd(robeD, robe);
  out += pathd(`M18,${-H1 - 6} q14,4 22,6 q6,0 10,10 l14,${H1 - 18} q2,8 -8,8 h-26 z`, dark);
  if (robe === C.white || robe === C.cream) out += pathd(robeD, 'none', `stroke="${shade(robe, 0.8)}" stroke-width="3"`);
  if (!female) out += rect(-3, -H1 + 2, 6, H1 * 0.42, dark, 3); // patte de boutonnage du thobe
  // Cou.
  out += rect(-11, -H1 - 22, 22, 20, shade(skin, 0.92), 8);
  // Bras et mains.
  const arm = opt.arm || (kind === 'prof' ? 'book' : 'down');
  const sleeve = shade(robe, 0.9);
  const stroke = `stroke="${sleeve}" stroke-width="22" stroke-linecap="round" fill="none"`;
  if (arm === 'up') {
    out += pathd(`M-38,${-H1 + 6} q-14,50 -12,${H1 * 0.42}`, 'none', stroke) + circle(-50, -H1 + H1 * 0.42 + 10, 11, skin);
    out += pathd(`M38,${-H1 + 6} q30,-14 40,-68`, 'none', stroke) + circle(80, -H1 - 72, 11, skin);
  } else if (arm === 'point') {
    out += pathd(`M-38,${-H1 + 6} q-14,50 -12,${H1 * 0.42}`, 'none', stroke) + circle(-50, -H1 + H1 * 0.42 + 10, 11, skin);
    out += pathd(`M38,${-H1 + 8} q26,16 62,4`, 'none', stroke) + circle(104, -H1 + 10, 11, skin);
  } else if (arm === 'book') {
    out += pathd(`M-38,${-H1 + 8} q-10,52 16,62`, 'none', stroke) + pathd(`M38,${-H1 + 8} q10,52 -16,62`, 'none', stroke);
    out += rect(-30, -H1 + 52, 60, 42, R.bookBrown, 6) + rect(-2, -H1 + 52, 4, 42, R.beige, 2) + circle(-24, -H1 + 72, 10, skin) + circle(24, -H1 + 72, 10, skin);
  } else {
    out += pathd(`M-38,${-H1 + 6} q-14,50 -12,${H1 * 0.42}`, 'none', stroke) + circle(-50, -H1 + H1 * 0.42 + 10, 11, skin);
    out += pathd(`M38,${-H1 + 6} q14,50 12,${H1 * 0.42}`, 'none', stroke) + circle(50, -H1 + H1 * 0.42 + 10, 11, skin);
  }
  if (seated) out += rect(-56, -16, 124, 22, dark, 11);
  // Tête pleine, sans visage.
  const hy = -H1 - 54;
  if (female) {
    const veil = opt.veil || [R.abaya, R.beige, R.navy, '#6E5A4A', '#8A8F96'][k % 5];
    out += pathd(`M-50,${hy + 64} q-8,-100 50,-104 q58,4 50,104 q-8,14 -50,16 q-42,-2 -50,-16 z`, veil);
    out += pathd(`M-50,${hy + 64} q-8,-100 50,-104`, 'none', `stroke="${shade(veil, 0.8)}" stroke-width="4" fill="none"`);
    out += ellipse(0, hy + 2, 25, 30, skin);
  } else {
    const hat = opt.hat || (kind === 'prof' || kind === 'v' ? 'keffieh' : ['calotte', 'cheveux', 'keffieh', 'cheveux', 'calotte'][k % 5]);
    out += circle(0, hy, 34, skin);
    if (hat === 'calotte') out += pathd(`M-33,${hy - 6} q0,-30 33,-30 q33,0 33,30 q-33,-8 -66,0 z`, C.white) + pathd(`M-33,${hy - 6} q33,-8 66,0`, 'none', `stroke="${C.grey}" stroke-width="3"`);
    if (hat === 'cheveux') out += pathd(`M-35,${hy + 2} q-4,-38 35,-40 q39,2 35,40 q-6,-20 -35,-22 q-29,2 -35,22 z`, C.ink);
    if (hat === 'keffieh') {
      const kc = C.white;
      // Le keffieh couvre le haut et les côtés de la tête et tombe sur les épaules ; le cordon noir (ʿiqāl) dessus.
      out += pathd(`M-44,${hy + 56} q-14,-60 -4,-84 q14,-36 48,-36 q34,0 48,36 q10,24 -4,84 l-14,0 q4,-44 -6,-58 q-10,-16 -24,-16 q-14,0 -24,16 q-10,14 -6,58 z`, kc);
      out += pathd(`M-44,${hy + 56} q-14,-60 -4,-84 q14,-36 48,-36 q34,0 48,36 q10,24 -4,84`, 'none', `stroke="${C.grey}" stroke-width="3" fill="none"`);
      if (opt.rouge) out += pathd(`M-36,${hy - 26} q36,-22 72,0`, 'none', `stroke="#C9575B" stroke-width="5" stroke-dasharray="7 6" fill="none"`);
      out += ellipse(0, hy - 30, 36, 9, 'none', `stroke="${C.ink}" stroke-width="7"`);
    }
  }
  if (kind === 'v') out += rect(58, -140, 8, 140, C.woodDeep, 4);
  const flip = opt.flip ? ' scale(-1,1)' : '';
  return g(out, `translate(${x},${y}) scale(${s})${flip}`);
}

// ---------------------------------------------------------------- décors
function sol(color = C.floor, y = 380) { return rect(0, y, W, H - y, color) + rect(0, y, W, 6, shade(color, 0.92)); }
/** Frise en haut du mur : une bande verte et des losanges dorés, discrets. */
function frieze() {
  let s = rect(0, 0, W, 26, C.greenSoft);
  for (let x = 20; x < W; x += 60) s += pathd(`M${x},13 l9,-8 l9,8 l-9,8 z`, C.gold, 'opacity="0.8"');
  return s;
}
const DECORS = {
  classe: () => rect(0, 0, W, H, C.wall) + sol() + blackboard(560, 60) + archWindow(110, 70, 120, 190) + archWindow(260, 70, 120, 190) + clock(1040, 90) +
    desk(820, 395, 220),
  bibliotheque: () => rect(0, 0, W, H, C.wall) + sol() + bookshelf(60, 380) + bookshelf(300, 380) + bookshelf(900, 380, 240) + archWindow(620, 70, 120, 190) + desk(560, 395, 240) + book(600, 335) + book(660, 335, "#9E3434"),
  rue: () => rect(0, 0, W, H, C.sky) + cloud(220, 70) + cloud(820, 50, 0.8) + house(40, 380, 260, 220, C.sand, { door: true }) + house(320, 380, 220, 260, C.terra) +
    house(840, 380, 330, 200, C.cream, { door: true }) + mosque(640, 380, 0.7) + palm(560, 210, 0.9) + rect(0, 380, W, 80, C.floor2) + rect(0, 380, W, 12, C.floor),
  marche: () => rect(0, 0, W, H, C.sky) + cloud(980, 60) + house(0, 360, 240, 200, C.sand) + house(960, 360, 240, 220, C.terra) + rect(0, 360, W, 100, C.floor2) +
    stall(150, 380, 300) + stall(720, 380, 300, [R.awningBlue, C.white]),
  mosquee: () => rect(0, 0, W, H, C.sky) + cloud(160, 60) + mosque(980, 330, 0.9) + (() => { let s = ''; for (let i = 0; i < 5; i++) s += rect(40 + i * 150, 120, 26, 210, C.cream, 8) + pathd(`M${66 + i * 150},140 q62,-70 124,0 v-30 h-124 z`, C.cream); return s + rect(30, 110, 760, 26, C.cream, 8); })() +
    rect(0, 330, W, 130, C.cream) + (() => { let s = ''; for (let i = 0; i < 14; i++) s += rect(i * 90, 330, 86, 130, i % 2 ? C.wall2 : C.cream); return s; })() + ellipse(560, 420, 80, 18, C.skyDeep),
  salon: () => rect(0, 0, W, H, C.wall) + sol(C.floor) + archWindow(520, 70, 140, 200) + frameOnWall(170, 90) + frameOnWall(900, 100, 140, 100, C.sand) + rug(260, 370, 680, 80) +
    rect(60, 280, 380, 100, R.sofa, 24) + rect(60, 250, 380, 50, R.sofaLight, 22) + plant(1100, 380),
  repas: () => rect(0, 0, W, H, C.wall) + sol() + archWindow(540, 60, 130, 190) + rug(180, 360, 840, 90, R.maroon, R.beige) + lowTable(450, 410, 300) + dish(560, 362) + dish(650, 368, 70) + teaSet(470, 368),
  cuisine: () => rect(0, 0, W, H, C.wall) + sol(C.floor2) + rect(0, 60, W, 110, C.wall2) + counter(620, 380, 540) + pot(760, 260) + archWindow(300, 70, 120, 170) + chair(160, 380) + plant(80, 380),
  bureau: () => rect(0, 0, W, H, C.wall) + sol() + bookshelf(920, 380, 230) + frameOnWall(620, 90, 140, 100, C.sand) + archWindow(110, 70, 120, 190) + desk(480, 395, 300) + book(520, 335) + book(600, 335, C.blue) + rect(680, 300, 60, 36, C.white, 4) + plant(420, 380),
  bus: () => rect(0, 0, W, H, C.sky) + cloud(160, 70) + cloud(900, 60, 0.9) + house(0, 330, 300, 180, C.sand) + house(880, 330, 320, 200, C.terra) + palm(760, 160, 0.8) + rect(0, 330, W, 130, C.grey) + rect(0, 395, W, 10, C.white, 4, 'opacity="0.6"') + bus(300, 420, 560),
  restaurant: () => rect(0, 0, W, H, C.wall) + sol() + archWindow(140, 70, 120, 180) + archWindow(940, 70, 120, 180) + rect(380, 70, 440, 70, '#6B3F2A', 20) + rect(400, 92, 400, 14, R.beige, 7, 'opacity="0.8"') +
    rect(420, 300, 360, 20, C.wood, 10) + rect(590, 320, 20, 70, C.woodDeep, 8) + dish(520, 300) + dish(680, 300) + rect(590, 266, 20, 30, C.skyDeep, 5),
  hopital: () => rect(0, 0, W, H, '#EEF5F2') + sol('#DDE9E3') + rect(520, 70, 160, 110, C.white, 18) + cross(600, 125, 60) + archWindow(140, 80, 120, 180, C.sky) + bed(820, 380, 300, R.sheet) + rect(300, 260, 160, 120, C.white, 12),
  ferme: () => rect(0, 0, W, H, C.sky) + sun(1080, 80) + cloud(300, 60) + rect(0, 300, W, 160, R.grass) + pathd('M640,300 v-130 l120,-80 l120,80 v130 z', C.terraDeep) + rect(720, 220, 80, 80, C.woodDeep, 6) + fence(40, 380, 540) + hay(1000, 380) + palm(120, 140, 0.9),
  chambre: () => rect(0, 0, W, H, C.wall) + sol() + archWindow(600, 70, 120, 180) + bed(820, 380, 320) + rect(80, 160, 180, 220, C.wood, 16) + rect(170, 260, 8, 30, C.woodDeep, 4) + frameOnWall(380, 110),
  photo: () => rect(0, 0, W, H, C.wall) + rect(0, 380, W, 80, C.floor) + rect(250, 40, 700, 330, C.woodDeep, 26) + rect(272, 62, 656, 286, C.sky, 16) + rect(272, 270, 656, 78, R.grass, 0) + sun(860, 120, 26),
  ecole: () => rect(0, 0, W, H, C.sky) + cloud(200, 60) + rect(260, 110, 680, 270, C.cream, 18) + rect(260, 110, 680, 40, '#B5651D', 18) + (() => { let s = ''; for (let i = 0; i < 6; i++) s += archWindow(300 + i * 105, 170, 60, 90, C.sky); return s; })() +
    pathd('M560,380 v-70 a40,40 0 0 1 80,0 v70 z', C.woodDeep) + palm(130, 200, 0.9) + palm(1080, 210, 0.85) + rect(0, 380, W, 80, C.floor2),
  aube: () => rect(0, 0, W, H, C.night) + rect(0, 300, W, 160, C.nightDeep) + crescent(180, 90, 36) + star(330, 60) + star(520, 110, 6) + star(760, 50, 7) + star(980, 120, 5) + star(1100, 70, 8) +
    mosque(860, 380, 0.85, '#3A5170', '#4A6285') + house(40, 380, 260, 160, '#3A5170') + rect(0, 380, W, 80, '#2B3F57'),
  ciel: () => rect(0, 0, W, H, C.night) + crescent(820, 120, 40) + star(300, 80, 10) + star(450, 160, 6) + star(600, 60, 7) + star(1000, 90, 6) + star(150, 170, 5) + rect(0, 360, W, 100, C.nightDeep) +
    pathd('M0,360 q200,-60 420,-10 q220,50 460,-20 q180,-40 320,10 v120 h-1200 z', '#2B3F57'),
  soleil: () => rect(0, 0, W, H, '#F7D9A8') + sun(600, 170, 70) + pathd('M0,360 q200,-70 420,-20 q220,50 460,-30 q180,-40 320,10 v140 h-1200 z', '#E4BF7A') + rect(0, 380, W, 80, '#C79A55', 0, 'opacity="0.5"') + palm(200, 220, 0.9) + palm(1000, 230, 0.8),
  cite: () => rect(0, 0, W, H, '#F7E3C0') + sun(1040, 90, 40) + house(60, 380, 220, 180, C.terra) + house(300, 380, 200, 230, C.sand) + house(700, 380, 240, 200, C.terra) + house(960, 380, 200, 170, C.sand) + palm(600, 200, 0.95) + rect(0, 380, W, 80, C.goldDeep, 0, 'opacity="0.55"'),
  voyage: () => rect(0, 0, W, H, C.sky) + cloud(200, 90) + cloud(780, 70, 1.1) + plane(380, 150, 1.4) + globe(980, 250, 80) + rect(0, 380, W, 80, C.floor2) + suitcase(120, 380),
  escalier: () => rect(0, 0, W, H, C.wall) + sol() + stairs(820, 380) + ironingBoard(280, 380) + archWindow(560, 70, 120, 180) + frameOnWall(80, 100),
  portefeuille: () => DECORS.classe() + wallet(860, 335),
};

// ---------------------------------------------------------------- composition
function render(spec) {
  const decor = DECORS[spec.decor];
  if (!decor) throw new Error('décor inconnu : ' + spec.decor);
  let s = decor();
  const people = spec.gens || [];
  const n = people.length;
  const zone = spec.zone || [150, 1050];
  const y = spec.y || 430;
  people.forEach((p, i) => {
    const o = typeof p === 'string' ? { k: p } : p;
    const x = o.x ?? (n === 1 ? (zone[0] + zone[1]) / 2 : zone[0] + i * (zone[1] - zone[0]) / (n - 1));
    s += person(o.k, x, o.y ?? y, { skin: o.skin ?? i, scale: o.s ?? 0.95, arm: o.bras, flip: o.flip ?? (x > W / 2), seated: o.assis, hat: o.coiffe, robe: o.robe, veil: o.voile, rouge: o.rouge });
    // Assis en classe ou à la mosquée : une table basse devant (sinon on croirait une personne petite et debout).
    if (o.assis && ['classe', 'portefeuille'].includes(spec.decor)) s += rect(x - 74, (o.y ?? y) - 62, 148, 14, C.wood, 7) + rect(x - 64, (o.y ?? y) - 50, 128, 52, C.woodDeep, 8);
    if (o.assis && spec.decor === 'mosquee') s += rect(x - 70, (o.y ?? y) - 10, 140, 16, R.rugRed, 8);
  });
  // « Sur la photo » : les personnes de la photo, en petit, dans le cadre.
  if (spec.decor === 'photo') {
    const inside = spec.dansPhoto || ['h', 'f'];
    inside.forEach((k, i) => {
      const x = 600 + (i - (inside.length - 1) / 2) * 120;
      s += person(k, x, 330, { skin: i + 2, scale: 0.46, flip: i % 2 === 1 });
    });
  }
  (spec.objets || []).forEach(([name, x, yy, a, b]) => {
    const f = { livre: book, montre: watch, valise: suitcase, velo: bicycle, voiture: car, portefeuille: wallet, plante: plant, theiere: teaSet, plat: dish, chaise: chair }[name];
    if (!f) throw new Error('objet inconnu : ' + name);
    s += f(x, yy, a, b);
  });
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${W} ${H}" width="${W}" height="${H}">${s}</svg>`;
}

async function main() {
  const out = process.argv[2] || 'scenes-png';
  const only = new Set(process.argv.slice(3));
  const specs = JSON.parse(fs.readFileSync(path.join(__dirname, 'scenes_dialogues.json'), 'utf8'));
  fs.mkdirSync(out, { recursive: true });
  const { chromium } = require('playwright');
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: 1 });
  for (const [id, spec] of Object.entries(specs)) {
    if (id.startsWith('_') || (only.size && !only.has(id))) continue;
    const svg = render(spec);
    await page.setContent(`<html><body style="margin:0">${svg}</body></html>`);
    const file = path.join(out, id.replace(/[.#]/g, '_') + '.png');
    await page.screenshot({ path: file, clip: { x: 0, y: 0, width: W, height: H } });
  }
  await browser.close();
}

if (require.main === module) main().catch(e => { console.error(e); process.exit(1); });
module.exports = { render };
