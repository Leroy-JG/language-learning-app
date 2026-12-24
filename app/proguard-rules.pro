# L'APK ne garde des bibliothèques que ce que l'app peut atteindre (docs/poids.md). Réglage volontairement prudent :
# seul le code jamais utilisé est retiré ; rien n'est renommé, rien n'est réécrit, et le code de Loura reste entier
# (sauf les outils de core/, qui ne servent qu'à la compilation).
-dontobfuscate
-dontoptimize
-keep class !io.github.leroyjg.arabe.tools.**,io.github.leroyjg.arabe.** { *; }
