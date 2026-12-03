#!/usr/bin/env bash
# Gera um .AppImage real a partir do createReleaseDistributable (pasta jpackage).
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
APP_NAME="Yaku"
VERSION="$(sed -n 's/^appVersionName=//p' "$ROOT/gradle.properties")"
ARCH="$(uname -m)"
case "$ARCH" in
  x86_64|amd64) ARCH="x86_64" ;;
  aarch64|arm64) ARCH="aarch64" ;;
esac

DIST_DIR="$ROOT/composeApp/build/compose/binaries/main-release/app/$APP_NAME"
OUT_DIR="$ROOT/composeApp/build/compose/binaries/main-release/appimage"
APPDIR="$OUT_DIR/${APP_NAME}.AppDir"
OUT_FILE="$OUT_DIR/${APP_NAME}-${VERSION}-${ARCH}.AppImage"
TOOL_DIR="$ROOT/.cache/appimage"
APPIMAGETOOL="$TOOL_DIR/appimagetool-${ARCH}.AppImage"
ICON_SRC="$ROOT/composeApp/icons/icon.png"

SKIP_BUILD=0
for arg in "$@"; do
  case "$arg" in
    --skip-build) SKIP_BUILD=1 ;;
    -h|--help)
      cat <<EOF
Uso: $(basename "$0") [--skip-build]

  Gera ${APP_NAME}-${VERSION}-${ARCH}.AppImage a partir do distributable release.

  --skip-build   não roda Gradle (usa a pasta já gerada)
EOF
      exit 0
      ;;
    *)
      echo "Argumento desconhecido: $arg (use --help)" >&2
      exit 1
      ;;
  esac
done

if [[ "$(uname -s)" != "Linux" ]]; then
  echo "AppImage só pode ser gerado no Linux." >&2
  exit 1
fi

if [[ "$SKIP_BUILD" -eq 0 ]]; then
  echo ">> Gerando distributable release..."
  (cd "$ROOT" && ./gradlew :composeApp:createReleaseDistributable --console=plain)
fi

if [[ ! -x "$DIST_DIR/bin/$APP_NAME" ]]; then
  echo "Distributable não encontrado em: $DIST_DIR" >&2
  echo "Rode sem --skip-build ou: ./gradlew :composeApp:createReleaseDistributable" >&2
  exit 1
fi

if [[ ! -x "$APPIMAGETOOL" ]]; then
  echo ">> Baixando appimagetool (${ARCH})..."
  mkdir -p "$TOOL_DIR"
  url="https://github.com/AppImage/appimagetool/releases/download/continuous/appimagetool-${ARCH}.AppImage"
  curl -fL --retry 3 --retry-delay 2 -o "$APPIMAGETOOL" "$url"
  chmod +x "$APPIMAGETOOL"
fi

echo ">> Montando AppDir..."
rm -rf "$APPDIR"
mkdir -p "$APPDIR"
cp -a "$DIST_DIR/." "$APPDIR/"

# Launcher do jpackage resolve lib/ relativo a bin/; AppRun na raiz aponta pra ele.
ln -sfn "bin/$APP_NAME" "$APPDIR/AppRun"

cp -f "$ICON_SRC" "$APPDIR/${APP_NAME}.png"

cat > "$APPDIR/${APP_NAME}.desktop" <<EOF
[Desktop Entry]
Name=${APP_NAME}
Comment=Yaku (役): utilitários do dia a dia
Exec=AppRun
Icon=${APP_NAME}
Type=Application
Categories=Utility;
Terminal=false
StartupNotify=true
EOF

mkdir -p "$OUT_DIR"
rm -f "$OUT_FILE"

echo ">> Empacotando $OUT_FILE ..."
# Sem FUSE (comum em containers/CI): extrai o appimagetool e roda.
export APPIMAGE_EXTRACT_AND_RUN=1
"$APPIMAGETOOL" "$APPDIR" "$OUT_FILE"
chmod +x "$OUT_FILE"

echo
echo "Pronto: $OUT_FILE"
du -sh "$OUT_FILE"
