# Manutenção, Evolução e Dívida Técnica — Gestão de Negócios (Capítulos 10 e 15)

## 1. Categorias de Manutenção (ISO/IEC 14764)

| Categoria | Objetivo | Exemplos no Projeto |
|---|---|---|
| **Corretiva** | Corrigir defeitos observados em operação ou testes | Corrigir formatação de moeda ou mensagem de recusa divergente do contrato |
| **Adaptativa** | Adaptar o sistema a mudanças de ambiente, framework ou norma | Atualização de versão do Spring Boot 3.x / PostgreSQL ou alteração de limite fiscal |
| **Perfectiva** | Melhorar usabilidade/desempenho ou entregar nova funcionalidade | Evolução do Cap. 15 (Política de Desconto por perfil) e 2ª fatia financeira (`HU-05` a `HU-07`) |
| **Preventiva** | Refatorar estrutura interna para reduzir dívida técnica sem mudar comportamento | Extração de `PoliticaDesconto` antes da mudança e adoção futura de `Pageable` (`DT-03`) |

## 2. Gestão de Dívida Técnica — 5 Campos Obrigatórios (Capítulos 10 e 15)

| ID | Dívida Técnica | Origem | Custo de Carregar | Custo de Pagar | Gatilho | Status / Custo Medido |
|---|---|---|---|---|---|---|
| **DT-01** | Cálculo de subtotal/total duplicado no protótipo estático antes do backend | Pressa inicial da prototipação (I2) | 1 pt a cada mudança de regra de preço/desconto | 2 pts | Antes de introduzir regra de desconto (Cap. 15) | **Paga na I4/Cap. 15** (custo medido: 2 pts — regra centralizada em `Venda` e `PoliticaDesconto`) |
| **DT-02** | Renderização puramente Server-Side no carrinho MVC (recarrega página a cada item) | Escolha consciente de simplicidade (Thymeleaf MVP) | 0,5 pt em feedback de usabilidade | 3 pts | Quando o volume de itens por venda no balcão passar de 10 itens | Aberta (aguardando gatilho) |
| **DT-03** | Listagem de vendas sem paginação (`findAllByOrderByDataHoraDesc`) | MVP com base pequena | 1 pt quando base crescer (risco ao `RNF-01`) | 2 pts | Quando o histórico ultrapassar 500 vendas | Aberta (aguardando gatilho) |
| **DT-04** | Ausência de tabela dedicada `historico_preco` ao editar preço (`HU-10`) | Recorte de escopo do MVP | 1 pt ao gerar relatórios de reajuste | 2 pts | Antes de implementar `HU-10` (Editar produto) | Aberta (aguardando gatilho) |

## 3. Evolução Planejada Executada no Capítulo 15 (Política de Desconto por Perfil)

Para demonstrar na prática o ciclo completo do Capítulo 15 sobre o sistema já construído e com dados gravados, executamos uma mudança de **manutenção perfectiva** precedida de **refatoração preventiva**:

- **Mudança:** Permitir desconto percentual em vendas à vista respeitando alçada de perfil (`OPERADOR`: até **10%**; `GESTOR`/`ADMIN`: até **20%**; acima do limite: recusa `422 desconto_invalido`), preservando `subtotal_bruto` e `valor_desconto` no banco.

### 3.1 Análise de Impacto Artefato por Artefato (Tabela 15.3)

| Artefato | O que a mudança afeta | De onde a equipe soube |
|---|---|---|
| `REQUISITOS.md` | Atualiza `RN-01` (total = soma dos subtotais menos desconto autorizado) e registra no Histórico de Mudanças | Rastreabilidade do Cap. 5 |
| `contrato/operacoes.md` e `venda-criada.json` | Acrescenta `subtotalBruto` e `valorDesconto` no retorno de `POST /api/vendas` | Contrato do Cap. 7 |
| `domain/PoliticaDesconto.java` e `Venda.java` | Nova política isolada no domínio (Critério de Parnas / Decisão `D-01`) | `PROJETO.md` e `ARQUITETURA.md` |
| `V2__add_desconto_e_motivo_cancelamento.sql` | Migração aditiva e **idempotente** que adiciona as colunas e atualiza vendas já gravadas (`subtotal_bruto = valor_total`, `valor_desconto = 0.00`) | Modelo de dados do Cap. 6 e Cap. 15 |
| `TESTES.md` e `PoliticaDescontoTest.java` | Novos testes parametrizados de valor limite (`0%`, `10%`, `10.01%`, `20%`, `20.01%`); testes antigos de regressão continuam passando sem alteração | `TESTES.md` do Cap. 12 |
| `OPERACAO.md` | Nota de compatibilidade da migração aditiva `V2` em caso de rollback | Procedimento do Cap. 14 |

### 3.2 Sequência de Refatoração Antes da Mudança (Figura 15.1)
1. **Passo 1 (Refatoração sem mudar comportamento):** Extração de `PoliticaDesconto` devolvendo desconto `0%` por padrão, mantendo toda a suíte `CT-01` a `CT-09` verde sem alterar nenhum teste.
2. **Passo 2 (Mudança de comportamento + Migração de dados):** Implementação das alçadas `10%` / `20%`, criação dos testes de limite (`CT-13`), criação da migração idempotente `V2` e atualização do `CHANGELOG.md` para a entrega `v1.0.0`.
