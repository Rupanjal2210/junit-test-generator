package com.junit.generator.util;

import com.junit.generator.core.CodeTemplate;

public class TemplateDemo {
    
    public static void main(String[] args) {
        CodeTemplate template = new CodeTemplate();
        
        String className = args.length > 0 ? args[0] : "SampleClass";
        
        System.out.println("=== Generated JUnit Test Template for: " + className + " ===");
        System.out.println();
        System.out.println(template.generateJUnitTemplate(className));
        System.out.println();
        System.out.println("=== End of Template ===");
    }
}