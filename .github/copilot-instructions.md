e# JUnit Generator Maven Plugin - AI Coding Instructions

## Project Architecture

This is a **Maven plugin** (`packaging: maven-plugin`) that generates JUnit 5 tests for Java classes. The architecture follows a layered pattern:

- **Core Layer** (`com.junit.generator.core`): Business logic for test generation
- **Plugin Layer** (`com.junit.generator.plugin`): Maven integration
- **Utility Layer** (`com.junit.generator.util`): File watching and reflection utilities

## Key Components & Data Flow

### 1. Test Generation Pipeline
```
Source Java Class → ClassAnalyzer → TestGenerator → FreeMarker Template → Generated JUnit Test
```

- `ClassAnalyzer`: Reflects on classes to extract methods/constructors
- `TestGenerator`: Orchestrates test content generation with multiple entry points:
  - `generateJUnitTest(String className)` - by class name
  - `generateJUnitTest(Class<?> clazz)` - by Class object
  - `generateTestContent(String sourcePath, String testPath)` - file-to-file

### 2. File Monitoring System
`FileWatcher` uses Java NIO `WatchService` with thread-safe `AtomicBoolean` flags. Critical pattern:
```java
// Always check isWatching() before operations
if (isWatching.get()) { /* safe to proceed */ }
```

### 3. Maven Plugin Integration
Entry point: `MavenPlugin.java` with `@Mojo(name = "generate-tests")`. The plugin lifecycle hooks into `GENERATE_SOURCES` phase.

## Development Patterns

### Test Structure Convention
All tests follow this pattern:
```java
@DisplayName("Component Tests")  // Always include descriptive display names
class ComponentTest {
    @Nested
    @DisplayName("Specific Feature Tests")  // Group related tests
    class FeatureTests {
        // Individual test methods
    }
}
```

### Error Handling Strategy
- **Graceful degradation**: `TestGenerator.generateJUnitTest()` returns basic template when `ClassNotFoundException` occurs
- **Thread safety**: File operations use `AtomicBoolean` for state management
- **Resource management**: Always use try-with-resources for file operations

### Reflection Utilities Pattern
`ReflectionUtils` wraps all reflection operations in custom `ReflectionException`:
```java
// Always wrap reflection operations
try {
    return method.invoke(object, args);
} catch (IllegalAccessException | InvocationTargetException e) {
    throw new ReflectionException("Failed to invoke method: " + method.getName(), e);
}
```

## Critical Developer Workflows

### Building & Testing
```bash
# Full clean build with Java 21
mvn clean compile test

# Install plugin locally for testing in other projects
mvn clean install

# Run specific test class (common for debugging)
mvn test -Dtest=ReflectionUtilsTest
```

### Plugin Development Specifics
- Maven plugins require `maven-plugin-plugin` for descriptor generation
- Use `@Parameter` annotations for configuration injection
- Test plugins by installing locally first (`mvn install`)

### Template Development
FreeMarker templates in `src/main/resources/templates/`:
- Use `${packageName}`, `${className}`, `${methodName}` variables
- Template filtering enabled in pom.xml resources section

## Integration Points

### External Dependencies
- **JavaParser** (3.25.7): For advanced source code analysis (though not heavily used in current implementation)
- **FreeMarker** (2.3.32): Template engine for test generation
- **JUnit 5** (5.10.1): Testing framework - all generated tests use Jupiter API

### Cross-Component Communication
- `JUnitGeneratorPlugin` serves as facade, orchestrating `ClassAnalyzer` → `TestGenerator` → `FileWatcher`
- File changes trigger through callback pattern: `onFileChange(String filePath)`

## Project-Specific Conventions

### Class Naming
- Test classes: `[ClassName]Test` (e.g., `ReflectionUtilsTest`)
- Plugin classes: `[Framework]Plugin` (e.g., `MavenPlugin`)
- Utility classes: Descriptive names (`FileWatcher`, `ReflectionUtils`)

### Package Structure
```
com.junit.generator/
├── core/           # Business logic (ClassAnalyzer, TestGenerator, CodeTemplate)
├── plugin/         # Framework integrations (MavenPlugin)
├── util/           # Utilities (FileWatcher, ReflectionUtils)
└── JUnitGeneratorPlugin.java  # Main facade
```

### Configuration Pattern
Maven plugin uses standard `@Parameter` injection with defaults:
```java
@Parameter(defaultValue = "src/main/java", property = "sourceDirectory")
private String sourceDirectory;
```

## Performance Considerations

- **File watching**: Runs in daemon thread to avoid blocking main execution
- **Template caching**: FreeMarker templates are reused across generations
- **Reflection caching**: Consider caching `Class.forName()` results for repeated operations

When modifying this codebase, always ensure thread safety in `FileWatcher`, maintain backward compatibility in `TestGenerator` public APIs, and follow the established error handling patterns with custom exceptions.