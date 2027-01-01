#!/usr/bin/env python3
"""Fabrique « Loura essai » : l'app du dépôt, à installer À CÔTÉ de la vraie, pour montrer une nouveauté quand GitHub ne compile pas.

    ANDROID_HOME=/opt/android-sdk python3 tools/version_essai.py SORTIE.apk

- Un autre nom et un autre identifiant (`….essai`) : la vraie app et sa progression ne sont jamais touchées. À désinstaller après l'essai.
- Une clé d'essai, propre à ce conteneur : une nouvelle version d'essai peut demander de désinstaller la précédente.
- Seulement les sons de « L'alphabet arabe » (2 Mo au lieu de 135) : dans les cours, la voix du téléphone remplace les sons enregistrés.

Installer d'abord les outils d'Android : docs/poids.md § 5.
"""
import json
import os
import shutil
import subprocess
import sys
import tempfile
from pathlib import Path

RACINE = Path(__file__).resolve().parent.parent
sys.path[:0] = [str(RACINE / "tools/lire"), str(RACINE / "tools/ecoute")]
from sons import fichier  # noqa: E402

ASSETS = RACINE / "app/src/main/assets"


def textes(x, cles=("ar", "sound", "word", "first", "second", "syllables", "sounds", "words", "choices")) -> set[str]:
    """Tout l'arabe que le cours peut faire entendre."""
    if isinstance(x, dict):
        return set().union(*(({v} if isinstance(v, str) else set(v) if v and isinstance(v[0], str) else textes(v)) if k in cles else textes(v) for k, v in x.items() if v), set())
    return set().union(*(textes(v) for v in x), set()) if isinstance(x, list) else set()


def main() -> None:
    sortie = Path(sys.argv[1]).resolve()
    with tempfile.TemporaryDirectory() as t:
        dossier = Path(t) / "assets"
        shutil.copytree(ASSETS, dossier, ignore=lambda d, noms: [n for n in noms if Path(d) == ASSETS / "audio" and n != "lire"])
        mots = set().union(*(textes(json.loads(f.read_text(encoding="utf-8"))) for f in (ASSETS / "content/lire").glob("*.json")))
        gardes = {f for f in map(fichier, mots) if f.exists()}
        for f in gardes:
            shutil.copy2(f, dossier / "audio" / f.name)
        print(len(gardes), "mots enregistrés gardés, en plus des syllabes")
        options = ["-I", str(RACINE / "tools/miroir.init.gradle")]
        subprocess.run([str(RACINE / "gradlew"), "-p", str(RACINE), ":app:assembleRelease", "-q", f"-Pessai={dossier}", *options], check=True, env={**os.environ, "ANDROID_HOME": os.environ.get("ANDROID_HOME", "/opt/android-sdk")})
        shutil.copy2(RACINE / "app/build/outputs/apk/release/app-release.apk", sortie)
    print(f"{sortie} : {sortie.stat().st_size / 1e6:.1f} Mo")


if __name__ == "__main__":
    main()
