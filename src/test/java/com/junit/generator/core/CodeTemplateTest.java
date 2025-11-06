package com.junit.generator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class CodeTemplateTest {

    private CodeTemplate codeTemplate;

    @BeforeEach
    void setUp() {
        codeTemplate = new CodeTemplate();
    }

    @Test
    void testGenerateJUnitTemplate() {
        String className = "SampleClass";
        String actualOutput = codeTemplate.generateJUnitTemplate(className);
        
        assertNotNull(actualOutput, "Generated template should not be null");
        assertTrue(actualOutput.contains("SampleClassTest"), "Template should contain test class name");
        assertTrue(actualOutput.contains("public class SampleClassTest"), "Template should contain test class declaration");
        assertTrue(actualOutput.contains("@Test"), "Template should contain @Test annotation");
        assertTrue(actualOutput.contains("import org.junit.jupiter.api.Test"), "Template should contain JUnit imports");
        assertTrue(actualOutput.contains("testSampleClass"), "Template should contain test method");
    }

    @Test
    void testGenerateJUnitTemplateWithNull() {
        assertThrows(IllegalArgumentException.class, () -> {
            codeTemplate.generateJUnitTemplate(null);
        }, "Should throw IllegalArgumentException for null class name");
    }

    @Test
    void testGenerateJUnitTemplateWithEmptyString() {
        assertThrows(IllegalArgumentException.class, () -> {
            codeTemplate.generateJUnitTemplate("");
        }, "Should throw IllegalArgumentException for empty class name");
    }

    @Test
    void testGenerateJUnitTemplateWithWhitespace() {
        assertThrows(IllegalArgumentException.class, () -> {
            codeTemplate.generateJUnitTemplate("   ");
        }, "Should throw IllegalArgumentException for whitespace-only class name");
    }

    @Test
    void testGenerateBasicTemplate() {
        String className = "BasicClass";
        String actualOutput = codeTemplate.generateBasicTemplate(className);
        
        assertNotNull(actualOutput, "Basic template should not be null");
        assertTrue(actualOutput.contains("BasicClassTest"), "Basic template should contain test class name");
        assertTrue(actualOutput.contains("testBasicClass"), "Basic template should contain test method");
    }

    @Test
    void testGenerateBasicTemplateWithNullOrEmpty() {
        String nullResult = codeTemplate.generateBasicTemplate(null);
        String emptyResult = codeTemplate.generateBasicTemplate("");
        
        assertEquals("", nullResult, "Basic template with null should return empty string");
        assertEquals("", emptyResult, "Basic template with empty string should return empty string");
    }

    @Test
    void testGetTemplate() {
        String template = codeTemplate.getTemplate();
        
        assertNotNull(template, "Template should not be null");
        assertTrue(template.contains("%s"), "Template should contain format placeholders");
        assertTrue(template.contains("@Test"), "Template should contain @Test annotation");
        assertTrue(template.contains("import org.junit.jupiter.api.Test"), "Template should contain imports");
    }

    @Test
    void testTemplateFormatting() {
        String className = "MyTestClass";
        String generated = codeTemplate.generateJUnitTemplate(className);
        
        // Verify proper formatting
        String[] lines = generated.split("\n");
        assertTrue(lines.length > 5, "Generated template should have multiple lines");
        
        // Check specific formatting
        boolean foundClassDeclaration = false;
        boolean foundTestMethod = false;
        
        for (String line : lines) {
            if (line.contains("public class MyTestClassTest")) {
                foundClassDeclaration = true;
            }
            if (line.contains("public void testMyTestClass")) {
                foundTestMethod = true;
            }
        }
        
        assertTrue(foundClassDeclaration, "Should contain proper class declaration");
        assertTrue(foundTestMethod, "Should contain proper test method declaration");
    }
}