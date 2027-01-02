#!/usr/bin/env python3
"""Essaie l'APK pour de vrai, sur un téléphone virtuel sans écran (docs/poids.md, § 5).

    python3 tools/essai-telephone/essai.py preparer  [26|30]    installe le téléphone virtuel (une fois, quelques minutes)
    python3 tools/essai-telephone/essai.py demarrer  [26|30]    l'allume et attend qu'il soit prêt
    python3 tools/essai-telephone/essai.py essayer   loura.apk [26|30]
    python3 tools/essai-telephone/essai.py lire      loura.apk [26|30]
    python3 tools/essai-telephone/essai.py hamza     loura.apk [26|30]    seulement la fin de « lire » : une fiche de lettre et son tracé
    python3 tools/essai-telephone/essai.py mot       loura.apk [26|30]    une leçon qui finit par un mot à écrire au doigt
    python3 tools/essai-telephone/essai.py ecran     loura.apk 'lire.c02.l04#08b' 'lire.c02.l04#10b' [26|30]    photographie ces écrans d'une même leçon de « L'alphabet arabe »
    python3 tools/essai-telephone/essai.py jour      loura.apk [26|30]    la fenêtre du jour, dans les deux mondes : rien à 2 h 30, une seule fois après 3 h
    python3 tools/essai-telephone/essai.py manche    loura.apk [26|30]    une manche de 60 secondes : jouée, chronomètre au bout, rejouée, quittée en route
    python3 tools/essai-telephone/essai.py badges    loura.apk [26|30]    trois badges d'un coup, fermés en appuyant à côté de la fenêtre : chacun se montre
    python3 tools/essai-telephone/essai.py maj       ancienne.apk nouvelle.apk [26|30]    une mise à jour par-dessus vingt leçons de l'alphabet
    python3 tools/essai-telephone/essai.py pile "Les objets de la maison" "Commencer"
    python3 tools/essai-telephone/essai.py eteindre  [26|30]

26 = Android 8 (le plus ancien accepté), 30 = Android 11. « essayer » installe l'APK à neuf, ouvre la première leçon, écoute un mot
jusqu'au bout, puis visite Réviser et Paramètres. Il s'arrête à la première erreur, avec une photo de l'écran dans essai-*.png.

« lire » répond « Pas encore » à la question du départ, touche l'onglet Réviser encore fermé, joue toute la première leçon de « L'alphabet arabe » (en traçant
vraiment la lettre, en l'écrivant cinq fois puis de mémoire : l'app doit la reconnaître, et refuser un gribouillis), revient le lendemain par la petite fenêtre du jour réviser ses cartes,
passe aux cours par les Paramètres, revient, ouvre un schéma de la bouche (photo : bouche-*.png), puis trace la hamza d'un alif dans sa fiche (photos :
hamza-*.png). Le parcours entier ne s'ouvre qu'après deux leçons : la seconde est inscrite d'office dans la base. Pour « Loura essai » (tools/version_essai.py) : LOURA_APP=io.github.leroyjg.arabe.essai.

« mot » joue la leçon 5 du premier chapitre : une erreur en route dans « Touche les syllabes… » (« Réussi, avec une erreur »), puis un mot entier écrit au doigt,
jugé « Non » : les deux reviennent à la fin (photos : erreur-*.png, mot-*.png).

« ecran » joue une leçon de « L'alphabet arabe » jusqu'aux écrans demandés, et les photographie (ecran-*.png) : pour voir un écran nouveau en vrai. L'aperçu sur ordinateur ne suffit pas : le texte arabe
n'y est pas tout à fait à la même hauteur (le 30 décembre, une kasra sortait de sa case sur le téléphone, et pas dans l'aperçu).

« pile » (Android 8, app déjà ouverte) touche ces textes l'un après l'autre et relève, après le dernier, ce que fait le fil de l'affichage
pendant 25 secondes : une fonction qui revient souvent fige l'écran. « nativePollOnce » = il attend, tout va bien.

« manche » joue « le bon son » du chapitre 3 : il lit la lettre au tableau et touche son son (et se trompe une fois), attend la fin des 60 secondes, compare le score, rejoue, et quitte en
route : une manche quittée ne compte pas (photos : manche-*.png).

« maj » installe l'ancienne version, y inscrit vingt leçons, puis la nouvelle par-dessus : la progression et les badges sont là, et ceux que l'élève méritait déjà arrivent sans fenêtre (photos :
maj-*.png). Dans tous les essais, un badge gagné en route est photographié (badge-*.png) et nommé.

« badges » inscrit trois badges à annoncer, puis ferme chaque fenêtre d'un appui à côté, doigt posé un tiers de seconde, comme un vrai (« input tap » est trop bref pour montrer le défaut) :
le badge suivant doit se montrer, et un nouveau badge se garde tant qu'on ne l'a pas vu (photos : badges-*.png).

« jour » met un mot et une lettre à revoir, puis règle l'horloge à 2 h 30 et à 3 h 01, dans les cours et dans « L'alphabet arabe » (photos : jour-*.png).

Dans l'environnement du cloud, rien n'accélère le téléphone virtuel : il est dix à vingt fois plus lent qu'un vrai (démarrage en 2 minutes
pour Android 8, huit pour Android 11 ; plus récent, c'est trop lourd). Une fenêtre « ne répond pas » y est donc normale ; un plantage, jamais.
"""
import json
import os
import re
import struct
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
from collections import Counter
from datetime import date
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent.parent
SDK = Path(os.environ.get("ANDROID_HOME", "/opt/android-sdk"))
AVD = Path(os.environ.get("ANDROID_AVD_HOME", "/opt/avd"))
APP = os.environ.get("LOURA_APP", "io.github.leroyjg.arabe")  # « Loura essai » : io.github.leroyjg.arabe.essai
OUVRIR = f"am start -n {APP}/io.github.leroyjg.arabe.MainActivity"
OUTILS = "https://dl.google.com/android/repository/commandlinetools-linux-13114758_latest.zip"
IMAGES = {"26": "system-images;android-26;default;x86_64", "30": "system-images;android-30;aosp_atd;x86_64"}
PORTS = {"26": 5554, "30": 5558}
ANDROID = {"26": "Android 8", "30": "Android 11"}
ENV = {**os.environ, "ANDROID_HOME": str(SDK), "ANDROID_SDK_ROOT": str(SDK), "ANDROID_AVD_HOME": str(AVD)}


def lancer(*commande, **options):
    return subprocess.run([str(c) for c in commande], env=ENV, check=True, **options)


def preparer(version: str) -> None:
    gestionnaire = SDK / "cmdline-tools/latest/bin/sdkmanager"
    if not gestionnaire.exists():
        SDK.mkdir(parents=True, exist_ok=True)
        lancer("curl", "-sSfL", "-o", SDK / "outils.zip", OUTILS)
        lancer("unzip", "-q", "-o", SDK / "outils.zip", "-d", SDK / "cmdline-tools")
        (SDK / "cmdline-tools/cmdline-tools").rename(SDK / "cmdline-tools/latest")
        (SDK / "outils.zip").unlink()
    lancer("sh", "-c", f"yes | '{gestionnaire}' --licenses > /dev/null")
    lancer(gestionnaire, "platform-tools", "emulator", IMAGES[version], stdout=subprocess.DEVNULL)
    AVD.mkdir(parents=True, exist_ok=True)
    lancer(SDK / "cmdline-tools/latest/bin/avdmanager", "create", "avd", "-f", "-n", f"loura{version}", "-k", IMAGES[version], "-d", "pixel_2",
           input=b"no\n", stdout=subprocess.DEVNULL)
    print(f"Téléphone virtuel prêt ({ANDROID[version]})")


class Telephone:
    def __init__(self, version: str):
        self.version = version
        self.serie = f"emulator-{PORTS[version]}"

    def adb(self, *commande, attente: float = 300) -> bytes:
        return subprocess.run([str(SDK / "platform-tools/adb"), "-s", self.serie, *commande], capture_output=True, timeout=attente).stdout

    def sh(self, commande: str, attente: float = 300) -> str:
        return self.adb("shell", commande, attente=attente).decode("utf-8", "replace").strip()

    def demarrer(self, limite: float = 1500) -> None:
        accelere = os.access("/dev/kvm", os.R_OK | os.W_OK)
        env = ENV if accelere else {**ENV, "ANDROID_I_WANT_MY_TCG": "yes"}
        journal = open(f"/tmp/telephone-{self.version}.log", "w")
        subprocess.Popen(
            [str(SDK / "emulator/emulator"), "-avd", f"loura{self.version}", "-port", str(PORTS[self.version]), "-no-window", "-no-audio", "-no-boot-anim",
             "-no-snapshot", "-no-metrics", "-gpu", "swiftshader_indirect", "-memory", "2560", "-cores", "2", "-accel", "on" if accelere else "off"],
            env=env, stdout=journal, stderr=journal, start_new_session=True)
        debut = time.time()
        while self.sh("getprop sys.boot_completed") != "1":
            if time.time() - debut > limite:
                sys.exit(f"Le téléphone virtuel ne démarre pas (voir /tmp/telephone-{self.version}.log)")
            time.sleep(5)
        # Sans animations, écran toujours allumé.
        self.sh("for r in window_animation_scale transition_animation_scale animator_duration_scale; do settings put global $r 0; done; "
                "settings put system screen_off_timeout 1800000; svc power stayon true; input keyevent 82")
        print(f"Allumé en {time.time() - debut:.0f} s")

    def ecran(self) -> list[tuple[str, int, int]]:
        """Les textes affichés, avec leur place."""
        self.sh("rm -f /sdcard/e.xml; uiautomator dump /sdcard/e.xml > /dev/null 2>&1")
        try:
            racine = ET.fromstring(self.adb("exec-out", "cat /sdcard/e.xml"))
        except ET.ParseError:
            return []
        textes = []
        self.zones = {n.get("content-desc"): tuple(map(int, re.findall(r"-?\d+", n.get("bounds")))) for n in racine.iter() if n.get("content-desc")}

        def visiter(noeud, place):
            bords = re.match(r"\[(-?\d+),(-?\d+)\]\[(-?\d+),(-?\d+)\]", noeud.get("bounds", ""))
            if bords:
                g, h, d, b = map(int, bords.groups())
                # Le nom d'un onglet n'a parfois pas de place à lui : il prend celle du bouton qui le contient.
                if d > g and b > h:
                    place = ((g + d) // 2, (h + b) // 2)
            # Sans les espaces insécables ni les marques de direction autour de l'arabe.
            texte = re.sub("[\u2068\u2069]", "", noeud.get("text") or noeud.get("content-desc") or "").replace("\u00a0", " ")
            if texte and place:
                textes.append((texte, *place))
            for enfant in noeud:
                visiter(enfant, place)

        visiter(racine, None)
        return textes


class Essai:
    def __init__(self, telephone: Telephone):
        self.t = telephone
        self.debut = time.time()
        self.badges: list[str] = []  # ceux qui se sont annoncés pendant l'essai
        self.prevenu = False  # la fenêtre « J'avais bon » : vue au premier tracé de mémoire du cursus, ou sautée avec la première leçon ; elle ne doit plus venir

    def dire(self, message: str) -> None:
        print(f"[{time.time() - self.debut:4.0f} s] {message}", flush=True)

    def echec(self, message: str) -> None:
        photo = f"essai-{self.t.version}.png"
        Path(photo).write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        sys.exit(f"ÉCHEC : {message} (photo : {photo})")

    def sans_plantage(self) -> None:
        journal = self.t.sh("logcat -d -b crash | grep -A25 'FATAL EXCEPTION' | tail -40")
        if APP in journal:
            print(journal)
            self.echec("l'app a planté")

    def voir(self, *cherches: str, limite: float = 600, toucher: bool = False) -> list[str]:
        """Attend l'un des textes [cherches] (fermant au passage les fenêtres d'attente et de voix absente), et le touche."""
        # Comme l'écran lu, sans espaces insécables : un titre pris dans le contenu en a, et ne se trouverait jamais.
        cherches = tuple(c.replace("\u00a0", " ") for c in cherches)
        fin = time.time() + limite
        while time.time() < fin:
            self.sans_plantage()
            ecran = self.t.ecran()
            passer = {"Wait": "responding", "OK": "installe une voix arabe", "Fermer": "Nouveau badge", "D'accord": "L'application peut se tromper"}
            for bouton, raison in passer.items():
                if any(raison in texte for texte, _, _ in ecran):
                    if raison == "Nouveau badge":
                        # Une photo de chaque badge gagné en route, et son nom : le texte qui suit « Nouveau badge ! ».
                        noms = [texte for texte, _, _ in ecran]
                        self.badges += [next((n for n in noms[i + 1:] if n), "?") for i, n in enumerate(noms) if raison in n][:1]
                        Path(f"badge-{len(self.badges)}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                        self.dire(f"nouveau badge : {self.badges[-1]}")
                    if bouton == "D'accord":
                        if self.prevenu:
                            self.echec("la fenêtre « J'avais bon » s'ouvre une fois de trop")
                        self.prevenu = True
                        Path(f"javais-bon-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                        self.dire("la fenêtre explique « J'avais bon »")
                    self.toucher(ecran, bouton)
                    ecran = []
            for cherche in cherches:
                if any(cherche == texte or (len(cherche) > 12 and cherche in texte) for texte, _, _ in ecran):
                    if toucher:
                        self.toucher(ecran, cherche)
                    return [texte for texte, _, _ in ecran]
            time.sleep(1)
        self.echec(f"« {' » ou « '.join(cherches)} » n'apparaît pas")
        return []

    def page_blanche(self, consigne: str) -> None:
        """L'exercice où l'on écrit une lettre de mémoire ; dans la première leçon, une fenêtre explique d'abord « J'avais bon » ([voir] la ferme)."""
        self.voir(consigne)
        if not self.prevenu:
            time.sleep(5)
            self.voir(consigne)
            if not self.prevenu:
                self.echec("la fenêtre « J'avais bon » n'est pas venue")

    def bulle(self, bouton: str, texte: str) -> None:
        """Touche [bouton] jusqu'à lire sa bulle : elle ne reste que quelques secondes, parfois moins que le téléphone virtuel n'en met à lire son écran."""
        for _ in range(20):
            self.voir(bouton, toucher=True)
            if any(texte in t for t, _, _ in self.t.ecran()):
                return
        self.echec(f"« {texte} » n'apparaît pas")

    def toucher(self, ecran, texte: str) -> None:
        for t, x, y in ecran:
            if t == texte or (len(texte) > 12 and texte in t):
                self.t.sh(f"input tap {x} {y}")
                return

    def installer(self, apk: str) -> None:
        self.t.sh(f"pm uninstall {APP}; logcat -c; logcat -b crash -c")
        self.t.adb("push", apk, "/data/local/tmp/loura.apk", attente=900)
        if "Success" not in self.t.sh("pm install -r /data/local/tmp/loura.apk; rm /data/local/tmp/loura.apk", attente=900):
            self.echec("l'APK ne s'installe pas")
        self.dire("installé")
        self.t.sh(OUVRIR)
        self.voir("Sais-tu lire l'arabe ?")

    def jouer(self, apk: str) -> None:
        self.installer(apk)
        self.voir("Oui", toucher=True)
        self.voir("C'est parti !", toucher=True)
        self.voir("Chapitre 1")
        self.dire("les cours sont chargés")

        self.voir("Les trois sortes de mots", toucher=True)
        self.voir("Commencer", toucher=True)
        self.voir("Signaler un problème")
        self.dire("la première leçon est ouverte")
        self.voir("Continuer", toucher=True)
        self.voir("Ajouter aux favoris")
        self.t.sh("logcat -c")
        self.voir("Écouter", toucher=True)
        fin = time.time() + 120
        while not self.entendu():
            if time.time() > fin:
                self.echec("le mot ne se fait pas entendre")
            time.sleep(2)
        self.dire("un mot se fait entendre jusqu'au bout")

        self.voir("Fermer", toucher=True)
        self.voir("Quitter", toucher=True)
        self.onglets()

    def maj(self, ancien: str, nouveau: str) -> None:
        """Une nouvelle version par-dessus l'ancienne : rien n'est perdu, et ce que l'élève a déjà mérité arrive dans « Mes badges » sans fenêtre (photos : maj-*.png)."""
        def gagnes() -> tuple[dict, list]:
            fichier = self.t.adb("exec-out", f"cat /data/data/{APP}/shared_prefs/badges.xml").decode("utf-8")
            texte = next((e.text for e in ET.fromstring(fichier) if e.get("name") == "badges"), "{}")
            lu = json.loads(texte or "{}")
            return lu.get("earned", {}), lu.get("pending", [])

        self.installer(ancien)
        self.voir("Pas encore", toucher=True)
        self.voir("Ta première lettre")
        lecons = [l["id"] for n in range(1, 11) for l in json.loads((RACINE / f"app/src/main/assets/content/lire/c{n:02d}.json").read_text(encoding="utf-8"))["lessons"]]
        self.inscrire(*lecons[:20])
        time.sleep(10)
        avant, _ = gagnes()
        self.dire(f"avant : {len(avant)} badge(s) {sorted(avant)}")
        self.t.adb("push", nouveau, "/data/local/tmp/loura.apk", attente=900)
        if "Success" not in self.t.sh("pm install -r /data/local/tmp/loura.apk; rm /data/local/tmp/loura.apk", attente=900):
            self.echec("la nouvelle version ne s'installe pas par-dessus l'ancienne")
        self.t.sh(OUVRIR)
        self.voir("Ta prochaine étape", "La révision du jour")
        self.dire("la nouvelle version s'ouvre, la progression est là")
        time.sleep(20)
        apres, annonces = gagnes()
        self.dire(f"après : {len(apres)} badge(s) {sorted(apres)}")
        if not set(avant) <= set(apres):
            self.echec(f"badges perdus : {set(avant) - set(apres)}")
        ecran = [texte for texte, _, _ in self.t.ecran()]
        if annonces or self.badges or any("Nouveau badge" in texte for texte in ecran):
            self.echec(f"le rattrapage devait se faire sans fenêtre : {annonces} {self.badges}")
        Path(f"maj-accueil-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        self.voir("Mes badges", toucher=True)
        self.voir("Gagnés" if apres else "À gagner")
        time.sleep(3)
        Path(f"maj-badges-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        self.sans_plantage()
        print("TOUT VA BIEN")

    def badges_d_un_coup(self, *ids: str) -> None:
        """Trois badges gagnés ensemble : un appui à côté n'en ferme qu'un, et le suivant se montre (corrigé le 2 janvier : le même appui les fermait tous)."""
        noms = {b["id"]: b["nom"] for b in json.loads((RACINE / "app/src/main/assets/badges/catalogue.json").read_text(encoding="utf-8"))["badges"]}
        fichier = f"/data/data/{APP}/shared_prefs/badges.xml"
        self.t.adb("root")
        time.sleep(3)
        self.t.sh(f"am force-stop {APP}")
        arbre = ET.fromstring(self.t.adb("exec-out", f"cat {fichier}").decode("utf-8"))
        case = next(e for e in arbre if e.get("name") == "badges")
        jour = (date.today() - date(1970, 1, 1)).days
        case.text = json.dumps({**json.loads(case.text), "earned": {i: jour for i in ids}, "pending": list(ids)})
        with tempfile.NamedTemporaryFile("wb", suffix=".xml") as f:
            f.write(ET.tostring(arbre, encoding="utf-8", xml_declaration=True))
            f.flush()
            self.t.adb("push", f.name, "/data/local/tmp/badges.xml")
        self.t.sh(f"cat /data/local/tmp/badges.xml > {fichier}; rm /data/local/tmp/badges.xml")  # le fichier garde son propriétaire
        self.t.sh(OUVRIR)
        for n, i in enumerate(ids, 1):
            sans = 0  # combien de fois l'écran s'est lu sans aucune fenêtre de badge
            while sans < (200 if n == 1 else 4):
                self.sans_plantage()
                ecran = self.t.ecran()
                if any(noms[i].replace("\u00a0", " ") == texte for texte, _, _ in ecran):
                    break
                if any("responding" in texte for texte, _, _ in ecran):
                    self.toucher(ecran, "Wait")
                elif ecran:
                    sans += 1
                time.sleep(2)
            else:
                self.echec(f"le badge {n} sur {len(ids)}, « {noms[i]} », ne s'est pas montré")
            Path(f"badges-{n}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
            self.dire(f"« {noms[i]} » se montre ; un appui à côté")
            self.t.sh("input swipe 540 150 543 152 350")
            time.sleep(3)
        if any("Nouveau badge" in texte for texte, _, _ in self.t.ecran()):
            self.echec("la dernière fenêtre est restée ouverte")
        self.dire(f"{len(ids)} badges, {len(ids)} fenêtres")

    def onglets(self) -> None:
        self.voir("Ta série de jours de leçons", toucher=True)
        self.voir("Voir plus", toucher=True)
        self.voir("Jours d'affilée")
        self.dire("Ma régularité s'ouvre")
        self.voir("Retour", toucher=True)
        self.voir("Réviser", toucher=True)
        self.voir("Termine ta première leçon")
        self.voir("Conjugaison", toucher=True)
        self.voir("Les verbes de tes leçons")
        self.voir("Paramètres", toucher=True)
        self.voir("Lecture de l'arabe")
        self.sans_plantage()
        self.dire("Réviser et Paramètres répondent")
        print("TOUT VA BIEN")

    def lire(self, apk: str) -> None:
        self.installer(apk)
        self.voir("Pas encore", toucher=True)
        self.voir("Ta première lettre")
        if any(t in ("Voir tout le parcours", "Tes premiers mots") for t, _, _ in self.t.ecran()):
            self.echec("la toute première ouverture montre autre chose que la première lettre")
        self.bulle("Réviser", "Finis ta première leçon pour ouvrir cet écran.")
        self.dire("l'accueil n'a qu'une carte, et Réviser dit pourquoi il est fermé")
        self.voir("Commencer", toucher=True)
        self.premiere_lecon()
        self.voir("Leçon terminée !")
        self.dire("la première leçon est finie")
        self.voir("C'est tout pour aujourd'hui", toucher=True)
        if "Voir tout le parcours" in self.voir("1 lettre vue sur 28"):
            self.echec("le parcours entier s'ouvre après une seule leçon")
        self.lendemain()
        self.inscrire("lire.c01.l02")
        self.voir("Paramètres", toucher=True)
        self.voir("Passer aux cours d'arabe", toucher=True)
        self.voir("C'est parti !", toucher=True)
        self.voir("Chapitre 1")
        self.dire("on est passé aux cours")
        self.voir("Paramètres", toucher=True)
        self.voir("Apprendre à lire l'arabe", toucher=True)
        self.voir("Ta prochaine étape", "La révision du jour")
        self.sans_plantage()
        self.dire("et revenu aux lettres, sans rien perdre")
        self.bouche()
        self.hamza()
        print("TOUT VA BIEN")

    def bouche(self) -> None:
        """Le schéma de la bouche du « r » roulé, au chapitre 3, ouvert depuis le parcours entier."""
        for _ in range(12):
            if any("le « r » roulé" in texte for texte, _, _ in self.t.ecran()):
                break
            for texte, x, y in self.t.ecran():
                if texte == "Voir tout le parcours":
                    self.t.sh(f"input tap {x} {y}")
            self.t.sh("input swipe 540 1300 540 500 400")
        self.voir("le « r » roulé", toucher=True)
        self.voir("Commencer", toucher=True)
        self.voir("Vérifier")
        self.glisser([(300, 900), (700, 950), (500, 1000)])  # n'importe quoi : la lettre du rappel n'est pas l'objet de cet essai
        self.voir("Vérifier", toucher=True)
        self.voir("Continuer", toucher=True)
        self.voir("rā'")
        self.voir("Continuer", toucher=True)
        self.voir("La pointe de la langue")
        time.sleep(8)
        Path(f"bouche-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        self.sans_plantage()
        self.dire("le schéma de la bouche s'affiche")

    def hamza(self) -> None:
        """La fiche de la hamza : l'alif au doigt, puis la petite hamza dont la page s'approche (photos : hamza-*.png)."""
        self.t.sh(f"am force-stop {APP}; {OUVRIR}")
        self.voir("Ta prochaine étape", "La révision du jour")
        self.onglet_reviser()
        time.sleep(5)
        if any(texte == "Garde tes lettres en tête" for texte, _, _ in self.t.ecran()):
            self.voir("D'accord", toucher=True)
        for cherche in ("Voir toutes les lettres", "hamza", "Forme suivante"):
            for _ in range(15):
                if any(cherche == texte for texte, _, _ in self.t.ecran()):
                    break
                self.t.sh("input swipe 540 1200 540 700 400")
            self.voir(cherche, toucher=True)
        time.sleep(3)
        self.t.ecran()
        forme = json.loads((RACINE / "app/src/main/assets/content/lire/traces.json").read_text(encoding="utf-8"))["أ.seule"]
        for nom, rang in (("alif", 0), ("signe", 1)):
            self.tracer(forme, rang)
            time.sleep(4)
            Path(f"hamza-{nom}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        self.sans_plantage()
        self.dire("la hamza d'un alif se trace")

    def onglet_reviser(self) -> None:
        """L'onglet du bas : le dernier « Réviser » de l'écran, sous le grand bouton de la révision du jour."""
        _, x, y = [e for e in self.t.ecran() if e[0] == "Réviser"][-1]
        self.t.sh(f"input tap {x} {y}")

    def inscrire(self, *lecons: str) -> None:
        """Inscrit ces leçons comme faites dans la base de l'app, sans les jouer."""
        base = f"/data/data/{APP}/databases/progression.db"
        self.t.adb("root")
        time.sleep(3)
        self.t.sh(f"am force-stop {APP}")
        valeurs = ", ".join(f"('{l}', strftime('%s','now') * 1000, date('now'), 1.0, 5, 5, 10, 1)" for l in lecons)
        reponse = self.t.sh(f'sqlite3 {base} "INSERT INTO activity_result (activity_id, finished_at, local_date, score, first_try_correct, exercise_count, xp, passed) '
                            f'VALUES {valeurs}; SELECT count(*) FROM activity_result;"')
        self.dire(f"{len(lecons)} leçon(s) inscrite(s), {reponse.strip()} dans la base")
        self.prevenu = self.prevenu or "lire.c01.l01" in lecons
        self.t.sh(OUVRIR)
        self.voir("Ta prochaine étape", "La révision du jour")

    def glisser(self, points: list[tuple[int, int]]) -> None:
        """Un seul geste continu, doigt posé, par ces points : `input swipe` ne sait faire que des droites, une à une."""
        if not hasattr(self, "ecran_tactile"):
            self.t.adb("root")
            time.sleep(2)
            for bloc in self.t.sh("getevent -lp").split("add device")[1:]:
                m = re.search(r"ABS_MT_POSITION_X.*?max (\d+)", bloc)
                if m:
                    self.ecran_tactile = re.search(r"(/dev/input/event\d+)", bloc)[1], int(m[1]) + 1
                    break
            self.taille = tuple(map(int, re.search(r"(\d+)x(\d+)", self.t.sh("wm size")).groups()))
        entree, grand = self.ecran_tactile
        ev = lambda *t: b"".join(struct.pack("<qqHHi", 0, 0, *x) for x in t)
        ou = lambda p: ((3, 53, p[0] * grand // self.taille[0]), (3, 54, p[1] * grand // self.taille[1]))
        geste = [ev((3, 47, 0), (3, 57, 7), *ou(points[0]), (3, 58, 1024), (1, 330, 1), (0, 0, 0))]
        geste += [ev(*ou(p), (0, 0, 0)) for p in points[1:]] + [ev((3, 57, -1), (1, 330, 0), (0, 0, 0))]
        with tempfile.NamedTemporaryFile() as f:
            f.write(b"".join(geste))
            f.flush()
            self.t.adb("push", f.name, "/data/local/tmp/geste")
        # Le noyau veut des événements entiers : 24 octets chacun.
        place, ordres = 0, []
        for g in geste:
            ordres.append(f"dd if=/data/local/tmp/geste of={entree} bs=24 skip={place} count={len(g) // 24} 2>/dev/null; sleep 0.02")
            place += len(g) // 24
        self.t.sh("; ".join(ordres), attente=300)

    def ecrire(self, forme: dict) -> None:
        """Écrit la lettre à main levée, un geste par trait, puis pose ses points."""
        place, _ = self.page(forme)
        for trait in forme["traits"]:
            self.glisser([place(p) for j, p in enumerate(trait) if j % 3 == 0 or j == len(trait) - 1])
        for p in forme.get("points", []):
            x, y = place(p)
            self.t.sh(f"input tap {x} {y}")
        time.sleep(1)

    def cinq_fois(self, forme: dict, fois: int) -> None:
        """« Écris cinq fois » n'est que de l'entraînement : la première fois bien écrite, puis de simples traits, que l'app range sans les juger."""
        self.voir("Écris la lettre")
        for n in range(fois):
            if n == 0:
                self.ecrire(forme)
            else:
                g, h, d, b = self.t.zones["Zone où tracer au doigt"]
                self.t.sh(f"input swipe {(g + 3 * d) // 4} {(h + b) // 2} {(3 * g + d) // 4} {(h + b) // 2 + 40} 300")
                time.sleep(1)
            if n < fois - 1:
                self.voir("Encore une fois", toucher=True)
        if "Ce n'est pas ça" in self.voir("Continuer"):
            self.echec("« Écris cinq fois » juge ce qu'on écrit")

    def gribouiller(self, forme: dict) -> None:
        """Un dessin qui n'est pas une lettre : deux dents, sans point."""
        place, _ = self.page(forme)
        x0, _, large, _ = forme["cadre"]
        coins = [(0.95, -420), (0.8, 0), (0.55, -30), (0.5, -430), (0.42, 0), (0.12, 10), (0.05, -400)]
        points = [(x0 + large * (a + (c - a) * k / 5), b + (d - b) * k / 5) for (a, b), (c, d) in zip(coins, coins[1:]) for k in range(5)]
        self.glisser([place(p) for p in points])
        time.sleep(1)

    def page(self, forme: dict):
        """Où l'app pose [forme] sur les lignes de la page (la même règle que `ruled`, TraceViews.kt), et son échelle."""
        g, h, d, b = self.t.zones["Zone où tracer au doigt"]
        dp = int(re.search(r"(\d+)$", self.t.sh("wm density")).group(1)) / 160
        x0, y0, large, haut = forme["cadre"]
        dessus = max(-y0, 671)
        dessous = max(y0 + haut, 0 if dessus > 738 else 280)
        k = min((d - g - 28 * dp) / large, (b - h - 28 * dp) / (dessus + dessous))
        return (lambda p: (round(g + (d - g - large * k) / 2 + (p[0] - x0) * k), round(h + (b - h - (dessus + dessous) * k) / 2 + (dessus + p[1]) * k))), k

    def premiere_lecon(self) -> None:
        """Répond juste à tout, écran par écran, d'après le contenu du dépôt."""
        contenu = RACINE / "app/src/main/assets/content/lire"
        lecon = json.loads((contenu / "c01.json").read_text(encoding="utf-8"))["lessons"][0]
        net = lambda texte: re.sub(r"\{ar\|([^}]*)}", r"\1", texte)
        for ecran in lecon["screens"]:
            sorte = ecran["type"]
            if sorte == "note":
                self.voir(net(ecran["title"]))
            elif sorte == "letter":
                self.voir("bā'")
                self.t.sh("logcat -c")
                self.voir("Écouter", toucher=True)
                fin = time.time() + 120
                while not self.entendu():
                    if time.time() > fin:
                        self.echec("la lettre ne se fait pas entendre")
                    time.sleep(2)
                self.dire("la lettre se fait entendre")
            elif sorte == "trace" and not ecran.get("memory"):
                self.voir("Trace la lettre bā'")
                self.tracer(json.loads((contenu / "traces.json").read_text(encoding="utf-8"))[ecran["forms"][0]])
                self.voir("C'est ça !")
                self.dire("la lettre est tracée au doigt")
            elif sorte == "trace":
                forme = json.loads((contenu / "traces.json").read_text(encoding="utf-8"))[ecran["forms"][0]]
                self.page_blanche("Trace de mémoire la lettre bā'")
                self.gribouiller(forme)
                self.voir("Vérifier", toucher=True)
                self.voir("Ce n'est pas ça")
                Path(f"gribouillis-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                self.dire("un gribouillis est refusé")
                self.voir("Continuer", toucher=True)
                self.page_blanche("Trace de mémoire la lettre bā'")
                self.voir("Exercice repris")
                self.dire("la lettre gribouillée est une erreur : elle revient à la fin")
                self.ecrire(forme)
                self.voir("Vérifier", toucher=True)
                if "Ce n'est pas ça" in self.voir("Continuer"):
                    self.echec("la lettre bien écrite est comptée fausse")
                Path(f"memoire-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                self.dire("l'app reconnaît la lettre écrite de mémoire")
            elif sorte == "write":
                self.cinq_fois(json.loads((contenu / "traces.json").read_text(encoding="utf-8"))[ecran["form"]], ecran["times"])
                self.dire("la lettre est écrite cinq fois, sans que rien ne soit jugé")
            elif sorte == "ask":
                self.voir(net(ecran["ask"]))
                self.voir(ecran["choices"][0], toucher=True)
            elif sorte == "find":
                self.voir(net(ecran["ask"]))
                cible = ecran["cells"][ecran["hits"][0]]
                for texte, x, y in self.t.ecran():
                    if texte == cible:
                        self.t.sh(f"input tap {x} {y}")
            elif sorte == "read":
                self.voir("Lis à voix haute")
                for chose in ecran["items"]:
                    self.voir(chose["ar"], toucher=True)
            self.voir("Continuer", toucher=True)

    def mot(self) -> None:
        contenu = RACINE / "app/src/main/assets/content/lire"
        formes = json.loads((contenu / "traces.json").read_text(encoding="utf-8"))
        ecrans = json.loads((contenu / "c01.json").read_text(encoding="utf-8"))["lessons"][4]["screens"]
        net = lambda texte: re.sub(r"\{ar\|([^}]*)}", r"\1", texte)
        self.inscrire("lire.c01.l01", "lire.c01.l02", "lire.c01.l03", "lire.c01.l04")
        self.voir("Commencer", toucher=True)
        rates = []

        def jouer(e: dict, reprise: bool) -> None:
            sorte = e["type"]
            if sorte == "note":
                self.voir(net(e["title"]))
            elif sorte == "trace":
                for f in e["forms"]:
                    self.page_blanche("Trace de mémoire")
                    self.ecrire(formes[f])
                    self.voir("Vérifier", toucher=True)
            elif sorte == "write":
                self.cinq_fois(formes[e["form"]], e["times"])
            elif sorte == "same":
                self.voir("Pareil ou différent ?")
                self.voir("Pareil" if e["first"] == e["second"] else "Différent", toucher=True)
            elif sorte == "listen":
                self.voir("Qu'entends-tu ?")
                self.voir(e["choices"][0], toucher=True)
            elif sorte == "see":
                # Les sons sont mélangés : le premier, juste ou non.
                self.voir("Comment ça se lit ?")
                self.voir("1", toucher=True)
                self.voir("Vérifier", toucher=True)
                if "Ce n'est pas ça" in self.voir("Continuer") and not reprise:
                    rates.append(e)
            elif sorte == "find":
                self.voir(net(e["ask"]))
                cases = [(x, y) for texte, x, y in self.t.ecran() if texte in e["cells"]]
                if len(cases) != len(e["cells"]):
                    self.echec(f"{len(cases)} cases au lieu de {len(e['cells'])}")
                for k in e["hits"][:1] + ([] if reprise else [1]) + e["hits"][1:]:
                    self.t.sh(f"input tap {cases[k][0]} {cases[k][1]}")
                    time.sleep(1)
                if not reprise:
                    if "Ce n'est pas ça" in self.voir("Réussi, avec une erreur"):
                        self.echec("tout est trouvé, et l'app dit « Ce n'est pas ça »")
                    Path(f"erreur-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                    self.dire("tout trouvé après une erreur : « Réussi, avec une erreur »")
                    rates.append(e)
            elif sorte == "build":
                self.voir("Écris ce que tu entends")
                for morceau in e["parts"]:
                    self.voir(morceau, toucher=True)
                self.voir("Vérifier", toucher=True)
            elif sorte == "read":
                self.voir("Lis à voix haute")
                for chose in e["items"]:
                    self.voir(chose["ar"], toucher=True)
            elif sorte == "ask":
                self.voir(net(e["ask"]))
                self.voir(e["choices"][0], toucher=True)
            elif sorte == "word":
                self.voir("Écris ce mot au doigt")
                g, h, d, b = self.t.zones["Zone où tracer au doigt"]
                large, haut = d - g, b - h
                ici = lambda p: (round(g + p[0] * large), round(h + p[1] * haut))
                for trait in ([(0.86, 0.36), (0.84, 0.5), (0.74, 0.54), (0.62, 0.54), (0.6, 0.4), (0.59, 0.16)], [(0.5, 0.38), (0.48, 0.52), (0.34, 0.55), (0.2, 0.52), (0.17, 0.38)]):
                    self.glisser([ici((a + (c - a) * k / 4, u + (v - u) * k / 4)) for (a, u), (c, v) in zip(trait, trait[1:]) for k in range(5)])
                for p in ((0.75, 0.66), (0.34, 0.68)):
                    self.t.sh("input tap {} {}".format(*ici(p)))
                self.voir("Comparer", toucher=True)
                self.voir("As-tu bien écrit le mot ?")
                Path(f"mot-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                self.voir("Oui" if reprise else "Non", toucher=True)
                self.dire("le mot écrit au doigt, " + ("jugé bon" if reprise else "jugé faux"))
                if not reprise:
                    rates.append(e)
                return
            self.voir("Continuer", toucher=True)

        for e in ecrans:
            jouer(e, reprise=False)
        for e in rates:
            self.voir("Exercice repris")
            jouer(e, reprise=True)
        self.voir("Leçon terminée !")
        self.dire(f"ce qui était raté est revenu à la fin : {', '.join(e['type'] for e in rates)}")
        self.sans_plantage()
        print("TOUT VA BIEN")

    def photographier(self, *cibles: str) -> None:
        """Joue la leçon de ces écrans jusqu'au dernier. Juste ou faux, peu importe : la leçon continue."""
        contenu = RACINE / "app/src/main/assets/content/lire"
        formes = json.loads((contenu / "traces.json").read_text(encoding="utf-8"))
        lecons = [l for n in range(1, 11) for l in json.loads((contenu / f"c{n:02d}.json").read_text(encoding="utf-8"))["lessons"]]
        ids = [l["id"] for l in lecons]
        rang, restent = ids.index(cibles[0].split("#")[0]), set(cibles)
        net = lambda texte: re.sub(r"\{ar\|([^}]*)}", r"\1", texte)
        if rang:
            self.inscrire(*ids[:rang])
        self.voir("Commencer", toucher=True)
        for e in lecons[rang]["screens"]:
            sorte = e["type"]
            if sorte == "note":
                self.voir(net(e["title"]))
            elif sorte == "trace" and e.get("memory"):
                for f in e["forms"]:
                    self.page_blanche("Trace de mémoire")
                    self.ecrire(formes[f])
                    self.voir("Vérifier", toucher=True)
                    if f != e["forms"][-1]:
                        self.voir("Continuer", toucher=True)
            elif sorte == "trace":
                for _ in e["forms"]:
                    self.voir("Trace la lettre")
                    self.voir("Passer", toucher=True)
                    time.sleep(6)
            elif sorte == "write":
                self.cinq_fois(formes[e["form"]], e["times"])
            elif sorte == "same":
                self.voir("Pareil ou différent ?")
                self.voir("Pareil" if e["first"] == e["second"] else "Différent", toucher=True)
            elif sorte == "listen":
                self.voir("Qu'entends-tu ?")
                self.voir(e["choices"][0], toucher=True)
            elif sorte == "ask":
                self.voir(net(e["ask"]))
                self.voir(net(e["choices"][0]), toucher=True)
            elif sorte == "see":
                self.voir("Comment ça se lit ?")
                self.voir("1", toucher=True)
                self.voir("Vérifier", toucher=True)
            elif sorte == "find":
                self.voir(net(e["ask"]))
                cases = [(x, y) for texte, x, y in self.t.ecran() if texte in e["cells"]]
                for k in e["hits"]:
                    self.t.sh(f"input tap {cases[k][0]} {cases[k][1]}")
                    time.sleep(1)
            elif sorte == "build":
                self.voir("Écris ce que tu entends")
                for morceau in e["parts"]:
                    self.voir(morceau, toucher=True)
                self.voir("Vérifier", toucher=True)
            elif sorte == "read":
                self.voir("Lis à voix haute")
                for chose in e["items"]:
                    self.voir(chose["ar"], toucher=True)
            elif sorte in ("match", "order"):
                self.voir(net(e["ask"]))
            if e["id"] in restent:
                time.sleep(4)
                Path(f"ecran-{e['id'].replace('#', '-')}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                self.sans_plantage()
                self.dire(f"{e['id']} photographié")
                restent.remove(e["id"])
                if not restent:
                    print("TOUT VA BIEN")
                    return
            if sorte == "match":
                for paire in e["pairs"]:
                    for cote in (paire["left"], net(paire["right"]).split(",")[0]):
                        self.voir(cote, toucher=True)
                        time.sleep(1)
            elif sorte in ("order", "word"):
                self.echec(f"« ecran » ne sait pas jouer {e['id']} ({sorte})")
            self.voir("Continuer", toucher=True)
        self.echec(f"écrans introuvables : {', '.join(restent)}")

    def manche(self, id_: str = "lire.c03.m02") -> None:
        contenu = RACINE / "app/src/main/assets/content/lire"
        lecons = [l for n in range(1, 11) for l in json.loads((contenu / f"c{n:02d}.json").read_text(encoding="utf-8"))["lessons"]]
        ids = [l["id"] for l in lecons]
        questions = {q["right"]["ar"]: q for q in lecons[ids.index(id_)]["round"]["questions"]}

        def photo(n: int) -> None:
            Path(f"manche-{n}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
            self.sans_plantage()

        def repondre(juste: bool, avant: str | None, limite: float = 240) -> str:
            """Lit la lettre au tableau, puis touche la bonne case, ou une autre ; rend cette lettre."""
            fin = time.time() + limite
            while time.time() < fin:
                ecran = self.t.ecran()
                cases = [texte for texte, _, _ in ecran]
                lettre = next((c for c in cases if c in questions and c != avant), None)
                if lettre:
                    bonne = questions[lettre]["right"]["latin"]
                    autres = [a["latin"] for a in questions[lettre]["others"] if a["latin"] in cases]
                    if bonne not in cases or len(autres) != 3:
                        self.echec(f"{lettre} : {bonne} et trois autres attendus, cases : {cases}")
                    self.toucher(ecran, bonne if juste else autres[0])
                    return lettre
                self.sans_plantage()
            self.echec("aucune lettre au tableau")

        self.inscrire(*ids[: ids.index(id_)])
        self.voir(lecons[ids.index(id_)]["title"])  # la prochaine étape
        def sans_nombre(ou: str) -> list[str]:
            """Nulle part on ne lit combien de questions a une manche."""
            textes = [" ".join(texte.split()) for texte, _, _ in self.t.ecran()]
            trahi = [x for x in textes if re.search(r"\b(?:20|vingt)\b|questions", x, re.I)]
            if trahi:
                self.echec(f"{ou} dit combien de questions a la manche : {trahi}")
            return textes

        sans_nombre("l'accueil")
        self.voir("Commencer", toucher=True)
        self.voir("Le bon son")
        time.sleep(3)
        sans_nombre("la page d'ouverture")
        photo(1)
        self.voir("Commencer", toucher=True)
        lettre, justes = None, 0
        # Trois réponses seulement : lire l'écran prend ici près de dix secondes, et la manche n'en dure que soixante.
        for juste in (True, True, False):
            lettre = repondre(juste, lettre)
            justes += juste
            if justes == 2 and juste:
                photo(2)
        self.dire(f"{justes} bonnes réponses et une erreur ; le temps s'écoule")
        self.voir("Temps écoulé")
        time.sleep(8)
        ecran = sans_nombre("le score")
        photo(3)
        if str(justes) not in ecran or "bonnes réponses" not in ecran or "À réentendre" not in ecran:
            self.echec(f"score attendu : {justes} bonnes réponses ; écran : {ecran}")
        # Validée à 12 bonnes réponses quand la lettre s'affiche, à 8 quand il faut écouter.
        seuil = 12 if lecons[ids.index(id_)]["round"]["game"] == "sound" else 8
        if f"Il faut {seuil} bonnes réponses pour valider la manche." not in ecran or "Manche validée" in ecran:
            self.echec(f"la manche n'est pas validée, et l'écran doit le dire : {ecran}")
        self.dire(f"temps écoulé : {justes} bonnes réponses, pas encore validée")
        self.voir("Rejouer", toucher=True)
        premiere = repondre(True, None)
        self.voir("Fermer", toucher=True)
        self.voir("Cette manche ne comptera pas.")
        self.voir("Continuer", "Rester", toucher=True)
        repondre(True, premiere)
        self.voir("Fermer", toucher=True)
        self.voir("Quitter", toucher=True)
        self.voir("Ta prochaine étape")
        base = f"/data/data/{APP}/databases/progression.db"
        faites = self.t.sh(f"sqlite3 {base} \"SELECT first_try_correct, exercise_count, passed FROM activity_result WHERE activity_id = '{id_}';\"").split()
        if faites != [f"{justes}|20|0"]:
            self.echec(f"une seule manche doit compter, {justes} bonnes réponses, pas validée : {faites}")
        self.voir(lecons[ids.index(id_)]["title"])  # pas validée, elle reste la prochaine étape
        self.sans_plantage()
        print("TOUT VA BIEN")

    def tracer(self, forme: dict, rang: int | None = None) -> None:
        """Suit les traits de [forme] au doigt (ou le seul trait [rang]), par petits glissés : l'encre attend là où le précédent s'est arrêté."""
        g, h, d, b = self.t.zones["Zone où tracer au doigt"]
        dp = int(re.search(r"(\d+)$", self.t.sh("wm density")).group(1)) / 160
        place, k = self.page(forme)
        gestes = []
        for i, trait in enumerate(forme["traits"]):
            if rang not in (None, i):
                continue
            # Un petit signe : la page s'approche de lui (la même règle que dans TraceViews.kt).
            bords = [min(p[0] - p[2] for p in trait), min(p[1] - p[2] for p in trait), max(p[0] + p[2] for p in trait), max(p[1] + p[2] for p in trait)]
            cote, pres = max(bords[2] - bords[0], bords[3] - bords[1]), place
            grand = min(130 * dp / cote, 0.72 * dp)
            if i and cote * k < 95 * dp and grand > 1.2 * k:
                pres = lambda p: (round((g + d) / 2 + (p[0] - (bords[0] + bords[2]) / 2) * grand), round((h + b) / 2 + (p[1] - (bords[1] + bords[3]) / 2) * grand))
            # Un point sur trois, et chaque demi-tour : l'encre attend qu'on aille jusqu'au bout de la dent.
            coins = {j for j in range(1, len(trait) - 1) if sum((trait[j][c] - trait[j - 1][c]) * (trait[j + 1][c] - trait[j][c]) for c in (0, 1)) < 0}
            points = [pres(p) for j, p in enumerate(trait) if j % 3 == 0 or j in coins or j == len(trait) - 1]
            gestes += [f"input swipe {a[0]} {a[1]} {z[0]} {z[1]} 250" for a, z in zip(points, points[1:])]
        gestes += [f"input tap {x} {y}" for x, y in map(place, forme.get("points", []) if rang is None else [])]
        self.t.sh("; ".join(gestes), attente=600)

    def lendemain(self) -> None:
        """Avance le téléphone d'un jour : les cartes de la première leçon sont à revoir."""
        self.t.adb("root")
        time.sleep(3)
        self.t.sh(f"settings put global auto_time 0; am force-stop {APP}; date @$(($(date +%s) + 86400)); am broadcast -a android.intent.action.TIME_SET > /dev/null")
        self.t.sh(OUVRIR)
        self.voir("Révisons ce qu'on a vu la dernière fois")
        Path(f"jour-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
        self.voir("Réviser", toucher=True)
        self.voir("Garde tes lettres en tête")
        self.voir("Réviser", toucher=True)
        self.dire("la fenêtre du jour, puis celle qui explique Réviser")
        for _ in range(12):
            vu = self.voir("Voir", "Je savais", "Retrouve la lettre", "Trace la lettre que tu entends", "Comment ça s'écrit ?", "Continuer", "Révision terminée !")
            if "Révision terminée !" in vu:
                break
            if "Je savais" in vu:
                Path(f"carte-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
                self.voir("Je savais", toucher=True)
            elif "Continuer" in vu:
                self.voir("Continuer", toucher=True)
            elif "Voir" in vu:
                self.voir("Voir", toucher=True)
            elif "Trace la lettre que tu entends" in vu:
                self.page_blanche("Trace la lettre que tu entends")
                self.ecrire(json.loads((RACINE / "app/src/main/assets/content/lire/traces.json").read_text(encoding="utf-8"))["ب.seule"])
                self.voir("Vérifier", toucher=True)
                self.voir("Continuer")
                Path(f"reviser-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
            else:
                # Un choix : la première case d'arabe ; juste ou non, la séance continue.
                for texte, x, y in self.t.ecran():
                    if re.fullmatch("[\u0600-\u06ff]+", texte):
                        self.t.sh(f"input tap {x} {y}")
                        break
        else:
            self.echec("la révision ne se termine pas")
        self.dire("la révision du lendemain est finie")
        self.voir("Continuer", toucher=True)

    def heure(self, jour: int, heure: str) -> None:
        """Règle le téléphone au [jour] mars 2027, à cette heure (« 0230 »)."""
        self.t.sh(f"date 03{jour:02}{heure}2027.00; am broadcast -a android.intent.action.TIME_SET > /dev/null")

    def jour(self, cours: str, lettre: str) -> None:
        """La journée va de 3 h à 3 h : la fenêtre du jour, dans les cours puis dans « L'alphabet arabe »."""
        fenetre = ("Révisons ce qu'on a vu la dernière fois", "Révisons ce qu'on a vu les dernières fois")
        dossier = f"/data/data/{APP}"
        self.t.adb("root")
        time.sleep(3)
        self.t.sh(f"settings put global auto_time 0; am force-stop {APP}")
        appris = (date(2027, 3, 9) - date(1970, 1, 1)).days
        valeurs = ", ".join(f"('{cle}', {sorte}, 1.0, 5.0, {appris}, {appris + 1}, 1, 0, 3)" for cle, sorte in ((cours, 0), (lettre, 3)))
        self.dire("cartes à revoir : " + self.t.sh(f'sqlite3 {dossier}/databases/revision.db "INSERT INTO review_card (card_key, kind, stability, difficulty, last_review_day, due_day, reps, lapses, last_grade) '
                                                   f'VALUES {valeurs}; SELECT count(*) FROM review_card;"').strip())
        for monde, le, accueil in (("COURSES", 10, "Chapitre 1"), ("READING", 11, "Ta première lettre")):
            # Sans remplacer le fichier : il doit rester à l'app, sinon elle ne peut plus le lire.
            reglages = f"{dossier}/shared_prefs/reglages.xml"
            autre = "READING" if monde == "COURSES" else "COURSES"
            self.t.sh(f"am force-stop {APP}; sed 's/>{autre}</>{monde}</' {reglages} > /data/local/tmp/r.xml; cat /data/local/tmp/r.xml > {reglages}")
            self.heure(le, "0230")
            self.t.sh(OUVRIR)
            self.voir(accueil)
            time.sleep(45)
            if any(texte in fenetre for texte, _, _ in self.t.ecran()):
                self.echec("la fenêtre du jour s'ouvre avant 3 h")
            self.dire(f"{monde}, 2 h 30 : c'est encore la veille, pas de fenêtre")
            # L'app reste ouverte, on y revient après 3 h.
            self.t.sh("input keyevent KEYCODE_HOME")
            self.heure(le, "0301")
            self.t.sh(OUVRIR)
            self.voir(*fenetre)
            time.sleep(3)
            Path(f"jour-{monde.lower()}-{self.t.version}.png").write_bytes(self.t.adb("exec-out", "screencap", "-p"))
            self.voir("Plus tard", toucher=True)
            self.t.sh(f"am force-stop {APP}")
            self.heure(le, "2359")
            self.t.sh(OUVRIR)
            self.voir(accueil)
            time.sleep(45)
            if any(texte in fenetre for texte, _, _ in self.t.ecran()):
                self.echec("la fenêtre du jour revient dans la même journée")
            self.dire(f"{monde}, 3 h 01 : la fenêtre du jour, puis plus rien jusqu'au soir")
        self.sans_plantage()
        print("TOUT VA BIEN")

    def pile(self, *textes: str, secondes: int = 25) -> None:
        self.t.adb("root")
        time.sleep(3)
        self.t.sh("setenforce 0; touch /data/anr/traces.txt; chmod 666 /data/anr/traces.txt")
        for texte in textes[:-1]:
            self.voir(texte, toucher=True)
        self.voir(textes[-1])
        ecran, numero = self.t.ecran(), self.t.sh(f"pidof {APP}")
        self.t.sh("> /data/anr/traces.txt; logcat -c")
        self.toucher(ecran, textes[-1])
        self.t.sh(f"for i in $(seq {secondes * 2}); do kill -3 {numero}; sleep 0.5; done")
        piles = Counter()
        for pile in re.findall(r'"main" prio.*?\n\n', self.t.sh("cat /data/anr/traces.txt"), re.S):
            fonctions = re.findall(r"  at (\S+)\(", pile)
            piles[" < ".join([*fonctions[:1], *[f for f in fonctions[1:] if APP in f][:2]]) or "(système)"] += 1
        for fonctions, fois in piles.most_common(15):
            print(f"{fois:4} {fonctions}")
        print(self.t.sh("logcat -d | grep -E 'Skipped|ANR in' | tail -5"))

    def entendu(self) -> bool:
        """À la fin d'un son, Android note dans son journal combien d'échantillons sont sortis du haut-parleur."""
        journal = self.t.sh("logcat -d | grep AudioTrack")
        return any(int(n) > 5000 for n in re.findall(r"stop\(.*called with (\d+) frames delivered", journal))


def main() -> None:
    ordre, *reste = sys.argv[1:] or ["aide"]
    version = next((r for r in reste if r in IMAGES), "26")
    if ordre == "preparer":
        preparer(version)
    elif ordre == "demarrer":
        Telephone(version).demarrer()
    elif ordre == "essayer":
        Essai(Telephone(version)).jouer(next(r for r in reste if r not in IMAGES))
    elif ordre == "lire":
        Essai(Telephone(version)).lire(next(r for r in reste if r not in IMAGES))
    elif ordre == "hamza":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r not in IMAGES))
        essai.voir("Pas encore", toucher=True)
        essai.voir("Ta première lettre")
        essai.inscrire("lire.c01.l01", "lire.c01.l02")
        essai.hamza()
    elif ordre == "mot":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r not in IMAGES))
        essai.voir("Pas encore", toucher=True)
        essai.voir("Ta première lettre")
        essai.mot()
    elif ordre == "ecran":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r.endswith(".apk")))
        essai.voir("Pas encore", toucher=True)
        essai.voir("Ta première lettre")
        essai.photographier(*[r for r in reste if r.startswith("lire.")])
    elif ordre == "manche":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r not in IMAGES))
        essai.voir("Pas encore", toucher=True)
        essai.voir("Ta première lettre")
        essai.manche()
    elif ordre == "badges":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r not in IMAGES))
        essai.voir("Oui", toucher=True)
        essai.voir("C'est parti !", toucher=True)
        essai.voir("Chapitre 1")
        essai.badges_d_un_coup("serie-lecons-1", "serie-revisions-1", "jours-etude-1")
    elif ordre == "maj":
        Essai(Telephone(version)).maj(*[r for r in reste if r.endswith(".apk")])
    elif ordre == "jour":
        essai = Essai(Telephone(version))
        essai.installer(next(r for r in reste if r not in IMAGES))
        essai.voir("Oui", toucher=True)
        essai.voir("C'est parti !", toucher=True)
        essai.voir("Chapitre 1")
        essai.jour("w:bayt", "lire:voir:ba.seule")
    elif ordre == "pile":
        Essai(Telephone(version)).pile(*[r for r in reste if r not in IMAGES])
    elif ordre == "eteindre":
        Telephone(version).adb("emu", "kill")
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
