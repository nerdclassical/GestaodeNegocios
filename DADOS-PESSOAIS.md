# Inventário de Dados Pessoais e Privacidade (LGPD) — Gestão de Negócios (Capítulo 13)

Este inventário cumpre o princípio da **responsabilização e prestação de contas** da **Lei Geral de Proteção de Dados Pessoais (LGPD — Lei nº 13.709/2018, art. 6º)** e orienta decisões de projeto pela **finalidade** e **necessidade** (coletar menos).

## 1. Papéis na LGPD (art. 5º)

- **Titulares:** Operadores do estabelecimento e clientes eventualmente identificados em uma venda.
- **Controlador:** O proprietário/gestor do pequeno negócio que adotar o sistema.
- **Operador:** A equipe responsável pela hospedagem e manutenção técnica (em ambiente acadêmico, o sistema opera exclusivamente com **dados sintéticos**).

## 2. Inventário de Dados Tratados pelo Sistema

| Dado | Categoria (LGPD) | Finalidade | Quem acessa (Política de Acesso) | Onde fica armazenado | Prazo de retenção |
|---|---|---|---|---|---|
| `login` do operador | Dado pessoal | Autenticar e auditar quem registrou ou cancelou cada venda (`CA-02.4`, `HU-09`) | Próprio operador, `GESTOR`, `ADMIN` | Banco (`usuario`, `venda.operador_responsavel`) e logs `INFO`/`WARNING` | Enquanto o vínculo existir + guarda contábil do histórico |
| `senha_hash` (BCrypt) | Credencial técnica | Verificar autenticação sem jamais armazenar senha em texto puro (`RNF-04`) | Apenas serviço de autenticação (nunca exibida nem logada) | Banco (`usuario.senha_hash`) | Enquanto a conta estiver ativa |
| `nome_cliente` na venda | Dado pessoal (opcional) | Identificar comprador quando solicitado no balcão (`HU-05`); padrão: `"Consumidor Final"` | `OPERADOR`, `GESTOR`, `ADMIN` | Banco (`venda.nome_cliente`) | A confirmar com o gestor na adoção real (obrigação fiscal/garantia) |
| `documento` e `telefone` do cliente | Dado pessoal (fora do MVP ativo) | Planejado apenas para contas a receber (`HU-06`, pós-MVP); **não coletado no MVP atual** | Somente quando `HU-06` for ativado | Tabela `cliente` (vazia no MVP) | Coleta adiada pelo princípio da necessidade |
| `data_hora` e `valor_total` da venda | Registro operacional | Compor histórico de vendas e faturamento do negócio (`HU-04`, `RN-05`) | `OPERADOR` (consulta), `GESTOR`, `ADMIN` | Banco (`venda`) | Prazo legal comercial (a confirmar com controlador) |
| Logs de eventos (`stdout`) | Registro operacional | Diagnosticar falhas e auditar recusas (`401`/`403`/falta de estoque) | Responsável pela operação (`OPERACAO.md`) | Fluxo de logs do provedor | Conforme retenção do provedor (padrão 7 a 30 dias) |

## 3. Decisões de Projeto Orientadas à Privacidade

1. **Coleta Mínima (Princípio da Necessidade):** No fluxo de venda à vista (`HU-02`), a identificação do cliente é opcional (`"Consumidor Final"`), evitando coletar CPF ou telefone sem finalidade legal no MVP.
2. **Nenhum Dado Pessoal Sensível:** O sistema não coleta nem armazena nenhum dado sensível (saúde, biometria, religião, filiação política).
3. **Dados Sintéticos no Repositório e em Testes:** Nenhum dado real de pessoa ou cliente entra no `DataInitializer`, nos testes JUnit ou nas atas do repositório.
4. **Logs Seguros:** O registro de eventos (`SLF4J`) grava apenas `vendaId`, `produtoId`, `operador` e código de motivo — **nunca** senhas, tokens, cabeçalhos secretos ou dados pessoais desnecessários.
5. **Política de Acesso Verificada por Testes:** A coluna *"Quem acessa"* corresponde exatamente à classe `PoliticaAcesso.java` e é verificada automaticamente em `PoliticaAcessoTest` e `ApiAcessoSecurityTest` (`401` e `403`).
