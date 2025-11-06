package com.junit.generator.util;

import com.junit.generator.core.TestGenerator;

public class TestGeneratorDemo {
    
    public static void main(String[] args) {
        TestGenerator generator = new TestGenerator();
        
        String className = args.length > 0 ? args[0] : "java.util.HashMap";
        
        System.out.println("=== Generated JUnit Test for: " + className + " ===");
        System.out.println();
        
        String testContent = generator.generateJUnitTest(className);
        System.out.println(testContent);
        
        System.out.println("=== End of Test ===");
    }
}