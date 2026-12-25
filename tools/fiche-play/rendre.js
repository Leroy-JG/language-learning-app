// Coupe la fresque (index.html) en huit images pour le Play Store : node tools/fiche-play/rendre.js [dossier] [échelle]
// Par défaut : tools/fiche-play/images, 2160 × 3840 (échelle 2), PNG sans transparence comme Google le demande.
const { chromium } = require('playwright'), path = require('path'), fs = require('fs');
(async () => {
  const sortie = path.resolve(process.argv[2] || path.join(__dirname, 'images')), echelle = +(process.argv[3] || 2);
  fs.mkdirSync(sortie, { recursive: true });
  const nav = await chromium.launch(), page = await nav.newPage({ viewport: { width: 8640, height: 1920 }, deviceScaleFactor: echelle });
  page.on('pageerror', e => { console.error(e); process.exitCode = 1; });
  await page.goto('file://' + path.join(__dirname, 'index.html'));
  await page.evaluate(() => Promise.all([document.fonts.ready, ...[...document.images].map(i => i.decode())]));
  // Un titre ou une phrase ne doit jamais sortir de son image.
  for (const m of await page.evaluate(() => [...document.querySelectorAll('h2')].flatMap(t => [t, ...t.querySelectorAll('.fort')].map(e => { const r = document.createRange(); r.selectNodeContents(e); const b = e === t ? r.getBoundingClientRect() : e.getBoundingClientRect(), k = +t.dataset.image; return { image: k, gauche: Math.round(b.left - 1080 * (k - 1)), droite: Math.round(1080 * k - b.right), bas: Math.round(b.bottom), titre: t.textContent }; })).filter(x => x.gauche < 56 || x.droite < 48))) console.warn('titre trop près du bord :', m);
  for (let k = 0; k < 8; k++) await page.screenshot({ path: path.join(sortie, `loura-${k + 1}.png`), clip: { x: 1080 * k, y: 0, width: 1080, height: 1920 } });
  await nav.close();
})();
