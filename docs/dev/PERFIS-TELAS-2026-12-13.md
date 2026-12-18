# Perfis de tela inicial e bloqueio — 13/12/2026

Pedido direto de Rafael: implementar painel que mostre as opções e o estado de cada tela, permitindo trocar as artes separadamente. A versão anterior só encaminhava ao seletor Android e tinha uma seleção global.

## Comportamento

O painel “Papéis de parede por tela” fica na Home e nos Ajustes. Cada cartão tem miniatura, cenário, estilo, identificação de arte configurada, status de confirmação pelo Android, Trocar e Aplicar no Android. Bloqueio pode acompanhar a inicial ou manter perfil próprio; a ação de voltar a acompanhar remove somente a personalização de bloqueio.

A inicial mantém Cena/ArteFundo existentes, preservando migração e demais telas do app. Bloqueio é salvo como par JSON atômico, validando catálogo, compra/liberação debug e pacote instalado. Sem perfil válido, acompanha a inicial sem conceder acesso. Reembolso, conteúdo removido e arquivo ausente não autorizam arte paga. Escolher uma arte da lista aciona download se necessário; seleção só é gravada após instalação e nova checagem de acesso. O download anterior é cancelado e aguardado mesmo quando a nova arte já está instalada. A remoção dos downloads protege também o perfil remoto de bloqueio configurado. Voltar a acompanhar a inicial cancela antes o download de bloqueio pendente, sem cancelar uma troca destinada à inicial.

## Exibição pelo motor

Em Android 14+ o motor lê getWallpaperFlags: inicial usa o perfil inicial, bloqueio usa o perfil de bloqueio. Se o sistema compartilha a instância entre as duas telas, o estado do keyguard resolve o destino. A verificação periódica já existente recarrega sob o mesmo mutex; não altera seleção global para simular a troca. O estilo de efeitos e ajustes gerais continuam compartilhados.

Em sistemas anteriores, sem identificação pública equivalente por engine, preserva o perfil inicial compartilhado. A troca independente de bloqueio fica desabilitada e a interface informa Android 14+ e suporte do aparelho como requisitos. O BlueStacks Pie64 local não comprova o comportamento Android 14 de duas telas independentes.

A prévia tem destino próprio: Aplicar no Android abre a prévia da arte do cartão. Entradas anteriores (Home, detalhe, onboarding) repõem a prévia da inicial. O teste temporário de cinco minutos continua isolado da seleção permanente e é considerado na inicial; não invade um bloqueio independente. O motor revalida o prazo ao retomar a inicial.

## Confirmação do estado

O painel distingue “Arte configurada” de “TERRA confirmado nesta tela”. O status consulta o componente do wallpaper fornecido pelo Android, com queries limitada à ação WallpaperService e sem QUERY_ALL_PACKAGES ou acesso a arquivos de outros wallpapers. Não registra o destino como aplicado só porque o seletor abriu, nem por resultado de Activity. Componente próprio confirma TERRA; outro componente retornado indica outro wallpaper animado; retorno ausente/erro é aplicação não confirmada, sem presumir instalação ou ausência.

A consulta ocorre ao entrar/retornar ao app e mudar perfil/direitos, fora da thread da interface. Um listener direto das preferências invalida o cartão, inclusive na sequência arte B → acompanhar inicial → B; não depende da igualdade de mensagens de download. As opções efetivas de aplicação continuam no seletor do fabricante: a interface não impõe lock-only em um aparelho que não o oferece. Nenhum wallpaper do dono é aplicado durante validação automática.

## Verificação e limites

Testes: migração da seleção anterior, independência entre perfis, acompanhar inicial, acesso pago/reembolso, rejeição de perfil inválido ou pacote ausente, flags de engine e isolamento da prévia. Gate, revisão e evidências no recibo desta rodada.

Requer conferência visual das telas e teste de bloqueio/desbloqueio em Android 14+ compatível, incluindo engine compartilhada e duas engines. Esse aceite permanece no acompanhamento 6.10 de TASKS.md. O APK de laboratório não publica atualização Play nem encerra o PR draft.

Referências: [destino do motor](https://developer.android.com/reference/android/service/wallpaper/WallpaperService.Engine#getWallpaperFlags()), [consulta por tela](https://developer.android.com/reference/android/app/WallpaperManager#getWallpaperInfo(int)), [prévia de confirmação](https://developer.android.com/reference/android/app/WallpaperManager#ACTION_CHANGE_LIVE_WALLPAPER).
