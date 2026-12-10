@echo off
setlocal
set JAR=target\siakad-1.0-SNAPSHOT.jar
if not exist "%JAR%" (
  echo Berkas aplikasi belum tersedia. Jalankan mvn clean package terlebih dahulu.
  exit /b 1
)
java -jar "%JAR%" %*
endlocal
