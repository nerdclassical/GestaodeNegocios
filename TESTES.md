# Estratégia de Verificação, Validação e Testes — Gestão de Negócios (Capítulos 8, 11, 12, 13 e 14)

## 1. Estratégia por Nível (Modelo V — Capítulo 11)

| Nível | O que se testa | Quem escreve | Quando executa |
|---|---|---|---|
| **Unidade** | Regras de domínio (`Produto`, `Venda`, `ItemVenda`, `PoliticaAcesso`, `PoliticaDesconto`) e serviços com Mockito, sem banco nem servidor | Quem implementou | A cada commit local e no GitHub Actions (`mvn test`) |
| **Integração** | Contrato da API REST (`contrato/exemplos/*.json`), respostas `401`/`403`/`404`/`409`/`422`, `GET /saude` (`200`/`503`) e transação atômica com rollback real no banco (`CT-09`) | Equipe | A cada PR no GitHub Actions (`mvn test`) |
| **Sistema** | Percurso curto ponta a ponta (login → produto → venda → baixa estoque → cancelamento) na build da tag `v1.0.0` | Quem não implementou a tela | Antes da Review e após cada implantação (`OPERACAO.md`) |
| **Aceitação / Utilidade** | Conferência dos critérios `CA-01.1` a `CA-03.2` e teste de utilidade com usuário externo à equipe | Equipe + avaliador | Ao fim da iteração / Review Final |

## 2. Execução Local, Cobertura e Integração Contínua (Capítulo 12)

- **Executar toda a suíte + relatório de cobertura JaCoCo:** `mvn clean test jacoco:report`
  *(Relatório HTML gerado em `target/site/jacoco/index.html`; usado como mapa de linhas não executadas, não como meta artificial).*
- **Integração Contínua:** `.github/workflows/ci.yml` executa compilação, testes unitários/integração/contrato/segurança e geração de cobertura em **Java 21** a cada `push` e `pull_request` no `main`.
- **Auditoria de Dependências (Capítulo 13):** `.github/workflows/auditoria-dependencias.yml` roda em verificação separada (semanal e por PR) verificando vulnerabilidades conhecidas no `pom.xml`; alertas novos viram issue com prazo de 7 dias.
- **Ambiente de Teste e Dados Sintéticos:** Banco H2 em memória recriado limpo a cada execução (`@SpringBootTest`), usando exclusivamente dados sintéticos (nenhum dado real de pessoa).

## 3. Matriz de Casos de Teste e Onde São Verificados

| ID | Critério / Regra | Técnica (Partição / Valor Limite) | Verificado Automaticamente Por |
|---|---|---|---|
| **CT-01** | `HU-01` / `CA-01.1` | Partição válida (preço `> 0`, estoque `>= 0`) | `ProdutoServiceTest` + `ApiVendaContractTest` (`201`) |
| **CT-02** | `HU-01` / `CA-01.2` | Valor limite (preço `0.00` e `-10.00`) | `ProdutoServiceTest` + `ApiVendaContractTest` (`422`) |
| **CT-03** | `RN-01` / `RN-02` | Cálculo de subtotais e total em `BigDecimal` | `VendaDomainTest` |
| **CT-04** | `HU-02` / `CA-02.1` / `RN-04` | Venda válida com baixa exata de estoque | `VendaServiceTest` + `ApiVendaContractTest` (`201`) |
| **CT-05** | `HU-02` / `CA-02.2` / `RN-03` | Valor limite (solicitado = estoque + 1) | `VendaServiceTest` + `ApiVendaContractTest` (`409 estoque_insuficiente`) |
| **CT-06** | `HU-02` / `CA-02.3` | Partição vazia (0 itens no carrinho) | `VendaServiceTest` + `ApiVendaContractTest` (`422`) |
| **CT-07** | `RN-06` | Produto com `ativo = false` | `VendaServiceTest` |
| **CT-08** | `RN-05` / `HU-11` | Cancelamento com estorno preservando histórico | `VendaServiceTest` + `VendaIntegrationTest` |
| **CT-09** | `RNF-03` / `RN-04` | Falha no 2º item do carrinho forçando rollback real | `VendaIntegrationTest` (`@SpringBootTest`) |
| **CT-10** | Cap. 13 (Política de Acesso) | Matriz de papéis (`OPERADOR`, `GESTOR`, `ADMIN`, `null`) | `PoliticaAcessoTest` (unidade parametrizado) + `ApiAcessoSecurityTest` (`401`/`403` e ordem antes de `409`) |
| **CT-11** | Cap. 13 (Entrada não confiável) | String com aspas/SQL injection (`' OR '1'='1`) | `ApiAcessoSecurityTest` (consulta parametrizada intacta) |
| **CT-12** | Cap. 14 (`GET /saude`) | Banco respondendo (`200` + `v1.0.0`) e dublê fora do ar (`503`) | `SaudeControllerTest` |
| **CT-13** | Cap. 15 (Evolução Desconto) | Valores limite (`0%`, `10%`, `10.01%`, `20%`, `20.01%`) | `PoliticaDescontoTest` (parametrizado) |

## 4. Verificações de Segurança (Capítulo 13)

- **Controle de acesso:** `PoliticaAcessoTest` e `ApiAcessoSecurityTest` (`401` e `403` por operação) na suíte principal.
- **Dependências:** Workflow separado `.github/workflows/auditoria-dependencias.yml`.
- **Segredos:** Histórico conferido com `git log`, `.env` ignorado e `.env.example` contendo apenas valores fictícios.

## 5. Omissões Deliberadas e Fora da Automação (Capítulo 11 e 13)

| Fica de fora | Motivo | Risco aceito |
|---|---|---|
| Testes automatizados de navegador (Selenium/Playwright) | Alto custo de manutenção e fragilidade a mudanças de layout no prazo do semestre | Quebra puramente visual é conferida no percurso manual pré-entrega |
| Medição automatizada de `RNF-01` (< 3s) no CI | Tempo em runner de nuvem varia conforme carga externa | Verificação manual na máquina/homologação + ausência de consultas N+1 |
| Testes de invasão além de acesso (`401`/`403`), SQL injection, segredos e dependências | Testes funcionais não provam resistência a ataques avançados (tema de Segurança no 7º período) | Vulnerabilidades avançadas fora desses 4 controles podem não ser detectadas |

## 6. Critério de Saída (Build `v1.0.0`)

Suíte automatizada verde no `main` (`mvn clean test`), percurso curto manual executado na tag `v1.0.0` com `GET /saude` respondendo `v1.0.0`, e nenhum defeito `major` aberto.
