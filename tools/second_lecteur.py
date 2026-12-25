#!/usr/bin/env python3
"""Un second lecteur, indépendant : un modèle Gemini gratuit refait les exercices sans voir les réponses et relit les textes.

    python3 tools/second_lecteur.py exercices [--cours medine-t4/l15]     refait les exercices à choix, à l'aveugle
    python3 tools/second_lecteur.py textes fiches|saisies|ordres|tris|mots|analyses|tableaux|dialogues|regles|explications
    python3 tools/second_lecteur.py reponses [--cours medine-t4/l15]      répond aux questions « écris en arabe », à l'aveugle : montre ce que l'app refuserait
    python3 tools/second_lecteur.py sons [--cours …]                      écrit ce qu'il entend, sans connaître le texte
    python3 tools/second_lecteur.py bilan                                 ce qui reste à regarder à la main

Tout est repris où on l'avait laissé (dossier `--etat`, par défaut `build/second-lecteur`, hors du dépôt).

Un désaccord n'est pas une faute : le modèle se trompe dans 2 % des exercices. Chaque signalement se vérifie à la main
(grammaire, dictionnaire, support du professeur) avant de corriger. Pour savoir s'il lit vraiment, `textes` glisse des voyelles
fausses dans 3 % des entrées et compte celles qu'il trouve (75 % en décembre).

Clé : secret réseau pour `generativelanguage.googleapis.com` (« Authorization: Bearer », ajouté par le proxy), enregistré sur
l'environnement « Default » (la clé des voix, elle, est sur « language-learning-app ») ; sinon variable GEMINI_API_KEY. Quotas gratuits (décembre) : 500 demandes par jour et 15 par minute pour chaque modèle
« flash-lite », 20 par jour pour les autres ; ils reviennent à minuit, heure du Pacifique. Les refus « 503 » comptent aussi.
Quand ils sont épuisés, Gemma a son propre quota (16 000 jetons lus par minute) : `--modele gemma-4-31b-it --par-minute 5 --taille 10`.
Il est lent (environ 100 s par demande) et ne voit bien les voyelles que par petits paquets (10 fiches : 4 fautes sur 4 ; 30 : 4 sur 10).
"""
import argparse
import base64
import json
import os
import random
import re
import subprocess
import sys
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent
CONTENU = RACINE / "app/src/main/assets/content/ar"
URL = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
LETTRES = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
MODELE = "gemini-3.5-flash-lite"

CONSIGNE_EXERCICES = """Tu es un professeur d'arabe classique (grammaire : nahw et sarf), très rigoureux. Voici des exercices d'une application pour francophones, sans la solution.
Pour chaque exercice, donne la lettre de la bonne réponse. Si une AUTRE option est aussi juste (grammaire et sens, compte tenu de la traduction donnée), mets toutes les lettres justes. Si aucune n'est juste, mets « - ».
Ajoute une remarque très courte seulement si l'énoncé, une voyelle, un cas ou la traduction contient une faute certaine, ou s'il manque la phrase dont parle la question.
Réponds par une ligne par exercice, sans rien d'autre, au format : numéro|lettres|remarque (vide s'il n'y en a pas)."""

CONSIGNE_TEXTES = """Tu es un professeur d'arabe classique (nahw et sarf) et un correcteur de français, très rigoureux. {quoi}
Lis chaque entrée mot par mot : chaque voyelle (harakat), le cas grammatical selon la fonction, l'accord, le genre, la hamza, le sens de la traduction, la règle énoncée. Certaines entrées contiennent une faute : trouve-les. Ne signale que des fautes CERTAINES, pas des préférences de style.
Pas des fautes : la voyelle finale écrite en fin de phrase ; la hamza de liaison écrite avec sa voyelle au début (اِ, اُ) ou sans voyelle au milieu ; les mots isolés au nominatif avec tanwin ; هٰذَا écrit avec un petit alif ; « accusatif » dit d'un verbe (مَنْصُوبٌ).
Réponds par une ligne par entrée, dans l'ordre, sans rien d'autre : « numéro|ok » ou « numéro|FAUTE|ce qui est faux → la bonne forme »."""

CONSIGNE_REPONSES = """Tu es un très bon élève d'arabe classique, francophone. Voici des questions d'une application : traduis en arabe, ou réponds en arabe, en suivant la consigne (les mots à employer, la personne à qui l'on parle). « ____ » : écris seulement ce qui manque.
Écris la réponse la plus naturelle, en arabe correct, avec toutes les voyelles. S'il existe une seconde réponse aussi juste et courante, donne-la aussi.
Réponds par une ligne par question, sans rien d'autre, au format : numéro|réponse|seconde réponse (vide s'il n'y en a pas)."""

CONSIGNE_SONS = """Tu es phonéticien, spécialiste de l'arabe standard. On te donne des enregistrements numérotés d'une voix de synthèse. Écris exactement ce que tu entends, en arabe, avec toutes les voyelles brèves (harakat), la shadda et le tanwin, y compris la voyelle finale. Ne corrige pas, ne devine pas le mot le plus courant : si la voix dit une voyelle inattendue, écris cette voyelle."""

SORTES = {
    "fiches": ("des fiches de vocabulaire : mot arabe = traduction ; genre ; pluriel ; note ; exemple ; synonymes ; contraires.", 45),
    "saisies": ("des saisies : « consigne ou phrase française » ⇒ réponse arabe attendue ; puis d'autres réponses acceptées. Contrôle que chacune est juste et répond à la consigne.", 50),
    "ordres": ("des phrases à remettre en ordre : « phrase française » ⇒ ordres arabes acceptés.", 70),
    "tris": ("des tris corrigés : la consigne, puis chaque catégorie entre crochets avec ses cartes. Contrôle que chaque carte est à sa place.", 35),
    "mots": ("des exercices « touche le mot » corrigés : consigne, « phrase » (sens) ⇒ les mots à toucher (aucun oublié, aucun en trop).", 50),
    "analyses": ("des analyses grammaticales (iʿrāb) corrigées : la phrase (sens) ⇒ chaque mot avec sa fonction, son cas, sa marque.", 25),
    "tableaux": ("des tableaux de conjugaison ou de déclinaison remplis (« | » entre les cases, « // » entre les lignes).", 14),
    "dialogues": ("des dialogues et des textes : chaque réplique arabe = sa traduction.", 7),
    "regles": ("des écrans de règles. Contrôle surtout : la règle est-elle vraie, les exemples l'illustrent-ils, le français dit-il le sens exact ?", 16),
    "explications": ("des explications affichées après la réponse d'un exercice de grammaire.", 80),
}


# ---------------------------------------------------------------- lecture du contenu

def propre(t: str | None) -> str:
    return re.sub(r"\{ar\|([^}]*)\}", r"\1", t or "")


def texte(o) -> str:
    if not isinstance(o, dict):
        return propre(o)
    a, f = o.get("ar") or "", propre(o.get("fr"))
    return (a + (" = " if a and f else "") + f).strip()


def ecrans(cours: str | None) -> list[dict]:
    r = []
    for f in sorted(CONTENU.glob("*/*/*.json")):
        if cours and not str(f.relative_to(CONTENU)).startswith(cours.rstrip("/") + "/"):
            continue
        d = json.loads(f.read_text(encoding="utf-8"))
        if isinstance(d, dict):
            r += d.get("screens", [])
    return r


def elements(cours: str | None) -> dict[str, dict]:
    r = {}
    for f in sorted(CONTENU.glob("*/*/items.json")):
        d = json.loads(f.read_text(encoding="utf-8"))
        for i in d if isinstance(d, list) else d.get("items", []):
            r[i["id"]] = i | {"_ici": not cours or str(f.relative_to(CONTENU)).startswith(cours.rstrip("/") + "/")}
    return r


def exercices(s: list[dict]) -> list[dict]:
    """L'énoncé et les choix, mélangés, sans la solution (gardée à part dans `ok`)."""
    par_id, hasard, r = {x["id"]: x for x in s}, random.Random(3), []

    def ajouter(x: dict, question: str, choix: list[str], justes: set[int]) -> None:
        ordre = list(range(len(choix)))
        if x["type"] != "true_false":
            hasard.shuffle(ordre)
        contexte = x.get("context") or {}
        avant = ""
        if contexte.get("dialogue") in par_id:
            d = par_id[contexte["dialogue"]]
            noms = {k: (v.get("name") if isinstance(v, dict) else v) for k, v in (d.get("speakers") or {}).items()}
            avant = "[Dialogue : " + " / ".join(f"{noms.get(l.get('speaker'), l.get('speaker'))} : {l['ar']}" for l in d["lines"])[:5000] + "] "
        elif contexte:
            return  # une image ou un son : on ne peut pas répondre par écrit
        r.append({"id": x["id"], "q": avant + question, "o": [choix[k] for k in ordre], "ok": sorted(LETTRES[n] for n, k in enumerate(ordre) if k in justes)})

    for x in s:
        t = x["type"]
        if t in ("question", "multi") and x.get("choices"):
            q = " ".join(z for z in (texte(x.get("prompt")), propre(x.get("instruction")), f"({propre(x['hint'])})" if x.get("hint") else "") if z)
            ajouter(x, q + (" [plusieurs réponses justes possibles]" if t == "multi" else ""), [texte(c) for c in x["choices"]], set(x["answers"]) if t == "multi" else {x["answer"]})
        elif t == "true_false":
            ajouter(x, "Vrai ou faux ? " + texte(x["statement"]), ["vrai", "faux"], {0 if x["answer"] else 1})
        elif t == "fill_gap" and x.get("options") and len(x["gaps"]) == 1:
            q = propre(x.get("instruction")) + " Complète : " + x["sentence"].replace("{0}", "____") + (f" (sens : {texte(x['fr'])})" if x.get("fr") else "")
            ajouter(x, q, x["options"], {k for k, o in enumerate(x["options"]) if o in x["gaps"][0]["answers"]})
    return r


def saisies(s: list[dict]) -> list[dict]:
    """Les questions à écrire, sans les réponses (gardées à part dans `ok`)."""
    par_id, r = {x["id"]: x for x in s}, []
    for x in s:
        if x["type"] != "typing" or not x.get("answers") or x.get("ask") == "audio":
            continue
        contexte = x.get("context") or {}
        avant = ""
        if contexte.get("dialogue") in par_id:
            avant = "[Texte : " + " / ".join(l["ar"] for l in par_id[contexte["dialogue"]]["lines"])[:5000] + "] "
        elif contexte:
            continue
        morceaux = (propre(x.get("instruction")), texte(x.get("question")), (x.get("sentence") or "").replace("{0}", "____"), texte(x.get("fr")), f"({propre(x['hint'])})" if x.get("hint") else "")
        r.append({"id": x["id"], "q": avant + " · ".join(z for z in morceaux if z), "ok": x["answers"]})
    return r


def ecrit(t: str) -> str:
    """Ce que l'app compare : sans voyelles, sans ponctuation, formes de la hamza et du yā' final confondues."""
    t = re.sub("[أإآٱ]", "ا", re.sub("[\u064b-\u0655\u0670\u0640]", "", t)).replace("ى", "ي").replace("ؤ", "و").replace("ئ", "ي").replace("ة", "ه")
    return re.sub(r"\s+", " ", re.sub("[^\u0621-\u064a ]", " ", t)).strip()


def entrees(sorte: str, s: list[dict], it: dict[str, dict]) -> list[dict]:
    r = []
    nom = lambda i: it[i]["ar"] if i in it else str(i)
    if sorte == "fiches":
        for i, x in it.items():
            if x["_ici"]:
                r.append({"id": i, "t": f"{x['ar']} = {propre(x['fr'])}" + "".join(
                    f" ; {n} {v}" for n, v in (("genre", x.get("gender")), ("pluriel", x.get("plural")), ("note :", propre(x.get("note"))), ("exemple :", texte(x.get("example"))),
                                               ("synonymes :", ", ".join(map(nom, x.get("synonyms", [])))), ("contraires :", ", ".join(map(nom, x.get("antonyms", []))))) if v)})
        return r
    for x in s:
        t = x["type"]
        if sorte == "saisies" and t == "typing" and x.get("answers"):
            q = " ".join(z for z in (propre(x.get("instruction")), texte(x.get("question")), texte(x.get("sentence")), texte(x.get("fr"))) if z)
            r.append({"id": x["id"], "t": f"« {q} » ⇒ {x['answers'][0]}" + (" ; accepté aussi : " + " / ".join(x["answers"][1:7]) if x["answers"][1:] else "")})
        elif sorte == "ordres" and t == "order":
            r.append({"id": x["id"], "t": f"« {texte(x.get('fr'))} » ⇒ " + " / ".join(" ".join(a) for a in x["answers"][:5])})
        elif sorte == "tris" and t == "sort":
            c = [texte(z) for z in x["categories"]]
            r.append({"id": x["id"], "t": propre(x.get("instruction")) + " " + " ; ".join(f"[{c[k]}] " + ", ".join(
                nom(z["item"]) if z.get("item") else texte(z) for z in x["cards"] if z["category"] == k) for k in range(len(c)))})
        elif sorte == "mots" and t == "spot":
            r.append({"id": x["id"], "t": f"{propre(x.get('instruction'))} « {' '.join(x['words'])} » ({texte(x.get('fr'))}) ⇒ " + " + ".join(x["words"][k] for k in x["answers"])})
        elif sorte == "analyses" and t == "analysis":
            r.append({"id": x["id"], "t": " ".join(x["words"]) + f" ({texte(x.get('fr'))}) ⇒ " + " ; ".join(
                x["words"][c["word"]] + " : " + ", ".join(texte(p["ask"]) + " → " + texte(p["choices"][p["answer"]]) for p in c["steps"]) for c in x["targets"])})
        elif sorte == "tableaux" and t == "fill_table":
            r.append({"id": x["id"], "t": propre(x.get("instruction")) + " " + " | ".join(texte(c) for c in x["columns"]) + " // " + " // ".join(
                " | ".join(z.get("given") or " ou ".join(z["answers"]) for z in l["cells"]) + (f" ({texte(l['fr'])})" if l.get("fr") else "") for l in x["rows"])})
        elif sorte == "dialogues" and t == "dialogue":
            r.append({"id": x["id"], "t": " // ".join(f"{l['ar']} = {texte(l.get('fr'))}" for l in x["lines"])})
        elif sorte == "explications" and x.get("explain"):
            r.append({"id": x["id"], "t": propre(x["explain"])})
        elif sorte == "regles" and t == "tip":
            bouts = []

            def cueillir(o, cle: str = "") -> None:
                if isinstance(o, str) and cle not in ("type", "icon", "tone", "color", "item", "image"):
                    bouts.append(propre(o))
                elif isinstance(o, dict):
                    if set(o) & {"ar", "fr"} and all(isinstance(v, str) for v in o.values()):
                        bouts.append(texte(o))
                    else:
                        [cueillir(v, k) for k, v in o.items()]
                elif isinstance(o, list):
                    [cueillir(v) for v in o]
            cueillir(x.get("blocks", []))
            r.append({"id": x["id"], "t": propre(x.get("title")) + " — " + " // ".join(b for b in bouts if b)})
    return r


# ---------------------------------------------------------------- dialogue avec le modèle

class Lecteur:
    def __init__(self, modele: str, par_minute: float) -> None:
        self.modele, self.pas = modele, 60 / par_minute
        self.verrou, self.suivant, self.arret = threading.Lock(), time.time(), threading.Event()

    def demander(self, consigne: str, contenu) -> str | None:
        corps = {"model": self.modele, "temperature": 0, "reasoning_effort": "high",
                 "messages": [{"role": "system", "content": consigne}, {"role": "user", "content": contenu}]}
        cle = os.environ.get("GEMINI_API_KEY")
        cmd = ["curl", "-sS", "-m", "290", "-w", "\n%{http_code}", "-H", "Content-Type: application/json", "--data-binary", "@-", URL]
        if cle:
            cmd[1:1] = ["-H", f"Authorization: Bearer {cle}"]
        for essai in range(6):
            with self.verrou:
                t = max(time.time(), self.suivant)
                self.suivant = t + self.pas
            time.sleep(max(0.0, t - time.time()))
            if self.arret.is_set():
                return None
            r = subprocess.run(cmd, input=json.dumps(corps), capture_output=True, text=True).stdout.rsplit("\n", 1)
            if r[-1] == "200":
                return re.sub(r"(?s)<thought>.*?(</thought>|$)", "", json.loads(r[0])["choices"][0]["message"].get("content") or "")
            if r[-1] == "429" and re.search("PerDay|per day", r[0]):
                if not self.arret.is_set():
                    print("Quota gratuit du jour épuisé : relancer demain (il revient à minuit, heure du Pacifique).", flush=True)
                self.arret.set()
                return None
            m = re.search(r"retry in ([\d.]+)s", r[0])
            time.sleep(float(m[1]) + 2 if m else 8 * (essai + 1))
        return None


def lignes(reponse: str) -> dict[int, list[str]]:
    r = {}
    for l in reponse.splitlines():
        m = re.match(r"\s*(\d+)\s*[|｜]\s*(.*)$", l)
        if m:
            r[int(m[1])] = [z.strip() for z in m[2].split("|")]
    return r


def lire(fichier: Path) -> list[dict]:
    return [json.loads(l) for l in fichier.read_text(encoding="utf-8").splitlines()] if fichier.exists() else []


def par_lots(lecteur: Lecteur, tout: list[dict], taille: int, sortie: Path, traiter) -> None:
    fait = {x["id"] for x in lire(sortie)}
    reste = [x for x in tout if x["id"] not in fait]
    lots = [reste[k:k + taille] for k in range(0, len(reste), taille)]
    print(f"{len(tout)} entrées, {len(reste)} à lire, {len(lots)} demandes.", flush=True)
    verrou = threading.Lock()

    def un(lot: list[dict]) -> None:
        r = traiter(lot)
        if r:
            with verrou, sortie.open("a", encoding="utf-8") as f:
                f.writelines(json.dumps(x, ensure_ascii=False) + "\n" for x in r)
    with ThreadPoolExecutor(4) as pool:
        list(pool.map(un, lots))
    print(f"{len(lire(sortie))} lues en tout.")


def planter(t: str, hasard: random.Random) -> tuple[str, str] | None:
    """Change une voyelle : rend le texte et le mot faux."""
    p = [m for m in re.finditer("[\u064e\u064f\u0650\u064c\u064d]", t)]
    if len(p) < 3:
        return None
    m = hasard.choice(p)
    n = {"\u064e": "\u064f\u0650", "\u064f": "\u064e\u0650", "\u0650": "\u064e\u064f", "\u064c": "\u064d", "\u064d": "\u064c"}[m.group()]
    q = t[:m.start()] + hasard.choice(n) + t[m.end():]
    fin = q.find(" ", m.end())
    return q, q[max(0, q.rfind(" ", 0, m.start())):fin if fin > 0 else None].strip()


def main() -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    p.add_argument("quoi", choices=["exercices", "textes", "reponses", "sons", "bilan"])
    p.add_argument("sorte", nargs="?", choices=sorted(SORTES))
    p.add_argument("--cours", help="seulement ce cours ou ce chapitre (medine-t4, medine-t4/l15)")
    p.add_argument("--ids", type=Path, help="seulement les identifiants de ce fichier JSON")
    p.add_argument("--modele", default=MODELE)
    p.add_argument("--par-minute", type=float, default=13)
    p.add_argument("--taille", type=int, help="nombre d'entrées par demande (sinon selon la sorte)")
    p.add_argument("--etat", type=Path, default=RACINE / "build/second-lecteur")
    a = p.parse_args()
    a.etat.mkdir(parents=True, exist_ok=True)
    lecteur, voulus = Lecteur(a.modele, a.par_minute), set(json.loads(a.ids.read_text())) if a.ids else None
    garder = lambda l: [x for x in l if voulus is None or x["id"] in voulus]

    if a.quoi == "exercices":
        def refaire(lot: list[dict]) -> list[dict]:
            q = "\n".join(f"{n}. {x['q']}\n   " + " ".join(f"{LETTRES[k]}) {o}" for k, o in enumerate(x["o"])) for n, x in enumerate(lot, 1))
            r = lignes(lecteur.demander(CONSIGNE_EXERCICES, q) or "")
            return [{"id": x["id"], "ok": x["ok"], "r": sorted(set(re.findall("[A-Z]", r[n][0]))), "n": " ".join(r[n][1:]), "q": x["q"][-300:], "o": x["o"]} for n, x in enumerate(lot, 1) if n in r]
        par_lots(lecteur, garder(exercices(ecrans(a.cours))), a.taille or 45, a.etat / "exercices.jsonl", refaire)
    elif a.quoi == "textes":
        if not a.sorte:
            p.error("préciser la sorte de textes")
        quoi, taille = SORTES[a.sorte]
        hasard = random.Random()

        def relire(lot: list[dict]) -> list[dict]:
            y = [(x, planter(x["t"], hasard) if hasard.random() < 0.03 else None) for x in lot]
            r = lignes(lecteur.demander(CONSIGNE_TEXTES.format(quoi="Voici " + quoi), "\n".join(f"{n}. {f[0] if f else x['t']}" for n, (x, f) in enumerate(y, 1))) or "")
            return [{"id": x["id"], "t": x["t"], "plantee": f[1] if f else None, "v": " | ".join(r[n])} for n, (x, f) in enumerate(y, 1) if n in r]
        par_lots(lecteur, garder(entrees(a.sorte, ecrans(a.cours), elements(a.cours))), a.taille or taille, a.etat / f"textes-{a.sorte}.jsonl", relire)
    elif a.quoi == "reponses":
        def repondre(lot: list[dict]) -> list[dict]:
            r = lignes(lecteur.demander(CONSIGNE_REPONSES, "\n".join(f"{n}. {x['q']}" for n, x in enumerate(lot, 1))) or "")
            return [{"id": x["id"], "q": x["q"][-300:], "ok": x["ok"], "r": [z for z in r[n][:2] if z]} for n, x in enumerate(lot, 1) if n in r]
        par_lots(lecteur, garder(saisies(ecrans(a.cours))), a.taille or 40, a.etat / "reponses.jsonl", repondre)
    elif a.quoi == "sons":
        sys.path.insert(0, str(RACINE / "tools"))
        import generate_audio as g
        m = [{"id": Path(e["file"]).stem, "texte": e["text"], "f": g.fichier(e)} for e in json.loads(g.MANIFESTE.read_text(encoding="utf-8"))]
        if a.cours:
            ici = " ".join(re.findall("[\u0621-\u0652\u0670\u0671 ]+", json.dumps([ecrans(a.cours), [x for x in elements(a.cours).values() if x["_ici"]]], ensure_ascii=False)))
            m = [x for x in m if x["texte"].strip(" .؟!") in ici]

        def entendre(lot: list[dict]) -> list[dict]:
            c = [{"type": "text", "text": f"Voici {len(lot)} enregistrements. Réponds seulement par une ligne par enregistrement, au format « numéro|ce que tu entends »."}]
            for n, x in enumerate(lot, 1):
                mp3 = subprocess.run(["ffmpeg", "-v", "error", "-i", str(x["f"]), "-ac", "1", "-ar", "16000", "-b:a", "32k", "-f", "mp3", "-"], capture_output=True).stdout
                c += [{"type": "text", "text": f"Enregistrement {n} :"}, {"type": "input_audio", "input_audio": {"data": base64.b64encode(mp3).decode(), "format": "mp3"}}]
            r = lignes(lecteur.demander(CONSIGNE_SONS, c) or "")
            return [{"id": x["id"], "texte": x["texte"], "entendu": r[n][0]} for n, x in enumerate(lot, 1) if n in r]
        par_lots(lecteur, garder([x for x in m if x["f"]]), 40, a.etat / "sons.jsonl", entendre)
    else:
        for x in (e := lire(a.etat / "exercices.jsonl")):
            if x["r"] != x["ok"] or x["n"]:
                print(f"{x['id']} | attendu {''.join(x['ok'])}, donné {''.join(x['r']) or '-'} | {x['q']} | " + " ; ".join(f"{LETTRES[k]}) {o}" for k, o in enumerate(x["o"])) + f" | {x['n']}")
        print(f"{len(e)} exercices refaits, {sum(x['r'] != x['ok'] for x in e)} désaccords.")
        for x in (e := lire(a.etat / "reponses.jsonl")):
            x["refus"] = [z for z in x["r"] if ecrit(z) not in {ecrit(y) for y in x["ok"]}]
            if x["refus"]:
                print(f"{x['id']} | {x['q']} | l'app refuserait : " + " / ".join(x["refus"]) + " | accepté : " + " / ".join(x["ok"][:3]) + f" ({len(x['ok'])})")
        print(f"{len(e)} questions à écrire, {sum(bool(x['refus']) for x in e)} avec une réponse refusée (juste ou non : à vérifier).")
        for f in sorted(a.etat.glob("textes-*.jsonl")):
            l = lire(f)
            faux = [x for x in l if not x["v"].lower().startswith("ok")]
            for x in faux:
                if not x["plantee"]:
                    print(f"{x['id']} | {x['t'][:300]} | {x['v']}")
            print(f"{f.stem} : {len(l)} lues, {sum(not x['plantee'] for x in faux)} signalements ; fautes glissées exprès : {sum(bool(x['plantee']) for x in faux)} trouvées sur {sum(bool(x['plantee']) for x in l)}.")
    return 0


if __name__ == "__main__":
    sys.exit(main())
