package com.junit.generator.core;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

public class ClassAnalyzer {

    public List<String> analyzeClass(String className) {
        List<String> methodNames = new ArrayList<>();
        try {
            Class<?> clazz = Class.forName(className);
            Method[] methods = clazz.getDeclaredMethods();
            for (Method method : methods) {
                methodNames.add(method.getName());
            }
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        return methodNames;
    }

    public boolean isPublicClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return (clazz.getModifiers() & java.lang.reflect.Modifier.PUBLIC) != 0;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean hasDefaultConstructor(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            return clazz.getDeclaredConstructor() != null;
        } catch (NoSuchMethodException | ClassNotFoundException e) {
            return false;
        }
    }

    // Alias method for backward compatibility
    public List<String> analyze(String className) {
        return analyzeClass(className);
    }
}