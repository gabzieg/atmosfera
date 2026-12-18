# Preparo do candidato após PR #124

Preparação atualizada em 18/12/2026 por pedido direto de Rafael para executar nesta sessão; ainda sem AAB gerado, assinatura ou envio. A exceção cobre implementação/preparo, não revisão independente pelo próprio implementador nem publicação. Fila canônica: TASKS.md, 5.2/5.3 para o novo candidato e 6.5/6.6 para validação. O candidato histórico 8 permanece aceito/distribuído somente no seu escopo anterior.

| Campo | Valor/condição |
| --- | --- |
| Fonte de código | 54a7096d99df466d30238f9de8670e2931804455: versionamento após a main a870fe605ae93fd9dd5eacb74073b5ea1a13b865 (#124), sem mudança funcional adicional |
| Pacote | com.terra.wallpaper |
| Versão atual da fonte | 1.0.6 / código 9 nesta branch, ainda não distribuído; o histórico Play permanece 1.0.5 / código 8 |
| Comparação com a Play | Runner/auditor preparados para maior código anterior 8; revalidar no Console antes de gerar e parar se já houver 9 ou superior |
| SDK/Java | minSdk 26, target/compile 36, JDK 17 |
| Acervo de release | https://acervo.terrawallpaper.com.br/ ; 69 cenários/358 artes, 9 nativas; não usar bucket de teste ou seeds do laboratório no release |
| Assinatura/Billing | Reutilizar configuração privada legítima e certificado de upload anterior, sem gerar/copiar chave ou expor licença |
| Receitas existentes | scripts/candidate/run-final-candidate.ps1, scripts/candidate/README.md e scripts/auditar_aab_play.py |

## Ordem de execução

1. #124 integrado em a870fe6 após revisão e CI obrigatória aprovada. Esta preparação segue em novo PR, sujeito a revisão independente e CI do seu próprio head; alterações locais de outras worktrees preservadas.
2. Versão/código alterados para 1.0.6/9 no commit 54a7096; runner e verificadores preparados explicitamente para esse SHA fixo. Os arquivos do runner são entregues no PR posterior ao commit-alvo: obter os arquivos revisados dessa entrega e executar em disco, sem substituição por HEAD móvel. Rafael autorizou diretamente a implementação nesta sessão; quem implementou não faz sua revisão independente nem merge. Conferir maior código no Console novamente antes do build real.
3. No ambiente que já contém a assinatura, executar o ensaio do runner em disco com endpoint legítimo, mesmo SHA e aparelho autorizado. Não substituir a instalação Play existente por debug se houver conflito de assinatura.
4. Obter recibo/aceite do mesmo APK/SHA antes da fase Final. O R7 valida uma amostra de motor/UI, mas possui pacote, assinatura e acervo offline de laboratório; não equivale ao ensaio de release comercial.
5. Gerar AAB assinado e auditar com certificado anterior: hash/tamanho, pacote/versão, ausência de controles debug, endpoint, chave pública Billing legítima, R8/mapping, permissões, catálogo e três documentos legais. O auditor existente compara a versão da fonte e precisa de maior código comprovado. Manter receipt e limitações, sem transmitir senhas/chaves.
6. Validar candidato pela Play após autorização de upload/faixa; repetir compra/restauração e conferir confirmação dos pedidos. Testes já feitos no 8 são histórico, não aceite automático do novo binário.

## Dependências concretas atuais

- Configuração privada de release não encontrada nas worktrees locais conferidas. Não é uma solicitação de envio da chave; a finalização deve ocorrer no ambiente onde ela já existe.
- Novo alvo/versionamento preparados nesta branch, ainda sujeitos a revisão independente/integração. Não executar Final nem fabricar aceite.
- Este processo Windows não conseguiu criar symlinks (preflight e fixture PowerShell); nenhuma política foi alterada. A fixture Java tem comparação textual de caminho incompatível com escapes Properties no Windows. Registrar essas limitações sem apresentar a suíte local inteira como aprovada.
- Android 14+ físico e medidas de bateria/memória continuam pendentes; não exigir ação do Rafael enquanto está trabalhando.
- Antes de produção: decidir países e oferta, conciliar identidade comercial/documentos/declarações com o candidato, revisar o lançamento concreto e obter autorização de envio/publicação. A4 do teste adulto continua concluído no seu escopo; ampliação 13+ é tarefa própria.
