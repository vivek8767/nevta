# AI Agent Guidelines for Nevta

## Project Overview
Nevta is a Spring Boot 4.0.5 web application built with Maven, Java 17, and Spring Web MVC. The project uses Lombok for boilerplate reduction and JUnit 5 for testing.

**Key Stack:**
- Spring Boot 4.0.5
- Spring Web MVC (servlet-based)
- Maven build system
- Java 17
- Lombok annotations
- JUnit 5 + Spring Boot Test

## Build & Development Workflow

### Build Commands
- **Compile & package:** `mvn clean package`
- **Run locally:** `mvn spring-boot:run`
- **Run tests:** `mvn test`
- **Maven wrapper available:** Use `./mvnw.cmd` (Windows) or `./mvnw` (Unix) instead of `mvn` for consistency

### Project Structure
```
src/main/java/com/nevta/          # Application source code (Java 17)
src/main/resources/               # Configuration files
  └─ application.properties        # Spring Boot configuration
src/test/java/com/nevta/          # Test sources (JUnit 5)
pom.xml                           # Maven dependency & build config
```

### Configuration
- **Application name:** Set in `src/main/resources/application.properties`
- **No explicit port config:** Uses Spring Boot default (8080)
- **Lombok processing:** Configured in maven-compiler-plugin annotation processor path

## Code Organization & Conventions

### Package Structure
- **Root package:** `com.nevta.*`
- **Entry point:** `com.nevta.NevtaApplication` with `@SpringBootApplication` annotation
- **Flat structure currently:** Likely to grow - plan for controller/service/repository separation

### Dependency Conventions
- **Lombok:** Use `@Data`, `@Getter`, `@Setter` for model classes; always run annotation processor during builds
- **Spring Web:** Use `@RestController`/`@Controller` for HTTP handlers, `@Service` for business logic, `@Repository` for data access
- **Testing:** Use `@SpringBootTest` for integration tests, JUnit 5 `@Test` annotations

### Java Version
- **Target:** Java 17 (LTS release) - use modern Java features like records, sealed classes where appropriate
- **Build verification:** Always check `pom.xml` property `<java.version>17</java.version>`

## Integration Points & Dependencies

### External Dependencies
- **spring-boot-starter-webmvc:** Servlet-based MVC framework
- **spring-boot-starter-webmvc-test:** MockMvc and test utilities (test scope)
- **lombok:** Code generation (optional/provided at runtime)

### No Heavy Integrations
- No database framework (JPA/Hibernate) currently configured
- No security framework configured
- No external APIs integrated
- This is a greenfield application - add dependencies cautiously to pom.xml

## Common Development Patterns

### Adding New Components
1. **Controllers:** Add to `com.nevta` package with `@RestController` or `@Controller`
2. **Services:** Create service classes with `@Service` annotation
3. **Models:** Use Lombok `@Data` or `@Getter/@Setter` to reduce boilerplate
4. **Dependencies:** Declare in `pom.xml`, ensure Lombok processor path is maintained

### Testing
- **Test class location:** `src/test/java/com/nevta/{FeatureName}Tests.java`
- **Pattern:** Extend with `@SpringBootTest` for context-aware tests
- **Run:** `mvn test` or `mvn test -Dtest=FeatureNameTests`

## AI Agent Checklist

When working in this codebase:
- ✅ Always preserve the Lombok annotation processor configuration in pom.xml
- ✅ When adding features, confirm Java 17 version is used
- ✅ Maintain com.nevta.* package naming for new classes
- ✅ Use @SpringBootTest for integration tests, NOT @SpringBootTest with specific configs unless needed
- ✅ After structural changes, verify builds with `mvn clean package`
- ✅ Document new endpoints/services in code comments (no separate API docs yet)
- ⚠️ If adding database support, this will require significant pom.xml and configuration changes
- ⚠️ Cross-check that Spring Boot 4.0.5 is compatible with any new dependencies before adding

