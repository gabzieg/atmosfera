# Retorno do teste no celular — 03/12/2026

Fonte: relato direto de Rafael neste chat sobre `TERRA-Validacao-d209473.apk`, pacote separado `com.terra.wallpaper.validacao`. É observação do usuário; não é inspeção visual pelo agente nem screenshot anexada. Continuação do PR #124/feedback 6.10, sem fila paralela.

## Aceites e limites recebidos

| Item | Retorno | Disposição |
|---|---|---|
| Rótulos da Loja | “está ok” | Conferidos no aparelho pelo usuário. Não comprova compra/restauração real. |
| Teste de cinco minutos | “fechou o tempo certinho” | Prazo conferido no aparelho pelo usuário. Demais transições continuam com testes e roteiro próprios. |
| Comparador | “ficou muito bom”; pediu crescente/minguante | Demonstração anterior conferida; nova lua crescente fina implementada para novo aceite. |
| Troca involuntária para Esfinge | Cabana escolhida inicialmente, Esfinge apareceu como Atual e wallpaper mudou sem pedido | Defeito relatado, sem reprodução. **Adiado explicitamente pelo usuário para a próxima rodada.** Não investigado/corrigido aqui; preservar seleção/direitos/downloads e histórico para diagnóstico futuro. |
| Seletor de ambiente | Salto vertical entre as duas cabanas | Correção de ancoragem e teste de UI nesta rodada. |
| Cabana poly | Janelas muito deslocadas | Mapa por arte incluído no APK; aceite visual da adaptação ainda necessário. |
| Chuva | Usuário acompanhará o clima real nos próximos dias | Sem aceite nem reprodução de divergência nesta rodada. Roteiro simplificado abaixo. |
| Farol | Deve existir tanto no Free quanto no Premium | Gate Premium retirado somente do feixe; roda à noite nos dois planos. |
| Vagalumes/água/camadas | Usuário não conseguiu conferir; acompanhará várias artes | Pendentes, sem inferir aprovação. Acesso à simulação facilitado em Ajustes do debug. |
| Neve em todo o catálogo | Necessidade reiterada | Inventário por arte e proteção contra máscara errada nesta rodada; acumulação individual ainda pendente. |

## Seletor Lago / Selva

Introduzido em **13/10/2026**, commit `e9a221f` (“Integra ajustes funcionais da avaliacao v2 de Rafael”), antes do PR #124. `cabana` é ambiente Lago; `cabana2`, Selva. O seletor navega entre composições da mesma família, sem conceder compra conjunta.

A altura do conteúdo anterior muda entre ambientes (ações, download e mensagens). `AncoraRolagem` guarda a posição do seletor na janela, aguarda o layout do novo ambiente e compensa o scroll. Preserva temporariamente altura mínima do conteúdo da família para a página menor não limitar o scroll e puxar o seletor; pode haver espaço livre no final da página menor. Não grava seleção permanente nem aplica wallpaper. Regressão de UI verifica ida e volta entre conteúdo maior/menor, mantendo a altura do controle em até dois pixels.

## Cabana Selva / poly2

É a única arte poly das duas cabanas no catálogo. O pack público foi baixado apenas para inspeção, com SHA256 conferido contra o índice embarcado: `d66cfc58483870eb1b2023c56ddb1b73e6884f44bda28ee19afe5b64a30969bb`. Nenhum upload, substituição de pack ou edição de imagem original.

O pack contém `fundo.webp` e `frente.webp`, sem marcação própria; herdava as luzes pixel em posições incompatíveis. A geração local já continha `encaixe-revisao.json` declarando composição diferente e mapa compartilhado a revisar. O PSD antigo de Cabana Poly tem outra composição; não se pode redimensionar suas janelas como se fossem equivalentes.

Adaptação desta rodada: quatro regiões pequenas nas aberturas inequívocas da imagem real (duas no sótão e duas na janela lateral), todas do tipo janela/parcial. As antigas luzes junto ao chão e no telhado não são transportadas. `atmosfera/ajustes_luzes/cabana2__poly2.json` substitui somente as luzes e exige o hash daquele pack no índice. Água, chuva, fumaça e zonas originais são preservadas; não é uma demarcação completa de toda a cena.

`AjustesLuzesArte` aplica a correção embarcada mesmo quando a arte já está instalada, sem baixar novamente. Se o catálogo mudar o pack, a correção antiga não é aplicada cegamente. **Rafael não precisa redesenhar agora:** primeiro conferir a adaptação no novo APK. Ajuste fino ou nova marcação só se o aceite visual mostrar que os vidros ainda não coincidem. Figura diagnóstica local em `output/terra-feedback-2026-12-03/poly2-luzes-propostas.png`; não é render do motor.

## Lua, Farol e acesso ao painel

Comparador: fase0,12 usa o sprite `lua_1`, crescente fino; o gratuito mantém a lua cheia. Inspecionada a folha original dos sete sprites para garantir que a mudança não fosse apenas numérica. Texto identifica a lua crescente e mantém condições simuladas.

Farol: feixe/halo independem de Premium; iluminação, ciclo9s, origem por variante e oclusão permanecem. Essa alteração não libera os outros efeitos Premium nem concede arte paga.

Vagalumes continuam como efeito Premium, conforme escopo comercial existente. O APK de validação passa a mostrar em **Ajustes → Validação — somente teste** o controle **Simular Premium nos efeitos** e o botão **Abrir painel de validação**. Sem compra. O grupo existe somente em debug; as leituras de simulação continuam protegidas por `BuildConfig.DEBUG`.

## Clima: instrução simplificada

Para observar o clima real, não precisa mexer nos controles meteorológicos do painel. Deixar **Forçar este clima no wallpaper** desligado; conceder localização aproximada quando solicitada para usar a região; ativar o wallpaper de Validação e voltar à tela inicial desbloqueada. O app atualiza conforme intervalo/cache e só durante uso elegível. Sem permissão, usa São Paulo e informa local padrão. A resposta é previsão, não sensor de chuva local.

Para um ensaio artificial, abrir o painel, escolher condição/hora e só então ligar **Forçar este clima no wallpaper**. Desligar ao terminar para não confundir simulação com a previsão. O acompanhamento de alguns dias combinado por Rafael permanece válido, sem tarefa automática de coleta ou envio de localização/logs.

## Neve por cenário e arte

Flocos caindo já usam o motor genérico, independentemente da existência de um overlay de neve. A neve em interiores agora respeita as regiões de vidro/claraboia usadas pela chuva. Isso é capacidade do motor; não representa conferência visual individual de todos os cenários.

A camada completa dos sprites de precipitação é recortada pela união das faixas de vidro, incluindo pontas de flocos grandes/rotacionados; a geometria é recalculada só quando muda a transformação.

O overlay de acúmulo e os pingentes existentes foram desenhados para **Cabana/pixel**. Antes a flag da cena permitia aplicá-los também às outras artes da Cabana, com risco de neve sobre objetos errados. `artesComAcumulo` passa a exigir a arte específica. Não se copia essa máscara para Selva ou para o resto do catálogo.

Inventário reproduzível: `python scripts/inventariar_neve.py`; saída em `evidencias/ajustes-terra-2026-12-03/neve-catalogo.json`, com uma linha por par publicável segundo os filtros atuais. Cada arte sem overlay continua explicitamente pendente.

Para concluir versões de neve: mapear superfícies expostas (topos de telhados, caminhos, pedras e vegetação), excluir água/vidros/interior, definir intensidade leve/forte e alinhamento por variante, validar recorte em celular/tablet e aceitar antes de publicar assets. Reusar a máscara só entre artes com composição comprovadamente equivalente. Prioridade inicial sugerida: cabanas, Jardim, Bruxa, lavandas e cenários frios; depois demais pares do inventário, sem declarar concluída a cobertura total. Sem alteração de direitos Premium sobre acúmulo nesta rodada.

## Verificação desta rodada

Testes adicionados: ancoragem visual de UI por coordenadas do seletor; correção de luz só para pack certo e preservação dos outros mapas; overlay de neve restrito à arte compatível; fase atualizada no teste do comparador. Gate aprovado: **137 testes / 27 suítes, zero falhas/erros/ignorados, lint sem erros (36 avisos) e assembleDebug aprovado**. A revisão independente identificou um P2 no recorte dos flocos; foi corrigido e a releitura terminou sem novos P1/P2. Recibo em `evidencias/ajustes-terra-2026-12-03/verificacao.json`. Ainda não há inspeção Android direta ou screenshot recebida para as novas alterações. Novo APK de validação mantém pacote e assinatura da versão anterior para atualização por cima, preservando seus dados de teste.
