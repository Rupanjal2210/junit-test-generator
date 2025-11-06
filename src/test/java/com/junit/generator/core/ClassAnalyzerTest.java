package com.junit.generator.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

class ClassAnalyzerTest {

    private ClassAnalyzer classAnalyzer;

    @BeforeEach
    void setUp() {
        classAnalyzer = new ClassAnalyzer();
    }

    @Test
    void testAnalyzeClass() {
        // Test analyzing the String class
        List<String> methods = classAnalyzer.analyzeClass("java.lang.String");
        
        assertNotNull(methods, "Method list should not be null");
        assertFalse(methods.isEmpty(), "String class should have methods");
        assertTrue(methods.contains("length"), "String class should have length method");
        assertTrue(methods.contains("charAt"), "String class should have charAt method");
    }

    @Test
    void testAnalyzeClassWithAlias() {
        // Test the alias method 'analyze'
        List<String> methods = classAnalyzer.analyze("java.lang.String");
        
        assertNotNull(methods, "Method list should not be null");
        assertFalse(methods.isEmpty(), "String class should have methods");
        
        // Should return the same result as analyzeClass
        List<String> directMethods = classAnalyzer.analyzeClass("java.lang.String");
        assertEquals(directMethods, methods, "analyze() should return same result as analyzeClass()");
    }

    @Test
    void testAnalyzeNonExistentClass() {
        // Test analyzing a non-existent class
        List<String> methods = classAnalyzer.analyzeClass("com.nonexistent.FakeClass");
        
        assertNotNull(methods, "Method list should not be null even for non-existent class");
        assertTrue(methods.isEmpty(), "Non-existent class should return empty method list");
    }

    @Test
    void testIsPublicClass() {
        // Test with a public class
        assertTrue(classAnalyzer.isPublicClass("java.lang.String"), "String class should be public");
        assertTrue(classAnalyzer.isPublicClass("java.util.ArrayList"), "ArrayList class should be public");
        
        // Test with non-existent class
        assertFalse(classAnalyzer.isPublicClass("com.nonexistent.FakeClass"), "Non-existent class should return false");
    }

    @Test
    void testHasDefaultConstructor() {
        // Test with classes that have default constructors
        assertTrue(classAnalyzer.hasDefaultConstructor("java.lang.Object"), "Object class should have default constructor");
        assertTrue(classAnalyzer.hasDefaultConstructor("java.util.ArrayList"), "ArrayList class should have default constructor");
        
        // Test with class that has a default constructor
        assertTrue(classAnalyzer.hasDefaultConstructor("java.lang.String"), "String class should have default constructor");
        
        // Test with non-existent class
        assertFalse(classAnalyzer.hasDefaultConstructor("com.nonexistent.FakeClass"), "Non-existent class should return false");
    }

    @Test
    void testAnalyzeClassAnalyzer() {
        // Test analyzing our own ClassAnalyzer class
        List<String> methods = classAnalyzer.analyzeClass("com.junit.generator.core.ClassAnalyzer");
        
        assertNotNull(methods, "Method list should not be null");
        assertTrue(methods.contains("analyzeClass"), "ClassAnalyzer should have analyzeClass method");
        assertTrue(methods.contains("isPublicClass"), "ClassAnalyzer should have isPublicClass method");
        assertTrue(methods.contains("hasDefaultConstructor"), "ClassAnalyzer should have hasDefaultConstructor method");
        assertTrue(methods.contains("analyze"), "ClassAnalyzer should have analyze method");
    }
}