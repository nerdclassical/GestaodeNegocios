# Guia de Contribuição e Qualidade — Gestão de Negócios (Capítulos 2 e 10)

## 1. Fluxo de Trabalho (Git Flow Simplificado)

1. Toda alteração parte de uma **Issue** cadastrada no GitHub vinculada ao backlog (`HU-01` a `HU-12`) ou a uma dívida técnica (`DT-01` a `DT-03`).
2. Crie um ramo curto a partir do `main` atualizado:
   - `feat/<descricao-curta>` para nova funcionalidade
   - `fix/<descricao-curta>` para correção de defeito
   - `refactor/<descricao-curta>` para refatoração sem mudança de comportamento (Capítulo 15)
   - `docs/<descricao-curta>` para documentação
3. Use **Conventional Commits** com referência à issue (`Closes #<numero>`):
   - `feat(vendas): aplica politica de desconto isolada no dominio`
   - `refactor(vendas): extrai politica de desconto antes de alterar regra`
   - `test(seguranca): adiciona testes de API para respostas 401 e 403`
4. Abra um **Pull Request (PR)** usando o modelo `.github/pull_request_template.md`.
5. Nada entra no `main` com a verificação do GitHub Actions (`.github/workflows/ci.yml`) vermelha.

## 2. Lista de Verificação de Revisão e Classificação de Comentários (Capítulo 10)

Toda revisão avalia o código por **três lentes** (*Legibilidade*, *Manutenibilidade* e *Rastreabilidade*) e classifica cada comentário em quatro tipos:
- **Bloqueia:** impede o merge até ser resolvido (ex.: quebra de contrato, ausência de checagem `403`, regra de negócio copiada na tela).
- **Sugere:** melhoria de clareza ou estrutura, a critério do autor.
- **Pergunta:** dúvida de contexto antes de decidir.
- **Elogia:** destaca boa decisão de projeto que deve ser preservada.

## 3. Métricas do Processo (Objetivo-Pergunta-Métrica — GQM)

| Objetivo | Pergunta | Métrica | Como obter |
|---|---|---|---|
| Garantir revisão ágil sem deixar defeito escapar | Quanto tempo o PR espera? | Mediana de horas entre abertura e merge | Histórico de PRs no GitHub |
| Verificar eficácia da revisão | A revisão detecta problemas antes da integração? | Comentários classificados como `Bloqueia` por PR | Revisões registradas nos PRs |
| Medir qualidade após integração | O que escapou para o `main`? | Issues de defeito citando o PR de origem | Issues com rótulo `bug` |
