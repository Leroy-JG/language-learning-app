// Centre chaque icône des badges dans sa boîte de 100 : dessine l'icône (avec ses traits et ses rotations),
// mesure la zone réellement couverte, et enregistre le décalage qui met son milieu au point (50, 50).
// Usage : node tools/centrer_icones_badges.js   -> écrit tools/icones_badges_centrage.json
// À relancer après tout ajout ou toute modification d'une icône dans tools/icones_badges.js.
const fs = require('fs');
const path = require('path');
const { chromium } = require('playwright');
const { ICONES, DEJA_CENTREES, iconeSvg } = require('./icones_badges.js');

(async () => {
  const navigateur = await chromium.launch();
  const page = await navigateur.newPage();
  const sortie = {};
  for (const nom of Object.keys(ICONES).filter(n => !DEJA_CENTREES.has(n))) {
    const svg = `<svg xmlns="http://www.w3.org/2000/svg" viewBox="-50 -50 200 200" width="800" height="800">` +
      `<rect x="-50" y="-50" width="200" height="200" fill="#fff"/>${iconeSvg(nom, '#000', '#fff', true)}</svg>`;
    const boite = await page.evaluate(async source => {
      const image = new Image();
      image.src = 'data:image/svg+xml;charset=utf-8,' + encodeURIComponent(source);
      await image.decode();
      const toile = document.createElement('canvas');
      toile.width = toile.height = 800;
      const ctx = toile.getContext('2d');
      ctx.drawImage(image, 0, 0);
      const d = ctx.getImageData(0, 0, 800, 800).data;
      let x0 = 800, y0 = 800, x1 = -1, y1 = -1;
      for (let y = 0; y < 800; y++) for (let x = 0; x < 800; x++) {
        if (d[(y * 800 + x) * 4] < 128) { if (x < x0) x0 = x; if (x > x1) x1 = x; if (y < y0) y0 = y; if (y > y1) y1 = y; }
      }
      return [x0, y0, x1 + 1, y1 + 1];
    }, svg);
    // Pixels -> boîte de 100 (800 px pour 200 unités, origine à -50).
    const u = v => v / 4 - 50;
    const cx = (u(boite[0]) + u(boite[2])) / 2, cy = (u(boite[1]) + u(boite[3])) / 2;
    sortie[nom] = [Math.round((50 - cx) * 10) / 10, Math.round((50 - cy) * 10) / 10];
  }
  await navigateur.close();
  fs.writeFileSync(path.join(__dirname, 'icones_badges_centrage.json'), JSON.stringify(sortie, null, 0).replace(/\],/g, '],\n') + '\n');
  console.log(Object.keys(sortie).length + ' icônes centrées');
})();
