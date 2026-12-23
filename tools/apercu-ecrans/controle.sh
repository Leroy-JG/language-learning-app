#!/bin/bash
# controle.sh largeur hauteur texte arabe pas sombre : affiche un écran de leçon sur « pas » (question puis correction), en quatre
# morceaux à la fois, et note les textes coupés dans out/controle-*.tsv. Exemple, tous les écrans : ./controle.sh 360 740 1 1 1 0
cd "$(dirname "$0")"
./run.sh > /dev/null || exit 1
for k in 0 1 2 3; do
  java -Dstdout.encoding=UTF-8 -Dlab.dir="$PWD" -Dlab.cache="$PWD/cache" -Djava.awt.headless=true -Dskiko.renderApi=SOFTWARE $LAB_OPTS -cp "$(cat cp.txt)" lab.MainKt controle $1 $2 $3 $4 $k 4 $5 $6 controle-$k.tsv 2>&1 | grep -v '^Picked up' &
done
wait
