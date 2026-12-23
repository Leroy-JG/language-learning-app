#!/usr/bin/env node
/*
 * Illustrations des dialogues (tomes 1 et 2) : une bannière large et basse qui montre la scène.
 *
 * Règles de l'utilisateur :
 * - 16 décembre : aucun visage (les têtes sont pleines, sans traits) ; pas de prophète ni d'idole dessinés (histoire
 *   d'Ibrāhīm : des paysages seulement).
 * - 17 décembre : les vraies couleurs de la scène (l'identité de Loura passe par les formes simples et arrondies, pas
 *   par sa palette) ; de la profondeur (sol en perspective, plans proches et lointains, lointain plus pâle) ; des
 *   personnages de dos quand la scène le veut (en classe, les élèves de dos face au professeur) ; des tenues variées
 *   (les hommes pas tous en qamis : chemise, pull, veste ; les femmes voilées, tenues sobres) ; pas toutes les scènes
 *   dans un pays arabe ; des personnages plus détaillés.
 *
 * Chaque scène est décrite dans tools/scenes_dialogues.json : { "<id de l'écran dialogue>": { "decor": "classe",
 * "gens": ["prof", "h", "h"], "objets": [...] } }. Ce script écrit les SVG et les rend en PNG (Chromium de
 * Playwright) ; ils sont ensuite convertis en WebP dans app/src/main/assets/scenes/ (docs/dialogues.md § 6).
 *
 *   node tools/scenes_dialogues.js [sortie_png] [id…]
 *
 * Lieux variés (22 décembre) : quand un décor a des variantes (VARIANTES), chaque chapitre a la sienne, et un chapitre sur deux
 * est dessiné en miroir ; les scènes d'un même chapitre gardent leur lieu. « variante » (numéro) dans le JSON l'impose.
 *
 * Personnes (« gens ») : k = h (homme), f (femme), g (garçon), j (jeune fille), prof (enseignant), v (vieil homme) ;
 * skin (teint), x, y (pieds sur le sol : plus bas = plus près, l'échelle suit la profondeur), s (taille relative,
 * 0.95 = normale), bras (down, up, point, book), assis, dos (vu de dos), coiffe (cheveux, calotte, keffieh),
 * tenue (thobe, chemise, pull, veste, abaya, tunique, robe), robe, voile (couleurs imposées).
 */
const fs = require('fs');
const path = require('path');

const W = 1200, H = 460;
const R = {
  leaf: '#5E9B4C', leafDark: '#3F7A3A', brass: '#C9A043', brassDark: '#9C7A2B', maroon: '#8E2F37', navy: '#283B5B',
  rugRed: '#A0362F', beige: '#D8C3A0', sofa: '#8C5E45', sofaLight: '#A9775A', awningRed: '#C9473D',
  awningBlue: '#3D72A8', orange: '#F08A24', apple: '#C93A30', banana: '#EDCB45', grape: '#6E3E78', lime: '#7FB24E',
  domeGreen: '#3E8E5E', crescentRed: '#D2382B', busYellow: '#F2C230', busYellowDark: '#C99A16',
  bookBrown: '#7A4E2D', bookGreen: '#2F6B4A', bookBlue: '#2E5C8A', bookRed: '#9E3434', grass: '#9CC97A',
  abaya: '#2A2A2E', thobe: '#F7F7F4', sheet: '#E8EEF4',
};
const C = {
  wall: '#F1E8D9', wall2: '#E8DCC8', floor: '#E4D2B4', floor2: '#D9C29E', gold: '#E5BE5C', goldDeep: '#C9982F',
  sand: '#EEDDB5', sky: '#D7ECF3', skyDeep: '#A9D3E5', wood: '#C99A6B', woodDeep: '#9A6E47', terra: '#E0A47E',
  terraDeep: '#C77B55', white: '#FFFFFF', cream: '#F8F1E3', ink: '#2E3A33', board: '#2F5E4B', boardFrame: '#B98A5C',
  blue: '#7FB2DE', blueDeep: '#4F87B8', grey: '#C9C4B8', night: '#24384F', nightDeep: '#16263A', star: '#FCE7A6',
  greenMid: '#5FA06E',
};
const SKIN = ['#E8B994', '#C98E62', '#A86F45', '#F1CBA5', '#8C5A36'];
const HAIR = ['#2A211C', '#3B2A20', '#1E1B19', '#4E3524', '#2F2824', '#5A4030'];

// ---------------------------------------------------------------- outils
const rect = (x, y, w, h, fill, r = 0, extra = '') => `<rect x="${f(x)}" y="${f(y)}" width="${f(Math.max(0, w))}" height="${f(Math.max(0, h))}" rx="${r}" fill="${fill}" ${extra}/>`;
const circle = (cx, cy, r, fill, extra = '') => `<circle cx="${f(cx)}" cy="${f(cy)}" r="${f(r)}" fill="${fill}" ${extra}/>`;
const ellipse = (cx, cy, rx, ry, fill, extra = '') => `<ellipse cx="${f(cx)}" cy="${f(cy)}" rx="${f(rx)}" ry="${f(ry)}" fill="${fill}" ${extra}/>`;
const pathd = (d, fill, extra = '') => `<path d="${d}" fill="${fill}" ${extra}/>`;
const line = (x1, y1, x2, y2, stroke, w = 2, extra = '') => `<line x1="${f(x1)}" y1="${f(y1)}" x2="${f(x2)}" y2="${f(y2)}" stroke="${stroke}" stroke-width="${w}" stroke-linecap="round" ${extra}/>`;
const g = (inner, tr = '', extra = '') => `<g ${tr ? `transform="${tr}"` : ''} ${extra}>${inner}</g>`;
const stroke = (c, w, more = '') => `stroke="${c}" stroke-width="${w}" stroke-linecap="round" stroke-linejoin="round" fill="none" ${more}`;
/** Polygone aux angles adoucis (un trait de la même couleur arrondit les coins : la manière de Loura). */
const poly = (pts, fill, extra = '') => `<polygon points="${pts.map(p => f(p[0]) + ',' + f(p[1])).join(' ')}" fill="${fill}" stroke="${fill}" stroke-width="3" stroke-linejoin="round" ${extra}/>`;
function f(n) { return Math.round(n * 10) / 10; }

function hex(c) { const n = parseInt(c.slice(1), 16); return [(n >> 16) & 255, (n >> 8) & 255, n & 255]; }
function toHex(a) { return '#' + a.map(c => Math.max(0, Math.min(255, Math.round(c))).toString(16).padStart(2, '0')).join(''); }
function shade(c, k) { return toHex(hex(c).map(v => v * k)); }
function mix(a, b, t) { const A = hex(a), B = hex(b); return toHex(A.map((v, i) => v + (B[i] - v) * t)); }
function rng(seed) {
  let a = seed >>> 0;
  return () => { a = (a + 0x6D2B79F5) >>> 0; let t = a; t = Math.imul(t ^ (t >>> 15), t | 1); t ^= t + Math.imul(t ^ (t >>> 7), t | 61); return ((t ^ (t >>> 14)) >>> 0) / 4294967296; };
}
function hash(s) { let h = 2166136261; for (const ch of s) { h ^= ch.charCodeAt(0); h = Math.imul(h, 16777619); } return h >>> 0; }
const pick = (arr, n) => arr[((n % arr.length) + arr.length) % arr.length];
let UID = 0;
const uid = () => 'u' + (UID++);

// ---------------------------------------------------------------- caméra (perspective à un point de fuite)
/**
 * Point de fuite au centre (x = 600), ligne d'horizon vy. La hauteur des yeux E est réglée pour qu'une personne debout
 * dont les pieds sont à y = 430 ait l'échelle 0,95 (le dessin d'une personne mesure 270 unités ≈ 170 cm).
 * Coordonnées du monde en centimètres : X vers la droite, Y vers le haut, Z en profondeur.
 */
function camera(vy) {
  const F = 1000, E = 0.663 * (430 - vy);
  return {
    vy, E, F,
    P: (X, Y, Z) => [600 + X * F / Z, vy + (E - Y) * F / Z],
    Zat: y => E * F / (y - vy),
    Xat: (x, Z) => (x - 600) * Z / F,
    scale: y => 0.95 * (y - vy) / (430 - vy),
    px: Z => F / Z, // pixels par centimètre à la profondeur Z
  };
}

/** Une boîte (meuble, bâtiment) : face avant, dessus et côté visibles, du plus loin au plus près. */
function box(cam, X0, X1, Y0, Y1, Z0, Z1, col, o = {}) {
  const P = cam.P;
  let s = '';
  const side = o.side || shade(col, 0.8), top = o.top || shade(col, 1.1);
  if (X1 < 0) s += poly([P(X1, Y0, Z0), P(X1, Y1, Z0), P(X1, Y1, Z1), P(X1, Y0, Z1)], side);
  if (X0 > 0) s += poly([P(X0, Y0, Z0), P(X0, Y1, Z0), P(X0, Y1, Z1), P(X0, Y0, Z1)], side);
  if (Y1 < cam.E) s += poly([P(X0, Y1, Z0), P(X1, Y1, Z0), P(X1, Y1, Z1), P(X0, Y1, Z1)], top);
  if (Y0 > cam.E) s += poly([P(X0, Y0, Z0), P(X1, Y0, Z0), P(X1, Y0, Z1), P(X0, Y0, Z1)], shade(col, 0.7));
  s += poly([P(X0, Y0, Z0), P(X1, Y0, Z0), P(X1, Y1, Z0), P(X0, Y1, Z0)], col);
  return s;
}
/** Un quadrilatère posé sur un plan (sol : Y fixé ; mur latéral : X fixé). */
function floorQuad(cam, X0, X1, Z0, Z1, fill, Y = 0, extra = '') { const P = cam.P; return poly([P(X0, Y, Z0), P(X1, Y, Z0), P(X1, Y, Z1), P(X0, Y, Z1)], fill, extra); }
function wallQuad(cam, X, Z0, Z1, Y0, Y1, fill, extra = '') { const P = cam.P; return poly([P(X, Y0, Z0), P(X, Y1, Z0), P(X, Y1, Z1), P(X, Y0, Z1)], fill, extra); }

/**
 * Une pièce vue de face : mur du fond (bx0..bx1, ty..by), murs latéraux et plafond qui fuient vers le centre,
 * carrelage ou parquet en perspective, plinthes. Renvoie le dessin et la géométrie pour y poser les meubles.
 */
function room(cam, o) {
  const { bx0 = 170, bx1 = 1030, by = 300, ty = 24 } = o;
  const Zb = cam.Zat(by), Xl = cam.Xat(bx0, Zb), Xr = cam.Xat(bx1, Zb);
  const Yc = cam.E - (ty - cam.vy) * Zb / cam.F;
  const P = cam.P, near = 60;
  let s = rect(0, 0, W, H, o.side || shade(o.wall, 0.93));
  // Lumière qui vient de la gauche : le mur de droite est un peu plus sombre.
  s += wallQuad(cam, Xr, Zb, near, -10, Yc + 10, shade(o.side || shade(o.wall, 0.93), 0.94));
  s += poly([P(Xl, Yc, Zb), P(Xr, Yc, Zb), P(Xr + 400, Yc, near), P(Xl - 400, Yc, near)], o.ceil || mix(o.wall, '#FFFFFF', 0.35));
  s += poly([P(Xl, 0, Zb), P(Xr, 0, Zb), P(Xr + 600, 0, near), P(Xl - 600, 0, near)], o.floor);
  const lineC = o.floorLine || shade(o.floor, 0.9);
  if (o.wood) {
    // Parquet : des lames qui fuient vers le fond, des joints décalés.
    for (let X = Xl; X <= Xr + 1; X += 26) s += line(...P(X, 0, Zb), ...P(X, 0, near + 40), lineC, 1.5);
  } else {
    const t = o.tile || 60;
    for (let X = Math.ceil(Xl / t) * t - 6 * t; X <= Xr + 6 * t; X += t) s += line(...P(X, 0, Zb), ...P(X, 0, near + 40), lineC, 1.6);
    for (let Z = Zb; Z > near + 40; Z -= t) s += line(...P(Xl - 600, 0, Z), ...P(Xr + 600, 0, Z), lineC, 1.6);
  }
  s += rect(bx0, ty, bx1 - bx0, by - ty, o.wall);
  // Plinthes.
  s += rect(bx0, by - 9, bx1 - bx0, 9, shade(o.wall, 0.82));
  s += poly([P(Xl, 0, Zb), P(Xl, 14, Zb), P(Xl, 14, near), P(Xl, 0, near)], shade(o.wall, 0.8));
  s += poly([P(Xr, 0, Zb), P(Xr, 14, Zb), P(Xr, 14, near), P(Xr, 0, near)], shade(o.wall, 0.75));
  // Arêtes des murs, à peine marquées.
  s += line(bx0, ty, bx0, by, shade(o.wall, 0.86), 2) + line(bx1, ty, bx1, by, shade(o.wall, 0.86), 2);
  return { s, Zb, Xl, Xr, Yc };
}
/** Fenêtre sur un mur latéral, avec la tache de lumière qu'elle jette au sol. */
function sideWindow(cam, X, Z0, Z1, Y0, Y1, o = {}) {
  const fr = o.frame || C.white, glass = o.glass || '#CFE6F0';
  let s = wallQuad(cam, X, Z0, Z1, Y0 - 6, Y1 + 6, fr) + wallQuad(cam, X, Z0 - 6, Z1 + 6, Y0, Y1, glass);
  s += wallQuad(cam, X, (Z0 + Z1) / 2 - 3, (Z0 + Z1) / 2 + 3, Y0, Y1, fr);
  s += wallQuad(cam, X, Z0 - 6, Z1 + 6, (Y0 + Y1) / 2 - 2, (Y0 + Y1) / 2 + 2, fr);
  s += wallQuad(cam, X, Z0 - 6, Z1 + 6, Y0 - 8, Y0 - 2, shade(fr, 0.88));
  if (o.light !== false) {
    const dir = X < 0 ? 1 : -1;
    s += floorQuad(cam, X, X + dir * 260, Z0 + 40, Z1 - 40, '#FFFFFF', 0, 'opacity="0.16"');
  }
  return s;
}

// ---------------------------------------------------------------- éléments
function archWindow(x, y, w, h, glass = '#CFE6F0', frame = C.white) {
  const r = w / 2;
  const d = `M${x},${y + h} L${x},${y + r} A${r},${r} 0 0 1 ${x + w},${y + r} L${x + w},${y + h} Z`;
  const inner = Math.max(4, w * 0.08), ri = r - inner;
  const di = `M${x + inner},${y + h - inner} L${x + inner},${y + r} A${ri},${ri} 0 0 1 ${x + w - inner},${y + r} L${x + w - inner},${y + h - inner} Z`;
  return pathd(d, frame) + pathd(di, glass) + pathd(`M${x + inner},${y + r} A${ri},${ri} 0 0 1 ${x + w / 2},${y + inner} L${x + w / 2},${y + h - inner} L${x + inner},${y + h - inner} Z`, '#FFFFFF', 'opacity="0.25"') +
    rect(x + w / 2 - 2, y + inner, 4, h - inner * 2, frame) + rect(x - 3, y + h - 2, w + 6, Math.max(4, w * 0.08), shade(frame, 0.88), 2);
}
/** Fenêtre rectangulaire à croisillons (maisons des pays tempérés), avec appui et volets éventuels. */
function squareWindow(x, y, w, h, o = {}) {
  const fr = o.frame || C.white, glass = o.glass || '#BFD9E6';
  let s = '';
  if (o.shutter) s += rect(x - w * 0.42, y, w * 0.4, h, o.shutter, 3) + rect(x + w + w * 0.02, y, w * 0.4, h, o.shutter, 3) +
    line(x - w * 0.22, y + 6, x - w * 0.22, y + h - 6, shade(o.shutter, 0.8), 1.5) + line(x + w + w * 0.22, y + 6, x + w + w * 0.22, y + h - 6, shade(o.shutter, 0.8), 1.5);
  s += rect(x, y, w, h, fr, 3) + rect(x + 4, y + 4, w - 8, h - 8, glass, 2);
  s += pathd(`M${x + 4},${y + 4} h${(w - 8) * 0.5} l${-(w - 8) * 0.5},${(h - 8) * 0.6} z`, '#FFFFFF', 'opacity="0.28"');
  s += rect(x + w / 2 - 1.5, y + 4, 3, h - 8, fr) + rect(x + 4, y + h * 0.45, w - 8, 3, fr);
  s += rect(x - 4, y + h, w + 8, 5, shade(fr, 0.85), 2);
  if (o.flowers) for (let i = 0; i < 5; i++) s += circle(x + 4 + i * (w - 8) / 4, y + h - 2, 4, pick(['#C0453E', '#E1A93A', '#B2577A'], i + o.flowers)) ;
  return s;
}
/** Moucharabieh : une avancée en bois ajouré devant une fenêtre (vieilles maisons du Hedjaz). */
function mashrabiya(x, y, w, h, col = '#8A5A36') {
  let s = rect(x - 4, y - 8, w + 8, 10, shade(col, 0.85), 3) + rect(x, y, w, h, col, 3) + rect(x - 4, y + h, w + 8, 8, shade(col, 0.8), 3);
  for (let i = 1; i < 6; i++) s += line(x + i * w / 6, y + 3, x + i * w / 6, y + h - 3, shade(col, 0.7), 1.4);
  for (let j = 1; j < 7; j++) s += line(x + 3, y + j * h / 7, x + w - 3, y + j * h / 7, shade(col, 0.7), 1.4);
  return s;
}

/**
 * Palmier dattier : tronc légèrement courbe, écailles des anciennes palmes, couronne de palmes pennées (une nervure et
 * des folioles), régimes de dattes. (x, y) = pied du tronc, h = hauteur jusqu'à la couronne.
 */
function palm(x, y, h = 260, o = {}) {
  const r = rng(o.seed ?? Math.round(x * 7 + h));
  const lean = o.lean ?? 0.1;
  const top = [x + lean * h, y - h], ctrl = [x + lean * h * 0.1, y - h * 0.55];
  const Bz = t => [(1 - t) ** 2 * x + 2 * (1 - t) * t * ctrl[0] + t * t * top[0], (1 - t) ** 2 * y + 2 * (1 - t) * t * ctrl[1] + t * t * top[1]];
  const haze = o.haze || 0, sky = o.sky || '#DDEEF4';
  const hz = c => haze ? mix(c, sky, haze) : c;
  const trunk = hz(o.trunk || '#8B6A47'), trunkDark = hz(shade(o.trunk || '#8B6A47', 0.72)), trunkLight = hz(shade(o.trunk || '#8B6A47', 1.15));
  const wb = Math.max(5, h * 0.05), wt = Math.max(3.5, h * 0.034);
  const L = [], Rr = [];
  const n = 24;
  for (let i = 0; i <= n; i++) {
    const t = i / n, p = Bz(t), q = Bz(Math.min(1, t + 0.01)), dx = q[0] - p[0], dy = q[1] - p[1], d = Math.hypot(dx, dy) || 1;
    const nx = -dy / d, ny = dx / d, w = wb + (wt - wb) * t;
    L.push([p[0] - nx * w, p[1] - ny * w]); Rr.push([p[0] + nx * w, p[1] + ny * w]);
  }
  let s = ellipse(x, y + 2, wb * 2.4, wb * 0.6, '#000', `opacity="${0.12 * (1 - haze)}"`);
  s += poly([...L, ...Rr.reverse()], trunk);
  // Écailles : de petits chevrons qui montent le long du tronc, l'ombre à droite.
  const segs = Math.round(h / (h > 150 ? 11 : 8));
  for (let i = 1; i < segs; i++) {
    const t = i / segs, p = Bz(t), w = wb + (wt - wb) * t;
    s += pathd(`M${f(p[0] - w)},${f(p[1] - w * 0.2)} Q${f(p[0])},${f(p[1] + w * 0.9)} ${f(p[0] + w)},${f(p[1] - w * 0.2)}`, 'none', stroke(trunkDark, Math.max(1, w * 0.28)));
    if (i % 2) s += pathd(`M${f(p[0] - w * 0.7)},${f(p[1] - w * 0.4)} Q${f(p[0] - w * 0.2)},${f(p[1] + w * 0.2)} ${f(p[0])},${f(p[1] + w * 0.25)}`, 'none', stroke(trunkLight, Math.max(0.8, w * 0.18)));
  }
  const crown = [top[0], top[1] + 2];
  const L0 = h * (o.frond || 0.55);
  const frondCols = [hz('#3E6E34'), hz('#4F8A3C'), hz('#5F9C46'), hz('#71AE52')];
  // Palmes du fond (sombres, vers le haut), puis du devant (claires, retombantes).
  const back = [-128, -100, -78, -52], front = [-162, -18, 178, 2, 160, 22, -145, -36, 140, 42];
  const frond = (a, col, k) => {
    // La nervure se courbe vers le bas en avançant (la pesanteur) ; folioles raides, inclinées vers la pointe.
    const len = L0 * (0.86 + r() * 0.22) * k;
    const norm = ((a % 360) + 540) % 360 - 180; // −180..180, 0 = vers la droite, −90 = vers le haut
    const toward = Math.abs(norm) < 90 ? 1 : -1; // sens où tourner pour descendre
    const up = Math.max(0, -Math.sin(norm * Math.PI / 180));
    const bend = (70 - 38 * up) * Math.PI / 180 * toward;
    const pts = [];
    let px = crown[0], py = crown[1], th = norm * Math.PI / 180;
    const N = 18;
    for (let i = 0; i <= N; i++) { pts.push([px, py, th]); px += Math.cos(th) * len / N; py += Math.sin(th) * len / N; th += bend / N * (0.4 + 1.2 * i / N); }
    let fs2 = '', mid = `M${f(pts[0][0])},${f(pts[0][1])}`;
    const lw = Math.max(1, h * 0.009);
    pts.forEach(([x0, y0, t0], i) => {
      if (i) mid += ` L${f(x0)},${f(y0)}`;
      const t = i / N;
      if (t < 0.12) return;
      const ll = len * 0.22 * Math.sin(Math.PI * (0.12 + t * 0.86)) + 1.5;
      for (const sd of [-1, 1]) {
        const ang = t0 + sd * 0.72 + toward * 0.18;
        fs2 += `M${f(x0)},${f(y0)} l${f(Math.cos(ang) * ll)},${f(Math.sin(ang) * ll)} `;
      }
    });
    return pathd(fs2, 'none', stroke(col, lw)) + pathd(mid, 'none', stroke(shade(col, 0.82), lw * 1.4));
  };
  let crownS = '';
  back.forEach((a, i) => { crownS += frond(a + (r() - 0.5) * 10, frondCols[i % 2], 1); });
  // Pétioles et dattes sous la couronne.
  for (let i = -2; i <= 2; i++) crownS += pathd(`M${f(crown[0] + i * wt * 0.9)},${f(crown[1] + wt * 1.6)} l${f(-wt * 0.5)},${f(-wt * 2.4)} l${f(wt)},0 z`, trunkDark);
  if (o.dates !== false && h > 120) {
    for (const sd of [-1, 1]) {
      const cx = crown[0] + sd * wt * 2.2, cy = crown[1] + wt * 2.6;
      for (let k = 0; k < 9; k++) crownS += circle(cx + (r() - 0.5) * wt * 2.6, cy + r() * wt * 2.4, Math.max(1.4, wt * 0.42), hz(pick(['#C27A2C', '#A85E22', '#D8913A'], k)));
    }
  }
  front.forEach((a, i) => { crownS += frond(a + (r() - 0.5) * 10, frondCols[2 + (i % 2)], 0.95); });
  return s + crownS;
}
/** Arbre feuillu (pays tempérés, parcs) : tronc, branches et feuillage en touffes, le haut à gauche plus clair. */
function tree(x, y, h = 240, o = {}) {
  const r = rng(o.seed ?? Math.round(x * 13 + h));
  const haze = o.haze || 0, sky = o.sky || '#DDEEF4', hz = c => haze ? mix(c, sky, haze) : c;
  const tc = hz('#7A5A3E'), w = h * 0.045;
  let s = ellipse(x, y + 2, h * 0.22, h * 0.03, '#000', `opacity="${0.12 * (1 - haze)}"`);
  s += pathd(`M${x - w},${y} Q${x - w * 0.6},${y - h * 0.3} ${x - w * 0.5},${y - h * 0.5} L${x + w * 0.5},${y - h * 0.5} Q${x + w * 0.6},${y - h * 0.3} ${x + w},${y} Z`, tc);
  s += pathd(`M${x},${y - h * 0.42} Q${x - h * 0.08},${y - h * 0.55} ${x - h * 0.16},${y - h * 0.62}`, 'none', stroke(tc, w * 0.7));
  s += pathd(`M${x},${y - h * 0.46} Q${x + h * 0.1},${y - h * 0.58} ${x + h * 0.17},${y - h * 0.66}`, 'none', stroke(tc, w * 0.6));
  const cx = x, cy = y - h * 0.66, rx = h * 0.34, ry = h * 0.3;
  const cols = (o.cols || (AMB.automne ? ['#A9562A', '#C4702F', '#D98C3A', '#E8AE55'] : ['#3F7436', '#4E8A3F', '#5F9E4A', '#78B25A'])).map(hz);
  const blobs = [];
  for (let i = 0; i < 22; i++) {
    const a = r() * Math.PI * 2, d = Math.sqrt(r());
    const bx = cx + Math.cos(a) * rx * d * 0.85, by = cy + Math.sin(a) * ry * d * 0.85;
    const light = (-(bx - cx) / rx - (by - cy) / ry) * 0.5 + 0.5 + (r() - 0.5) * 0.3;
    blobs.push([by, bx, h * (0.11 + r() * 0.06), Math.max(0, Math.min(3, Math.floor(light * 4)))]);
  }
  s += ellipse(cx, cy, rx * 0.95, ry * 0.9, cols[0]);
  blobs.sort((a, b) => a[3] - b[3]).forEach(([by, bx, rr, l]) => { s += circle(bx, by, rr, cols[l]); });
  return s;
}
function bush(x, y, w = 80, o = {}) {
  const haze = o.haze || 0, sky = o.sky || '#DDEEF4', hz = c => haze ? mix(c, sky, haze) : c;
  return ellipse(x, y - w * 0.28, w * 0.5, w * 0.32, hz('#3F7436')) + circle(x - w * 0.22, y - w * 0.3, w * 0.24, hz('#4E8A3F')) +
    circle(x + w * 0.16, y - w * 0.38, w * 0.26, hz('#5F9E4A')) + circle(x - w * 0.05, y - w * 0.48, w * 0.2, hz('#78B25A'));
}
function plant(x, y, s = 1) {
  return g(pathd('M-24,0 L-28,-44 H28 L24,0 Z', C.terra) + rect(-30, -50, 60, 10, C.terraDeep, 4) +
    pathd('M0,-50 Q-30,-80 -46,-118 Q-10,-96 0,-50', R.leafDark) + pathd('M0,-50 Q30,-86 40,-126 Q6,-100 0,-50', R.leaf) +
    pathd('M0,-50 Q-6,-100 6,-146 Q16,-96 0,-50', '#6FAE55') + pathd('M0,-50 Q-40,-60 -58,-84 Q-20,-80 0,-50', R.leaf) +
    pathd('M0,-50 Q40,-58 58,-78 Q22,-78 0,-50', R.leafDark), `translate(${x},${y}) scale(${s})`);
}
function cloud(x, y, s = 1, fill = C.white) {
  if (AMB.soir) fill = '#FBDCC0';
  return g(ellipse(0, 4, 56, 16, shade(fill, 0.93)) + ellipse(-26, -2, 30, 20, fill) + ellipse(8, -12, 30, 24, fill) + ellipse(36, 0, 26, 16, fill), `translate(${x},${y}) scale(${s})`);
}
function sun(x, y, r = 34, col = '#F7C948') { return circle(x, y, r * 1.9, col, 'opacity="0.12"') + circle(x, y, r * 1.4, col, 'opacity="0.22"') + circle(x, y, r, col); }
function crescent(x, y, r = 30, fill = C.star) {
  const id = uid();
  return `<mask id="${id}"><rect x="${x - r - 2}" y="${y - r - 2}" width="${2 * r + 4}" height="${2 * r + 4}" fill="white"/><circle cx="${x + r * 0.45}" cy="${y - r * 0.25}" r="${r * 0.85}" fill="black"/></mask>` +
    circle(x, y, r * 1.6, fill, 'opacity="0.08"') + circle(x, y, r, fill, `mask="url(#${id})"`);
}
function star(x, y, r = 8, fill = C.star) {
  const pts = [];
  for (let i = 0; i < 8; i++) { const a = Math.PI / 4 * i - Math.PI / 2, rr = i % 2 ? r * 0.38 : r; pts.push(`${f(x + rr * Math.cos(a))},${f(y + rr * Math.sin(a))}`); }
  return `<polygon points="${pts.join(' ')}" fill="${fill}" stroke="${fill}" stroke-width="1.5" stroke-linejoin="round"/>`;
}
/** Ambiance de la scène en cours : ciel et lumière du soir, feuillages d'automne. */
let AMB = {}, MIROIR = false;
function skyGrad(top, bottom, y0 = 0, y1 = H) {
  if (AMB.soir) { top = '#F0A877'; bottom = '#FCE6C4'; }
  const id = uid();
  return `<defs><linearGradient id="${id}" x1="0" y1="${y0}" x2="0" y2="${y1}" gradientUnits="userSpaceOnUse"><stop offset="0" stop-color="${top}"/><stop offset="1" stop-color="${bottom}"/></linearGradient></defs>` + rect(0, 0, W, H, `url(#${id})`);
}
/** Silhouette lointaine d'une ville, pâlie par l'air (perspective atmosphérique). */
function skyline(y, o = {}) {
  const r = rng(o.seed || 7), sky = o.sky || '#DDEEF4', col = mix(o.col || '#C9B79A', sky, o.haze ?? 0.55);
  let s = '', x = -20;
  while (x < W + 20) {
    const w = 40 + r() * 70, hh = 26 + r() * (o.tall || 60);
    s += rect(x, y - hh, w + 2, hh + 2, col, 3);
    if (o.style !== 'tempere' && r() < 0.12) s += rect(x + w / 2 - 5, y - hh - 60, 10, 62, col, 3) + pathd(`M${x + w / 2 - 7},${y - hh - 58} L${x + w / 2},${y - hh - 74} L${x + w / 2 + 7},${y - hh - 58} Z`, col);
    if (o.style !== 'tempere' && r() < 0.1) s += pathd(`M${x + 6},${y - hh} Q${x + w / 2},${y - hh - w * 0.7} ${x + w - 6},${y - hh} Z`, col);
    if (o.style === 'tempere' && r() < 0.6) s += pathd(`M${x - 2},${y - hh} L${x + w / 2},${y - hh - 22 - r() * 12} L${x + w + 2},${y - hh} Z`, shade(col, 0.95));
    if (o.style === 'tempere' && r() < 0.3) s += circle(x + w * 0.3, y - hh - 10, 18 + r() * 10, mix('#5F8F52', sky, (o.haze ?? 0.55) + 0.05));
    x += w + (r() < 0.25 ? 10 + r() * 30 : 0);
  }
  if (o.trees) for (let i = 0; i < o.trees; i++) {
    const tx = r() * W;
    s += o.style === 'tempere' ? tree(tx, y + 2, 50 + r() * 30, { haze: (o.haze ?? 0.55) + 0.05, sky, seed: i * 11 + 3 }) : palm(tx, y + 2, 50 + r() * 30, { haze: (o.haze ?? 0.55) + 0.05, sky, seed: i * 11 + 3, dates: false });
  }
  return s;
}
/** Collines ou dunes lointaines. */
function hills(y, amp, col, seed = 3) {
  const r = rng(seed);
  let d = `M0,${H} L0,${y}`;
  let x = 0;
  while (x < W) { const w = 160 + r() * 220; d += ` Q${x + w / 2},${y - amp * (0.5 + r())} ${x + w},${y + (r() - 0.5) * amp * 0.4}`; x += w; }
  return pathd(d + ` L${W},${H} Z`, col);
}

/** Maison au toit plat (Médine), en façade ; base y, avec parapet, fenêtres en arc ou moucharabieh, porte. */
function houseMed(x, y, w, h, color, o = {}) {
  const r = rng(o.seed ?? Math.round(x + w));
  let s = rect(x, y - h, w, h, color, 4) + rect(x - 3, y - h - 8, w + 6, 12, shade(color, 1.06), 3) + rect(x, y - h + 4, w, 4, shade(color, 0.88));
  s += rect(x + w - 10, y - h, 10, h, shade(color, 0.9));
  const floors = Math.max(1, Math.round(h / 120));
  const fh = h / floors;
  for (let k = 0; k < floors; k++) {
    const fy = y - h + k * fh;
    const n = Math.max(1, Math.floor((w - 30) / 60));
    for (let i = 0; i < n; i++) {
      const ww = Math.min(32, fh * 0.28), wx = x + (i + 0.5) * w / n - ww / 2;
      if (o.mash && k === 0 && i === Math.floor(n / 2)) s += mashrabiya(wx - 8, fy + 26, ww + 16, fh * 0.5);
      else s += archWindow(wx, fy + 24, ww, fh * 0.45, '#B8D7E3', shade(color, 1.12));
    }
    if (k < floors - 1) s += rect(x, fy + fh - 4, w, 4, shade(color, 0.92));
  }
  if (o.door) {
    const dw = 40, dx = x + (o.doorX ?? 0.5) * w - dw / 2;
    s += pathd(`M${dx - 5},${y} V${y - 58} A${dw / 2 + 5},${dw / 2 + 5} 0 0 1 ${dx + dw + 5},${y - 58} V${y} Z`, shade(color, 0.85));
    s += pathd(`M${dx},${y} V${y - 58} A${dw / 2},${dw / 2} 0 0 1 ${dx + dw},${y - 58} V${y} Z`, '#7A4E2D');
    s += line(dx + dw / 2, y - 76, dx + dw / 2, y, '#5E3B22', 2) + circle(dx + dw / 2 - 6, y - 32, 2, R.brass) + rect(dx - 8, y - 4, dw + 16, 5, shade(color, 0.8), 2);
  }
  if (o.ac) s += rect(x + w * 0.18, y - h + fh * 0.7, 30, 22, '#E6E6E2', 3) + line(x + w * 0.18 + 4, y - h + fh * 0.7 + 6, x + w * 0.18 + 26, y - h + fh * 0.7 + 6, '#A8A8A4', 1.5) + line(x + w * 0.18 + 4, y - h + fh * 0.7 + 12, x + w * 0.18 + 26, y - h + fh * 0.7 + 12, '#A8A8A4', 1.5);
  if (r() < 0.5) s += rect(x + w * 0.62, y - h + fh * 0.64, 20, 24, shade(color, 0.92), 2);
  return s;
}
/** Maison des pays tempérés : toit de tuiles en pente, cheminée, fenêtres à croisillons et volets, porte et marches. */
function houseTemp(x, y, w, h, color, o = {}) {
  const roof = o.roof || '#9E4B36', r = rng(o.seed ?? Math.round(x * 3 + w));
  let s = '';
  if (o.chimney !== false) s += rect(x + w * 0.7, y - h - 46, 22, 40, shade(roof, 0.8), 2) + rect(x + w * 0.7 - 3, y - h - 50, 28, 7, shade(roof, 0.7), 2);
  s += pathd(`M${x - 10},${y - h + 2} L${x + 14},${y - h - 38} H${x + w - 14} L${x + w + 10},${y - h + 2} Z`, roof);
  for (let i = 1; i < 4; i++) s += line(x - 10 + i * 6, y - h + 2 - i * 10, x + w + 10 - i * 6, y - h + 2 - i * 10, shade(roof, 0.82), 1.5);
  s += rect(x, y - h, w, h, color, 2) + rect(x + w - 8, y - h, 8, h, shade(color, 0.9)) + rect(x, y - 12, w, 12, shade(color, 0.85));
  const floors = Math.max(1, Math.round(h / 110)), fh = (h - 12) / floors;
  const shutter = o.shutter ?? pick(['#5D7A8C', '#7A8B5E', '#8C6A4A', null], Math.floor(r() * 4));
  for (let k = 0; k < floors; k++) {
    const n = Math.max(1, Math.floor((w - 20) / 70));
    for (let i = 0; i < n; i++) {
      const ww = 30, wh = fh * 0.5, wx = x + (i + 0.5) * w / n - ww / 2, wy = y - h + k * fh + fh * 0.22;
      if (o.door && k === floors - 1 && i === Math.floor(n / 2)) continue;
      s += squareWindow(wx, wy, ww, wh, { shutter, flowers: k === 0 && r() < 0.4 ? 1 + Math.floor(r() * 3) : 0 });
    }
  }
  if (o.door) {
    const dw = 36, dx = x + w / 2 - dw / 2;
    s += rect(dx - 5, y - 82, dw + 10, 72, shade(color, 1.08), 3) + rect(dx, y - 78, dw, 68, o.doorCol || '#4E6B7A', 3) + rect(dx + 5, y - 72, dw - 10, 24, shade(o.doorCol || '#4E6B7A', 1.2), 2) +
      circle(dx + dw - 8, y - 42, 2.2, R.brass) + rect(dx - 10, y - 10, dw + 20, 6, '#B9B4AA', 2) + rect(dx - 16, y - 5, dw + 32, 6, '#A8A399', 2);
  }
  return s;
}
function lamppost(x, y, h = 240, o = {}) {
  const c = o.col || '#3E4448';
  return rect(x - 9, y - 18, 18, 18, c, 3) + rect(x - 4, y - h, 8, h, c, 3) + pathd(`M${x},${y - h + 6} Q${x},${y - h - 26} ${x + 34},${y - h - 26}`, 'none', stroke(c, 6)) +
    pathd(`M${x + 22},${y - h - 26} h26 l-6,14 h-14 z`, c) + ellipse(x + 35, y - h - 11, 8, 3, '#FFF3C4');
}

function desk3(cam, X, Z, w = 110, d = 55, col = AMB.table || '#C9A27A', leg = '#6E6A66') {
  const Y = 72;
  let s = '';
  for (const [lx, lz] of [[X - w / 2 + 6, Z + d - 6], [X + w / 2 - 6, Z + d - 6]]) s += box(cam, lx - 2, lx + 2, 0, Y, lz - 2, lz + 2, leg);
  s += box(cam, X - w / 2 + 4, X + w / 2 - 4, Y - 26, Y - 4, Z + 4, Z + d - 4, shade(col, 0.78));
  for (const [lx, lz] of [[X - w / 2 + 6, Z + 6], [X + w / 2 - 6, Z + 6]]) s += box(cam, lx - 2, lx + 2, 0, Y, lz - 2, lz + 2, leg);
  s += box(cam, X - w / 2, X + w / 2, Y - 4, Y, Z, Z + d, col, { top: shade(col, 1.06) });
  return s;
}
/** Chaise vue de dos (le dossier vers le spectateur) en deux temps : le siège sous la personne, le dossier devant elle. */
function chairSeat(cam, X, Z, col = '#8A6A4A', leg = '#5E5A56') {
  let s = '';
  for (const [lx, lz] of [[X - 18, Z + 34], [X + 18, Z + 34], [X - 18, Z + 2], [X + 18, Z + 2]]) s += box(cam, lx - 1.5, lx + 1.5, 0, 44, lz - 1.5, lz + 1.5, leg);
  return s + box(cam, X - 21, X + 21, 41, 45, Z, Z + 38, col);
}
function chairBack(cam, X, Z, col = '#8A6A4A', leg = '#5E5A56') {
  return box(cam, X - 19, X - 16, 44, 86, Z, Z + 3, leg) + box(cam, X + 16, X + 19, 44, 86, Z, Z + 3, leg) + box(cam, X - 20, X + 20, 60, 84, Z, Z + 3, col);
}
function chair3(cam, X, Z, col = '#8A6A4A', leg = '#5E5A56', backAway = true) {
  // Siège à 44 cm ; dossier du côté du spectateur (backAway = false) ou vers le fond.
  let s = '';
  const zb = backAway ? Z + 36 : Z;
  for (const [lx, lz] of [[X - 18, Z + 34], [X + 18, Z + 34], [X - 18, Z + 2], [X + 18, Z + 2]]) s += box(cam, lx - 1.5, lx + 1.5, 0, 44, lz - 1.5, lz + 1.5, leg);
  if (backAway) s += box(cam, X - 20, X + 20, 52, 84, zb - 4, zb, col);
  s += box(cam, X - 21, X + 21, 41, 45, Z, Z + 38, col);
  if (!backAway) { s += box(cam, X - 19, X - 16, 44, 86, zb, zb + 3, leg) + box(cam, X + 16, X + 19, 44, 86, zb, zb + 3, leg) + box(cam, X - 20, X + 20, 58, 84, zb, zb + 3, col); }
  return s;
}
function book(x, y, color = R.bookGreen, w = 46, h = 12) {
  return rect(x, y - h, w, h, color, 3) + rect(x + 3, y - h + 2, w - 6, 3, '#F4EFE4', 1.5);
}
function booksFace(x0, y0, x1, y1, rows = 4, seed = 1) {
  const r = rng(seed), colors = [R.bookBrown, R.bookGreen, R.bookBlue, R.bookRed, R.navy, R.beige, R.maroon, '#C9A043', '#4A5D50'];
  let s = '';
  const rh = (y1 - y0) / rows;
  for (let k = 0; k < rows; k++) {
    const by = y0 + (k + 1) * rh;
    s += rect(x0, by - 5, x1 - x0, 5, shade(C.woodDeep, 0.85));
    let bx = x0 + 4;
    while (bx < x1 - 8) {
      const bw = Math.max(3, rh * (0.1 + r() * 0.12)), bh = rh * (0.6 + r() * 0.28);
      if (bx + bw > x1 - 4) break;
      const tilt = r() < 0.06;
      s += rect(bx, by - 5 - bh, bw, bh, colors[Math.floor(r() * colors.length)], 1.5, tilt ? `transform="rotate(-8 ${f(bx)} ${f(by - 5)})"` : '');
      bx += bw + 1 + (r() < 0.1 ? rh * 0.3 : 0);
    }
  }
  return s;
}
const TABLEAUX = {
  vert: { fond: C.board, cadre: C.boardFrame, traits: ['#FFFFFF'], force: 0.5 },
  ardoise: { fond: '#3B4248', cadre: '#6B4F38', traits: ['#FFFFFF', '#F2D27A'], force: 0.55 },
  blanc: { fond: '#FBFCFC', cadre: '#B4BAC1', traits: ['#3D72A8', '#3D72A8', '#C9473D'], force: 0.75 },
};
function blackboard(x, y, w = 380, h = 160, sorte = 'vert') {
  const t = TABLEAUX[sorte];
  let s = rect(x - 10, y - 10, w + 20, h + 20, t.cadre, 8) + rect(x, y, w, h, t.fond, 4) + rect(x, y, w, h * 0.5, '#FFFFFF', 4, 'opacity="0.04"');
  // Lignes d'écriture (sans vrai texte), de droite à gauche.
  [[34, 34, 230], [34, 64, 280], [34, 94, 190], [34, 124, 250]].forEach(([lx, ly, lw], i) => {
    // Scène en miroir : les lignes partent de l'autre bord, pour rester alignées à droite une fois retournées.
    const x0 = MIROIR ? x + lx : x + w - lx, d = MIROIR ? 1 : -1;
    if (ly < h - 20) s += pathd(`M${x0},${y + ly} q${d * lw * 0.25},-5 ${d * lw * 0.5},0 t${d * lw * 0.5},0`, 'none', stroke(pick(t.traits, i), 3, `opacity="${t.force}"`));
  });
  return s + rect(x - 4, y + h + 8, w + 8, 7, shade(t.cadre, 0.85), 3) + rect(x + 30, y + h + 4, 26, 5, '#FFFFFF', 2) + rect(x + 70, y + h + 4, 30, 6, '#5A7FA8', 2);
}
function clock(x, y, r = 22) {
  return circle(x, y, r + 3, '#3A3F44') + circle(x, y, r, C.white) + rect(x - 1.5, y - r + 6, 3, r - 6, C.ink, 1.5) + rect(x - 1.5, y - 1.5, r - 8, 3, C.ink, 1.5) + circle(x, y, 2.5, C.ink);
}
function frameOnWall(x, y, w = 120, h = 90, inner = '#CFE3EC') {
  return rect(x + 3, y + 4, w, h, '#000', 6, 'opacity="0.1"') + rect(x, y, w, h, C.woodDeep, 6) + rect(x + 8, y + 8, w - 16, h - 16, inner, 3) +
    pathd(`M${x + 10},${y + h - 10} l${(w - 20) * 0.35},-${(h - 20) * 0.55} l${(w - 20) * 0.25},${(h - 20) * 0.3} l${(w - 20) * 0.2},-${(h - 20) * 0.25} l${(w - 20) * 0.2},${(h - 20) * 0.5} z`, C.greenMid);
}
/** Une carte du monde, en taches de couleur. */
function worldMap(x, y, w = 150, h = 96) {
  // Dans une scène en miroir, la carte garde l'Afrique au milieu et les Amériques à gauche.
  const t = (cx, cy, rx, ry, c) => ellipse(x + (MIROIR ? 1 - cx : cx) * w, y + cy * h, rx * w, ry * h, c);
  return rect(x + 3, y + 4, w, h, '#000', 4, 'opacity="0.1"') + rect(x, y, w, h, '#F6F0E2', 4) + rect(x + 6, y + 6, w - 12, h - 12, '#BFDDEA', 2) +
    t(0.22, 0.34, 0.1, 0.13, '#9CC08A') + t(0.3, 0.66, 0.06, 0.16, '#E6C44E') + t(0.51, 0.3, 0.06, 0.09, '#E89A7A') + t(0.53, 0.58, 0.075, 0.17, '#D9A85C') +
    t(0.7, 0.34, 0.15, 0.14, '#9CC08A') + t(0.84, 0.7, 0.06, 0.08, '#E89A7A');
}
/** Un panneau d'étoiles à huit branches : le décor géométrique des mosquées et des écoles. */
function starPanel(x, y, w = 104, h = 104, c1 = '#2F6B4A', c2 = '#D8B45A') {
  let s = rect(x - 6, y - 6, w + 12, h + 12, '#9A6E47', 5) + rect(x, y, w, h, c1, 3);
  for (let i = 0; i < 2; i++) for (let j = 0; j < 2; j++) {
    const cx = x + (i + 0.5) * w / 2, cy = y + (j + 0.5) * h / 2, k = w * 0.15;
    s += rect(cx - k, cy - k, 2 * k, 2 * k, c2) + rect(cx - k, cy - k, 2 * k, 2 * k, c2, 0, `transform="rotate(45 ${f(cx)} ${f(cy)})"`) + circle(cx, cy, k * 0.62, c1);
  }
  return s;
}
/** Des lettres de couleur affichées au mur, sans texte : des carrés. */
function letterTiles(x, y, w = 150, h = 96) {
  const cols = ['#C9573E', '#3D72A8', '#E1A93A', '#5E8A4A', '#8A5E9A'];
  let s = rect(x, y, w, h, '#F6F0E2', 4), k = 0;
  for (let j = 0; j < 3; j++) for (let i = 0; i < 5; i++) s += rect(x + 9 + i * (w - 14) / 5, y + 9 + j * (h - 14) / 3, (w - 14) / 5 - 6, (h - 14) / 3 - 6, pick(cols, k++ * 2 + j), 3, 'opacity="0.85"');
  return s;
}
/** Une étagère de livres contre le mur du fond. */
function wallShelf(x, y, w, h, seed = 5) {
  return rect(x, y, w, h, '#7A5236', 5) + rect(x + 6, y + 6, w - 12, h - 12, '#9A6E47', 3) + booksFace(x + 6, y + 6, x + w - 6, y + h - 6, Math.round(h / 52), seed);
}
function roundMirror(x, y, r = 50) {
  return circle(x + 3, y + 4, r, '#000', 'opacity="0.1"') + circle(x, y, r, R.brass) + circle(x, y, r - 8, '#DCE9EE') + pathd(`M${x - r * 0.5},${y + r * 0.2} L${x + r * 0.2},${y - r * 0.5}`, 'none', stroke('#FFFFFF', 7, 'opacity="0.7"'));
}
function floorLamp(x, y, h = 190) {
  return ellipse(x, y, 26, 6, '#5E564C') + rect(x - 2.5, y - h + 30, 5, h - 30, '#5E564C') + pathd(`M${x - 34},${y - h + 48} L${x - 20},${y - h} H${x + 20} L${x + 34},${y - h + 48} Z`, '#F3E0B5') +
    ellipse(x, y - h + 48, 34, 6, '#FFF3C4');
}
function curtainWindow(x, y, w, h, o = {}) {
  const cc = o.curtain || '#B58B6A';
  let s = rect(x, y, w, h, C.white, 4) + rect(x + 8, y + 8, w - 16, h - 16, o.glass || '#CFE6F0', 2);
  s += pathd(`M${x + 8},${y + 8} h${(w - 16) * 0.5} l${-(w - 16) * 0.5},${(h - 16) * 0.5} z`, '#FFFFFF', 'opacity="0.3"');
  s += rect(x + w / 2 - 2, y + 8, 4, h - 16, C.white) + rect(x - 30, y - 16, w + 60, 6, '#6B5440', 3);
  for (const sd of [-1, 1]) {
    const cx = sd < 0 ? x - 22 : x + w + 22;
    s += pathd(`M${cx - 24},${y - 12} H${cx + 24} Q${cx + 10 * -sd},${y + h * 0.5} ${cx + 18},${y + h + 18} H${cx - 18} Q${cx - 10 * sd},${y + h * 0.5} ${cx - 24},${y - 12} Z`, cc);
    for (let i = -1; i <= 1; i++) s += line(cx + i * 10, y - 8, cx + i * 8, y + h + 14, shade(cc, 0.82), 2);
  }
  return s;
}
function teaSet(x, y, s = 1) {
  return g(pathd('M0,0 q2,-22 14,-22 h20 q12,0 14,22 z', R.brass) + pathd('M46,-16 q14,-4 16,-12', 'none', stroke(R.brass, 4)) + circle(24, -26, 5, R.brassDark) +
    pathd('M70,0 l2,-16 h10 l2,16 z', '#F4EFE4', 'opacity="0.95"') + pathd('M90,0 l2,-16 h10 l2,16 z', '#F4EFE4', 'opacity="0.95"') + rect(70, -14, 14, 5, '#B5532E', 1, 'opacity="0.7"'), `translate(${x},${y}) scale(${s})`);
}
function dish(x, y, w = 90) {
  return ellipse(x, y, w / 2, w * 0.13, '#F4EFE4') + ellipse(x, y - 4, w / 2 - 6, w * 0.1, '#E6DDCC') + ellipse(x, y - 8, w / 2 - 14, w * 0.14, '#E8C27A') +
    ellipse(x - w * 0.12, y - w * 0.16, w * 0.1, w * 0.06, '#B5532E') + ellipse(x + w * 0.13, y - w * 0.14, w * 0.08, w * 0.05, R.leaf) + ellipse(x + w * 0.02, y - w * 0.2, w * 0.07, w * 0.05, '#9C4A2A');
}
function stallFront(x, y, w, s, stripes, seed) {
  // Étal du marché, vu de face, à l'échelle s (profondeur).
  const r = rng(seed), hh = 190 * s;
  let o = rect(x + 6 * s, y - hh, 10 * s, hh, C.woodDeep, 3) + rect(x + w - 16 * s, y - hh, 10 * s, hh, C.woodDeep, 3);
  o += rect(x - 6 * s, y - hh - 12 * s, w + 12 * s, 12 * s, shade(stripes[0], 0.8), 3);
  const n = 7;
  for (let i = 0; i < n; i++) o += pathd(`M${f(x - 6 * s + i * (w + 12 * s) / n)},${f(y - hh)} h${f((w + 12 * s) / n)} v${f(30 * s)} q${f(-(w + 12 * s) / n / 2)},${f(18 * s)} ${f(-(w + 12 * s) / n)},0 z`, stripes[i % 2]);
  o += rect(x, y - 84 * s, w, 84 * s, C.wood, 4) + rect(x, y - 90 * s, w, 12 * s, C.woodDeep, 3);
  for (let i = 0; i < 4; i++) o += line(x + 6 * s, y - (66 - i * 18) * s, x + w - 6 * s, y - (66 - i * 18) * s, shade(C.wood, 0.85), 1.5 * s);
  const fruit = [[R.orange, '#C96A12'], [R.apple, '#9E2A22'], [R.banana, '#C9A82E'], [R.lime, '#5E8A36'], [R.grape, '#4E2A58'], ['#E36B3E', '#B04A26']];
  const crates = Math.max(2, Math.round(w / (64 * s)));
  for (let c = 0; c < crates; c++) {
    const cx = x + 8 * s + c * (w - 16 * s) / crates, cw = (w - 16 * s) / crates - 6 * s, fr = fruit[Math.floor(r() * fruit.length)];
    o += rect(cx, y - 112 * s, cw, 24 * s, '#B88A58', 3) + line(cx + 3, y - 100 * s, cx + cw - 3, y - 100 * s, '#9C7044', 1.5 * s);
    for (let k = 0; k < 6; k++) o += circle(cx + cw * (0.15 + 0.14 * k), y - 114 * s - (k % 2) * 6 * s, 8 * s, k % 3 === 0 ? fr[1] : fr[0]);
  }
  return o;
}
function car(x, y, color = C.blue, s = 1) {
  const dk = shade(color, 0.78), lt = shade(color, 1.12);
  return g(ellipse(110, 2, 120, 9, '#000', 'opacity="0.18"') +
    pathd('M4,-26 q0,-28 26,-30 l52,-4 q22,-34 56,-36 h38 q30,0 50,34 l18,6 q22,4 22,30 v14 q0,8 -8,8 h-246 q-8,0 -8,-8 z', color) +
    pathd('M4,-14 h246 v8 q0,8 -8,8 h-230 q-8,0 -8,-8 z', dk) + pathd('M30,-54 l52,-4 q22,-34 56,-36 h38 q30,0 50,34', 'none', stroke(lt, 3)) +
    pathd('M90,-60 q16,-26 44,-28 h14 v28 z', '#A9CBDD') + pathd('M156,-88 h16 q24,0 38,28 h-54 z', '#A9CBDD') + rect(150, -88, 6, 30, dk) +
    line(150, -56, 150, -10, dk, 2) + line(210, -56, 212, -12, dk, 2) + rect(120, -48, 16, 4, dk, 2) + rect(180, -48, 16, 4, dk, 2) +
    rect(236, -40, 14, 9, '#F6E7B0', 3) + rect(4, -42, 10, 9, '#C9453D', 3) +
    circle(62, -10, 22, '#2B2B2E') + circle(62, -10, 11, '#B9BEC4') + circle(62, -10, 4, '#7E848A') +
    circle(196, -10, 22, '#2B2B2E') + circle(196, -10, 11, '#B9BEC4') + circle(196, -10, 4, '#7E848A'), `translate(${x},${y}) scale(${s})`);
}
function bicycle(x, y, color = R.awningBlue, s = 1) {
  const wheel = cx => circle(cx, -34, 32, 'none', stroke('#2B2B2E', 6)) + circle(cx, -34, 26, 'none', stroke('#9BA1A6', 1.2)) + circle(cx, -34, 4, '#7E848A') +
    [0, 45, 90, 135].map(a => line(cx + 26 * Math.cos(a * Math.PI / 180), -34 + 26 * Math.sin(a * Math.PI / 180), cx - 26 * Math.cos(a * Math.PI / 180), -34 - 26 * Math.sin(a * Math.PI / 180), '#B9BEC4', 1)).join('');
  return g(ellipse(55, 0, 80, 5, '#000', 'opacity="0.15"') + wheel(0) + wheel(110) +
    pathd('M0,-34 L40,-88 L84,-88 L110,-34 M40,-88 L52,-34 L84,-88 M52,-34 L0,-34', 'none', stroke(color, 6)) +
    rect(28, -104, 30, 8, '#2B2B2E', 4) + line(40, -88, 44, -100, '#2B2B2E', 4) + pathd('M84,-88 l-4,-16 h20', 'none', stroke('#2B2B2E', 4)) + circle(52, -34, 7, '#5E646A'), `translate(${x},${y}) scale(${s})`);
}
function watch(x, y) {
  return rect(x - 12, y - 44, 24, 88, '#3A3F44', 10) + circle(x, y, 26, '#B8BDC4') + circle(x, y, 19, C.white) + rect(x - 1.5, y - 14, 3, 14, C.ink, 1.5) + rect(x - 1.5, y - 1.5, 12, 3, C.ink, 1.5);
}
function cross(x, y, s = 34, color = R.crescentRed) { return rect(x - s / 2, y - s / 6, s, s / 3, color, 3) + rect(x - s / 6, y - s / 2, s / 3, s, color, 3); }
function suitcase(x, y, color = '#3E6B8A', s = 1) {
  return g(ellipse(45, 2, 50, 5, '#000', 'opacity="0.15"') + rect(0, -96, 90, 92, color, 10) + rect(60, -96, 30, 92, shade(color, 0.85), 10) + rect(30, -112, 30, 20, 'none', 6, stroke('#2B2B2E', 6)) +
    line(22, -90, 22, -10, shade(color, 0.75), 3) + line(68, -90, 68, -10, shade(color, 0.7), 3) + circle(14, -2, 6, '#2B2B2E') + circle(76, -2, 6, '#2B2B2E'), `translate(${x},${y}) scale(${s})`);
}
function plane(x, y, s = 1, color = C.white) {
  return g(pathd('M0,0 q0,-14 18,-14 h150 q30,0 46,14 q-16,14 -46,14 h-150 q-18,0 -18,-14 z', color) + pathd('M190,-6 q10,0 16,6 h-16 z', '#A9CBDD') +
    pathd('M70,-12 l40,-52 h22 l-24,52 z', shade(color, 0.92)) + pathd('M70,12 l40,52 h22 l-24,-52 z', color) + pathd('M6,-12 l12,-30 h14 l-6,30 z', '#3D72A8') +
    [40, 60, 80, 100, 120, 140].map(px => circle(px, -3, 2.5, '#8FB3C9')).join('') + rect(0, 4, 190, 3, '#3D72A8', 1.5), `translate(${x},${y}) scale(${s})`);
}
function wallet(x, y, s = 1) { return g(rect(0, -40, 70, 40, '#6B4A2E', 7) + rect(40, -30, 30, 18, '#8A6440', 5) + circle(50, -21, 3, R.brass), `translate(${x},${y}) scale(${s})`); }
function pot(x, y, s = 1) {
  return g(pathd('M0,0 q0,-46 46,-46 h20 q46,0 46,46 z', '#3A3F44') + pathd('M10,-10 q6,-26 30,-30', 'none', stroke('#5E646A', 3)) + rect(-10, -50, 132, 10, '#2E3236', 5) + rect(40, -62, 32, 12, '#2E3236', 6) +
    pathd('M30,-70 q-6,-16 4,-30 M60,-74 q-6,-18 6,-34 M90,-70 q-6,-14 4,-26', 'none', stroke('#FFFFFF', 3, 'opacity="0.5"')), `translate(${x},${y}) scale(${s})`);
}

// ---------------------------------------------------------------- personnages (sans visage)
const TOPS = { chemise: ['#DCE8F2', '#F2EFE8', '#C9B79C', '#8FA4BB', '#7E8C6A', '#E8DCCB', '#A9B8C9'],
  pull: ['#7A2E33', '#2F4A3A', '#6C6F75', '#3C4E6E', '#8A6A45', '#4E4A47'], veste: ['#3B3F47', '#4E3B2E', '#2E3B52', '#6A6458', '#555B52'],
  tshirt: ['#3D72A8', '#C9573E', '#5E8A4A', '#E3B341', '#6C6F75'] };
const PANTS = ['#2F3A4E', '#4A4A4F', '#8C7A5E', '#3B3530', '#5B6470', '#2B2D31'];
const THOBES = [R.thobe, '#ECE7DC', '#DCE6EE', '#D4CBBB', '#E6E3DC', '#C9C3B8'];
const WROBES = [R.abaya, R.navy, '#5B4636', '#3E4A3D', '#4B3B52'];
const VEILS = [R.abaya, R.beige, R.navy, '#6E5A4A', '#8A8F96'];
const SHOES = ['#2B2522', '#4A3426', '#1F1F22', '#5C4636'];

/** Tronc (épaules en haut, ourlet en bas), épaules arrondies. */
function torsoD(top, bot, wt, wb) {
  return `M${-wt + 12},${top} Q${-wt - 1},${top + 1} ${-wt - 3},${top + 16} L${-wb},${bot - 6} Q${-wb},${bot} ${-wb + 6},${bot} H${wb - 6} Q${wb},${bot} ${wb},${bot - 6} L${wt + 3},${top + 16} Q${wt + 1},${top + 1} ${wt - 12},${top} Q0,${top - 7} ${-wt + 12},${top} Z`;
}
/** Une forme et son ombre propre (lumière venant de la gauche de l'écran). */
function shaded(d, fill, side, k = 0.86) {
  const id = uid();
  return pathd(d, fill) + `<clipPath id="${id}"><path d="${d}"/></clipPath>` + rect(side > 0 ? 14 : -114, -420, 100, 440, shade(fill, k), 0, `clip-path="url(#${id})"`);
}
function arm(sx, sy, cx, cy, ex, ey, sleeve, cuff, skin, w = 18) {
  const dx = ex - cx, dy = ey - cy, L = Math.hypot(dx, dy) || 1, ux = dx / L, uy = dy / L;
  let s = pathd(`M${sx},${sy} Q${cx},${cy} ${ex},${ey}`, 'none', stroke(sleeve, w));
  if (cuff) s += circle(ex, ey, w / 2 + 0.4, cuff);
  if (skin) s += ellipse(ex + ux * 8, ey + uy * 8, 8, 9, skin);
  return s;
}
/** Tête d'homme (unités de l'ancienne tête de rayon 34, centre en 0, réduite à l'affichage). */
function headMan(hat, skin, hair, back, rouge) {
  let s = ellipse(-31, 4, 6, 10, shade(skin, 0.9)) + ellipse(31, 4, 6, 10, shade(skin, 0.9));
  s += circle(0, 0, 34, skin);
  if (!back) s += pathd('M8,-30 Q30,-22 32,6 Q30,26 14,32 Q30,8 8,-30 Z', shade(skin, 0.93));
  if (hat === 'keffieh') {
    const kc = C.white;
    if (back) {
      s += pathd('M-42,-6 Q-44,-46 0,-46 Q44,-46 42,-6 L50,84 Q0,100 -50,84 Z', kc) + pathd('M-42,-6 Q-44,-46 0,-46 Q44,-46 42,-6 L50,84 Q0,100 -50,84 Z', 'none', stroke(C.grey, 2.5));
      s += pathd('M-8,-30 Q-14,40 -20,90 M14,-28 Q18,40 22,90', 'none', stroke('#DAD6CE', 2.5));
      if (rouge) s += pathd('M-36,-26 q36,-22 72,0', 'none', stroke('#C9575B', 5, 'stroke-dasharray="7 6"'));
      s += ellipse(0, -30, 38, 10, 'none', stroke('#1F1F22', 7));
    } else {
      s += pathd('M-44,56 q-14,-60 -4,-84 q14,-36 48,-36 q34,0 48,36 q10,24 -4,84 l-14,0 q4,-44 -6,-58 q-10,-16 -24,-16 q-14,0 -24,16 q-10,14 -6,58 z', kc);
      s += pathd('M-44,56 q-14,-60 -4,-84 q14,-36 48,-36 q34,0 48,36 q10,24 -4,84', 'none', stroke(C.grey, 2.5));
      s += pathd('M-30,-20 q-8,30 -14,70 M30,-20 q8,30 14,70', 'none', stroke('#DAD6CE', 2));
      if (rouge) s += pathd('M-36,-26 q36,-22 72,0', 'none', stroke('#C9575B', 5, 'stroke-dasharray="7 6"'));
      s += ellipse(0, -30, 36, 9, 'none', stroke('#1F1F22', 7));
    }
    return s;
  }
  if (back) {
    s += pathd('M-32,6 Q-36,-42 0,-42 Q36,-42 32,6 Q31,20 20,25 Q0,30 -20,25 Q-31,20 -32,6 Z', hair);
    s += pathd('M-20,-28 Q0,-36 20,-28', 'none', stroke(shade(hair, 1.35), 2.5, 'opacity="0.6"'));
  } else {
    s += pathd('M-35,4 Q-38,-40 0,-41 Q38,-40 35,4 Q33,-14 22,-20 Q0,-26 -22,-20 Q-33,-14 -35,4 Z', hair);
    s += pathd('M-34,2 q2,10 4,14 l3,-16 z M34,2 q-2,10 -4,14 l-3,-16 z', hair);
  }
  if (hat === 'calotte') {
    s += pathd('M-34,-8 Q-34,-40 0,-40 Q34,-40 34,-8 Q0,-15 -34,-8 Z', '#F6F4EE') + pathd('M-34,-8 Q0,-15 34,-8', 'none', stroke('#D9D4C8', 3));
    for (let i = -2; i <= 2; i++) s += circle(i * 11, -24 - Math.abs(i) * -1, 1.6, '#DAD5C9');
  }
  return s;
}
/** Voile (hijab) : couvre la tête et retombe sur les épaules ; de face on voit l'ovale du visage, sans traits. */
function headWoman(veil, skin, back) {
  const dk = shade(veil, 0.82), lt = shade(veil, 1.18);
  if (back) {
    let s = pathd('M-41,0 Q-43,-44 0,-44 Q43,-44 41,0 Q50,60 60,122 Q0,142 -60,122 Q-50,60 -41,0 Z', veil);
    s += pathd('M0,-36 Q-6,40 -4,128 M-24,-26 Q-34,40 -40,120 M24,-26 Q32,40 40,120', 'none', stroke(dk, 2.5, 'opacity="0.7"'));
    s += pathd('M-30,-30 Q0,-44 30,-30', 'none', stroke(lt, 3, 'opacity="0.45"'));
    return s;
  }
  let s = pathd('M-48,38 Q-62,90 -60,120 Q0,140 60,120 Q62,90 48,38 Z', veil);
  s += pathd('M-44,56 Q-50,-44 0,-46 Q50,-44 44,56 Q36,74 0,78 Q-36,74 -44,56 Z', veil);
  s += ellipse(0, 4, 24, 29, skin);
  s += pathd('M-25,2 Q-24,-30 0,-31 Q24,-30 25,2', 'none', stroke(dk, 3));
  s += pathd('M-28,44 Q0,64 28,44', 'none', stroke(dk, 2.5)) + pathd('M-40,70 Q0,94 40,70', 'none', stroke(dk, 2, 'opacity="0.6"'));
  s += pathd('M-38,-26 Q-20,-44 6,-42', 'none', stroke(lt, 3, 'opacity="0.5"'));
  return s;
}

/**
 * Un personnage. (x, y) = pieds au sol. opt : skin, scale, arm, flip, seated (« sol » : en tailleur, « chaise »),
 * back (de dos), tenue, hat, robe, veil, seed.
 */
function person(kind, x, y, opt = {}) {
  const child = kind === 'g' || kind === 'j';
  const s = (opt.scale || 1) * (child ? 0.74 : 1);
  const female = kind === 'f' || kind === 'j';
  const k = opt.skin ?? 0, seed = opt.seed ?? k;
  const skin = SKIN[k % SKIN.length];
  const back = !!opt.back;
  const flip = !!opt.flip;
  const side = flip ? -1 : 1; // côté de l'ombre dans le repère du dessin (toujours à droite à l'écran)
  const tenue = opt.tenue || (female ? (kind === 'j' ? 'robe' : 'abaya') : 'thobe');
  const hair = kind === 'v' ? '#CFCAC0' : pick(HAIR, seed + 2);
  const shoe = pick(SHOES, seed);
  const seated = opt.seated; // 'sol' | 'chaise' | undefined
  const lift = seated === 'sol' ? 82 : seated === 'chaise' ? 32 : 0; // le haut du corps descend quand on s'assied
  let top, bottom, sleeve, cuff;
  let out = ellipse(0, 2, seated === 'sol' ? 74 : 54, 10, '#000', 'opacity="0.13"');
  let upper = '', lower = '';

  // --- Bas du corps (debout) et vêtement du haut.
  if (tenue === 'thobe' || tenue === 'abaya' || tenue === 'robe') {
    const col = opt.robe || (female ? pick(WROBES, seed) : pick(THOBES, seed));
    const wb = tenue === 'thobe' ? 40 : 50;
    const robeD = torsoD(-188, seated ? -100 : -6, 42, seated ? 36 : wb);
    sleeve = shade(col, 0.95); cuff = tenue === 'thobe' ? shade(col, 0.9) : shade(col, 0.82);
    if (!seated) lower += ellipse(-15, -4, 14, 6, tenue === 'thobe' && seed % 2 ? '#7A5A3E' : shoe) + ellipse(15, -4, 14, 6, tenue === 'thobe' && seed % 2 ? '#7A5A3E' : shoe);
    upper += shaded(robeD, col, side);
    if (col === R.thobe || col === '#ECE7DC' || col === '#E6E3DC') upper += pathd(robeD, 'none', stroke(shade(col, 0.82), 2));
    if (tenue === 'thobe') {
      if (!back) {
        upper += pathd('M-14,-194 Q0,-184 14,-194 L14,-189 Q0,-178 -14,-189 Z', shade(col, 0.88));
        upper += rect(-3, -186, 6, 66, shade(col, 0.92), 2);
        for (let i = 0; i < 4; i++) upper += circle(0, -178 + i * 15, 1.8, shade(col, 0.7));
        upper += rect(18, -168, 16, 3, shade(col, 0.85), 1.5);
      } else upper += pathd('M-14,-192 Q0,-186 14,-192', 'none', stroke(shade(col, 0.85), 3)) + pathd('M-34,-150 Q0,-142 34,-150', 'none', stroke(shade(col, 0.9), 2));
      if (!seated) upper += pathd('M-36,-20 Q0,-14 36,-20', 'none', stroke(shade(col, 0.9), 2));
    } else if (!back) {
      upper += line(0, -186, 0, seated ? -104 : -10, shade(col, 0.75), 2) + pathd('M-40,-120 Q0,-112 40,-120', 'none', stroke(shade(col, 0.88), 2, 'opacity="0.6"'));
    }
    if (seated === 'sol') lower += pathd('M-70,-4 Q-74,-34 -40,-38 H40 Q74,-34 70,-4 Q0,10 -70,-4 Z', col) + pathd('M-70,-4 Q0,10 70,-4', 'none', stroke(shade(col, 0.8), 2)) +
      ellipse(-26, -2, 12, 6, shoe) + ellipse(30, -3, 12, 6, shoe);
    if (seated === 'chaise') lower += (rect(-40, -88, 80, 44, col, 14) + rect(-30, -54, 22, 48, shade(col, 0.92), 6) + rect(8, -54, 22, 48, shade(col, 0.85), 6) + ellipse(-19, -5, 15, 6, shoe) + ellipse(19, -5, 15, 6, shoe));
  } else if (tenue === 'tunique') {
    const topC = opt.robe || pick(WROBES.concat(['#6B5A4A', '#4E5A66']), seed + 1), skirt = pick(['#2A2A2E', '#3B3530', '#283B5B', '#4A4A4F'], seed);
    sleeve = shade(topC, 0.95); cuff = shade(topC, 0.82);
    if (!seated) lower += ellipse(-15, -4, 14, 6, shoe) + ellipse(15, -4, 14, 6, shoe) + shaded(torsoD(-110, -6, 34, 50), skirt, side) + pathd('M-14,-90 Q-18,-50 -22,-10 M14,-90 Q18,-50 22,-10', 'none', stroke(shade(skirt, 0.8), 2));
    upper += shaded(torsoD(-188, seated ? -96 : -72, 41, 46), topC, side);
    upper += pathd('M-44,-80 Q0,-72 44,-80', 'none', stroke(shade(topC, 0.8), 2.5));
    if (!back) upper += pathd('M-10,-188 L0,-164 L10,-188', 'none', stroke(shade(topC, 0.78), 2));
    if (seated === 'sol') lower += pathd('M-70,-4 Q-74,-34 -40,-38 H40 Q74,-34 70,-4 Q0,10 -70,-4 Z', skirt) + ellipse(-26, -2, 12, 6, shoe) + ellipse(30, -3, 12, 6, shoe);
    if (seated === 'chaise') lower += (rect(-40, -88, 80, 44, skirt, 14) + rect(-30, -54, 22, 48, shade(skirt, 0.92), 6) + rect(8, -54, 22, 48, shade(skirt, 0.85), 6) + ellipse(-19, -5, 15, 6, shoe) + ellipse(19, -5, 15, 6, shoe));
  } else {
    // Chemise, pull, veste, t-shirt : pantalon, ceinture, chaussures.
    const pants = pick(PANTS, seed + 3);
    const shirt = pick(TOPS.chemise, seed + 1);
    const topC = opt.robe || pick(TOPS[tenue] || TOPS.chemise, seed);
    if (!seated) {
      lower += shaded('M-32,-104 H32 L29,-12 Q29,-8 25,-8 H7 Q3,-8 3,-12 L0,-74 L-3,-12 Q-3,-8 -7,-8 H-25 Q-29,-8 -29,-12 Z', pants, side, 0.82);
      lower += line(-16, -96, -16, -12, shade(pants, 1.15), 1.5, 'opacity="0.6"') + line(16, -96, 16, -12, shade(pants, 0.85), 1.5);
      lower += pathd('M-31,-6 Q-31,-14 -18,-14 H-2 V-2 H-29 Q-33,-2 -31,-6 Z', shoe) + pathd('M31,-6 Q31,-14 18,-14 H2 V-2 H29 Q33,-2 31,-6 Z', shoe);
    } else if (seated === 'sol') {
      lower += pathd('M-70,-4 Q-74,-34 -40,-38 H40 Q74,-34 70,-4 Q0,10 -70,-4 Z', pants) + pathd('M-6,-34 Q0,-14 6,-34', 'none', stroke(shade(pants, 0.8), 2)) +
        ellipse(-30, -3, 13, 6, shoe) + ellipse(32, -4, 13, 6, shoe);
    } else lower += (rect(-40, -88, 80, 44, pants, 14) + rect(-30, -54, 22, 48, shade(pants, 0.92), 6) + rect(8, -54, 22, 48, shade(pants, 0.85), 6) + ellipse(-19, -5, 15, 6, shoe) + ellipse(19, -5, 15, 6, shoe));
    const hemY = tenue === 'veste' ? -86 : tenue === 'pull' ? -96 : -100;
    if (tenue === 'chemise' || tenue === 'tshirt') {
      upper += shaded(torsoD(-188, hemY, 41, 34), topC, side);
      upper += rect(-34, -106, 68, 8, '#3A2A20', 3) + (back ? '' : rect(-6, -107, 12, 10, '#B9A36A', 2) + rect(-3, -105, 6, 6, '#3A2A20', 1));
      if (tenue === 'chemise' && !back) {
        upper += pathd('M-13,-195 L-2,-178 L-16,-176 Z', shade(topC, 1.08)) + pathd('M13,-195 L2,-178 L16,-176 Z', shade(topC, 0.96));
        upper += line(0, -180, 0, -108, shade(topC, 0.8), 1.6);
        for (let i = 0; i < 5; i++) upper += circle(-0.5, -172 + i * 14, 1.6, shade(topC, 0.65));
        upper += rect(-30, -168, 15, 14, 'none', 2, stroke(shade(topC, 0.8), 1.6));
      }
      if (tenue === 'chemise' && back) upper += pathd('M-38,-164 Q0,-158 38,-164', 'none', stroke(shade(topC, 0.85), 1.8)) + pathd('M-12,-193 Q0,-188 12,-193', 'none', stroke(shade(topC, 0.82), 4));
      if (tenue === 'tshirt' && !back) upper += pathd('M-12,-193 Q0,-180 12,-193', 'none', stroke(shade(topC, 0.8), 3));
      sleeve = shade(topC, 0.96); cuff = tenue === 'chemise' ? shade(topC, 1.06) : null;
    } else if (tenue === 'pull') {
      upper += shaded(torsoD(-188, hemY, 41, 35), topC, side);
      upper += rect(-35, hemY - 9, 70, 9, shade(topC, 0.82), 3);
      for (let i = -30; i <= 30; i += 5) upper += line(i, hemY - 8, i, hemY - 1, shade(topC, 0.7), 1);
      if (!back) upper += pathd('M-14,-194 Q0,-176 14,-194', 'none', stroke(shade(topC, 0.8), 4)) + pathd('M-12,-195 L-3,-182 L-14,-182 Z', shirt) + pathd('M12,-195 L3,-182 L14,-182 Z', shade(shirt, 0.95));
      else upper += pathd('M-14,-194 Q0,-188 14,-194', 'none', stroke(shade(topC, 0.8), 4));
      sleeve = shade(topC, 0.96); cuff = shade(topC, 0.8);
    } else {
      // Veste ouverte sur une chemise.
      upper += shaded(torsoD(-188, hemY, 42, 37), topC, side);
      if (!back) {
        upper += pathd('M-14,-194 L0,-140 L14,-194 Z', shirt) + pathd('M-9,-194 L-1,-180 L-12,-180 Z', shade(shirt, 1.05)) + pathd('M9,-194 L1,-180 L12,-180 Z', shade(shirt, 0.95));
        upper += pathd('M-16,-194 L-2,-138 L-10,-132 L-24,-170 Z', shade(topC, 0.82)) + pathd('M16,-194 L2,-138 L10,-132 L24,-170 Z', shade(topC, 0.78));
        upper += line(0, -138, 0, hemY, shade(topC, 0.7), 1.6) + circle(4, -126, 2.2, shade(topC, 0.6)) + circle(4, -108, 2.2, shade(topC, 0.6));
        upper += rect(-34, -112, 18, 3, shade(topC, 0.75), 1.5) + rect(16, -112, 18, 3, shade(topC, 0.72), 1.5) + rect(-32, -160, 14, 3, shade(topC, 0.75), 1.5);
      } else upper += line(0, -186, 0, hemY, shade(topC, 0.8), 1.6) + pathd('M-14,-194 Q0,-188 14,-194', 'none', stroke(shade(topC, 0.8), 4));
      sleeve = shade(topC, 0.96); cuff = shirt;
    }
  }
  // Cou.
  const neck = rect(-10, -206, 20, 22, shade(skin, 0.9), 7);

  // --- Bras.
  const a = opt.arm || (kind === 'prof' ? 'book' : 'down');
  let arms = '';
  const sw = 18;
  if (back && seated === 'chaise') {
    arms += arm(-38, -180, -50, -150, -42, -126, sleeve, null, null, sw) + arm(38, -180, 50, -150, 42, -126, sleeve, null, null, sw);
    if (a === 'up') arms = arm(-38, -180, -50, -150, -42, -126, sleeve, null, null, sw) + arm(38, -182, 58, -210, 60, -262, sleeve, cuff, skin, sw);
  } else if (a === 'up') {
    arms += arm(-38, -180, -54, -142, -50, -106, sleeve, cuff, skin, sw) + arm(38, -182, 62, -206, 64, -254, sleeve, cuff, skin, sw);
  } else if (a === 'point') {
    arms += arm(-38, -180, -54, -142, -50, -106, sleeve, cuff, skin, sw) + arm(38, -180, 62, -160, 96, -166, sleeve, cuff, skin, sw);
  } else if (a === 'book' && !back) {
    arms += arm(-38, -178, -52, -140, -24, -128, sleeve, cuff, null, sw) + arm(38, -178, 52, -140, 24, -128, sleeve, cuff, null, sw);
    arms += rect(-32, -152, 64, 40, R.bookBrown, 4) + rect(-30, -150, 60, 4, '#F4EFE4', 2) + rect(-2, -152, 4, 40, shade(R.bookBrown, 0.75), 2) + ellipse(-24, -126, 9, 8, skin) + ellipse(24, -126, 9, 8, skin);
  } else if (seated === 'sol') {
    arms += arm(-38, -180, -56, -140, -46, -112, sleeve, cuff, skin, sw) + arm(38, -180, 56, -140, 46, -112, sleeve, cuff, skin, sw);
  } else {
    arms += arm(-38, -180, -54, -142, -50, -106, sleeve, cuff, skin, sw) + arm(38, -180, 54, -142, 50, -106, sleeve, cuff, skin, sw);
  }
  // Manches courtes du t-shirt : l'avant-bras est nu.
  if (tenue === 'tshirt') arms = arms.replace(new RegExp(`stroke="${sleeve}"`, 'g'), `stroke="${skin}"`) +
    arm(-38, -180, -46, -168, -48, -150, sleeve, null, null, sw + 2) + arm(38, -180, 46, -168, 48, -150, sleeve, null, null, sw + 2);

  // --- Tête.
  const hatK = opt.hat || 'cheveux';
  const headSc = child ? 0.95 : 0.82;
  const head = g(female ? headWoman(opt.veil || pick(VEILS, seed), skin, back) : headMan(hatK, skin, hair, back, opt.rouge), `translate(0,-232) scale(${headSc})`);

  // Assemblage : de dos, les bras passent devant le corps seulement s'ils sont levés.
  let body;
  if (back) body = arms + neck + upper + head;
  else body = neck + upper + arms + head;
  if (back && a === 'up') body = neck + upper + head + arms;
  out += lower + g(body, lift ? `translate(0,${lift})` : '');
  if (kind === 'v' && !seated) out += rect(60, -150, 7, 150, '#6B4F33', 3) + pathd('M63,-150 q0,-14 14,-14', 'none', stroke('#6B4F33', 7));
  return g(out, `translate(${f(x)},${f(y)}) scale(${f(s * 1000) / 1000})${flip ? ' scale(-1,1)' : ''}`);
}

// ---------------------------------------------------------------- décors
// Chaque décor : vy (horizon), draw(ctx) pour le fond, front(ctx) pour les éléments au premier plan.
const ROOM = 170, OUT = 205;
/** Les lieux qui changent d'un chapitre à l'autre ; le premier de chaque liste est le lieu d'origine. */
const VARIANTES = {
  classe: [
    {},
    { mur: '#DEE8DA', cote: '#CDD9C8', sol: '#C9A57E', joint: '#B7936C', bois: true, tableau: 'blanc', deco: 'carte', porte: '#6F9480', table: '#D9BE97' },
    { mur: '#F4E1D2', cote: '#E7CFBC', sol: '#D9CDBD', joint: '#C8BBA9', tableau: 'vert', deco: 'etagere', porte: '#8A5A3C', table: '#B98A60' },
    { mur: '#DBE6EE', cote: '#C9D8E3', sol: '#CFD4D8', joint: '#BDC4C9', tableau: 'ardoise', deco: 'lettres', porte: '#4F7390', table: '#D8C7AC' },
    { mur: '#F3EBD6', cote: '#E3D8BB', sol: '#C4A47C', joint: '#B2926B', bois: true, tableau: 'vert', deco: 'arcs', porte: '#7A4E2D', table: '#C09468' },
  ],
  salon: [
    {},
    { mur: '#DDE6DB', cote: '#CCD8C9', sol: '#B98F66', joint: '#A67D55', rideau: '#D9A441', tapis: ['#2F4A6E', '#D8C3A0', '#C9573E'], canape: ['#4B7977', '#689694'], coussin: '#E6C58A', deco: 'etagere' },
    { mur: '#F2DED4', cote: '#E4CBBF', sol: '#A8805C', joint: '#946E4C', rideau: '#8E4B57', tapis: ['#D9C6A2', '#8E2F37', '#2F4A6E'], canape: ['#3E4F6E', '#596B8D'], coussin: '#E9B8A0', deco: 'miroir' },
    { mur: '#E4E7ED', cote: '#D2D8E1', sol: '#D3B48E', joint: '#C0A07A', rideau: '#7A8FA8', tapis: ['#4F7A5B', '#E8DCC8', '#A8482F'], canape: ['#BC863B', '#D6A458'], coussin: '#F3E6CE', deco: 'lampe' },
  ],
  rue: [{}, { soir: true, maisons: ['#EBD3B4', '#D98F6C', '#F3E0C6', '#D9B184'], plan: 1 }, { maisons: ['#F4F1EA', '#D5E2E0', '#F1E3CC', '#C6D8D6'], plan: 2 }],
  'rue:tempere': [{}, { automne: true, maisons: ['#E9E3D5', '#D8B9A0', '#C3CFCB', '#E6D3A8'], plan: 1 }],
  ecole: [{}, { batiment: '#E3B48D', bord: '#F1D9BF', porte: '#6B4630', soir: true }, { batiment: '#F7F5EF', bord: '#A9C7B2', porte: '#3E7A5A' }],
  'ecole:tempere': [{}, { batiment: '#DCC79A', bord: '#F4EFE4', joints: '#CDB685', automne: true }],
};
const cleDecor = spec => spec.decor + (spec.style ? ':' + spec.style : '');

function classRoom(cam, o = {}) {
  const v = AMB;
  const r = room(cam, { wall: v.mur || '#EFE6D6', side: v.cote || '#E3D7C3', floor: v.sol || '#D6CCBC', floorLine: v.joint || '#C7BCAA', wood: v.bois, tile: 50, by: 300, ty: 20 });
  let s = r.s;
  s += sideWindow(cam, r.Xl, 1200, 950, 95, 235) + sideWindow(cam, r.Xl, 820, 560, 95, 235);
  const porte = v.porte || '#B98A60';
  s += wallQuad(cam, r.Xr, 1180, 1060, 0, 205, shade(porte, 0.88)) + wallQuad(cam, r.Xr, 1172, 1068, 6, 199, porte) + wallQuad(cam, r.Xr, 1150, 1140, 95, 105, R.brass);
  s += wallQuad(cam, r.Xr, 900, 700, 110, 200, '#C9A77E') + wallQuad(cam, r.Xr, 892, 708, 116, 194, '#E8DDC6') +
    wallQuad(cam, r.Xr, 870, 830, 150, 185, '#E6C44E') + wallQuad(cam, r.Xr, 810, 760, 130, 180, '#9CC0D8') + wallQuad(cam, r.Xr, 745, 720, 140, 175, '#E89A7A');
  s += blackboard(420, 66, 360, 150, v.tableau);
  if (v.deco === 'carte') s += worldMap(218, 84) + clock(930, 72);
  else if (v.deco === 'etagere') s += wallShelf(206, 60, 170, 160, 7) + clock(930, 72);
  else if (v.deco === 'lettres') s += letterTiles(218, 84) + clock(930, 72);
  else if (v.deco === 'arcs') s += archWindow(236, 74, 104, 158) + archWindow(864, 74, 104, 158);
  else s += clock(930, 72) + rect(232, 92, 120, 86, '#F6F0E2', 4) + rect(240, 100, 104, 70, '#DCE7EC', 3) +
    pathd('M252,150 q20,-30 40,-10 q20,-24 40,4 v16 h-80 z', '#9CC08A') + circle(316, 118, 8, '#E6C44E');
  // Bureau du professeur, à gauche du tableau.
  s += box(cam, -470, -330, 0, 76, 1180, 1250, '#A87B52', { top: '#C79A6C' }) + box(cam, -470, -330, 72, 76, 1176, 1252, '#B98A60', { top: '#D2A577' });
  s += book(cam.P(-450, 76, 1215)[0], cam.P(-450, 76, 1215)[1] + 2, R.bookRed, 30, 6) + book(cam.P(-420, 76, 1205)[0], cam.P(-420, 76, 1205)[1] - 3, R.bookBlue, 26, 6);
  return { s, r };
}
const DECORS = {
  classe: {
    vy: ROOM, draw(ctx) {
      const { s } = classRoom(ctx.cam);
      let o = s;
      // Rangées de tables (du fond vers l'avant) ; au premier rang du fond, quelques élèves de dos.
      ctx.rows = [];
      for (const Z of [1000, 800]) for (const X of [-400, -150, 150, 400]) ctx.rows.push({ X, Z });
      return o;
    },
  },
  bibliotheque: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#E9DFCC', side: '#DDD0B8', floor: '#B98A60', floorLine: '#A77A52', wood: true, by: 300, ty: 20 });
      let s = r.s;
      const shelf = (x0, x1) => rect(x0, 40, x1 - x0, 262, '#7A5236', 6) + rect(x0 + 8, 48, x1 - x0 - 16, 246, '#9A6E47', 3) + booksFace(x0 + 8, 48, x1 - 8, 290, 4, x0);
      s += shelf(190, 470) + shelf(730, 1010) + archWindow(530, 70, 140, 200);
      // Rayonnages le long du mur de gauche, qui fuient vers le fond.
      for (let i = 0; i < 4; i++) {
        const Z0 = 1250 - i * 150, Z1 = Z0 - 120;
        s += box(cam, r.Xl, r.Xl + 40, 0, 220, Z1, Z0, '#7A5236', { side: '#8E6243' });
        for (let k = 1; k <= 4; k++) s += wallQuad(cam, r.Xl + 40, Z0 - 4, Z1 + 4, k * 52, k * 52 + 4, '#6B4630');
        const rr = rng(i + 9);
        for (let k = 0; k < 4; k++) for (let z = Z1 + 6; z < Z0 - 10; z += 9 + rr() * 6) s += wallQuad(cam, r.Xl + 40.5, z + 6, z, k * 52 + 6, k * 52 + 36 + rr() * 10, pick([R.bookBrown, R.bookGreen, R.bookBlue, R.bookRed, R.beige, R.navy], Math.floor(rr() * 6)));
      }
      s += box(cam, 120, 420, 74, 78, 900, 1000, '#8A5E3C', { top: '#A87B52' }) + box(cam, 130, 140, 0, 74, 905, 915, '#6B4630') + box(cam, 400, 410, 0, 74, 905, 915, '#6B4630');
      const [bx, byy] = cam.P(200, 78, 930);
      s += book(bx, byy, R.bookRed, 34, 7) + book(bx + 40, byy - 2, R.bookGreen, 30, 6) + rect(bx + 120, byy - 46, 4, 44, '#3A3F44') + pathd(`M${bx + 104},${byy - 46} h34 l-6,-16 h-22 z`, '#2F6B4A') + ellipse(bx + 121, byy - 44, 14, 3, '#FFF3C4');
      return s;
    },
  },
  salon: {
    vy: ROOM, draw({ cam }) {
      const v = AMB, [t1, t2, t3] = v.tapis || ['#9E3A31', '#D8C3A0', '#2F4A6E'], [c1, c2] = v.canape || [R.sofa, R.sofaLight];
      const r = room(cam, { wall: v.mur || '#F0E4D2', side: v.cote || '#E6D6BE', floor: v.sol || '#C8A37C', floorLine: v.joint || '#B48E68', wood: true, by: 300, ty: 20 });
      let s = r.s;
      s += curtainWindow(530, 70, 140, 170, { curtain: v.rideau || '#A9805F' });
      if (v.deco === 'etagere') s += frameOnWall(250, 90, 120, 90, '#E9DCC0') + wallShelf(840, 60, 150, 236, 11);
      else if (v.deco === 'miroir') s += roundMirror(310, 130, 48) + starPanel(858, 86, 108, 108, '#8E4B57', '#E3C27A');
      else if (v.deco === 'lampe') s += starPanel(256, 82, 100, 100, '#3E6B7A', '#E3C27A') + frameOnWall(860, 84, 120, 96) + floorLamp(800, 300);
      else s += frameOnWall(250, 90, 120, 90) + frameOnWall(860, 80, 110, 130, '#E9DCC0');
      s += sideWindow(cam, r.Xl, 1000, 760, 90, 230);
      // Tapis en perspective, avec bordure et médaillon.
      s += floorQuad(cam, -330, 330, 640, 1060, t1) + floorQuad(cam, -300, 300, 670, 1030, 'none', 0, `stroke="${t2}" stroke-width="5" fill="none"`) +
        floorQuad(cam, -260, 260, 700, 1000, 'none', 0, `stroke="${t3}" stroke-width="3" fill="none"`);
      const [mx, my] = cam.P(0, 0, 840); s += ellipse(mx, my, 70, 14, t2, 'opacity="0.85"') + ellipse(mx, my, 40, 8, t3);
      // Canapé contre le mur du fond, à gauche.
      const Zs = r.Zb - 90;
      s += box(cam, -560, -160, 0, 44, Zs, r.Zb - 6, c1, { top: c2 }) + box(cam, -560, -160, 44, 92, r.Zb - 30, r.Zb - 6, c2) +
        box(cam, -580, -556, 0, 64, Zs, r.Zb - 6, shade(c1, 0.9)) + box(cam, -164, -140, 0, 64, Zs, r.Zb - 6, shade(c1, 0.9));
      for (const X of [-520, -420]) { const [cx, cy] = cam.P(X, 70, r.Zb - 34); s += rect(cx - 22, cy - 18, 44, 36, v.coussin || '#D8B98A', 10); }
      // Table basse et service à thé.
      s += box(cam, -90, 90, 34, 40, 820, 900, '#7A5236', { top: '#9A6E47' }) + box(cam, -84, -76, 0, 34, 825, 833, '#5E3F28') + box(cam, 76, 84, 0, 34, 825, 833, '#5E3F28');
      const [tx, ty] = cam.P(-40, 40, 850); s += teaSet(tx, ty, 0.7);
      s += plant(cam.P(440, 0, r.Zb - 40)[0], cam.P(440, 0, r.Zb - 40)[1], 0.95);
      return s;
    },
  },
  repas: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#F0E2CC', side: '#E5D3B8', floor: '#D9C29E', floorLine: '#C9B08A', tile: 70, by: 300, ty: 20 });
      let s = r.s + curtainWindow(530, 70, 140, 160, { curtain: '#8E2F37' }) + frameOnWall(260, 100, 110, 80);
      s += floorQuad(cam, -520, 520, 560, 1120, R.maroon) + floorQuad(cam, -490, 490, 590, 1090, 'none', 0, 'stroke="#D8C3A0" stroke-width="5" fill="none"');
      for (const X of [-460, -300, 300, 460]) s += box(cam, X - 60, X + 60, 0, 22, r.Zb - 70, r.Zb - 10, '#C9A043', { top: '#DDB65A' }) + box(cam, X - 60, X + 60, 22, 60, r.Zb - 24, r.Zb - 10, '#B98F3A');
      // Table basse ronde (sufra) au centre.
      const Z = 800, rr = 120, Y = 30;
      const [cx, cy] = cam.P(0, Y, Z), rx = rr * cam.F / Z, ry = (cam.E - Y) * cam.F * rr / (Z * Z);
      s += ellipse(cx, cy + 8, rx, ry, '#6B4630') + ellipse(cx, cy, rx, ry, '#9A6E47') + ellipse(cx, cy, rx - 10, ry - 3, '#B98A60');
      s += dish(cx - 40, cy + 4, 110) + dish(cx + 90, cy + 6, 70) + teaSet(cx - 170, cy + 8, 0.8);
      return s;
    },
  },
  cuisine: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#F2EADC', side: '#E6DCCA', floor: '#CFC6B6', floorLine: '#BDB3A1', tile: 45, by: 300, ty: 20 });
      let s = r.s;
      // Faïence du fond, fenêtre au-dessus de l'évier, placards.
      for (let x = 190; x < 1010; x += 22) for (let y = 150; y < 210; y += 22) s += rect(x, y, 20, 20, (x + y) % 44 ? '#E2EEF0' : '#D3E4E8', 2);
      s += rect(560, 40, 160, 100, C.white, 4) + rect(568, 48, 144, 84, '#CFE6F0', 2) + rect(638, 48, 4, 84, C.white);
      s += box(cam, -560, -160, 150, 230, r.Zb - 40, r.Zb, '#A9805F', { top: '#A9805F' }) + box(cam, 330, 560, 150, 230, r.Zb - 40, r.Zb, '#A9805F');
      for (const X of [-560, -360]) { const [x0, y0] = cam.P(X + 8, 222, r.Zb - 40); const [x1, y1] = cam.P(X + 192, 158, r.Zb - 40); s += rect(x0, y0, x1 - x0, y1 - y0, '#B98F6B', 3) + rect(x1 - 14, (y0 + y1) / 2 - 8, 4, 16, '#E6E6E2', 2); }
      s += box(cam, -560, 420, 0, 90, r.Zb - 65, r.Zb, '#B98F6B', { top: '#E6E1D8' });
      for (const X of [-520, -300, -80, 140]) { const [x0, y0] = cam.P(X, 82, r.Zb - 65); const [x1, y1] = cam.P(X + 190, 10, r.Zb - 65); s += rect(x0, y0, x1 - x0, y1 - y0, '#A87E5A', 3) + rect((x0 + x1) / 2 - 10, y0 + 8, 20, 4, '#E6E6E2', 2); }
      const [px, py] = cam.P(-20, 90, r.Zb - 40); s += pot(px, py, 0.6);
      s += box(cam, 430, 560, 0, 200, r.Zb - 75, r.Zb - 5, '#E9ECEE', { side: '#CDD3D6' });
      const [fx0, fy0] = cam.P(430, 200, r.Zb - 75), [fx1, fy1] = cam.P(560, 0, r.Zb - 75);
      s += line(fx0 + 4, fy0 + (fy1 - fy0) * 0.35, fx1 - 4, fy0 + (fy1 - fy0) * 0.35, '#BFC6CA', 2) + rect(fx0 + 8, fy0 + 14, 4, 30, '#9DA5AA', 2) + rect(fx0 + 8, fy0 + (fy1 - fy0) * 0.45, 4, 40, '#9DA5AA', 2);
      s += plant(cam.P(-480, 0, 820)[0], cam.P(-480, 0, 820)[1], 0.9);
      return s;
    },
  },
  bureau: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#ECE6DA', side: '#DED6C6', floor: '#A9805F', floorLine: '#966E50', wood: true, by: 300, ty: 20 });
      let s = r.s + sideWindow(cam, r.Xl, 1150, 850, 90, 235) + frameOnWall(560, 80, 140, 100, '#E9DCC0');
      s += rect(800, 40, 200, 262, '#7A5236', 6) + rect(808, 48, 184, 246, '#9A6E47', 3) + booksFace(808, 48, 992, 290, 4, 31);
      s += box(cam, -300, 100, 72, 78, 1000, 1100, '#6B4630', { top: '#8A5E3C' }) + box(cam, -300, -200, 0, 72, 1010, 1095, '#7A5236') + box(cam, 0, 100, 0, 72, 1010, 1095, '#7A5236');
      const [mx, my] = cam.P(-120, 78, 1060);
      s += rect(mx - 4, my - 10, 8, 10, '#3A3F44') + rect(mx - 40, my - 58, 80, 50, '#2E3236', 4) + rect(mx - 36, my - 54, 72, 42, '#5C7A92', 2) + rect(mx - 20, my - 2, 40, 4, '#3A3F44', 2);
      const [bx, byy] = cam.P(10, 78, 1040); s += book(bx, byy, R.bookBlue, 30, 6) + book(bx + 2, byy - 6, R.bookRed, 26, 6);
      s += plant(cam.P(-480, 0, 1150)[0], cam.P(-480, 0, 1150)[1], 0.85);
      return s;
    },
  },
  restaurant: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#EAD9BE', side: '#DCC6A6', floor: '#B07A52', floorLine: '#9A6844', wood: true, by: 300, ty: 20 });
      let s = r.s;
      s += rect(400, 60, 400, 64, '#6B3F2A', 8) + rect(416, 76, 368, 32, '#F2E6CF', 4) + pathd('M440,92 q40,-10 80,0 t80,0 t80,0 t80,0', 'none', stroke('#6B3F2A', 3, 'opacity="0.5"'));
      s += sideWindow(cam, r.Xl, 1200, 950, 80, 230, { frame: '#6B3F2A' }) + sideWindow(cam, r.Xr, 1200, 950, 80, 230, { frame: '#6B3F2A', light: false });
      // Comptoir du fond.
      s += box(cam, -300, 300, 0, 100, r.Zb - 60, r.Zb, '#7A4A30', { top: '#A87B52' });
      for (const X of [-240, -60, 120]) { const [x0, y0] = cam.P(X, 140, r.Zb); s += rect(x0, y0, 40, 10, '#5E3F28', 2) + rect(x0 + 4, y0 - 26, 10, 26, '#3E6B4A', 3) + rect(x0 + 22, y0 - 20, 10, 20, '#A9452E', 3); }
      // Suspensions : plus grandes au premier plan (profondeur).
      for (const [X, Z] of [[-300, 1100], [300, 1100], [-300, 750], [300, 750]]) {
        const [lx, ly] = cam.P(X, 190, Z), [cx, cy] = cam.P(X, r.Yc, Z), k = cam.px(Z);
        s += line(cx, cy, lx, ly - 18 * k, '#3A2A20', 1.5) + pathd(`M${lx - 22 * k},${ly} Q${lx - 20 * k},${ly - 20 * k} ${lx},${ly - 20 * k} Q${lx + 20 * k},${ly - 20 * k} ${lx + 22 * k},${ly} Z`, '#C9A043') + ellipse(lx, ly, 14 * k, 4 * k, '#FFF3C4');
      }
      // Tables nappées du fond.
      for (const X of [-380, 380]) s += box(cam, X - 70, X + 70, 0, 74, 1000, 1080, '#F4EFE4', { top: '#FFFFFF', side: '#DCD5C8' });
      // Table des personnages, au milieu.
      s += box(cam, -160, 160, 0, 74, 700, 790, '#F4EFE4', { top: '#FFFFFF', side: '#DCD5C8' }) + box(cam, -160, 160, 60, 74, 698, 792, '#C9453D', { top: '#FFFFFF' });
      const [dx, dy] = cam.P(-80, 74, 740), [ex, ey] = cam.P(80, 74, 740);
      s += dish(dx, dy, 80) + dish(ex, ey, 80) + rect((dx + ex) / 2 - 8, dy - 34, 16, 30, '#A9CBDD', 4, 'opacity="0.9"');
      return s;
    },
  },
  hopital: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#EEF4F1', side: '#E0EAE5', floor: '#D3DED9', floorLine: '#C2CFC9', tile: 50, by: 300, ty: 20 });
      let s = r.s + sideWindow(cam, r.Xl, 1200, 900, 90, 230);
      s += rect(560, 60, 120, 90, C.white, 10) + cross(620, 105, 50);
      s += rect(300, 60, 4, 240, '#B9C2C0') + rect(240, 54, 340, 6, '#9DA5AA', 3);
      for (let i = 0; i < 6; i++) s += pathd(`M${244 + i * 16},60 q8,120 0,236 h16 q-8,-116 0,-236 z`, i % 2 ? '#BFD8D0' : '#AFCDC4');
      // Lit contre le mur du fond, à droite, et pied de perfusion.
      s += box(cam, 160, 520, 0, 50, r.Zb - 200, r.Zb - 10, '#9DA5AA') + box(cam, 160, 520, 50, 64, r.Zb - 200, r.Zb - 10, R.sheet, { top: '#F6F8FA' }) +
        box(cam, 170, 300, 64, 76, r.Zb - 60, r.Zb - 14, C.white) + box(cam, 160, 520, 50, 66, r.Zb - 200, r.Zb - 120, '#BFD3E0', { top: '#CFE0EA' }) + box(cam, 516, 530, 0, 100, r.Zb - 200, r.Zb - 10, '#8A9398');
      const [ix, iy] = cam.P(110, 0, r.Zb - 100);
      s += rect(ix - 2, iy - 180, 4, 180, '#9DA5AA') + rect(ix - 14, iy - 184, 28, 4, '#9DA5AA', 2) + rect(ix + 4, iy - 178, 14, 22, '#DDEBF3', 4);
      return s;
    },
  },
  chambre: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#EEE5D6', side: '#E2D6C2', floor: '#B98A60', floorLine: '#A47852', wood: true, by: 300, ty: 20 });
      let s = r.s + curtainWindow(560, 70, 130, 160, { curtain: '#6E8FA8' }) + frameOnWall(330, 100, 110, 80);
      s += box(cam, -560, -360, 0, 210, r.Zb - 70, r.Zb - 4, '#9A6E47', { top: '#B98A60' });
      const [w0, w1] = [cam.P(-555, 205, r.Zb - 70), cam.P(-365, 5, r.Zb - 70)];
      s += line((w0[0] + w1[0]) / 2, w0[1] + 6, (w0[0] + w1[0]) / 2, w1[1] - 6, '#7A5236', 2) + rect((w0[0] + w1[0]) / 2 - 10, (w0[1] + w1[1]) / 2, 4, 18, R.brass, 2) + rect((w0[0] + w1[0]) / 2 + 6, (w0[1] + w1[1]) / 2, 4, 18, R.brass, 2);
      s += box(cam, 140, 540, 0, 110, r.Zb - 14, r.Zb - 4, '#6B4630') + box(cam, 140, 540, 0, 40, r.Zb - 210, r.Zb - 14, '#7A5236') + box(cam, 146, 534, 40, 56, r.Zb - 206, r.Zb - 14, '#E9EEF2', { top: '#F6F8FA' }) +
        box(cam, 170, 310, 56, 70, r.Zb - 64, r.Zb - 18, C.white, { top: '#FBFBFB' }) + box(cam, 140, 540, 30, 60, r.Zb - 212, r.Zb - 100, '#5E7F98', { top: '#6E8FA8' });
      s += box(cam, 40, 120, 0, 50, r.Zb - 50, r.Zb - 6, '#9A6E47') + (() => { const [lx, ly] = cam.P(80, 50, r.Zb - 28); return rect(lx - 2, ly - 30, 4, 30, '#3A3F44') + pathd(`M${lx - 14},${ly - 30} h28 l-5,-16 h-18 z`, '#E8D9B0'); })();
      return s;
    },
  },
  photo: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#EEE4D3', side: '#E2D5C0', floor: '#BF936A', floorLine: '#AB8058', wood: true, bx0: 60, bx1: 1140, by: 380, ty: 0 });
      let s = r.s;
      s += rect(258, 34, 700, 330, '#000', 20, 'opacity="0.1"') + rect(250, 26, 700, 330, '#6B4630', 18) + rect(266, 42, 668, 298, '#F4EFE4', 8) + rect(282, 58, 636, 266, '#BFE0EC', 4);
      const id = uid();
      s += `<clipPath id="${id}"><rect x="282" y="58" width="636" height="266"/></clipPath>` +
        g(hills(240, 40, '#B7D3A8', 4) + hills(262, 24, '#A3C98E', 6) + rect(282, 278, 636, 54, '#8FBF74') + sun(840, 110, 24) + cloud(420, 110, 0.6) + tree(340, 290, 120, { seed: 3 }), '', `clip-path="url(#${id})"`);
      return s;
    },
  },
  escalier: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#EFE6D6', side: '#E3D7C3', floor: '#CDBFA8', floorLine: '#BCAD94', tile: 50, by: 300, ty: 20 });
      let s = r.s + sideWindow(cam, r.Xl, 1100, 850, 100, 230) + frameOnWall(300, 90, 120, 90);
      // Escalier qui monte vers le fond, à droite, avec sa rampe.
      for (let i = 9; i >= 0; i--) s += box(cam, 240, 520, 0, (i + 1) * 18, 700 + i * 30, 730 + i * 30, i % 2 ? '#C9A27A' : '#B99168', { top: '#D8B48A' });
      const a = cam.P(240, 90, 700), b = cam.P(240, 270, 1000);
      s += line(a[0], a[1], b[0], b[1], '#6B4630', 5);
      for (let i = 0; i < 10; i += 2) { const p = cam.P(240, (i + 1) * 18, 712 + i * 30), q = cam.P(240, (i + 1) * 18 + 90, 712 + i * 30); s += line(p[0], p[1], q[0], q[1], '#8A5E3C', 3); }
      // Planche à repasser.
      const [ix, iy] = cam.P(-120, 0, 900), k = cam.px(900);
      s += g(pathd('M-90,-86 h170 q24,0 24,8 q0,8 -24,8 h-170 q-8,0 -8,-8 q0,-8 8,-8 z', '#8FB3C9') + line(-40, -72, 20, 0, '#3A3F44', 3) + line(20, -72, -40, 0, '#3A3F44', 3) +
        pathd('M30,-90 q8,-22 36,-22 h14 v22 z', '#B9BEC4') + rect(60, -118, 22, 8, '#3A3F44', 4), `translate(${f(ix)},${f(iy)}) scale(${f(k * 0.75)})`);
      return s;
    },
  },
  portefeuille: { vy: ROOM, draw(ctx) { const o = DECORS.classe.draw(ctx); return o; }, extra: ctx => { const [x, y] = ctx.cam.P(-400, 76, 1215); return wallet(x, y, 0.5); } },
  mosquee_int: {
    vy: ROOM, draw({ cam }) {
      const r = room(cam, { wall: '#F3EEE4', side: '#E9E1D2', floor: '#9E2F2B', floorLine: '#C9A043', tile: 90, by: 300, ty: 20 });
      let s = r.s;
      // Mihrab au centre du mur du fond, arcs et lustre.
      s += pathd('M545,300 V170 A55,55 0 0 1 655,170 V300 Z', '#E0D2B4') + pathd('M560,300 V176 A40,40 0 0 1 640,176 V300 Z', '#CDB88E') + pathd('M545,170 A55,55 0 0 1 655,170', 'none', stroke('#3E8E5E', 6));
      for (const x of [260, 400, 800, 940]) s += archWindow(x - 30, 90, 60, 120, '#CFE6F0', '#E0D2B4');
      for (const Z of [1150, 900, 650]) for (const sd of [-1, 1]) s += box(cam, sd * 420 - 18, sd * 420 + 18, 0, 330, Z - 18, Z + 18, '#F6F2EA', { side: '#E2DACA' });
      for (const Z of [1150, 900]) {
        const a = cam.P(-420, 260, Z), b = cam.P(420, 260, Z), k = cam.px(Z);
        s += pathd(`M${a[0]},${a[1]} Q${(a[0] + b[0]) / 2},${a[1] - 140 * k} ${b[0]},${b[1]}`, 'none', stroke('#E9E1D2', 14 * k));
      }
      const [lx, ly] = cam.P(0, 230, 900), [cx, cy] = cam.P(0, r.Yc, 900);
      s += line(cx, cy, lx, ly - 30, '#9C7A2B', 2) + ellipse(lx, ly, 46, 12, R.brass) + ellipse(lx, ly - 4, 40, 9, '#E5C66A');
      for (let i = -3; i <= 3; i++) s += circle(lx + i * 12, ly + 4, 3.5, '#FFF3C4');
      return s;
    },
  },
  // ---------------- extérieurs
  rue: {
    vy: OUT, draw({ cam, spec }) { return street(cam, spec.style || 'medine', spec); },
    front({ spec }) { return (spec.style || 'medine') === 'tempere' ? tree(-120, 600, 560, { seed: 4 }) : palm(1236, 600, 560, { lean: -0.08, seed: 9, frond: 0.42 }); },
  },
  marche: {
    vy: OUT, draw({ cam }) {
      let s = skyGrad('#8FC4E2', '#E6F2F4', 0, 260) + skyline(290, { seed: 21, tall: 80 }) + cloud(980, 60, 0.9);
      s += rect(0, 288, W, H - 288, '#D8C4A0');
      for (let X = -1800; X <= 1800; X += 120) s += line(...cam.P(X, 0, 2600), ...cam.P(X, 0, 300), '#C9B48E', 1.5);
      for (let Z = 2600; Z > 300; Z *= 0.86) s += line(0, cam.P(0, 0, Z)[1], W, cam.P(0, 0, Z)[1], '#C9B48E', 1.5);
      // Étals : au fond, petits et pâles ; au milieu, plus grands.
      const far = [[60, 300], [330, 300], [770, 300], [1000, 300]];
      far.forEach(([x, y], i) => { s += g(stallFront(x, y, 150, 0.55, i % 2 ? [R.awningBlue, '#F4EFE4'] : [R.awningRed, '#F4EFE4'], i + 3), '', 'opacity="0.85"'); });
      s += houseMed(-20, 296, 200, 160, C.sand, { seed: 3 }) + houseMed(1030, 296, 200, 180, C.terra, { seed: 5 });
      s += stallFront(80, 372, 360, 0.82, [R.awningRed, '#F4EFE4'], 1) + stallFront(780, 372, 360, 0.82, [R.awningBlue, '#F4EFE4'], 2);
      return s;
    },
  },
  mosquee: {
    vy: OUT, draw({ cam }) {
      let s = skyGrad('#86BFE0', '#E8F3F5', 0, 300) + cloud(160, 60) + cloud(1000, 90, 0.8);
      // Minarets et coupole derrière le portique.
      s += minaret(240, 300, 280) + minaret(960, 300, 280);
      s += pathd('M440,190 Q440,60 600,50 Q760,60 760,190 Z', '#E6E1D6') + pathd('M600,50 Q760,60 760,190 H640 Q650,80 600,50 Z', '#D3CCBE') + rect(596, 20, 8, 32, R.brass) + crescent(600, 16, 8, R.brass);
      s += rect(430, 186, 340, 14, '#D8D1C2', 4);
      // Portique à arcades.
      s += rect(120, 196, 960, 112, '#F4EFE4', 4) + rect(116, 190, 968, 12, '#E2DACA', 4);
      for (let i = 0; i < 9; i++) {
        const x = 140 + i * 104;
        s += pathd(`M${x},300 V244 A38,38 0 0 1 ${x + 76},244 V300 Z`, '#B9AE98') + pathd(`M${x + 6},300 V246 A32,32 0 0 1 ${x + 70},246 V300 Z`, '#CFC4AE');
      }
      // Cour en marbre, palmiers en bacs.
      s += rect(0, 300, W, H - 300, '#EEE9DF');
      for (let X = -2000; X <= 2000; X += 100) s += line(...cam.P(X, 0, 1900), ...cam.P(X, 0, 250), '#DAD3C5', 1.5);
      for (let Z = 1900; Z > 250; Z *= 0.85) s += line(0, cam.P(0, 0, Z)[1], W, cam.P(0, 0, Z)[1], '#DAD3C5', 1.5);
      for (const X of [-700, 700]) {
        const [px, py] = cam.P(X, 0, 1250), k = cam.px(1250);
        s += rect(px - 50 * k, py - 50 * k, 100 * k, 50 * k, '#D3CCBE', 4) + palm(px, py - 48 * k, 330 * k, { seed: X > 0 ? 3 : 8 });
      }
      return s;
    },
    front() { return rect(-10, 0, 66, H, '#F4EFE4') + rect(42, 0, 14, H, '#E2DACA') + rect(-10, 26, 80, 18, '#E2DACA', 4) + rect(-10, 420, 84, 40, '#E2DACA', 4) + rect(-10, 412, 84, 10, '#D6CDBC', 4); },
  },
  bus: {
    vy: OUT, draw({ cam, spec }) {
      let s = street(cam, spec.style || 'medine', spec, { noFront: true });
      // Abri de bus et bus à l'arrêt.
      const [ax, ay] = cam.P(-470, 0, 760), k = cam.px(760);
      s += rect(ax - 4 * k, ay - 230 * k, 8 * k, 230 * k, '#5E646A') + rect(ax + 196 * k, ay - 230 * k, 8 * k, 230 * k, '#5E646A') + rect(ax - 10 * k, ay - 240 * k, 220 * k, 14 * k, '#3E4448', 3) +
        rect(ax + 4 * k, ay - 220 * k, 192 * k, 150 * k, '#CFE6F0', 2, 'opacity="0.55"') + rect(ax + 20 * k, ay - 60 * k, 160 * k, 10 * k, '#8A6440', 3);
      const [bx, byy] = cam.P(-120, 0, 1000), kb = cam.px(1000);
      s += g(busSide(), `translate(${f(bx)},${f(byy)}) scale(${f(kb * 1.05)})`);
      return s;
    },
  },
  ferme: {
    vy: OUT, draw({ cam }) {
      let s = skyGrad('#8CC3E3', '#E7F3F3', 0, 260) + sun(1080, 80, 30) + cloud(300, 60) + cloud(760, 100, 0.7);
      s += hills(250, 40, mix('#7FA36A', '#E7F3F3', 0.55), 5) + hills(268, 26, mix('#7FA36A', '#E7F3F3', 0.35), 8);
      s += rect(0, 280, W, H - 280, '#A7C97F');
      // Sillons d'un champ qui fuient vers le fond.
      for (let X = -1400; X <= -100; X += 70) s += line(...cam.P(X, 0, 2200), ...cam.P(X, 0, 400), '#8DB565', 4);
      s += floorQuad(cam, 100, 1600, 1500, 2300, '#D9C27A') ;
      for (let X = 140; X <= 1600; X += 60) s += line(...cam.P(X, 0, 2300), ...cam.P(X, 0, 1500), '#C8AF62', 3);
      for (let i = 0; i < 6; i++) s += palm(820 + i * 60, 286, 90 + (i % 3) * 14, { haze: 0.35, sky: '#E7F3F3', seed: i + 40, dates: false });
      // Grange au milieu.
      const [gx, gy] = cam.P(250, 0, 1500), k = cam.px(1500);
      s += rect(gx, gy - 260 * k, 360 * k, 260 * k, '#A7432F', 3) + pathd(`M${gx - 14 * k},${gy - 256 * k} L${gx + 180 * k},${gy - 400 * k} L${gx + 374 * k},${gy - 256 * k} Z`, '#7E3022') +
        rect(gx + 120 * k, gy - 170 * k, 120 * k, 170 * k, '#7E3022', 2) + pathd(`M${gx + 120 * k},${gy - 170 * k} l${120 * k},${170 * k} M${gx + 240 * k},${gy - 170 * k} l${-120 * k},${170 * k}`, 'none', stroke('#E9D8C0', 3)) + rect(gx + 150 * k, gy - 240 * k, 60 * k, 40 * k, '#E9D8C0', 2);
      s += g(fence(0, 0, 900), `translate(0,348) scale(0.62)`);
      const [hx, hy] = cam.P(650, 0, 900), kh = cam.px(900);
      s += ellipse(hx, hy - 60 * kh, 110 * kh, 62 * kh, '#E3C163') + ellipse(hx - 30 * kh, hy - 80 * kh, 50 * kh, 26 * kh, '#F0D47E', 'opacity="0.6"') + pathd(`M${hx - 100 * kh},${hy - 40 * kh} q100,30 200,0`, 'none', stroke('#B8923A', 2));
      return s;
    },
    front() { return tree(1150, 540, 420, { seed: 17 }); },
  },
  ecole: {
    vy: OUT, draw({ cam, spec }) {
      const temp = spec.style === 'tempere';
      let s = skyGrad('#8CC3E3', '#E7F3F3', 0, 300) + cloud(220, 60) + cloud(900, 40, 0.8) + skyline(300, { seed: 13, style: temp ? 'tempere' : 'medine', trees: 5, tall: 40 });
      s += rect(0, 298, W, H - 298, temp ? '#C9C3B8' : '#D9C6A2');
      for (let X = -2000; X <= 2000; X += 110) s += line(...cam.P(X, 0, 1700), ...cam.P(X, 0, 280), temp ? '#B9B3A8' : '#C9B48E', 1.5);
      for (let Z = 1700; Z > 280; Z *= 0.85) s += line(0, cam.P(0, 0, Z)[1], W, cam.P(0, 0, Z)[1], temp ? '#B9B3A8' : '#C9B48E', 1.5);
      if (temp) {
        s += rect(250, 96, 700, 206, AMB.batiment || '#B5654A', 4);
        for (let y = 104; y < 300; y += 12) s += line(250, y, 950, y, AMB.joints || '#A65A41', 1.2);
        s += pathd('M234,100 L280,62 H920 L966,100 Z', '#5E5A56') + rect(250, 160, 700, 6, '#E8DCC8');
        for (let i = 0; i < 7; i++) for (const y of [108, 186]) if (!(i === 3 && y === 186)) s += squareWindow(282 + i * 92, y, 50, 56, { frame: '#F4EFE4' });
        s += rect(560, 210, 80, 92, '#E8DCC8', 3) + rect(568, 218, 64, 84, '#3E5A6A', 2) + line(600, 218, 600, 302, '#2E4450', 2);
        s += tree(150, 300, 220, { seed: 2 }) + tree(1060, 300, 240, { seed: 5 });
      } else {
        const bord = AMB.bord || '#E2D3B8', porte = AMB.porte || '#7A4E2D';
        s += rect(250, 100, 700, 202, AMB.batiment || '#F4EBDA', 4) + rect(246, 92, 708, 16, bord, 4) + rect(250, 180, 700, 8, bord);
        for (let i = 0; i < 7; i++) { s += archWindow(278 + i * 94, 116, 44, 56, '#B8D7E3', '#FFFFFF'); if (i !== 3) s += archWindow(278 + i * 94, 204, 44, 70, '#B8D7E3', '#FFFFFF'); }
        s += pathd('M560,302 V232 A40,40 0 0 1 640,232 V302 Z', shade(porte, 1.14)) + pathd('M570,302 V236 A30,30 0 0 1 630,236 V302 Z', porte) + line(600, 206, 600, 302, shade(porte, 0.76), 2);
        s += palm(150, 300, 220, { seed: 4 }) + palm(1060, 300, 240, { seed: 6, lean: -0.1 });
      }
      s += bush(330, 304, 70) + bush(880, 304, 70);
      return s;
    },
    front({ spec }) { return spec.style === 'tempere' ? '' : ''; },
  },
  aube: {
    vy: OUT, draw({ cam }) {
      let s = skyGrad('#1E2F47', '#5A6E8A', 0, 330) + crescent(180, 90, 30) + star(330, 60, 5) + star(520, 110, 4) + star(760, 50, 5) + star(980, 120, 3.5) + star(1100, 70, 5) + star(640, 34, 3);
      s += skyline(320, { seed: 31, col: '#26364C', sky: '#5A6E8A', haze: 0.3, tall: 70 });
      for (let i = 0; i < 40; i++) { const r = rng(i + 77); s += rect(r() * W, 260 + r() * 55, 3, 4, '#F2D58A', 1, 'opacity="0.7"'); }
      s += g(mosqueFront(0, 0, 1, '#2E4260', '#34496A'), `translate(860,360) scale(0.9)`);
      s += houseMed(40, 360, 260, 150, '#2E4260', { seed: 2 }).replace(/#B8D7E3/g, '#F2D58A');
      s += rect(0, 358, W, H - 358, '#22324A');
      for (let X = -2000; X <= 2000; X += 120) s += line(...cam.P(X, 0, 1500), ...cam.P(X, 0, 300), '#2A3B54', 1.5);
      return s;
    },
    front() { return lamppost(1120, 470, 300, { col: '#18222F' }); },
  },
  ciel: {
    vy: OUT, draw() {
      let s = skyGrad('#16263A', '#3E5674', 0, 380) + crescent(820, 110, 36);
      const r = rng(5);
      for (let i = 0; i < 70; i++) s += circle(r() * W, r() * 300, 0.6 + r() * 1.6, '#FFF6D8', `opacity="${0.4 + r() * 0.6}"`);
      s += star(300, 80, 7) + star(450, 160, 5) + star(600, 60, 6) + star(1000, 90, 5) + star(150, 170, 4);
      s += hills(330, 40, '#2F4460', 3) + hills(370, 50, '#24364E', 6) + hills(410, 40, '#1A2A3E', 9);
      return s;
    },
  },
  soleil: {
    vy: OUT, draw() {
      let s = skyGrad('#F5C98B', '#FBE8C6', 0, 340) + sun(600, 170, 60, '#F7B23B');
      s += hills(300, 30, '#E9C48A', 2) + palm(150, 312, 90, { haze: 0.45, sky: '#FBE8C6', seed: 3, dates: false }) + palm(190, 314, 70, { haze: 0.45, sky: '#FBE8C6', seed: 5, dates: false });
      s += hills(350, 50, '#DDAE6E', 7) + hills(410, 50, '#C9955A', 4);
      s += palm(1020, 430, 260, { seed: 12, lean: -0.08 }) + palm(1100, 440, 200, { seed: 14, lean: 0.12 });
      return s;
    },
  },
  cite: {
    vy: OUT, draw() {
      // Une ville très ancienne (histoire d'Ibrāhīm) : maisons de briques crues, palmiers, sans temple ni statue.
      let s = skyGrad('#F2C98E', '#FBE9C8', 0, 330) + sun(1040, 90, 36, '#F7B23B');
      s += hills(300, 24, '#E3C08E', 3);
      const brick = '#C99A68';
      const r = rng(8);
      for (let i = 0; i < 9; i++) { const x = i * 140 - 30 + r() * 30, w = 100 + r() * 50, hh = 40 + r() * 40; s += rect(x, 312 - hh, w, hh, mix(brick, '#FBE9C8', 0.5), 2) + rect(x + w * 0.4, 312 - hh * 0.5, 14, hh * 0.5, mix('#7A5236', '#FBE9C8', 0.5)); }
      for (let i = 0; i < 6; i++) s += palm(80 + i * 210 + r() * 40, 318, 80 + r() * 30, { haze: 0.4, sky: '#FBE9C8', seed: i + 60, dates: false });
      s += rect(0, 316, W, H - 316, '#D9B27A');
      const mid = [[60, 390, 240, 130, '#C08A58'], [340, 380, 200, 160, '#CFA06C'], [700, 384, 260, 120, '#C08A58'], [990, 392, 220, 140, '#CFA06C']];
      for (const [x, y, w, hh, c] of mid) {
        s += rect(x, y - hh, w, hh, c, 3) + rect(x - 4, y - hh - 6, w + 8, 10, shade(c, 1.08), 2) + rect(x + w - 10, y - hh, 10, hh, shade(c, 0.88));
        for (let k = 0; k < 6; k++) s += line(x + 6, y - hh + 16 + k * 18, x + w - 14, y - hh + 16 + k * 18, shade(c, 0.9), 1.2);
        s += rect(x + w * 0.42, y - 64, 36, 64, '#6B4630', 3) + rect(x + w * 0.15, y - hh + 26, 20, 20, '#5E3F28', 2) + rect(x + w * 0.72, y - hh + 26, 20, 20, '#5E3F28', 2);
      }
      s += palm(600, 392, 240, { seed: 33 });
      return s;
    },
  },
  voyage: {
    vy: OUT, draw({ cam }) {
      let s = skyGrad('#86BFE0', '#E8F3F5', 0, 300) + cloud(200, 90) + cloud(780, 70, 1.1) + plane(420, 120, 1.1);
      s += rect(0, 248, W, 60, mix('#9FB7C6', '#E8F3F5', 0.5)) + rect(160, 214, 520, 40, mix('#B9C8D2', '#E8F3F5', 0.4), 4) + rect(170, 222, 500, 14, mix('#7FA4BC', '#E8F3F5', 0.4)) + rect(760, 170, 30, 84, mix('#B9C8D2', '#E8F3F5', 0.4), 3) + rect(744, 156, 62, 20, mix('#7FA4BC', '#E8F3F5', 0.4), 4);
      s += rect(0, 290, W, H - 290, '#B9BDB4');
      for (let X = -3000; X <= 3000; X += 300) s += line(...cam.P(X, 0, 6000), ...cam.P(X, 0, 300), '#AEB2A9', 1.5);
      const RX = 700;
      s += poly([cam.P(RX - 220, 0, 9000), cam.P(RX + 220, 0, 9000), cam.P(RX + 220, 0, 900), cam.P(RX - 220, 0, 900)], '#5E6266');
      for (let Z = 9000; Z > 1000; Z *= 0.78) s += poly([cam.P(RX - 5, 0, Z), cam.P(RX + 5, 0, Z), cam.P(RX + 5, 0, Z * 0.88), cam.P(RX - 5, 0, Z * 0.88)], '#F4F1E8');
      for (const sd of [-1, 1]) s += poly([cam.P(RX + sd * 212, 0, 9000), cam.P(RX + sd * 204, 0, 9000), cam.P(RX + sd * 204, 0, 900), cam.P(RX + sd * 212, 0, 900)], '#F4F1E8');
      s += rect(0, 404, W, H - 404, '#C9C6BE') + rect(0, 400, W, 6, '#E8C24A');
      return s;
    },
    front() { return suitcase(70, 470, '#3E6B8A', 1.4) + suitcase(200, 470, '#8E2F37', 1.1); },
  },
};
DECORS.mosquee_int.vy = ROOM;
function minaret(x, y, h) {
  return rect(x - 22, y - h, 44, h, '#F1EBDF', 4) + rect(x + 6, y - h, 16, h, '#E0D8C8') + rect(x - 30, y - h * 0.62, 60, 12, '#DCD3C2', 4) + rect(x - 28, y - h * 0.62 - 26, 56, 6, '#DCD3C2', 3) +
    rect(x - 16, y - h - 40, 32, 40, '#F1EBDF', 3) + pathd(`M${x - 18},${y - h - 40} Q${x},${y - h - 88} ${x + 18},${y - h - 40} Z`, '#3E8E5E') + rect(x - 2, y - h - 104, 4, 20, R.brass) +
    archWindow(x - 8, y - h * 0.4, 16, 34, '#8FA8B5', '#F1EBDF') + archWindow(x - 8, y - h * 0.85, 16, 30, '#8FA8B5', '#F1EBDF');
}
function mosqueFront(x, y, s = 1, body = C.cream, dome = R.domeGreen) {
  return g(rect(-110, -90, 220, 90, body, 6) + pathd('M-60,-90 C-60,-160 60,-160 60,-90 Z', dome) + rect(-2, -170, 4, 22, R.brass) +
    rect(130, -230, 34, 230, body, 6) + pathd('M126,-230 L168,-230 L147,-268 Z', dome) + rect(124, -180, 46, 10, shade(body, 1.1), 4) +
    archWindow(-80, -70, 40, 60, '#F2D58A', shade(body, 1.15)) + archWindow(-20, -70, 40, 60, '#F2D58A', shade(body, 1.15)) + archWindow(40, -70, 40, 60, '#F2D58A', shade(body, 1.15)), `translate(${x},${y}) scale(${s})`);
}
function busSide(color = R.busYellow) {
  const w = 460;
  let s = ellipse(w / 2, 4, w / 2 + 10, 10, '#000', 'opacity="0.18"') + rect(0, -170, w, 150, color, 22) + rect(0, -60, w, 22, R.busYellowDark, 4) + rect(0, -168, w, 10, shade(color, 1.08), 8);
  for (let i = 0; i < 5; i++) s += rect(22 + i * 76, -150, 62, 56, '#A9CBDD', 6) + pathd(`M${22 + i * 76},-150 h30 l-30,40 z`, '#FFFFFF', 'opacity="0.3"');
  s += rect(w - 72, -150, 54, 120, '#8FB6CC', 6) + line(w - 45, -150, w - 45, -30, '#6F94AA', 2) + rect(w - 14, -110, 12, 14, '#F6E7B0', 3) + rect(2, -110, 10, 14, '#C9453D', 3);
  s += circle(90, -20, 30, '#2B2B2E') + circle(90, -20, 14, '#B9BEC4') + circle(w - 110, -20, 30, '#2B2B2E') + circle(w - 110, -20, 14, '#B9BEC4');
  return s;
}
function fence(x, y, w) {
  let s = '';
  for (let i = 0; i <= w; i += 60) s += rect(x + i, y - 110, 16, 110, '#8A6440', 4) + pathd(`M${x + i},${y - 110} l8,-10 l8,10 z`, '#8A6440');
  s += rect(x, y - 92, w + 16, 12, '#A87B52', 5) + rect(x, y - 50, w + 16, 12, '#A87B52', 5);
  return s;
}
/** Une rue : ville lointaine pâle, maisons de l'autre côté, chaussée, trottoir en perspective au premier plan. */
function street(cam, style, spec, o = {}) {
  const temp = style === 'tempere';
  let s = skyGrad(temp ? '#93BEDC' : '#8CC3E3', temp ? '#E9F0F2' : '#E7F3F3', 0, 300) + cloud(220, 64) + cloud(830, 44, 0.8);
  s += skyline(292, { seed: hash(spec.decor + style) % 97, style, trees: temp ? 6 : 4, tall: temp ? 50 : 70, sky: temp ? '#E9F0F2' : '#E7F3F3' });
  // Maisons de l'autre côté de la rue (profondeur moyenne).
  const yb = 296;
  const [m1, m2, m3, m4] = AMB.maisons || [];
  if (temp && AMB.plan === 1) {
    s += houseTemp(10, yb, 300, 180, m1, { seed: 11, door: true, doorCol: '#4F6B4A' }) + tree(350, yb + 2, 200, { seed: 13 }) + houseTemp(410, yb, 210, 230, m2, { seed: 12, roof: '#6A5148' }) +
      houseTemp(640, yb, 220, 190, m3, { seed: 14, door: true, doorCol: '#8A4A38', roof: '#8E4636' }) + tree(905, yb + 2, 180, { seed: 15 }) + houseTemp(960, yb, 250, 210, m4, { seed: 16 });
  } else if (temp) {
    s += houseTemp(20, yb, 230, 190, '#E8DCC8', { seed: 1, door: true }) + houseTemp(268, yb, 200, 220, '#C9D3D6', { seed: 2, roof: '#6E5A50' }) + tree(510, yb + 2, 190, { seed: 3 }) +
      houseTemp(580, yb, 250, 200, '#E3C9A0', { seed: 4, door: true, doorCol: '#7A3E36' }) + houseTemp(860, yb, 320, 180, '#D9DCCF', { seed: 5, roof: '#8A4A38' });
  } else if (AMB.plan === 1) {
    s += houseMed(-20, yb, 320, 190, m1, { seed: 11, door: true, doorX: 0.7 }) + palm(338, yb + 2, 200, { seed: 13 }) + houseMed(380, yb, 200, 250, m2, { seed: 12, mash: true }) +
      houseMed(600, yb, 300, 180, m3, { seed: 14, door: true, ac: true }) + houseMed(920, yb, 280, 230, m4, { seed: 15, mash: true });
  } else if (AMB.plan === 2) {
    s += houseMed(0, yb, 210, 250, m1, { seed: 21, mash: true }) + houseMed(228, yb, 280, 200, m2, { seed: 22, door: true, doorX: 0.35, ac: true }) + palm(548, yb + 2, 190, { seed: 23 }) + palm(588, yb + 2, 220, { seed: 24, lean: 0.06 }) +
      houseMed(630, yb, 240, 230, m3, { seed: 25, mash: true, door: true }) + houseMed(890, yb, 310, 190, m4, { seed: 26, ac: true });
  } else {
    s += houseMed(10, yb, 250, 210, C.sand, { seed: 1, door: true, mash: true }) + houseMed(270, yb, 220, 240, C.terra, { seed: 2, ac: true }) + palm(530, yb + 2, 210, { seed: 3 }) +
      houseMed(580, yb, 230, 190, '#F1E6D2', { seed: 4, door: true, doorX: 0.3 }) + houseMed(830, yb, 360, 220, '#E6CFA6', { seed: 5, mash: true, ac: true });
  }
  // Trottoir d'en face, chaussée, bordure, trottoir.
  s += rect(0, yb, W, 8, '#CFC8BC') + rect(0, yb + 8, W, 396 - yb - 8, '#6E6E72') + rect(0, yb + 8, W, 3, '#5E5E62');
  for (let x = 20; x < W; x += 110) s += rect(x, 340, 56, 4, '#F2F0EA', 2);
  s += rect(0, 392, W, 10, '#D9D5CC') + rect(0, 400, W, 4, '#AEA99F');
  s += rect(0, 404, W, H - 404, temp ? '#C9C4BA' : '#DCCDB0');
  const jc = temp ? '#B8B2A6' : '#C9B994';
  for (let X = -2000; X <= 2000; X += 90) s += line(...cam.P(X, 0, cam.Zat(404)), ...cam.P(X, 0, 280), jc, 1.5);
  for (let Z = cam.Zat(404); Z > 280; Z *= 0.82) s += line(0, cam.P(0, 0, Z)[1], W, cam.P(0, 0, Z)[1], jc, 1.5);
  if (!o.noFront) s += lamppost(temp ? 1060 : 70, 404, 220);
  return s;
}

// ---------------------------------------------------------------- composition
const TENUES_H = ['thobe', 'chemise', 'pull', 'veste', 'chemise', 'thobe', 'pull', 'chemise'];
function outfitFor(kind, o, seed, decor) {
  if (o.tenue) return o.tenue;
  if (kind === 'v' || o.coiffe === 'keffieh') return 'thobe';
  if (kind === 'prof') return pick(['thobe', 'veste', 'thobe', 'chemise'], seed);
  if (kind === 'h') return decor.startsWith('mosquee') && seed % 3 ? 'thobe' : pick(TENUES_H, seed);
  if (kind === 'g') return pick(['chemise', 'pull', 'thobe', 'tshirt', 'chemise'], seed);
  if (kind === 'f') return pick(['abaya', 'tunique', 'abaya'], seed);
  return pick(['robe', 'tunique'], seed);
}
function hatFor(kind, o, tenue, seed) {
  if (o.coiffe) return o.coiffe;
  if (o.dos && o.assis) return seed % 2 ? 'calotte' : 'cheveux';
  if (tenue !== 'thobe') return seed % 9 === 4 ? 'calotte' : 'cheveux';
  if (kind === 'prof' || kind === 'v') return seed % 3 === 2 ? 'calotte' : 'keffieh';
  return pick(['calotte', 'cheveux', 'keffieh', 'cheveux', 'calotte'], seed);
}

/** Donne à chaque chapitre son lieu : une variante du décor, et une fois sur deux son image en miroir. */
function choisirLieux(specs) {
  const chapitres = {};
  for (const [id, spec] of Object.entries(specs)) {
    if (id.startsWith('_')) continue;
    const vus = (chapitres[cleDecor(spec)] ??= []), chapitre = id.split('.').slice(0, 2).join('.');
    if (!vus.includes(chapitre)) vus.push(chapitre);
    const n = vus.indexOf(chapitre);
    spec.variante ??= n % (VARIANTES[cleDecor(spec)] || [0]).length;
    spec.miroir ??= n % 2 === 1;
  }
  return specs;
}

function render(spec, id = '') {
  UID = 0;
  AMB = (VARIANTES[cleDecor(spec)] || [{}])[spec.variante || 0];
  MIROIR = !!spec.miroir;
  const D = DECORS[spec.decor];
  if (!D) throw new Error('décor inconnu : ' + spec.decor);
  const cam = camera(D.vy);
  const ctx = { cam, spec, id };
  let s = D.draw(ctx);
  if (D.extra) s += D.extra(ctx);
  const base = hash(id || JSON.stringify(spec));
  const people = (spec.gens || []).map(p => typeof p === 'string' ? { k: p } : { ...p });
  const n = people.length;
  const zone = spec.zone || [150, 1050];
  const y0 = spec.y || 430;
  const drawn = []; // [y, svg]
  const isClass = ['classe', 'portefeuille'].includes(spec.decor);
  const hasProf = people.some(p => p.k === 'prof');

  people.forEach((o, i) => {
    o.x = o.x ?? (n === 1 ? (zone[0] + zone[1]) / 2 : zone[0] + i * (zone[1] - zone[0]) / (n - 1));
    o.y = o.y ?? y0;
    o.seed = (base >>> (i % 16)) + i * 7 + (o.skin ?? i) * 3;
  });

  if (isClass && hasProf) {
    // En classe avec le professeur : le professeur au fond près du tableau, les élèves de dos au premier plan.
    const students = people.filter(p => p.k !== 'prof');
    const slots = { 1: [520], 2: [330, 640], 3: [220, 480, 740], 4: [170, 390, 610, 830] }[students.length] || students.map((_, i) => 160 + i * 180);
    people.forEach(o => { if (o.k === 'prof') { o.x = 880; o.y = 352; o.flip = true; } });
    students.forEach((o, i) => { o.x = slots[i] + ((base >> (i * 4)) % 41) - 20; o.y = 520 + (i % 2) * 10; o.dos = true; o.assis = true; o.flip = false; });
    // Tables du milieu, dont deux occupées par des élèves de dos (la classe n'est pas vide).
    const rows = [{ Z: 980, X: [-380, 150, 400] }, { Z: 780, X: [-400, -150, 150, 400] }];
    rows.forEach((row, ri) => row.X.forEach((X, xi) => {
      // Des étudiants (les classes du livre sont des classes d'hommes), à des places qui changent d'une scène à l'autre.
      const occupied = ri === 1 ? (base >> xi) % 3 !== 0 && xi !== (base % 4) : (base >> (xi + 5)) % 4 === 0;
      const Zc = row.Z - 40;
      const [cx, cy] = cam.P(X, 0, Zc);
      let svg = desk3(cam, X, row.Z);
      const es = (base >> (xi * 3 + ri)) & 255;
      if (occupied) svg += chairSeat(cam, X, Zc - 20) + person('h', cx, cy, { skin: es, scale: cam.scale(cy), back: true, seated: 'chaise', seed: es, tenue: pick(TENUES_H, es), hat: es % 3 ? 'cheveux' : 'calotte' }) +
        chairBack(cam, X, Zc - 20);
      else svg += chairSeat(cam, X, Zc - 20) + chairBack(cam, X, Zc - 20);
      drawn.push([cy, svg]);
    }));
    students.forEach(o => {
      const Zs = cam.Zat(o.y), X = cam.Xat(o.x, Zs);
      drawn.push([o.y - 0.5, desk3(cam, X, Zs + 60, 120)]);
    });
  } else if (isClass) {
    for (const Z of [1000, 820]) for (const X of [-400, -150, 150, 400]) { const cy = cam.P(X, 0, Z)[1]; drawn.push([cy, desk3(cam, X, Z) + chairSeat(cam, X, Z - 60) + chairBack(cam, X, Z - 60)]); }
  }

  people.forEach((o, i) => {
    const kind = o.k;
    const tenue = outfitFor(kind, o, o.seed, spec.decor);
    const seat = o.assis ? (isClass || spec.decor === 'restaurant' ? 'chaise' : 'sol') : undefined;
    const sc = (o.s ?? 0.95) / 0.95 * cam.scale(o.y);
    let svg = person(kind, o.x, o.y, { skin: o.skin ?? i, scale: sc, arm: o.bras, flip: o.flip ?? (o.x > W / 2), seated: seat, back: o.dos, tenue,
      hat: hatFor(kind, o, tenue, o.seed), robe: o.robe, veil: o.voile, rouge: o.rouge, seed: o.seed });
    if (seat === 'chaise' && o.dos) {
      const Z = cam.Zat(o.y), X = cam.Xat(o.x, Z);
      svg = chairSeat(cam, X, Z - 22) + svg + chairBack(cam, X, Z - 22);
    }
    if (seat === 'chaise' && !o.dos && !isClass) {
      const Z = cam.Zat(o.y), X = cam.Xat(o.x, Z);
      svg = chair3(cam, X, Z + 10) + svg;
    } else if (seat === 'chaise' && !o.dos) {
      // Assis à sa table, vu de face : la table est devant lui.
      const Z = cam.Zat(o.y), X = cam.Xat(o.x, Z);
      svg = chair3(cam, X, Z + 10) + svg + desk3(cam, X, Z - 70, 120);
    }
    drawn.push([o.y + (seat === 'chaise' && !o.dos ? 0.2 : 0), svg]);
  });
  // « Sur la photo » : les personnes de la photo, en petit, dans le cadre.
  if (spec.decor === 'photo') {
    const inside = spec.dansPhoto || ['h', 'f'];
    inside.forEach((k, i) => {
      const x = 600 + (i - (inside.length - 1) / 2) * 120;
      s += person(k, x, 318, { skin: i + 2, scale: 0.46, flip: i % 2 === 1, tenue: outfitFor(k, {}, i + 1, 'photo'), seed: i + 1 });
    });
  }
  (spec.objets || []).forEach(([name, x, yy, a, b]) => {
    const fn = { livre: (x1, y1, c) => book(x1, y1, c), montre: watch, valise: (x1, y1, c, sc) => suitcase(x1, y1, c, sc ?? cam.scale(y1)), velo: (x1, y1, c) => bicycle(x1, y1, c, cam.scale(y1)),
      voiture: (x1, y1, c, sc) => car(x1, y1, c, (sc ?? 1) * cam.scale(y1)), portefeuille: wallet, plante: plant, theiere: teaSet, plat: dish, chaise: x1 => '' }[name];
    if (!fn) throw new Error('objet inconnu : ' + name);
    drawn.push([yy - 0.1, fn(x, yy, a, b)]);
  });
  drawn.sort((a, b) => a[0] - b[0]).forEach(([, svg]) => { s += svg; });
  if (D.front) s += D.front(ctx);
  if (AMB.soir) s += rect(0, 0, W, H, '#F08A4A', 0, 'opacity="0.12"');
  if (spec.miroir) s = g(s, `translate(${W},0) scale(-1,1)`);
  return `<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 ${W} ${H}" width="${W}" height="${H}">${s}</svg>`;
}

async function main() {
  const out = process.argv[2] || 'scenes-png';
  const only = new Set(process.argv.slice(3));
  const specs = choisirLieux(JSON.parse(fs.readFileSync(path.join(__dirname, 'scenes_dialogues.json'), 'utf8')));
  fs.mkdirSync(out, { recursive: true });
  const { chromium } = require('playwright');
  const browser = await chromium.launch();
  const page = await browser.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: 1 });
  for (const [id, spec] of Object.entries(specs)) {
    if (id.startsWith('_') || (only.size && !only.has(id))) continue;
    const svg = render(spec, id);
    await page.setContent(`<html><body style="margin:0">${svg}</body></html>`);
    const file = path.join(out, id.replace(/[.#]/g, '_') + '.png');
    await page.screenshot({ path: file, clip: { x: 0, y: 0, width: W, height: H } });
  }
  await browser.close();
}

if (require.main === module) main().catch(e => { console.error(e); process.exit(1); });
module.exports = { render };
