# Contrato da API REST — Gestão de Negócios (v1.0.0)

Este contrato define a interface pública da API a partir da versão **v1.0.0** (Capítulos 7, 12, 13, 14 e 15).
Qualquer alteração incompatível (como renomear ou remover um campo de resposta) exige a versão `v2.0.0`.

## Convenções Gerais

- **Formato:** `application/json` (UTF-8), datas em ISO-8601 com fuso de Brasília (`-03:00`).
- **Autenticação na API:** Cabeçalho `X-Usuario-Login` e `X-Usuario-Papel` (`OPERADOR`, `GESTOR`, `ADMIN`) injetados pela camada de identificação (em ambiente acadêmico com dados sintéticos, conforme declarado na Review Final).
- **Ordem fixa das conferências (Capítulo 13):**
  1. **Identificação** (`401 nao_identificado`)
  2. **Existência do recurso** (`404 recurso_inexistente`)
  3. **Permissão / Autorização** (`403 sem_permissao`)
  4. **Regras de negócio e validação** (`409` / `422`)

---

### GET /saude
- **Origem:** Capítulo 14 (Implantação e Operação)
- **Quem chama:** Monitoramento externo e verificação pós-implantação (não exige autenticação, não expõe dados pessoais)
- **Sucesso:** `200 OK` (`exemplos/saude-ok.json`)
- **Falhas:**
  - `503 banco_indisponivel`: banco de dados não responde (`exemplos/erro-banco-indisponivel.json`)

---

### GET /api/produtos
- **Origem:** HU-01, HU-03, CA-03.1
- **Conferências:** identificação -> permissão (`podeConsultarEstoque`)
- **Sucesso:** `200 OK`, lista de produtos ativos e saldos (`exemplos/produtos-lista.json`)
- **Falhas:**
  - `401 nao_identificado` (`exemplos/erro-nao-identificado.json`)

---

### POST /api/produtos
- **Origem:** HU-01, CA-01.1, CA-01.2
- **Conferências:** identificação -> permissão (`podeGerenciarProduto`: apenas `GESTOR` ou `ADMIN`) -> validação de preço (`> 0`) e estoque (`>= 0`)
- **Sucesso:** `201 Created` (`exemplos/produto-criado.json`)
- **Falhas:**
  - `401 nao_identificado`
  - `403 sem_permissao` (`exemplos/erro-sem-permissao.json`)
  - `422 dados_invalidos`: nome vazio, preço `<= 0` ou estoque `< 0` (`exemplos/erro-dados-invalidos.json`)

---

### POST /api/vendas
- **Origem:** HU-02, UC-01, CA-02.1 a CA-02.4, RN-01 a RN-06, Capítulo 15 (regra de desconto)
- **Conferências:** identificação -> existência dos produtos -> permissão (`podeRegistrarVenda`: `OPERADOR`, `GESTOR` ou `ADMIN`) -> regras de carrinho, produto ativo e estoque
- **Entrada:** JSON com `nomeCliente`, `itens` (`[{ "produtoId": 1, "quantidade": 2 }]`) e opcional `percentualDesconto` (0 a 10% para `OPERADOR`, até 20% para `GESTOR`)
- **Sucesso:** `201 Created` (`exemplos/venda-criada.json`)
- **Falhas:**
  - `401 nao_identificado`
  - `404 produto_inexistente`
  - `403 sem_permissao`
  - `409 estoque_insuficiente` (`exemplos/erro-estoque-insuficiente.json`)
  - `422 carrinho_vazio` ou `produto_inativo` ou `desconto_invalido` (`exemplos/erro-dados-invalidos.json`)

---

### POST /api/vendas/{id}/cancelar
- **Origem:** HU-11, RN-05 (preservação do histórico + estorno atômico de estoque)
- **Conferências:** identificação -> existência da venda (`404`) -> permissão (`podeCancelarVenda`: apenas `GESTOR` ou `ADMIN`, `403`) -> regra de estado (`409` se já cancelada)
- **Sucesso:** `200 OK` (`exemplos/venda-cancelada.json`)
- **Falhas:**
  - `401 nao_identificado`
  - `404 venda_inexistente`
  - `403 sem_permissao`
  - `409 venda_ja_cancelada`
