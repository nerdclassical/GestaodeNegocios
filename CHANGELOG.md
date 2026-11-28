# Changelog

Todas as mudanças relevantes deste projeto são documentadas neste arquivo no formato *Keep a Changelog*.

## [1.0.0] - 2026-11-27
### Adicionado
- Contrato oficial da API REST em `contrato/operacoes.md` com exemplos JSON em `contrato/exemplos/` e testes automatizados de contrato (`ApiContratoESegurancaTest`).
- Política de acesso centralizada no domínio (`PoliticaAcesso`) com diferenciação de papéis (`OPERADOR`, `GESTOR`, `ADMIN`), respostas `401`/`403` e testes unitários/API (`CT-10` e `CT-11`).
- Verificação de saúde `GET /saude` (`SaudeController`) informando a versão implantada e status `503` em caso de falha de banco (`CT-12`), acompanhada de logs estruturados em `stdout` (SLF4J) e manual `OPERACAO.md`.
- Inventário de dados pessoais conforme LGPD em `DADOS-PESSOAIS.md` e auditoria separada de dependências em `.github/workflows/auditoria-dependencias.yml`.
- Relatório de cobertura JaCoCo integrado ao `pom.xml` e ao workflow `.github/workflows/ci.yml`, além de `.github/pull_request_template.md`.
- Evolução planejada (Capítulo 15): política de desconto por alçada (`PoliticaDesconto`: até 10% para `OPERADOR`, até 20% para `GESTOR`/`ADMIN`) com testes de limite (`CT-13`) e migração aditiva idempotente `V2__add_desconto_e_motivo_cancelamento.sql`.
- Camada Web MVC completa em Spring Boot + Thymeleaf (`src/main/resources/templates/`), aplicação web interativa para GitHub Pages (`docs/index.html`) e ambiente em nuvem `.devcontainer/devcontainer.json`.
- Registro completo de iterações, previsão vs. realizado e retrospectiva final em `ITERACOES.md` e `ROTINA.md`.

### Alterado
- Regra `RN-01` atualizada para contemplar desconto autorizado por perfil preservando o `subtotal_bruto`.
- `TESTES.md`, `ARQUITETURA.md`, `REQUISITOS.md`, `PROCESSO.md` e `CONTRIBUTING.md` consolidados para a entrega final `v1.0.0` (Capítulos 1 a 16).

## [0.3.0] - 2026-11-11
### Adicionado
- Construção da fatia vertical em Java 21 + Spring Boot (`src/`), `docker-compose.yml`, `.github/workflows/ci.yml`, `IMPLEMENTACAO.md`, `IMPLANTACAO.md` e `MANUTENCAO.md`.

## [0.2.0] - 2026-11-05
### Adicionado
- `ARQUITETURA.md`, `TESTES.md`, `CONTRIBUTING.md`, `.gitignore`, diagramas Mermaid em `diagrams/` e protótipo em `prototipo/`.

## [0.1.0] - 2026-09-24
### Adicionado
- Documentação inicial (`README.md`, `DESCOBERTA.md`, `PROCESSO.md`, `REQUISITOS.md`, `PROJETO.md`).
