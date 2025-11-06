package com.junit.generator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TestGeneratorTest {

    private TestGenerator testGenerator;

    @BeforeEach
    void setUp() {
        testGenerator = new TestGenerator();
    }

    @Test
    void testGenerateJUnitTestWithExistingClass() {
        // Test with a real class that exists
        String className = "java.lang.String";
        String generatedTest = testGenerator.generateJUnitTest(className);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("import org.junit.jupiter.api.Test"), "Should contain JUnit imports");
        assertTrue(generatedTest.contains("public class StringTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotations");
    }

    @Test
    void testGenerateJUnitTestWithNonExistentClass() {
        // Test case for a class that doesn't exist
        String className = "com.example.NonExistentClass";
        String generatedTest = testGenerator.generateJUnitTest(className);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class NonExistentClassTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("// No methods to test"), "Should indicate no methods to test");
        assertTrue(generatedTest.contains("testPlaceholder"), "Should contain placeholder test");
    }

    @Test
    void testGenerateJUnitTestWithSimpleClassName() {
        // Test case for a simple class name without package
        String className = "EmptyClass";
        String generatedTest = testGenerator.generateJUnitTest(className);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class EmptyClassTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotation");
    }

    @Test
    void testGenerateTestContentWithClass() {
        // Test the generateTestContent method with a Class object
        Class<?> testClass = String.class;
        String generatedTest = testGenerator.generateTestContent(testClass);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class StringTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotations");
        assertTrue(generatedTest.contains("import static org.junit.jupiter.api.Assertions.*"), "Should contain assertions import");
    }

    @Test
    void testGenerateTestContentWithClassHavingMethods() {
        // Test with a class that has public methods
        Class<?> testClass = StringBuilder.class;
        String generatedTest = testGenerator.generateTestContent(testClass);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class StringBuilderTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotations");
        
        // StringBuilder has public methods, so should have test methods
        assertTrue(generatedTest.contains("public void test"), "Should contain test methods");
    }

    @Test
    void testGenerateTestContentWithObjectClass() {
        // Test with Object class (has some public methods)
        Class<?> testClass = Object.class;
        String generatedTest = testGenerator.generateTestContent(testClass);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class ObjectTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotations");
    }

    @Test
    void testGenerateJUnitTestWithArrayList() {
        // Test with ArrayList which has many public methods
        String className = "java.util.ArrayList";
        String generatedTest = testGenerator.generateJUnitTest(className);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        assertTrue(generatedTest.contains("public class ArrayListTest"), "Should contain test class declaration");
        assertTrue(generatedTest.contains("@Test"), "Should contain @Test annotations");
        assertTrue(generatedTest.contains("public void test"), "Should contain test methods");
        
        // ArrayList has many methods, so should have multiple test methods
        int testMethodCount = countOccurrences(generatedTest, "@Test");
        assertTrue(testMethodCount > 1, "Should have multiple test methods for ArrayList");
    }

    @Test
    void testGenerateTestContentFormatting() {
        // Test that the generated content is properly formatted
        String className = "java.lang.Integer";
        String generatedTest = testGenerator.generateJUnitTest(className);
        
        assertNotNull(generatedTest, "Generated test should not be null");
        
        // Check for proper imports
        assertTrue(generatedTest.contains("import static org.junit.jupiter.api.Assertions.*"), "Should have assertions import");
        assertTrue(generatedTest.contains("import org.junit.jupiter.api.BeforeEach"), "Should have BeforeEach import");
        assertTrue(generatedTest.contains("import org.junit.jupiter.api.Test"), "Should have Test import");
        
        // Check for proper class structure
        assertTrue(generatedTest.contains("public class IntegerTest {"), "Should have proper class declaration");
        assertTrue(generatedTest.endsWith("}\n"), "Should end with closing brace");
        
        // Check for proper method formatting
        String[] lines = generatedTest.split("\n");
        boolean foundTestMethod = false;
        for (String line : lines) {
            if (line.trim().startsWith("public void test")) {
                foundTestMethod = true;
                break;
            }
        }
        assertTrue(foundTestMethod, "Should contain properly formatted test methods");
    }

    /**
     * Helper method to count occurrences of a substring in a string.
     */
    private int countOccurrences(String text, String substring) {
        int count = 0;
        int index = 0;
        while ((index = text.indexOf(substring, index)) != -1) {
            count++;
            index += substring.length();
        }
        return count;
    }
}