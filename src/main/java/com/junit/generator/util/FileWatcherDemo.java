package com.junit.generator.util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class FileWatcherDemo {
    
    public static void main(String[] args) throws IOException, InterruptedException {
        // Create a temporary directory for demonstration
        Path tempDir = Files.createTempDirectory("filewatcher-demo");
        System.out.println("Demo directory: " + tempDir);
        
        FileWatcher watcher = new FileWatcher(tempDir.toString());
        
        System.out.println("=== FileWatcher Demo ===");
        System.out.println("1. Starting file watcher...");
        
        boolean started = watcher.startWatching();
        System.out.println("   Watcher started: " + started);
        System.out.println("   Is watching: " + watcher.isWatching());
        
        System.out.println("\n2. Simulating file changes...");
        watcher.onFileChange("TestClass.java");
        System.out.println("   File change triggered: " + watcher.isFileChangeTriggered());
        
        System.out.println("\n3. Resetting change flag...");
        watcher.resetFileChangeFlag();
        System.out.println("   File change triggered after reset: " + watcher.isFileChangeTriggered());
        
        System.out.println("\n4. Stopping file watcher...");
        watcher.stopWatching();
        
        // Wait a moment for the watcher to stop
        Thread.sleep(200);
        
        System.out.println("   Is watching after stop: " + watcher.isWatching());
        
        System.out.println("\n5. Testing restart...");
        boolean restarted = watcher.startWatching();
        System.out.println("   Watcher restarted: " + restarted);
        System.out.println("   Is watching: " + watcher.isWatching());
        
        watcher.stopWatching();
        Thread.sleep(200);
        
        // Clean up
        try {
            Files.deleteIfExists(tempDir);
        } catch (IOException e) {
            System.out.println("Could not delete temp directory: " + e.getMessage());
        }
        
        System.out.println("\n=== Demo Complete ===");
    }
}