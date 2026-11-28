# Registro de Iterações, Previsão e Retrospectiva — Gestão de Negócios (Capítulos 8, 9 e 16)

## 1. Planejamento e Execução das Iterações (I1 a I4)

Capacidade estimada da equipe (2 integrantes): **6 pontos por iteração** (com reserva de 1 a 2 pontos a partir da I3 para dívida técnica e qualidade).

| Iteração | Período | Meta da Iteração | Itens Planejados / Entregues | Pontos Entregues |
|---|---|---|---|---:|
| **I1** | 12/10 a 19/10/2026 | Catálogo, Estoque e Configuração | `HU-01` (Cadastro de Produto), `HU-09` (Acesso), `CONTRIBUTING.md`, `.gitignore` | 2 |
| **I2** | 19/10 a 26/10/2026 | Carrinho, Modelagem e Protótipo | `HU-02` (parte carrinho/totais), 5 diagramas Mermaid, 5 telas HTML protótipo | 1 |
| **I3** | 26/10 a 05/11/2026 | Fechamento de Venda, Arquitetura e Testes | `HU-02` (fechamento atômico), `HU-03` (consulta estoque), `ARQUITETURA.md`, `TESTES.md` | 2 |
| **I4** | 05/11 a 27/11/2026 | Construção Completa, Segurança, Operação e Evolução | `HU-04` (Histórico), `HU-08` (Dashboard), `HU-11` (Cancelamento com estorno), API REST + `401`/`403`, `/saude`, Evolução Cap. 15 (Política de Desconto + Migração V2) | 4 |

## 2. Comparação Escopo Previsto vs. Realizado (Tabela 16.4 — Review Final)

| Origem do Trabalho | Pontos | Itens |
|---|---:|---|
| Backlog do MVP entregue (`I1`–`I4`) | 6 | `HU-01`, `HU-02`, `HU-03`, `HU-04`, `HU-08`, `HU-09` |
| Item extra entregue (bônus de integridade) | 1 | `HU-11` (Cancelar venda com estorno sem exclusão física — `RN-05`) |
| Evolução planejada do Capítulo 15 | 2 | Política de Desconto por perfil (`PoliticaDesconto`) + Migração idempotente `V2` |
| Pagamento de Dívida Técnica e Qualidade (Caps. 10, 13, 14) | 3 | Remoção de lógica da tela, API REST com `401`/`403`, `GET /saude`, JaCoCo e auditoria |
| **Total entregue no semestre** | **12** | **100% da fatia vertical do MVP + Capítulos 10 a 16** |
| Backlog fora desta versão (Pós-MVP) | 5 itens | `HU-05` (Cadastro completo de cliente), `HU-06` (Contas a receber), `HU-07` (Despesas), `HU-10` (Histórico de preços), `HU-12` (Relatórios financeiros) |

## 3. Avaliação do Produto Contra os Requisitos (Tabela 16.3 — Review Final)

| Item | Status da Evidência | Aceitação | Evidência Verificável |
|---|---|---|---|
| `HU-01` / `CA-01.1`–`01.3` (Cadastrar produto) | Atendido | Aceito | `ProdutoServiceTest` (`CT-01`, `CT-02`) + `ApiVendaContractTest` + Demo passo 2 |
| `HU-02` / `CA-02.1`–`02.4` (Registrar venda à vista) | Atendido | Aceito | `VendaDomainTest`, `VendaServiceTest` (`CT-03`–`06`), `VendaIntegrationTest` (`CT-09`) + Demo passos 3–4 |
| `HU-03` / `CA-03.1`–`03.2` (Consultar estoque atualizado) | Atendido | Aceito | Dashboard MVC + `GET /api/produtos` + atualização imediata pós-venda |
| `HU-04` / `HU-11` / `RN-05` (Histórico e Cancelamento) | Atendido | Aceito | `VendaServiceTest` (`CT-08`), `VendaIntegrationTest`, tela Histórico + Demo passo 5 |
| `HU-09` / Política de Acesso (`401`/`403`) | Atendido (com ressalva) | Aceito com ressalva | `PoliticaAcessoTest` + `ApiAcessoSecurityTest`; autenticação simplificada com usuários sintéticos para uso acadêmico (declarado) |
| Evolução Cap. 15 (`PoliticaDesconto` + Migração `V2`) | Atendido | Aceito | `PoliticaDescontoTest` (valores limite 0%, 10%, 10.01%, 20%, 20.01%) + `V2__add_desconto_e_motivo_cancelamento.sql` |
| `RNF-03` / `RNF-08` (Atomicidade e bloqueio de estoque negativo) | Atendido | Aceito | `VendaIntegrationTest` (`CT-09`) + constraint SQL `CHECK (quantidade_estoque >= 0)` |
| `HU-05`, `HU-06`, `HU-07`, `HU-10`, `HU-12` (Financeiro/Pós-MVP) | Não iniciado | Não avaliado | Planejado conscientemente para a 2ª fatia vertical (`DESCOBERTA.md` e `MANUTENCAO.md`) |

## 4. Retrospectiva Final — Planejado vs. Praticado (Tabela 16.5 — Capítulo 16)

| Regra do `PROCESSO.md` | O que o Histórico Mostra | Fonte do Dado | Conclusão / Lição Aprendida |
|---|---|---|---|
| Iterações semanais com metas fechadas | 4 iterações executadas de outubro a novembro até o fechamento da `v1.0.0` | `ITERACOES.md` e Planilha `v5` (Burndown zerado) | A cadência curta impediu acúmulo no fim do semestre |
| Conventional Commits e versões marcadas | Entregas marcadas em `v0.1.0`, `v0.2.0`, `v0.3.0` e `v1.0.0` | `CHANGELOG.md` e histórico do GitHub | O histórico ficou legível para a análise de impacto do Cap. 15 |
| Definição de pronto com testes e CI verde | Suíte automatizada (unidade, contrato, segurança e saúde) + JaCoCo no GitHub Actions | `.github/workflows/ci.yml` e `TESTES.md` | A suíte deu segurança para refatorar e evoluir no Cap. 15 sem regressão |
| Validação com usuário real (`[VALIDAR]`) | Campos marcados explicitamente como hipóteses/dados sintéticos enquanto pendente sessão externa | `DESCOBERTA.md` e `DADOS-PESSOAIS.md` | Declarar honestamente o que é simulado evita confundir suposição com evidência |
| Equipe reduzida (saída de ex-integrante) | Reorganização formal da equipe para 2 integrantes sem perda do escopo do MVP | `README.md` e `CHANGELOG.md` | O recorte em fatia vertical protegeu o prazo mesmo com menos pessoas |
