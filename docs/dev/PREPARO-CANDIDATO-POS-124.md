# Preparo do candidato após PR #124

Preparação documental de 18/12/2026; ainda sem AAB gerado, assinatura ou envio. Fila canônica: TASKS.md, 5.2/5.3 para o novo candidato e 6.5/6.6 para validação. O candidato histórico 8 permanece aceito/distribuído somente no seu escopo anterior.

| Campo | Valor/condição |
| --- | --- |
| Fonte de código | 23dfea2b49258a2c0b6458c17e6ab9e28b3b3117 e conciliação documental da mesma branch; congelar SHA resultante após integração |
| Pacote | com.terra.wallpaper |
| Versão atual da fonte | 1.0.5 / código 8, já utilizado na Play |
| Próxima versão proposta | 1.0.6 / código 9; confirmar maior código novamente antes de gerar; proposta não altera Gradle |
| SDK/Java | minSdk 26, target/compile 36, JDK 17 |
| Acervo de release | https://acervo.terrawallpaper.com.br/ ; 69 cenários/358 artes, 9 nativas; não usar bucket de teste ou seeds do laboratório no release |
| Assinatura/Billing | Reutilizar configuração privada legítima e certificado de upload anterior, sem gerar/copiar chave ou expor licença |
| Receitas existentes | scripts/candidate/run-final-candidate.ps1, scripts/candidate/README.md e scripts/auditar_aab_play.py |

## Ordem de execução

1. Integrar #124 somente após revisão e CI obrigatória do commit final; alterações locais de outras worktrees preservadas.
2. Atualizar explicitamente versão/código e o alvo congelado do runner. O runner atual aponta e82a0c6/versão 1.0.5/código 8; não serve como está para esta entrega e não deve receber HEAD móvel como contorno. Pelo AGENTS.md, implementação do novo alvo/versionamento é da dev designada; revisão e integração são da lead. Sem dev identificada nesta atividade, deixar esta dependência concreta registrada, sem executora oculta.
3. No ambiente que já contém a assinatura, executar o ensaio do runner em disco com endpoint legítimo, mesmo SHA e aparelho autorizado. Não substituir a instalação Play existente por debug se houver conflito de assinatura.
4. Obter recibo/aceite do mesmo APK/SHA antes da fase Final. O R7 valida uma amostra de motor/UI, mas possui pacote, assinatura e acervo offline de laboratório; não equivale ao ensaio de release comercial.
5. Gerar AAB assinado e auditar com certificado anterior: hash/tamanho, pacote/versão, ausência de controles debug, endpoint, chave pública Billing legítima, R8/mapping, permissões, catálogo e três documentos legais. O auditor existente compara a versão da fonte e precisa de maior código comprovado. Manter receipt e limitações, sem transmitir senhas/chaves.
6. Validar candidato pela Play após autorização de upload/faixa; repetir compra/restauração e conferir confirmação dos pedidos. Testes já feitos no 8 são histórico, não aceite automático do novo binário.

## Dependências concretas atuais

- Configuração privada de release não encontrada nas worktrees locais conferidas. Não é uma solicitação de envio da chave; a finalização deve ocorrer no ambiente onde ela já existe.
- Alvo do runner e versão ainda antigos. Não executar Final nem fabricar aceite.
- Android 14+ físico e medidas de bateria/memória continuam pendentes; não exigir ação do Rafael enquanto está trabalhando.
- Antes de produção: decidir países e oferta, conciliar identidade comercial/documentos/declarações com o candidato, revisar o lançamento concreto e obter autorização de envio/publicação. A4 do teste adulto continua concluído no seu escopo; ampliação 13+ é tarefa própria.
