# Operação e Implantação — Gestão de Negócios (Capítulo 14)

Este documento descreve como colocar, manter, monitorar e recuperar o sistema **Gestão de Negócios** no ar para alguém que não participou do desenvolvimento.

## 1. Onde Roda e Responsáveis

- **Ambiente de Demonstração Online (Nuvem — GitHub Pages):** `https://nerdclassical.github.io/GestaodeNegocios/` (artefato estático interativo em `docs/index.html`, sem credenciais).
- **Ambiente de Aplicação Backend (Local / PaaS / GitHub Codespaces):** Processo único Java 21 LTS + Spring Boot 3.3.5 (Decisão `A-10`: monólito modular com entrega contínua controlada por tag no `main`).
- **Banco de Dados:**
  - Perfil padrão (desenvolvimento/demo rápida): **H2 em memória** (zero-configuração).
  - Perfil `postgres` (homologação/produção): **PostgreSQL 16** gerenciado ou container Docker (`docker-compose.yml`) com migrações **Flyway** (`V1` e `V2`).
- **Responsáveis pelos Alertas e Operação:** Dheimerson Sousa Leal (titular) e Dhiogo Carneiro (substituto).

## 2. Variáveis de Ambiente (Configuração Fora do Código)

O código não pergunta em qual ambiente está; ele lê variáveis independentes (modelo Twelve-Factor, Capítulo 14). Nenhum valor real entra no Git (`.env` está no `.gitignore`; referência em `.env.example`):

| Variável | Função | Desenvolvimento | Produção / Homologação |
|---|---|---|---|
| `VERSAO` | Tag exibida em `GET /saude` | `v1.0.0-dev` | Tag anotada implantada (ex.: `v1.0.0`) |
| `PORT` | Porta HTTP do servidor | `8080` | Definida pelo provedor |
| `POSTGRES_DB` | Nome do banco PostgreSQL | `gestao_negocios` | Banco gerenciado no provedor |
| `POSTGRES_USER` | Usuário JDBC (privilégio mínimo) | `gestao_user` | Configurado no provedor |
| `POSTGRES_PASSWORD` | Senha JDBC (**segredo**) | Definida no `.env` local | Cofre de segredos do provedor |
| `NIVEL_DO_REGISTRO` | Nível de log (`DEBUG`, `INFO`, `WARN`) | `DEBUG` ou `INFO` | `INFO` |

## 3. Procedimento de Implantação (Entrega Contínua Controlada — Decisão A-11)

1. Conferir que o workflow `.github/workflows/ci.yml` está **verde** no commit alvo do `main` (estilo, testes unitários, contrato, segurança e integração).
2. Criar cópia de segurança (*backup*) do banco PostgreSQL antes de qualquer migração:
   ```bash
   docker exec gestao_negocios_db pg_dump -U "$POSTGRES_USER" "$POSTGRES_DB" > backup_$(date +%Y%m%d_%H%M).sql
   ```
3. Atualizar a variável `VERSAO` com a tag anotada (ex.: `v1.0.0`) e implantar o artefato da tag:
   ```bash
   git checkout v1.0.0
   mvn -B clean package -DskipTests
   VERSAO=v1.0.0 java -jar target/gestao-de-negocios-1.0.0.jar --spring.profiles.active=postgres
   ```
   *(O Flyway aplica automaticamente as migrações pendentes `V1` e `V2` na subida.)*
4. **Verificação pós-implantação (obrigatória):**
   - Chamar `GET /saude` e confirmar `200 OK` com `{"situacao": "ok", "versao": "v1.0.0"}`.
   - Executar o percurso curto: login → listar produtos → registrar venda sintética → confirmar baixa de estoque → cancelar venda no histórico.
5. Registrar tag, data e responsável no histórico de implantações ao final deste arquivo.

## 4. Procedimento de Retorno à Versão Anterior (Rollback)

1. Se `GET /saude` responder `503` ou o percurso curto falhar, interromper o processo novo e subir a tag anterior (ex.: `v0.7.0`) mantendo `VERSAO=v0.7.0`.
2. **Atenção às migrações:** As migrações `V1` e `V2` foram desenhadas de forma **aditiva e idempotente** (adicionam colunas com valores padrão sem apagar colunas existentes), permitindo que a versão anterior continue operando sobre o banco sem erro. Caso uma versão futura altere dados de forma incompatível, restaurar o backup gerado no passo 2 antes de subir a tag anterior.

## 5. Registro de Eventos (`stdout`) e Monitoramento

- **Saída Padrão:** Os logs são escritos em `stdout` no formato `YYYY-MM-DD HH:mm:ss LEVEL logger mensagem` via SLF4J/Logback.
- **Eventos Registrados:**
  - `INFO`: confirmação de venda (`vendaId`, `operador`, `valorTotal`), cancelamento com estorno, cadastro de produto.
  - `WARNING`: recusas por regra de negócio (`estoque_insuficiente`, `carrinho_vazio`, `desconto_invalido`) ou acesso negado (`401`/`403`).
  - `ERROR`: indisponibilidade de banco em `/saude` ou falha inesperada tratada pelo handler de falha segura.
- **Monitoramento:** Chamada periódica (a cada 5 min) em `GET /saude`. Resposta diferente de `200` ou timeout > 3s gera alerta para o titular.

## 6. Cópia de Segurança, Restauração e Encerramento Seguro (Capítulo 16)

- **Frequência de Backup:** Diária em horário de baixa movimentação (02h00) + backup manual antes de toda implantação com migração.
- **Teste de Restauração:** Restaurar o arquivo `.sql` em banco PostgreSQL de homologação e conferir `GET /saude` + contagem de vendas.
- **Destino Pós-Disciplina (Capítulo 16):** Como o sistema opera em demonstração acadêmica com dados sintéticos, após a Review Final as credenciais de teste são revogadas e o repositório permanece publicado com a tag `v1.0.0` e o GitHub Pages ativo como portfólio técnico (sem dados pessoais reais).

## 7. Histórico de Implantações

| Data | Versão (Tag) | Ambiente | Responsável | Resultado (`/saude` + Percurso Curto) |
|---|---|---|---|---|
| 2026-11-11 | `v0.3.0` | Local / Docker | Dheimerson Sousa Leal | Aprovado (CI verde, Flyway V1) |
| 2026-11-27 | `v1.0.0` | Local (H2/Postgres) + GitHub Pages | Dheimerson Sousa Leal | Aprovado (`/saude` = `v1.0.0`, percurso curto OK) |
