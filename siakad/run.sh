#!/usr/bin/env sh
set -eu
JAR="target/siakad-1.0-SNAPSHOT.jar"
if [ ! -f "$JAR" ]; then
  echo "Berkas aplikasi belum tersedia. Jalankan mvn clean package terlebih dahulu." >&2
  exit 1
fi
exec java -jar "$JAR" "$@"
