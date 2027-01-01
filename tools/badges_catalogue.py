"""Catalogue des badges : source unique des 186 badges (noms, conditions, niveaux, secrets, icônes).

Usage :
  python3 tools/badges_catalogue.py app    -> écrit app/src/main/assets/badges/catalogue.json (lu par l'app)
  python3 tools/badges_catalogue.py md     -> le catalogue en Markdown (pour docs/badges.md)
  python3 tools/badges_catalogue.py html   -> la liste en HTML (docs/maquettes/badges-catalogue.html)
  python3 tools/badges_catalogue.py json   -> la liste pour la planche d'icônes (tools/icones_badges.js --planche)
Les identifiants (`id`) sont stables : un badge publié ne change jamais d'identifiant ni de condition.
"""
import html, sys

N = {1: ("Bronze", "#A86A35"), 2: ("Argent", "#8A939D"), 3: ("Or", "#C9971C"),
     4: ("Platine", "#767C99"), 5: ("Diamant", "#4A98B5"), 6: ("Émeraude", "#0B7A4B")}

# Famille : (nom, icône, évolutive ?, explication de la condition avec {n}, [(niveau, seuil affiché, nom)])
def famille(nom, icone, evolue, cond, paliers, statut=None):
    _SEUILS[nom] = [str(sv) for _, sv, _ in paliers]
    return {"famille": nom, "icone": icone, "evolue": evolue, "statut": statut,
            "badges": [(niv, nm, cond.format(n=s), niv == 6, False, None) for niv, s, nm in paliers]}

def unique(nm, niv, cond, secret=False, maintenant=False, statut=None):
    return (niv, nm, cond, secret, maintenant, statut)

_SEUILS = {}
SIX = lambda noms, seuils: list(zip(range(1, 7), seuils, noms))
P = "→ Platine"

CATEGORIES = [
 ("Régularité", "Revenir souvent, même un peu.", [
  famille("Série de leçons", "flamme", True, "au moins une leçon chaque jour pendant {n} jours d'affilée",
    SIX(["Étincelle", "Braise", "Feu de camp", "Brasier", "Grand feu", "Phare"], ["3", "7", "15", "45", "90", "180"])),
  famille("Série de révisions", "eau", True, "au moins une révision chaque jour pendant {n} jours d'affilée",
    SIX(["Goutte d'eau", "Source", "Ruisseau", "Rivière", "Fleuve", "Océan"], ["3", "7", "15", "45", "90", "180"])),
  famille("Les deux ailes", "oiseaux", True, "une leçon et une révision le même jour, {n} jours d'affilée",
    SIX(["Oisillon", "Hirondelle", "Colombe", "Faucon", "Aigle", "Au-dessus des nuages"], ["3", "7", "15", "45", "90", "180"]), "noms revus"),
  famille("Jours d'étude", "palmier", True, "{n} jours d'étude au total (pas forcément d'affilée)",
    SIX(["Graine", "Pousse", "Jeune palmier", "Palmier", "Palmeraie", "Oasis"], ["7", "20", "40", "90", "180", "365"])),
 ]),
 ("Parcours", "Avancer dans les cours.", [
  famille("Chapitres terminés", "livre", True, "{n} chapitres terminés, tous cours confondus",
    SIX(["Feuillet", "Cahier", "Livre", "Rayonnage", "Bibliothèque", "Académie"], ["1", "5", "20", "50", "100", "tous les"])),
  famille("Leçons terminées", "écriture", True, "{n} leçons différentes terminées, tous cours confondus",
    SIX(["Crayon", "Plume", "Calame", "Encrier", "Manuscrit", "Maître calligraphe"], ["10", "100", "300", "800", "1 500", "2 500"])),
  famille("Dialogues", "bulles", False, "{n} dialogues terminés",
    SIX(["Bonjour !", "Bavard", "Beau parleur", "Orateur", "Conteur", "Poète"], ["1", "5", "25", "60", "120", "tous les"])),
  {"famille": None, "badges": [
    unique("Explorateur", 3, "avoir commencé chacun des sept cours"),
    unique("Tome 1 terminé", 4, "terminer toutes les leçons du tome 1, défis compris (l'examen final n'est pas demandé)"),
    unique("Tome 2 terminé", 4, "terminer toutes les leçons du tome 2, défis compris (l'examen final n'est pas demandé)"),
    unique("Tome 3 terminé", 4, "terminer toutes les leçons du tome 3, défis compris (l'examen final n'est pas demandé)"),
    unique("Tome 4 terminé", 4, "terminer toutes les leçons du tome 4, défis compris (l'examen final n'est pas demandé)"),
    unique("Morphologie 1 terminée", 4, "terminer toutes les leçons de Morphologie 1 (l'examen final n'est pas demandé)"),
    unique("Al-Ajroumiya terminée", 4, "terminer toutes les leçons d'Al-Ajroumiya (l'examen final n'est pas demandé)"),
    unique("Morphologie 2 terminée", 4, "terminer toutes les leçons de Morphologie 2 (l'examen final n'est pas demandé)"),
    unique("Tome 1 validé", 5, "réussir l'examen final du tome 1"),
    unique("Tome 2 validé", 5, "réussir l'examen final du tome 2"),
    unique("Tome 3 validé", 5, "réussir l'examen final du tome 3"),
    unique("Tome 4 validé", 5, "réussir l'examen final du tome 4"),
    unique("Morphologie 1 validée", 5, "réussir l'examen final de Morphologie 1"),
    unique("Al-Ajroumiya validée", 5, "réussir l'examen final d'Al-Ajroumiya"),
    unique("Morphologie 2 validée", 5, "réussir l'examen final de Morphologie 2"),
    unique("Médine jusqu'au bout", 5, "valider les quatre tomes de Médine"),
    unique("Au-delà des tomes", 5, "valider les trois cours bonus"),
    unique("Tout Loura", 6, "valider les sept cours de l'app", secret=True),
  ]},
 ]),
 ("Défis et examens", "Se mesurer aux quiz du professeur.", [
  famille("Défis réussis", "bouclier", False, "{n} défis réussis",
    SIX(["Premier défi", "Courageux", "Audacieux", "Vaillant", "Champion", "Invaincu"], ["1", "3", "10", "20", "30", "tous les"])),
  {"famille": None, "badges": [
    unique("Le grand saut", 1, "tenter un examen final pour la première fois (réussi ou non)"),
    unique("Défi parfait", 2, "réussir un défi avec toutes les réponses justes"),
    unique("Du premier coup", 3, "valider un examen final dès la première tentative"),
    unique("Belle note", 3, "obtenir au moins 16/20 à un examen final"),
    unique("Mention très bien", 4, "obtenir au moins 18/20 à un examen final"),
    unique("Examen parfait", 5, "obtenir 20/20 à un examen final", secret=True),
    unique("Grand chelem", 6, "obtenir 20/20 aux sept examens finaux", secret=True),
  ]},
 ]),
 ("Maîtrise", "Ce que la mémoire retient vraiment.", [
  famille("Mots solides", "carte", False, "{n} mots au niveau « Acquis » en révision",
    SIX(["Premiers mots", "Petit lexique", "Dictionnaire de poche", "Mille mots", "Grand dictionnaire", "Trésor des mots"], ["10", "100", "300", "1 000", "2 000", "2 500"])),
  famille("Grammaire solide", "construction", True, "{n} points de grammaire au niveau « Acquis »",
    SIX(["Première pierre", "Fondations", "Murs", "Maison", "Palais", "Citadelle"], ["10", "50", "150", "300", "600", "900"])),
  famille("Cartes révisées", "paquet", False, "{n} cartes révisées au total (mots, grammaire, conjugaison, lettres)",
    SIX(["Premières cartes", "Bonne mémoire", "Mémoire fidèle", "Mémoire solide", "Mémoire d'éléphant", "Mémoire infinie"], ["50", "500", "2 000", "5 000", "10 000", "20 000"])),
  famille("Sans faute", "cible", False, "{n} leçons terminées avec toutes les réponses justes du premier coup",
    SIX(["Dans le mille", "Main sûre", "Œil vif", "Tireur d'élite", "Maître archer", "Sans faille"], ["1", "10", "30", "80", "200", "400"])),
 ]),
 ("Premières fois", "Les petits débuts, pour se lancer.", [
  {"famille": None, "badges": [
    unique("Le début de l'aventure", 1, "terminer sa toute première leçon"),
    unique("Première révision", 1, "terminer sa première séance de révision"),
    unique("Première écoute", 1, "terminer sa première compréhension orale"),
    unique("Mon premier favori", 1, "ajouter un mot à ses favoris"),
    unique("Rendez-vous", 1, "activer un rappel"),
  ]},
 ]),
 ("Beaux moments", "Des exploits ponctuels, plus ou moins rares.", [
  {"famille": None, "badges": [
    unique("On se relève", 1, "réussir une leçon, une manche de « L'alphabet arabe » ou un défi qu'on avait raté"),
    unique("Encore une fois", 1, "refaire une leçon déjà réussie"),
    unique("Week-end studieux", 2, "faire une leçon le samedi et le dimanche d'un même week-end"),
    unique("Révision parfaite", 2, "terminer les révisions de vocabulaire du jour sans aucune erreur (au moins 20 mots)"),
    unique("Mission accomplie", 1, "terminer les révisions de vocabulaire du jour"),
    unique("Sur ta lancée", 2, "20 bonnes réponses d'affilée dans une séance", maintenant=True),
    unique("Journée bien remplie", 3, "terminer toutes les activités d'un chapitre le même jour"),
    unique("Écoute parfaite", 3, "une compréhension orale avec toutes les réponses justes du premier coup"),
    unique("Inarrêtable", 3, "50 bonnes réponses d'affilée dans une séance", maintenant=True),
    unique("Oreille attentive", 4, "terminer les dix compréhensions orales"),
    unique("Chapitre parfait", 4, "terminer toutes les activités d'un chapitre sans aucune faute du premier coup"),
  ]},
 ]),
 ("Moments rares", "Tous secrets : on les découvre en les gagnant.", [
  {"famille": None, "badges": [
    unique("Lève-tôt", 2, "terminer une séance entre 4 h et 6 h du matin", secret=True),
    unique("Oiseau de nuit", 2, "terminer une séance entre minuit et 4 h", secret=True),
    unique("Content de te revoir", 2, "reprendre après au moins 30 jours sans séance", secret=True),
    unique("Merci !", 2, "envoyer un premier signalement avec « Signaler un problème »", secret=True, maintenant=True),
    unique("Ça revient !", 3, "retrouver du premier coup un mot qu'on n'avait pas revu depuis au moins six mois", secret=True),
    unique("La persévérance paie", 2, "valider un examen final après l'avoir raté au moins deux fois", secret=True),
    unique("Jour rare", 4, "faire une séance un 29 février", secret=True),
    unique("Un an avec Loura", 5, "faire une séance au moins un an après sa toute première", secret=True),
  ]},
 ]),
 ("Collection", "Les badges des badges.", [
  famille("Collectionneur", "vitrine", False, "{n} badges gagnés",
    SIX(["Petite collection", "Belle collection", "Grande collection", "Musée", "Trésor royal", "Cabinet des merveilles"], ["10", "25", "40", "60", "80", "tous les autres"])),
 ]),
 # Arrivé le 1er janvier avec ses propres badges (docs/badges.md, § 11) ; les autres ne demandent rien de lui (§ 6 quater).
 ("L'alphabet arabe", "Apprendre à lire, de la première lettre aux premières phrases.", [
  {"famille": None, "badges": [
    unique("Premiers mots lus", 1, "terminer le chapitre 1 de « L'alphabet arabe »"),
    unique("Premier sablier", 1, "valider sa première manche de 60 secondes, dans « L'alphabet arabe »"),
    unique("La moitié de l'alphabet", 2, "14 lettres vues sur 28, dans « L'alphabet arabe »"),
    unique("L'alphabet entier", 3, "les 28 lettres vues, dans « L'alphabet arabe »"),
    unique("Vingt sur vingt", 3, "répondre juste aux 20 questions d'une manche de 60 secondes, dans « L'alphabet arabe »", secret=True),
    unique("Je sais lire !", 4, "terminer les 72 leçons de « L'alphabet arabe »"),
    unique("Tous les sabliers", 4, "valider les 27 manches de 60 secondes de « L'alphabet arabe »"),
    unique("L'alphabet par cœur", 5, "remplir en révisant la jauge de chacune des 28 lettres, dans « L'alphabet arabe »"),
  ]},
 ]),
 ("Nouvelles idées (à valider)", "Pas encore dans le catalogue : dis-moi lesquelles garder.", [
  {"famille": None, "idees": True, "badges": [
    unique("Fier de moi", 1, "partager un badge pour la première fois", maintenant=True),
    unique("Coup de cœur", 2, "avoir 50 mots dans ses favoris"),
    unique("Bilan parfait", 2, "réussir un bilan de chapitre avec toutes les réponses justes du premier coup"),
    unique("Fidèle des week-ends", 3, "au moins une séance chaque samedi et chaque dimanche pendant quatre week-ends d'affilée"),
    unique("Retour en force", 3, "après au moins 30 jours sans séance, enchaîner 7 jours d'affilée", secret=True),
    unique("Dix à la suite", 4, "terminer 10 leçons sans faute l'une après l'autre"),
    unique("Les quatre saisons", 4, "faire des séances en hiver, au printemps, en été et en automne", secret=True),
  ]},
 ]),
 ("Nouvelles idées (deuxième série)", "Inspirées d'autres systèmes de badges, adaptées à Loura : dis-moi lesquelles garder.", [
  dict(famille("Écriture arabe", "écriture", False, "{n} mots ou phrases écrits en arabe sans faute du premier coup",
    SIX(["Première lettre", "Lettre à lettre", "Mot à mot", "Phrase à phrase", "Page entière", "Main de maître"], ["1", "25", "100", "300", "800", "2 000"])), idees=True),
  dict(famille("Analyse grammaticale", "loupe", False, "{n} écrans « analyse » réussis",
    SIX(["Loupe", "Enquêteur", "Détective", "Inspecteur", "Expert", "Grand expert"], ["1", "10", "40", "100", "200", "tous les"])), idees=True),
  dict(famille("Mots découverts", "étoile", True, "{n} mots rencontrés dans les leçons",
    SIX(["Première étoile", "Constellation", "Ciel étoilé", "Voie lactée", "Galaxie", "Univers"], ["25", "150", "500", "1 000", "2 000", "tous les"])), idees=True),
  dict(famille("Reconquête", "bouclier", False, "{n} mots oubliés puis revenus au niveau « Acquis »",
    SIX(["Retrouvailles", "Tenace", "Obstiné", "Increvable", "Inoxydable", "Indestructible"], ["5", "25", "100", "250", "500", "1 000"])), idees=True),
  dict(famille("Missions du jour", "drapeau", False, "terminer {n} fois les révisions du jour : le vocabulaire, ou les lettres de « L'alphabet arabe » (pas forcément d'affilée)",
    SIX(["Mission accomplie", "Bonne habitude", "Routine", "Discipline", "Pilier", "Inébranlable"], ["1", "7", "30", "75", "150", "300"])), idees=True),
  {"famille": None, "idees": True, "badges": [
    unique("Curieux", 1, "chercher un mot dans Réviser", maintenant=True),
    unique("Le bon réflexe", 1, "ouvrir une leçon depuis « Revoir la leçon » et la terminer", maintenant=True),
    unique("Premières consignes en arabe", 1, "terminer une leçon dont les consignes sont en arabe"),
    unique("Accroche-toi", 1, "terminer une leçon malgré au moins cinq erreurs", secret=True),
    unique("Un mois avec Loura", 1, "faire une séance au moins un mois après sa toute première"),
    unique("Double mission", 2, "terminer le même jour les révisions de vocabulaire et de grammaire du jour"),
    unique("En progrès", 2, "améliorer d'au moins 4 points sa note à un défi ou un examen déjà passé"),
    unique("Rituel", 3, "étudier à peu près à la même heure (à une heure près) sept jours d'affilée"),
    unique("Touche-à-tout", 3, "réussir au moins une fois chacun des types d'exercices de l'app", maintenant=True),
    unique("Six mois avec Loura", 3, "faire une séance au moins six mois après sa toute première"),
    unique("Sur le bout des doigts", 3, "une séance de révision où tous les mots sont écrits sans faute (au moins 10)", maintenant=True),
    unique("Tout en arabe", 4, "terminer un chapitre dont les consignes et les corrections sont en arabe (palier 7)"),
    unique("Douze mois", 4, "étudier au moins un jour par mois pendant douze mois d'affilée"),
    unique("Famille au complet", 4, "obtenir tous les badges visibles d'une famille, jusqu'au diamant"),
    unique("Le matn par cœur", 5, "les 46 passages du matn d'Al-Ajroumiya au niveau « Acquis »", secret=True),
  ]},
 ]),
]


def _integrer():
    """Range les idées gardées par l'utilisateur (15 décembre) dans les catégories du catalogue."""
    cats = {c[0]: c for c in CATEGORIES}
    idees = [g for c in CATEGORIES if c[0].startswith("Nouvelles") for g in c[2]]
    fam = {g["famille"]: g for g in idees if g.get("famille")}
    uni = {b[1]: b for g in idees if not g.get("famille") for b in g["badges"]}
    for g in fam.values(): g.pop("idees", None); g["statut"] = "nouveau"
    def U(*noms): return {"famille": None, "statut": "nouveau", "badges": [uni[n][:5] + ("nouveau",) for n in noms]}
    def grp(cat): return cats[cat][2]
    # Régularité
    r = grp("Régularité"); r.append(fam["Missions du jour"])
    r.append(U("Un mois avec Loura", "Double mission", "Rituel", "Six mois avec Loura", "Fidèle des week-ends", "Douze mois"))
    # Parcours
    grp("Parcours").insert(3, fam["Mots découverts"])
    # Savoir-faire (nouvelle catégorie, après Défis et examens)
    sf = ("Savoir-faire", "Écrire, analyser, tout essayer, passer à l'arabe.", [fam["Écriture arabe"], fam["Analyse grammaticale"],
          U("Premières consignes en arabe", "Touche-à-tout", "Sur le bout des doigts", "Tout en arabe")])
    # Défis et examens
    grp("Défis et examens").append(U("En progrès"))
    # Maîtrise
    m = grp("Maîtrise"); m.insert(2, fam["Reconquête"]); m.append(U("Le matn par cœur"))
    # Premières fois
    grp("Premières fois").append(U("Curieux", "Le bon réflexe", "Fier de moi"))
    # Beaux moments : « Mission accomplie » devient le premier badge des « Missions du jour »
    bm = grp("Beaux moments")[0]
    bm["badges"] = [b for b in bm["badges"] if b[1] != "Mission accomplie"]
    grp("Beaux moments").append(U("Coup de cœur", "Bilan parfait", "Dix à la suite"))
    # Moments rares
    grp("Moments rares").append(U("Accroche-toi", "Retour en force", "Les quatre saisons"))
    # Collection
    grp("Collection").append(U("Famille au complet"))
    nouvelles = [c for c in CATEGORIES if not c[0].startswith("Nouvelles")]
    i = [c[0] for c in nouvelles].index("Défis et examens")
    nouvelles.insert(i + 1, sf)
    CATEGORIES[:] = nouvelles
_integrer()

def lignes():
    """(catégorie, sous-titre, groupe, badges[(niveau, nom, condition, secret, maintenant)])"""
    for cat, sous, groupes in CATEGORIES:
        for g in groupes:
            bs = list(g["badges"])
            yield cat, sous, g, bs

HORLOGE_FAMILLES = {"Série de leçons", "Série de révisions", "Les deux ailes", "Jours d'étude", "Missions du jour"}
HORLOGE = {"Rituel", "Douze mois", "Un mois avec Loura", "Six mois avec Loura", "Double mission", "Lève-tôt", "Oiseau de nuit", "Content de te revoir", "Ça revient !", "Jour rare", "Un an avec Loura",
           "Week-end studieux", "Journée bien remplie", "Mission accomplie", "Fidèle des week-ends", "Retour en force", "Les quatre saisons"}
NOTE = "Avec la date et l'heure automatiques du téléphone."

def horloge(g, nm):
    return nm != "Mission accomplie" and ((g.get("famille") in HORLOGE_FAMILLES) or nm in HORLOGE)

def corrige(cond):
    # « tous les chapitres terminés », « tous les autres badges gagnés »
    for a, b in [("1 chapitres terminés, tous cours confondus", "un premier chapitre terminé"),
                 ("1 dialogues terminés", "un premier dialogue terminé"),
                 ("1 défis réussis", "un premier défi réussi"),
                 ("1 leçons terminées avec", "une première leçon terminée avec"),
                 ("tous les chapitres terminés, tous cours confondus", "tous les chapitres des sept cours terminés"),
                 ("tous les autres badges gagnés", "gagner tous les autres badges qui ne sont pas secrets, sans compter ceux de « L'alphabet arabe »"),
                 ("1 mots ou phrases écrits en arabe sans faute", "un premier mot écrit en arabe sans faute"),
                 ("1 écrans « analyse » réussis", "un premier écran « analyse » réussi"),
                 ("tous les écrans « analyse » réussis", "tous les écrans « analyse » de l'app réussis"),
                 ("tous les mots rencontrés dans les leçons", "tous les mots de l'app rencontrés dans les leçons"),
                 ("terminer 1 fois les révisions du jour : le vocabulaire, ou les lettres de « L'alphabet arabe » (pas forcément d'affilée)", "terminer pour la première fois les révisions du jour : le vocabulaire, ou les lettres de « L'alphabet arabe »")]:
        cond = cond.replace(a, b)
    return (cond.replace("tous les chapitres terminés", "tous les chapitres de l'app terminés")
                .replace("tous les dialogues terminés", "tous les dialogues de l'app terminés")
                .replace("tous les défis réussis", "tous les défis de l'app réussis")
                )

def compte():
    total = secrets = 0
    par = {i: 0 for i in N}
    for _c, _s, g, bs in lignes():
        if g.get("idees"): continue
        for niv, nm, c, s, m, st in bs:
            total += 1; secrets += s; par[niv] += 1
    return total, secrets, par

def markdown():
    out = []
    cat_prec = None
    for cat, sous, g, bs in lignes():
        if cat != cat_prec:
            out.append(f"\n### {cat}\n\n_{sous}_\n")
            cat_prec = cat
        if g.get("famille"):
            ev = "icône qui évolue d'un badge à l'autre" if g["evolue"] else "même icône pour les six"
            st = f", **{g['statut']}**" if g.get("statut") else ""
            out.append(f"**{g['famille']}** (icône : {g['icone']}, {ev}{st})\n")
        else:
            out.append("**Badges uniques**\n")
        out.append("| Niveau | Badge | Comment le gagner |\n|---|---|---|")
        for niv, nm, c, s, m, st in bs:
            marque = (" 🔒 secret" if s else "") + (f" *({st})*" if st else "")
            ici = " *(compté à partir de la mise à jour)*" if m else ""
            hz = " ⏱" if horloge(g, nm) else ""
            out.append(f"| {N[niv][0]} | **{nm}**{marque}{hz} | {corrige(c)[0].upper() + corrige(c)[1:]}{ici} |")
        out.append("")
    return "\n".join(out)

def page():
    total, secrets, par = compte()
    h = []
    h.append("""<!DOCTYPE html><html lang="fr"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1">
<title>Loura — tous les badges (proposition)</title><style>
body{margin:0;font-family:"Baloo 2",system-ui,-apple-system,"Segoe UI",Roboto,sans-serif;background:#F7F5EF;color:#1F2A24}
header{background:#0B7A4B;color:#fff;padding:20px}header h1{margin:0;font-size:23px}header p{margin:6px 0 0;opacity:.92;font-size:15px}
main{max-width:860px;margin:0 auto;padding:6px 14px 40px}
h2{color:#0B7A4B;margin:28px 0 0;font-size:21px}.sous{color:#6B746F;margin:0 0 6px;font-size:14px}
h3{font-size:16px;margin:16px 0 6px}h3 small{font-weight:400;color:#6B746F;font-size:13px}
.ligne{display:flex;align-items:center;gap:10px;background:#fff;border-radius:12px;padding:8px 12px;margin:5px 0}
.pastille{flex:0 0 74px;text-align:center;color:#fff;border-radius:99px;font-size:12px;font-weight:700;padding:3px 0}
.nom{font-weight:700;font-size:15.5px}.cond{color:#4B544F;font-size:14px;line-height:1.3}
.secret{display:inline-block;background:#E6F4EC;color:#0B7A4B;border-radius:6px;font-size:11.5px;font-weight:700;padding:0 6px;margin-left:6px;vertical-align:2px}
.ici{color:#B26A00;font-size:12.5px}
.horl{color:#6B746F;font-size:12.5px;font-style:italic}
.tag{display:inline-block;background:#FCEFD6;color:#9A5A00;border-radius:6px;font-size:11.5px;font-weight:700;padding:0 6px;margin-left:6px;vertical-align:2px}
.idees{border:2.5px dashed #E5BE5C;border-radius:16px;padding:6px 8px;background:#FFFBEF}
h2.nouv{color:#B07D16}
.bilan{background:#fff;border-radius:14px;padding:10px 14px;margin-top:14px;font-size:15px;line-height:1.5}
.niv{display:inline-block;color:#fff;border-radius:99px;padding:0 10px;font-size:13px;font-weight:700;margin:2px 2px}
</style></head><body>""")
    h.append(f"<header><h1>Tous les badges de Loura</h1><p>Proposition : {total} badges, dont {secrets} secrets (plus les nouvelles idées à valider). Rien n'est encore dans l'app.</p></header><main>")
    h.append('<div class="bilan">Six niveaux, du plus courant au plus rare : ' + " ".join(
        f'<span class="niv" style="background:{c}">{n} · {par[i]}</span>' for i, (n, c) in N.items()) +
        '<br>L\'émeraude est réservée aux secrets : <b>toutes les émeraudes sont secrètes</b>, et il y a aussi des secrets plus bas.'
        '<br><span class="tag">en orange</span> : ce qui a changé depuis la dernière version. Les nouvelles idées sont tout en bas, dans le cadre jaune.<br><span class="horl">⏱ Note grise</span> : badges protégés contre le changement d\'heure du téléphone ; la note s\'affiche telle quelle dans leur fenêtre.<br><span class="ici">En orange</span> : badges qu\'on ne peut pas retrouver dans l\'historique, comptés seulement à partir de la mise à jour.</div>')
    cat_prec = None
    for cat, sous, g, bs in lignes():
        if cat != cat_prec:
            cl = " class=nouv" if cat.startswith("Nouvelles") else ""
            h.append(f"<h2{cl}>{'✨ ' if cl else ''}{html.escape(cat)}</h2><p class='sous'>{html.escape(sous)}</p>")
            cat_prec = cat
        if g.get("famille"):
            ev = "l'icône évolue d'un badge à l'autre" if g["evolue"] else "même icône pour les six"
            st = f" <span class=tag>{g['statut']}</span>" if g.get("statut") else ""
            h.append(f"<h3>{html.escape(g['famille'])} <small>· {ev}</small>{st}</h3>")
        elif not g.get("idees"):
            h.append("<h3>Badges uniques</h3>")
        if g.get("idees"): h.append('<div class="idees">')
        for niv, nm, c, s, m, st in bs:
            cc = corrige(c); cc = cc[0].upper() + cc[1:]
            h.append(f'<div class="ligne"><span class="pastille" style="background:{N[niv][1]}">{N[niv][0]}</span><div>'
                     f'<div class="nom">{html.escape(nm)}{"<span class=secret>secret</span>" if s else ""}{f"<span class=tag>{st}</span>" if st else ""}</div>'
                     f'<div class="cond">{html.escape(cc)}{"<br><span class=ici>compté à partir de la mise à jour</span>" if m else ""}{"<br><span class=horl>⏱ " + NOTE + "</span>" if horloge(g, nm) else ""}</div></div></div>')
        if g.get("idees"): h.append('</div>')
    h.append("</main></body></html>")
    return "\n".join(h)

if __name__ == "__main__" and sys.argv[1] not in ("json", "app"):
    if sys.argv[1] == "md": print(markdown())
    elif sys.argv[1] == "html": print(page())
    else: print(compte())

FAM_ICONES = {
 "Écriture arabe": "ecriture_ar", "Analyse grammaticale": "analyse",
 "Mots découverts": ["etoile1", "constellation", "ciel_etoile", "voie_lactee", "galaxie", "univers"],
 "Reconquête": "bouclier_fleche", "Missions du jour": "drapeau",
 "Série de leçons": ["etincelle", "braise", "feu_camp", "brasier", "grand_feu", "phare"],
 "Série de révisions": ["goutte", "source", "ruisseau", "riviere", "fleuve", "ocean"],
 "Les deux ailes": ["oisillon", "hirondelle", "colombe", "faucon", "aigle", "nuages"], "Jours d'étude": ["graine", "pousse", "jeune_palmier", "palmier", "palmeraie", "oasis"],
 "Chapitres terminés": ["feuillet", "cahier", "livre", "rayonnage", "bibliotheque", "sagesse"],
 "Leçons terminées": ["crayon", "plume", "calame", "encrier", "manuscrit", "calligraphe"],
 "Dialogues": "bulles", "Défis réussis": "bouclier", "Mots solides": "ancre",
 "Grammaire solide": ["pierre", "fondations", "murs", "maison", "palais", "citadelle"],
 "Cartes révisées": "paquet", "Sans faute": "cible", "Collectionneur": "vitrine",
}
UNI_ICONES = {
 "Curieux": "loupe", "Le bon réflexe": "livre_fleche", "Premières consignes en arabe": "bulle_arabe",
 "Accroche-toi": "pansement", "Un mois avec Loura": "sablier", "Double mission": "deux_drapeaux",
 "En progrès": "progres", "Rituel": "horloge", "Touche-à-tout": "puzzle", "Six mois avec Loura": "sablier_etoile",
 "Sur le bout des doigts": "clavier", "Tout en arabe": "bulles_arabe", "Douze mois": "douze_mois",
 "Famille au complet": "pieces", "Le matn par cœur": "matn_coeur",
 "Explorateur": "boussole",
 "Tome 1 terminé": "t1", "Tome 2 terminé": "t2", "Tome 3 terminé": "t3", "Tome 4 terminé": "t4",
 "Morphologie 1 terminée": "s1", "Al-Ajroumiya terminée": "aj", "Morphologie 2 terminée": "s2",
 "Tome 1 validé": "t1_v", "Tome 2 validé": "t2_v", "Tome 3 validé": "t3_v", "Tome 4 validé": "t4_v",
 "Morphologie 1 validée": "s1_v", "Al-Ajroumiya validée": "aj_v", "Morphologie 2 validée": "s2_v",
 "Médine jusqu'au bout": "medine", "Au-delà des tomes": "au_dela", "Tout Loura": "lam",
 "Le grand saut": "saut", "Défi parfait": "bouclier_check", "Du premier coup": "premier_coup",
 "Belle note": "etoile", "Mention très bien": "rosette", "Examen parfait": "couronne", "Grand chelem": "couronne_or",
 "Le début de l'aventure": "pas", "Première révision": "refresh", "Première écoute": "casque",
 "Mon premier favori": "coeur", "Rendez-vous": "cloche",
 "On se relève": "releve", "Encore une fois": "repeter", "Week-end studieux": "weekend",
 "Révision parfaite": "carte_check", "Mission accomplie": "drapeau", "Sur ta lancée": "eclair",
 "Journée bien remplie": "soleil", "Écoute parfaite": "haut_parleur", "Inarrêtable": "fusee",
 "Oreille attentive": "oreille", "Chapitre parfait": "livre_etoile",
 "Lève-tôt": "lever", "Oiseau de nuit": "chouette", "Content de te revoir": "main",
 "Merci !": "enveloppe", "Ça revient !": "ampoule", "La persévérance paie": "montagne",
 "Jour rare": "calendrier_etoile", "Un an avec Loura": "gateau",
 "Fier de moi": "partage", "Coup de cœur": "coeurs", "Bilan parfait": "presse_papier",
 "Fidèle des week-ends": "calendrier_coches", "Retour en force": "demi_tour",
 "Dix à la suite": "chaine", "Les quatre saisons": "saisons",
 "Premiers mots lus": "mots_lus", "Premier sablier": "sablier_coche", "La moitié de l'alphabet": "demi_alphabet", "L'alphabet entier": "alphabet",
 "Vingt sur vingt": "vingt", "Je sais lire !": "je_lis", "Tous les sabliers": "sabliers", "L'alphabet par cœur": "alphabet_coeur",
}

def export_json():
    out = []
    for cat, sous, g, bs in lignes():
        for niv, nm, c, s, m, st in bs:
            if g.get("famille"):
                ic = FAM_ICONES.get(g["famille"])
                ic = ic[niv - 1] if isinstance(ic, list) else ic
            else:
                ic = UNI_ICONES.get(nm)
            cc = corrige(c); cc = cc[0].upper() + cc[1:]
            out.append({"categorie": cat, "famille": g.get("famille"), "idee": bool(g.get("idees")), "nom": nm,
                        "niveau": niv, "secret": s, "condition": cc, "icone": ic, "horloge": horloge(g, nm)})
    return out

if __name__ == "__main__" and sys.argv[1] == "json":
    import json; print(json.dumps(export_json(), ensure_ascii=False, indent=1))


# ---------------------------------------------------------------- export pour l'app

# Familles : préfixe d'identifiant (badge « préfixe-N », N = niveau) et mesure comptée par l'app.
FAM_CODES = {
 "Série de leçons": "serie-lecons", "Série de révisions": "serie-revisions", "Les deux ailes": "deux-ailes",
 "Jours d'étude": "jours-etude", "Missions du jour": "missions", "Chapitres terminés": "chapitres",
 "Leçons terminées": "lecons", "Dialogues": "dialogues", "Mots découverts": "mots-decouverts",
 "Défis réussis": "defis", "Écriture arabe": "ecriture", "Analyse grammaticale": "analyse",
 "Mots solides": "mots-solides", "Grammaire solide": "grammaire-solide", "Reconquête": "reconquete",
 "Cartes révisées": "cartes", "Sans faute": "sans-faute", "Collectionneur": "collection",
}
# Badges uniques : identifiant et mesure (« mesure:paramètre » au besoin).
UNI_CODES = {
 "Explorateur": "explorateur",
 "Tome 1 terminé": "cours-termine:medine-t1", "Tome 2 terminé": "cours-termine:medine-t2",
 "Tome 3 terminé": "cours-termine:medine-t3", "Tome 4 terminé": "cours-termine:medine-t4",
 "Morphologie 1 terminée": "cours-termine:sarf-1", "Al-Ajroumiya terminée": "cours-termine:ajroumiya",
 "Morphologie 2 terminée": "cours-termine:sarf-2",
 "Tome 1 validé": "cours-valide:medine-t1", "Tome 2 validé": "cours-valide:medine-t2",
 "Tome 3 validé": "cours-valide:medine-t3", "Tome 4 validé": "cours-valide:medine-t4",
 "Morphologie 1 validée": "cours-valide:sarf-1", "Al-Ajroumiya validée": "cours-valide:ajroumiya",
 "Morphologie 2 validée": "cours-valide:sarf-2",
 "Médine jusqu'au bout": "medine", "Au-delà des tomes": "au-dela", "Tout Loura": "tout-loura",
 "Le grand saut": "grand-saut", "Défi parfait": "defi-parfait", "Du premier coup": "premier-coup",
 "Belle note": "note:16", "Mention très bien": "note:18", "Examen parfait": "note:20", "Grand chelem": "grand-chelem",
 "En progrès": "en-progres", "Premières consignes en arabe": "consignes-arabe", "Touche-à-tout": "touche-a-tout",
 "Sur le bout des doigts": "bout-des-doigts", "Tout en arabe": "tout-en-arabe", "Le matn par cœur": "matn",
 "Le début de l'aventure": "debut", "Première révision": "premiere-revision", "Première écoute": "premiere-ecoute",
 "Mon premier favori": "premier-favori", "Rendez-vous": "rendez-vous", "Curieux": "curieux",
 "Le bon réflexe": "bon-reflexe", "Fier de moi": "fier",
 "On se relève": "on-se-releve", "Encore une fois": "encore-une-fois", "Week-end studieux": "week-end",
 "Révision parfaite": "revision-parfaite", "Sur ta lancée": "combo:20", "Journée bien remplie": "journee-remplie",
 "Écoute parfaite": "ecoute-parfaite", "Inarrêtable": "combo:50", "Oreille attentive": "oreille-attentive",
 "Chapitre parfait": "chapitre-parfait", "Coup de cœur": "coup-de-coeur", "Bilan parfait": "bilan-parfait",
 "Dix à la suite": "dix-a-la-suite",
 "Lève-tôt": "leve-tot", "Oiseau de nuit": "oiseau-de-nuit", "Content de te revoir": "content-de-te-revoir",
 "Merci !": "merci", "Ça revient !": "ca-revient", "La persévérance paie": "perseverance", "Jour rare": "jour-rare",
 "Un an avec Loura": "anciennete:365", "Accroche-toi": "accroche-toi", "Retour en force": "retour-en-force",
 "Les quatre saisons": "quatre-saisons",
 "Un mois avec Loura": "anciennete:30", "Double mission": "double-mission", "Rituel": "rituel",
 "Six mois avec Loura": "anciennete:182", "Fidèle des week-ends": "fidele-week-ends", "Douze mois": "douze-mois",
 "Famille au complet": "famille-complete",
 "Premiers mots lus": "lire-chapitre:1", "Premier sablier": "lire-manches:1", "La moitié de l'alphabet": "lire-lettres:14",
 "L'alphabet entier": "lire-lettres:28", "Vingt sur vingt": "lire-manche-parfaite", "Je sais lire !": "lire-lecons:72",
 "Tous les sabliers": "lire-manches:27", "L'alphabet par cœur": "lire-acquises:28",
}

# Où un badge se gagne. « alphabet » : dans « L'alphabet arabe » seulement ; « partout » : là aussi (« Mes badges », ouvert de ce cursus, les montre en premier).
# Pour une famille, jusqu'à quel niveau : au-delà, l'alphabet seul n'y suffit pas (10 chapitres, 72 leçons, 179 cartes).
ALPHABET = "L'alphabet arabe"
PARTOUT_FAMILLES = {"Série de leçons": 6, "Série de révisions": 6, "Les deux ailes": 6, "Jours d'étude": 6, "Missions du jour": 6,
                    "Chapitres terminés": 2, "Leçons terminées": 1, "Cartes révisées": 3, "Sans faute": 3, "Collectionneur": 3}
PARTOUT = {"Un mois avec Loura", "Six mois avec Loura", "Un an avec Loura", "Rituel", "Fidèle des week-ends", "Douze mois", "Famille au complet",
           "Le début de l'aventure", "Première révision", "Rendez-vous", "Fier de moi", "On se relève", "Encore une fois", "Week-end studieux",
           "Sur ta lancée", "Journée bien remplie", "Chapitre parfait", "Bilan parfait", "Dix à la suite", "Accroche-toi", "Lève-tôt", "Oiseau de nuit",
           "Content de te revoir", "Merci !", "Jour rare", "Retour en force", "Les quatre saisons"}

def lieu(cat, g, niv, nm):
    if cat == ALPHABET: return "alphabet"
    return "partout" if nm in PARTOUT or niv <= PARTOUT_FAMILLES.get(g.get("famille"), 0) else "cours"

def typo(texte):
    """Les espaces insécables : un guillemet ou un deux-points ne reste jamais seul au bord d'une ligne."""
    for a, b in [("« ", "«\u00a0"), (" »", "\u00a0»"), (" :", "\u00a0:"), (" !", "\u00a0!")]: texte = texte.replace(a, b)
    return texte

def _identifiant(mesure):
    return mesure.replace(":", "-")

def export_app():
    out = []
    ordre = 0
    for cat, sous, g, bs in lignes():
        for niv, nm, c, sec, m, st in bs:
            if g.get("famille"):
                code = FAM_CODES[g["famille"]]
                ident, mesure = f"{code}-{niv}", code
                brut = [x for x in g["badges"] if x[0] == niv][0]
                seuil_txt = _SEUILS[g["famille"]][niv - 1]
                seuil = -1 if seuil_txt.startswith("tous") else int(seuil_txt.replace(" ", ""))
                ic = FAM_ICONES[g["famille"]]
                ic = ic[niv - 1] if isinstance(ic, list) else ic
            else:
                mesure = UNI_CODES[nm]
                ident, seuil, ic = _identifiant(mesure), 0, UNI_ICONES[nm]
            cc = corrige(c); cc = cc[0].upper() + cc[1:]
            out.append({"id": ident, "nom": typo(nm), "condition": typo(cc), "niveau": niv, "secret": sec,
                        "horloge": horloge(g, nm), "icone": ic, "categorie": cat,
                        "famille": g.get("famille"), "mesure": mesure, "seuil": seuil, "ordre": ordre, **{"lieu": l for l in [lieu(cat, g, niv, nm)] if l != "cours"}})
            ordre += 1
    ids = [b["id"] for b in out]
    assert len(ids) == len(set(ids)), "identifiants en double"
    return out

if __name__ == "__main__" and sys.argv[1] == "app":
    import json, os
    dest = os.path.join(os.path.dirname(__file__), "..", "app", "src", "main", "assets", "badges", "catalogue.json")
    os.makedirs(os.path.dirname(dest), exist_ok=True)
    with open(dest, "w", encoding="utf-8") as f:
        # Périmètre figé : les cours d'aujourd'hui. Les badges « tous les… » ne portent que sur eux ; un cours ajouté
        # plus tard (l'alphabet, un tome 5…) apporte ses propres badges (docs/badges.md, § 6 quater).
        perimetre = ["medine-t1", "medine-t2", "medine-t3", "medine-t4", "sarf-1", "ajroumiya", "sarf-2"]
        json.dump({"version": 1, "perimetre": perimetre, "badges": export_app()}, f, ensure_ascii=False, indent=1)
        f.write("\n")
    print(len(export_app()), "badges écrits")
