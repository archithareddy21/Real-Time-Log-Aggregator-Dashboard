package com.example.logagg;

import java.io.IOException;
import java.io.RandomAccessFile;
import java.nio.file.*;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;

import static java.nio.file.StandardWatchEventKinds.*;

/**
 * Watches a directory for file changes, tails appended lines, and enqueues them.
 */
public class FileWatcher implements Runnable {
    private final Path dir;
    private final BlockingQueue<String> queue;
    private final Map<Path, Long> positions = new ConcurrentHashMap<>();

    public FileWatcher(Path dir, BlockingQueue<String> queue) {
        this.dir = dir;
        this.queue = queue;
    }

    @Override
    public void run() {
        try (WatchService watcher = FileSystems.getDefault().newWatchService()) {
            dir.register(watcher, ENTRY_CREATE, ENTRY_MODIFY);
            // Initialize positions for existing files
            try (DirectoryStream<Path> ds = Files.newDirectoryStream(dir)) {
                ds.forEach(p -> positions.put(p, 0L));
            }

            while (true) {
                WatchKey key = watcher.take();
                for (WatchEvent<?> ev : key.pollEvents()) {
                    WatchEvent.Kind<?> kind = ev.kind();
                    Path filename = ((WatchEvent<Path>) ev).context();
                    Path fullPath = dir.resolve(filename);

                    if (kind == ENTRY_CREATE) {
                        positions.put(fullPath, 0L);
                    }
                    if (kind == ENTRY_MODIFY) {
                        tailFile(fullPath);
                    }
                }
                key.reset();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException e) {
            System.err.println("Watcher error: " + e.getMessage());
        }
    }

    /**
     * Reads newly appended lines from the file since last read and enqueues them.
     */
    private void tailFile(Path file) {
        Long pos = positions.getOrDefault(file, 0L);
        try (RandomAccessFile raf = new RandomAccessFile(file.toFile(), "r")) {
            raf.seek(pos);
            String line;
            while ((line = raf.readLine()) != null) {
                queue.put(line);
            }
            positions.put(file, raf.getFilePointer());
        } catch (IOException | InterruptedException e) {
            System.err.println("Error tailing " + file + ": " + e.getMessage());
        }
    }
}
