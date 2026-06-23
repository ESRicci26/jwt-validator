# JWT Validator API

REST API desenvolvida em **Java 11 + Spring Boot 2.7** que valida um token JWT contra regras de negócio específicas.

---

## Sumário

- [Decisões de Arquitetura](#decisões-de-arquitetura)
- [Regras de Validação](#regras-de-validação)
- [Como Executar](#como-executar)
- [Endpoints](#endpoints)
- [Massa de Teste](#massa-de-teste)
- [Testes](#testes)
- [Observabilidade](#observabilidade)
- [Containerização](#containerização)
- [Premissas Assumidas](#premissas-assumidas)

---

## Decisões de Arquitetura

### Design Pattern: Strategy + Chain of Responsibility

Cada regra de validação é encapsulada em uma classe que implementa a interface `ValidationRule`. O serviço central (`JwtValidationService`) recebe uma lista ordenada dessas regras via injeção de dependência e as aplica em sequência, curto-circuitando na primeira falha.

```
ValidationRule (interface)
    ├── ClaimCountRule       → exatamente 3 claims
    ├── RequiredClaimsRule   → Name, Role, Seed presentes
    ├── NameClaimRule        → sem dígitos, máx 256 chars
    ├── RoleClaimRule        → Admin | Member | External
    └── SeedClaimRule        → número primo
```

**Benefícios:**
- **OCP (Open/Closed Principle):** adicionar uma nova regra é apenas criar uma nova classe com `@Component` — nenhuma classe existente é modificada.
- **SRP (Single Responsibility):** cada regra valida exatamente uma coisa.
- **Testabilidade:** cada regra pode ser testada isoladamente.

### Parsing JWT sem verificação de assinatura

O desafio não fornece uma chave de assinatura (`secret`). A decisão foi **não verificar a assinatura**, validando apenas a estrutura e os claims. O JJWT exige uma pequena adaptação: remove-se a parte da assinatura antes do parse (`header.payload.`).

> **Premissa:** a verificação de assinatura é responsabilidade do sistema que emitiu o token. Aqui só nos interessa a estrutura e as claims.

### HTTP GET com query parameter

O endpoint usa `GET /api/v1/jwt/validate?token=...` porque a operação é **idempotente e sem efeitos colaterais** — apenas lê e valida. O token é um dado de entrada, não um recurso criado. Retorna HTTP 200 tanto para tokens válidos quanto inválidos; o campo `valid` no corpo carrega o resultado booleano.

### Resposta com razão da falha

O response inclui opcionalmente o campo `reason`, que explica por que o token foi considerado inválido. Isso facilita debugging em desenvolvimento sem expor informações sensíveis em produção (pode ser suprimido por perfil).

---

## Regras de Validação

| Regra | Classe | Descrição |
|---|---|---|
| Estrutura JWT válida | `JwtValidationService` | Deve ter 3 partes separadas por `.` e payload decodificável em JSON |
| Exatamente 3 claims | `ClaimCountRule` | Nem mais, nem menos |
| Claims obrigatórias | `RequiredClaimsRule` | `Name`, `Role` e `Seed` devem estar presentes |
| Name sem dígitos | `NameClaimRule` | Nenhum caractere numérico; máximo 256 caracteres |
| Role válida | `RoleClaimRule` | Exatamente `Admin`, `Member` ou `External` (case-sensitive) |
| Seed primo | `SeedClaimRule` | Valor numérico que seja número primo |

---

## Como Executar

### Pré-requisitos

- Java 11+
- Maven 3.8+
- Docker e Docker Compose (opcional)

### Executar localmente

```bash
# Clonar o repositório
git clone https://github.com/ESRicci26/jwt-validator.git
cd jwt-validator

# Executar testes
mvn test

# Iniciar aplicação
mvn spring-boot:run
```

A API estará disponível em: `http://localhost:8080`

### Executar com Docker

```bash
# Build e start com docker-compose (inclui Prometheus)
docker-compose up --build

# Ou somente a aplicação
docker build -t jwt-validator .
docker run -p 8080:8080 jwt-validator
```

---

## Endpoints

### `GET /api/v1/jwt/validate`

Valida um JWT.

**Parâmetros:**

| Nome | Tipo | Obrigatório | Descrição |
|------|------|-------------|-----------|
| `token` | query string | Sim | O token JWT a ser validado |

**Response 200 (válido):**
```json
{
  "valid": true
}
```

**Response 200 (inválido):**
```json
{
  "valid": false,
  "reason": "Claim 'Name' must not contain numeric characters"
}
```

**Response 400 (parâmetro ausente):**
```json
{
  "timestamp": "2024-01-01T00:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Required parameter 'token' is missing"
}
```

### Outros endpoints

| Endpoint | Descrição |
|----------|-----------|
| `GET /actuator/health` | Health check (liveness + readiness) |
| `GET /actuator/metrics` | Métricas da JVM e da aplicação |
| `GET /actuator/prometheus` | Métricas no formato Prometheus |
| `GET /swagger-ui.html` | Documentação interativa Swagger UI |
| `GET /api-docs` | OpenAPI spec (JSON) |

---

## Massa de Teste

Usando `curl`:

```bash
BASE=http://localhost:8080/api/v1/jwt/validate

# Caso 1 → true (JWT válido)
curl -s "$BASE?token=eyJhbGciOiJIUzI1NiJ9.eyJSb2xlIjoiQWRtaW4iLCJTZWVkIjoiNzg0MSIsIk5hbWUiOiJUb25pbmhvIEFyYXVqbyJ9.QY05sIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg"

# Caso 2 → false (JWT inválido estruturalmente)
curl -s "$BASE?token=eyJhbGciOiJzI1NiJ9.dfsdfsfryJSr2xrIjoiQWRtaW4iLCJTZrkIjoiNzg0MSIsIk5hbrUiOiJUb25pbmhvIEFyYXVqbyJ9.QY05fsdfsIjtrcJnP533kQNk8QXcaleJ1Q01jWY_ZzIZuAg"

# Caso 3 → false (Name com dígito: M4ria)
curl -s "$BASE?token=eyJhbGciOiJIUzI1NiJ9.eyJSb2xlIjoiRXh0ZXJuYWwiLCJTZWVkIjoiODgwMzciLCJOYW1lIjoiTTRyaWEgT2xpdmlhIn0.6YD73XWZYQSSMDf6H0i3-kylz1-TY_Yt6h1cV2Ku-Qs"

# Caso 4 → false (4 claims: Org extra)
curl -s "$BASE?token=eyJhbGciOiJIUzI1NiJ9.eyJSb2xlIjoiTWVtYmVyIiwiT3JnIjoiQlIiLCJTZWVkIjoiMTQ2MjciLCJOYW1lIjoiVmFsZGlyIEFyYW5oYSJ9.cmrXV_Flm5mfdpfNUVopY_I2zeJUy4EZ4i3Fea98zvY"
```

A coleção do **Insomnia** está disponível em `insomnia-collection.json`.

---

## Testes

```bash
# Executar todos os testes
mvn test

# Relatório de cobertura (JaCoCo, se configurado)
mvn verify
```

### Cobertura de testes

| Classe | Tipo | Casos |
|--------|------|-------|
| `SeedClaimRuleTest` | Unitário | Primos, não-primos, não-numérico, ausente |
| `NameClaimRuleTest` | Unitário | Com/sem dígito, limite 256, ausente |
| `RoleClaimRuleTest` | Unitário | Roles válidas, inválidas, case-sensitive |
| `ClaimCountRuleTest` | Unitário | 2, 3, 4 claims |
| `JwtValidationServiceTest` | Unitário | Regras mockadas, curto-circuito, token nulo |
| `JwtValidationControllerTest` | Integração | Os 4 casos oficiais + edge cases |

---

## Observabilidade

### Logging

Logs estruturados via SLF4J/Logback. Nível `DEBUG` para o pacote da aplicação, `INFO` para o root.

Cada validação registra:
- `INFO` — início e resultado final
- `WARN` — falhas de validação com a regra que falhou
- `ERROR` — erros inesperados

### Métricas

Contador customizado `jwt.validation` com tag `result` (`valid` / `invalid`) exposto via `/actuator/prometheus`.

Exemplo de query no Prometheus:
```promql
rate(jwt_validation_total[5m])
```

### Health Check

Spring Boot Actuator expõe `/actuator/health` com detalhes de liveness/readiness — usado pelo Docker e Kubernetes.

---

## Containerização

### Docker

```bash
docker build -t jwt-validator:1.0.0 .
docker run -p 8080:8080 jwt-validator:1.0.0
```

O `Dockerfile` usa multi-stage build:
1. **Stage 1 (builder):** Maven compila e empacota o JAR
2. **Stage 2 (runtime):** JRE Alpine mínimo, usuário não-root, health check

### Kubernetes / Helm

```bash
# Instalar com Helm
helm install jwt-validator ./helm/jwt-validator

# Upgrade
helm upgrade jwt-validator ./helm/jwt-validator --set image.tag=1.1.0
```

O chart inclui `Deployment`, `Service`, `Ingress` e `HorizontalPodAutoscaler`.

---

## Premissas Assumidas

| Premissa | Motivação |
|----------|-----------|
| **Sem verificação de assinatura** | O desafio não fornece chave; validar a assinatura exigiria um segredo compartilhado fora do escopo. |
| **Seed como string numérica** | Os exemplos no desafio mostram Seed como `"7841"` (string), não número. O parser converte para `long` antes do teste de primalidade. |
| **Role é case-sensitive** | `"Admin"` é válido; `"admin"` não é. Mantém consistência com os exemplos fornecidos. |
| **HTTP 200 para inválidos** | A operação de validação em si sempre tem sucesso. HTTP 4xx sinalizaria erro do cliente ou do servidor, não um resultado de negócio. |
| **`reason` no response** | O campo reason auxilia o consumidor da API a entender a falha, sem necessidade de logs externos para debugging básico. |
| **Ordem das regras** | ClaimCount → RequiredClaims → Name → Role → Seed. Valida estrutura antes de conteúdo; rules mais baratas executam antes. |
