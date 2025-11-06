package com.junit.generator.core;

public class CodeTemplate {
    public static final String JUNIT_TEST_TEMPLATE = 
        "import org.junit.jupiter.api.Test;\n" +
        "import static org.junit.jupiter.api.Assertions.*;\n\n" +
        "public class %sTest {\n\n" +
        "    @Test\n" +
        "    public void test%s() {\n" +
        "        // TODO: Implement test\n" +
        "        fail(\"Not yet implemented\");\n" +
        "    }\n" +
        "}\n";

    /**
     * Generates a JUnit test template for the given class name.
     * @param className the name of the class to generate a test for
     * @return the generated JUnit test code
     * @throws IllegalArgumentException if className is null or empty
     */
    public String generateJUnitTemplate(String className) {
        if (className == null) {
            throw new IllegalArgumentException("Class name cannot be null");
        }
        if (className.trim().isEmpty()) {
            throw new IllegalArgumentException("Class name cannot be empty");
        }
        
        return String.format(JUNIT_TEST_TEMPLATE, className, className);
    }

    /**
     * Generates a basic JUnit test template with default content.
     * @param className the name of the class to generate a test for
     * @return the generated JUnit test code
     */
    public String generateBasicTemplate(String className) {
        if (className == null || className.trim().isEmpty()) {
            return "";
        }
        
        return String.format(JUNIT_TEST_TEMPLATE, className, className);
    }

    /**
     * Gets the raw template string.
     * @return the JUnit test template
     */
    public String getTemplate() {
        return JUNIT_TEST_TEMPLATE;
    }
}