# Test Strategy

## 1. Unit Tests
- Fast, isolated tests for Mappers, Rules, and Services.
- Use Mockito to mock dependencies.

## 2. Integration Tests
- Verify repository logic and REST endpoints.
- Use `@DataJpaTest` for repositories.
- Use `@WebMvcTest` for controllers.
- Use Testcontainers (PostgreSQL, Kafka) for end-to-end flow validation in later sprints.
