# APK de laboratório para BlueStacks — 07/12/2026

Pedido direto de Rafael: atualizar o painel de simulação com todos os ajustes desta rodada. Escolha expressa: incluir o catálogo inteiro no APK para testar offline.

## Entrega

- Pacote separado `com.terra.wallpaper.laboratorio`, nome **TERRA Laboratório**. Abre diretamente o painel, sem passar pela Loja.
- Catálogo atual: 69 cenários, 358 artes, 427 ZIPs (352.847.934 bytes), conferidos por tamanho, SHA-256 e integridade ZIP. Os arquivos instalados somam 352.734.210 bytes, além do aplicativo. Reservar 2 GB livres para instalação e preparação.
- Na primeira abertura, instala a semente do APK no acervo privado, mostrando progresso. Reutiliza o instalador atômico com conferência de hash; interrupção não marca pacote parcial como pronto. Aberturas seguintes pulam pacotes completos e recuperam arquivos removidos. Não depende de baixar as artes no BlueStacks.
- Lista de artes acompanha o cenário, incluindo Poly2. Seleção de prévia própria; navegar no painel não grava a seleção permanente do wallpaper nem compras.
- Controles de hora real/manual, nove condições de clima, temperatura, vento, intensidade de neve, névoa e fase da Lua real/manual. Simulação Premium e liberação de artes ligadas inicialmente, reversíveis; nenhum produto comprado.
- Prévia com cena inteira ou recorte e disposição lateral em paisagem. App completo acessível pelo painel.
- Inclui as correções anteriores da branch/PR #124: seletor, luzes Cabana2/Poly2, lua crescente no comparador, Farol Free, partículas e recorte da precipitação.

## Receita reproduzível

Na raiz do checkout:

```powershell
python scripts/preparar_apk_laboratorio.py --saida CAMINHO_ABSOLUTO --revisao REVISAO --offline
```

Depois, em `android-app`, usar o init e a propriedade exibidos pelo script ao executar `gradlew assembleDebug`. A receita altera apenas o build local: nome, pacote, launcher e assets de semente. Os ZIPs ficam no cache local fora do Git. A configuração de release não é alterada.

## Conferência no BlueStacks

Instalar o APK e abrir **TERRA Laboratório**. Aguardar “Preparando artes: … / 427”. Desconectar a internet e alternar cenários/artes, horário e condições. Para Farol, usar noite; para vagalumes, noite amena, sem chuva/vento forte, nas cenas compatíveis, com simulação Premium ligada. Para testar Free, desligar a simulação; o facho do Farol continua disponível. “Forçar este clima no wallpaper” só é necessário para conferir o wallpaper aplicado na tela inicial.

O APK inclui ABI x86_64 e mínimo Android 8; compatível em configuração com o BlueStacks Pie64 existente. Instalação e conferência visual ficam com Rafael, conforme solicitado. Não afirmar aceite visual pelo resultado dos testes automatizados.

## Limites preservados

Neve pode ser simulada em todos os cenários, mas a camada de neve acumulada só existe hoje em Cabana/Pixel. O inventário anterior de cobertura continua válido; esta entrega não cria as demais camadas. A troca involuntária para Esfinge segue adiada pelo pedido anterior. Sem AAB, Play Console, publicação ou merge nesta entrega.

## Evidências locais

- Gate `testDebugUnitTest lintDebug assembleDebug` aprovado: 142 testes, 28 suítes, zero falhas/erros; lint sem erros, 46 avisos e 2 hints, sem alteração do baseline.
- Revisão independente do diff consolidado, sem P1/P2 restantes; `git diff --check` e compilação Python aprovados.
- Build específico do laboratório aprovado; `apksigner verify --verbose --print-certs` aprovado. AAPT confirmou pacote separado, entrada direta do laboratório, Android mínimo 26 e ABI ARM/ARM64/x86/x86_64.
- Verificação do APK final: os 427 ZIPs conferem com todos os tamanhos/hashes do manifesto canônico; integridade ZIP válida; todas as 358 artes têm fundo/frente/zonas exigidos por `Acervo.temArte`. Override de luz Cabana2/Poly2 presente.
- `TERRA-Laboratorio-Offline-R1.apk`: 462.741.019 bytes, SHA-256 `7ab24ce6b58ec1b9603e73b9bbe893f932faea092420cb30e657df2b6a895783`. Binário e recibos locais em `output/terra-apk-laboratorio-2026-12-07`, fora do Git.
- Sem instalação, captura nova ou execução no BlueStacks nesta rodada. Aceite visual/offline em execução permanece pendente com Rafael.
