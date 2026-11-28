# Rotina de Trabalho e Passo a Passo do Projeto — Gestão de Negócios

Este documento registra a rotina adotada pela equipe (**Dheimerson Sousa Leal** e **Dhiogo Carneiro**) ao longo do semestre na disciplina de **Engenharia de Software (UFT)**, detalhando como o projeto evoluiu da descoberta do problema até o software funcionando em produção/nuvem.

## 1. Cadência Semanal (Processo Iterativo e Incremental)

Conforme definido em `PROCESSO.md`, cada iteração teve duração de **1 semana** com o seguinte ciclo fixo:

1. **Segunda-feira — Planejamento e Priorização:** Revisão do backlog na planilha de acompanhamento (`Backlog e Tarefas`), seleção das Histórias de Usuário da semana e atualização das prioridades.
2. **Terça a Quinta-feira — Execução e Implementação:** Desenvolvimento dos artefatos documentais, diagramas, protótipos e código Java 21 / Spring Boot em entregas incrementais pequenas.
3. **Sexta-feira — Verificação, Testes e Revisão:** Execução dos casos de teste (`CT-01` a `CT-09`), conferência da matriz de rastreabilidade e validação do *Burndown Chart*.
4. **Sábado/Domingo — Integração e Registro:** Commit padronizado (*Conventional Commits*) no repositório GitHub, atualização do `CHANGELOG.md` e verificação do pipeline CI (`.github/workflows/ci.yml`).

## 2. Linha do Tempo Passo a Passo (Das Iterações I1 a I4 até a Entrega Final)

| Etapa / Período | Foco da Rotina | Entregas Concretas Realizadas | Capítulos Cobertos |
|---|---|---|---|
| **Fase 0 — Preparação** (Set/2026) | Entendimento do problema e formação da base | Levantamento inicial do problema de pequenos negócios, personas (`P1`/`P2`), escopo do MVP e criação dos documentos iniciais (`DESCOBERTA.md`, `PROCESSO.md`, `REQUISITOS.md`, `PROJETO.md`). | Cap. 1, 3, 4 e 5 |
| **Iteração 1 (I1)** (12/10 a 19/10) | Produto, Estoque e Configuração | Padronização do Git (`CONTRIBUTING.md`, `.gitignore`, `CHANGELOG.md`), atualização oficial da equipe e modelagem de `HU-01` (Produto), `HU-03` (Estoque) e `HU-09` (Acesso). | Cap. 2 e 6 |
| **Iteração 2 (I2)** (19/10 a 26/10) | Carrinho, Diagramas e Protótipo | Construção dos 5 diagramas Mermaid em `diagrams/`, criação do protótipo navegável em `prototipo/` (5 telas HTML/Bootstrap) e definição da regra de subtotal/total (`RN-01`/`RN-02`). | Cap. 6 |
| **Iteração 3 (I3)** (26/10 a 05/11) | Arquitetura, Transações e Plano de Testes | Criação de `ARQUITETURA.md` (padrões GRASP/GoF, controle `@Version` e DDL SQL) e `TESTES.md` (pirâmide de testes e casos `CT-01` a `CT-09`), garantindo atomicidade (`RN-04`). | Cap. 7 e 8 |
| **Iteração 4 (I4)** (05/11 a 16/11) | Construção Real, CI/CD e Manutenção | Implementação do código-fonte Java 21 + Spring Boot (`src/`), refatorações de Clean Code (`IMPLEMENTACAO.md`), Docker Compose + GitHub Actions (`IMPLANTACAO.md`) e plano de dívida técnica (`MANUTENCAO.md`). | Cap. 10, 11 e 12 |
| **Fechamento Final (v1.0.0)** (Nov/2026) | Software Rodando Ponta a Ponta | Criação dos Controllers MVC + telas Thymeleaf reais, carga inicial automática (`DataInitializer`), teste de integração de rollback (`CT-09`), versão em nuvem no GitHub Pages (`docs/index.html`) e GitHub Codespaces (`.devcontainer/`). | Cap. 1 a 12 (Completo) |

## 3. Ferramentas Utilizadas na Rotina

- **Controle de Versão e CI/CD:** Git, GitHub, GitHub Actions e GitHub Pages.
- **Gestão e Acompanhamento:** Planilha de Backlog, Plano de Iterações e Burndown Chart dinâmico (`Acompanhamento_GestaoDeNegocios_v4.xlsx`).
- **Desenvolvimento:** Visual Studio Code, Java 21 LTS, Spring Boot 3.3.5, Maven, Thymeleaf, Bootstrap 5, H2/PostgreSQL e Docker Compose.
- **Qualidade:** JUnit 5, Mockito e revisão cruzada entre Requisitos, Arquitetura e Testes.
