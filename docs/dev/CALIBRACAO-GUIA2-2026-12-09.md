# Calibração após teste do Laboratório R2 — 09/12/2026

Rafael revisitou Cabana e Casa da Bruxa no R2, relatou melhora e autorizou usar poucos cenários para calibrar causas comuns, aplicando aos demais onde pertinente. Foram lidos os comentários e prints da seção “ATUALIZAÇÕES 09/12” da Guia 2. O teste por amostragem ajuda o motor, mas não certifica todas as silhuetas nem os mapas regionais das variantes.

## Tratamento

- Raios desenhados antes do primeiro plano, ficando atrás de casas, árvores e colinas; o clarão luminoso permanece sobre a composição.
- Perspectiva atmosférica separada da oclusão: máscara do véu combina alpha da própria arte com profundidade mapeada, com transição gradual. A região próxima (cinza >=217), céu transparente e regiões sem profundidade válida não recebem esse véu. A intensidade segue o tint do clima/névoa e desaparece em tempo limpo sem névoa; não abre espaço para sol/nuvem atravessar objetos.
- Nas seis artes da Bruxa, os planos azulados laterais ao longe recebem ajuste em `distancia_clima.png`, exclusivo do véu. `profundidade.png` original permanece byte a byte igual: respingos e iluminação não mudam com essa calibração.
- O véu só é carregado em artes com ajuste regional compatível e mapa do tamanho da arte, e não em interiores. A regra se aplica às artes elegíveis dos 35 cenários mapeados; não força profundidade nas oito variantes já pendentes nem nos demais 34 cenários sem marcação comprovada. Sem trabalho por pixel a cada frame; máscara preparada ao carregar e reciclada ao trocar.
- Recortes locais: limpeza restrita de céu residual na faixa superior de Cabana/Clay e Doodle, restauração de tons sólidos da chaminé/telhado de Needle Felting na região indicada, fechamento de ilhas transparentes fechadas de até 160 pixels nas seis artes da Bruxa. As bordas exteriores e montanhas não são substituídas por máscara genérica; detalhes por arte na evidência. Os contatos estáticos foram conferidos; os prints ainda podem apontar regiões que precisem de demarcação específica.
- Grafia “Needle Felting” e “Papier Mâché” no app e sincronização do inventário local de produtos. Nenhum produto/preço/estado no Console foi alterado.
- **Cabana/Ukiyo-e: remapeamento específico do céu solicitado por Rafael**, registrado em TASKS.md. Não foi aplicada uma correção por cor nessa arte nem declarado esse item concluído.

## Verificação e limites

Gate e revisão independente registrados no recibo desta rodada. Testes do véu cobrem céu, ausência de mapa, monotonicidade com distância, proteção dos objetos próximos, alpha e último bloco de imagem. Fontes e pacotes públicos permanecem intactos.

Não há aceite visual global inferido. A calibração por poucos cenários substitui a ordem anterior rígida de reteste no fim da fila conforme a iniciativa expressa de Rafael; a cobertura visual das variantes e das oito adaptações regionais ainda fica no acompanhamento 6.10. Neve e troca involuntária para Esfinge mantêm os limites anteriores.
