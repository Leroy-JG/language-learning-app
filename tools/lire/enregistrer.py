#!/usr/bin/env python3
"""Fait lire à la voix de l'app le nom de chaque lettre.

Le nom d'une lettre est un mot : on l'écrit en toutes lettres, comme en arabe (ب s'appelle بَاءْ : un bâ', un alif, une hamza), et la voix lit ce mot
(règle de l'utilisateur, 29 décembre). Aucun trucage ensuite, ni étiré, ni coupé dans un autre mot : seulement le silence ôté aux deux bouts, et la même
force pour tous.

    python3 tools/lire/enregistrer.py --sec        ce qui serait demandé, sans rien envoyer
    python3 tools/lire/enregistrer.py --demander   neuf lectures de chaque nom, plus ou moins lentes, dans tools/lire/voix/essais/ (il faut la clé de la voix)
    python3 tools/lire/enregistrer.py --demander --encore "ب ظ لا"     d'autres lectures de ces lettres, quand aucune des neuf ne convient
    python3 tools/lire/enregistrer.py --garder     garde la meilleure lecture de chaque nom, dans tools/lire/voix/ et dans l'app
    python3 tools/lire/enregistrer.py --signes --demander (puis --signes --garder)     la même chose pour les noms des signes (fatha, soukoûn…) et les mots de cette liste

Les syllabes, elles, viennent de syllabes.py.
La clé de Google n'est que dans l'environnement « language-learning-app » (docs/alphabet.md § 6) ; environ 2 000 caractères en tout,
comptés dans tools/google-caracteres.json comme les autres. Les lectures écartées ne restent pas dans le dépôt.

Comment une lecture est choisie :
1. le juge phonétique (tools/ecoute, formé sur cette voix) y entend chaque son du nom, la hamza comprise, et **sans hésiter sur une consonne** : c'est elle
   qu'on apprend. (« Sâd » et « dâd » font exception : leur « d » final est toujours un peu lourd, à cause de leur voyelle.) ;
2. sa voyelle est longue et bien ouverte, et sa première consonne ne traîne pas (très lente, la voix dit « mmbâ' ») ;
3. **la hamza de la fin s'entend** : la voyelle s'arrête net, puis la gorge se rouvre avec un petit souffle, comme dans une voix humaine. Sans ce souffle,
   « bâ' » n'est plus qu'un « bâ » : c'est ce que l'utilisateur entendait (« c'est plus "baaih" ») ;
4. sa mélodie monte puis redescend, comme « noûn », que l'utilisateur trouve bien prononcé : une lecture qui reste en l'air sonne comme une liste interrompue,
   une lecture qui finit dans les aigus comme un cri ;
5. un second auditeur (le modèle de tools/second_lecteur.py, clé de l'environnement « Default »), qui ne sait pas quel nom il entend, l'écrit juste et la
   trouve naturelle. Un son par demande : par paquets, il mélange ses réponses. Il n'entend pas trois consonnes (ث pour lui est un ف, غ un ر, ظ un و) : là, le
   juge décide seul. On a vérifié autrement qu'elles sont justes : au début de la voyelle, le deuxième formant est à 1490 Hz après ث et à 1230 après ف (les dents,
   pas les lèvres), et vers 950 Hz après ظ et ط, contre 1500 à 1570 après ذ et ت (lourd, pas léger).
"""
import argparse
import base64
import json
import os
import re
import shutil
import subprocess
import sys
import tempfile
import time
from concurrent.futures import ProcessPoolExecutor, ThreadPoolExecutor
from difflib import SequenceMatcher
from pathlib import Path

import numpy as np

RACINE = Path(__file__).resolve().parent.parent.parent
sys.path[:0] = [str(RACINE / "tools"), str(RACINE / "tools/ecoute"), str(RACINE / "tools/lire")]
import sons  # noqa: E402
from juge import phones  # noqa: E402

# Le nom de chaque lettre, écrit en toutes lettres ; le sukūn final : on s'arrête dessus, comme en récitant l'alphabet.
NOMS = {
    "ا": "أَلِفْ", "ب": "بَاءْ", "ت": "تَاءْ", "ث": "ثَاءْ", "ج": "جِيمْ", "ح": "حَاءْ", "خ": "خَاءْ", "د": "دَالْ", "ذ": "ذَالْ", "ر": "رَاءْ", "ز": "زَايْ", "س": "سِينْ", "ش": "شِينْ", "ص": "صَادْ",
    "ض": "ضَادْ", "ط": "طَاءْ", "ظ": "ظَاءْ", "ع": "عَيْنْ", "غ": "غَيْنْ", "ف": "فَاءْ", "ق": "قَافْ", "ك": "كَافْ", "ل": "لَامْ", "م": "مِيمْ", "ن": "نُونْ", "ه": "هَاءْ", "و": "وَاوْ", "ي": "يَاءْ",
    "ء": "هَمْزَةْ", "ة": "تَاءْ مَرْبُوطَةْ", "ى": "أَلِفْ مَقْصُورَةْ", "لا": "لَامْ أَلِفْ",
}
# Neuf lectures : trois lenteurs, et trois façons de finir (rien, un point, un point d'exclamation), qui changent la mélodie.
LENTEURS, FINS = (25, 35, 45), ("", ".", "!")
# Et quand aucune ne convient : toutes les autres lenteurs, sans point d'exclamation, qui fait souvent crier la voix. (La même demande redonne la même lecture ;
# un pour cent de lenteur en plus la change.)
ENCORE, FINS_CALMES = [v for v in range(22, 51) if v not in LENTEURS], ("", ".")
ESSAIS = sons.PRISES / "essais"


# Les noms des signes, dits seuls comme ceux des lettres, et les quelques mots de « L'alphabet arabe » qui ne sont dans aucun autre cours. À gauche, le nom du fichier ; au milieu, ce que lit
# la voix ; à droite, ce que le juge doit entendre (une tâ' marboûta à l'arrêt ne se dit pas), et sous quelle clé l'app le joue.
SIGNES = {
    "nom-fatha": ("فَتْحَةْ", "فَتْحَ", "nom:fatha"), "nom-kasra": ("كَسْرَةْ", "كَسْرَ", "nom:kasra"), "nom-damma": ("ضَمَّةْ", "ضَمَّ", "nom:damma"),
    "nom-soukoun": ("سُكُونْ", "سُكُون", "nom:soukoun"), "nom-chadda": ("شَدَّةْ", "شَدَّ", "nom:chadda"), "nom-tanwin": ("تَنْوِينْ", "تَنْوِين", "nom:tanwin"),
    "nom-fathatayn": ("فَتْحَتَيْنْ", "فَتْحَتَيْن", "nom:fathatayn"), "nom-kasratayn": ("كَسْرَتَيْنْ", "كَسْرَتَيْن", "nom:kasratayn"),
    "nom-dammatayn": ("ضَمَّتَيْنْ", "ضَمَّتَيْن", "nom:dammatayn"), "nom-harakat": ("حَرَكَاتْ", "حَرَكَات", "nom:harakat"), "nom-madd": ("مَدّْ", "مَدّ", "nom:madd"),
    "nom-madda": ("مَدَّةْ", "مَدَّ", "nom:madda"), "nom-khandjariyya": ("أَلِفْ خَنْجَرِيَّةْ", "أَلِف خَنْجَرِيَّ", "nom:khandjariyya"),
    "nom-qamariyya": ("لَامْ قَمَرِيَّةْ", "لَام قَمَرِيَّ", "nom:qamariyya"), "nom-chamsiyya": ("لَامْ شَمْسِيَّةْ", "لَام شَمْسِيَّ", "nom:chamsiyya"),
    "nom-wasl": ("هَمْزَةُ الْوَصْلْ", "هَمْزَةُ الْوَصْل", "nom:wasl"),
    "mot-fatha": ("فَتْحَةٌ", "فَتْحَةٌ", "فَتْحَةٌ"), "mot-kasra": ("كَسْرَةٌ", "كَسْرَةٌ", "كَسْرَةٌ"), "mot-soukoun": ("سُكُونٌ", "سُكُونٌ", "سُكُونٌ"), "mot-chadda": ("شَدَّةٌ", "شَدَّةٌ", "شَدَّةٌ"),
    "mot-madda": ("مَدَّةٌ", "مَدَّةٌ", "مَدَّةٌ"), "mot-qamar": ("الْقَمَرُ", "الْقَمَرُ", "الْقَمَرُ"),
}
# Des mots, pas des lettres à réciter : la lenteur des mots de l'app, puis de plus en plus posé.
LENTEURS_SIGNES = (10, 16, 22, 30)


def entree(texte: str, lenteur: str | None = None) -> dict:
    fournisseur, voix, vitesse, _ = sons.VOIX.split("|")
    return {"provider": fournisseur, "voice": voix, "rate": lenteur or vitesse, "text": texte}


def travaux(encore: str = "") -> list[tuple[Path, str, str | None]]:
    """Ce qui manque : (fichier, texte, lenteur) ; [encore] : seulement d'autres lectures de ces lettres."""
    if encore:
        noms = [(sons.noms()[l], NOMS[l]) for l in encore.split()]
        return [x for f, nom in noms for v in ENCORE for i, fin in enumerate(FINS_CALMES, 4) if not (x := (ESSAIS / f"{f}.{v}.{i}.webm", nom + fin, f"-{v}%"))[0].exists()]
    out = []
    for l, nom in NOMS.items():
        f = sons.noms()[l]
        out += [(ESSAIS / f"{f}.{v}.{i}.webm", nom + fin, f"-{v}%") for v in LENTEURS for i, fin in enumerate(FINS, 1)]
    return [x for x in out if not x[0].exists()]


def travaux_signes(encore: str = "") -> list[tuple[Path, str, str | None]]:
    """Huit lectures de chaque nom de signe ; [encore] : d'autres lenteurs pour ceux-là."""
    lenteurs = [v for v in range(8, 40) if v not in LENTEURS_SIGNES][::3] if encore else LENTEURS_SIGNES
    noms = encore.split() or list(SIGNES)
    out = [(ESSAIS / f"{f}.{v}.{i}.webm", SIGNES[f][0] + fin, f"-{v}%") for f in noms for v in lenteurs for i, fin in enumerate(FINS_CALMES, 4)]
    return [x for x in out if not x[0].exists()]


def demander(sec: bool, encore: str = "", signes: bool = False) -> int:
    a_faire = travaux_signes(encore) if signes else travaux(encore)
    print(len(a_faire), "enregistrements à demander,", sum(len(x[1]) for x in a_faire), "caractères")
    if sec:
        return 0
    import requests
    from generate_audio import Compteur, synthese

    ESSAIS.mkdir(parents=True, exist_ok=True)
    session, compteur, cle = requests.Session(), Compteur(), os.environ.get("GOOGLE_TTS_KEY", "cle-ajoutee-par-le-proxy")

    def un(x: tuple[Path, str, str | None]) -> str | None:
        f, texte, lenteur = x
        try:
            son = synthese(session, cle, compteur, entree(texte, lenteur))
        except RuntimeError as e:
            return f"{f.name} « {texte} » : {e}"
        f.with_suffix(".part").write_bytes(son)
        f.with_suffix(".part").rename(f)
        return None

    with ThreadPoolExecutor(4) as pool:
        rates = [r for r in pool.map(un, a_faire) if r]
    print(len(a_faire) - len(rates), "enregistrés ;", len(rates), "refusés", *rates, sep="\n  " if rates else " ")
    return 1 if rates else 0


# ---------------------------------------------------------------- le choix

# Ce que doit durer la voyelle du nom, en secondes : longue, comme un maître qui fait réciter l'alphabet, sans traîner. Pour les noms en « î » et en « oû »,
# et pour ع et غ, tout ce qui chante d'un seul tenant, avec la consonne d'après (« noûn » : 0,53).
VOYELLE = {**dict.fromkeys("بتثحخرطظفهي", 0.38), **dict.fromkeys("دذزصضقكلو", 0.32), **dict.fromkeys("جسشمن", 0.48), **dict.fromkeys("عغ", 0.43)}


def niveau(x: np.ndarray) -> np.ndarray:
    """La force du son, en décibels, toutes les 5 ms."""
    return np.array([20 * np.log10(np.sqrt(np.mean(x[i : i + 240] ** 2)) + 1e-3) for i in range(0, len(x) - 240, 120)])


def sans_silence(x: np.ndarray) -> np.ndarray:
    """La lecture, sans le silence de ses deux bouts ; rien d'autre n'est touché."""
    n = niveau(x)
    entend = n > n.max() - 40
    debut = next(i for i in range(len(entend)) if entend[i : i + 12].mean() > 0.8)
    fin = np.where(n > n.max() - 38)[0][-1]
    y = x[max(0, debut * 120 - 900) : fin * 120 + 2400].astype(float).copy()
    y[:240] *= np.linspace(0, 1, 240)
    y[-900:] *= np.linspace(1, 0, 900)
    return y


def attente_consonne_voyelle(x: np.ndarray) -> tuple[float, float, float]:
    """Ce que durent l'attente avant le premier son, la consonne du début et la voyelle longue qui la suit, en secondes : la voyelle est là quand la voix est forte
    entre 350 et 1500 Hz (le « b » qui vibre bouche fermée est fort, lui aussi, mais plus bas)."""
    f, w = np.fft.rfftfreq(480, 1 / sons.HZ), np.hanning(480)
    s = np.array([np.abs(np.fft.rfft(x[i : i + 480] * w)) ** 2 for i in range(0, len(x) - 480, 120)])
    tout, voyelle = 10 * np.log10(s[:, f >= 60].sum(1) + 1e-9), 10 * np.log10(s[:, (f >= 350) & (f < 1500)].sum(1) + 1e-9)
    fort = np.where(voyelle > voyelle.max() - 13)[0]
    v = max(np.split(fort, np.where(np.diff(fort) > 4)[0] + 1), key=len)
    debut = np.where(tout > tout.max() - 34)[0][0]
    return debut * 0.005, (v[0] - debut) * 0.005, len(v) * 0.005


def tenue(x: np.ndarray) -> float:
    """Le plus long morceau qui chante d'un seul tenant, en secondes."""
    n = niveau(x)
    fort = np.where(n > n.max() - 14)[0]
    return max(len(g) for g in np.split(fort, np.where(np.diff(fort) > 3)[0] + 1)) * 0.005


# On n'y touche plus : « noûn », que l'utilisateur trouve bien prononcé, et « ghayn », dont le « a » est plus ouvert que dans les autres lectures.
GARDEES = "نغ"


def lectures(lettre: str) -> list[Path]:
    """Les essais d'un nom, et la lecture gardée la dernière fois : on ne la remplace que par une meilleure."""
    f = sons.noms()[lettre]
    return sorted(ESSAIS.glob(f + ".*.*.webm")) + [p for p in [sons.PRISES / f"{f}.webm"] if p.exists()]


def hamza_finale(x: np.ndarray) -> tuple[float, float]:
    """La hamza de la fin : le temps que met la voyelle à se taire, en secondes, et la force du souffle quand la gorge se rouvre, en dB sous la voyelle (-99 : aucun)."""
    n = niveau(x)
    n = n - np.percentile(n, 99)
    a = np.where(n > -10)[0][-1]
    bas = np.where(n[a:] < -32)[0]
    if not len(bas):
        return (len(n) - a) * 0.005, -99.0
    lisse, creux, bosse, souffle = np.convolve(n, np.ones(4) / 4, "same"), 0.0, 6.0, -99.0
    for v in lisse[a + bas[0] : -2]:
        creux = min(creux, v)
        if v - creux > bosse:
            bosse, souffle = v - creux, float(v)
    return bas[0] * 0.005, souffle


def ouverture(x: np.ndarray) -> float:
    """À quel point la bouche s'ouvre sur la voyelle (premier formant, en Hz) : un « a » passe 550, un « è » reste en dessous."""
    import parselmouth

    f, n = parselmouth.Sound(x / 32768, sons.HZ).to_formant_burg(0.01, 5, 5000, 0.025), niveau(x)
    v = [f.get_value_at_time(1, i * 0.005) for i in np.where(n > n.max() - 9)[0]]
    v = [h for h in v if h == h and h < 1000]
    return float(np.percentile(v, 70)) if v else 0.0


def melodie(x: np.ndarray) -> tuple[float, float, float]:
    """La hauteur de la voix au plus haut, aux trois quarts et à la fin, en demi-tons au-dessus de 110 Hz."""
    import parselmouth

    hz = parselmouth.Sound(x / 32768, sons.HZ).to_pitch_ac(0.01, 60, pitch_ceiling=320).selected_array["frequency"]
    d = 12 * np.log2(hz[hz > 0] / 110)
    if len(d) < 8:
        return 99.0, 99.0, 99.0
    a, b, c = int(0.65 * len(d)), int(0.8 * len(d)), int(0.88 * len(d))
    return float(np.percentile(d, 95)), float(np.median(d[a : b + 1])), float(np.median(d[c:]))


def noter(lettre: str, brut: Path, sortie: Path) -> dict:
    """Une lecture, telle que l'app la jouera ([sortie]) : ce que le juge y entend, la durée de sa voyelle, sa mélodie. Plus le score est bas, mieux c'est."""
    y = sans_silence(sons.pcm(brut))
    sons.webm(sons.finir(y), sortie)
    q = sons._juge.juger(sortie, sons.ecrit_comme(lettre))
    attente, consonne, v = attente_consonne_voyelle(y)
    if lettre in "جسشمنعغ":
        v = tenue(y)
    haut, trois_quarts, fin = melodie(y)
    chant = 0.25 * max(0.0, fin + 4) + 0.12 * max(0.0, trois_quarts + 2) + 0.2 * max(0.0, haut - 13) + 0.1 * max(0.0, 3 - haut)
    ouvert, (chute, souffle) = ouverture(y), hamza_finale(y)
    score = 10 * len(q["fautes"]) - q["note"] + chant + 4 * max(0.0, attente - 0.2)
    if lettre in VOYELLE:  # pas « alif », ni les noms de deux mots
        score += 2 * abs(np.log(v / VOYELLE[lettre])) + 4 * max(0.0, consonne - 0.18)
    if lettre not in "جسشمن":  # les noms en « î » et en « oû »
        score += 0.01 * max(0.0, 540 - ouvert)
    if NOMS[lettre].endswith("اءْ"):
        # Le souffle : ni perdu, ni si fort qu'on croirait une syllabe de plus. Dans une voix humaine (AlNatiq), 24 et 34 dB sous la voyelle.
        score += 6 * max(0.0, chute - 0.07) + 0.05 * (min(18.0, max(0.0, -26 - souffle)) + max(0.0, souffle + 20))
    return {"prise": brut.stem, "f": sortie, "fautes": q["fautes"], "note": q["note"], "nette": q["nette"], "consonne": consonne, "voyelle": v, "ouverture": ouvert, "hamza": (chute, souffle),
            "melodie": (round(haut), round(fin)), "score": score}


NETTE = 0.75  # la probabilité, pour le juge, de la consonne dont il est le moins sûr
ENTENDU = ESSAIS / "entendu.json"  # ce que le second auditeur a déjà dit : il n'a que 500 demandes gratuites par jour
CONSIGNE = ("Tu es professeur d'arabe et phonéticien. Tu entends le nom d'une lettre de l'alphabet arabe, lu par une voix. Écris exactement ce que tu entends, en arabe vocalisé. Si le nom finit "
            "net par une hamza (la gorge se ferme), écris-la ; si la voix s'éteint sur la voyelle longue sans hamza, ne l'écris pas.")
QUESTION = "Réponds seulement par une ligne, au format « nom entendu, en arabe|durée de la voyelle : brève ou longue|naturel de 1 à 5 »."
CONSIGNE_SIGNES = "Tu es professeur d'arabe et phonéticien. Tu entends un ou deux mots arabes, lus par une voix. Écris exactement ce que tu entends, en arabe entièrement vocalisé, shadda comprise."
QUESTION_SIGNES = "Réponds seulement par une ligne, au format « mots entendus, en arabe vocalisé|consonne finale : simple ou double|naturel de 1 à 5 »."


def second_auditeur(prise: str, f: Path, consigne: str = CONSIGNE, question: str = QUESTION) -> list[str] | None:
    """[nom entendu, durée, naturel], ou None s'il ne répond pas."""
    import requests
    from second_lecteur import MODELE, URL

    deja = json.loads(ENTENDU.read_text(encoding="utf-8")) if ENTENDU.exists() else {}
    if prise not in deja:
        mp3 = subprocess.run(["ffmpeg", "-v", "error", "-i", str(f), "-ac", "1", "-ar", "24000", "-b:a", "64k", "-f", "mp3", "-"], capture_output=True).stdout
        son = {"type": "input_audio", "input_audio": {"data": base64.b64encode(mp3).decode(), "format": "mp3"}}
        corps = {"model": MODELE, "temperature": 0, "messages": [{"role": "system", "content": consigne}, {"role": "user", "content": [{"type": "text", "text": question}, son]}]}
        for essai in range(4):
            rep = requests.post(URL, json=corps, headers={"Authorization": f"Bearer {os.environ.get('GEMINI_API_KEY', 'cle-ajoutee-par-le-proxy')}"}, timeout=120)
            if rep.ok:
                break
            time.sleep(10 * (essai + 1))
        else:
            return None
        deja[prise] = [x.strip() for x in rep.json()["choices"][0]["message"]["content"].strip().splitlines()[-1].split("|")]
        ENTENDU.write_text(json.dumps(deja, ensure_ascii=False), encoding="utf-8")
    return deja[prise]


def reconnu(lettre: str, entendu: list[str] | None) -> bool:
    """Le second auditeur a écrit ce nom, le trouve naturel, et, pour un nom en « â' », entend une voyelle longue."""
    nu = lambda t: re.sub("[\u064b-\u0652\u0670 .]", "", t)
    if not entendu or len(entendu) < 3 or nu(entendu[0]) != nu(NOMS[lettre]) or entendu[2][:1] not in "45":
        return False
    return entendu[1].startswith("long") or not NOMS[lettre].endswith("اءْ")


def garder() -> int:
    """La meilleure lecture de chaque nom : dans l'ordre des scores, la première que le second auditeur reconnaît (parmi les huit premières)."""
    tmp, manque, travaux_ = Path(tempfile.mkdtemp()), 0, [(l, p) for l in NOMS if l not in GARDEES for p in lectures(l)]
    with ProcessPoolExecutor(4, initializer=sons._pret) as ex:
        notes = list(ex.map(noter, *zip(*travaux_), [tmp / p.name for _, p in travaux_], chunksize=4))
    for l, nom in NOMS.items():
        r = sorted((x for (k, _), x in zip(travaux_, notes) if k == l), key=lambda x: x["score"])
        if not r:
            continue
        justes = [x for x in r if not x["fautes"]] or r[:1]
        nettes = [x for x in justes if x["nette"] >= NETTE] or justes
        m = nettes[0] if l in "ثظغ" else next((x for x in nettes[:8] if x["score"] < nettes[0]["score"] + 1 and reconnu(l, second_auditeur(x["prise"], x["f"]))), nettes[0])
        print(nom, m["prise"], f"note {m['note']:.2f}, consonnes {m['nette']:.2f}, consonne {m['consonne'] * 1000:.0f} et voyelle {m['voyelle'] * 1000:.0f} ms, souffle {m['hamza'][1]:.0f} dB, mélodie {m['melodie']}", "" if l in "ثظغ" else second_auditeur(m["prise"], m["f"]), [x[:3] for x in m["fautes"]] or "")
        manque += bool(m["fautes"])
        fichier = sons.noms()[l]
        if m["prise"] != fichier:  # la lecture déjà gardée ne se copie pas sur elle-même
            for dossier in (sons.PRISES, sons.DOSSIER):
                shutil.copyfile(m["f"], dossier / f"{fichier}.webm")
    return 1 if manque else 0


def noter_signe(nom: str, brut: Path, sortie: Path) -> dict:
    """Une lecture d'un nom de signe : ce que le juge y entend, sa mélodie, l'attente avant le premier son."""
    y = sans_silence(sons.pcm(brut))
    sons.webm(sons.finir(y), sortie)
    q = sons._juge.juger(sortie, SIGNES[nom][1])
    # Une tâ' marboûta à l'arrêt se dit « ah » : le souffle allonge un peu la dernière voyelle, et ce n'est pas une faute.
    dernier = sum(len(m) for m in phones(SIGNES[nom][1]) if m) - 1
    fin_ah = [x for x in q["fautes"] if SIGNES[nom][0].endswith("ةْ") and x[0] == "longue" and x[2] == "longue" and x[1] == f"a n° {dernier}"]
    q["fautes"] = [x for x in q["fautes"] if x not in fin_ah]
    haut, trois_quarts, fin = melodie(y)
    n = niveau(y)
    attente = next(i for i in range(len(n)) if n[i] > n.max() - 25) * 0.005
    score = 10 * len(q["fautes"]) + 0.5 * len(fin_ah) - q["note"] + 0.25 * max(0.0, fin + 4) + 0.12 * max(0.0, trois_quarts + 2) + 0.2 * max(0.0, haut - 13) + 4 * max(0.0, attente - 0.15)
    return {"prise": brut.stem, "f": sortie, "fautes": q["fautes"], "note": q["note"], "nette": q["nette"], "melodie": (round(haut), round(fin)), "duree": len(y) / sons.HZ, "score": score}


def compris(nom: str, entendu: list[str] | None) -> int:
    """0 : le second auditeur a écrit autre chose que ce nom de signe (sans regarder les voyelles ni l'article) ; sinon, ce qu'il pense de son naturel, de 1 à 5."""
    nu = lambda t: " ".join(re.sub("^ال", "", m) for m in re.sub("[\u064b-\u0652\u0670.ـ]", "", t).replace("ه", "ة").replace("ى", "ا").replace("أ", "ا").split())
    if not entendu or SequenceMatcher(None, nu(entendu[0]), nu(SIGNES[nom][0])).ratio() < 0.9:
        return 0
    return int((re.findall("[1-5]$", entendu[-1]) or ["1"])[0]) if "1 à 5" not in entendu[-1] else 1


def garder_signes() -> int:
    """La meilleure lecture de chaque nom de signe, dans tools/lire/voix/ et dans l'app, et sa clé dans sons.json."""
    tmp, manque = Path(tempfile.mkdtemp()), 0
    travaux_ = [(f, p) for f in SIGNES for p in sorted(ESSAIS.glob(f + ".*.*.webm"))]
    with ProcessPoolExecutor(4, initializer=sons._pret) as ex:
        notes = list(ex.map(noter_signe, *zip(*travaux_), [tmp / p.name for _, p in travaux_], chunksize=4))
    index = json.loads(sons.INDEX.read_text(encoding="utf-8"))
    for f, (texte, _, cle) in SIGNES.items():
        r = sorted((x for (k, _), x in zip(travaux_, notes) if k == f), key=lambda x: x["score"])
        if not r:
            print("rien pour", f)
            manque += 1
            continue
        justes = [x for x in r if not x["fautes"]] or r[:2]
        nettes = [x for x in justes if x["nette"] >= NETTE] or justes
        ecoute = lambda x: second_auditeur(x["prise"], x["f"], CONSIGNE_SIGNES, QUESTION_SIGNES)
        # Parmi les meilleures pour le juge : la première qu'il reconnaît et trouve naturelle, sinon la plus naturelle de celles qu'il reconnaît.
        m = next((x for x in nettes[:4] if compris(f, ecoute(x)) >= 4), None) or max(nettes[:4], key=lambda x: compris(f, ecoute(x)))
        print(texte, m["prise"], f"note {m['note']:.2f}, consonnes {m['nette']:.2f}, {m['duree']:.2f} s, mélodie {m['melodie']}", [x[:3] for x in m["fautes"]] or "", ecoute(m), "" if compris(f, ecoute(m)) >= 3 else "*** à écouter", f"({len(justes)}/{len(r)} sans faute)")
        manque += bool(m["fautes"])
        for dossier in (sons.PRISES, sons.DOSSIER):
            shutil.copyfile(m["f"], dossier / f"{f}.webm")
        index[cle] = [f]
    sons.INDEX.write_text(json.dumps(index, ensure_ascii=False, indent=0) + "\n", encoding="utf-8")
    return 1 if manque else 0


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--demander", action="store_true")
    p.add_argument("--sec", action="store_true", help="dire ce qui serait demandé, sans rien envoyer")
    p.add_argument("--encore", default="", metavar="LETTRES", help="avec --demander ou --sec : d'autres lectures de ces lettres")
    p.add_argument("--garder", action="store_true")
    p.add_argument("--signes", action="store_true", help="les noms des signes, au lieu de ceux des lettres")
    a = p.parse_args()
    if a.demander or a.sec:
        return demander(a.sec, a.encore, a.signes)
    if a.garder:
        return garder_signes() if a.signes else garder()
    p.print_help()
    return 0


if __name__ == "__main__":
    sys.exit(main())
