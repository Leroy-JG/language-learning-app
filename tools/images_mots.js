// Images des mots : 85 petits dessins faits pour Loura (formes pleines, sans contour, sans visage ni œil d'animal).
// Un dessin par fichier, dans tools/images_mots/ (carré de 64). La moitié droite d'une forme est plus foncée : la lumière vient
// de la gauche, comme sur les icônes des cours.
//
// Usage :
//   node tools/images_mots.js                         rend tous les dessins en PNG 256 × 256 dans app/src/main/res/drawable-nodpi
//   node tools/images_mots.js nom…                    seulement ceux-là
//   node tools/images_mots.js --planche sortie.png [nom…]   une planche pour les regarder (fond ivoire, blanc et nuit)
//   node tools/images_mots.js --illustrations [nom…]  rend les dessins des astuces (tools/illustrations/) en PNG, trois pixels par unité : 300 de large
//                                                     sous un texte, 400 pour une carte à image (« Une page d'histoire », tools/pages_histoire.py)
//
// Ajouter une image : écrire tools/images_mots/<nom>.svg, lancer l'outil, puis ajouter le nom dans core/.../content/Icons.kt et
// app/.../ui/IconImages.kt.
const { chromium } = require('playwright');
const fs = require('fs'), path = require('path');
const ICI = path.join(__dirname, 'images_mots'), SORTIE = path.join(__dirname, '../app/src/main/res/drawable-nodpi');

const svg = (nom, taille) => fs.readFileSync(path.join(ICI, nom + '.svg'), 'utf8')
  // Chaque dessin a ses propres identifiants de découpe : deux dessins sur une même planche ne se les volent pas.
  .replace(/id="(\w+)"/g, `id="${nom}-$1"`).replace(/url\(#(\w+)\)/g, `url(#${nom}-$1)`)
  .replace('<svg ', `<svg width="${taille}" height="${taille}" `);

(async () => {
  let args = process.argv.slice(2), planche = null;
  if (args[0] === '--planche') { planche = args[1]; args = args.slice(2); }
  const noms = args.length ? args : fs.readdirSync(ICI).filter(f => f.endsWith('.svg')).map(f => f.slice(0, -4)).sort();
  const b = await chromium.launch();
  if (args[0] === '--illustrations') {
    const dossier = path.join(__dirname, 'illustrations');
    // Les mots des dessins sont écrits dans les polices de l'app.
    const police = (famille, graisse, f) => `@font-face{font-family:"${famille}";font-weight:${graisse};src:url(data:font/ttf;base64,${fs.readFileSync(path.join(SORTIE, '../font', f)).toString('base64')})}`;
    const style = `<style>${police('Noto Naskh Arabic', 700, 'noto_naskh_arabic_bold.ttf')}${police('Baloo 2', 600, 'baloo2_semibold.ttf')}${police('Baloo 2', 700, 'baloo2_bold.ttf')}</style>`;
    for (const f of fs.readdirSync(dossier).filter(f => f.endsWith('.svg') && (args.length < 2 || args.includes(f.slice(0, -4))))) {
      const dessin = fs.readFileSync(path.join(dossier, f), 'utf8');
      const [, l, h] = dessin.match(/viewBox="0 0 (\d+) (\d+)"/).map(Number);
      const p = await (await b.newContext({ viewport: { width: 3 * l, height: 3 * h } })).newPage();
      await p.setContent(`${style}<body style="margin:0;background:transparent">${dessin.replace('<svg ', `<svg width="${3 * l}" style="display:block" `)}</body>`);
      await p.evaluate(() => document.fonts.ready);
      await p.screenshot({ path: `${SORTIE}/illustration_${f.slice(0, -4)}.png`, omitBackground: true });
      console.log(f);
    }
  } else if (planche) {
    const p = await (await b.newContext({ viewport: { width: 1200, height: 100 }, deviceScaleFactor: 1 })).newPage();
    const cases = noms.map(n => `<div class="c"><div class="g">${svg(n, 132)}</div><div class="d">${svg(n, 40)}<span>${svg(n, 40)}</span></div><b>${n}</b></div>`).join('');
    await p.setContent(`<style>body{margin:0;background:#F6F4EE;font:600 13px sans-serif;color:#555}.w{display:flex;flex-wrap:wrap;gap:8px;padding:8px}.c{width:140px;text-align:center}` +
      `.g{height:140px;padding:4px}.d{display:flex;gap:6px;justify-content:center;background:#fff;border-radius:8px;padding:4px}.d span{background:#161E1A;border-radius:8px;height:40px}</style><div class="w">${cases}</div>`);
    await p.screenshot({ path: planche, fullPage: true });
  } else {
    const p = await (await b.newContext({ viewport: { width: 256, height: 256 } })).newPage();
    for (const n of noms) {
      await p.setContent(`<body style="margin:0;background:transparent">${svg(n, 256)}</body>`);
      await p.screenshot({ path: `${SORTIE}/icon_${n}.png`, omitBackground: true, clip: { x: 0, y: 0, width: 256, height: 256 } });
    }
    console.log(noms.length + ' images');
  }
  await b.close();
})();
