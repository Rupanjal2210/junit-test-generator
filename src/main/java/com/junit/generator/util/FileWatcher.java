package com.junit.generator.util;

import java.io.IOException;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class FileWatcher {

    private final Path pathToWatch;
    private WatchService watchService;
    private Thread watchThread;
    private final AtomicBoolean isWatching = new AtomicBoolean(false);
    private final AtomicBoolean fileChangeTriggered = new AtomicBoolean(false);

    public FileWatcher(String directory) {
        this.pathToWatch = Paths.get(directory);
    }

    /**
     * Starts watching the directory for file changes.
     * @return true if watching started successfully, false otherwise
     */
    public boolean startWatching() {
        if (isWatching.get()) {
            return false; // Already watching
        }

        try {
            watchService = FileSystems.getDefault().newWatchService();
            pathToWatch.register(watchService, 
                StandardWatchEventKinds.ENTRY_CREATE, 
                StandardWatchEventKinds.ENTRY_MODIFY,
                StandardWatchEventKinds.ENTRY_DELETE);

            isWatching.set(true);
            fileChangeTriggered.set(false);

            watchThread = new Thread(this::watchLoop);
            watchThread.setDaemon(true);
            watchThread.start();

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Stops watching the directory.
     */
    public void stopWatching() {
        if (!isWatching.get()) {
            return; // Not watching
        }

        isWatching.set(false);

        if (watchService != null) {
            try {
                watchService.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        if (watchThread != null) {
            watchThread.interrupt();
            try {
                watchThread.join(1000); // Wait up to 1 second
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    /**
     * Checks if the file watcher is currently watching.
     * @return true if watching, false otherwise
     */
    public boolean isWatching() {
        return isWatching.get();
    }

    /**
     * Simulates a file change event (useful for testing).
     * @param filePath the path of the file that changed
     */
    public void onFileChange(String filePath) {
        fileChangeTriggered.set(true);
        handleFileChange(Paths.get(filePath).getFileName(), "SIMULATED");
    }

    /**
     * Checks if a file change was triggered.
     * @return true if a file change was detected or simulated
     */
    public boolean isFileChangeTriggered() {
        return fileChangeTriggered.get();
    }

    /**
     * Resets the file change trigger flag.
     */
    public void resetFileChangeFlag() {
        fileChangeTriggered.set(false);
    }

    /**
     * Gets the path being watched.
     * @return the path being watched
     */
    public Path getWatchedPath() {
        return pathToWatch;
    }

    private void watchLoop() {
        try {
            while (isWatching.get()) {
                WatchKey key;
                try {
                    key = watchService.take();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                } catch (ClosedWatchServiceException e) {
                    break;
                }

                if (!isWatching.get()) {
                    break;
                }

                for (WatchEvent<?> event : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = event.kind();

                    if (kind == StandardWatchEventKinds.OVERFLOW) {
                        continue;
                    }

                    @SuppressWarnings("unchecked")
                    WatchEvent<Path> ev = (WatchEvent<Path>) event;
                    Path fileName = ev.context();

                    fileChangeTriggered.set(true);
                    handleFileChange(fileName, kind.name());
                }

                boolean valid = key.reset();
                if (!valid) {
                    break;
                }
            }
        } catch (Exception e) {
            if (isWatching.get()) {
                e.printStackTrace();
            }
        }
    }

    private void handleFileChange(Path fileName, String eventType) {
        // Trigger JUnit test generation logic here
        System.out.println("File " + fileName + " has been " + eventType);
        
        // Here you could add logic to trigger test generation
        // For example, if it's a .java file, generate corresponding test
        if (fileName.toString().endsWith(".java")) {
            System.out.println("Java file detected - could trigger test generation");
        }
    }
}