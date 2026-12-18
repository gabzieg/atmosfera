# Atmosfera — checklist operacional

## Preparação do próximo candidato — 18/12/2026

Após a integração do #124 em `a870fe6`, Rafael informou que Gabriel perguntou se o trabalho poderia continuar por aqui e pediu diretamente a execução nesta sessão. A autorização cobre preparação técnica; não comprova revisão independente, assinatura ou liberação de envio.

- **5.2/5.3:** fonte versionada em 1.0.6/código9 (`54a7096d99df466d30238f9de8670e2931804455`); runner/auditor preparados para o mesmo SHA fixo e comparação com maior código8. Revalidar esse máximo no Console antes de gerar. Novo PR permanece dependente de revisão por quem não implementou e CI obrigatória. Não confundir fonte preparada com AAB gerado.
- **Limites de execução:** configuração privada de release não localizada; o processo Windows não conseguiu criar symlinks. O preflight permanece obrigatório. Fixture Java também encontrou comparação textual de caminho com escape Properties; nenhuma configuração legítima foi usada.
- **Próxima ação:** revisão independente/integração desta preparação e ensaio no ambiente que já contém a assinatura e atende ao preflight, com novo recibo do mesmo SHA/APK. Validações e aceites de 6.5/6.6 continuam abertos nos seus escopos. Nenhuma tarefa manual imediata atribuída ao Rafael. [Receita atualizada e dependências](PREPARO-CANDIDATO-POS-124.md).

## Estado conciliado — 18/12/2026

Rafael autorizou seguir com revisão, integração e preparação autônomas, sem aguardar testes físicos durante seu horário de trabalho. [Evidências, candidatos e limites](VALIDACAO-LOCAL-2026-12-18.md). Este checkpoint supera somente os estados antigos explicitamente citados; o histórico abaixo permanece preservado.

- **PR #124:** código 23dfea2 revisado; CI build/secret-scan aprovada. Conciliação documental e capturas entram no mesmo PR; integrar somente com CI obrigatória aprovada no commit final. Não confundir integração com liberação de produção.
- **Laboratório:** R7 offline instalado e conferido no BlueStacks, incluindo Enseada final nas quatro artes. Amostra visual de Home/Loja/comparador e Sala de Natal Pixel Free/Premium/00h registrada. As notas anteriores de R6 eram corretas à época e estão superadas quanto ao laboratório instalado. Não há aceite global de 358 artes.
- **Play código 8:** Premium e Biblioteca Clay comprados com instrumento de teste explícito/sem cobrança; entrega visual da Clay e recuperação de ambos após dados/cache zerados comprovadas. Outras variantes mantidas bloqueadas. Falha inicial de confirmação permanece registrada, sem causa isolada ou prova positiva de acknowledgment no servidor. Repetir no próximo candidato; não fechar 6.5/6.6 globalmente.
- **Cinco minutos:** Rafael informou que já testou em versões anteriores e retirou o reteste desta rodada; não inferir ensaio novo do R7.
- **Console (leitura anterior de 17/12):** produção com acesso concedido, ainda sem lançamento; Alpha 1.0.5/código8 ativo, com Brasil/Chile/Portugal. Disponibilidade do8 já demonstrada; não reabrir 5.4–5.6 nem 7.3 como se faltassem. Reconciliar os países antes de nova distribuição. Registro não substitui revalidação antes de envio nem comprova contagem/duração individual dos testers.
- **Próximo candidato:** fonte ainda em1.0.5/código8 e runner preso ao alvo anterior. Proposta1.0.6/código9 requer atualização explícita/revisão e conferência do maior código; configuração privada de assinatura não localizada nas worktrees conferidas. [Receita e dependências concretas](PREPARO-CANDIDATO-POS-124.md). Não gerar substituto com chave debug nem declarar AAB final sem assinatura.

**Próxima ação autônoma:** concluir a conciliação e revisão do PR #124 e integrar quando o gate final permitir. Depois congelar sua referência para o preparo do próximo candidato. Testes físicos Android14+, desempenho e países/oferta seguem nas linhas próprias abaixo; nenhuma nova tarefa manual foi atribuída a Rafael nesta sessão.

## Retomada local — 01/12/2026

Rafael informou diretamente que o teste adulto/Brasil está em andamento há quatro dias e autorizou os dez ajustes de feedback. Base `origin/main` atualizada: `7ecc09c`, app ainda1.0.5/código8. Implementação isolada em `fix/terra-ajustes-2026-12-01`, sem commit/push/merge, Console, upload, compras reais ou mensagens. O relato não comprova qual candidato foi instalado nem encerra marcos históricos de distribuição.

**Atualização de 02/12:** Rafael autorizou diretamente commit/push/PR desta entrega. Publicação da branch e PR draft em preparação, preservando o aceite visual pendente. Sem autorização de AAB/Console/distribuição por esta atualização.

**Retorno do celular em 03/12:** rótulos e prazo conferidos por Rafael; salto do seletor, mapa poly, lua e Farol tratados nesta rodada. [Registro completo e cobertura de neve](RETORNO-CELULAR-TERRA-2026-12-03.md). Troca involuntária para Esfinge adiada por pedido explícito; chuva segue em observação. Sem aceite global inferido.

**Laboratório em 07/12:** Rafael pediu APK atualizado para BlueStacks e escolheu o catálogo completo offline. [Receita, controles e roteiro](LABORATORIO-BLUESTACKS-2026-12-07.md). A prévia tem seleção independente do wallpaper; instalação e aceite visual pelo dono continuam pendentes no acompanhamento 6.10.

**Guia 2 em 08/12:** Rafael autorizou corrigir o feedback de Cabana e Casa da Bruxa e determinou **retestar essas correções apenas ao fim da passagem pelos demais cenários**. Correções e verificações automáticas seguem nesta branch; prioridade de uso é continuar o catálogo no APK já instalado. [Tratamento do feedback](FEEDBACK-GUIA2-2026-12-08.md) e [inventário das 34 cenas sem marcação manual comprovada](evidencias/guia2-2026-12-08/MAPEAMENTO.md). Origem manual da cena base não comprova alinhamento/aceite de todas as artes.

**Procedimento de mapeamento — decisão direta de Rafael em 08/12:** para os cenários ainda derivados/sem marcação, mapear uma arte completamente e marcar pontos correspondentes nas demais variantes. Para cenários já mapeados, aproveitar e adaptar o material existente; remarcação ou novos pontos de Rafael não são requisito para corrigir esses cenários. “Camadas desalinhadas” dispara revisão do conjunto: recorte, astros/nuvens, iluminação, fumaça e impactos, sem presumir que todos tenham o mesmo defeito. Detalhes no [registro da Guia 2](FEEDBACK-GUIA2-2026-12-08.md#procedimento-de-mapeamento-definido). Reteste das correções permanece no fim da fila.

Acompanhamento do feedback **6.10**, sem fila paralela: [resultado dos dez itens, arquivos, verificações e aceites restantes](AJUSTES-TERRA-2026-12-01.md); [proposta concreta de coleções](PROPOSTA-PACOTES-2026-12-01.md), retomada do estudo9.10 somente por este pedido, sem ativação comercial. Correções locais implementadas não significam aceite visual em aparelho ou nova distribuição.

**Varredura ampliada em 08/12:** atualização da Guia 2 (Esfinge, Jardim e Lavanda) e pedido direto de conferir todos os cenários já mapeados. Auditados **35 cenários/172 artes**; recortes próprios recuperados, mapas regionais aplicáveis em 164, e 14 máscaras individuais de vidro. Oito variantes ainda exigem adaptação local de regiões, sem remarcação de Rafael: cabana2/poly2, cabana2/ukiyogpt, postapoc/cozy, postapoc/iso, postapoc/papercutout, postapoc/vangogh, tanque/needlefelting e tanque/pixelart. Mantidas no acompanhamento **6.10**, junto do reteste visual no fim da fila. [Resultado, cobertura, evidências e limites](VARREDURA-CENARIOS-MAPEADOS-2026-12-08.md). Não equivale a aceite visual das 172 artes nem encerra neve no catálogo inteiro.

**Calibração em 09/12:** Rafael revisitou Cabana/Bruxa no R2 e autorizou propagar regras comuns com calibração por amostragem, supersedendo a ordem rígida anterior de reteste no fim da fila. Raios atrás do cenário, véu por profundidade e retoques locais tratados nesta rodada; [detalhes e limites](CALIBRACAO-GUIA2-2026-12-09.md). **Pendente 6.10: remapear especificamente o céu de Cabana/Ukiyo-e**, a pedido expresso. A amostra não aprova todas as artes. O Laboratório R2 foi instalado na instância local BlueStacks/Pie64 em 09/12 e a versão Android foi conferida; futuras gerações do Laboratório devem também atualizar essa instância e confirmar versão, preservando dados, conforme autorização direta.

**Retorno de testers em 13/12:** Home passa a listar cada arte utilizável (adquiridas primeiro), com grade virtualizada e escolha do par exato; Ajustes dá acesso à prévia Android para escolher telas conforme suporte; corrigido sinal/faixa da rolagem e acrescentado fallback por gesto quando o launcher não informa movimento. Rafael não sabe identificar o aparelho antigo em que houve inversão. [Tratamento e limites](HOME-TELAS-ROLAGEM-2026-12-13.md). Aceite visual e compatibilidade de launcher/telas continuam em **6.10**; não se declara lock-only universal nem atualização Play.

**Perfis por tela em 13/12:** Rafael autorizou implementar o painel e a seleção independente. Home/Ajustes mostram perfil configurado, estado confirmado pelo Android e ações de troca/aplicação; bloqueio pode acompanhar inicial. Motor distingue flags de tela em Android 14+, mantendo seleção compartilhada em versões anteriores e validando direitos/instalação. [Comportamento e limites](PERFIS-TELAS-2026-12-13.md). Aceite visual e bloqueio/desbloqueio em Android 14+ continuam em **6.10**; Pie64 não comprova essa compatibilidade.

**Sala de Natal em 14/12:** marcação pixel20.psd recebida e vinculada à arte Pixel; abertura marrom da janela preserva guirlanda/galhos, efeitos de enfeites, velas/lareira 18–00, toras queimadas, café, relógio e pêndulo tratados. Regra de 15/12: lareira, relógio/pêndulo e brilhos exigem Premium; Free preserva objetos estáticos. Personalização Premium permite clima real/chuva/neve somente durante precipitação; Free segue a previsão. Posições específicas não são copiadas às outras artes. [Tratamento, origem e limites](NATALSALA-PIXEL-2026-12-14.md). Marcação recebida leva a 36 bases manuais/33 sem comprovação; R6 offline gerado/conferido e instalado em Pie64, versão Android confirmada; 181 testes/34 suítes, lint sem erros. Aceite visual dos novos efeitos e variantes permanece em **6.10**.

**Enseada em 17/12:** pixel21.psd recebido e importado para Pixel, com céu/cinzas/zonas/luzes da legenda histórica. Por pedido posterior direto de Rafael, Aquarela/Ukiyo-e/Van Gogh receberam adaptações locais dessa base: 47 correspondências por arte, recortes próprios de céu e dois vidros próprios da lanterna, regiões/profundidade transferidas e reflexos restritos à água marcada. São adaptações, sem alegar três novos PSDs manuais. Inventário: **37 bases manuais/32 sem comprovação**, 177 artes com ajustes locais; aceite Android das quatro artes segue em **6.10**, com retestes ao fim da fila conforme pedido desta rodada. [Tratamento, lista e evidências](ENSEADA-PIXEL-2026-12-17.md). Nenhum APK de laboratório novo foi gerado; BlueStacks permanece R6.

**Próxima ação desta retomada:** calibrar pelos cenários revisitados e propagar somente causas comuns; seguir a cobertura dos demais cenários e registrar aceites por arte. Testes automáticos não encerram esse reteste visual. Referências históricas abaixo permanecem com seus limites e evidências anteriores.

<a id="estado-vigente--08112026"></a>

**Checkpoint documental anterior (11/11, sem inferir estado atual do Console):** Integrar o alinhamento documental da ficha e dos recibos. Auditoria local5.1–5.3 aceita86/6810026542, #86 encerrada. Preparar autorização específica5.4 para subir o mesmoAAB8 ao rascunho do teste fechado, sem envio/revisão/publicação/disponibilização. Dono descartou6.3 como requisito em11/11 (repasseFriday20261111-205613-b3a878 e resposta direta nesta lead); retirar suas dependências sem exigir compras de todos. #87/#89/#94 mantêm apenas critérios próprios aplicáveis, sem reabrir acesso ou gerar novoAAB.

**Aplicação deste retrato:** recibos das decisões09/11 já constam nas issues #86/#90. Esta atualização documental só chega à main após integração autorizada do PR; a redação Pages tem aceite editorial específico no PR #110/6750038090; integração não encerra 3.7/#89 nem comprova publicação.

Conferência operacional em **11/11/2026 BRT**: base documental `0c18b4e` (PR #119 integrado), app congelado `e82a0c66e8a747b019fa67cac600b3738610eb8c`. A reorganização **1.7** já foi integrada. Esta é a única fila operacional; ROADMAP, plano e checklist detalhado são referências históricas/roteiros. Não há porcentagem de produto inferida da contagem de itens.

Fonte do candidato Android: **1.0.5/código8**, app `e82a0c66e8a747b019fa67cac600b3738610eb8c`; AABoriginal SHA256 `a7a922e364e26429582a9a5b31ccad4627707c1637149c6ca4d5de517be62e9f`,94789443bytes, geração/assinatura/auditoria local aceitas11/11 em86/6810026542. Documentos1.23/1.13/1.11 com vigência10/11; assets reais confirmados. Nenhum upload/distribuição do8 comprovado ou autorizado por este aceite.

Legenda: `[x] ✅` feito com evidência; `[x] ⚪` dispensado no escopo indicado; `[ ] 🔄` em andamento; `[ ] 🙋` ação/decisão do responsável; `[ ] ⛔` bloqueado; `[ ] ⏳` pendente/planejado. Agentes só executam quando a lead atribui a issue e o acesso/checkpoint está coberto. Rafael aparece apenas em atribuições históricas verificáveis; não recebe tarefa nova por esta lista. O acompanhamento permanece da lead; a exceção de reorganização delegada à dev na #84 terminou com o PR #102. Na entrega da #105, a lead preparou os estados e a dev apenas os versiona junto do upgrade revisado.

## Etapa 1 — Entregas e base

**Objetivo:** Preservar o que foi entregue e distinguir diagnóstico de candidato. · **Pronto quando:** Entregas integradas com prova e raiz conciliada sem perda.

- [x] ✅ **1.1** Integre as regressões Play — Agentes · Dependência: nenhuma · [#73](https://github.com/gabzieg/atmosfera/issues/73) · PR #74 integrado em 5f22212; controles de falha documentados.
- [x] ✅ **1.2** Entregue o diagnóstico de build e composição — Agentes · Dependência: nenhuma · [#75](https://github.com/gabzieg/atmosfera/issues/75) · PR #76 / 2140f81; diagnóstico 7, não AAB final.
- [x] ✅ **1.3** Conclua o dossiê R01–R10 — Agentes · Dependência: nenhuma · [#77](https://github.com/gabzieg/atmosfera/issues/77) · dossiê aceito; comentários preservam continuação, sem reabrir issue.
- [x] ✅ **1.4** Prepare a proposta documental local — Agentes · Dependência: nenhuma · [#78](https://github.com/gabzieg/atmosfera/issues/78) · deltas aceitos e fontes aprovadas; integração em 1.6.
- [x] ✅ **1.5** Prepare os pré-requisitos do candidato por leitura — Agentes · Dependência: nenhuma · [#81](https://github.com/gabzieg/atmosfera/issues/81) · aceite 6729449967 na #81; sem geração.
- [x] ✅ **1.6** Integre a composição editorial e regras — Agentes · Dependência: nenhuma · [#82](https://github.com/gabzieg/atmosfera/issues/82) · PR #83 merge 83c2a6f, revisão e checks aprovados; não encerra candidato.
- [x] ✅ **1.7** Reorganize este checklist e suas referências — Agentes · Dependência: nenhuma · [#84](https://github.com/gabzieg/atmosfera/issues/84) · [PR #102](https://github.com/gabzieg/atmosfera/pull/102) MERGED em `629d22c`, 08/11 às 23:41:49 BRT; #84 fechada. Recibo real conferido, sem condição de integração pendente.
- [ ] ⏳ **1.8** Concilie a raiz antiga e preserve as intenções locais — Agentes · Dependência: nenhuma · [#71](https://github.com/gabzieg/atmosfera/issues/71) · PR #72 encerrado por superação de acompanhamento na triagem #85; #71 continua aberta e a raiz não foi conciliada. Pronto com backup, comparação, destinos e aceite, sem reset.
- [x] ✅ **1.9** Implemente direitos separados, prévias/HD e privacidade técnica — Agentes · Dependência: nenhuma · código integrado antes de c1848a9; roteiros das etapas 1–4; aceite dinâmico em 6.5.

## Etapa 2 — Entradas privadas e conteúdo

**Objetivo:** Obter entradas legítimas sem expor segredos. · **Pronto quando:** Configuração, códigos e direitos vinculados ao conjunto.

- [x] ✅ **2.1** Confira códigos e certificados — Dono · concluído por conferência09/11 no outro computador: máximo enviado7/1.0.5, só interno, nada em revisão;8livre naquele momento. Certificados públicos identificados, coerência upload/Console indireta; [recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748242589). Não é geração autorizada.
- [x] ✅ **2.2** Confirme proteção e backup da chave — Dono · confirmação09/11: senha em gerenciador, segunda cópia protegida, anotação removida/lixeira esvaziada; [recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748353804). Sem inspeção de segredo pela lead.
- [x] ✅ **2.3** Disponibilize ambiente final — Dono · conferência09/11 Windows: Java17/SDK, Python3.11+ via py, bundletool1.18.3 executável/configuração privada existente; [recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748404384). python3 aponta ao alias Store; usar py. Não autoriza AAB.
- [x] ✅ **2.4** Confirme endpoint/composição — Dono · aprovado09/11: https://acervo.terrawallpaper.com.br/ para candidato, r2.dev só debug; manifesto do bucket não substitui índice final recortado. [Recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748608436); sem upload/exclusão remota.
- [x] ✅ **2.5** Forneça origem do conteúdo — Dono · atendido no alcance declarado07/10/c1b95ec, itens5/19: artes restantes próprias/GPT; licença genérica de terceiros encerrada por declaração, sem auditoria independente. [Recibo](https://github.com/gabzieg/atmosfera/issues/90#issuecomment-6748711328). Tipografia e vínculo por item continuam2.6/#90.
- [ ] ⏳ **2.6** Vincule origem e licenças ao acervo distribuído — Agentes · Dependência: declaração2.5 recebida; tipografia/vínculo por item por conferir · [#90](https://github.com/gabzieg/atmosfera/issues/90) · pronto com inventário por item, comprovação ou lacuna explícita; sem certificar autoria por imagem.
- [x] ✅ **2.7** Defina conjunto do teste — Dono · decidido09/11: estacionamento/natal/eiffel/ogro/timessquare não finalizadas, fora do candidato, em escopo separado abaixo. Sete exclusões anteriores e sprites pixel_retro/pixel_retro_2 preservados. [Recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748832903). Ausência física/recorte ainda execução#86, não comprovada por ocultação.
- [ ] 🙋 **2.8** Defina identificação comercial externa antes oferta — Dono · Friday144610/6774761983: fora do app neste testeadultosemcobrança; identidade/canal atuais. DadosConsole/site antesoferta; não bloqueiaAPK nem significa concluído.
- [ ] 🙋 **2.9** Responda somente aos quesitos concretos ainda não respondidos — Dono · ação · Dependência: 3.8, 3.9 · a apuração inicial identifica lacunas específicas e efeito; somente depois a lead encaminha pedidos ao dono. Não repetir suporte, R06, R02 ou escolha R03 resolvidos.
- [x] ⚪ **2.10** Dispense a cobrança genérica de destino de resíduo privado neste marco — Dono · decisão · Dependência: 9.1 · triagem [#85](https://github.com/gabzieg/atmosfera/issues/85#issuecomment-6738298435): sem evidência concreta do gatilho. Não prova inexistência ou eliminação de todo material; #48 fechado sem merge e documentos já arquivados não são reabertos. Só resíduo específico comprovado na #71 habilita quesito e escopo próprios.

## Etapa 3 — Decisões e documentos

**Objetivo:** Manter aceites e pendências no alcance correto. · **Pronto quando:** Metadados/publicação e correspondência demonstrados, sem conformidade inventada.

- [x] ✅ **3.1** Decida a justificativa de retenção do clima para o teste adulto — Dono · decisão · Dependência: nenhuma · R02: #78/6703628811; sem prazo máximo fixo, informação/exclusão preservadas.
- [x] ✅ **3.2** Conclua A4 somente para a lista fechada adulta/Brasil — Dono · decisão · Dependência: nenhuma · #78/6728437711 e revisão 6728454405; sem controle etário prévio exigido; gatilhos/13+ preservados.
- [x] ✅ **3.3** Registre a decisão de risco R03 — Dono · decisão · Dependência: nenhuma · #77/6729114471: assumir risco e registrar; mecanismo internacional NÃO demonstrado, não há nova escolha a cobrar.
- [x] ✅ **3.4** Aprove somente a redação 1.22/1.12/1.10 — Dono · decisão · Dependência: nenhuma · #77/6729200287, hashes preservados; A5/redação não é publicação/vigência/conformidade.
- [x] ✅ **3.5** Defina evento de vigência — Dono · decisão09/11: dia real da publicação das três páginas, data registrada em3.6, sem antecipar/retroagir. [Recibo](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6748507255). Não aprova redação Pages nem publicação.
- [x] ✅ **3.6** Publicação Pages realizada em10/11/2026 conforme reciboFriday20261110-112500-6f5bf8 e [apuração6769948368](https://github.com/gabzieg/atmosfera/issues/89#issuecomment-6769948368), versões1.23/1.13/1.11. Conferência pública com DNS explícito, não todos os resolvedores; atualização canônica da vigência ainda em revisão nesta entrega.
- [ ] 🔄 **3.7** Concilie app/site/Console — #89 · fonte/publicação/alias conferidos; assetslegais reaisAAB aceitos86/6810026542. URLsprivacidade/exclusão canônicas salvas e relidas86/6809722024, aceite89/6809734787. Correspondência documental demonstrada; ligação à distribuição efetiva ainda depende de5.4–5.6. Não repetir publicação ou confundir rascunho com distribuição.
- [x] ✅ **3.8** Consolide operações/bases e condições restantes dos serviços — Agentes · Dependência: nenhuma · [#91](https://github.com/gabzieg/atmosfera/issues/91) · [PR #108](https://github.com/gabzieg/atmosfera/pull/108#issuecomment-6745549298) MERGED em `22a89d5`, 09/11/2026 às13:37:09 BRT; apuração documental A01–A08 revisada, #91 fechada. Lacunas com destinos existentes; não é adoção integral das bases, mecanismo demonstrado ou execução auditada. Residual R03 preservado.
- [ ] ⏳ **3.9** Consolide roteiro de incidente e avaliação de risco/impacto — Agentes · Dependência: nenhuma · [#92](https://github.com/gabzieg/atmosfera/issues/92) · D12/D13: iniciar avaliação documental agora e identificar condições/responsáveis faltantes para 2.9; cenário sanitizado, sem RIPD universal ou incidente real; não certificar lacunas.
- [x] ✅ **3.10** Defina retirada da lista Console e controle privado mínimo — Dono · decisão · Dependência: nenhuma · R04 e #77/6702874195: fim do teste; controles 18+/aceite/data/referência separados, não prova de preenchimento.
- [x] ✅ **3.11** Confirme rotina declarada de suporte e direitos — Dono · ação · Dependência: nenhuma · R05/28-10: exclusão definitiva em 60 dias após encerrar, exceções justificadas; não auditoria individual.
- [x] ✅ **3.12** Conclua enquadramento de encarregado no cenário avaliado — Dono · decisão · Dependência: nenhuma · R06/28-10 em revisão documental; controlador/canal preservados, sem extensão automática a 13+.

## Etapa 4 — Play e apresentação

**Objetivo:** Separar cadastro histórico de aceite final. · **Pronto quando:** Ficha/declarações/acesso correspondem ao candidato.

- [ ] 🔄 **4.1** Confronte Data Safety e SDKs com o candidato final — #87 · binário5.3 aceito; sínteseCSVConsole coincide com matriz conservadora nos9tipos/finalidades/opcionalidade/nãoefêmero/coleta/compartilhamento, revisão6809672715. Sem delta cadastral identificado; práticasSDK/provedor específicas continuam limites6809442271, não coleta medida ou isenção por ausênciaAnalytics.
- [x] ✅ **4.2** Prepare ficha e materiais do candidato — #88 · PR119/0c18b4e ePR120/69add30, aceiteeditorial6807363318; curta/longa1265, trêsJPEG no lugar de8 e bannerTerra salvosrascunho/relidos6807774813, revisão6807783324. Origemcandidato e materiais revisados; auditoria5.3 aceita. Cadastro salvo não é aprovaçãoGoogle/publicação.
- [x] ✅ **4.3** Prepare instruções externas do revisor — #88 · literal inglês497 salvoFriday6808816898 e revisado6808828316. Decisão final do dono6809152318: Sim para parte restrita, caixa marcada e registro existente preservados; assunto encerrado, sem reabrir consulta/código9 por rotina. Não comprova acesso pago irrestrito ou jornadaBilling; risco/limites históricos preservados.
- [ ] 🔄 **4.4** Concilie anúncios, IARC, público-alvo e declarações finais — #87 · AD_ID/anúnciosNão no cadastro; binário semAD_ID aceito5.3. IARCBrasil14 exibido, statusConcluída/questionário02/11; respostas nãolegíveis semnovoquestionário, não iniciar por rotina. Cadastrogeral13–15/16–17/18+ não equivale a recrutamento de menores; teste18+ preservado. Brasil consta como mudançaAlpha nãoenviada, país emvigor não demonstrado; revisão6809672715.
- [x] ✅ **4.5** Salve AD_ID e Segurança dos dados no marco histórico — Dono · ação · Dependência: nenhuma · registro 27-10 §11.3: AD_ID Não, 9 subtipos/8 categorias; salvo, não enviado/aprovado.
- [x] ✅ **4.6** Documente o resultado IARC — Dono · ação · Dependência: nenhuma · envio 17-10, prints 02-11: Brasil 14/sem descritor listado; causa e adequação aos 13 não demonstradas.
- [x] ✅ **4.7** Concilie produtos/países/preços no cadastro — Agentes · Dependência: nenhuma · registro de 30/10: 361 artes, 353 ACTIVE / 8 DRAFT, BR / R$ 1,99; Premium e dez textos preservados; não prova preço atual no app.
- [x] ✅ **4.8** Corrija a composição histórica e Brasil na faixa — Dono · ação · Dependência: nenhuma · A1/28-10: só 7 no rascunho fechado, validação com 0 erros / 1 aviso, sem envio.
- [x] ✅ **4.9** Confira perfil/verificações/pagamentos e contato exigidos pela conta — conferência11/11 no alcance de teste semcobrança, revisão88/6809333178: política semproblemas/pacoteregistrado, nenhum aviso impeditivo visível em pagamentos. Contato público trocado para suporte e relido88/6808684875. Recebimento de ganhos não configurado segue7.4; não certifica adequação comercial nem autoriza aceitar programa15%.
- [ ] 🔄 **4.10** Autorize e salve somente deltas finais de ficha/declarações — subconjunto editorial autorizado/salvo: ficha/imagens88/6807774813, instruções/decisãofinal6809152318, contatopúblico6808684875 e2URLs86/6809722024. CSVDataSafety corresponde àproposta87/6809672715, sem escrita adicional. Fechamento global depende4.1/4.4 ecritérios finais aplicáveis; salvo não é envio/revisão/distribuição. Não alterar login/recuperação/pagamentos por decisão decontato.
- [ ] 🔄 **4.11** Confira os mínimos seguros antes de disponibilizar a faixa — #94 ·5.3/6.8 aceitos; matriz6809443090 separa mínimo aplicável de6.5/6.6.6.3 descartado pelo dono como requisito11/11; não exigir validação de compras por todos. Provas específicas de instalação/entregaHD aplicáveis não são inferidas pela dispensa; execução depende de escopo autorizado. Mínimo antes de disponibilizar não impede preparar a subida ao rascunho5.4 com autorização específica, sem disponibilizar.

## Etapa 5 — Candidato e distribuição de teste

**Objetivo:** Identificar um único candidato e controlar cada checkpoint. · **Pronto quando:** AAB auditado e faixa disponibilizada com autorização.

- [x] ✅ **5.0** Autorize geração/assinatura/auditoria — Dono · autorização direta até5.3, escolhaFriday141754 de rodar scriptWindows; recibo6774210235. SHA operacional refixado apósListaA; não executar referência provisória.
- [x] ✅ **5.1** Fixe composição/código/configuração — #86 encerrada, aceite6810026542: appe82a0c66e8a747b019fa67cac600b3738610eb8c,1.0.5/código8; runnerce56c745/PR118. Composição eendpoint efetivos conferidos; chaveRSA2048 usada noDEX e fingerprintDER igual à referência legítimaPlay86/6810011982. SemnovoSHA por documentação.
- [x] ✅ **5.2** Gere AAB assinado/procedência — aceite86/6810026542 sobre originalWindows recebido por mídia local: SHA256a7a922e364e26429582a9a5b31ccad4627707c1637149c6ca4d5de517be62e9f,94789443bytes. Jarsigner integridade0/1576entradasassinadas, certificado esperado válido. Sem reexecutarFinal, reassinar ou distribuir.
- [x] ✅ **5.3** Audite o mesmo AAB final — revisãoindependente/aceite86/6810026542: hash/assinatura/certificado/manifesto/acervo/legais/mapping/R8/endpoint eBillingDEX+referência legítimaPlay conferidos.2índices recortados e4CRLF noJS explicam a parada inicial, hipótese de defeito refutada. Recibosan7membros semAAB/logs/chaves e resultadofinal locais. Auditoriaestática não é instalação/compra/aprovaçãoGoogle;5.4–5.5 próprios.
- [x] ✅ **5.4** Upload/processamento histórico do candidato8 demonstrado pela disponibilidade Alpha e instalação Play1.0.5/código8 conferida em17/12. [Conciliação18/12](VALIDACAO-LOCAL-2026-12-18.md). Não comprova hash do binário instalado nem autoriza novo candidato; redação anterior de autorização pendente foi superada pela distribuição efetiva.
- [x] ✅ **5.5** Envio/revisão históricos do teste fechado8 superados pela disponibilidade efetiva na Alpha, relatada com captura em11/11 e conferida no Console em17/12. [Conciliação18/12](VALIDACAO-LOCAL-2026-12-18.md). Novo envio continua sendo checkpoint separado.
- [x] ✅ **5.6** Disponibilidade do candidato8 registrada: Alpha1.0.5/código8 ativo; instalação com origem com.android.vending confirmada em17/12. [Conciliação18/12](VALIDACAO-LOCAL-2026-12-18.md). Não inferir D0 público, datas individuais ou 14dias a partir disso.

## Etapa 6 — Teste fechado

**Objetivo:** Comprovar adesão, uso, direitos e resultados. · **Pronto quando:** Requisito aplicável e aceites funcionais/compatibilidade demonstrados.

- [ ] 🔄 **6.1** Defina a coordenação e o roteiro do teste — Dono/lead · dono designou suporte oficial como responsável/canal86/6805743577; roteiro gratuito, feedback sanitizado e paradas revisados94/6805776659. Preparação pronta, operacionalização do teste autorizado pendente; não inventar pessoa nem nova tarefa aRafael, não convidar/instalar/comprar por este aceite documental.
- [ ] ⏳ **6.2** Recrute somente adultos e mantenha confirmações/aceites mínimos — Rafael · Dependência: 6.1 · atribuição histórica de 02/11, não nova delegação; fora do Git, acesso restrito e descarte ao fim do teste; declarações não comprovam registros individuais.
- [x] ⚪ **6.3** Dispense a validação de compras por todos como requisito deste marco — Dono11/11: “6.3 também nao é necessário todos fazerem as compras. nao faz sentido esse teste, pode descartar. Rafael Huppes ja fez a validacao das compras antes.” OrigemFriday20261111-205613-b3a878, confirmada diretamente àlead. Dependências retiradas de5.4/4.11/6.9; declaração histórica não é prova de jornadas de todos ou do candidato8. Sem nova compra/conta/tarefa aRafael por esta dispensa.
- [ ] ⏳ **6.4** Confira conta/instrumento antes de cada compra de teste — Rafael · Dependência: 5.6 · A8/B2, atribuição histórica: sem indicação inequívoca de teste cancele; Premium/arte/pendência/cancelamento/restauração/reembolso/HD/offline separados. Dispensa6.3 não libera cobrança real nem executa esta tarefa.
- [ ] ⛔ **6.5** Consolide aceites funcionais e visuais por candidato — Agentes · Dependência: 5.6, 6.8 · [#94](https://github.com/gabzieg/atmosfera/issues/94) · B2/B3: direitos gratuitos/Premium/arte, catálogo/efeitos, onboarding/upgrade, clima/transições/revogação/cache, suporte/backup/logs, download/falha/espaço/cancelamento/limpeza/offline; defeitos e retestes por aparelho.
- [ ] ⛔ **6.6** Meça desempenho e compatibilidade em aparelhos definidos — Agentes · Dependência: 5.3, 6.8 · [#95](https://github.com/gabzieg/atmosfera/issues/95) · B3: memória/bateria/estabilidade, Android antigo / minSdk 26 e aplicabilidade de 16 KB; esperado/ruído antes de medir, sem mudar minSdk por inferência.
- [ ] ⏳ **6.7** Acompanhe inscrições contínuas e requisito aplicável do teste — Rafael · Dependência: 6.9 · B1, atribuição histórica: comprovar 12 inscritos / 14 dias no painel quando exigidos; lista/licença/instalação não são adesão nem produção automática.
- [x] ✅ **6.8** Execute ensaio prévio no Windows e devolva evidências — [aceite6804253127](https://github.com/gabzieg/atmosfera/issues/86#issuecomment-6804253127),11/11: appe82a0c6/APKf0ac1b11…, runneremdiscoPS5.1 semcontornos, negativa/cache/retorno/revogação e amostras/documentos/links relatados;12capturas revisadas. Aceite limitado a pré-requisito de geração local. Semcache/cacheoutraregião/transferênciaHD não exercitados;6.5/6.6/declarações finais continuam pendentes, não prova releaseBilling.
- [ ] ⏳ **6.9** Convide e registre adesões efetivas ao fechado autorizado — Rafael · Dependência: 5.6, 6.2 · B1: atribuição histórica; convite individual/saída do interno / adesão ao fechado e instalação são etapas distintas; sem mensagem nesta tarefa. 6.3 retirado como requisito por decisão11/11; não é autorização de contato nesta entrega.
- [ ] 🙋 **6.10** Consolide feedback e priorize defeitos encontrados — Dono · ação · Dependência: 6.5, 6.6 · B4: uso real e resultados por candidato; correções precisam de issues concretas e reteste, não só prazo decorrido.

## Etapa 7 — Produção e cobrança

**Objetivo:** Decidir e validar oferta comercial antes de distribuir. · **Pronto quando:** Acesso à produção, deveres comerciais e D0 comprovados.

- [ ] 🙋 **7.1** Aceite o conjunto comercial e suas evidências antes da venda — Dono · decisão · Dependência: 2.6, 6.4, 6.5, 6.6, 6.10 · C1: cada arte anunciada com entrega/origem, cortes/ocultas/preços/países e versão final, não apenas relato visual.
- [ ] ⏳ **7.2** Prepare continuidade, recuperação e exceções comerciais — Agentes · Dependência: nenhuma · [#93](https://github.com/gabzieg/atmosfera/issues/93) · R08/C1/C2: preparar plano documental agora, pedir só condições concretas indispensáveis; decisão antes da oferta comercial, sem promessa vitalícia.
- [x] ✅ **7.3** Acesso à produção concedido, conforme leitura do Console em17/12 nesta conversa. Produção ainda sem lançamento; 7.5/7.6 continuam pendentes. [Conciliação18/12](VALIDACAO-LOCAL-2026-12-18.md). Não reabrir solicitação de acesso nem inferir contagens/datas individuais.
- [ ] 🙋 **7.4** Adote o plano comercial e confira deveres operacionais — Dono · dependências2.8/2.9/7.2/3.8/3.9 · identificação/continuidade/suporte/condições reais, futuro13+ próprio. Recebimento de ganhos ainda sem conta configurada: dono cadastrará e avisará, sem dados bancários noGit/correio; leitura88/6809333178. Programa de taxa15% sem decisão/adesão, não requisito inferido do teste.
- [ ] 🙋 **7.5** Autorize e publique a distribuição de produção — Dono · decisão · Dependência: 7.1, 7.3, 7.4, 3.7, 4.10 · C3: candidato/países/oferta identificados; teste adulto não autoriza cobrança real nem ampliação 13+.
- [ ] 🙋 **7.6** Confira primeira disponibilidade pública e registre D0 — Dono · ação · Dependência: 7.5 · instale pela listagem autorizada, confira versão/legal/preços/amostras/compra/HD/aplicação e data real.

## Etapa 8 — Operação

**Objetivo:** Executar suporte e acompanhamento após distribuição. · **Pronto quando:** Rotinas D0–D60 e continuidade têm evidências.

- [ ] ⏳ **8.1** Execute suporte, direitos e retenção sob sua responsabilidade — Rafael · Dependência: 5.6 · atribuição histórica R05: excluir definitivamente em 60 dias após encerramento, lixeira/cópias próprias, exceções justificadas; registros privados, não logs do fornecedor.
- [ ] ⛔ **8.2** Consolide a operação técnica D0–D60 — Agentes · Dependência: 7.6 · [#96](https://github.com/gabzieg/atmosfera/issues/96) · disponibilidade/crashes / ANRs/custos/consumo/regressões/restauração e prioridades por período; sem infraestrutura/conta nova inferida.
- [ ] 🙋 **8.3** Acompanhe custos, reembolsos e evolução de conteúdo — Dono · ação · Dependência: 7.6 · rotinas semanais e D30–60; arte nova só com direitos/arquivos/motor/oferta/aceite; não sobrescrever objetos de versões instaladas; sem promessa de frequência.

## Etapa 9 — Pendências paralelas e backlog

**Objetivo:** Preservar cada intenção sem ativar trabalho futuro. · **Pronto quando:** Cada disposição/estudo tem gatilho, issue e resultado próprio.

- [x] ✅ **9.1** Concilie o destino de PRs pendentes e deltas exclusivos — Agentes · Dependência: nenhuma · [#85](https://github.com/gabzieg/atmosfera/issues/85) · matriz aceita em 09/11; #70/#72/#80 fechados por superação sem apagar branches. #71/raiz permanece aberta. Deltas exclusivos de #43/#45/#55/#58 em 9.14–9.17; ausência de gatilho privado em 2.10 não certifica eliminação de dados.
- [ ] ⏳ **9.2** Avalie cobertura de testes de comportamento/UI — Agentes · Dependência: 5.3, 6.5 · [#97](https://github.com/gabzieg/atmosfera/issues/97) · backlog: regressões conhecidas/prioridade, não nova infraestrutura ou instrumentação indiscriminada.
- [ ] ⏳ **9.3** Avalie separação Gradle engine/app — Agentes · Dependência: nenhuma · [#98](https://github.com/gabzieg/atmosfera/issues/98) · backlog: impacto/resultado revisável; arquitetura nova exige checkpoint antes de implementar.
- [ ] ⛔ **9.4** Prepare adequação da futura distribuição 13+ — Agentes · Dependência: 9.6 · [#99](https://github.com/gabzieg/atmosfera/issues/99) · IARC 14 / oferta aos 13 / sinais ou alternativa / supervisão / art. 24 / relatórios; fora da fase adulta, sem SDK/público alterados agora.
- [ ] ⛔ **9.5** Reavalie entrega por PAD somente com gatilho de retomada — Agentes · Dependência: 9.7 · [#100](https://github.com/gabzieg/atmosfera/issues/100) · ADIADO, não cancelado; R2 é o desenho atual, sem estudar/implementar PAD nesta entrega.
- [ ] 🙋 **9.6** Defina momento e escopo de executar a ampliação 13+ — Dono · decisão · Dependência: nenhuma · público futuro pretendido já registrado; decidir execução/adequação, não reabrir alvo adulto aceito.
- [ ] 🙋 **9.7** Priorize eventual retomada PAD quando houver motivo concreto — Dono · decisão · Dependência: nenhuma · backlog adiado; nenhuma necessidade presumida ou compromisso de implementação.
- [ ] 🙋 **9.8** Decida promoções e evolução da apresentação comercial quando pertinentes — Dono · decisão · Dependência: 7.1 · proposta de R$ 0,99 não é oferta adotada; landing externa não bloqueia páginas legais nem cria tarefa a Willian; Premium R$ 49,90 / artes R$ 1,99 são valores registrados, não medição atual.
- [x] ⚪ **9.9** Dispense o contrato FonteDeAssets abandonado — Agentes · Dependência: nenhuma · histórico ROADMAP / integração de 12/09: motor lê por carregar(Context/AssetManager+Acervo); não dispensa verificação de integridade em 6.5.
- [x] ⚪ **9.10** Dispense packs comerciais no lançamento — Dono · decisão · Dependência: nenhuma · decisão de 10/10: cada arte nova é compra separada; pacotes técnicos de arquivo não são packs comerciais.
- [x] ⚪ **9.11** Mantenha CodeQL descartado no escopo registrado — Agentes · Dependência: nenhuma · decisão histórica de 29/07 no cenário então privado/free, preservada só nesse alcance. Em 08/11/2026, gh repo view --json visibility confirmou PUBLIC; reavaliação atual em 9.13, sem ativar CodeQL ou bloquear teste adulto.
- [x] ⚪ **9.12** Não retome a otimização por bitmap reduzido refutada — Agentes · Dependência: nenhuma · TASKS histórico: Canvas(Bitmap) em software piorou de 25 para 38 ms naquela medição; não é benchmark atual.

- [ ] ⏳ **9.13** Reavalie CodeQL diante da visibilidade pública atual — Agentes · Dependência: nenhuma · [#101](https://github.com/gabzieg/atmosfera/issues/101) · backlog: conclusão de aplicabilidade/custo/benefício; não habilitar/configurar ou mudar proteção/gate nesta tarefa.

- [x] ✅ **9.14** Atualize seletivamente guias e ferramentas R2 — Agentes · Dependência: 9.1 · [#103](https://github.com/gabzieg/atmosfera/issues/103) · [PR #43](https://github.com/gabzieg/atmosfera/pull/43#issuecomment-6739634553) MERGED em `8c1a40e`, 09/11/2026 às 09:06:03 BRT; revisão dos ajustes e checks aprovados; #103 fechada. Sem executar uploader/CLI, upload, consulta de bucket ou publicação.
- [x] ✅ **9.15** Revise o upgrade de setup-gradle — Agentes · Dependência: 9.1 · [#104](https://github.com/gabzieg/atmosfera/issues/104) · [PR #45](https://github.com/gabzieg/atmosfera/pull/45#issuecomment-6739123716) MERGED em `eb245b4`, 09/11/2026 às 08:38:12 BRT; revisão independente e checks aprovados; #104 fechada. Permissões e etapas preservadas.
- [x] ✅ **9.16** Revise upgrade de dependências — Agentes · [#105](https://github.com/gabzieg/atmosfera/issues/105) · PR55 MERGED em d8ed440,09/11 às14:21:24BRT, revisão e checks aprovados. Runtime/aparelho/Windows não ensaiados; #94/#95 permanecem.
- [x] ✅ **9.17** Concilie a exclusão de output da raiz — Agentes · Dependência: 9.1 · [#106](https://github.com/gabzieg/atmosfera/issues/106) · [PR #58](https://github.com/gabzieg/atmosfera/pull/58#issuecomment-6738894405) MERGED em `5fa47b1`, 09/11/2026 às 08:26:05 BRT; revisão, controles de escopo e checks aprovados; #106 fechada. Sem limpeza ou exclusão de arquivos de saída.

- [ ] ⏳ **9.18 — Lista B** Decida/aplique o fluxo de atualização legal sem AAB exclusivo por texto — #89 · dono11/11: “Quero, mas coloque na lista B.”; registro89/6805101731. Texto aprovado é publicado no site; cópia offline acompanha o próximo build normal. Na retomada conferir comunicação, vigência e compatibilidade da mudança concreta; site atualizado não troca assets instalados. Sem alteração da Lista A/candidato8, publicação ou implementação autorizada agora.

A ideia histórica de manifesto assinado (backlog em `3c83a91`) não foi adotada como requisito do teste adulto. O contrato atual usa índice embarcado e hashes; isso não equivale a assinatura digital. Retomar segurança/cadeia de confiança só com motivo e escopo próprios, sem implementação implícita.

## Correspondência com os marcos históricos

| Marco | Itens desta fila / limite |
|---|---|
| A1 | 4.8 feito em 28/10; validação do próximo candidato em 5.4 |
| A2 | 2.1–2.4 e 5.0–5.4; diagnósticos 1.2/1.5/1.6 não o encerram |
| A3 | 4.1/4.4/4.10; salvamento 4.5 não é envio/aprovação |
| A4 | 3.2 concluído no adulto; 9.4/9.6 para 13+, gatilhos no registro A4 |
| A5 | redação 3.4 feita; vigência/publicação/correspondência 3.5–3.7 pendentes |
| A6 | 6.2/6.3; licença não é adesão |
| A7 | 2.7/4.2–4.4/4.7/4.9/4.10/5.4–5.6; cadastro 4.7 não prova entrega |
| A8 | 6.4; conferir instrumento antes de cada checkout |
| B1/B2/B3/B4 | respectivamente 6.7/6.9,6.4/6.5,6.5/6.6/6.8,6.10 |
| C1/C2/C3 | respectivamente 7.1/7.2,2.8/3.8/3.9/7.4,7.3/7.5/7.6 |
| Etapas antigas 1–4/6 | código 1.9; comprovação no aparelho/catálogo/licenças em 2.6/2.7/6.4–6.6 |
| Etapa antiga 5/D01–D13/R01–R10 | 3.1–3.12/2.8/2.6/4.1/5.3; preservados [gaps](../../.lgpd/gaps.md), [revisão](../../.lgpd/revisoes/2026-10-28-documentos/REVISAO.md) e limites R03 |
| Etapas antigas 7–9 e fases ROADMAP | etapas 4–9 desta fila, com [roteiros históricos](CHECKLIST-FINALIZACAO-TERRA-2026-10-09.md) e [operação](OPERACAO-POS-LANCAMENTO.md) |

Decisões de oferta preservadas: cinco amostras gratuitas, Premium só efeitos/estilos (inclui futuros efeitos/estilos, sem frequência prometida), artes individuais, sem anúncios. MET é o provedor de clima, com consultas somente na home elegível; cache/revogação/backup têm os limites descritos na Política. Prévia ao vivo permanece no onboarding/detalhe/Premium, fora da Home pela medição histórica; cenário sem asset é filtrado por verificação real. AGP 9 foi testado/revertido conforme [decisão](DECISAO-AGP-9-MIGRACAO.md), sem novo upgrade por esta lista.

Não há tarefa nova para resolver R03 por outro caminho: **3.3 é decisão concluída; mecanismo não demonstrado é risco/informação preservada**, sem consentimento, renúncia ou conformidade integral. Não repetir suporte/R06/R02/A4/redação por terem sido aceitos. #79 cancelada permanece cancelada. O correio funciona com notificações suspensas; nenhuma ativação de autopilot foi autorizada por este checklist.

## Escopo separado — artes não finalizadas

Estacionamento (`estacionamento`), Natal (`natal`), Eiffel (`eiffel`), Ogro (`ogro`) e Times Square (`timessquare`) ficam fora do candidato atual, aguardando decisão de Rafael conforme dono09/11. Sem nova atribuição a ele. Não são oferta ou implementação liberadas. Recorte local/índices/assets preparado na #86, aguardando revisão/integração conforme recibo6773757656; bucket não pode ser alterado sem checkpoint. Sete exclusões anteriores e dois sprites vedados permanecem.

Automação legal: [#109](https://github.com/gabzieg/atmosfera/issues/109) encerrada após PR111/ac82bd7 e disparoPR112/29a312c9; run42836968176 solicitou build e resultado público conferido6770360901. Sem POSTmanual; ressalvaDNS na prova.
