# Proposta de coleções comerciais — 01/12/2026

Proposta para revisão, solicitada diretamente por Rafael nesta atividade. Não ativa produtos, preços ou cobrança. Substitui somente o estudo antes dispensado em TASKS 9.10; a venda individual atual permanece válida.

## Produto e apresentação

Um **cenário** é uma composição com ambientes e variantes de arte. Uma **coleção comercial** concede um conjunto fechado de pares `cena/arte`. **Premium** concede efeitos e estilos de efeito; não inclui nenhuma coleção ou arte. O ZIP de entrega continua sendo um pacote técnico, sem significado de compra.

Usar “Coleção · 4 artes” no card, uma miniatura de cada arte e título próprio. Na página: lista completa, cenário, estilo, indicação “Você já tem” por arte, tamanho do download de cada item e total incremental. Exibir o preço localizado retornado pelo Play e “Compra única desta coleção; Premium separado”. Nenhum texto “todas as versões do cenário”, “novidades futuras incluídas” ou “pacote” no seletor de variantes.

## Curadoria e exemplos reais

Critérios iniciais: quatro artes pagas, quatro cenários distintos, uma linguagem visual comum e variedade de composição. Sem amostra grátis contada como benefício pago, sem arte excluída/inacabada. Cada arte precisa ter entrega íntegra, máscaras e enquadramento aprovados nas proporções celulares/tablet; ter miniatura no catálogo não é aceite visual. Uma nova composição exige versão nova da coleção; não retirar direitos dos compradores anteriores.

| Coleção proposta | Conteúdo fechado (pares reais de `artes.json`) | Coerência / variedade |
|---|---|---|
| Águas em Ukiyo-e | `cabana/ukiyoe`, `cachoeira/ukiyoe`, `praia/ukiyoe`, `farol/ukiyoe` | Mesmo estilo; lago, queda, mar tropical e costa rochosa |
| Costa em Aquarela | `cabana/aqua`, `cachoeira/aqua`, `praia/aqua`, `farol/aqua` | Pintura aquosa; quatro escalas de água e arquitetura |
| Viagem em Pixel Art | `fiordes/pixel`, `farol/pixel`, `cachoeira/pixel`, `lavanda/pixel` | Pixel; paisagem nórdica, litoral, queda e campo |

Os exemplos são alternativas de curadoria, não compromisso de lançar três coleções sobrepostas. Recomenda-se começar com **Águas em Ukiyo-e**, após aceite individual das quatro artes. `jardim/ukiyoe` e `lavanda/aqua` ficaram fora porque já são amostras gratuitas.

## Preço e compradores existentes

Hipótese revisável: **R$ 5,99 por quatro artes**, comparada ao valor individual histórico de R$ 1,99 (quatro = R$ 7,96; diferença de R$ 1,97). Não anunciar essa economia com constantes: usar somente os preços atuais de `ProductDetails` dos itens e da coleção, mesma moeda/país. Sem preço retornado, compra indisponível. Critérios, preço e produtos dependem de aprovação comercial antes de qualquer ativação.

Para a primeira versão, **não vender a coleção a quem já possui parte do conjunto**. Mostrar o progresso, preservar todas as artes adquiridas e oferecer as faltantes individualmente com sua soma real. Se já possui as quatro, mostrar “Coleção completa”. Isso evita cobrar de novo e não promete crédito automático que o Billing atual não implementa. Antes de liberar compra parcial com desconto, será necessário aprovar produtos de complemento e uma matriz fechada de combinações/preços; não há infraestrutura de crédito ou cupom no app hoje.

## Mudanças necessárias antes de ativar

1. **Catálogo:** manifesto comercial separado, versionado e embarcado: `id`, título, versão, lista imutável de pares, `productId` e disponibilidade. Validar IDs reais, ausência de duplicatas/amostras/exclusões e persistência de direitos de versões antigas. Não confundir com manifestos de arquivos do Acervo.
2. **Play:** criar um produto não consumível próprio por coleção (exemplo proposto `terra_colecao_aguas_ukiyoe_v1`), Brasil, preço e textos aprovados. Não reutilizar SKU individual ou Premium, nem ativar nesta atividade.
3. **Billing:** consultar produtos individuais e coleções; verificar compra/assinatura/estado `PURCHASED`, reconhecimento e reconciliação como hoje. Uma tabela central resolve produto de coleção → pares de arte. `PENDING`, cancelamento e erro não concedem nada. UI não deduz posse de um download.
4. **Direitos/restauração:** `ComprasArte` guarda os produtos verificados; um resolvedor combina os direitos individuais e das coleções, sem gravar direitos fictícios individuais. UI, `Cena`, `ArteFundo`, download/aplicação e serviço usam a mesma resolução. Na restauração, reconstruir união das compras ativas. Reembolso de coleção retira apenas direitos concedidos por ela; compra individual sobreposta continua válida. Teste temporário não conta como posse nem altera o progresso.
5. **Entrega:** cada arte usa seu download atual com hash; compartilhar o pacote técnico comum evita repetição. Compra da coleção não implica baixar as quatro imediatamente. Cancelar download não cancela compra; offline usa conteúdo já instalado e direitos legítimos locais.
6. **Aceite:** testes de posse parcial/total, restauração, pendência, reembolso/união de direitos, preços ausentes, compra duplicada e falha de download; inspeção visual das quatro artes e página comercial. Revisar termos/oferta só após as decisões comerciais concretas.

Nenhum componente de interface ou extensão de Billing foi adicionado sem uso nesta entrega. Os exemplos foram conferidos contra o catálogo pelo script `scripts/verificar_ajustes_terra.py`. Próxima decisão comercial: aprovar uma curadoria e a política para compradores parciais; nenhum produto deve ser criado antes disso.
