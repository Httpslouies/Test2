#!/bin/sh
# ATENÇÃO: as versões iOS e Android são independentes (veja o CLAUDE.md).
# Este script SOBRESCREVE a versão iOS (docs/index.html) com a versão Android,
# jogando fora qualquer ajuste feito só no iOS. Só rode quando quiser mesmo
# levar uma mudança do Android para o iOS, e passando --forcar.
set -e
if [ "$1" != "--forcar" ]; then
  echo "Isto sobrescreve docs/index.html (versão iOS) com a versão Android."
  echo "Se é isso mesmo que você quer: ./gerar-site.sh --forcar"
  exit 1
fi
RAIZ="$(dirname "$0")"
SRC="$RAIZ/android/app/src/main/assets/index.html"
DEST="$RAIZ/docs/index.html"
[ -f "$SRC" ] || { echo "falta $SRC - rode antes o android/gerar-asset.sh"; exit 1; }
python3 - "$SRC" "$DEST" <<'PY'
import sys
src,dest=sys.argv[1],sys.argv[2]
t=open(src,encoding='utf-8').read()
cabeca='''<meta name="apple-mobile-web-app-capable" content="yes">
<meta name="mobile-web-app-capable" content="yes">
<meta name="apple-mobile-web-app-status-bar-style" content="black-translucent">
<meta name="apple-mobile-web-app-title" content="Contas do Mês">
<meta name="theme-color" content="#0b0f1c">
<link rel="manifest" href="manifest.webmanifest">
<link rel="apple-touch-icon" href="icone-180.png">
<link rel="icon" href="icone-192.png">
'''
t=t.replace('<style>',cabeca+'<style>',1)
t=t.replace('</body>',
  '<script>\n'
  "if('serviceWorker' in navigator)addEventListener('load',function(){navigator.serviceWorker.register('sw.js').catch(function(){})});\n"
  '</script>\n</body>',1)
open(dest,'w',encoding='utf-8').write(t)
print('site gerado em',dest)
PY
