# Contas do Mês

App de despesas mensais: despesas fixas, faturas de cartão e compras parceladas,
com salário e saldo restante. Os dados ficam salvos no aparelho de quem usa.

## Duas versões independentes — não misture

O mesmo app existe em duas versões, cada uma com **seu próprio arquivo**. Elas
começaram iguais e devem evoluir separadas: um pedido sobre uma **não** deve
alterar a outra.

| Versão | Arquivo do app | Para quem |
|---|---|---|
| **iOS / web** | `docs/index.html` | iPhone, via GitHub Pages; instalável pela tela de início |
| **Android** | `android/app/src/main/assets/index.html` | APK, empacotado pelo projeto em `android/` |

Regras:

- Pedido sobre iPhone, iOS, Safari, site ou tela de início → mexa **só** em `docs/`.
- Pedido sobre Android, APK ou celular dela/dele → mexa **só** em `android/`.
- Se o pedido for para as duas, altere os dois arquivos e diga isso na resposta.
- `gerar-site.sh` sobrescreve a versão iOS com a Android. Só rode se a pessoa
  pedir expressamente para igualar as duas; ele exige `--forcar` por isso.
- Na dúvida sobre qual versão, pergunte antes de editar.

## Estrutura

- `docs/` — site publicado pelo GitHub Pages (PWA: `manifest.webmanifest`,
  `sw.js`, ícones). Sai em https://httpslouies.github.io/Test2/
- `android/` — projeto Android (WebView em tela cheia). Veja `android/README.md`
  para compilar o APK; `android/gerar-asset.sh` monta o HTML embutido.
- `ContasDoMes.apk` — último APK gerado.

## Ao mexer no app

O HTML é um arquivo só, sem dependências externas além da fonte do Google.
Depois de alterar, vale abrir a página num navegador e conferir que o console
não tem erro e que os totais continuam batendo.
