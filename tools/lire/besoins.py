"""Ce qu'il faut savoir pour lire un mot : ses lettres et ses signes, sous les ids du cours. La même règle que `ReadingScript.needs` (core/.../reading), qui la revérifie à la validation."""
import unicodedata

from lettres import LETTRES

FATHA, DAMMA, KASRA, SOUKOUN, CHADDA = "\u064e", "\u064f", "\u0650", "\u0652", "\u0651"
AN, UN, IN, POIGNARD = "\u064b", "\u064c", "\u064d", "\u0670"
SIGNES = {FATHA, DAMMA, KASRA, SOUKOUN, CHADDA, AN, UN, IN, POIGNARD}
CERCLE, IGNORES = "\u25cc", "\u0640\u200d"
IDS = {l["ar"]: l["id"] for l in LETTRES if len(l["ar"]) == 1} | dict.fromkeys("أإآؤئ", "hamza")


def _unites(mot: str) -> list[tuple[str, set[str]]]:
    out: list[tuple[str, set[str]]] = []
    for c in unicodedata.normalize("NFC", mot):
        if c in IGNORES or c == CERCLE:
            continue
        if c in SIGNES:
            if not out:
                out.append((CERCLE, set()))
            out[-1][1].add(c)
        else:
            out.append((c, set()))
    return out


def besoins(texte: str) -> set[str]:
    mots = [m for m in ("".join(c for c in w if c not in "،؟.!؛:«»") for w in texte.split(" ")) if m]
    return set().union(*(_mot(m, i == 0) for i, m in enumerate(mots))) if mots else set()


def _mot(mot: str, premier: bool) -> set[str]:
    u, out = _unites(mot), set()
    if "".join(l for l, _ in u) in ("الله", "لله"):
        return {"allah"}
    if len(u) == 1 and u[0][0] == "ا":
        return {"alif"}
    article = next((i for i in range(min(2, len(u) - 1)) if u[i][0] == "ا" and not u[i][1] and u[i + 1][0] == "ل" and (SOUKOUN in u[i + 1][1] or not u[i + 1][1])), None)
    for i, (l, m) in enumerate(u):
        avant, signes_avant = u[i - 1] if i else (None, set())
        if article is not None and i in (article, article + 1):
            soleil = article + 2 < len(u) and CHADDA in u[article + 2][1]
            out.add("article_soleil" if soleil else "article_lune")
            if not premier:
                out.add("liaison")
        elif l == CERCLE:
            pass
        elif l == "ا" and i == 0:
            out.add("liaison")
        elif l == "ا" and not m and AN in signes_avant:
            out.add("alif")
        elif l == "ا" and not m and FATHA in signes_avant:
            out |= {"alif", "a_long"}
        elif l == "ا" and not m and avant == "و":
            out.add("alif")
        elif l == "ى" and AN in signes_avant:
            out.add("maqsura")
        elif l == "و" and not m and DAMMA in signes_avant:
            out |= {"waw", "ou_long"}
        elif l == "ي" and not m and KASRA in signes_avant:
            out |= {"ya", "i_long"}
        elif l == "و" and SOUKOUN in m and FATHA in signes_avant:
            out |= {"waw", "aw"}
        elif l == "ي" and SOUKOUN in m and FATHA in signes_avant:
            out |= {"ya", "ay"}
        else:
            out.add(IDS.get(l, "?" + l))
            if SOUKOUN in m:
                out.add("sukun")
        if CHADDA in m and not (article is not None and i == article + 2):
            out.add("shadda_i" if m & {KASRA, IN} else "shadda_ou" if m & {DAMMA, UN} else "shadda_a")
        for s, nom in ((FATHA, "fatha"), (DAMMA, "damma"), (KASRA, "kasra"), (UN, "tanwin_oun"), (AN, "tanwin_an"), (IN, "tanwin_in"), (POIGNARD, "petit_alif")):
            if s in m:
                out.add(nom)
    return out
