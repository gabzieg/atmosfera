# Retomada dos ajustes TERRA — 01/12/2026

## Escopo e base

Pedido direto de Rafael: implementar os dez ajustes, verificar e registrar sem commit, push, merge, publicação, upload de binário, Console, compra real ou contato com terceiros. Esse pedido autoriza a execução local nesta worktree; os checkpoints históricos de distribuição continuam separados. Teste relatado em andamento há quatro dias em 01/12, exclusivamente com adultos no Brasil. Relato não substitui conferência da versão distribuída no aparelho/Console.

- `origin/main` atualizado por fetch: `7ecc09c`. Worktree nova: `output/terra-ajustes-2026-12-01`, branch `fix/terra-ajustes-2026-12-01`.
- App na base continua **1.0.5/código 8**. Nenhuma alteração de versão, candidato assinado ou distribuição nesta entrega. O APK gerado pelo gate é debug, não o AAB auditado anteriormente.
- Preservados: raiz antiga com mudanças extensas, checkouts de publicação/Home, dois documentos modificados no checkout A4 e o checkout de `C:/Desenvolvimento`. Nenhuma mudança preexistente foi transportada, revertida ou adicionada ao diff desta entrega; nenhum arquivo de capturas/tablet foi editado. Arquivos originais das artes e credenciais intactos.
- Fluxo local: implementação nesta worktree e revisão independente por outro agente, conforme AGENTS. Sem issue/PR/comunicação externa por limite explícito do pedido. TASKS recebe somente referência a esta entrega e ao feedback já previsto em 6.10.

## Autorização de Git — 02/12/2026

Após a entrega local, Rafael autorizou diretamente neste chat commit, envio da branch e abertura de PR (“git, commit, pr e coisarada, pode tacar ficha”). Essa autorização substitui o limite original de Git somente para esta entrega. AAB, Console, publicação/distribuição e compras continuam fora do escopo. O PR será aberto em draft, com a falta de aceite visual Android explicitada; as 21 fontes continuam idênticas às verificadas no recibo.

## Estado dos dez itens

| # | Comportamento resultante | Estado / aceite restante |
|---|---|---|
| 1 | Cenários com compras reais no topo da Loja e de Meus cenários; variantes adquiridas primeiro no detalhe. Partição estável, pesquisa e famílias preservadas; listas observam compra/restauração/revisão de direitos. | Implementado e regra automatizada; falta conferir compra/restauração no aparelho, sem compra real nesta atividade. |
| 2 | “Disponível para compra” na vitrine/detalhe, “À venda” na miniatura compacta; “Adquirida” e “Amostra grátis” separados. Cenário com alguma compra mostra “Artes adquiridas”. | Implementado; falta aceite visual de largura/acessibilidade. Não se chama cenário de pacote comercial. |
| 3 | Qualquer arte pode ser preparada e testada por cinco minutos, sem conceder posse nem Premium. Cancelamento, prazo persistido, reinício e retorno à seleção permanente tratados. | Implementado, política e persistência automatizadas; seletor do Android, morte real do processo, download/rede e retorno visual pendentes de aparelho. |
| 4 | Três exemplos fechados de coleções com quatro artes reais, curadoria, preço proposto, política de posse parcial e alterações de catálogo/Billing/restauração. | Proposta pronta em `PROPOSTA-PACOTES-2026-12-01.md`; aprovar critérios/preço/produtos antes de ativar. Nenhum produto ativado. |
| 5 | Profundidade 128–255 corrigida; distribuição de nuvens/névoa/vento usa dimensões da cena; um transform compartilhado mantém cover/rolagem alinhados. Comparador preserva cena inteira. | Correções comuns implementadas; auditoria estática de nove artes/quatro proporções. Recorte tablet e revisão individual de todo o catálogo continuam parciais. |
| 6 | Sem dado válido o motor não inicia chuva; cache incompatível com permissão ou com três horas é suspenso; resíduos de chuva são limpos. Home segue a mesma validade. Overrides continuam somente debug. | Causas demonstráveis corrigidas e testes de política/transição; relato específico de Rafael sem reprodução em aparelho. Coleta mínima abaixo. |
| 7 | Comparador fixo na Cabana, cena inteira, condição explicitamente simulada: 22h, lua parcial e vento 32 km/h. Grátis mantém lua cheia/vento zero; Premium habilita a diferença sem gravar direitos. | Implementado e estado automatizado; falta confirmar legibilidade, posição da lua e movimento nas duas metades em execução. |
| 8 | Vagalumes em regiões de vegetação de Jardim e Bruxa, apenas pixel/ukiyoe e pixel/clay respectivamente, além da Cabana. Máximo de 7 novos por cena, movimento contido; sem chuva, frio, vento forte ou neblina densa. | Implementado com inspeção estática da composição; densidade/escala/desempenho e variantes em movimento ainda sem aceite. Não aplicado indiscriminadamente. |
| 9 | Lampejos de água com fluxo coerente, branco mais claro, reflexos pontuais e intensidade pela noite; riscos ficam recortados na faixa de água de cada linha. | Implementado sobre `marca.mar`; referência inspecionada visualmente, Android pendente. Não foram inventadas regiões de água onde não há marcação. |
| 10 | Feixe emitido depois do tint noturno, oclusão pela frente, halo e cunha na mesma fase/ciclo existente (9 s). Origem usa marcações da lanterna da variante, quando disponíveis. | Implementado; origem pixel inspecionada e marcações de quatro variantes examinadas. Rotação/oclusão em execução e consumo ainda pendentes. Continua condicionado aos efeitos Premium como antes. |

## 1. Compras no topo

`PrioridadeArtes.ordenar` faz partição estável por produtos realmente presentes em `artesCompradas`. Premium, amostra gratuita, download e destrave debug não contam como compra para prioridade. Loja considera toda a família, sem desagrupar ambientes. Detalhe ordena somente as variantes daquele cenário. Home passou a observar compras/revisão de direitos e incluir cenários remotos com miniatura; tocar usa o download/aplicação validado, com progresso/cancelamento na Home.

Arquivos: `engine/PrioridadeArtes.kt`, `ui/StoreTab.kt`, `ui/SceneDetailScreen.kt`, `ui/HomeTab.kt` (todos sob `android-app/app/src/main/java/com/terra/wallpaper/`). Compra/restauração reais não foram executadas. A regressão automatizada verifica nova posse, restauração/substituição de conjunto, remoção e busca sem perder ordem interna.

## 2. Disponibilidade para compra

Rótulos da Loja e do detalhe corrigidos, inclusive descrição acessível do cadeado. A miniatura usa a forma curta “À venda” e distingue a posse real de amostras e destrave de teste. Busca adicional em `ui/` não encontrou outra indicação textual “Bloqueada” aplicada a arte; usos internos do identificador e bloqueio de tela/estilo Premium não foram renomeados.

Arquivos: `ui/StoreTab.kt`, `ui/SceneDetailScreen.kt`. Aceite visual: largura com fonte ampliada, descrição do cadeado e estados após restauração.

## 3. Experimento temporário de arte

Decisão técnica reversível: **cinco minutos**, contados desde “Iniciar teste”, inclusive a prévia do Android. Download e confirmação são etapas distintas: baixar não inicia prazo e não aplica. Conteúdo já instalado não baixa de novo. Mensagem informa natureza temporária e separação de Premium/compra.

`ExperimentoArte` grava par, início civil, relógio monotônico e contador de boot em preferências próprias, fora do backup/transferência. Não escreve `Cena`, `ArteFundo`, `ComprasArte` ou `Plano`. O serviço resolve a seleção temporária só ao carregar/desenhar o wallpaper. UI continua tratando a arte como à venda.

- Expiração/cancelamento: serviço reavalia durante visibilidade; recarrega a seleção permanente legítima, com amostra da Cabana como fallback já existente. “Encerrar teste agora” na Home encerra. A atualização ocorre no próximo ciclo/carga, sem alarme ou consulta de clima extra.
- Android: cancelar o seletor encerra pelo resultado da Activity. Falha em abrir tanto o seletor direto quanto o genérico encerra e informa erro. O aceite do comportamento de retorno de fabricantes continua necessário.
- Processo encerrado: relê o prazo original; não renova. Reinício do aparelho muda `BOOT_COUNT` e encerra. Relógio atrasado antes do início ou adiantado além do prazo encerra; relógio monotônico impede estender a sessão por ajuste civil dentro do intervalo. Sem contador de boot, recusa iniciar com mensagem.
- Repetição: nova confirmação substitui a sessão, com novo prazo. Não há limite comercial de repetições nesta escolha reversível. Aplicar uma arte de modo permanente encerra o teste.
- Falha de carga: encerra teste e tenta a seleção permanente. Motor não pronto pode tentar novamente com intervalo de cinco segundos e carga serializada. Rede indisponível, cancelamento e hash/arquivo ausente usam os erros e instalação atômica existentes do Acervo; nunca alteram a seleção permanente.
- O app não consegue restaurar um wallpaper externo de outro aplicativo. Ao ativar TERRA pela primeira vez, o fim do teste mantém TERRA na seleção permanente válida/amostra; isso não promete recuperar imagem anterior de terceiros.

**Custo/cache:** índice embarcado tem 358 pares; primeiro download por par (arte + comum da cena) entre **0,25 e 2,11 MiB**, mediana **1,02 MiB**. Tamanho exibido antes de baixar; comuns/hashes existentes reutilizados. Download fica em `filesDir/acervo`, não no cache descartável: repetir não gera outro download. “Remover downloads” em Ajustes preserva compras; operação é recusada durante teste/download ou com arte remota permanente ativa. Não há limpeza automática que apague conteúdo comprado. Experimentar muitas artes acumula disco e tráfego; sem custo monetário do provedor estimado nem nova infraestrutura. Não se fez download HD remoto neste ensaio sem aparelho.

Arquivos: `engine/ExperimentoArte.kt`, `service/AtmosferaWallpaperService.kt`, `ui/MainViewModel.kt`, `ui/SceneDetailScreen.kt`, `ui/HomeTab.kt`, `res/xml/{backup_rules,data_extraction_rules}.xml`. Testes: política de prazo/boot e `ExperimentoArtePersistenciaTest` em ambiente Android simulado.

## 4. Coleções comerciais

Proposta completa e exemplos validados em [PROPOSTA-PACOTES-2026-12-01.md](PROPOSTA-PACOTES-2026-12-01.md). Para posse parcial, primeira versão proposta oferece somente as faltantes individualmente, sem cobrar de novo pelo conjunto. R$ 5,99 é hipótese para decisão, nunca constante aplicada ou preço consultado atual. Sem extensão ociosa de componentes ou Billing.

## 5. Enquadramento e camadas

Causas comuns demonstradas no código:

1. Mapa de profundidade guardava cinza num `ByteArray` e depois interpretava qualquer valor negativo como ausência. Metade da escala (128–255) virava “sem mapa”; respingos assumiam escala 1. Agora usa inteiro e sentinela -1 só para transparência. A auditoria quantifica centenas de milhares de pixels afetados por cena, sem alterar o arquivo original.
2. Nuvens, névoa, folhas e rajadas ainda nasciam/retornavam usando largura 688/700/720 e altura fixa da Cabana. Agora usam as dimensões da cena. Isso corrige cobertura assimétrica em composições 841 e 1086 de largura.
3. Cargas de prévia usavam threads independentes, podendo concluir uma seleção antiga após uma nova. Agora são serializadas, descartam pedidos obsoletos antes de carregar e liberam o motor ao sair da composição. `pronto` tem publicação entre threads; limpeza de clima usa o mesmo lock de carga/desenho.

`GeometriaCena.cover` centraliza a matemática já existente: escala uniforme, recorte central e rolagem só dentro da folga horizontal, com clamps. Fundo, frente, lua, silhueta, água e feixe continuam usando o mesmo transform. Nenhuma deformação por esticar imagem nem mudança indiscriminada de foco. No comparador, usa-se encaixe integral com margens e clip para preservar céu e lua.

**Amostra estática:** Cabana/pixel; Bruxa/pixel+clay; Esfinge/pixel+vangogh; Jardim/pixel+ukiyoe; Lavanda/pixel+aqua. Nove pares com fundo/frente/configuração de dimensões idênticas. Janelas verificadas: 1080×2400, 1080×1920, 1200×1600, 1600×1200. Teste matemático inclui extremos de rolagem e valores fora da faixa, sem bordas vazias.

**Limite comprovado:** no cover central de tablet paisagem, Cabana tem **0% de céu visível**; Jardim tem **1,63%/3,46%** (pixel/ukiyoe). Não se resolve isso só movendo lua: a arte foi recortada. Precisa escolher foco/encaixe para o wallpaper ou composição própria após comparar em aparelho; não foi alterada a apresentação global sem essa inspeção. Todo o acervo remoto, máscaras por variante, céu, lua, partículas, água e ordem final ainda exigem aceite visual individual. Farol/pixel foi inspecionado estaticamente fora do AAB; isso não prova correspondência do download atualmente servido.

Arquivos: `engine/{EffectEngine,GeometriaCena}.kt`, `ui/components/EngineLivePreview.kt`; evidência: [auditoria-estatica.json](evidencias/ajustes-terra-2026-12-01/auditoria-estatica.json), reproduzível por `python scripts/verificar_ajustes_terra.py`.

## 6. Chuva sem chuva observada

**Falhas do app demonstráveis:** `SceneState` começava em chuva antes de qualquer dado. Serviço mantinha cache/override anterior sem limpar se não houvesse dado substituto. Cache obtido sob outra permissão podia continuar tratado como atual; passou a registrar a permissão na busca e invalidá-la quando muda. Resíduos de gotas, impactos, neve e raio agora são retirados na transição seca. Dados com idade negativa ou >=3 h são suspensos no serviço e na Home, mantendo o registro original para inspeção; nenhum apagamento de histórico/localização por esta mudança.

**Decisão reversível:** três horas é teto de uso visual da previsão, não prazo de retenção. Sem previsão elegível, desenha-se cenário base, sem inferir precipitação, vento ou névoa; a UI informa indisponibilidade. Preservados intervalos 15/30/60min, somente home ativa/desbloqueada, cancelamento por visibilidade, jitter, freio 429/403, cache HTTP e coordenadas com duas casas. Não houve consulta adicional, SDK, Geocoder ou telemetria.

**Limite do provedor:** símbolo MET e `precipitation_amount` referem-se ao período previsto, normalmente próxima hora; não medem chuva observada no instante no quintal. Mantida regra existente da lâmina em `codigoEfetivo`, sem falsificar resposta ou remover chuva legítima por relato não reproduzido. `passoAtual`, conversão WMO, fallback São Paulo, origem local, cache HTTP e debug foram lidos. Não se consultou a localização de Rafael nem o provedor com seus dados.

**Coleta curta, se a divergência persistir:** registrar versão/código instalado, hora local, cenário/arte, texto de condição, data/horário da última atualização, se aparece “local padrão”, permissão aproximada atual, momento em que voltou à home e chuva observada. Em debug, registrar apenas `fonte` (símbolo), WMO e lâmina do estado, idade do cache e override ligado/desligado. Não enviar coordenadas, URL de consulta, contas, identificadores de aparelho ou logcat completo. Comparar primeiro se motor/UI estão divergentes; se ambos correspondem ao símbolo MET atual, é divergência da previsão, não prova de bug de partículas. Não é necessária compra nem mudar frequência/precisão de localização.

Arquivos: `engine/{SceneConfig,EffectEngine}.kt`, `weather/{ClimaExibicao,WeatherCache}.kt`, `service/AtmosferaWallpaperService.kt`, `ui/{MainViewModel,HomeTab}.kt`.

## 7. Comparador Free × Premium

Causas: prévia inicializava `SceneState` sem vento e usava hora real; lua parcial não era fixada. Card largo recortava a Cabana alta e podia eliminar o céu. Agora `DemonstracaoPremium` define 22h/8°C/céu seco/vento32 e fase0,25 no lado Premium; no gratuito mantém vento0/fase0,5. Cena integral, mesma Cabana/pixel gratuita nos dois lados. Mudanças de estilo de efeito continuam em prévia; nenhuma arte é concedida por Premium. Condições simuladas identificadas ao lado do comparador, sem consulta ou gravação de clima real.

Não se promete mostrar os oito efeitos simultaneamente: neve e raios não ocorrem nessa noite seca. Partículas das duas instâncias ainda não compartilham seed. Aceite restante: arrastar divisor, lua parcial legível no lado Premium, rajadas/fumaça, estilos de efeito e leitura em tela pequena/tablet.

Arquivos: `engine/DemonstracaoPremium.kt`, `engine/EffectEngine.kt`, `ui/PremiumScreen.kt`, `ui/components/EngineLivePreview.kt`.

## 8. Detalhes ambientais

`AreaVagalumes` restringe regiões proporcionais à composição; novas listas de artes evitam habilitar todas as variantes. Jardim: faixa de vegetação esquerda, 7 partículas; Bruxa: vegetação inferior esquerda, 7 partículas. Cabana permanece em região proporcional equivalente. Estilo e sprite existentes reutilizados, sem novas texturas. Limites: noite com escuro>=0,35, temperatura>=10°C, vento<=22km/h, névoa<=0,5 e ausência de precipitação; Premium preservado.

Inspeção estática: Jardim/ukiyoe, Bruxa/clay e Cabana/pixel. Pixel das duas cenas e os demais estilos ainda precisam de conferência em execução; densidade máxima não é medição de consumo. Arquivos: `engine/Cenario.kt`, `engine/EffectEngine.kt`.

## 9. Água

[Referência tinyrj](https://tinyrj.com/#-57028,1373,1.6101,h0) inspecionada no navegador em duas capturas sucessivas nesta atividade: faixas claras mudam de posição, com espuma/reflexos sobre o corpo d’água. Adaptação própria, sem copiar assets: brilho existente ganha cor quase branca, pontos cintilantes determinísticos ao longo da vida e direção coerente (Praia à esquerda; demais regiões mapeadas à direita). Intensidade reduzida à noite.

Uma falha demonstrável de margem foi corrigida: posição de brilho podia avançar além de `x0/x1` durante sua vida, e a faixa desenhada não era recortada. Agora ambas as extremidades são limitadas e a altura é uma linha da marcação, sem engrossar sobre outra margem. Cachoeiras continuam com riscos descendo nas faixas próprias; chuva não define automaticamente região de água. Sem mapas não se expande efeito. Arquivo: `engine/EffectEngine.kt`. Aceite restante: cenas remotas com `mar`, direção/iluminação, margens, casas e barcos em movimento; não houve execução Android da referência adaptada.

## 10. Farol

O feixe já existia, mas era desenhado antes do tint e da frente; a luz podia ser apagada pelo escurecimento. Passou para camada emissiva após o tint. Buffer reutilizado em 1/3 da tela recortado com `DST_OUT` pela frente mantém penhasco/casa na frente da luz. Cunha lateral e halo frontal usam o mesmo ângulo de 9s, transparência pelo escuro/perfil e alcance existente 1,5×largura. Origem vem da caixa conjunta das luzes completas superiores da arte; se não há marcação, usa a configuração existente.

Conferidos: imagem estática pixel688×1536 e marcações locais pixel/aqua/ukiyoe/vangogh; aquarela tem lanterna cerca de 20 px acima da pixel e já não herda cegamente o centro pixel. Arquivo: `engine/EffectEngine.kt`. Falta rodar um ciclo completo por variante/dia/noite para confirmar origem, máscara, alcance, transparência, ausência de vazamento e custo do buffer.

## Verificações e evidências

### Testes, lint e build debug

Gate exigido: `cd android-app; ./gradlew.bat testDebugUnitTest lintDebug assembleDebug --console=plain`, JDK 17 e SDK 36 locais. Primeira tentativa atravessou gravação de um helper e falhou por referência ainda não compilada; nova execução consolidada passou com 130 testes / 24 suítes, zero falhas/erros/ignorados. A execução seguinte encontrou uma asserção de texto antiga no teste da Home; a asserção foi atualizada à nova mensagem e o teste ampliado para verificar a suspensão por permissão sem apagar o cache. Execução final concluída: **134 testes / 25 suítes, zero falhas/erros/ignorados; lint sem erros (34 avisos), assembleDebug aprovado**. Recibo `evidencias/ajustes-terra-2026-12-01/verificacao.json`. Não alterar baseline para ocultar avisos. Build debug não comprova release, compra, dispositivo ou distribuição.

### Auditoria estática de artes e propostas

`scripts/verificar_ajustes_terra.py` passou: nove pares com dimensões iguais, quatro janelas por par, contagem de níveis afetados de profundidade e três coleções de quatro pares reais/pagos/sem duplicata. JSON versionável sem coordenadas, usuários, IDs de aparelho ou credenciais. Testes matemáticos não são screenshots do motor.

### Revisão independente

Outro agente revisou o diff somente por leitura; dois achados P2 (recuperação de carga e validade UI/motor) corrigidos. Releitura final consolidada sem novos achados P1/P2, registrada no recibo. Não é aprovação comercial, merge ou aceite em aparelho.

### Inspeção visual e aparelho

`adb devices` não listou nenhum device. Nenhum AVD iniciado, instalação, compra ou upload. Inspeção visual efetivamente realizada: duas capturas da referência web e imagens estáticas Jardim/ukiyoe, Bruxa/clay, Cabana/pixel e Farol/pixel. Não há aceite visual das novas telas/efeitos Android. Lista de aceite: compra/restauração sem cobrança; rótulos/fonte ampliada; testar/cancelar/expirar/reiniciar/trocar arte; falha de rede e retorno; recortes/rolagem nas quatro proporções; clima seco/chuva/cache/permissão/debug; comparador; vagalumes; água/margens; Farol por 9 s. Desempenho, bateria e estabilidade sem medição nova.

## Retorno à âncora

Realizado: código para itens1–3/6–10, causas comuns do5 e proposta do4, sem distribuição. Arquivos/evidências: este relatório, proposta, auditoria estática, testes e recibo do gate; somente fontes/XML/docs/script no diff. Pendências: aceite visual Android, reteste da queixa de chuva e enquadramento individual/tablet; critérios/preços/produtos de coleções dependem de aprovação. **Única próxima ação:** executar o roteiro visual em um aparelho/AVD autorizado com este APK debug e registrar o resultado por item antes de preparar candidato para distribuição.
