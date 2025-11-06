package com.junit.generator.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

class FileWatcherTest {

    private FileWatcher fileWatcher;
    
    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        // Use a temporary directory for testing
        fileWatcher = new FileWatcher(tempDir.toString());
    }

    @AfterEach
    void tearDown() {
        if (fileWatcher != null && fileWatcher.isWatching()) {
            fileWatcher.stopWatching();
        }
    }

    @Test
    void testConstructor() {
        // Test that FileWatcher can be created with a directory path
        FileWatcher watcher = new FileWatcher("src/main/java");
        assertNotNull(watcher, "FileWatcher should be created successfully");
        assertEquals(Path.of("src/main/java"), watcher.getWatchedPath(), "Watched path should match constructor argument");
    }

    @Test
    void testStartWatching() {
        // Test starting the file watcher
        assertFalse(fileWatcher.isWatching(), "Should not be watching initially");
        
        boolean started = fileWatcher.startWatching();
        assertTrue(started, "Should successfully start watching");
        assertTrue(fileWatcher.isWatching(), "Should be watching after start");
        
        // Try to start again - should return false as already watching
        boolean startedAgain = fileWatcher.startWatching();
        assertFalse(startedAgain, "Should not start watching again when already watching");
    }

    @Test
    void testStopWatching() {
        // Test stopping the file watcher
        fileWatcher.startWatching();
        assertTrue(fileWatcher.isWatching(), "Should be watching after start");
        
        fileWatcher.stopWatching();
        
        // Give it a moment to stop
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        assertFalse(fileWatcher.isWatching(), "Should not be watching after stop");
    }

    @Test
    void testStopWatchingWhenNotWatching() {
        // Test stopping when not watching (should not throw exception)
        assertFalse(fileWatcher.isWatching(), "Should not be watching initially");
        
        assertDoesNotThrow(() -> fileWatcher.stopWatching(), "Should not throw exception when stopping while not watching");
        
        assertFalse(fileWatcher.isWatching(), "Should still not be watching");
    }

    @Test
    void testFileChangeTriggers() {
        // Test the simulated file change functionality
        assertFalse(fileWatcher.isFileChangeTriggered(), "Should not have file change triggered initially");
        
        fileWatcher.onFileChange("src/main/java/com/example/MyClass.java");
        
        assertTrue(fileWatcher.isFileChangeTriggered(), "Should have file change triggered after onFileChange");
    }

    @Test
    void testResetFileChangeFlag() {
        // Test resetting the file change flag
        fileWatcher.onFileChange("test.java");
        assertTrue(fileWatcher.isFileChangeTriggered(), "Should have file change triggered");
        
        fileWatcher.resetFileChangeFlag();
        assertFalse(fileWatcher.isFileChangeTriggered(), "Should not have file change triggered after reset");
    }

    @Test
    void testGetWatchedPath() {
        // Test getting the watched path
        Path watchedPath = fileWatcher.getWatchedPath();
        assertNotNull(watchedPath, "Watched path should not be null");
        assertEquals(tempDir, watchedPath, "Watched path should match the temp directory");
    }

    @Test
    void testMultipleFileChanges() {
        // Test multiple file change simulations
        assertFalse(fileWatcher.isFileChangeTriggered(), "Should not have file change triggered initially");
        
        fileWatcher.onFileChange("file1.java");
        assertTrue(fileWatcher.isFileChangeTriggered(), "Should have file change triggered after first change");
        
        fileWatcher.resetFileChangeFlag();
        assertFalse(fileWatcher.isFileChangeTriggered(), "Should not have file change triggered after reset");
        
        fileWatcher.onFileChange("file2.java");
        assertTrue(fileWatcher.isFileChangeTriggered(), "Should have file change triggered after second change");
    }

    @Test
    void testWatchingLifecycle() {
        // Test the complete lifecycle of watching
        assertFalse(fileWatcher.isWatching(), "Should not be watching initially");
        
        // Start watching
        assertTrue(fileWatcher.startWatching(), "Should start watching successfully");
        assertTrue(fileWatcher.isWatching(), "Should be watching");
        
        // Stop watching
        fileWatcher.stopWatching();
        
        // Wait a bit for the stop to complete
        try {
            Thread.sleep(100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        assertFalse(fileWatcher.isWatching(), "Should not be watching after stop");
        
        // Start again
        assertTrue(fileWatcher.startWatching(), "Should be able to start watching again");
        assertTrue(fileWatcher.isWatching(), "Should be watching again");
    }

    @Test
    void testFileWatcherWithNonExistentDirectory() {
        // Test FileWatcher with a non-existent directory
        FileWatcher badWatcher = new FileWatcher("/non/existent/directory");
        assertNotNull(badWatcher, "FileWatcher should be created even with non-existent directory");
        
        // Starting should fail gracefully
        boolean started = badWatcher.startWatching();
        assertFalse(started, "Should not be able to start watching non-existent directory");
        assertFalse(badWatcher.isWatching(), "Should not be watching after failed start");
    }
}