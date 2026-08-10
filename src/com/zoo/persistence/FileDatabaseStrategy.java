package com.zoo.persistence;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;

public class FileDatabaseStrategy implements DatabaseStrategy {
    private final Path baseDir;

    public FileDatabaseStrategy() {
        baseDir = Paths.get(System.getProperty("user.dir"), "zoo_fallback_data");
        try { Files.createDirectories(baseDir); } catch (IOException ignored) {}
    }

    @Override public void connect() {}
    @Override public void disconnect() {}
    @Override public boolean isAvailable() { return true; }

    public void saveLines(String entityName, List<String> lines) {
        try { Files.write(baseDir.resolve(entityName + ".csv"), lines); }
        catch (IOException e) { e.printStackTrace(); }
    }

    public List<String> loadLines(String entityName) {
        Path file = baseDir.resolve(entityName + ".csv");
        if (!Files.exists(file)) return new ArrayList<>();
        try { return Files.readAllLines(file); } catch (IOException e) { return new ArrayList<>(); }
    }
}