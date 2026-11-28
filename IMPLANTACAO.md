# Implantação, Containerização e Integração Contínua — Gestão de Negócios (Capítulo 11)

## 1. Estratégia de Implantação e Ambiente Reprodutível

Para atender à restrição **RE-01** (*aplicação web executável em ambiente acadêmico/local*) e mitigar o risco **R5** (*vazamento de credenciais no repositório*), o projeto utiliza **Docker Compose** para provisionar o banco de dados **PostgreSQL 16**, variáveis de ambiente externalizadas via `.env.example` e **Flyway** para execução automática das migrações SQL na subida da aplicação.

## 2. Pipeline de Integração Contínua (CI — GitHub Actions)

O repositório conta com o workflow `.github/workflows/ci.yml`, executado automaticamente a cada `push` ou `pull_request` direcionado à branch `main`:

1. **Checkout do Código:** Baixa a revisão atual do repositório.
2. **Setup do JDK 21 LTS:** Configura o ambiente Java 21 (Temurin) com cache de dependências Maven.
3. **Compilação e Verificação Estática:** Executa `mvn clean compile` para validar tipos e contratos.
4. **Execução Automatizada de Testes:** Executa `mvn test`, rodando toda a suíte JUnit 5 (`CT-01` a `CT-08`). Caso qualquer regra de negócio (`RN-01` a `RN-06`) seja quebrada, o pipeline bloqueia a integração.

## 3. Passo a Passo para Execução Local

### 3.1 Pré-requisitos
- **Java 21 LTS** instalado (`java -version`)
- **Maven 3.9+** instalado (`mvn -version`)
- **Docker** e **Docker Compose** instalados

### 3.2 Subindo o Banco de Dados PostgreSQL
1. Copie o arquivo de variáveis de ambiente de exemplo:
   ```bash
   cp .env.example .env
   ```
2. Inicie o container do PostgreSQL em segundo plano:
   ```bash
   docker compose up -d
   ```
3. Verifique se o container está saudável (`healthy`):
   ```bash
   docker compose ps
   ```

### 3.3 Executando a Aplicação e as Migrações Flyway
1. Execute os testes automatizados para validar o ambiente:
   ```bash
   mvn clean test
   ```
2. Inicie o servidor Spring Boot:
   ```bash
   mvn spring-boot:run
   ```
3. Ao iniciar, o **Flyway** aplicará automaticamente o script `V1__create_initial_schema.sql` e a aplicação ficará disponível em `http://localhost:8080`.

## 4. Segurança Operacional e Gestão de Configuração em Produção

- **Segredos Fora do Controle de Versão (`R5`):** O arquivo `.env` está listado no `.gitignore`. Apenas o template `.env.example` com valores fictícios é versionado.
- **Healthcheck de Banco de Dados:** O `docker-compose.yml` verifica a prontidão do PostgreSQL via `pg_isready` antes de liberar conexões JDBC.
- **Auditoria e Logs:** Operações de confirmação e cancelamento de vendas registram data/hora exata (`TIMESTAMP`) e identificador do operador responsável (`CA-02.4`).
