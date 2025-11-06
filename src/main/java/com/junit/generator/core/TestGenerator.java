package com.junit.generator.core;

import com.junit.generator.util.ReflectionUtils;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Method;

public class TestGenerator {

    private static final String TEST_SUFFIX = "Test";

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