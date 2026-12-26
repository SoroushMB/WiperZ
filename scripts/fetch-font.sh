#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
FONT_DIR="${ROOT_DIR}/app/src/main/res/font"
LICENSE_DIR="${ROOT_DIR}/app/src/main/assets/licenses"
FONT_OUT="${FONT_DIR}/google_sans_flex.ttf"
LICENSE_OUT="${LICENSE_DIR}/OFL-GoogleSansFlex.txt"

mkdir -p "${FONT_DIR}" "${LICENSE_DIR}"

echo "Fetching Google Sans Flex variable font (SIL OFL 1.1)..."
curl -fL --retry 3 \
  "https://raw.githubusercontent.com/google/fonts/main/ofl/googlesansflex/GoogleSansFlex%5BROND%2Copsz%2Cslnt%2Cwdth%2Cwght%5D.ttf" \
  -o "${FONT_OUT}"

echo "Fetching SIL Open Font License..."
curl -fL --retry 3 \
  "https://raw.githubusercontent.com/google/fonts/main/ofl/googlesansflex/OFL.txt" \
  -o "${LICENSE_OUT}"

SIZE=$(wc -c < "${FONT_OUT}")
if [ "${SIZE}" -lt 100000 ]; then
  echo "ERROR: Downloaded font looks too small (${SIZE} bytes)." >&2
  exit 1
fi

HEADER=$(xxd -p -l 4 "${FONT_OUT}")
if [ "${HEADER}" != "00010000" ] && [ "${HEADER}" != "74727565" ]; then
  echo "ERROR: Unexpected TTF header: ${HEADER}" >&2
  exit 1
fi

if command -v uvx >/dev/null 2>&1; then
  echo "Pinning unused slnt=0 and wdth=100 axes (keeps ROND, opsz, wght and all glyphs)..."
  TMP_OUT="${FONT_OUT}.instanced"
  uvx --from fonttools python -c "
from fontTools.ttLib import TTFont
from fontTools.varLib.instancer import instantiateVariableFont
f = TTFont('${FONT_OUT}')
inst = instantiateVariableFont(f, {'slnt': 0.0, 'wdth': 100.0}, inplace=False)
inst.save('${TMP_OUT}')
"
  mv "${TMP_OUT}" "${FONT_OUT}"
  SIZE=$(wc -c < "${FONT_OUT}")
else
  echo "NOTE: uvx not found; kept full 5-axis TTF. Install uv to pin unused slnt/wdth axes."
fi

echo "Embedded Google Sans Flex (${SIZE} bytes, header ${HEADER}) -> ${FONT_OUT}"
echo "Embedded OFL license -> ${LICENSE_OUT}"
