# Enseada Pixel — mapa recebido em 17/12/2026

Rafael informou que concluiu o mapeamento da Enseada e o salvou em Downloads/pixel21.psd. Arquivo localizado com 460.723 bytes, 1086×1448 e uma camada achatada; é um mapa sem a imagem RGB de fundo. PSD original permanece intacto, com cópia local de recepção fora do Git. SHA-256: `76fc5707bfdccb2933258203ef08f342787d5fa72106031cf3d5867e8ec81d18`.

## Importação

Legenda confirmada em tools/marcacao.py da fonte histórica: roxo céu, ciano impacto em sólido, azul impacto na água, amarelo luz parcial até meia-noite, cinzas distância (escuro longe). Céu, zonas e profundidade foram extraídos sem transformação geométrica. A correspondência foi conferida visualmente com o fundo do pacote canônico: montanhas, árvore/ilha, barco, deque e lanterna. Por não haver RGB original no PSD, não se declara comparação de pixels RGB fonte/pack.

As marcações coloridas do primeiro plano cobrem a informação de cinza. Nelas, a profundidade usa o valor próximo 255; os cinzas existentes permanecem intactos e o céu fica sem profundidade. Não se inventou um gradiente de distância atrás dessas tintas.

O ajuste individual contém silhueta, zonas, profundidade e distância climática; dois vidros separados da lanterna, com horário até 00:00 conforme amarelo; reflexos somente nas faixas de água marcadas, com recuo de dois pixels. Sem pintura artificial para apagar o vidro durante o dia. Não há marca de fumaça nesse PSD.

O SHA completo do pack canônico e o SHA do PSD vinculam o ajuste original à **Enseada/Pixel**. A primeira entrega importou somente Pixel. Rafael pediu em seguida a adaptação às outras três artes; a implementação dessa continuação está registrada abaixo. Base manual e adaptação local não equivalem a aceite visual de todas as artes.

![Contato estático do recorte, não é captura Android nem aceite de efeitos](evidencias/enseada-2026-12-17/contato-estatico.jpg)

## Inventário atualizado

O catálogo atual tem 69 cenários/358 artes. Com Sala de Natal e Enseada recebidas, há **37 cenários com base manual comprovada e 32 ainda sem marcação manual comprovada**. Arquivos automáticos existentes não equivalem a marcação manual. [Inventário completo](evidencias/enseada-2026-12-17/MAPEAMENTO.md).

- Café de Paris (`cafeparis`)
- Cidade proibida (`cidadeproibida`)
- Câmara do ouro (`cofre`)
- Coliseu (`coliseu`)
- Cyberpunk — Canal (`cyberpunk`)
- Cyberpunk — Rua (`cyberseco`)
- Estufa (`estufa`)
- Forte (`forte`)
- Halloween (`halloween`)
- Templo no Himalaia (`himalaia`)
- Mesquita (`mesquita`)
- Muro do campo (`mureta`)
- Chalé de Natal (`natalchale`)
- Navio viking (`navio`)
- Cabana da aurora (`nortada`)
- Notre-Dame (`notredame`)
- Estação orbital (`orbita`)
- Mesa no beco italiano (`pizzaria`)
- Porto medieval (`porto`)
- Quarto acolhedor (`quarto`)
- Recife (`recife`)
- Rio (`rio`)
- Ruínas do tesouro (`ruinas`)
- Sitio (`sitio`)
- Telhados (`telhados`)
- Campinho de várzea (`terrao`)
- Torii (`torii`)
- Vagão de trem (`trem`)
- Versalhes (`versalhes`)
- Torre de vigia (`vigia`)
- Vila Viking (`vilaviking`)
- Ilha vulcânica (`vulcao`)

As oito adaptações regionais já registradas e o remapeamento do céu de Cabana/Ukiyo-e permanecem em TASKS.md; não foram promovidos a concluídos. O inventário registra origem e cobertura, sem certificar alinhamento ou aceite visual por variante.

## Validação e limites

A extração é reproduzível com `scripts/preparar_enseada_psd.py --psd <pixel21.psd> --cache <ZIPs> --saida <ajustes_artes/enseada__pixel> --evidencia <pasta>`. Lê um snapshot do PSD, verifica dimensão, estrutura, legenda, dois vidros e integridade SHA do pack; fontes originais, manifesto e bucket não são alterados.

Testes conferem oclusão de céu/árvore/barco, profundidade, água versus sólido, margens dos reflexos, horário da luz e vínculo de origem. O gate/revisão ficam no recibo. Contato estático não substitui a conferência dos efeitos em movimento no Android. Sem novo APK de laboratório gerado nesta rodada; o instalado continua R6. Sem AAB, Console, publicação de acervo ou merge. Fila operacional única: TASKS.md, item 6.10.

Gate aprovado: **184 testes / 35 suítes, zero falhas/erros**, lint sem erros e assembleDebug. Conferidos os **719 assets corretivos** dentro do APK de verificação; cinco arquivos da Enseada reproduzidos byte a byte. Revisão independente sem P1/P2. [Recibo](evidencias/enseada-2026-12-17/verificacao.json).

## Continuação — adaptação às três variantes

Pedido direto de Rafael: fazer a demarcação nas demais artes com base em Pixel e trazer pendências ao final. `scripts/adaptar_enseada_variantes.py` transfere zonas e profundidade com 47 pontos correspondentes medidos por arte, distribuídos entre montanhas, ilha/árvore, barco/remos, postes, deque e rochas. A triangulação verifica cobertura e rejeita dobras; evita tratar as mudanças locais como uma única escala/deslocamento.

Os recortes antigos dos packs removiam as montanhas junto do céu e usavam praticamente a mesma silhueta. Aquarela, Ukiyo-e e Van Gogh agora têm contornos do céu próprios, medidos sobre os fundos canônicos e refinados apenas numa faixa de 12 pixels. O ajuste compõe sempre o RGB da própria arte. Vidros da lanterna foram medidos separadamente em cada variante e mantêm a regra parcial até meia-noite, sem apagar a imagem diurna. Não foi criada fonte de fumaça.

Zonas mantêm a semântica e a cobertura escolhidas no PSD: regiões de água em primeiro plano, superfície do deque e remos. Não se estendeu a marcação automaticamente para todo o lago. As faixas de reflexo são reconstruídas na água transferida, com margem de três pixels. Cinzas de distância acompanham as correspondências; nas bordas novas de montanha usa-se a distância transferida vizinha. O fino traço branco de contorno do PSD recebe o cinza da montanha adjacente nas adaptações, evitando uma linha de profundidade próxima no horizonte. O mapa Pixel original permanece intacto.

Cada adaptação registra o SHA/dimensões do próprio pack e os hashes do PSD/pack/mapas de referência. A referência não se apresenta como um novo PSD manual: o inventário distingue base recebida de adaptação local. São **177 artes/37 cenários com ajustes locais**, com **32 cenários ainda sem base manual comprovada**; a lista acima permanece válida. Os oito mapas regionais e o céu de Cabana/Ukiyo-e permanecem pendentes.

![Conferência estática: recortes, regiões/vidros e profundidade; não é captura Android](evidencias/enseada-variantes-2026-12-17/contato-variantes.jpg)

[Correspondências e origem](evidencias/enseada-variantes-2026-12-17/adaptacao.json). [Inventário atualizado](evidencias/enseada-variantes-2026-12-17/MAPEAMENTO.md). Testes verificam preservação das montanhas, distância do horizonte, zonas/água, cada pixel das faixas de reflexo e vínculo ao pack. Gate final desta continuação: **186 testes/35 suítes, zero falhas/erros; lint sem erros e assembleDebug**. Conferidos **734 assets** no APK de verificação e reprodução byte a byte dos 15 arquivos. Revisão independente sem P1/P2. [Recibo, incluindo correção do ponto de prova do primeiro ensaio](evidencias/enseada-variantes-2026-12-17/verificacao.json). O contato é estático; efeitos em movimento e aceite Android continuam no fim da fila. Sem novo APK de laboratório, instalação, AAB, publicação de acervo ou merge; o BlueStacks continua no R6.
