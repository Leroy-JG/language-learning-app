#!/usr/bin/env python3
"""Écrit le contenu du cours « L'alphabet arabe » : lettres.json, c01.json … c10.json et mots.json (docs/alphabet.md).

    python3 tools/lire/cours.py            écrit et contrôle
    python3 tools/lire/cours.py --texte F  écrit en plus tout le cours en clair dans le fichier F, pour la relecture

Le texte des leçons est dans chapitres_*.py, les lettres et les signes dans lettres.py. Contrôlé ici, en plus de la validation de l'app
(`validateContent`) : deux choix d'une question d'écoute ne se disent jamais pareil, et tout mot entendu est enregistré dans l'app.
"""
import argparse
import json
import re
import sys
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parent.parent / "ecoute"))
from atelier import CONTENU, LETTRES, PAR_ID, SIGNES, T, nfc  # noqa: E402
from chapitres_1_3 import chapitre_1, chapitre_2, chapitre_3  # noqa: E402
from chapitres_4_6 import chapitre_4, chapitre_5, chapitre_6  # noqa: E402
from chapitres_7_10 import chapitre_7, chapitre_8, chapitre_9, chapitre_10  # noqa: E402
from formes import formes_a_fond, rappels_de_formes  # noqa: E402
from manches import bilan, controle_manches, manches  # noqa: E402
from prononciation import phones  # noqa: E402
from sons import COMME, LONGUES_SEULES, SEULES, fichier  # noqa: E402

DOSSIER = CONTENU / "lire"
SONS = json.loads((DOSSIER / "sons.json").read_text(encoding="utf-8"))
MARQUES = "\u064b\u064c\u064d\u064e\u064f\u0650\u0651\u0652\u0670"


def dit(ar: str) -> str:
    """Comment on le prononce : deux écritures de même son ne peuvent pas s'opposer dans une question d'écoute."""
    ar = COMME.get(ar, ar)
    seule = next((v for v, signe in (SEULES | LONGUES_SEULES).items() if signe == ar), None)
    return seule or " ".join(s for m in phones(ar) if m for s in m)


def enregistre(ar: str) -> bool:
    ar = COMME.get(ar, ar)
    return nfc(ar) in SONS or ar in SONS or fichier(ar).exists()


def rappels(chapitres: list) -> None:
    """Chaque leçon, sauf la première et les bilans, commence par une lettre passée à écrire de mémoire. Une lettre revient après une
    leçon, puis deux, quatre, huit… : la plus en retard passe d'abord. Ses autres formes viennent quand on les a tracées."""
    vues: dict[str, dict] = {}
    n = 0
    for c in chapitres:
        for l in c.lecons:
            n += 1
            prete = [(v["ecart"], k) for k, v in vues.items() if n - v["derniere"] >= v["ecart"]]
            if prete and l.sorte != "review":
                k = max(vues, key=lambda k: ((n - vues[k]["derniere"]) / vues[k]["ecart"], -list(vues).index(k)))
                v = vues[k]
                l.rappel(k, v["formes"][v["fois"] % len(v["formes"])])
                v["fois"] += 1
                v["derniere"], v["ecart"] = n, v["ecart"] * 2
            for e in l.ecrans:
                if e["type"] != "trace" or e["letter"] in ("lamalif",):
                    continue
                v = vues.setdefault(e["letter"], {"derniere": n, "ecart": 1, "formes": [], "fois": 0})
                cles = {f["trace"]: f["id"] for f in PAR_ID[e["letter"]]["forms"]}
                v["formes"] += [cles[t] for t in e["forms"] if cles[t] not in v["formes"]]
                if e.get("memory"):
                    v["derniere"] = n


# Le mot qu'on écrit au doigt pour finir une leçon : déjà assemblé ou lu, assez court pour tenir sous le doigt (« mot=sens » si le sens n'est pas dans les cours).
MOTS_AU_DOIGT = {
    "c01": "l05 بَابٌ l06 لَبَنٌ l07 نَابٌ=une_canine_(la_dent_pointue)",
    "c02": "l01 مَالٌ=de_l'argent,_des_biens l02 بَلَدٌ l03 بَاتَ l04 بِنْتٌ l05 نَامَ l06 بِنْتٌ",
    "c03": "l01 وَلَدٌ l02 دِينٌ l04 نَارٌ l05 سَرِيرٌ l06 بَيْتٌ l07 دَرْسٌ l08 يَوْمٌ",
    "c04": "l01 كَلْبٌ l02 فِيلٌ l03 رَجُلٌ l04 سُكَّرٌ l06 كِتَابٌ l07 نَجْمٌ",
    "c05": "l01 أُمٌّ l02 سُؤَالٌ l03 نَهْرٌ l04 سَمَكَةٌ l05 مَتَى=quand_? l06 أَنْتَ=toi_(à_un_homme) l07 أَيْنَ=où_?",
    "c06": "l02 حِمَارٌ l04 عَيْنٌ l06 سَاعَةٌ l07 شَمْسٌ",
    "c07": "l01 لُغَةٌ=une_langue_(qu'on_parle) l02 أُخْتٌ l03 قَمَرٌ l06 ثَوْبٌ l07 هٰذَا l08 غُرْفَةٌ l09 قَلَمٌ",
    "c08": "l02 قَمِيصٌ l03 طَالِبٌ l04 ضَيْفٌ l05 ظَهْرٌ l07 بَيْضَةٌ l08 طَالِبٌ",
    "c09": "l01 الْبَيْتُ=la_maison l02 السَّلَامُ=la_paix l04 شُكْرًا l07 الْبَيْتُ=la_maison",
    "c10": "l03 شَهْرٌ l05 طَالِبٌ l06 قَمَرٌ",
}


def au_doigt(chapitres: list) -> None:
    """Demande de l'utilisateur (30 décembre) : toucher des lettres déjà dessinées n'apprend ni leur forme dans le mot, ni si elles s'attachent. Une leçon où l'on
    lit des mots finit donc par un mot entier à écrire soi-même. La première fois, on dit comment s'y prendre."""
    premier = True
    for c in chapitres:
        t = MOTS_AU_DOIGT[f"c{c.numero:02d}"].split()
        for l, mot in zip(t[::2], t[1::2]):
            lecon = next(x for x in c.lecons if x.id.endswith(l))
            if premier:
                lecon.note("Écrire un mot entier", "Écris de droite à gauche, sans lever le doigt tant que les lettres s'attachent. Les points viennent ensuite, puis les voyelles.",
                           {"dessin": "mot", "ar": "لَبَنٌ"}, "Chaque lettre prend la forme de sa place : au début, au milieu, à la fin, ou toute seule.")
                premier = False
            lecon.mot(*mot.replace("_", " ").split("="))
            if lecon.ecrans[-2]["type"] == "note" and lecon is chapitres[-1].lecons[-1]:
                lecon.glisse()
                lecon.ecrans[-2:] = [lecon.ecrans[-1], lecon.ecrans[-2]]  # « Tu sais lire l'arabe » reste le dernier mot du cours


def ouvre_bilans(chapitres: list) -> None:
    """La leçon qui ferme un chapitre s'ouvre sur un mot : on va vérifier (demande de l'utilisateur, 30 décembre). Dessous, les lettres du chapitre, à toucher."""
    for c in chapitres:
        l = c.lecons[-1]
        lettres = [PAR_ID[x]["ar"] for k in c.lecons for x in k.nouveau if x in PAR_ID and x != "lamalif"]
        texte = "Il est temps de vérifier tout ce que tu as appris depuis la première lettre." if c is chapitres[-1] else "Il est temps de vérifier ce que tu as appris dans ce chapitre."
        l.insere(0, lambda l=l: l.note("C'est l'heure du bilan", texte, *([{"dessin": "alphabet", "ar": " ".join(lettres)}] if lettres else [])))


def suites(chapitres: list[dict]) -> list[tuple[str, str]]:
    """Les mots qui montrent la lettre d'après une orpheline : (orpheline, mot)."""
    return [(o, m) for c in chapitres for l in c["lessons"] for e in l.get("screens", []) if e["type"] == "note" for b in e["blocks"] if b.get("name") == "suite" for o, *mots in [b["ar"].split()] for m in mots]


def signes_seuls(chapitres: list[dict]) -> list[str]:
    """Les signes à relier à leur nom, chacun sur son petit cercle (« ◌َ »)."""
    return list(dict.fromkeys(p["left"] for c in chapitres for l in c["lessons"] for e in l.get("screens", []) if e["type"] == "match" for p in e["pairs"] if p["left"].startswith("\u25cc")))


def controle(chapitres: list[dict]) -> list[str]:
    fautes = []
    for c in chapitres:
        for l in c["lessons"]:
            for e in l.get("screens", []):
                t = e["type"]
                if t == "listen":
                    if not enregistre(e["sound"]):
                        fautes.append(f"{e['id']} : pas de son pour {e['sound']}")
                    d = [dit(x) for x in e["choices"]]
                    if len(set(d)) != len(d):
                        fautes.append(f"{e['id']} : deux choix se disent pareil {e['choices']}")
                    if dit(e["sound"]) != d[0]:
                        fautes.append(f"{e['id']} : le son n'est pas la réponse")
                elif t == "see":
                    d = [dit(x) for x in e["sounds"]]
                    if len(set(d)) != len(d):
                        fautes.append(f"{e['id']} : deux sons pareils {e['sounds']}")
                    if dit(e["ar"]) != d[0]:
                        fautes.append(f"{e['id']} : le premier son n'est pas ce qui est écrit")
                    fautes += [f"{e['id']} : pas de son pour {x}" for x in e["sounds"] if not enregistre(x)]
                elif t == "same":
                    fautes += [f"{e['id']} : pas de son pour {x}" for x in (e["first"], e["second"]) if not enregistre(x)]
                    if (e["first"] == e["second"]) != (dit(e["first"]) == dit(e["second"])):
                        fautes.append(f"{e['id']} : {e['first']} et {e['second']} s'écrivent autrement mais se disent pareil")
                    if e["first"] == e["second"] and len(SONS.get(e["first"], [])) < 2 and " " not in e["first"] and len(e["first"]) <= 3:
                        fautes.append(f"{e['id']} : une seule prise pour {e['first']}, deux fois le même enregistrement")
                elif t == "read":
                    fautes += [f"{e['id']} : pas de son pour {x['ar']}" for x in e["items"] if not enregistre(x.get("sound") or x["ar"])]
                elif t in ("build", "word"):
                    if not enregistre(e["word"]):
                        fautes.append(f"{e['id']} : pas de son pour {e['word']}")
                elif t == "ask" and e.get("sound") and not enregistre(e["sound"]):
                    fautes.append(f"{e['id']} : pas de son pour {e['sound']}")
                elif t == "note":
                    for b in e["blocks"]:
                        for x in b.get("items", []):
                            s = x.get("sound") or x["ar"]
                            # Une lettre seule qu'on ne peut pas dire (une chadda) se regarde ; un mot doit pouvoir s'écouter.
                            if sum(c not in MARQUES for c in s) > 1 and any(m in s for m in MARQUES) and not enregistre(s) and T not in s:
                                fautes.append(f"{e['id']} : à toucher, mais sans son : {s}")
    return fautes


def mots_dessines(chapitres: list[dict]) -> dict:
    """Chaque mot des formes, dessiné par HarfBuzz comme sur le téléphone, la lettre à montrer à part."""
    import numpy as np
    import uharfbuzz as hb
    from traces import _fonte, _noms, contours, mise_en_forme, polygone, svg

    out = {}
    for l in LETTRES:
        for f in l["forms"]:
            mot = f.get("word")
            if not mot:
                continue
            place = _place(mot, l, f)
            b = hb.Buffer()
            b.add_str(mot)
            b.direction, b.script, b.language = "rtl", "Arab", "ar"
            b.cluster_level = hb.BufferClusterLevel.CHARACTERS
            hb.shape(_fonte, b, {})
            lettre, reste, x = [], [], 0
            for i, p in zip(b.glyph_infos, b.glyph_positions):
                nom = _noms[i.codepoint]
                marque = mot[i.cluster] in MARQUES
                (lettre if i.cluster in place and not marque else reste).extend(contours(nom, x + p.x_offset, -p.y_offset))
                x += p.x_advance
            tout = np.concatenate([polygone(c) for c in lettre + reste])
            (x0, y0), (x1, y1) = tout.min(0), tout.max(0)
            out[f"{mot}#{l['id']}.{f['id']}"] = {"cadre": [int(x0), int(y0), int(x1 - x0), int(y1 - y0)], "reste": svg(reste), "lettre": svg(lettre)}
            if not lettre:
                raise SystemExit(f"{mot} : {l['ar']} introuvable")
    for orpheline, mot in suites(chapitres):
        # La lettre d'après la première orpheline de cette sorte, à part : c'est sa forme qu'on regarde.
        lettre, reste, x, suivante = [], [], 0, mot.index(orpheline) + 1
        b = hb.Buffer()
        b.add_str(mot)
        b.direction, b.script, b.language = "rtl", "Arab", "ar"
        b.cluster_level = hb.BufferClusterLevel.CHARACTERS
        hb.shape(_fonte, b, {})
        for i, p in zip(b.glyph_infos, b.glyph_positions):
            (lettre if i.cluster == suivante else reste).extend(contours(_noms[i.codepoint], x + p.x_offset, -p.y_offset))
            x += p.x_advance
        tout = np.concatenate([polygone(c) for c in lettre + reste])
        (x0, y0), (x1, y1) = tout.min(0), tout.max(0)
        out[f"{mot}>{orpheline}"] = {"cadre": [int(x0), int(y0), int(x1 - x0), int(y1 - y0)], "reste": svg(reste), "lettre": svg(lettre)}
    for mot in dict.fromkeys(m for t in MOTS_AU_DOIGT.values() for m in [x.split("=")[0] for x in t.split()[1::2]] + ["لَبَنٌ"]):
        b = hb.Buffer()
        b.add_str(mot)
        b.direction, b.script, b.language = "rtl", "Arab", "ar"
        b.cluster_level = hb.BufferClusterLevel.CHARACTERS
        hb.shape(_fonte, b, {})
        rangs = {k: n for n, k in enumerate(sorted({i.cluster for i in b.glyph_infos if mot[i.cluster] not in MARQUES}))}
        parts, x = {"lettre": [], "reste": [], "signes": []}, 0
        for i, p in zip(b.glyph_infos, b.glyph_positions):
            ou = "signes" if mot[i.cluster] in MARQUES else ("lettre", "reste")[rangs[i.cluster] % 2]
            parts[ou].extend(contours(_noms[i.codepoint], x + p.x_offset, -p.y_offset))
            x += p.x_advance
        tout = np.concatenate([polygone(c) for q in parts.values() for c in q])
        (x0, y0), (x1, y1) = tout.min(0), tout.max(0)
        out[mot] = {"cadre": [int(x0), int(y0), int(x1 - x0), int(y1 - y0)]} | {k: svg(v) for k, v in parts.items()}
    # Un signe seul : dessiné, et non écrit. Écrit en grand dans une case, il n'est pas à la même hauteur sur tous les téléphones : sous Android 8, la kasra sortait de sa case.
    # Tous dans le même cadre : le cercle reste à la même place, le signe se voit au-dessus ou au-dessous.
    seuls = {s: [contours(nom, x, y) for nom, x, y in mise_en_forme(s)] for s in signes_seuls(chapitres)}
    tout = np.concatenate([polygone(c) for morceaux in seuls.values() for m in morceaux for c in m])
    (x0, y0), (x1, y1) = tout.min(0), tout.max(0)
    for s, (signe, cercle) in seuls.items():
        out[s] = {"cadre": [int(x0), int(y0), int(x1 - x0), int(y1 - y0)], "reste": svg(cercle), "lettre": svg(signe)}
    return out


def _place(mot: str, l: dict, f: dict) -> set[int]:
    """Où est la lettre dans le mot : à la place que dit la forme."""
    cible = {"hamza": {"seule": "ء", "alif_haut": "أ", "alif_bas": "إ", "madda": "آ", "waw": "ؤ", "ya": "ئ"}.get(f["id"], "")}.get(l["id"], l["ar"])
    lettres = [i for i, c in enumerate(mot) if c not in MARQUES]
    if l["id"] == "lamalif":
        i = next(k for k, a in enumerate(lettres[:-1]) if mot[a] == "ل" and mot[lettres[k + 1]] == "ا")
        return {lettres[i], lettres[i + 1]}
    orph = set("ادذرزوأإآؤءىة")
    for k, i in enumerate(lettres):
        if mot[i] != cible:
            continue
        avant = k > 0 and mot[lettres[k - 1]] not in orph
        apres = k + 1 < len(lettres) and mot[i] not in orph and mot[lettres[k + 1]] != "ء"
        forme = "milieu" if avant and apres else "debut" if apres else "fin" if avant else "seule"
        if l["id"] == "hamza" or forme == f["id"]:
            return {i}
    raise SystemExit(f"{mot} ne montre pas {l['ar']} ({f['id']})")


def clair(chapitres: list[dict]) -> str:
    """Tout le cours en texte simple, écran par écran."""
    o = []
    net = lambda t: re.sub(r"\{ar\|([^}]*)}", r"\1", t or "")
    for c in chapitres:
        o.append(f"\n# {c['number']}. {net(c['title'])} — {net(c['goal'])}")
        for l in c["lessons"]:
            o.append(f"\n## {l['id']} {net(l['title'])} ({l['kind']}) nouveau : {' '.join(l.get('introduces', []))} | cartes : {len(l.get('cards', []))}")
            if "round" in l:
                lit = lambda x: f"{x['ar'] + ' ' if 'ar' in x else ''}{'« ' + x['latin'] + ' » [' + x['ipa'] + ']' if 'latin' in x else ''}".strip()
                if "legend" in l["round"]:
                    o.append(f"LÉGENDE {l['round']['legend'].get('text', '')} {' ; '.join(lit(x) + ' ' + x.get('caption', '') for x in l['round']['legend']['tiles'])}")
                for q in l["round"]["questions"]:
                    o.append(f"{q['id'].split('#')[1]} {'VOIS' if l['round']['game'] == 'sound' else 'ÉCOUTE ' + q['right']['sound'] + ' →'} {lit(q['right'])} / {' / '.join(map(lit, q['others']))}")
                continue
            for e in l["screens"]:
                n, t = e["id"].split("#")[1], e["type"]
                if t == "note":
                    corps = " / ".join(net(b["text"]) if b["type"] == "text" else f"[dessin {b['name']} {b.get('ar', '')}]" if b["type"] == "figure" else "[" + " ; ".join(f"{i['ar']} {net(i.get('label'))} [{i.get('ipa', '')}]" for i in b["items"]) + "]" for b in e["blocks"])
                    o.append(f"{n} NOTE « {net(e['title'])} » {corps}")
                elif t == "letter":
                    o.append(f"{n} LETTRE {e['letter']} {' '.join(e['syllables'])} — {net(e.get('text'))}")
                elif t == "mouth":
                    o.append(f"{n} BOUCHE « {net(e['title'])} » {' '.join(e['letters'])} : {' '.join(map(net, e['steps']))} | Essaie : {net(e.get('tryIt'))}")
                elif t == "forms":
                    o.append(f"{n} FORMES {e['letter']} {' '.join(e['forms'])} — {net(e.get('text'))}")
                elif t == "trace":
                    o.append(f"{n} TRACE {' '.join(e['forms'])}{' de mémoire' if e.get('memory') else ''}")
                elif t == "write":
                    o.append(f"{n} ÉCRIS {e['form']} × {e['times']}")
                elif t == "read":
                    o.append(f"{n} LIS " + " ; ".join(f"{i['ar']} = {i.get('fr', '')}{' @' + i['icon'] if i.get('icon') else ''}" for i in e["items"]))
                elif t == "find":
                    o.append(f"{n} TROUVE « {net(e['ask'])} » {'[' + e['letter'] + (', nom écrit' if e.get('named') else ', au son') + '] ' if e.get('letter') else ''}{' | '.join(('*' if k in e['hits'] else '') + x for k, x in enumerate(e['cells']))}")
                elif t == "listen":
                    o.append(f"{n} ÉCOUTE {' / '.join(e['choices'])}  ({net(e.get('explain'))})")
                elif t == "see":
                    o.append(f"{n} VOIS {e['ar']} → sons {' / '.join(e['sounds'])}  ({net(e.get('explain'))})")
                elif t == "same":
                    o.append(f"{n} PAREIL ? {e['first']} {e['second']} ({net(e.get('explain'))})")
                elif t == "build":
                    o.append(f"{n} ASSEMBLE {e['word']} = {' + '.join(e['parts'])} (+ {' '.join(e.get('extra', []))}) {e.get('fr', '')}")
                elif t == "word":
                    o.append(f"{n} ÉCRIS AU DOIGT {e['word']} {e.get('fr', '')}")
                elif t == "match":
                    o.append(f"{n} RELIE « {net(e['ask'])} » " + " ; ".join(f"{p['left']} ↔ {net(p['right'])}" for p in e["pairs"]))
                elif t == "ask":
                    o.append(f"{n} QUESTION « {net(e['ask'])} » {e.get('ar', '')}{'[' + e['letter'] + ', au son]' if e.get('letter') else ''} : {' / '.join(map(net, e['choices']))}  ({net(e.get('explain'))})")
                elif t == "order":
                    o.append(f"{n} RANGE « {net(e['ask'])} » {' '.join(e['items'])}")
    return "\n".join(o) + "\n"


def main() -> None:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("--texte", type=Path)
    a = p.parse_args()
    ecrits = [f() for f in (chapitre_1, chapitre_2, chapitre_3, chapitre_4, chapitre_5, chapitre_6, chapitre_7, chapitre_8, chapitre_9, chapitre_10)]
    formes_a_fond(ecrits)
    rappels_de_formes(ecrits)
    rappels(ecrits)
    au_doigt(ecrits)
    ouvre_bilans(ecrits)
    chapitres = [c.json() for c in ecrits]
    manches(ecrits, chapitres, enregistre)
    ecrit = lambda nom, d: (DOSSIER / nom).write_text(json.dumps(d, ensure_ascii=False, indent=1) + "\n", encoding="utf-8")
    ecrit("lettres.json", {"letters": LETTRES, "signs": SIGNES})
    for c in chapitres:
        ecrit(f"c{c['number']:02d}.json", c)
    mots = mots_dessines(chapitres)
    (DOSSIER / "mots.json").write_text("{\n" + ",\n".join(f"{json.dumps(k, ensure_ascii=False)}:{json.dumps(v, ensure_ascii=False, separators=(',', ':'))}" for k, v in mots.items()) + "\n}\n", encoding="utf-8")
    fautes = controle(chapitres) + controle_manches(chapitres, dit, enregistre)
    print("\n".join(fautes))
    print(bilan(chapitres))
    lecons = [l for c in chapitres for l in c["lessons"]]
    print(sum(l["kind"] != "speed" for l in lecons), "leçons,", sum(l["kind"] == "speed" for l in lecons), "manches,", sum(len(l.get("screens", [])) for l in lecons), "écrans,",
          [sum(len(l.get("cards", [])) for l in c["lessons"]) for c in chapitres], "cartes,", len(mots), "mots dessinés,", len(fautes), "à revoir")
    if a.texte:
        a.texte.write_text(clair(chapitres), encoding="utf-8")


if __name__ == "__main__":
    main()
