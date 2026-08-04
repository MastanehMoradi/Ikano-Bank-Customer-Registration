# Customer Registration Service

A Spring Boot service that models a customer-registration workflow. Registrations move through explicit states, and country/customer-type policies select the validation rules that apply at each step.

## Main capabilities

- Start a registration with an idempotency key.
- Submit and validate individual customer information.
- Record tax consent.
- Collect and validate supporting documents.
- Complete a registration.
- Retrieve the current registration state.
- Explore and invoke the API from browser-based Swagger UI.

## Technology

- Java 21
- Spring Boot 3.5
- Spring Web MVC and Bean Validation
- Spring Data JPA
- H2 for local development and integration tests
- PostgreSQL for non-local environments
- MapStruct and Lombok
- Springdoc OpenAPI and Swagger UI
- JUnit 5, MockMvc, AssertJ, and Gradle

## How the project was developed

The project was developed from the registration domain and workflow outward:

1. **Model the workflow.** `RegistrationStatus` defines the supported registration steps, while `RegistrationContext` carries the data needed during a transition.
2. **Separate state behavior.** Each implemented `RegistrationState` owns the behavior for one step. `RegistrationStateFactory` locates the correct state without large controller or service conditionals.
3. **Select rules by market and customer type.** `RegistrationPolicyFactory` chooses a `RegistrationPolicy` using country and customer type. This keeps Swedish individual rules separate from business and other-market rules.
4. **Build small validation rules.** Rules such as personal-number, address, bank, document, consent, and completion validation are independent components composed by a policy.
5. **Keep orchestration in the service.** `RegistrationService` loads the session, builds the context, runs the state and policy rules, persists the result, and returns the API response.
6. **Make commands safe to retry.** `IdempotencyService` hashes each registration request and stores its response. Replaying the same request returns the stored response; reusing a key for different input returns a conflict.
7. **Test from the HTTP boundary.** Integration tests start with `RegistrationController` and exercise JSON mapping, services, factories, state and policy selection, validation, idempotency, and H2 persistence together.
8. **Publish executable documentation.** Springdoc derives an OpenAPI description from the controller and annotations and presents it through Swagger UI.

The request flow is:

```text
HTTP request
  -> RegistrationController
  -> RegistrationService
  -> IdempotencyService
  -> RegistrationStateFactory
  -> RegistrationState
  -> RegistrationPolicyFactory
  -> RegistrationPolicy
  -> ValidationRule(s)
  -> JPA repository
  -> HTTP response
```

## Registration workflow

Use a new `Idempotency-Key` header value for each distinct command.

| Order | Method | Endpoint | Resulting state |
|---:|---|---|---|
| 1 | `POST` | `/api/registrations/{registrationId}/initiate` | `STARTED` |
| 2 | `PUT` | `/api/registrations/{registrationId}/individual-information` | `PERSONAL_INFORMATION` |
| 3 | `PUT` | `/api/registrations/{registrationId}/consent-tax` | `CONSENT_TAX` |
| 4 | `PUT` | `/api/registrations/{registrationId}/documents` | `DOCUMENTS` |
| 5 | `PUT` | `/api/registrations/{registrationId}/complete` | `COMPLETED` |

The current state can be retrieved with `GET /api/registrations/{registrationId}`.

## Run locally

Requirements:

- JDK 21
- No external database is required for the `local` profile; it uses in-memory H2.

On Windows:

```powershell
.\gradlew.bat bootRun --args="--spring.profiles.active=local"
```

On macOS or Linux:

```bash
./gradlew bootRun --args='--spring.profiles.active=local'
```

The service starts on `http://localhost:8080` by default.

### Document verification service

The documents step calls an external verification API at `POST /api/documents/verify`. Configure the client with environment variables before starting the application:

| Variable | Default | Purpose |
|---|---|---|
| `DOCUMENT_VERIFICATION_BASE_URL` | `http://localhost:8090` | Verification service base URL |
| `DOCUMENT_VERIFICATION_CONNECT_TIMEOUT` | `2s` | Maximum connection time |
| `DOCUMENT_VERIFICATION_READ_TIMEOUT` | `5s` | Maximum response wait time |
| `DOCUMENT_VERIFICATION_API_KEY` | empty | Value sent in the `X-API-Key` header |

The verification service should return JSON such as:

```json
{
  "valid": true,
  "reason": "Verified"
}
```

A rejected document produces `400 Bad Request`. A timeout, HTTP error, or empty verification response produces `503 Service Unavailable`.

### PEP and sanctions screening service

The consent step calls `POST /api/pep-sanctions/verify` on a separate screening service. Configure it independently:

| Variable | Default | Purpose |
|---|---|---|
| `PEP_SANCTIONS_BASE_URL` | `http://localhost:8091` | Screening service base URL |
| `PEP_SANCTIONS_CONNECT_TIMEOUT` | `2s` | Maximum connection time |
| `PEP_SANCTIONS_READ_TIMEOUT` | `5s` | Maximum response wait time |
| `PEP_SANCTIONS_API_KEY` | empty | Value sent in the `X-API-Key` header |

The expected response is:

```json
{
  "clear": true,
  "reason": "No match"
}
```

A PEP or sanctions match produces `400 Bad Request`. An unavailable screening service, HTTP error, timeout, or empty response produces `503 Service Unavailable`.

## API documentation

After starting the application, open:

- Swagger UI: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs)
- OpenAPI YAML: [http://localhost:8080/v3/api-docs.yaml](http://localhost:8080/v3/api-docs.yaml)

Swagger UI is interactive: expand an operation, select **Try it out**, provide the registration ID, idempotency key, and request body, then execute the request.

## Run tests

On Windows:

```powershell
.\gradlew.bat test
```

On macOS or Linux:

```bash
./gradlew test
```

The controller integration suite verifies successful workflow transitions, failed validation, idempotency behavior, persistence, error responses, the generated OpenAPI document, and Swagger UI availability.

## Project structure

```text
src/main/java/com/ikano/ikanotest
|- api/             REST controllers, DTOs, and API error handling
|- configuration/   database and OpenAPI configuration
|- domain/          registration context, entities, repositories, and rules
|- factory/         state and policy selection
|- mapper/          entity-to-DTO mapping
|- policy/          country and customer-type validation policies
|- service/         workflow and idempotency orchestration
`- state/           registration-step behavior
```

## Current scope

The complete exercised workflow is the Swedish individual-customer path. The policy and state structure is designed to accommodate additional countries, business customers, richer transition guards, and external bank, credit, document, and address integrations.
