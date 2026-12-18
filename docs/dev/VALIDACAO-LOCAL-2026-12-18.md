# Validação e retomada — 18/12/2026

Rafael autorizou diretamente continuar os passos autônomos de revisão, integração e preparação, pois está trabalhando e não pode realizar testes físicos agora. Não há autorização de envio ou publicação Play nesta retomada. A fila única continua em TASKS.md.

## Fontes e candidatos distintos

| Evidência | Identidade | Alcance |
| --- | --- | --- |
| Código revisado | 23dfea2b49258a2c0b6458c17e6ab9e28b3b3117, PR #124 | 13 commits sobre 7ecc09c; CI build e secret-scan aprovados antes da conciliação documental |
| Laboratório R7 | com.terra.wallpaper.laboratorio; 1.0.5-laboratorio-offline-r7-23dfea2; código 8 | Debug offline; 358 artes/69 cenários/427 ZIPs e 734 assets corretivos conferidos |
| TERRA da Play | com.terra.wallpaper; 1.0.5/código 8; installer com.android.vending | Compras de teste e restauração executadas em 17–18/12; não valida o novo código pela Play |

APK R7: 486597200 bytes, SHA256 7d975b4f4c843732ec1cb25935289f8eefb92543184c04ed0b8fd01737d354b9. Atualização nativa preservou a primeira instalação de 07/12 e a seleção anterior. A limpeza posterior atingiu somente o app Play, com autorização específica; laboratório e conta Google preservados.

## Conferência do R7 no BlueStacks/Android 9

Em 17/12 foram observados: quatro variantes da Enseada com montanhas/ilha/barco/píer preservados na prévia inteira; troca de neve para sol na Pixel; lanterna da Van Gogh à noite; Home, Loja, busca, detalhes e Ajustes. Comparador usa Cabana fixa, lua crescente e vento simulado; divisor respondeu ao arraste. Sem previsão compatível, Home informa suspensão dos efeitos do clima. Painel informa seleção compartilhada no Android 9 e requisito Android 14+ para bloqueio independente.

Em 18/12, Sala de Natal Pixel às 21:59 simuladas: lareira e velas animadas, brilhos variáveis, vapor do café, relógio/pêndulo visíveis. Neve forte apareceu na área externa da janela, sem invadir sala, guirlanda ou molduras nesta amostra. Ao desligar Premium simulado, lareira e brilhos desapareceram, preservando lenha, velas e objetos estáticos. Restaurado Premium; mudança para 00:00 apagou lareira/velas. Essa amostra não encerra precisão do relógio, todos os horários, todas as artes, chuva/névoa ou desempenho em aparelho físico.

Capturas em [evidencias/validacao-local-2026-12-18](evidencias/validacao-local-2026-12-18/manifesto.json). Anúncios na borda pertencem ao BlueStacks. Ausência de encerramento inesperado observado não equivale a teste prolongado de estabilidade.

![Sala de Natal Pixel Premium](evidencias/validacao-local-2026-12-18/natalsala-pixel-premium.png)

![Sala de Natal Pixel Free](evidencias/validacao-local-2026-12-18/natalsala-pixel-free.png)

## Compra e restauração do código 8 da Play

Premium (R$49,90 exibidos) e Biblioteca Clay (R$1,99 exibidos) foram comprados com Cartão de teste (aprovado sempre) e aviso explícito de ausência de cobrança. Ambos liberaram seus direitos; Premium não liberou outras artes. Clay foi baixada e exibida como wallpaper em 17/12.

Houve falha inicial de confirmação dos dois pedidos: BillingManager registrou Server error, please try again às 23:28:18 e 23:30:10. Causa não isolada. Reabertura/consulta mantiveram direitos; não se declara confirmação positiva do acknowledgment no servidor.

Em 18/12, após autorização, armazenamento do app Play foi zerado pela interface Android: 5,30 MB de dados e 115 KB de cache passaram a 0 B/0 B. Reabertura exibiu onboarding/Cabana; Premium e Clay foram recuperados automaticamente, antes do comando manual, sem nova compra. As demais variantes da Biblioteca continuaram bloqueadas. Novo download concluiu com Arte instalada/Atual. Restaurar compras foi acionado em Ajustes, exibiu Buscando compras e terminou sem erro visível. O log consultado não trouxe falha nova nessa leitura, mas isso não comprova acknowledgment positivo. Capturas play8 documentam estes passos; não publicar identificadores de pedidos ou endereços de contas.

![Dados locais zerados antes da recuperação](evidencias/validacao-local-2026-12-18/play8-dados-zerados.png)

![Clay recuperada sem recompra e sem download prévio](evidencias/validacao-local-2026-12-18/play8-clay-restaurada.png)

## Consulta anterior ao Console — 17/12, não nova operação

Inspeção nesta conversa encontrou acesso à produção concedido, produção sem lançamento, Alpha 1.0.5/código 8 ativo e maior código encontrado 8. Alpha direcionava Brasil, Chile e Portugal: isso diverge do escopo documental Brasil e precisa de decisão antes de nova distribuição. Mudança de inclusão do Brasil na produção estava não enviada; publicação gerenciada desativada. Páginas de políticas/conteúdo não indicavam pendências naquela consulta. Estes são registros de leitura, sem nova consulta em 18/12, sem alteração ou aprovação jurídica inferida. Revalidar antes do envio; não reabrir a exigência de solicitar acesso à produção como se ainda não tivesse sido concedido.

A disponibilidade do código 8 já relatada por Rafael em 11/11 e a instalação com origem Play demonstrada em 17/12 encerram o acompanhamento histórico de upload/envio/disponibilização 5.4–5.6. Não comprovam o hash do binário instalado nem autorizam um novo candidato. Contagem individual e duração dos testes permanecem no controle privado; não inventar 12 contas/datas a partir do acesso concedido.

## Revisão e limites de integração

Conferidos diff de direitos/seleção/experimento, aplicação por tela e flags API 34, cache/clima, composição dos mapas/oclusão/luzes e recibos independentes existentes. Não identificado novo achado P1/P2 nesta revisão delimitada. Gate do código 23dfea2: 186 testes/35 suítes, zero falhas/erros, lint sem erros, debug e release minificada aprovados pela CI. Não houve alteração de código nesta conciliação; nenhum gate do código foi reexecutado por rotina. A CI obrigatória deve passar também no commit documental antes de integrar. Revisão para integrar não é aceite para publicar.

Permanecem em 6.10: oito adaptações regionais, céu de Cabana/Ukiyo-e, cobertura dos 32 cenários sem base manual comprovada e retestes por arte. Neve: 13 artes com acúmulo próprio/345 sem configuração própria; isso não transforma o catálogo inteiro em cenário de inverno. Em 6.5/6.6 permanecem Android 14+ físico, rolagem em launchers, desempenho/bateria e jornadas de falha/pendência/revogação. O teste de cinco minutos foi informado como já realizado por Rafael em versões anteriores; não foi reexecutado nem atribuído ao R7.

## Preparação do próximo candidato

Preparação concreta em [PREPARO-CANDIDATO-POS-124.md](PREPARO-CANDIDATO-POS-124.md). Não existe keystore.properties nas três worktrees Git locais nem em terra-publicacao-git/terra-home-git conferidas nesta atividade; nenhum segredo foi lido ou copiado. AAB assinado não foi gerado. Sem configuração privada e revisão do alvo fixo do runner, não substituir chave, usar assinatura debug ou chamar um AAB sem assinatura de candidato final. Nenhuma publicação ou ativação comercial ocorreu.
