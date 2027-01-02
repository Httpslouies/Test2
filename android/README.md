# Contas do Mês — app Android

App de controle de despesas mensais: despesas fixas, faturas de cartão e compras
parceladas, com salário e saldo restante. Os dados ficam salvos no aparelho.

O app em si é a página `app/src/main/assets/index.html` (HTML/CSS/JS, sem
dependências externas). O projeto Android é só um WebView em tela cheia que
carrega essa página — ver `app/src/main/java/com/luiz/contas/MainActivity.java`.

## Compilar

Precisa de JDK 17+, Gradle 8.x e o Android SDK (plataforma 34, build-tools 34.0.0).

```sh
export ANDROID_HOME=/caminho/para/o/android-sdk
cd android
gradle assembleDebug
```

O APK sai em `app/build/outputs/apk/debug/app-debug.apk`, assinado com a chave de
debug — serve para instalar direto no celular, não para publicar na Play Store.
Para publicar, gere uma chave própria e configure um `signingConfig` de release
em `app/build.gradle`.

Para atualizar o conteúdo do app, edite `app/src/main/assets/index.html` e
compile de novo.

## Versão web (iPhone e qualquer navegador)

`docs/` é o site publicado pelo GitHub Pages. Ele tem o **seu próprio**
`index.html`: as versões iOS e Android são independentes e evoluem separadas
(veja o `CLAUDE.md` na raiz).

```sh
./android/gerar-asset.sh <pagina.html>   # atualiza só o HTML dentro do APK
./gerar-site.sh --forcar                 # sobrescreve a versão iOS com a Android
```

O segundo comando existe só para igualar as duas de propósito; ele apaga
qualquer ajuste feito apenas no iOS, por isso exige `--forcar`.

O site é um PWA: no iPhone, abrir no Safari e usar Compartilhar → Adicionar à
Tela de Início instala um ícone que abre em tela cheia e funciona sem internet.

## Widget da tela inicial (4x2)

`ContasWidget` mostra quanto já saiu no mês, quanto sobrou, uma barra de
progresso e um "+" que abre o app direto na tela de novo gasto.

O widget roda fora do WebView, então não enxerga o `localStorage` onde o app
guarda tudo. A ponte é esta: `MainActivity.Ponte` é exposta à página como
`AndroidApp`, a página chama `AndroidApp.resumo(...)` ao fim de cada `render()`
com os números do mês, e isso grava em `SharedPreferences` e manda o widget se
redesenhar. O widget só lê esse resumo — a fonte da verdade continua sendo o
`localStorage` do app.

Tocar no "+" abre a `MainActivity` com o extra `novo_gasto`, e ela chama
`window.novoGastoRapido()` na página assim que o carregamento termina.

## Assinatura

O APK é assinado com uma chave própria do app, guardada **fora** do
repositório. Sem ela, um APK novo não atualiza o que está instalado: o Android
recusa com "App não instalado", porque a assinatura mudou.

```sh
export CONTAS_KEYSTORE=/caminho/para/contas-chave.jks
export CONTAS_SENHA=...
cd android && gradle assembleDebug
```

Sem essas variáveis o build usa a chave de debug da máquina, que muda de
ambiente para ambiente — serve para testar, não para atualizar o celular.

## Backup

O app guarda tudo só no aparelho. "Fazer backup" copia um texto com todos os
meses; "Restaurar backup" cola esse texto de volta. É o que salva os dados
antes de desinstalar ou trocar de celular.
