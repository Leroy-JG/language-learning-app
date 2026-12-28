"""De quoi écrire une leçon du cours « Lire l'arabe » en peu de lignes : chaque fonction ajoute un écran (voir cours.py)."""
import json
import re
import unicodedata
from pathlib import Path

from lettres import LETTRES, PAR_ID, SIGNES

T = "\u0640"
RACINE = Path(__file__).resolve().parent.parent.parent
CONTENU = RACINE / "app/src/main/assets/content"


def nfc(x: str) -> str:
    return unicodedata.normalize("NFC", x)


def _elements() -> dict[str, tuple[str, str | None]]:
    """Les mots du cours d'arabe, avec leur sens et leur image : déjà relus, on ne les traduit pas une seconde fois."""
    out: dict[str, tuple[str, str | None]] = {}
    for f in sorted((CONTENU / "ar").rglob("items.json")):
        d = json.loads(f.read_text(encoding="utf-8"))
        for it in d["items"] if isinstance(d, dict) else d:
            out.setdefault(nfc(it["ar"]), (it["fr"], it.get("icon")))
    return out


ELEMENTS = _elements()


def sens(mot: str) -> tuple[str, str | None]:
    """Le sens court d'un mot : ce qui suit une virgule ou une parenthèse n'aide pas un débutant."""
    fr, image = ELEMENTS[nfc(mot)]
    fr = re.sub(r"\s*\([^)]*\)", "", fr)
    return fr.split(",")[0].split(";")[0].strip(), image


def _choix(texte: str) -> list[str]:
    """Des choix séparés par des espaces ; dans une phrase, « | » tient lieu d'espace."""
    return [c.replace("|", " ") for c in texte.split()]


class Lecon:
    def __init__(self, id: str, titre: str, sorte: str, signe: str | None = None, nouveau: str = "", cartes: str | None = None) -> None:
        self.id, self.titre, self.sorte, self.signe = id, titre, sorte, signe
        self.nouveau = nouveau.split()
        self.ecrans: list[dict] = []
        self.cartes = self._cartes(cartes)

    def _cartes(self, voulues: str | None) -> list[str]:
        """« ba » : toutes ses cartes ; « ba.debut » : une forme ; « ba! » : à l'oreille seulement ; « ba? » : à l'œil seulement."""
        out = []
        signes = {s["id"]: s for s in SIGNES}
        for v in (" ".join(self.nouveau) if voulues is None else voulues).split():
            if "." in v:
                out.append(f"lire:voir:{v}")
                continue
            nom, reste = v.rstrip("!?"), v[-1]
            if reste != "!":
                out += [f"lire:voir:{nom}.{f['id']}" for f in PAR_ID[nom]["forms"]] if nom in PAR_ID else [f"lire:voir:{nom}"]
            if reste != "?" and (nom in PAR_ID or signes[nom].get("ear", True)):
                out.append(f"lire:ouir:{nom}")
        return out

    def _ecran(self, **d) -> None:
        self.ecrans.append({"type": d.pop("type"), "id": f"{self.id}#{len(self.ecrans) + 1:02d}"} | {k: v for k, v in d.items() if v not in (None, [], False)})

    # ---- montrer
    def note(self, titre: str, *blocs) -> None:
        """Un bloc : un texte, une liste [(arabe, légende[, son])], ou {"dessin": nom, "ar": …}."""
        out = []
        for b in blocs:
            if isinstance(b, str):
                out.append({"type": "text", "text": b})
            elif isinstance(b, dict):
                out.append({"type": "figure", "name": b["dessin"]} | ({"ar": b["ar"]} if "ar" in b else {}))
            else:
                items = []
                for x in b:
                    ar, legende, *son = x if isinstance(x, tuple) else (x, None)
                    items.append({"ar": ar} | ({"label": legende} if legende else {}) | ({"sound": son[0]} if son and son[0] else {}))
                out.append({"type": "show", "items": items})
        self._ecran(type="note", title=titre, blocks=out)

    def lettre(self, id: str, syllabes: str, texte: str | None = None) -> None:
        self._ecran(type="letter", letter=id, syllables=syllabes.split(), text=texte)

    def bouche(self, titre: str, lettres: str, *etapes: str, essaie: str | None = None, sons: str = "") -> None:
        self._ecran(type="mouth", title=titre, letters=lettres.split(), steps=list(etapes), tryIt=essaie, sounds=sons.split())

    def formes(self, id: str, texte: str | None = None, formes: str | None = None) -> None:
        self._ecran(type="forms", letter=id, forms=(formes.split() if formes else [f["id"] for f in PAR_ID[id]["forms"]]), text=texte)

    def trace(self, id: str, formes: str = "seule", memoire: bool = False) -> None:
        cles = {f["id"]: f.get("trace") for f in PAR_ID[id]["forms"]}
        self._ecran(type="trace", letter=id, forms=[cles[f] for f in formes.split()], memory=memoire)

    def lis(self, *choses: str) -> None:
        """Des syllabes, ou des mots avec leur sens. « mot=sens » pour un sens écrit ici, « mot=sens@image » avec une image."""
        items = []
        for c in choses:
            ar, _, fr = c.partition("=")
            fr, _, image = fr.partition("@")
            if not fr and nfc(ar) in ELEMENTS and len(ar) > 3:
                fr, image = sens(ar)
            items.append({"ar": ar} | ({"fr": fr} if fr else {}) | ({"icon": image} if image else {}))
        self._ecran(type="read", items=items)

    # ---- demander (la bonne réponse est toujours écrite en premier)
    def trouve(self, demande: str, cases: str, justes: str) -> None:
        c, j = cases.split(), justes.split()
        self._ecran(type="find", ask=demande, cells=c, hits=[i for i, x in enumerate(c) if x in j])

    def ecoute(self, choix: str, pourquoi: str | None = None, son: str | None = None) -> None:
        c = _choix(choix)
        self._ecran(type="listen", sound=son or c[0], choices=c, explain=pourquoi)

    def vois(self, choix: str, pourquoi: str | None = None, ar: str | None = None) -> None:
        c = _choix(choix)
        self._ecran(type="see", ar=ar or c[0], sounds=c, explain=pourquoi)

    def pareil(self, a: str, b: str, pourquoi: str | None = None) -> None:
        self._ecran(type="same", first=a, second=b, explain=pourquoi)

    def assemble(self, morceaux: str, plus: str = "", fr: str | None = None) -> None:
        p = morceaux.split()
        mot = "".join(p)
        if fr is None and nfc(mot) in ELEMENTS:
            fr = sens(mot)[0]
        self._ecran(type="build", word=mot, parts=p, extra=plus.split(), fr=fr)

    def relie(self, demande: str, *paires: str) -> None:
        self._ecran(type="match", ask=demande, pairs=[dict(zip(("left", "right"), p.split("|"))) for p in paires])

    def question(self, demande: str, *choix: str, ar: str | None = None, son: str | None = None, arabe: bool = False, pourquoi: str | None = None) -> None:
        self._ecran(type="ask", ask=demande, ar=ar, sound=son, choices=list(choix), arabic=arabe, explain=pourquoi)

    def range(self, demande: str, choses: str) -> None:
        self._ecran(type="order", ask=demande, items=choses.split())

    def json(self) -> dict:
        d = {"id": self.id, "title": self.titre, "badge": self.signe, "kind": self.sorte, "introduces": self.nouveau, "cards": self.cartes, "screens": self.ecrans}
        return {k: v for k, v in d.items() if v is not None and not (k in ("introduces", "cards") and not v)}


class Chapitre:
    def __init__(self, numero: int, titre: str, but: str) -> None:
        self.numero, self.titre, self.but = numero, titre, but
        self.id = f"lire.c{numero:02d}"
        self.lecons: list[Lecon] = []

    def lecon(self, titre: str, sorte: str, signe: str | None = None, nouveau: str = "", cartes: str | None = None) -> Lecon:
        l = Lecon(f"{self.id}.l{len(self.lecons) + 1:02d}", titre, sorte, signe, nouveau, cartes)
        self.lecons.append(l)
        return l

    def json(self) -> dict:
        return {"id": self.id, "number": self.numero, "title": self.titre, "goal": self.but, "lessons": [l.json() for l in self.lecons]}


__all__ = ["Chapitre", "Lecon", "LETTRES", "SIGNES", "PAR_ID", "T", "CONTENU", "ELEMENTS", "nfc", "sens"]
