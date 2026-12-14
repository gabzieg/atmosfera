# Home, destino do wallpaper e rolagem — 13/12/2026

Rafael trouxe feedback de tester de 12/12: Home mostra sempre as mesmas imagens em vez das variantes compradas, falta acesso à escolha inicial/bloqueio e rolagem lateral não funciona em vários aparelhos; em um aparelho antigo, não identificado, o movimento estava invertido. Não se conhece a lista de modelos/launchers; não foi solicitado novamente após essa resposta.

## Home

A Home anterior exibia um cartão por cenário, usando a arte inicial escolhida. Ordenar cenários com compra primeiro não expunha todas as variantes compradas. Agora cada par cenário/arte utilizável tem sua miniatura, cenário e estilo próprios, com adquiridas antes das amostras. A seleção compara o par inteiro e baixa/aplica exatamente a arte tocada; o acesso mantém as regras existentes, sem conceder compra/Premium. A lista reage às compras e revisão de acesso.

A coleção usa grade de linhas virtualizadas em LazyColumn, com chaves por par. Clima e botão de aplicação são itens da mesma lista. Assim não decodifica nem mantém simultaneamente as 358 miniaturas do laboratório; número de colunas acompanha a largura disponível.

## Tela inicial e bloqueio

Ajustes → Personalização → Tela inicial e bloqueio abre a prévia de confirmação do Android. A confirmação do TERRA também informa onde escolher as telas. Não se grava uma preferência que o sistema não possa cumprir nem se aplica wallpaper silenciosamente. Não foi criada uma opção fictícia de lock-only.

O contrato público [ACTION_CHANGE_LIVE_WALLPAPER](https://developer.android.com/reference/android/app/WallpaperManager#ACTION_CHANGE_LIVE_WALLPAPER) abre a prévia para o usuário confirmar. As opções de destino dependem do seletor do aparelho. Somente bloqueio para wallpaper animado não é prometido universalmente; usar flags de bitmap para fingir definir o serviço nessa tela não é uma solução equivalente. Teste do destino precisa de confirmação no celular; não altera o papel de parede do dono durante a validação automática.

## Rolagem lateral

Confirmado erro no cálculo: deslocamento positivo da página aumentava a posição X da imagem. Agora o enquadramento percorre toda a sobra horizontal entre zero e largura negativa, acompanhando o gesto, sempre dentro das bordas; desligada, continua centralizada. Sem sobra horizontal não há o que rolar.

O serviço pede notificações de offset quando a rolagem está ligada e prefere o launcher. Para hosts com offset fixo/ausente, tenta acompanhar gestos horizontais recebidos pelo wallpaper, com limiar de movimento e sem interpretar tap/gesto vertical. Quando o launcher envia movimento válido, ele assume o controle sem somar o gesto. A avaliação do host reinicia na transição de visibilidade e preserva o enquadramento. Gestos alternativos não são usados na prévia nem no bloqueio; desligar a rolagem desativa os eventos de toque.

A API [WallpaperService.Engine](https://developer.android.com/reference/android/service/wallpaper/WallpaperService.Engine#setTouchEventsEnabled(boolean)) documenta notificações de offset e eventos de toque. Isso não garante que todo launcher os encaminhe, especialmente gestos iniciados sobre ícones/widgets. Não se promete compatibilidade universal sem aparelhos identificados.

## Verificação

Testes do enquadramento cobrem extremos/centro e limites; testes do controlador cobrem prioridade do launcher, fallback com callback constante, retorno a outro host, tap/vertical/cancelamento e bordas. Gate e revisão independente ficam no recibo. Nenhuma compra real, alteração de Console, merge ou publicação Play nesta rodada. A aceitação visual e a compatibilidade no celular permanecem no acompanhamento 6.10 de TASKS.md.
