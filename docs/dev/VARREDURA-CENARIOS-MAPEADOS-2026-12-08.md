# Varredura dos cenários mapeados — 08/12/2026

Rafael atualizou a Guia 2 com Esfinge e Jardim e pediu que a lógica dos problemas fosse conferida em todos os demais cenários já mapeados. A atualização também traz Lavanda, incluída nesta rodada. Foram lidos texto e imagens da guia indicada, sem editar o documento.

## Alcance e causa comum

A auditoria cobre **35 cenários / 172 artes**, todas as variantes atuais das cenas com evidência histórica de marcação manual. Os 172 fundos de fonte corresponderam aos pacotes canônicos conferidos por SHA; não houve fonte incompatível. Em **157 artes**, o mapa individual da fonte estava ausente no ZIP da arte; o motor acabava usando regiões da cena base. Em **130 artes** a silhueta de fonte e a publicada diferiam em mais de 1% dos pixels. Essas contagens identificam divergência de dados, não 130 defeitos visuais aceitos.

Os recortes próprios foram recuperados para todas as 172 artes e vinculados ao SHA/dimensões do pacote. **164** têm mapa individual, mapa base aplicável ou correspondência de imagem comprovada; **8** ainda usam o caminho anterior para regiões específicas. Recorte do céu, astros e nuvens compartilham a oclusão; luzes, fumaça, impactos, profundidade e vidros têm dados separados e foram conferidos em conjunto.

A varredura comparou os contatos estáticos de todas as artes. Isso não substitui a observação de efeitos em movimento no Android. Mapas existentes recuperados também podem precisar de refinamento após essa observação.

## Correções desta rodada

- **Jardim:** recortes próprios nas seis artes, incluindo Pixel2, retirando o corte geral que atravessava árvores e montanhas. Reflexos derivados da água marcada; áreas de vagalumes ampliadas; abelhas diurnas; frequência de impactos reduzida em Needlefelting. A silhueta original individual foi preservada: preencher árvores por cor introduzia um retângulo de céu e foi descartado.
- **Esfinge:** recortes por arte, borda de oclusão ajustada em um pixel, estrelas ocupam uma faixa mais baixa e respeitam a silhueta. Luar neutro mais claro com transição contínua, sem salto ao anoitecer. Sem sobrepintura artificial dos vidros durante o dia; luz noturna anteriormente aprovada preservada, com correção da lâmpada direita de Van Gogh. Insetos de dia e vagalumes à noite seguem a simulação Premium dos efeitos de vida.
- **Lavanda:** mapas individuais de fumaça, impactos e iluminação; recuperação restrita dos ciprestes ligados ao primeiro plano, sem trazer manchas de céu. A fumaça de Van Gogh aprovada no feedback foi preservada. Abelhas com sol/nublado, vagalumes à noite e partículas roxas ao vento. As quatro artes recebem luz discreta em duas frestas existentes por arte. Exibição do estilo corrigida para “Van Gogh”.
- **Demais cenários mapeados:** prioridade dos mapas individuais e recortes das fontes; profundidade/zonas acompanham a arte. **14 máscaras individuais de vidro** recuperadas em Apê Fino, Biblioteca e Café Interno, com prioridade sobre a máscara geral para chuva/neve de interiores. Máscaras e buffers são liberados ao trocar de cena ou encerrar o motor.
- **Velho Oeste:** retirada de faixa de céu pintado retida no primeiro plano, por região conectada ao céu e cor compatível; vegetação protegida.
- **Cabana Selva/Ukiyoe:** imagem de fonte idêntica, pixel a pixel, à Cabana Lago/Ukiyoe. Reutiliza o ajuste já existente dessa imagem, com vínculo ao SHA do pacote alvo; não se aplicou transformação estimada entre composições diferentes.
- **Memória:** reconstrução de primeiro plano em blocos de 32 linhas e leitura de vidro diurno por região, evitando duas cópias inteiras adicionais dos pixels de cada arte.

As 12 correções anteriores de Cabana/Lago e Casa da Bruxa permanecem. Fontes originais, ZIPs públicos, manifesto e bucket não foram modificados.

## Limites técnicos identificados

As oito variantes abaixo tiveram a silhueta recuperada, mas não possuem mapa regional próprio confiável no material disponível:

`cabana2/poly2`, `cabana2/ukiyogpt`, `postapoc/cozy`, `postapoc/iso`, `postapoc/papercutout`, `postapoc/vangogh`, `tanque/needlefelting`, `tanque/pixelart`.

Não recebem zonas/profundidade inventadas. Mantêm a carga anterior dessas regiões; a correção exclusiva de luzes da Cabana Selva/poly2 permanece. Tentativas de registro automático por pontos visuais não tiveram correspondências suficientes e foram rejeitadas, conforme evidência. A adaptação local dessas regiões continua no acompanhamento 6.10 de TASKS.md; **não depende de Rafael refazer marcações**. “Mapa conferido” aqui descreve origem/compatibilidade técnica, não aceite visual.

Os outros **34 cenários sem marcação manual comprovada** não foram promovidos a mapeados por esta varredura. Para eles permanece a decisão de mapear uma arte e usar pontos correspondentes nas variantes.

Neve: o inventário atual distingue **1 overlay desenhado + 12 máscaras de superfícies**, total de 13 artes com acúmulo configurado e **345 sem acúmulo próprio**. A máscara adicional desta rodada vem da imagem idêntica Cabana Selva/Ukiyoe. Queda genérica de flocos não equivale a versão artística de inverno; nenhuma aprovação visual de neve foi inferida.

O inventário local de produtos foi regenerado após o nome “Van Gogh” passar a vir diretamente do app. Apenas `origem_textos` mudou em 29 linhas; IDs, preços, estados, títulos e descrições ficaram idênticos. Não houve acesso ao Console.

## Verificação e reprodução

Gate final aprovado: **155 testes / 30 suítes, zero falhas/erros**, lint sem erros (53 avisos e 2 hints no resumo do Gradle), assembleDebug. Conferidos por tamanho e SHA os **698 arquivos corretivos** dentro do APK final.

Gate final e integridade do APK de verificação estão no [recibo](evidencias/varredura-mapeados-2026-12-08/verificacao.json). Revisão independente exigida pelo projeto, com achados de transição do luar e descarte de máscaras corrigidos. Baseline do lint preservado.

- `scripts/auditar_cenarios_mapeados.py --fontes <cenas> --cache <ZIPs> --saida <pasta>` compara fontes, pacotes e mapas. Usa o inventário histórico de marcação para selecionar as cenas.
- `scripts/preparar_ajustes_mapeados.py --fontes <cenas> --cache <ZIPs> --auditoria <auditoria.json> --saida <ajustes_artes> --evidencia <pasta>` gera os ajustes; `--cenas` permite regenerar apenas o subconjunto mantendo o inventário completo de resultados.
- [Auditoria](evidencias/varredura-mapeados-2026-12-08/auditoria.json), [resultado por arte](evidencias/varredura-mapeados-2026-12-08/ajustes.json), [registros rejeitados](evidencias/varredura-mapeados-2026-12-08/registros-pendentes.json) e [neve](evidencias/varredura-mapeados-2026-12-08/neve.json).

**Reteste visual no fim da fila**, conforme decisão expressa de Rafael: primeiro terminar a passagem atual pelos demais cenários no APK já instalado. O APK debug produzido pelo gate é somente verificação de build; esta rodada não substitui o Laboratório, instala aplicativo ou gera distribuição Play. A troca involuntária de wallpaper para Esfinge continua adiada.

## Cenários conferidos

| ID do cenário | Artes |
| --- | ---: |
| aldeiajapao | 4 |
| apefino | 5 |
| babilonia | 4 |
| baobas | 5 |
| beco | 7 |
| biblioteca | 5 |
| bruxa | 6 |
| cabana | 6 |
| cabana2 | 4 |
| cachoeira | 5 |
| cafeinterno | 4 |
| camboja | 4 |
| castelo | 6 |
| caverna | 4 |
| duomo | 4 |
| elfico | 7 |
| esfinge | 6 |
| estrada | 4 |
| farol | 4 |
| fiordes | 2 |
| heroi | 1 |
| jardim | 6 |
| lavanda | 4 |
| muralha | 8 |
| oasis | 7 |
| pantano | 4 |
| postapoc | 6 |
| praia | 4 |
| praiaeuropa | 4 |
| savana | 7 |
| tanque | 3 |
| templo | 8 |
| trincheira | 4 |
| vale | 6 |
| velhooeste | 4 |
