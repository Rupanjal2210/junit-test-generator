# JUnit Generator

JUnit Generator is a powerful Java plugin that automatically generates comprehensive JUnit test classes for your Java classes. This tool streamlines the testing process by providing an efficient way to create unit tests with proper test coverage, ensuring that your code is well-tested and maintainable.

## Features

- **Automatic Test Generation**: Automatically generates JUnit 5 test classes based on the structure and methods of your Java classes
- **Intelligent Edge Case Detection**: NEW! Automatically detects and generates test cases for:
  - Null, empty, and whitespace handling for String parameters
  - Empty, single-element, and multi-element collections
  - Zero, negative, and boundary values for numeric types
  - Optional return types (empty and present cases)
  - Exception throwing scenarios
  - Boolean true/false paths
  - Array null and empty conditions
- **AST-Based Code Analysis**: NEW! Uses JavaParser to analyze source code and extract:
  - Control flow branches (if/else conditions)
  - Null checks and validation logic
  - Loop patterns for iteration testing
  - Javadoc business rules and constraints
- **Maven Plugin Integration**: Seamless integration with Maven build lifecycle
- **File Monitoring**: Real-time monitoring of your project directory for new class files with automatic test generation
- **Customizable Templates**: FreeMarker-based templates for generating JUnit test code, fully customizable to fit your coding standards
- **Comprehensive Test Coverage**: Generates tests for public methods, constructors, getters/setters, and edge cases with @DisplayName and @Nested structure
- **Thread-Safe File Watching**: Efficient file system monitoring with proper resource management
- **Java 21 Compatible**: Built and optimized for Java 21 LTS with modern language features

## Getting Started

### Prerequisites

- Java Development Kit (JDK) 21 or higher
- Maven 3.6.0 or higher

### Installation

1. Clone the repository:
   ```bash
   git clone <repository-url>
   cd junit-generator
   ```

2. Build and install the plugin:
   ```bash
   mvn clean install
   ```

3. The plugin will be installed to your local Maven repository and ready for use.

## Usage Examples

### 1. Maven Plugin Configuration

Add the JUnit Generator plugin to your project's `pom.xml`:

```xml
<build>
    <plugins>
        <plugin>
            <groupId>com.junit.generator</groupId>
            <artifactId>junit-generator</artifactId>
            <version>1.0.0-SNAPSHOT</version>
            <executions>
                <execution>
                    <goals>
                        <goal>generate</goal>
                    </goals>
                </execution>
            </executions>
            <configuration>
                <sourceDirectory>src/main/java</sourceDirectory>
                <testDirectory>src/test/java</testDirectory>
                <templatePath>src/main/resources/templates/junit-template.ftl</templatePath>
            </configuration>
        </plugin>
    </plugins>
</build>
```

### 2. Intelligent Edge Case Detection (NEW!)

The plugin now automatically detects edge cases based on method signatures and generates comprehensive test scenarios:

```java
// Example source class with various parameter types
package com.example;

import java.util.List;
import java.util.Optional;

public class UserService {
    public void processName(String name) {
        if (name == null || name.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty");
        }
        // Process name
    }
    
    public int calculateTotal(List<Integer> values) {
        if (values == null || values.isEmpty()) {
            return 0;
        }
        return values.stream().mapToInt(Integer::intValue).sum();
    }
    
    public Optional<String> findById(String id) {
        // Search logic
        return Optional.empty();
    }
}
```

**Using Enhanced Test Generation:**

```java
import com.junit.generator.core.TestGenerator;
import java.nio.file.Paths;

public class Example {
    public static void main(String[] args) {
        TestGenerator generator = new TestGenerator();
        
        // Generate tests with edge case detection
        String testCode = generator.generateEnhancedTestContent(
            UserService.class, 
            Paths.get("src/main/java/com/example/UserService.java")
        );
        
        System.out.println(testCode);
    }
}
```

**Generated test class with edge cases:**

```java
package com.example;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("UserService Tests")
class UserServiceTest {

    @Nested
    @DisplayName("processName tests")
    class ProcessNameTests {
        
        @Test
        @DisplayName("Happy path - should work correctly with valid input")
        void testProcessNameHappyPath() {
            // TODO: Implement happy path test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should handle null name")
        void testWithNullName() {
            // Verify null handling for name
            assertThrows(NullPointerException.class, () -> {
                // TODO: Call method that should throw exception
            });
        }
        
        @Test
        @DisplayName("Should handle empty name")
        void testWithEmptyName() {
            // Verify empty string handling
            // TODO: Implement test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should handle whitespace-only name")
        void testWithWhitespaceName() {
            // Verify whitespace handling
            // TODO: Implement test
            fail("Not yet implemented");
        }
    }
    
    @Nested
    @DisplayName("calculateTotal tests")
    class CalculateTotalTests {
        
        @Test
        @DisplayName("Happy path - should work correctly with valid input")
        void testCalculateTotalHappyPath() {
            // TODO: Implement happy path test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should handle empty collection")
        void testWithEmptyCollection() {
            // Verify behavior with empty list/set/map
            // TODO: Implement test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should handle single element in collection")
        void testWithSingleElement() {
            // Verify behavior with one item
            // TODO: Implement test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should handle multiple elements")
        void testWithMultipleElements() {
            // Verify behavior with multiple items
            // TODO: Implement test
            fail("Not yet implemented");
        }
    }
    
    @Nested
    @DisplayName("findById tests")
    class FindByIdTests {
        
        @Test
        @DisplayName("Happy path - should work correctly with valid input")
        void testFindByIdHappyPath() {
            // TODO: Implement happy path test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should return empty Optional when appropriate")
        void testReturnsEmpty() {
            // Verify Optional.empty() case
            // TODO: Implement test
            fail("Not yet implemented");
        }
        
        @Test
        @DisplayName("Should return present Optional with value")
        void testReturnsPresent() {
            // Verify Optional.of() case
            // TODO: Implement test
            fail("Not yet implemented");
        }
    }
}
```

### 3. Basic Usage - Manual Test Generation

Generate tests for a specific class:

```java
// Example source class: src/main/java/com/example/Calculator.java
package com.example;

public class Calculator {
    public int add(int a, int b) {
        return a + b;
    }
    
    public int subtract(int a, int b) {
        return a - b;
    }
    
    public double divide(double a, double b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
}
```

**Using the TestGenerator programmatically:**

```java
import com.junit.generator.core.TestGenerator;

public class Example {
    public static void main(String[] args) {
        TestGenerator generator = new TestGenerator();
        
        // Generate test for Calculator class
        String testCode = generator.generateJUnitTest("com.example.Calculator");
        System.out.println(testCode);
        
        // Or generate using Class object
        String testCode2 = generator.generateJUnitTest(Calculator.class);
        
        // Save to file
        generator.generateTestContent("src/main/java/com/example/Calculator.java", 
                                    "src/test/java/com/example/CalculatorTest.java");
    }
}
```

**Generated test class:**

```java
package com.example;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Calculator Tests")
class CalculatorTest {

    private Calculator calculator;

    @BeforeEach
    void setUp() {
        calculator = new Calculator();
    }

    @Test
    @DisplayName("Should add two positive numbers")
    void testAdd() {
        int result = calculator.add(2, 3);
        assertEquals(5, result);
    }

    @Test
    @DisplayName("Should subtract two numbers")
    void testSubtract() {
        int result = calculator.subtract(5, 3);
        assertEquals(2, result);
    }

    @Test
    @DisplayName("Should divide two numbers")
    void testDivide() {
        double result = calculator.divide(10.0, 2.0);
        assertEquals(5.0, result, 0.001);
    }

    @Test
    @DisplayName("Should throw exception when dividing by zero")
    void testDivideByZero() {
        assertThrows(IllegalArgumentException.class, () -> {
            calculator.divide(10.0, 0.0);
        });
    }
}
```

### 3. File Monitoring and Automatic Test Generation

Set up automatic test generation when new classes are created:

```java
import com.junit.generator.util.FileWatcher;
import java.nio.file.Paths;

public class AutoTestGeneration {
    public static void main(String[] args) {
        FileWatcher watcher = new FileWatcher();
        
        // Start monitoring the source directory
        watcher.startWatching(Paths.get("src/main/java"), (path, eventType) -> {
            if (path.toString().endsWith(".java")) {
                System.out.println("New Java file detected: " + path);
                // Trigger test generation
                TestGenerator generator = new TestGenerator();
                String testPath = path.toString()
                    .replace("src/main/java", "src/test/java")
                    .replace(".java", "Test.java");
                generator.generateTestContent(path.toString(), testPath);
            }
        });
        
        // Keep the application running
        Runtime.getRuntime().addShutdownHook(new Thread(watcher::stopWatching));
        
        try {
            Thread.sleep(Long.MAX_VALUE);
        } catch (InterruptedException e) {
            watcher.stopWatching();
        }
    }
}
```

### 4. Advanced Usage - Custom Templates

Create custom test templates by modifying the FreeMarker template:

**Custom template example (custom-junit-template.ftl):**

```ftl
package ${packageName};

import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("${className} Tests")
@TestMethodOrder(OrderAnnotation.class)
class ${className}Test {

    @Mock
    private Dependency mockDependency;
    
    private ${className} ${classNameLower};

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        ${classNameLower} = new ${className}();
    }

    <#list methods as method>
    @Test
    @Order(${method_index + 1})
    @DisplayName("Should test ${method.name} method")
    void test${method.name?cap_first}() {
        // Given
        
        // When
        ${method.returnType} result = ${classNameLower}.${method.name}(${method.parameters});
        
        // Then
        <#if method.returnType != "void">
        assertNotNull(result);
        </#if>
    }
    
    </#list>
}
```

### 5. Integration with CI/CD

**GitHub Actions example (.github/workflows/test-generation.yml):**

```yaml
name: Auto Test Generation

on:
  push:
    paths:
      - 'src/main/java/**/*.java'

jobs:
  generate-tests:
    runs-on: ubuntu-latest
    
    steps:
    - uses: actions/checkout@v3
    
    - name: Set up JDK 21
      uses: actions/setup-java@v3
      with:
        java-version: '21'
        distribution: 'temurin'
        
    - name: Generate Tests
      run: |
        mvn com.junit.generator:junit-generator:generate
        
    - name: Run Tests
      run: mvn test
      
    - name: Commit generated tests
      run: |
        git config --local user.email "action@github.com"
        git config --local user.name "GitHub Action"
        git add src/test/java/
        git diff --staged --quiet || git commit -m "Auto-generated tests"
        git push
```

### 6. Maven Goal Usage

Run the plugin directly from command line:

```bash
# Generate tests for all classes
mvn junit-generator:generate

# Generate tests for specific package
mvn junit-generator:generate -DpackageName=com.example.service

# Generate tests with custom template
mvn junit-generator:generate -DtemplatePath=custom-template.ftl

# Clean and regenerate all tests
mvn clean junit-generator:generate
```

### 7. IDE Integration

**IntelliJ IDEA Integration:**

1. Add the plugin to your Maven configuration
2. Create a run configuration:
   - Name: "Generate JUnit Tests"
   - Command: `junit-generator:generate`
   - Working directory: `$PROJECT_DIR$`

**VS Code Integration:**

Add to `.vscode/tasks.json`:

```json
{
    "version": "2.0.0",
    "tasks": [
        {
            "label": "Generate JUnit Tests",
            "type": "shell",
            "command": "mvn",
            "args": ["junit-generator:generate"],
            "group": "build",
            "presentation": {
                "echo": true,
                "reveal": "always",
                "focus": false,
                "panel": "shared"
            }
        }
    ]
}
```

## Configuration Options

The JUnit Generator plugin supports various configuration options:

| Option | Description | Default Value |
|--------|-------------|---------------|
| `sourceDirectory` | Source code directory to scan | `src/main/java` |
| `testDirectory` | Output directory for generated tests | `src/test/java` |
| `templatePath` | Custom template file path | Built-in template |
| `packageName` | Specific package to process | All packages |
| `includePrivateMethods` | Generate tests for private methods | `false` |
| `generateMockito` | Include Mockito annotations | `true` |
| `testClassSuffix` | Suffix for test class names | `Test` |

**Example configuration:**

```xml
<configuration>
    <sourceDirectory>src/main/java</sourceDirectory>
    <testDirectory>src/test/java</testDirectory>
    <templatePath>custom-template.ftl</templatePath>
    <includePrivateMethods>false</includePrivateMethods>
    <generateMockito>true</generateMockito>
    <testClassSuffix>Test</testClassSuffix>
</configuration>
```

## Best Practices

1. **Review Generated Tests**: Always review and customize generated tests to ensure they meet your specific requirements
2. **Add Meaningful Assertions**: Enhance generated tests with meaningful assertions and test data
3. **Mock Dependencies**: Use the generated Mockito scaffolding to properly mock dependencies
4. **Test Edge Cases**: Add additional test methods for edge cases and error conditions
5. **Maintain Templates**: Keep your custom templates updated with your team's coding standards

## Troubleshooting

### Common Issues

**Issue: Plugin not found**
```bash
# Solution: Ensure plugin is installed in local repository
mvn clean install
```

**Issue: Tests not generating**
```bash
# Check if source directory exists and contains Java files
ls -la src/main/java/

# Verify plugin configuration in pom.xml
mvn help:effective-pom | grep junit-generator
```

**Issue: Template errors**
```bash
# Validate FreeMarker template syntax
# Check template path in configuration
```

### Debug Mode

Enable debug logging to troubleshoot issues:

```xml
<configuration>
    <debug>true</debug>
    <verbose>true</verbose>
</configuration>
```

## Performance Considerations

- **Large Projects**: For projects with many classes, consider using package-specific generation
- **File Watching**: File monitoring uses minimal resources but can be disabled if not needed
- **Template Caching**: Templates are cached for better performance during batch generation
- **Parallel Processing**: The plugin supports parallel test generation for faster execution

## Changelog

### Version 1.0.0-SNAPSHOT
- Initial release with Java 21 support
- JUnit 5 test generation
- Maven plugin integration
- File monitoring capabilities
- FreeMarker template support
- Comprehensive reflection utilities

## API Reference

### Core Classes

**TestGenerator**
- `generateJUnitTest(String className)`: Generate test for class by name
- `generateJUnitTest(Class<?> clazz)`: Generate test for Class object
- `generateTestContent(String sourcePath, String testPath)`: Generate and save test file

**FileWatcher**
- `startWatching(Path directory, FileChangeListener listener)`: Start monitoring directory
- `stopWatching()`: Stop file monitoring
- `isWatching()`: Check if currently monitoring

**ClassAnalyzer**
- `analyzeClass(String className)`: Analyze class structure
- `isPublicClass(String className)`: Check if class is public
- `hasDefaultConstructor(Class<?> clazz)`: Check for default constructor

**ReflectionUtils**
- `getDeclaredMethods(Class<?> clazz)`: Get all declared methods
- `getDeclaredFields(Class<?> clazz)`: Get all declared fields
- `invokeMethod(Object object, Method method, Object... args)`: Invoke method safely
- `getFieldValue(Object object, String fieldName)`: Get field value
- `setFieldValue(Object object, String fieldName, Object value)`: Set field value

## Contributing

We welcome contributions! Please follow these guidelines:

1. **Fork the Repository**: Create your own fork of the project
2. **Create a Feature Branch**: `git checkout -b feature/your-feature-name`
3. **Write Tests**: Ensure your changes are well-tested
4. **Follow Code Style**: Use consistent formatting and naming conventions
5. **Update Documentation**: Update README and JavaDoc as needed
6. **Submit Pull Request**: Create a detailed pull request with description of changes

### Development Setup

```bash
# Clone the repository
git clone <repository-url>
cd junit-generator

# Build and test
mvn clean compile test

# Run integration tests
mvn integration-test

# Install locally for testing
mvn clean install
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=ReflectionUtilsTest

# Run tests with coverage
mvn test jacoco:report
```

## License

This project is licensed under the MIT License. See the [LICENSE](LICENSE) file for more details.

## Support

- **Issues**: Report bugs and request features on [GitHub Issues](https://github.com/your-repo/junit-generator/issues)
- **Documentation**: Check the [Wiki](https://github.com/your-repo/junit-generator/wiki) for detailed documentation
- **Community**: Join our [Discussions](https://github.com/your-repo/junit-generator/discussions) for questions and tips

## Acknowledgments

- Built with Java 21 LTS for modern development
- Uses JUnit 5 for comprehensive testing framework
- Powered by FreeMarker for flexible template processing
- Integrated with Maven for seamless build management# junit-test-generator
