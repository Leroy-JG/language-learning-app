"""Les lettres sous toutes leurs formes, dans les leçons de « L'alphabet arabe » (demandes de l'utilisateur, 30 décembre ; docs/alphabet.md § 4 et 9).

« C'est crucial dans l'écriture et la lecture de l'arabe de connaître les lettres sous toutes leurs formes. » Trois choses s'ajoutent donc à ce que disent les chapitres :
1. chaque forme s'écrit cinq fois, à différents moments de la leçon où on la trace ;
2. la leçon d'une lettre la fait retrouver sous chacune de ses formes : la place de chacune, dans de vrais mots, au milieu de lettres qui lui ressemblent ;
3. les formes déjà vues reviennent ensuite dans toutes les leçons, de plus en plus espacées.
"""
import json
from functools import cache

from atelier import CONTENU, DANS_LE_MOT, ELEMENTS, HAMZAS, PAR_ID, SIGNES_POSES, T, nfc
from lettres import ALPHABET, ORPHELINES

PAR_AR = {l["ar"]: l for l in PAR_ID.values()}
SEULES = ORPHELINES + "أإآؤءىة"  # rien ne s'attache après elles
# Le même corps avec un autre signe : dans une chasse, on ne sait plus si c'est elle.
ECARTES = {nfc(m) for m in "بَالَ نَكِرَةٌ حَرْفٌ عَلَمٌ".split()}  # un sens qui gêne, ou un mot de grammaire : ici on ne fait que reconnaître des lettres
TROMPEUSES = {"alif": "أإآى", "waw": "ؤ", "ya": "ئى", "ha": "ة", "lam": "أإآ"}
# Quand un mot peut se lire en entier : les signes déjà vus, d'après la leçon qui les apporte.
SIGNE_DE = {"\u064c": "tanwin_oun", "\u0652": "sukun", "\u0651": "shadda_a", "\u064b": "tanwin_an", "\u064d": "tanwin_in", "\u0670": "petit_alif"}


def nue(mot: str) -> str:
    return SIGNES_POSES.sub("", mot)


def places(mot: str, ar: str) -> list[str]:
    """Sous quelles formes la lettre [ar] est écrite dans ce mot."""
    m, out = nue(mot), []
    for i, c in enumerate(m):
        if c == ar:
            avant, apres = i > 0 and m[i - 1] not in SEULES, i + 1 < len(m) and c not in SEULES and m[i + 1] != "ء"
            out.append("milieu" if avant and apres else "debut" if apres else "fin" if avant else "seule")
    return out


@cache
def vocabulaire() -> tuple[str, ...]:
    """De vrais mots, courts, dans l'ordre où les cours les enseignent : tome 1, puis tome 2. Ni noms propres, ni {ar|لا}, où l'on ne voit ni le lâm ni l'alif."""
    out: dict[str, None] = {}
    for niveau in ("medine-t1", "medine-t2"):
        for f in sorted((CONTENU / "ar" / niveau).rglob("items.json")):
            d = json.loads(f.read_text(encoding="utf-8"))
            for it in d["items"] if isinstance(d, dict) else d:
                mot = nfc(it["ar"])
                if " " not in mot and 3 <= len(nue(mot)) <= 4 and T not in mot and "ال" != mot[:2] and not any(x in nue(mot) for x in ("لا", "لأ", "لإ", "لآ")) and not ELEMENTS[mot][0][:1].isupper() and mot not in ECARTES:
                    out.setdefault(mot)
    return tuple(out)


def lisible(mot: str, vu: set[str]) -> bool:
    """L'élève a-t-il vu toutes ses lettres et tous ses signes ?"""
    if any(c in mot and s not in vu for c, s in SIGNE_DE.items()):
        return False
    return all((c in HAMZAS and "hamza" in vu) or (c in PAR_AR and PAR_AR[c]["id"] in vu) for c in nue(mot))


def pareilles(id: str, vu: set[str], n: int = 3) -> list[str]:
    """Des lettres déjà vues qui lui ressemblent le plus : d'abord par le dessin, puis par le son, puis les autres."""
    connues = [PAR_AR[a]["id"] for a in ALPHABET if PAR_AR[a]["id"] in vu and PAR_AR[a]["id"] != id]
    l = PAR_ID[id]
    return list(dict.fromkeys([x for x in l.get("look", []) + l.get("near", []) if x in connues] + connues))[:n]


def mots_avec(id: str, vu: set[str], deja: set[str]) -> list[str]:
    """Six mots : trois où est la lettre, à des places différentes, et trois où ses sosies prennent sa place. Des mots qu'on peut déjà lire, si possible."""
    ar, sosies = PAR_ID[id]["ar"], [PAR_ID[x]["ar"] for x in PAR_ID[id].get("look", []) if x in PAR_ID]
    rang = lambda m: (m in deja, not lisible(m, vu), sum(PAR_AR[c]["id"] not in vu for c in nue(m) if c in PAR_AR), vocabulaire().index(m))
    # Une lettre qu'il n'a pas vue et qui ressemble à celle-ci tromperait l'élève : `ك` à côté de `ل`, tant qu'on ne la connaît pas.
    trompe = set(TROMPEUSES.get(id, "")) | {PAR_ID[x]["ar"] for x in PAR_ID[id].get("look", []) if x in PAR_ID and x not in vu}
    clair = [m for m in vocabulaire() if not trompe & set(nue(m))]
    avec = sorted((m for m in clair if nue(m).count(ar) == 1), key=rang)
    justes: list[str] = []
    formes = [f["id"] for f in PAR_ID[id]["forms"]][::-1]
    for place in formes + formes[:1] if len(formes) == 2 else formes:
        m = next((m for m in avec if places(m, ar) == [place] and m not in justes), None)
        if m:
            justes.append(m)
    # Aucun mot court ne finit par غ attaché : un autre mot prend la place.
    justes += [m for m in avec if m not in justes][: 3 - len(justes)]
    sans = sorted((m for m in clair if ar not in nue(m)), key=lambda m: (not any(s in nue(m) for s in sosies),) + rang(m))
    faux: list[str] = []
    for m in sans:
        if len(faux) < 3 and all(nue(m) != nue(x) for x in faux) and sum(nue(m)[0] == nue(x)[0] for x in faux) < 2:
            faux.append(m)
    # Jamais trois justes à la suite : l'ordre est fixe, la grille se lit de droite à gauche.
    a, b = justes[:3], faux
    return [x for x in [b[0], a[0], b[1], a[1], *(a[2:3]), b[2]] if x]


# ---------------------------------------------------------------- écrire chaque forme cinq fois

PAR_LECON = 3  # pas plus de nouvelles lignes d'écriture dans une leçon : les trois formes attachées d'une lettre ; le reste passe à une prochaine leçon


def _tracees(l) -> list[tuple[str, str, int]]:
    """Ce que la leçon fait tracer avec le modèle : (lettre, forme, rang de l'écran)."""
    out = []
    for i, e in enumerate(l.ecrans):
        if e["type"] == "trace" and not e.get("memory"):
            formes = {f["trace"]: f["id"] for f in PAR_ID[e["letter"]]["forms"]}
            out += [(e["letter"], formes[t], i) for t in e["forms"]]
    return out


def _ranges(l, debut: int, a_faire: list) -> list[int]:
    """Où glisser chaque écran, à intervalles réguliers entre l'écran [debut] et la dernière lecture de la leçon ; jamais une question à côté d'un écran qui montre la même lettre, ni
    deux lignes d'écriture à la suite."""
    n = len(a_faire)
    fin = max((i for i, e in enumerate(l.ecrans) if e["type"] == "read"), default=len(l.ecrans) - 1)
    # Jamais entre une explication et ce qui la met en pratique.
    montre = ("note", "letter", "forms", "mouth")
    libres = [i for i in range(debut + 1, fin + 1) if not l.ecrans[i].get("glisse") and l.ecrans[i - 1]["type"] not in montre] or [min(debut + 1, len(l.ecrans))]
    out: list[int] = []
    ligne = -1  # la dernière ligne d'écriture qu'on a placée
    for k, (lettre, _) in enumerate(a_faire):
        vise = min(len(libres) - 1, round((k + 0.6) * len(libres) / n))
        autour = lambda i: [e for e in (l.ecrans[i - 1], l.ecrans[i] if i < len(l.ecrans) else None) if e]
        if lettre == "ligne":
            bon = lambda i: i > ligne and all(e["type"] != "write" for e in autour(i))
        else:
            bon = lambda i: lettre is None or all(e.get("letter") != lettre for e in autour(i))
        # La place voulue, sinon la plus proche qui convienne ; jamais avant ce qu'on a déjà placé.
        possibles = [i for i in libres if i >= (out[-1] if out else 0)]
        place = min((i for i in possibles if bon(i)), key=lambda i: (abs(libres.index(i) - vise), i), default=max(possibles, default=libres[-1]))
        ligne = place if lettre == "ligne" else ligne
        out.append(place)
    return out


def _glisse(l, a_faire: list, debut: int) -> None:
    """[a_faire] : (la lettre qu'on interroge et qui ne doit pas se voir juste à côté, ou rien ; ce qui écrit l'écran)."""
    for place, (_, ecrit) in reversed(list(zip(_ranges(l, debut, a_faire), a_faire))):
        l.insere(place, ecrit)


def formes_a_fond(chapitres: list) -> None:
    vu: set[str] = set()
    deja: set[str] = set()
    file: list[tuple[str, str]] = []  # les formes qu'il reste à écrire cinq fois, dans une prochaine leçon
    prevues: set[tuple[str, str]] = set()  # celles qui le sont déjà, ou le seront
    for c in chapitres:
        for l in c.lecons:
            vu |= set(l.nouveau)
            if l.sorte == "review":
                continue
            tracees = _tracees(l)
            ecrites = {(e["letter"], e["form"]) for e in l.ecrans if e["type"] == "write"}
            ici = [(x, f) for x, f, _ in tracees if (x, next(g["trace"] for g in PAR_ID[x]["forms"] if g["id"] == f)) not in ecrites]
            ici = [t for t in sorted(dict.fromkeys(ici), key=lambda t: t[0] not in l.nouveau) if t not in prevues]
            prevues |= set(ici)
            lettres = list(dict.fromkeys(x for x, _ in ici))
            choisies, file = (ici + file)[:PAR_LECON], (ici + file)[PAR_LECON:]
            for x in lettres:
                formes = [f for y, f, _ in tracees if y == x and f != "seule"]
                questions = []
                if formes and x not in ("hamza", "tamarbuta", "maqsura", "lamalif"):
                    orpheline = len(PAR_ID[x]["forms"]) == 2
                    # Une lettre qui n'est là que pour montrer comment on s'attache (bâ', dans la leçon du lâm) a sa chasse dans des mots, sans plus.
                    sienne = x in l.nouveau or not any(y in PAR_ID for y in l.nouveau)
                    if sienne and not orpheline and not any(e["type"] == "match" and "place" in e["ask"] for e in l.ecrans):
                        questions.append(lambda x=x: l.places(x))
                    voisines = [i for i in [x] + [PAR_AR[a]["id"] for a in ORPHELINES] if i in vu]
                    if orpheline and len(set(voisines)) >= 3:
                        questions.append(lambda v=list(dict.fromkeys(voisines))[:4]: l.attachees(v))
                    mots = mots_avec(x, vu, deja)
                    deja |= set(mots)
                    questions.append(lambda x=x, m=mots: l.dans_des_mots(x, m))
                    if sienne and not orpheline and len(pareilles(x, vu)) >= 2 and sum(y in l.nouveau for y in lettres) < 2:
                        questions.append(lambda x=x: l.quelle(x, "milieu", pareilles(x, vu)))
                siennes = [(y, f) for y, f in choisies if y == x]
                a_faire = []
                # Une question, une ligne d'écriture, une question… : jamais deux lignes à la suite.
                for k in range(max(len(siennes), len(questions))):
                    a_faire += [(None, questions[k])] if k < len(questions) else []
                    a_faire += [("ligne", lambda t=siennes[k]: l.ecris(*t))] if k < len(siennes) else []
                if a_faire:
                    _glisse(l, a_faire, max(i for y, _, i in _tracees(l) if y == x) + 1)
            restes = [t for t in choisies if t[0] not in lettres]
            if restes:
                _glisse(l, [("ligne", lambda t=t: l.ecris(*t)) for t in restes], 2)
    if file:
        raise SystemExit(f"formes jamais écrites cinq fois : {file}")


# ---------------------------------------------------------------- y revenir

COMBIEN = {"letter": 1, "ear": 1, "sign": 2, "read": 2, "review": 3}


def rappels_de_formes(chapitres: list) -> None:
    """Une à trois questions par leçon sur des formes déjà vues : la lettre d'une forme, la forme d'une place, la place dans un mot. Une forme revient deux leçons plus tard,
    puis quatre, puis huit ; un bilan reprend d'abord les lettres de son chapitre."""
    vu: set[str] = set()
    formes: dict[tuple[str, str], dict] = {}
    n = tour = 0
    for c in chapitres:
        du_chapitre = {x for l in c.lecons for x in l.nouveau}
        for l in c.lecons:
            n += 1
            vu |= set(l.nouveau)
            pretes = [k for k, v in formes.items() if k[0] not in l.nouveau]
            en_retard = lambda k: (l.sorte == "review" and k[0] not in du_chapitre, formes[k]["fois"], -(n - formes[k]["derniere"]) / formes[k]["ecart"])
            choisies: list[tuple[str, str]] = []
            for k in sorted((k for k in pretes if l.sorte == "review" or n - formes[k]["derniere"] >= formes[k]["ecart"]), key=en_retard):
                if len(choisies) < COMBIEN[l.sorte] and k[0] not in {x for x, _ in choisies}:
                    choisies.append(k)
            a_faire = []
            for k in choisies:
                x, f = k
                v = formes[k]
                v["fois"] += 1
                v["derniere"], v["ecart"] = n, v["ecart"] * 2
                orpheline, tour = len(PAR_ID[x]["forms"]) == 2, tour + 1
                mot = next((m for m in vocabulaire() if lisible(m, vu) and places(m, PAR_ID[x]["ar"]) == [f] and (f != "seule" or nue(m)[-1] == PAR_ID[x]["ar"])), None)
                if tour % 3 == 0 and mot and not (orpheline and f == "seule"):
                    ou = "Au milieu" if f == "milieu" or (orpheline and nue(mot)[-1] != PAR_ID[x]["ar"]) else "Au début" if f == "debut" else "À la fin"
                    a_faire.append((x, lambda x=x, m=mot, ou=ou: l.ou(x, m, ou)))
                elif f != "seule" and (tour % 3 == 1 and not orpheline or len(pareilles(x, vu)) < 2):
                    a_faire.append((x, lambda x=x, f=f: l.forme(x, f)))
                else:
                    a_faire.append((x, lambda x=x, f=f, v=pareilles(x, vu): l.quelle(x, f, v)))
            if a_faire:
                _glisse(l, a_faire, 1)
            for x, f, _ in _tracees(l):
                # La lettre seule se demande par son nom : pas pour celles qui se nomment pareil (ه et ح).
                if x not in ("hamza", "tamarbuta", "maqsura", "lamalif") and not (f == "seule" and (len(PAR_ID[x]["forms"]) == 2 or x in ("ha", "hha", "ta", "tta", "zza"))):
                    formes.setdefault((x, f), {"derniere": n, "ecart": 2, "fois": 0})


__all__ = ["DANS_LE_MOT", "formes_a_fond", "rappels_de_formes"]
