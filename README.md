# Gestão de Negócios — Entrega Final v1.0.0 (Capítulos 1 a 16)

[![CI — Build, Testes e Cobertura](https://github.com/nerdclassical/GestaodeNegocios/actions/workflows/ci.yml/badge.svg)](https://github.com/nerdclassical/GestaodeNegocios/actions/workflows/ci.yml)

Sistema web completo desenvolvido na disciplina de **Engenharia de Software (UFT)** para apoiar pequenos negócios no controle de produtos, estoque, vendas à vista, descontos por alçada e histórico rastreável.

---

## Como Rodar o Sistema (3 Modos Disponíveis)

### Modo 1 — Online na Nuvem via GitHub Pages (Sem Instalar Nada)
- Ative em **Settings → Pages → Branch: `main` / Folder: `/docs` → Save**.
- Endereço público: **`https://nerdclassical.github.io/GestaodeNegocios/`** (versão interativa em `docs/index.html`).

### Modo 2 — Backend Java 21 + Spring Boot Local ou GitHub Codespaces (Zero Configuração com H2)
```bash
# 1. Executar toda a suíte (Unidade, Contrato, Segurança 401/403, Saúde e Rollback) + Cobertura JaCoCo
mvn clean test jacoco:report

# 2. Subir o sistema web completo (MVC + API REST + GET /saude)
mvn spring-boot:run
```
- Aplicação Web: **`http://localhost:8080`**
- Verificação de Saúde (Cap. 14): **`http://localhost:8080/saude`** → `{"situacao":"ok","versao":"v1.0.0"}`

### Modo 3 — Produção/Homologação com PostgreSQL 16 + Docker Compose + Flyway
```bash
cp .env.example .env
docker compose up -d
VERSAO=v1.0.0 mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

---

## Documentação de Entrega Conferida Contra a v1.0.0 (Tabela 16.6)

| Documento / Diretório | Responde a | Capítulos |
|---|---|---|
| `README.md` | O que é o sistema, como rodar e onde está cada artefato | Cap. 1 e 16 |
| `DESCOBERTA.md` | Problema, personas, necessidades, escopo do MVP e riscos | Cap. 4 |
| `REQUISITOS.md` | O que o sistema faz, inspeção de requisitos e histórico de mudanças | Cap. 5, 11 e 15 |
| `PROJETO.md`, `diagrams/`, `prototipo/` | Modelo de domínio/dados, Critério de Parnas, 5 diagramas Mermaid e protótipo | Cap. 6 |
| `ARQUITETURA.md` | Camadas, decisões `A-01` a `A-11`, transações e migrações Flyway | Cap. 7, 13 e 14 |
| `contrato/operacoes.md` e `contrato/exemplos/` | O que a API REST promete a partir da `v1.0.0` (incluindo `401`/`403`/`409`/`422`) | Cap. 7, 12, 13 e 15 |
| `TESTES.md` e `src/test/` | Estratégia por nível, casos `CT-01` a `CT-13`, segurança, cobertura e omissões | Cap. 11, 12, 13 e 14 |
| `DADOS-PESSOAIS.md` | Inventário de dados pessoais (LGPD), finalidade, acesso e retenção | Cap. 13 |
| `OPERACAO.md` | Como implantar, voltar versão (rollback), monitorar `/saude` e restaurar backup | Cap. 14 e 16 |
| `MANUTENCAO.md` e `IMPLEMENTACAO.md` | Dívida técnica (5 campos), refatoração, análise de impacto e evolução `V2` | Cap. 10 e 15 |
| `PROCESSO.md`, `ITERACOES.md`, `ROTINA.md`, `CONTRIBUTING.md` | Como a equipe trabalhou, previsão vs. realizado e retrospectiva final | Cap. 2, 3, 8, 9, 10 e 16 |
| `CHANGELOG.md` | O que mudou em cada versão (`v0.1.0` até `v1.0.0`) | Cap. 2 e 15 |

## Integrantes

- Dheimerson Sousa Leal
- Dhiogo Carneiro
