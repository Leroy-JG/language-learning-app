// Génère les images des touches de signes du clavier arabe (res/drawable-nodpi/kb_*.png) :
// le cercle en pointillés (kb_circle.png) et chaque signe seul, agrandi (kb_mark_*.png),
// dans un même cadre (le centre du cercle au même endroit), en blanc sur fond transparent :
// l'app les teinte. Usage : node tools/render_keyboard_signs.js
const { chromium } = require('playwright');
const path = require('path');
const fs = require('fs');
const os = require('os');
const tmp = path.join(fs.mkdtempSync(path.join(os.tmpdir(), 'kb-')), 'touche.html');
const root = path.resolve(__dirname, '..');
const font = 'file://' + root + '/app/src/main/res/font/noto_naskh_arabic_regular.ttf';
const out = root + '/app/src/main/res/drawable-nodpi/';
const D = '◌';
const marks = {
  fatha: 'َ', damma: 'ُ', kasra: 'ِ', sukun: 'ْ', shadda: 'ّ',
  fathatan: 'ً', dammatan: 'ٌ', kasratan: 'ٍ', dagger_alif: 'ٰ',
};
const below = new Set(['kasra', 'kasratan']);
// Cadre de 50 × 64 (×4) ; le cercle (36 px) et les signes (52 px) partagent le même centre.
const S = 4;
const css = `@font-face{font-family:N;src:url(${font})}
body{margin:0;background:transparent}
.f{position:relative;width:${50 * S}px;height:${64 * S}px}
.f span{position:absolute;left:0;right:0;top:${2 * S}px;text-align:center;font-family:N;line-height:${60 * S}px;color:#fff}
.c{font-size:${36 * S}px}
.m{font-size:${52 * S}px;-webkit-mask:radial-gradient(circle at 50% ${34 * S}px,transparent 0 ${16.5 * S}px,#000 ${17 * S}px)}
.m.dn{-webkit-mask:radial-gradient(circle at 50% ${34 * S}px,transparent 0 ${14.5 * S}px,#000 ${15 * S}px);transform:translateY(${-4 * S}px)}
.m.up{transform:translateY(${3 * S}px)}`;
(async () => {
  const b = await chromium.launch();
  const p = await b.newPage({ viewport: { width: 300, height: 300 } });
  async function shot(html, file) {
    // Une vraie page sur le disque : la police locale ne se charge pas depuis about:blank.
    fs.writeFileSync(tmp, `<html><head><style>${css}</style></head><body><div class="f">${html}</div></body></html>`);
    await p.goto('file://' + tmp);
    await p.evaluate(() => document.fonts.ready);
    await p.waitForTimeout(100);
    await p.locator('.f').screenshot({ path: out + file, omitBackground: true });
  }
  await shot(`<span class="c">${D}</span>`, 'kb_circle.png');
  for (const [name, m] of Object.entries(marks)) {
    await shot(`<span class="m ${below.has(name) ? 'dn' : 'up'}">${D}${m}</span>`, `kb_mark_${name}.png`);
  }
  await b.close();
})();
