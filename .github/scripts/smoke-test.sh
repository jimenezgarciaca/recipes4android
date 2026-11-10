#!/usr/bin/env bash
# Prueba de arranque: instala el APK en el emulador, abre la app y comprueba
# que sigue en ejecución. Deja capturas y registros en /tmp/ci-log.
set -u

VARIANT="${VARIANT:-debug}"
OUT=/tmp/ci-log
mkdir -p "$OUT"

APK=$(ls androidApp/build/outputs/apk/"$VARIANT"/*.apk | head -1)
PKG=com.jimenezgarciaca.recipes4android
if [ "$VARIANT" = "debug" ]; then PKG="$PKG.debug"; fi

if ! adb install -r "$APK" > "$OUT/install.txt" 2>&1; then
  cat "$OUT/install.txt"
  echo "No se pudo instalar el APK" > "$OUT/smoke.txt"
  exit 1
fi

adb logcat -c
adb shell am start -W -n "$PKG/com.jimenezgarciaca.recipes4android.AppActivity" > "$OUT/start.txt" 2>&1
sleep 20

adb exec-out screencap -p > "$OUT/screen.png" || true
adb logcat -d -b crash > "$OUT/crash.txt" 2>&1 || true
adb logcat -d > "$OUT/logcat.txt" 2>&1 || true
grep -E "AndroidRuntime|FATAL|$PKG|System.err" "$OUT/logcat.txt" > "$OUT/logcat-app.txt" || true

if adb shell pidof "$PKG" > /dev/null 2>&1; then
  echo "OK: la app sigue en ejecución tras 20 s" | tee "$OUT/smoke.txt"
  exit 0
fi

echo "ERROR: la app no está en ejecución (cierre al arrancar)" | tee "$OUT/smoke.txt"
cat "$OUT/crash.txt"
exit 1
