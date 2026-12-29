#!/bin/bash
# run.sh scène… : compile les écrans de l'app et enregistre une image de chaque scène dans out/ (voir README.md)
set -e
cd "$(dirname "$0")"
# Sans cela, une lettre arabe donnée en option (« ecrit-ن ») arrive illisible à Java.
export LC_ALL=C.UTF-8
JAR=libs/collection-desktop.jar
if [ ! -f $JAR ]; then
  mkdir -p libs
  curl -sSfL -o $JAR https://maven-central.storage-download.googleapis.com/maven2/org/jetbrains/compose/collection-internal/collection-desktop/1.6.0-beta02/collection-desktop-1.6.0-beta02.jar
fi
python3 gen_r.py
gradle --console=plain -q compileKotlin cp > build.log 2>&1 || { grep -vE "^(Picked up|w:)" build.log | head -40; exit 1; }
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -Dlab.dir="$PWD" -Dlab.cache="$PWD/cache" -Djava.awt.headless=true -Dskiko.renderApi=SOFTWARE $LAB_OPTS -cp "$(cat cp.txt)" lab.MainKt "$@" 2>&1 | grep -v '^Picked up'
