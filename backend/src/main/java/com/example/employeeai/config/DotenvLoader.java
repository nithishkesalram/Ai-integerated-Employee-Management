package com.example.employeeai.config;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class DotenvLoader {

    private DotenvLoader() {
    }

    public static void load() {
        Path workingDir = Path.of(System.getProperty("user.dir"));
        List<Path> candidates = List.of(
                workingDir.resolve(".env.local"),
                workingDir.resolve(".env"),
                workingDir.getParent() == null ? workingDir.resolve(".env.local") : workingDir.getParent().resolve(".env.local"),
                workingDir.getParent() == null ? workingDir.resolve(".env") : workingDir.getParent().resolve(".env")
        );

        for (Path candidate : candidates) {
            if (Files.isRegularFile(candidate)) {
                loadFile(candidate);
            }
        }
    }

    private static void loadFile(Path path) {
        try {
            for (String rawLine : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                String line = rawLine.trim();
                if (line.isBlank() || line.startsWith("#") || !line.contains("=")) {
                    continue;
                }
                int separator = line.indexOf('=');
                String key = line.substring(0, separator).trim();
                String value = stripQuotes(line.substring(separator + 1).trim());
                if (!key.isBlank() && System.getenv(key) == null && System.getProperty(key) == null) {
                    System.setProperty(key, value);
                }
            }
        } catch (IOException ignored) {
            // Local env files are optional; runtime environment variables still work.
        }
    }

    private static String stripQuotes(String value) {
        if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\""))
                || (value.startsWith("'") && value.endsWith("'")))) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }
}
