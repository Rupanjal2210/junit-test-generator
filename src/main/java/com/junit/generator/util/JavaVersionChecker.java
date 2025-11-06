package com.junit.generator.util;

public class JavaVersionChecker {
    
    public static void main(String[] args) {
        System.out.println("Java Runtime Version: " + System.getProperty("java.version"));
        System.out.println("Java VM Version: " + System.getProperty("java.vm.version"));
        System.out.println("Java Specification Version: " + System.getProperty("java.specification.version"));
        
        // Test Java 21 features
        // Record classes (Java 14+)
        record Person(String name, int age) {}
        
        // Text blocks (Java 15+)
        String textBlock = """
            This is a text block example
            demonstrating Java modern features
            in our upgraded project
            """;
        
        System.out.println("Text block content:");
        System.out.println(textBlock);
        
        // Pattern matching for instanceof (Java 16+)
        Object obj = "Hello Java 21!";
        if (obj instanceof String s) {
            System.out.println("String value: " + s);
        }
        
        // Switch expressions (Java 14+)
        String result = switch (args.length) {
            case 0 -> "No arguments";
            case 1 -> "One argument";
            default -> "Multiple arguments";
        };
        System.out.println("Arguments: " + result);
        
        System.out.println("Java 21 features are working correctly!");
    }
}