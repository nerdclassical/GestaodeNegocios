# Construção, Código Limpo e Refatoração — Gestão de Negócios (Capítulo 10)

## 1. Objetivo da Fase de Construção (Pós-Review do Encontro 9)

Após a consolidação da modelagem (`PROJETO.md`), da arquitetura em camadas (`ARQUITETURA.md`) e do plano de verificação (`TESTES.md`), o Capítulo 10 materializa a **construção da primeira fatia vertical do MVP** (**Registrar venda à vista com atualização automática de estoque**) seguindo práticas de **Código Limpo (Clean Code)**, **tratamento explícito de exceções** e **refatoração incremental**.

## 2. Estrutura de Implementação (Java 21 + Spring Boot 3)

```text
src/
├── main/
│   ├── java/br/uft/gestaodenegocios/
│   │   ├── GestaoDeNegociosApplication.java
│   │   ├── controller/
│   │   │   ├── ProdutoController.java
│   │   │   └── VendaController.java
│   │   ├── domain/
│   │   │   ├── Produto.java
│   │   │   ├── Venda.java
│   │   │   ├── ItemVenda.java
│   │   │   └── StatusVenda.java
│   │   ├── dto/
│   │   │   ├── NovoProdutoDTO.java
│   │   │   ├── ItemCarrinhoDTO.java
│   │   │   └── ConfirmarVendaDTO.java
│   │   ├── exception/
│   │   │   ├── NegocioException.java
│   │   │   ├── EstoqueInsuficienteException.java
│   │   │   ├── CarrinhoVazioException.java
│   │   │   └── ProdutoInativoException.java
│   │   ├── repository/
│   │   │   ├── ProdutoRepository.java
│   │   │   └── VendaRepository.java
│   │   └── service/
│   │       ├── ProdutoService.java
│   │       ├── EstoqueService.java
│   │       └── VendaService.java
│   └── resources/
│       ├── application.properties
│       └── db/migration/
│           └── V1__create_initial_schema.sql
└── test/
    └── java/br/uft/gestaodenegocios/
        ├── domain/VendaDomainTest.java
        └── service/
            ├── ProdutoServiceTest.java
            └── VendaServiceTest.java
```

## 3. Princípios de Código Limpo e Boas Práticas Aplicadas

| Princípio / Prática | Aplicação no Código do MVP | Benefício Obtido |
|---|---|---|
| **Nomes Reveladores de Intenção** | Métodos como `debitarEstoque()`, `adicionarItem()`, `confirmarVenda()` e `recalcularTotal()` | Dispensa comentários redundantes e reflete diretamente o glossário do domínio (`REQUISITOS.md`). |
| **Funções Pequenas e de Responsabilidade Única (SRP)** | Separação entre validação de disponibilidade (`EstoqueService`) e orquestração do fechamento da venda (`VendaService`). | Facilita testes unitários isolados e reduz acoplamento. |
| **Domínio Rico vs. Modelo Anêmico** | As invariantes de `RN-01` (soma dos subtotais), `RN-02` (preço × quantidade) e `RN-03` (estoque não negativo) são protegidas dentro de `Venda`, `ItemVenda` e `Produto`. | Impede que objetos entrem em estado inválido em memória. |
| **Fail-Fast e Exceções de Domínio** | Lançamento imediato de `EstoqueInsuficienteException`, `CarrinhoVazioException` e `ProdutoInativoException`. | Evita gravações parciais e garante mensagens claras para a interface Thymeleaf. |
| **Imutabilidade Monetária** | Uso estrito de `BigDecimal` com escala definida (`RoundingMode.HALF_UP`) em vez de `double`/`float`. | Elimina erros de arredondamento de ponto flutuante em cálculos financeiros. |

## 4. Registro de Refatorações Realizadas (Catálogo de Fowler)

Durante a implementação das iterações `I1` a `I4`, foram identificados *code smells* iniciais e aplicadas as seguintes refatorações seguras (apoiadas pelos testes `CT-01` a `CT-09`):

1. **Move Method (Mover Método — Cálculo de Subtotal e Total):**
   - *Antes:* O cálculo do total da venda estava previsto para ocorrer dentro de um loop no `VendaService`.
   - *Depois:* O cálculo foi movido para `ItemVenda.getSubtotal()` e `Venda.recalcularTotal()` (Padrão GRASP *Information Expert*), atendendo a `RNF-05` e `RNF-07`.
2. **Extract Method (Extrair Método — Validação de Produto Ativo e Estoque):**
   - *Antes:* `VendaService.confirmarVenda()` continha condicionais aninhadas verificando se o carrinho estava vazio, se o produto estava ativo e se havia saldo em estoque.
   - *Depois:* A verificação e baixa de saldo foram extraídas para `Produto.debitarEstoque(int quantidade)` e coordenadas por `EstoqueService.validarEBaixarEstoque()`, reduzindo a complexidade ciclomática.
3. **Replace Magic String with Enum (Substituir Código Mágico por Enum):**
   - *Antes:* O status da venda era representado por `String` (`"RASCUNHO"`, `"CONFIRMADA"`, `"CANCELADA"`).
   - *Depois:* Criado o enum `StatusVenda`, prevenindo erros de digitação em tempo de compilação.
