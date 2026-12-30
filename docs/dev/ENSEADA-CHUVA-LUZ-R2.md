# Enseada — revisão 2 da iluminação

## Causa e correção

Rafael identificou na captura que as placas claras na água e no deck ainda acompanhavam as zonas de pingos. A primeira correção havia alterado os sprites dos impactos, mas não eliminara essa causa. A alegação anterior de ausência de marcas não atendia a esse defeito e fica superada por esta revisão.

O motor derivava uma máscara de oclusão ambiente (aoMask) do zonas.png. Na Enseada, isso clareava as áreas demarcadas em relação ao restante da cena, tornando seus polígonos visíveis. A revisão 2 desativa essa derivação somente na Enseada e usa um fator ambiente uniforme, com transição temporal suave. A iluminação local da lanterna continua separada. As zonas originais permanecem gerando impactos e limitando as ondas.

## Evidências

- Gate real do app aprovado: 189 testes em 36 suítes, zero falhas/erros, lint sem erros e assembleDebug aprovado. O primeiro intento foi interrompido por AccessDeniedException em arquivo gerado no OneDrive. A execução aprovada usou saída de build no diretório de visualizações fora da pasta sincronizada.
- Novo EnseadaIluminacaoTest desenha uma zona vermelha e verifica que a iluminação da Enseada permanece uniforme, mantendo os pontos de impacto. Outro teste confirma que a oclusão das demais cenas continua disponível.
- Comparação Android nativa SDK 28 passou para Pixel, Aquarela, Ukiyo-e e Van Gogh, com chuva forte às 22h. Antes corresponde à primeira correção instalada, depois corresponde à revisão 2. Apenas o aleatório é fixado em Random(126) nas cópias locais de comparação.
- Imagens diurnas antes/depois idênticas pixel a pixel nos quatro estilos.
- Comparativo nativo preservado na saída local ignorada local/private/enseada-visual/capturas-v2/comparacao-zonas-r2.jpg; as capturas reais abaixo acompanham esta entrega.

## APK de laboratório

Arquivo TERRA-Laboratorio-Enseada-R2.apk. Pacote com.terra.wallpaper.laboratorio, versão 1.0.5-laboratorio-offline-enseada-r2-a870fe6-local, código 8.
SHA-256 7d884b77d30822ba5aca877d29209f75a8171eaf19883d3fc7b0224b294a8553.
Assinatura de debug igual à do laboratório anterior, conferida por apksigner.

## Preservação

Entrega na branch fix/enseada-chuva-luz; commit autorizado diretamente por Rafael nesta conversa. Fundos, mapas, PSD, catálogo e alvo congelado da PR #126 preservados. Nenhum novo AAB, envio ao Console, publicação ou merge.

## Instalação e conferência visual no BlueStacks

A revisão 2 foi instalada sobre o laboratório anterior, preservando os dados. O Android confirmou versionCode 8 e versionName 1.0.5-laboratorio-offline-enseada-r2-a870fe6-local; lastUpdateTime registrado pelo dispositivo: 2026-12-29 00:07:54. A versão também foi conferida no cabeçalho da prévia aberta.

Conferência realizada na prévia do laboratório, à noite e com Chuva forte, nos quatro fundos. Estilo dos efeitos mantido em Pixel Art. Em Pixel, Aquarela, Ukiyo-e e Van Gogh, as placas claras com o contorno das zonas deixaram de aparecer na água e no deck. Chuva e pequenos impactos continuam visíveis entre os quadros. A luz permanece suave junto à lanterna, piso e pilar, sem polígonos claros ou vazamentos evidentes nas áreas inspecionadas. O laboratório ficou aberto em Van Gogh.

Capturas reais da revisão 2:

- evidencias/enseada-chuva-luz-r2/01-pixel-chuva-noite.jpg
- evidencias/enseada-chuva-luz-r2/02-aquarela-chuva-noite.jpg
- evidencias/enseada-chuva-luz-r2/03-ukiyoe-chuva-noite.jpg
- evidencias/enseada-chuva-luz-r2/04-vangogh-chuva-noite.jpg

A captura 00-pixel-antes-zonas.jpg preserva o defeito da revisão anterior. As capturas incluem a moldura e a área de anúncios do emulador; essas áreas não pertencem ao TERRA.

Conferência final: git diff --check aprovado. O registro corresponde ao código e às capturas desta entrega. A integração e qualquer preparação posterior de candidato exigem revisão explícita do alvo congelado; esta instalação comprova somente o laboratório.
