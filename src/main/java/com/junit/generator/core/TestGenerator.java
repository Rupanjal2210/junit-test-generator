package com.junit.generator.core;

import com.junit.generator.util.ReflectionUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TestGenerator {

    private static final String TEST_SUFFIX = "Test";
    private final EdgeCaseDetector edgeCaseDetector;
    private final ClassAnalyzer classAnalyzer;

    public TestGenerator() {
        this.edgeCaseDetector = new EdgeCaseDetector();
        this.classAnalyzer = new ClassAnalyzer();
    }

    public void generateTestClass(Class<?> clazz) {
        String testClassName = clazz.getSimpleName() + TEST_SUFFIX;
        String testClassContent = generateTestClassContent(clazz);
        writeTestClassToFile(testClassName, testClassContent);
    }

    /**
     * Generates JUnit test content for the given class name.
     * @param className the fully qualified class name
     * @return the generated test content as a string
     */
    public String generateJUnitTest(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return generateTestClassContent(clazz);
        } catch (ClassNotFoundException e) {
            // Return a basic template if class is not found
            return generateBasicTestTemplate(className);
        }
    }

    /**
     * Generates test content for a given Class object.
     * @param clazz the Class object to generate tests for
     * @return the generated test content as a string
     */
    public String generateTestContent(Class<?> clazz) {
        return generateTestClassContent(clazz);
    }

    /**
     * Generates enhanced test content with edge case detection for a given Class object.
     * @param clazz the Class object to generate tests for
     * @param sourcePath optional path to source file for AST-based analysis
     * @return the generated test content as a string
     */
    public String generateEnhancedTestContent(Class<?> clazz, Path sourcePath) {
        return generateEnhancedTestClassContent(clazz, sourcePath);
    }

    /**
     * Analyzes methods and generates comprehensive test scenarios including edge cases.
     * @param clazz the class to analyze
     * @param sourcePath optional path to source file for deep analysis
     * @return map of method names to their analysis results
     */
    public Map<String, MethodAnalysisResult> analyzeMethodsWithEdgeCases(Class<?> clazz, Path sourcePath) {
        Map<String, MethodAnalysisResult> analysisResults = new HashMap<>();
        
        Method[] methods = clazz.getDeclaredMethods();
        for (Method method : methods) {
            if (ReflectionUtils.isPublic(method)) {
                // Combine pattern-based edge case detection
                List<TestCase> patternEdgeCases = edgeCaseDetector.detectEdgeCases(method);
                
                // If source file available, add AST-based analysis
                MethodAnalysisResult result;
                if (sourcePath != null) {
                    result = classAnalyzer.analyzeMethodLogic(method, sourcePath);
                    // Merge pattern-based edge cases
                    patternEdgeCases.forEach(result::addEdgeCase);
                } else {
                    result = new MethodAnalysisResult(method);
                    patternEdgeCases.forEach(result::addEdgeCase);
                }
                
                analysisResults.put(method.getName(), result);
            }
        }
        
        return analysisResults;
    }

    /**
     * Generates a basic test template when the class cannot be loaded.
     * @param className the class name
     * @return basic test template
     */
    private String generateBasicTestTemplate(String className) {
        String simpleClassName = extractSimpleClassName(className);
        StringBuilder content = new StringBuilder();
        content.append("import static org.junit.jupiter.api.Assertions.*;\n");
        content.append("import org.junit.jupiter.api.BeforeEach;\n");
        content.append("import org.junit.jupiter.api.Test;\n\n");
        content.append("public class ").append(simpleClassName).append(TEST_SUFFIX).append(" {\n\n");
        content.append("    // No methods to test\n");
        content.append("    @Test\n");
        content.append("    public void testPlaceholder() {\n");
        content.append("        // TODO: Add tests when class is available\n");
        content.append("        fail(\"Not yet implemented\");\n");
        content.append("    }\n\n");
        content.append("}\n");
        return content.toString();
    }

    /**
     * Extracts simple class name from fully qualified class name.
     * @param className the fully qualified class name
     * @return the simple class name
     */
    private String extractSimpleClassName(String className) {
        if (className == null || className.isEmpty()) {
            return "Unknown";
        }
        int lastDot = className.lastIndexOf('.');
        return lastDot >= 0 ? className.substring(lastDot + 1) : className;
    }

    private String generateTestClassContent(Class<?> clazz) {
        StringBuilder content = new StringBuilder();
        content.append("import static org.junit.jupiter.api.Assertions.*;\n");
        content.append("import org.junit.jupiter.api.BeforeEach;\n");
        content.append("import org.junit.jupiter.api.Test;\n\n");
        content.append("public class ").append(clazz.getSimpleName()).append(TEST_SUFFIX).append(" {\n\n");

        // Get public methods
        Method[] methods = clazz.getDeclaredMethods();
        boolean hasPublicMethods = false;

        // Generate test methods for each public method in the class
        for (Method method : methods) {
            if (ReflectionUtils.isPublic(method)) {
                hasPublicMethods = true;
                content.append("    @Test\n");
                content.append("    public void test").append(capitalizeFirst(method.getName())).append("() {\n");
                content.append("        // TODO: Implement test for ").append(method.getName()).append("\n");
                content.append("        fail(\"Not yet implemented\");\n");
                content.append("    }\n\n");
            }
        }

        // If no public methods found, add a placeholder
        if (!hasPublicMethods) {
            content.append("    // No public methods to test\n");
            content.append("    @Test\n");
            content.append("    public void testClassExists() {\n");
            content.append("        // TODO: Add meaningful tests\n");
            content.append("        assertNotNull(new ").append(clazz.getSimpleName()).append("());\n");
            content.append("    }\n\n");
        }

        content.append("}\n");
        return content.toString();
    }

    private String generateEnhancedTestClassContent(Class<?> clazz, Path sourcePath) {
        StringBuilder content = new StringBuilder();
        content.append("import static org.junit.jupiter.api.Assertions.*;\n");
        content.append("import org.junit.jupiter.api.BeforeEach;\n");
        content.append("import org.junit.jupiter.api.Test;\n");
        content.append("import org.junit.jupiter.api.DisplayName;\n");
        content.append("import org.junit.jupiter.api.Nested;\n\n");
        content.append("@DisplayName(\"").append(clazz.getSimpleName()).append(" Tests\")\n");
        content.append("public class ").append(clazz.getSimpleName()).append(TEST_SUFFIX).append(" {\n\n");

        // Get analysis results with edge cases
        Map<String, MethodAnalysisResult> analysisResults = analyzeMethodsWithEdgeCases(clazz, sourcePath);

        if (analysisResults.isEmpty()) {
            content.append("    // No public methods to test\n");
            content.append("    @Test\n");
            content.append("    @DisplayName(\"Class should exist\")\n");
            content.append("    public void testClassExists() {\n");
            content.append("        assertNotNull(new ").append(clazz.getSimpleName()).append("());\n");
            content.append("    }\n\n");
        } else {
            // Generate nested test classes for each method with edge cases
            for (Map.Entry<String, MethodAnalysisResult> entry : analysisResults.entrySet()) {
                String methodName = entry.getKey();
                MethodAnalysisResult analysis = entry.getValue();
                List<TestCase> edgeCases = analysis.getEdgeCases();

                content.append("    @Nested\n");
                content.append("    @DisplayName(\"").append(methodName).append(" tests\")\n");
                content.append("    class ").append(capitalizeFirst(methodName)).append("Tests {\n\n");

                // Happy path test
                content.append("        @Test\n");
                content.append("        @DisplayName(\"Happy path - should work correctly with valid input\")\n");
                content.append("        void test").append(capitalizeFirst(methodName)).append("HappyPath() {\n");
                content.append("            // TODO: Implement happy path test for ").append(methodName).append("\n");
                content.append("            fail(\"Not yet implemented\");\n");
                content.append("        }\n\n");

                // Edge case tests
                for (TestCase testCase : edgeCases) {
                    content.append("        @Test\n");
                    content.append("        @DisplayName(\"").append(testCase.getDescription()).append("\")\n");
                    content.append("        void ").append(testCase.getName()).append("() {\n");
                    if (testCase.getAssertionHint() != null) {
                        content.append("            // ").append(testCase.getAssertionHint()).append("\n");
                    }
                    if (testCase.getExpectedException() != null) {
                        content.append("            assertThrows(").append(testCase.getExpectedException())
                               .append(".class, () -> {\n");
                        content.append("                // TODO: Call method that should throw exception\n");
                        content.append("            });\n");
                    } else {
                        content.append("            // TODO: Implement test\n");
                        content.append("            fail(\"Not yet implemented\");\n");
                    }
                    content.append("        }\n\n");
                }

                content.append("    }\n\n");
            }
        }

        content.append("}\n");
        return content.toString();
    }

    /**
     * Capitalizes the first letter of a string.
     * @param str the string to capitalize
     * @return the capitalized string
     */
    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }

    private void writeTestClassToFile(String testClassName, String content) {
        File file = new File("src/test/java/com/junit/generator/core/" + testClassName + ".java");
        try (FileWriter writer = new FileWriter(file)) {
            writer.write(content);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}