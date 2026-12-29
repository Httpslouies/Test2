#!/bin/sh
# Monta a pasta docs/ (o site publicado pelo GitHub Pages) a partir da mesma
# página que vai dentro do APK, acrescentando o que o iPhone precisa para
# instalar o app na tela de início: ícone, manifest e service worker.
set -e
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
