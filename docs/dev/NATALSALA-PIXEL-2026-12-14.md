# Sala de Natal Pixel — marcação e animações — 14/12/2026

Rafael forneceu pixel20.psd e pediu aproveitar a marcação da janela/guirlanda, manter galhos visíveis sob clima, brilho nos enfeites, velas e lareira das 18h à meia-noite, toras queimadas depois, vapor nas canecas, relógio funcional/pêndulo e conversão de chuva em neve neste cenário.

## Origem e recortes

PSD 1086×1448, SHA-256 `22f5fa1e6cca27f045947f99ac7c338a56fcd4ffd3f7f239784eecf04ff46e36`. A camada original corresponde a Sala de Natal/Pixel: erro médio RGB 2,248 contra o fundo do pack WebP, cujo SHA completo fica no ajuste. PSD e ZIPs originais foram apenas lidos; não houve upload ou alteração do catálogo/bucket.

- Camada 1: arte original.
- Camada 2, marrom: governa a abertura da janela, preservando molduras, guirlanda e elementos internos. Não exige que Rafael marque a guirlanda novamente no roxo.
- Camada 3, cinzas: preserva galhos e objetos externos no primeiro plano e dá profundidade ao véu do clima. A neve pode passar entre a janela e esses objetos.
- Camada 4, roxo: céu identificado; a abertura marrom prevalece nas sobreposições/redundâncias.

A máscara de vidro e as faixas de precipitação limitam flocos à janela. O véu de profundidade alcança somente os objetos externos mapeados; a névoa também é recortada nessa janela. Molduras, guirlanda, móveis e demais objetos internos não recebem partículas externas. Amostras de recorte são verificadas em teste.

Os dados e efeitos físicos são exclusivos da arte Pixel deste PSD. As outras três artes (Aqua, Ukiyo-e e Van Gogh) não recebem suas coordenadas; permanece o procedimento de pontos correspondentes nas variantes futuras. Esta entrega adiciona uma base manual recebida: 36 cenários com pelo menos uma marcação comprovada, 33 ainda sem essa comprovação; isso não aprova todas as variantes. Ajustes embarcados passam a 173 artes, com as oito adaptações regionais anteriores ainda pendentes.

## Objetos animados

| Pedido | Implementação |
| --- | --- |
| Enfeites da árvore | Vinte pontos de brilho, cores amostradas dos próprios enfeites, fases/ritmos diferentes; discretos de dia e mais visíveis à noite. |
| Velas | Duas chamas animadas nos pavios, ativas a partir de 18:00 e desligadas em 00:00. |
| Lareira | Chamas recortadas dentro da abertura, no mesmo horário das velas; sprite das toras recolocado à frente das chamas. |
| Toras após o fogo | Madeira escurecida/queimada de 00:00 até 18:00; ciclo diário sem estado histórico que possa ficar preso ao simular horário. |
| Café | Vapor suave nas duas canecas, sem usar o vento externo para deformar o ambiente interno. |
| Relógio | Ponteiros pintados removidos apenas pelos componentes conectados de tinta no centro do mostrador; números romanos preservados. Ponteiros novos acompanham a hora local do motor, incluindo minutos e fração da hora. |
| Pêndulo | Peça da própria arte extraída e animada em torno do ponto de suspensão; original fixo restaurado no fundo para não duplicar. |

As horas manuais do laboratório também dirigem relógio, velas e lareira. Animações usam fases em Double para preservar movimento após longos uptimes. Bitmaps são carregados uma vez e liberados na troca/encerramento; shaders e filtros são reaproveitados. Regra de Rafael em 15/12: lareira, toras queimadas, relógio com pêndulo em movimento e brilhos da árvore exigem Premium. No Free, os ponteiros e o pêndulo originais ficam parados, as toras mantêm a pintura original. Velas e vapor do café continuam disponíveis. O acesso à própria arte mantém suas regras.

## Escolha da precipitação

Ajustes → Personalização → Chuva ou neve · Premium oferece Seguir clima real (padrão), Chuva ou Neve. A opção vale para os cenários do catálogo e só altera a aparência quando há precipitação; não cria chuva em dia seco nem altera previsão, temperatura ou cache. No Free, sempre acompanha a previsão: chuva ou neve real. A escolha salva é ignorada enquanto o Premium estiver desligado e volta ao recuperar o plano. A simulação Premium do laboratório permite verificar ambas as condições.

A regra substitui o pedido inicial de converter automaticamente toda chuva da Sala de Natal em neve. O cenário já tem neve pintada na arte; não se declara nova camada dinâmica de acúmulo ou cobertura de neve para todo o catálogo.

## Reprodução e validação

`scripts/preparar_sala_natal_psd.py --psd <pixel20.psd> --cache <ZIPs canônicos> --saida <assets/atmosfera/ajustes_artes/natalsala__pixel>` requer psd-tools, Pillow, numpy e OpenCV. Confere origem, dimensões, SHA do pack e identidade RGB antes de gerar os derivados. Restauro por inpainting só cobre ponteiros/pêndulo; não redesenha o cenário inteiro.

Testes cobrem horários-limite, ponteiros, precisão de tempo com uptime longo, matriz Premium/Free, preferência persistida, renderização estática do Free, acesso ao ajuste por SHA/dimensões, objetos animados e amostras de máscara. Gate e revisão independente ficam no recibo. Contatos estáticos de fundo restaurado/recorte foram vistos; efeitos em movimento e aprovação de enquadramento, cores e intensidade precisam do teste visual no laboratório. Nenhuma execução Android foi inferida do teste unitário.

Fila operacional única: TASKS.md, acompanhamento 6.10. Sem merge, Console, candidato Play ou publicação de pacotes remotos nesta rodada.

Gate final da rodada Premium: **181 testes / 34 suítes, zero falhas/erros**, `lintDebug` sem erros e `assembleDebug` aprovado. Baseline preservado; 714 assets corretivos comparados byte a byte no APK de verificação. Revisão independente sem P1/P2, incluindo neve forte sem trovoada na aparência de chuva. [Recibo técnico](evidencias/natalsala-2026-12-14/verificacao.json). Laboratório R6 offline gerado e instalado sobre R5 na instância Pie64: versão 1.0.5-laboratorio-offline-r6, primeira instalação de 07/12 preservada, atualização em 15/12 21:32:47. APK de 486.102.362 bytes; SHA, assinatura, 427 ZIPs e 714 assets conferidos. [Recibo R6](evidencias/natalsala-2026-12-14/laboratorio-r6.json).

O instalador inicialmente recusou por falta de espaço no C:. Limpeza restrita aos temporários de build gerados nesta tarefa resolveu o bloqueio; APK final e dados preservados. Captura Android e foco confirmam laboratório aberto em R6. A captura Windows falhou com `unknown or expired node_repl continuation`; novos controles e animações seguem sem aceite visual.

![Laboratório R6 aberto; captura comprova a versão, sem aprovar os novos efeitos](evidencias/natalsala-2026-12-14/laboratorio-r6.png)
