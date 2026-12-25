#!/usr/bin/env python3
"""Essaie l'APK pour de vrai, sur un téléphone virtuel sans écran (docs/poids.md, § 5).

    python3 tools/essai-telephone/essai.py preparer  [26|30]    installe le téléphone virtuel (une fois, quelques minutes)
    python3 tools/essai-telephone/essai.py demarrer  [26|30]    l'allume et attend qu'il soit prêt
    python3 tools/essai-telephone/essai.py essayer   loura.apk [26|30]
    python3 tools/essai-telephone/essai.py pile "Les objets de la maison" "Commencer"
    python3 tools/essai-telephone/essai.py eteindre  [26|30]

26 = Android 8 (le plus ancien accepté), 30 = Android 11. « essayer » installe l'APK à neuf, ouvre la première leçon, écoute un mot
jusqu'au bout, puis visite Réviser et Paramètres. Il s'arrête à la première erreur, avec une photo de l'écran dans essai-*.png.

« pile » (Android 8, app déjà ouverte) touche ces textes l'un après l'autre et relève, après le dernier, ce que fait le fil de l'affichage
pendant 25 secondes : une fonction qui revient souvent fige l'écran. « nativePollOnce » = il attend, tout va bien.

Dans l'environnement du cloud, rien n'accélère le téléphone virtuel : il est dix à vingt fois plus lent qu'un vrai (démarrage en 2 minutes
pour Android 8, huit pour Android 11 ; plus récent, c'est trop lourd). Une fenêtre « ne répond pas » y est donc normale ; un plantage, jamais.
"""
import os
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

SDK = Path(os.environ.get("ANDROID_HOME", "/opt/android-sdk"))
AVD = Path(os.environ.get("ANDROID_AVD_HOME", "/opt/avd"))
APP = "io.github.leroyjg.arabe"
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
        fin = time.time() + limite
        while time.time() < fin:
            self.sans_plantage()
            ecran = self.t.ecran()
            passer = {"Wait": "responding", "OK": "installe une voix arabe"}
            for bouton, raison in passer.items():
                if any(raison in texte for texte, _, _ in ecran):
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

    def toucher(self, ecran, texte: str) -> None:
        for t, x, y in ecran:
            if t == texte or (len(texte) > 12 and texte in t):
                self.t.sh(f"input tap {x} {y}")
                return

    def jouer(self, apk: str) -> None:
        self.t.sh(f"pm uninstall {APP}; logcat -c; logcat -b crash -c")
        self.t.adb("push", apk, "/data/local/tmp/loura.apk", attente=900)
        if "Success" not in self.t.sh("pm install -r /data/local/tmp/loura.apk; rm /data/local/tmp/loura.apk", attente=900):
            self.echec("l'APK ne s'installe pas")
        self.dire("installé")
        self.t.sh(f"am start -n {APP}/.MainActivity")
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
    elif ordre == "pile":
        Essai(Telephone(version)).pile(*[r for r in reste if r not in IMAGES])
    elif ordre == "eteindre":
        Telephone(version).adb("emu", "kill")
    else:
        print(__doc__)


if __name__ == "__main__":
    main()
