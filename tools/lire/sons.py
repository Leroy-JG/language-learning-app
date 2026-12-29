#!/usr/bin/env python3
"""Les sons du cours « Lire l'arabe » : syllabes et noms de lettres, découpés dans des mots que la voix de l'app dit déjà bien.

    python3 tools/lire/sons.py --chercher T    note les découpes possibles de chaque son (quelques minutes), écrites dans le fichier T
    python3 tools/lire/sons.py --ecrire T      garde les meilleures : app/src/main/assets/audio/lire/*.webm et content/lire/sons.json
    python3 tools/lire/sons.py --table T       ce qui a été choisi, à relire

La voix de Google étire les syllabes qu'on lui demande seules (بَ devient presque بَا) : la voyelle d'un mot, elle, a la bonne durée
(docs/alphabet.md § 6). `tools/ecoute/` donne la place de chaque son dans le mot, puis réécoute la découpe sans savoir d'où elle vient :
une découpe qu'il n'entend pas comme il faut est écartée.
"""
import argparse
import hashlib
import json
import re
import shutil
import subprocess
import sys
import tempfile
import unicodedata
from concurrent.futures import ProcessPoolExecutor
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path.insert(0, str(RACINE / "tools/ecoute"))
from couper import ecouter  # noqa: E402
from juge import Juge, morceaux, traits  # noqa: E402
from prononciation import phones  # noqa: E402

ASSETS = RACINE / "app/src/main/assets"
AUDIO, DOSSIER, INDEX = ASSETS / "audio", ASSETS / "audio/lire", ASSETS / "content/lire/sons.json"
PRISES = Path(__file__).resolve().parent / "voix"  # demandées exprès à la voix (enregistrer.py) : noms des lettres, mots porteurs
HZ = 24000
VOIX = "google|ar-XA-Chirp3-HD-Charon|-10%|"
# Des mots pour les syllabes qu'aucun mot enregistré de l'app ne contient.
PORTEURS = ("حَدِيثًا ثُلُثًا حَدَثًا حَدِيثٍ ثُلُثٍ حَدَثٍ زَوْجٍ بُرْجٍ دَرَجٍ أَخٍ شَيْخٍ مَطْبَخٍ عَطَشًا قُمَاشًا جَيْشًا عَطَشٍ قُمَاشٍ جَيْشٍ قَمِيصًا قُرْصًا شَخْصًا قَمِيصٍ قُرْصٍ شَخْصٍ "
            "شَرْطًا نَشَاطًا وَسَطًا لَفْظًا حِفْظًا وَعْظًا لَفْظٍ حِفْظٍ وَعْظٍ فَرَاغًا مَبْلَغًا صِبْغًا فَرَاغٍ مَبْلَغٍ صِبْغٍ مَلِكًا سَمَكًا دِيكًا وَجْهٍ مِيَاهٍ شِبْهٍ دَلْوٍ عُضْوٍ نَحْوٍ "
            "نُبَايِعُ مَعَايِشُ يُسَايِرُ ظَبْيٍ مَشْيٍ سَعْيٍ").split()

# (nom latin, lettre, son de `prononciation.py`)
LETTRES = [("ba", "ب", "b"), ("ta", "ت", "t"), ("tha", "ث", "th"), ("jim", "ج", "j"), ("hha", "ح", "H"), ("kha", "خ", "x"), ("dal", "د", "d"),
           ("dhal", "ذ", "dh"), ("ra", "ر", "r"), ("zay", "ز", "z"), ("sin", "س", "s"), ("shin", "ش", "sh"), ("sad", "ص", "S"), ("dad", "ض", "D"),
           ("tta", "ط", "T"), ("zza", "ظ", "Z"), ("ayn", "ع", "3"), ("ghayn", "غ", "gh"), ("fa", "ف", "f"), ("qaf", "ق", "q"), ("kaf", "ك", "k"),
           ("lam", "ل", "l"), ("mim", "م", "m"), ("nun", "ن", "n"), ("ha", "ه", "h"), ("waw", "و", "w"), ("ya", "ي", "y"), ("hamza", "أ", "?")]
BREVES = {"a": "\u064e", "i": "\u0650", "u": "\u064f"}
LONGUES = {"aa": "\u064eا", "ii": "\u0650ي", "uu": "\u064fو"}
TANWIN = {"un": "\u064c", "an": "\u064b", "in": "\u064d"}
# Les lettres dont le son a un proche : trois prises, pour qu'une oreille n'apprenne pas l'enregistrement au lieu du son.
PROCHES = "سصتطدضذظكقهحأعثخغز"
SOMBRES = {"S", "D", "T", "Z", "q", "x", "gh", "r"}
GORGE = {"3", "H", "?", "h"}
VOY = {"a", "i", "u", "aa", "ii", "uu"}


def cibles() -> dict[str, dict]:
    """Chaque son voulu : sa clé (ce que le contenu écrit), ses sons, combien de prises."""
    out: dict[str, dict] = {}
    for nom, l, p in LETTRES:
        for v, signe in BREVES.items():
            ar = ("إ" if l == "أ" and v == "i" else l) + signe
            out[ar] = dict(fichier=f"{nom}-{v}", sons=[p, v], prises=3 if l in PROCHES else 2)
        for v, signe in LONGUES.items():
            ar = "آ" if l == "أ" and v == "aa" else ("إ" if l == "أ" and v == "ii" else l) + signe
            out[ar] = dict(fichier=f"{nom}-{v}", sons=[p, v], prises=2 if l in PROCHES else 1)
        for v, signe in TANWIN.items():
            ar = ("ء" if l == "أ" else l) + signe + ("ا" if v == "an" and l != "أ" else "")
            out[ar] = dict(fichier=f"{nom}-{v}", sons=[p, v[0], "n"], prises=1, fin=True)
    # Les noms, en entier : « bâ' » finit par une hamza (بَاءْ), les autres par une consonne. Ils viennent d'enregistrer.py.
    for nom, l, p in LETTRES:
        if l in "بتثحخرطظفهي":
            out["nom:" + l] = dict(fichier=f"nom-{nom}", sons=[p, "aa", "?"], prises=1, nom=True)
    for nom, l, s in [("alif", "ا", "? a l i f"), ("jim", "ج", "j ii m"), ("dal", "د", "d aa l"), ("dhal", "ذ", "dh aa l"), ("zay", "ز", "z aa y"),
                      ("sin", "س", "s ii n"), ("shin", "ش", "sh ii n"), ("sad", "ص", "S aa d"), ("dad", "ض", "D aa d"), ("ayn", "ع", "3 a y n"),
                      ("ghayn", "غ", "gh a y n"), ("qaf", "ق", "q aa f"), ("kaf", "ك", "k aa f"), ("lam", "ل", "l aa m"), ("mim", "م", "m ii m"),
                      ("nun", "ن", "n uu n"), ("waw", "و", "w aa w"), ("hamza", "ء", "h a m z a"), ("tamarbuta", "ة", ""), ("maqsura", "ى", ""), ("lamalif", "لا", "")]:
        out["nom:" + l] = dict(fichier=f"nom-{nom}", sons=s.split(), prises=1, nom=True)
    return out


def empreinte(texte: str) -> str:
    return hashlib.sha256((VOIX + unicodedata.normalize("NFC", texte)).encode()).hexdigest()[:20]


def fichier(texte: str) -> Path:
    f = AUDIO / f"{empreinte(texte)}.webm"
    return f if f.exists() else PRISES / f.name


def mots_enregistres() -> list[str]:
    """Tous les mots seuls du contenu dont l'app a l'enregistrement avec cette voix."""
    vus: set[str] = set()

    def lire(x) -> None:
        if isinstance(x, str):
            if re.fullmatch("[\u0621-\u0652\u0670]+", x):
                vus.add(unicodedata.normalize("NFC", x))
        elif isinstance(x, dict):
            for v in x.values():
                lire(v)
        elif isinstance(x, list):
            for v in x:
                lire(v)

    for f in (ASSETS / "content/ar").rglob("*.json"):
        lire(json.loads(f.read_text(encoding="utf-8")))
    existants = {p.stem for d in (AUDIO, PRISES) for p in d.glob("*.webm")}
    return sorted(m for m in vus | set(PORTEURS) if empreinte(m) in existants)


def places(sons: list[str], cible: list[str], fin: bool) -> list[int]:
    n = len(cible)
    r = [k for k in range(len(sons) - n + 1) if sons[k : k + n] == cible]
    return [k for k in r if k + n == len(sons)] if fin else r


def attrait(sons: list[str], k: int, c: dict) -> float:
    """Avant d'écouter : un voisin qui colore la voyelle, un mot long, une place au milieu rendent la découpe moins nette."""
    n, note = len(c["sons"]), 0.0
    avant, apres = sons[k - 1] if k else None, sons[k + n] if k + n < len(sons) else None
    note -= 0 if avant is None else 2.0 if avant in VOY else 4.0
    if avant == c["sons"][0] or apres == c["sons"][-1]:
        return -99  # lettre doublée ou voyelle qui continue
    if c.get("nom") and c["sons"][-1] not in VOY:
        # Un nom qui finit par une consonne (« sîn ») : idéalement la fin du mot, sinon la voyelle d'après est coupée.
        return note - 0.15 * len(sons) - (0 if apres is None else 1.5 if apres in VOY else 1.0)
    if apres is not None:
        if apres in ("w", "y") or apres in VOY:
            return -99 if apres in VOY or c["sons"][-1] in VOY else note - 3
        sombre = c["sons"][0] in SOMBRES
        note -= 4 if apres in SOMBRES and not sombre else 3 if apres in GORGE else 0
        note -= 0 if apres in ("t", "b", "k", "d", "s", "sh", "f", "j") else 0.7
    elif c["sons"][-1] in ("a", "i", "u"):
        note -= 3  # la voyelle brève s'allonge en fin de mot
    if avant in SOMBRES and c["sons"][0] not in SOMBRES:
        note -= 2
    return note - 0.15 * len(sons)


_juge: Juge | None = None


def _pret() -> None:
    global _juge
    _juge = Juge(RACINE / "tools/ecoute/modele-Charon.npz")


def pcm(p: Path) -> np.ndarray:
    r = subprocess.run(["ffmpeg", "-v", "error", "-nostdin", "-i", str(p), "-ac", "1", "-ar", str(HZ), "-f", "s16le", "-"], capture_output=True, check=True)
    return np.frombuffer(r.stdout, np.int16).astype(np.float64)


def decoupe(mot: str, k: int, n: int) -> tuple[np.ndarray, dict]:
    """Les sons k à k+n-1 du mot, avec les mesures utiles au choix."""
    from couper import debut, niveaux

    x16 = ecouter(fichier(mot))
    blanc = int(debut(niveaux(x16)) * 16000) / 16000
    f = traits(x16)
    m, _, _ = morceaux(f, _juge.etats(f), phones(mot))
    par_rang = {a["rang"]: a for a in m}
    if any(r not in par_rang for r in range(k, k + n)):
        raise ValueError("son non trouvé")
    d, g = par_rang[k]["trames"][0], par_rang[k + n - 1]["trames"][1]
    x = pcm(fichier(mot))
    premier, dernier = k == 0, k + n == sum(len(w) for w in phones(mot) if w)
    a = 0 if premier else int((blanc + d * 0.01 + 0.004) * HZ)
    b = len(x) if dernier else int((blanc + g * 0.01 + 0.016) * HZ)
    y = x[a:b].copy()
    voy = max(range(k, k + n), key=lambda r: (phones(mot)[0][r] in VOY, r))
    duree = (par_rang[voy]["trames"][1] - par_rang[voy]["trames"][0] + 1) * 10
    return y, {"voyelle": duree, "premier": premier, "dernier": dernier}


def force(y: np.ndarray) -> float:
    """Le passage le plus fort, sur 60 ms."""
    bloc = int(0.02 * HZ)
    return float(np.sqrt(np.max(np.convolve(y**2, np.ones(3 * bloc) / (3 * bloc), "same"))))


FORCE = 5200


def finir(y: np.ndarray, info: dict) -> np.ndarray:
    """Blanc retiré, entrée et sortie adoucies, même force pour tous les sons."""
    fort = np.where(np.abs(y) > 0.02 * np.abs(y).max())[0]
    y = y[max(0, fort[0] - int(0.02 * HZ)) : min(len(y), fort[-1] + int(0.03 * HZ))].copy()
    e, s = int(0.004 * HZ), int((0.03 if info["dernier"] else 0.028) * HZ)
    y[:e] *= np.linspace(0, 1, e)
    y[-s:] *= np.linspace(1, 0, s) ** 1.4
    y *= min(FORCE / max(force(y), 1), 30000 / max(np.abs(y).max(), 1))
    return np.concatenate([np.zeros(int(0.02 * HZ)), y, np.zeros(int(0.12 * HZ))])


def webm(y: np.ndarray, sortie: Path, debit: str = "32k") -> None:
    subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(HZ), "-ac", "1", "-i", "-", "-codec:a", "libopus", "-b:a", debit,
                    "-application", "audio", str(sortie)], input=y.clip(-32767, 32767).astype(np.int16).tobytes(), check=True)


def a_la_meme_force(prise: Path, sortie: Path) -> None:
    """Un nom demandé exprès à la voix : rien n'est coupé, il devient seulement aussi fort que les syllabes qui le suivent."""
    y = pcm(prise)
    webm(y * (FORCE / force(y)), sortie, "48k")


# Les noms qu'aucun mot de l'app ne contient : on joint deux mots de la même voix au milieu de la voyelle longue, là où ils se ressemblent
# le plus (timbre et hauteur). (début, fin) : « djî » d'un mot, « îm » d'un autre.
ASSEMBLES = {"nom:ج": (["j", "ii"], ["ii", "m"]), "nom:د": (["d", "aa"], ["aa", "l"]), "nom:ز": (["z", "aa"], ["aa", "y"]), "nom:ض": (["D", "aa"], ["aa", "d"])}
# Ceux qu'on ne trouve qu'au début d'un groupe de mots.
DANS_UN_GROUPE = {"nom:ا": "أَلِفُ التَّأْنِيثِ الْمَقْصُورَةُ", "nom:ء": "هَمْزَةُ الْوَصْلِ"}


def _voyelle(mot: str, k: int) -> dict | None:
    """La voyelle longue de rang k d'un mot : le son, sa place, et son timbre et sa hauteur toutes les 10 ms."""
    import parselmouth

    from couper import debut, niveaux

    if any(q[3] < 0.2 for q in _juge.juger(fichier(mot), mot)["fautes"]):
        return None
    x16 = ecouter(fichier(mot))
    blanc = debut(niveaux(x16))
    f = traits(x16)
    m, _, _ = morceaux(f, _juge.etats(f), phones(mot))
    r = {a["rang"]: a["trames"] for a in m}
    if k not in r or r[k][1] - r[k][0] < 11:
        return None
    x = pcm(fichier(mot))
    ton = parselmouth.Sound(x / 32768, HZ).to_pitch(time_step=0.01, pitch_floor=65, pitch_ceiling=300)
    haut = lambda t: ton.get_value_at_time(blanc + t * 0.01) or np.nan
    return {"mot": mot, "k": k, "r": r, "blanc": blanc, "x": x, "f": f, "h": [haut(t) for t in range(len(f))]}


def assembler(cle: str) -> tuple[np.ndarray, dict]:
    debut_, fin_ = ASSEMBLES[cle]
    mots = [(m, [s for w in phones(m) if w for s in w]) for m in mots_enregistres()]
    # Les voisins qui colorent la voyelle, ou la font passer par le nez, viennent en dernier.
    genants = GORGE | SOMBRES | {"w", "y", "n", "m"}
    sombre = debut_[0] in SOMBRES
    gauches, droites = [], []
    for m, s in mots:
        if len(s) > 10:
            continue
        for k in places(s, debut_, False):
            suivant = s[k + 2] if k + 2 < len(s) else None
            gauches.append((2 * (k != 0) + (suivant in genants) + 0.1 * len(s), m, k + 1))
        for k in places(s, fin_, False):
            if k and s[k + 2 : k + 3] != [fin_[1]]:
                droites.append((3 * ((s[k - 1] in SOMBRES) != sombre) + (s[k - 1] in GORGE) + (k + 2 != len(s)) + 0.1 * len(s), m, k))
    debuts = [x for x in gauches if x[2] == 1]  # la consonne au début d'un mot : rien avant elle ne la colore
    g = [v for v in (_voyelle(m, k) for _, m, k in sorted(debuts if len(debuts) >= 3 else gauches)[:24]) if v]
    d = [v for v in (_voyelle(m, k) for _, m, k in sorted(droites)[:24]) if v]
    meilleur = None
    for a in g:
        for b in d:
            (a0, a1), (b0, b1) = a["r"][a["k"]], b["r"][b["k"]]
            for ta in range(a0 + (a1 - a0) * 4 // 10, a0 + (a1 - a0) * 7 // 10):
                for tb in range(b0 + (b1 - b0) * 3 // 10, b0 + (b1 - b0) * 6 // 10):
                    if np.isnan(a["h"][ta]) or np.isnan(b["h"][tb]):
                        continue
                    ecart = 12 * abs(np.log2(a["h"][ta] / b["h"][tb])) + 0.25 * np.linalg.norm(a["f"][ta][1:13] - b["f"][tb][1:13]) + 0.15 * abs(a["f"][ta][0] - b["f"][tb][0])
                    if meilleur is None or ecart < meilleur[0]:
                        meilleur = (float(ecart), a, ta, b, tb)
    ecart, a, ta, b, tb = meilleur
    ia, ib = int((a["blanc"] + ta * 0.01) * HZ), int((b["blanc"] + tb * 0.01) * HZ)
    n = int(0.03 * HZ)
    # Les deux ondes se joignent en phase : on cherche le décalage où elles se superposent le mieux.
    x, y = a["x"], b["x"] * (np.sqrt(np.mean(a["x"][ia - n : ia + n] ** 2)) / max(1.0, np.sqrt(np.mean(b["x"][ib - n : ib + n] ** 2))))
    lag = max(range(-int(0.008 * HZ), int(0.008 * HZ)), key=lambda q: float(np.dot(x[ia : ia + n], y[ib + q : ib + q + n])))
    w = np.linspace(0, 1, n)
    k = b["k"] + 1
    bout = len(y) if k == max(b["r"]) else int((b["blanc"] + b["r"][k][1] * 0.01 + 0.016) * HZ)
    z = np.concatenate([x[:ia], x[ia : ia + n] * (1 - w) + y[ib + lag : ib + lag + n] * w, y[ib + lag + n : bout]])
    return z, {"mots": (a["mot"], b["mot"]), "ecart": round(ecart, 2), "dernier": False}


def ecrit_comme(cle: str) -> str:
    """Ce que le juge doit entendre."""
    if not cle.startswith("nom:"):
        return cle
    l = cle[4:]
    # Sans sukūn à la fin : `prononciation.py` lirait un « a » bref devant une consonne sans voyelle.
    noms = {"ا": "أَلِف", "ج": "جِيم", "د": "دَال", "ذ": "ذَال", "ز": "زَاي", "س": "سِين", "ش": "شِين", "ص": "صَاد", "ض": "ضَاد", "ع": "عَيْن", "غ": "غَيْن",
            "ق": "قَاف", "ك": "كَاف", "ل": "لَام", "م": "مِيم", "ن": "نُون", "و": "وَاو", "ء": "هَمْزَ", "ة": "تَاء مَرْبُوطَ", "ى": "أَلِف مَقْصُورَ",
            "لا": "لَام أَلِف"}
    return noms.get(l, l + "\u064eاء")


def essayer(travail: tuple[str, dict, list[tuple[float, str, int]]]) -> tuple[str, list]:
    cle, c, cand = travail
    out = []
    with tempfile.TemporaryDirectory() as tmp:
        for att, mot, k in cand:
            if len(out) >= 6 and sum(not r["fautes"] for r in out) >= 6:
                break
            try:
                tout = _juge.juger(fichier(mot), mot)
                if any(q[3] < 0.2 for q in tout["fautes"]):
                    continue
                y, info = decoupe(mot, k, len(c["sons"]))
                y = finir(y, info)
            except Exception:  # noqa: BLE001 : une découpe impossible n'est pas une erreur, on passe au mot suivant
                continue
            t = Path(tmp) / "s.wav"
            subprocess.run(["ffmpeg", "-v", "error", "-y", "-f", "s16le", "-ar", str(HZ), "-ac", "1", "-i", "-", str(t)], input=y.astype(np.int16).tobytes(), check=True)
            q = _juge.juger(t, ecrit_comme(cle))
            out.append({"mot": mot, "rang": k, "note": q["note"], "fautes": q["fautes"], "voyelle": info["voyelle"], "attrait": round(att, 2), "duree": int(len(y) / HZ * 1000)})
    return cle, out


def chercher(sortie: Path, seulement: str | None = None, manquants: bool = False) -> None:
    ont = set(json.loads(INDEX.read_text(encoding="utf-8"))) if manquants else set()
    mots = [(m, [s for w in phones(m) if w for s in w]) for m in mots_enregistres()]
    print(len(mots), "mots enregistrés")
    travaux = []
    for cle, c in cibles().items():
        if (seulement and not cle.startswith(seulement)) or not c["sons"] or cle in ont:
            continue
        cand = [(attrait(s, k, c), m, k) for m, s in mots if len(s) <= 14 for k in places(s, c["sons"], c.get("fin", False))]
        cand = sorted((x for x in cand if x[0] > -90), key=lambda x: (-x[0], x[1]))[: 26]
        travaux.append((cle, c, cand))
    with ProcessPoolExecutor(4, initializer=_pret) as ex:
        res = dict(ex.map(essayer, travaux, chunksize=2))
    if (seulement or manquants) and sortie.exists():
        res = json.loads(sortie.read_text(encoding="utf-8")) | res
    sortie.write_text(json.dumps(res, ensure_ascii=False, indent=0), encoding="utf-8")
    vides = [k for k, v in res.items() if not any(not r["fautes"] for r in v)]
    print(len(res), "sons ;", len(vides), "sans découpe sûre :", " ".join(vides))


def choisir(c: dict, essais: list[dict]) -> list[dict]:
    """Les meilleures prises : entendues sans faute, voyelle d'une durée normale, mots différents."""
    v = next((s for s in reversed(c["sons"]) if s in VOY), None)
    bas, haut, bon = (60, 190, 115) if v in ("a", "i", "u") else (150, 420, 250)
    ok = [e for e in essais if not e["fautes"] and (c.get("nom") or c.get("fin") or bas <= e["voyelle"] <= haut)]
    ok = ok or [e for e in essais if all(f[0] == "longue" or f[3] > 0.1 for f in e["fautes"])]
    ok.sort(key=lambda e: -(e["note"] + 0.35 * e["attrait"] - abs(e["voyelle"] - bon) / (60 if bon < 200 else 160)))
    return ok[: c["prises"]]


def _garder(travail: tuple[str, str, int, int]) -> None:
    nom, mot, rang, n = travail
    y, info = decoupe(mot, rang, n)
    webm(finir(y, info), DOSSIER / f"{nom}.webm")


def _nommer(cle: str) -> tuple[str, str, str]:
    """Un nom demandé exprès à la voix ; à défaut, assemblé, ou pris au début d'un groupe de mots."""
    nom = cibles()[cle]["fichier"]
    if (PRISES / f"{nom}.webm").exists():
        shutil.copyfile(PRISES / f"{nom}.webm", DOSSIER / f"{nom}.webm")
        info = {"mots": "enregistré"}
    else:
        if cle in ASSEMBLES:
            y, info = assembler(cle)
        else:
            y, info = decoupe(DANS_UN_GROUPE[cle], 0, len(cibles()[cle]["sons"]))
            info["mots"] = DANS_UN_GROUPE[cle]
        webm(finir(y, info), DOSSIER / f"{nom}.webm")
    q = _juge.juger(DOSSIER / f"{nom}.webm", ecrit_comme(cle))
    return cle, nom, f"{cle} {info['mots']} {info.get('ecart', '')} note {q['note']} {q['fautes']}"


def ecrire(table: Path) -> None:
    res, index = json.loads(table.read_text(encoding="utf-8")), {}
    DOSSIER.mkdir(parents=True, exist_ok=True)
    travaux = []
    # Les noms demandés exprès à la voix, puis ceux qu'on ne sait qu'assembler.
    a_part = [k for k, c in cibles().items() if c.get("nom") and ((PRISES / f"{c['fichier']}.webm").exists() or k in ASSEMBLES or k in DANS_UN_GROUPE)]
    for cle, c in cibles().items():
        prises = [] if cle in a_part else choisir(c, res.get(cle, []))
        for n, e in enumerate(prises, 1):
            nom = f"{c['fichier']}{n if len(prises) > 1 else ''}"
            travaux.append((nom, e["mot"], e["rang"], len(c["sons"])))
            index.setdefault(cle, []).append(nom)
    with ProcessPoolExecutor(4, initializer=_pret) as ex:
        noms = ex.map(_nommer, a_part)
        list(ex.map(_garder, travaux, chunksize=8))
        for cle, nom, note in noms:
            index[cle] = [nom]
            print(note)
    gardes = {n for noms in index.values() for n in noms}
    for p in DOSSIER.glob("*.webm"):
        if p.stem not in gardes:
            p.unlink()
    INDEX.write_text(json.dumps(index, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    print(len(index), "sons,", len(gardes), "fichiers,", sum(p.stat().st_size for p in DOSSIER.glob("*.webm")) // 1024, "Ko ; manquent :",
          " ".join(k for k in cibles() if k not in index))


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--chercher", type=Path)
    p.add_argument("--seulement", help="ne chercher que les sons dont la clé commence ainsi (« nom: »), et garder les autres")
    p.add_argument("--manquants", action="store_true", help="avec --chercher : seulement les sons que l'app n'a pas encore")
    p.add_argument("--ecrire", type=Path)
    p.add_argument("--nom", help="refaire un seul nom assemblé (« nom:ج »)")
    p.add_argument("--table", type=Path)
    a = p.parse_args()
    if a.chercher:
        chercher(a.chercher, a.seulement, a.manquants)
    if a.ecrire:
        ecrire(a.ecrire)
    if a.nom:
        _pret()
        print(_nommer(a.nom)[2])
    if a.table:
        res = json.loads(a.table.read_text(encoding="utf-8"))
        for cle, c in cibles().items():
            print(cle, " | ".join(f"{e['mot']}:{e['rang']} {e['note']} {e['voyelle']}ms{'' if not e['fautes'] else ' !' + str(e['fautes'][0][:3])}" for e in choisir(c, res.get(cle, []))) or "RIEN")


if __name__ == "__main__":
    main()
