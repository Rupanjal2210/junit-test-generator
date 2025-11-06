package com.junit.generator;

import com.junit.generator.core.ClassAnalyzer;
import com.junit.generator.core.TestGenerator;
import com.junit.generator.util.FileWatcher;

public class JUnitGeneratorPlugin {

    private final ClassAnalyzer classAnalyzer;
    private final TestGenerator testGenerator;
    private final FileWatcher fileWatcher;

    public JUnitGeneratorPlugin() {
        this.classAnalyzer = new ClassAnalyzer();
        this.testGenerator = new TestGenerator();
        // Default to watching current directory
        this.fileWatcher = new FileWatcher(".");
    }

    public void start() {
        fileWatcher.startWatching();
    }

    public void generateTestsForClass(String className) {
        try {
            Class<?> clazz = Class.forName(className);
            testGenerator.generateTestClass(clazz);
        } catch (ClassNotFoundException e) {
            System.err.println("Class not found: " + className);
            e.printStackTrace();
        }
    }
}