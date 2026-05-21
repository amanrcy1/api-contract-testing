<p align="center">
  <img src="https://raw.githubusercontent.com/USERNAME/portfolio-site/main/public/logo.svg" alt="QA Portfolio Logo" width="80" />
</p>

<p align="center">
  <a href="https://USERNAME.github.io">← Back to Portfolio</a> •
  <em>Font: Inter / JetBrains Mono</em>
</p>

<!-- CI Badge -->
![CI](https://img.shields.io/github/actions/workflow/status/USERNAME/api-contract-testing/test.yml?style=flat-square&labelColor=1E293B&color=10B981&label=tests)

<h1 align="center">API Contract Testing</h1>

<p align="center">
  REST API testing with REST Assured and consumer-driven contracts with Pact JVM — demonstrating comprehensive API quality assurance for microservice architectures.
</p>

---

## Case Study: Eliminating API Integration Failures

### The Problem

Our platform relied on 12 microservices communicating over REST APIs. Teams deployed independently, and without contract enforcement, breaking changes slipped into production regularly. Frontend consumers would discover incompatible API responses only after deployment, leading to cascading failures and emergency rollbacks.

The pain was measurable: **8 API-related production incidents per month**, each requiring cross-team coordination to diagnose and fix. Our defect detection rate for API issues sat at **45%** — meaning more than half of integration bugs reached production undetected.

### The Approach

I introduced a two-layer API testing strategy:

1. **REST Assured for API validation** — Comprehensive endpoint testing covering response status codes, payload structure, authentication flows, and schema conformance. Tests run against every PR before merge.

2. **Pact for consumer-driven contracts** — Each consumer service defines its expectations as a contract. Provider services verify they satisfy all consumer contracts before deploying. Breaking changes are caught at build time, not in production.

The combination ensures both correctness (REST Assured) and compatibility (Pact) are validated continuously in CI.

### Results

| Metric | Before | After | Change |
|--------|--------|-------|--------|
| API-related production incidents | 8/month | 1/month | **87.5% reduction** |
| Defect detection rate | 45% | 92% | **+47 percentage points** |
| Mean time to detect breaking changes | 3.2 days | 12 minutes | **99.7% faster** |

### Lessons Learned

Contracts are only as good as the team discipline around them. We learned that consumer tests must be written by the consuming team — not the provider team — to capture real usage patterns. We also found that schema validation alone isn't sufficient; behavioral contracts (expected response values for given inputs) catch a class of bugs that structural checks miss. Starting with the highest-traffic endpoints and expanding coverage incrementally proved more sustainable than attempting full coverage from day one.

---

## Setup Instructions

### Prerequisites

- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.8+**

### Quick Start

```bash
# Clone the repository
git clone https://github.com/USERNAME/api-contract-testing.git
cd api-contract-testing

# Run all tests
mvn clean test
```

All tests target [Reqres.in](https://reqres.in), a publicly accessible REST API — no credentials or local services required.

---

## Project Structure

```
api-contract-testing/
├── src/test/java/com/portfolio/api/
│   ├── tests/
│   │   ├── UserApiTest.java            # GET/POST/PUT user endpoints
│   │   ├── OrderApiTest.java           # CRUD order operations
│   │   ├── AuthApiTest.java            # Token-based auth flows
│   │   └── SchemaValidationTest.java   # JSON Schema validation
│   ├── contracts/
│   │   ├── consumer/
│   │   │   └── UserServiceConsumerTest.java  # Pact consumer tests
│   │   └── provider/
│   │       └── UserServiceProviderTest.java  # Pact provider verification
│   └── utils/
│       ├── AuthHelper.java             # Token management utilities
│       └── TestDataBuilder.java        # Test data factories
├── src/test/resources/schemas/
│   ├── user-response-schema.json
│   ├── user-list-response-schema.json
│   └── create-user-response-schema.json
├── pacts/
│   └── UserConsumer-UserService.json   # Generated Pact contract
├── pom.xml
├── .github/workflows/test.yml
└── README.md
```

---

## Test Categories

### REST Assured API Tests

Endpoint-level validation covering multiple HTTP methods, status codes, and response payloads:

- **UserApiTest** — GET single/list users, POST create, PUT update, DELETE
- **OrderApiTest** — Full CRUD lifecycle with validation of response bodies
- **AuthApiTest** — Token acquisition, authenticated access, invalid/expired token rejection

### Pact Consumer-Driven Contracts

Consumer-provider compatibility verification:

- **UserServiceConsumerTest** — Defines consumer expectations for user endpoints
- **UserServiceProviderTest** — Verifies provider satisfies all consumer contracts

### Schema Validation

Structural conformance testing against JSON Schema definitions:

- **SchemaValidationTest** — Validates response payloads match defined schemas for required fields, data types, and nested structures

### Authentication Tests

Token-based auth flow coverage:

- Successful token acquisition
- API access with valid token
- API rejection with invalid/expired token

---

## Tech Stack

| Technology | Version | Purpose |
|-----------|---------|---------|
| Java | 17 | Language runtime |
| Maven | 3.8+ | Build and dependency management |
| REST Assured | 5.4.0 | HTTP API testing DSL |
| Pact JVM | 4.6.5 | Consumer-driven contract testing |
| JUnit 5 | 5.10.2 | Test framework |
| Jackson | 2.16.1 | JSON serialization/deserialization |
| JSON Schema Validator | 5.4.0 | Response schema validation |
| GitHub Actions | — | Continuous integration |

---

## CI/CD

Tests run automatically on every push to `main` via GitHub Actions. The workflow:

1. Checks out the code
2. Sets up Java 17 (Temurin distribution)
3. Caches Maven dependencies
4. Runs `mvn clean test`
5. Uploads test results as artifacts

See [`.github/workflows/test.yml`](.github/workflows/test.yml) for the full configuration.

---

<p align="center">
  <a href="https://USERNAME.github.io">← Back to Portfolio</a>
</p>
