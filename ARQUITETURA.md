# Arquitetura de Aplicação Web — Gestão de Negócios (Capítulos 7, 13 e 14)

## 1. Visão Arquitetural (Monólito Modular em Camadas)

O sistema **Gestão de Negócios** adota um **Monólito Modular em Camadas** sobre **Java 21 LTS + Spring Boot 3.3.5**, servindo tanto páginas web server-side (**Thymeleaf + Bootstrap 5**) quanto uma **API REST JSON** documentada em `contrato/operacoes.md`.

```text
br.uft.gestaodenegocios
├── config/          # Carga inicial sintética (DataInitializer)
├── controller/      # Borda Web MVC (Auth, Dashboard, Produto, Venda) + API REST (ApiProduto, ApiVenda, Saude) + GlobalApiExceptionHandler
├── dto/             # Contratos de entrada/saída (DTOs) sem expor colunas do banco diretamente
├── service/         # Orquestração transacional (ProdutoService, EstoqueService, VendaService)
├── domain/          # Domínio rico + Políticas isoladas (Produto, Venda, ItemVenda, StatusVenda, PoliticaAcesso, PoliticaDesconto)
├── repository/      # Spring Data JPA com consultas parametrizadas (ProdutoRepository, VendaRepository)
└── exception/       # Exceções de domínio explícitas (NegocioException, EstoqueInsuficiente, CarrinhoVazio, ProdutoInativo, AcessoNegado)
```

**Regra de dependência:** Borda (`controller`) $\rightarrow$ Aplicação (`service`) $\rightarrow$ Domínio (`domain`) / Persistência (`repository`). O domínio não depende de HTTP nem de banco, permitindo testes unitários em milissegundos.

## 2. Tabela de Decisões de Arquitetura (A-01 a A-11)

| ID | Decisão | Alternativa Descartada | Motivo | Consequência Aceita |
|---|---|---|---|---|
| **A-01** | Monólito modular em processo único | Microsserviços separados | Equipe de 2 pessoas em 1 semestre; venda + baixa de estoque exigem transação ACID única (`RN-04`) | Toda a aplicação é implantada em conjunto |
| **A-02** | Validação final no backend (API e MVC), nunca só no navegador | Validar estoque/preço apenas em JavaScript | O cliente está nas mãos do usuário (Capítulo 7 e 13) | Uma requisição extra em caso de erro de preenchimento |
| **A-03** | API REST com contrato versionado em `contrato/operacoes.md` e `contrato/exemplos/` | Endpoints ad-hoc sem contrato | Permite testes automatizados de contrato (`ApiVendaContractTest`) e compromisso estável na `v1.0.0` | Toda mudança de campo exige atualizar contrato e testes |
| **A-04** | Transação `@Transactional` + Optimistic Locking (`@Version`) em `Produto` | Atualização sem controle de concorrência | Mitiga risco `R2` (estoque negativo por corrida concorrente) e atende `RNF-03`/`RNF-08` | Operações concorrentes no mesmo produto exigem retentativa |
| **A-05** | Política de acesso no domínio (`PoliticaAcesso`) + ordem `401 -> 404 -> 403 -> 409/422` | Checar apenas se o usuário está logado | Evita escalada de privilégio (OWASP Top 10) e não vaza estado de negócio para quem não tem permissão | `404` antes de `403` revela se um ID existe; aceito por clareza em IDs numéricos sem dado pessoal |
| **A-06** | Armazenamento de arquivos fora do escopo do MVP (sem upload de notas fiscais na v1.0) | Salvar PDFs no banco ou object storage | Evita custo operacional extra de sincronização de backup em dois lugares (Cap. 6 e 14) | Comprovante é gerado dinamicamente a partir dos dados persistidos da venda |
| **A-07** | Consultas exclusivamente parametrizadas via Spring Data JPA | Concatenação manual de SQL | Previne Injeção de SQL (Capítulo 13) | Consultas complexas exigem JPQL parametrizada |
| **A-08** | Handler global de falha segura (`GlobalApiExceptionHandler`) | Expor stack trace padrão do servidor | Evita vazar nomes de tabelas ou consultas internas em erro (`500`/`400`) | Depuração detalhada fica nos logs do servidor (`stdout`) |
| **A-09** | Perfis independentes por variáveis de ambiente (`H2` padrão local; `postgres` + Flyway em produção) | `if (ambiente == "prod")` no código | Segue Twelve-Factor (Capítulo 14) e permite rodar sem configurar nada no PC | Requer manter `V1`/`V2` alinhados às entidades JPA |
| **A-10** | Implantação em nuvem via GitHub Pages (`docs/`) + backend PaaS/Docker/Codespaces | Servidor físico próprio (ponto único de falha) | Custo zero acadêmico, reprodutibilidade e acesso público imediato | Versão Pages usa armazenamento no navegador (declarado na Review Final) |
| **A-11** | Entrega contínua controlada por tag anotada no `main` (não deploy cego a cada commit) | Implantação contínua automática sem janela | Garante backup prévio antes de migrações de banco (`OPERACAO.md`) | Exige execução do roteiro de 5 passos na liberação |

## 3. Esquema Relacional e Migrações Flyway

- `V1__create_initial_schema.sql`: Criação das tabelas `categoria`, `produto`, `usuario`, `cliente`, `venda` e `item_venda` com constraints `CHECK (preco > 0)` e `CHECK (quantidade_estoque >= 0)`.
- `V2__add_desconto_e_motivo_cancelamento.sql` (Capítulo 15): Migração aditiva e idempotente que adiciona `subtotal_bruto`, `valor_desconto` e `motivo_cancelamento` à tabela `venda` e preenche registros já gravados de forma segura.
