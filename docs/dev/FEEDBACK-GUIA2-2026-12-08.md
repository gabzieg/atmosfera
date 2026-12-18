# Feedback da Guia 2 — Cabana e Casa da Bruxa

Fonte: texto e capturas da **Guia 2** do Google Docs enviado por Rafael, lidos em 08/12/2026. Pedido direto para implementar as correções. **O reteste visual destas alterações fica depois da passagem pelos demais cenários**, conforme decisão expressa do usuário. A fila operacional continua somente em TASKS.md.

## Tratamento

| Apontamento | Alteração implementada | Conferência restante |
|---|---|---|
| Camadas da Bruxa copiadas da Pixel; astros e nuvens atravessando elementos | Seis silhuetas próprias, recuperadas das fontes locais e revistas na composição. Foreground usa RGB da própria arte; mantém árvores e colinas | Reteste por arte em seco/nublado/chuva/noite |
| Bordas e quebras nas variantes da Cabana | Máscara por arte; remoção conservadora de resíduos de céu junto à borda; reconstrução da frente com a mesma imagem do fundo | Recortes finos em movimento, principalmente Aqua/Needlefelting/Ukiyo-e |
| Mapas/luzes/fumaça desalinhados | Prioridade do mapa da arte sobre o mapa geral baixado; ajustes vinculados ao SHA e dimensões do pack. Mapa manual Doodle e mapas individuais da Bruxa passam a ser usados. Demais mapas da Cabana adaptados e limitados ao telhado, excluindo fachada | Alinhamento e naturalidade por arte |
| Marcações de janelas visíveis | Overlay diurno antigo substituído por escurecimento localizado do vidro da arte atual; luzes específicas e sem emissor projetado no céu | Limites de vidro e halos à noite |
| Bruxa pouco iluminada | Acrescentadas fontes em janelas e lampiões identificados; lampiões completos continuam até amanhecer, janelas preservam seus horários | Intensidade/comportamento no aparelho |
| Vagalumes ausentes/em linha ou L | Reflexão do movimento nas bordas em vez de clamp que prende as partículas; distribuição varia por arte; halo discreto reforça visibilidade | Ausência ainda deve ser conferida com condições registradas: noite, Premium simulado, ≥10°C, sem chuva/vento forte/névoa densa |
| Abelhas diurnas | Quatro abelhas na Cabana, voo/asa animados, dia seco e ameno, sem vento forte; seguem o gate Premium dos efeitos de vida | Aceite visual ao fim da fila |
| Brilhos aleatórios na água | Faixas de água permanente extraídas da marcação, excluindo poças laranja e margem; filtro da cor da própria água e recuo de borda. Ativam os reflexos com fases independentes já existentes | Margens/reflexos em movimento |
| Doodle parece recortada | Confirmado: original **1023×1537**, pack **688×1538**. Original completo recuperado; mapas deslocados/escalados com a restauração; tamanho lógico e trajetória dos astros acompanham a largura | Ver cena inteira e recorte de celular no reteste |
| Acúmulo de neve ausente nas demais artes | Onze máscaras específicas das superfícies sólidas já mapeadas, com textura da arte, exclusão de água/vidro/céu; Pixel mantém seu overlay próprio. Gate Premium preservado | É acúmulo inicial sobre marcações existentes, não uma versão de inverno completa de cada cenário |

Doze pares tratados: seis artes de Cabana/Lago e seis de Casa da Bruxa. As fontes e as marcações originais foram apenas lidas; saídas ficam em `assets/atmosfera/ajustes_artes`. O bucket, manifesto canônico, pacotes remotos e direitos não foram alterados.

O teste automatizado passou com 147 testes/29 suítes, zero falhas/erros. Gate `testDebugUnitTest lintDebug assembleDebug` aprovado, lint sem erros (46 avisos e 2 hints), sem alterar baseline. Revisão independente sem P1/P2. O compilador produz o APK debug como verificação; esta rodada não instala nem substitui o APK Laboratório que Rafael está usando. [Recibo](evidencias/guia2-2026-12-08/verificacao.json).

## Mapeamento que falta

O [inventário completo](evidencias/guia2-2026-12-08/MAPEAMENTO.md) confere apenas os **69 cenários/358 artes atuais**. Encontrou **35 cenas com evidência de marcação manual** e **34 sem marcação manual comprovada**, a partir da origem de `zonas.js` e dos arquivos arquivados. Não presume que todas as variantes de uma cena marcada estejam alinhadas ou aprovadas.

As 34: cafeparis, cidadeproibida, cofre, coliseu, cyberpunk, cyberseco, enseada, estufa, forte, halloween, himalaia, mesquita, mureta, natalchale, natalsala, navio, nortada, notredame, orbita, pizzaria, porto, quarto, recife, rio, ruinas, sitio, telhados, terrao, torii, trem, versalhes, vigia, vilaviking e vulcao.

Cabana/Doodle e variantes da Bruxa já tinham mapas próprios na fonte: não é necessário pedir a Rafael que refaça uma marcação existente para corrigir sua prioridade no aplicativo. Mapas adaptados, inclusive de composição diferente, continuam exigindo o reteste por arte.

Neve: o [inventário atualizado](evidencias/guia2-2026-12-08/neve.json) distingue um overlay desenhado existente, onze máscaras de superfícies marcadas e **346 pares ainda sem acúmulo próprio**. Isso não certifica onze novas versões artísticas de inverno nem encerra o pedido de neve no catálogo inteiro.

## Procedimento de mapeamento definido

Decisão direta de Rafael em 08/12, após discutir o reaproveitamento de mapas entre variantes:

- **Cenários ainda derivados/sem mapeamento:** fazer a marcação completa de uma arte e identificar os mesmos pontos de referência nas demais. Usar aproximadamente 6–8 pontos distribuídos pelas diferentes regiões da composição para adaptar os mapas; o recorte do céu acompanha a silhueta específica de cada arte.
- **Cenários já mapeados:** corrigir e adaptar com os mapas, fontes e imagens existentes. Não pedir que Rafael refaça o trabalho nem tornar novos pontos de referência uma dependência para corrigir esse material. Comparar variantes e fazer ajustes locais quando a transformação geral não bastar.
- **Interpretação do feedback:** “camadas desalinhadas” basta como alerta para conferir também astros/nuvens, luzes, fumaça e impactos. A silhueta de oclusão e os pontos de efeitos são dados distintos; revisar o conjunto sem concluir automaticamente que todos estão errados.
- **Ordem de testes:** continuar a passagem pelos demais cenários; retestar as correções já feitas somente ao fim da fila. Esta decisão não altera o APK instalado nem representa aceite visual antecipado.

## Reprodução e limites

- `scripts/inventariar_mapeamento.py --fontes <cenas> --contato <contato/fundos> --saida <pasta>` gera o inventário sem editar as fontes.
- `scripts/preparar_ajustes_guia2.py --fontes <cenas> --cache <ZIPs canônicos> --saida <assets/atmosfera/ajustes_artes> --evidencia <pasta>` confere SHA e identidade visual da fonte antes de gerar derivados; origem Doodle completa também é comparada ao recorte do pack.
- Os assets do ajuste são vinculados ao SHA completo e às dimensões do pack. Um pack diferente segue seu próprio caminho de carga, sem receber o mapa deste candidato.
- Sem novo AAB, Console, instalação, upload de artes ou merge. Troca involuntária para Esfinge segue fora desta rodada, conforme adiamento anterior.
- Aceite visual e desempenho permanecem **no fim da fila**, não substituídos por testes, contato estático ou revisão de código.

## Ampliação após atualização da guia

A atualização com Esfinge, Jardim e Lavanda motivou a [varredura das 35 cenas já mapeadas / 172 artes](VARREDURA-CENARIOS-MAPEADOS-2026-12-08.md). Esse registro amplia a cobertura desta primeira rodada; números e gate acima permanecem como evidência histórica do commit anterior. A fila operacional continua em TASKS.md, com reteste visual ao fim da passagem atual.
