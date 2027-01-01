#!/bin/bash
# controle-lire.sh largeur hauteur texte arabe sombre : affiche chaque écran et chaque carte de « L'alphabet arabe » (question puis
# correction), en quatre morceaux à la fois, et note les textes coupés dans out/controle-lire-*.tsv (une demi-minute).
# Exemple : ./controle-lire.sh 360 640 1 1 0, puis avec de très gros textes : ./controle-lire.sh 360 640 1.3 1.5 0
cd "$(dirname "$0")"
./run.sh > /dev/null || exit 1
export LC_ALL=C.UTF-8
for k in 0 1 2 3; do
  java -Dstdout.encoding=UTF-8 -Dlab.dir="$PWD" -Dlab.cache="$PWD/cache" -Djava.awt.headless=true -Dskiko.renderApi=SOFTWARE $LAB_OPTS -cp "$(cat cp.txt)" lab.MainKt controle-lire $1 $2 $3 $4 $k 4 $5 controle-lire-$k.tsv 2>&1 | grep -v '^Picked up\|^cours' &
done
wait
