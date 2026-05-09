package com.onboarding.springai.tools;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.charset.CharacterCodingException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Component
public class RepoExplorationTool {

    private static final Set<String> CRITICAL_FILES = Set.of(
            "README.md", "requirements.txt", "main.py", "app.py", "manage.py", "pyproject.toml"
    );
    private static final Set<String> EXCLUDED_DIRS = Set.of(
            ".git", "venv", ".venv", "node_modules", "dist", "target", "__pycache__"
    );
    private static final int MAX_STRUCTURE_LINES = 80;
    private static final int MAX_CHARS_PER_FILE = 1_500;
    private static final int MAX_TOTAL_CHARS = 15_000;
    private static final int BINARY_SAMPLE_BYTES = 1_024;

    @Tool(name = "clone_and_explore_repo", description = "Clona un repositorio y realiza exploracion inicial de estructura y archivos clave.")
    public String cloneAndExploreRepo(@ToolParam(description = "URL del repositorio Git") String repoUrl) {
        Path tempDir = null;
        try {
            tempDir = Files.createTempDirectory("onboarding-repo-");
            ProcessBuilder processBuilder = new ProcessBuilder("git", "clone", "--depth", "1", repoUrl, tempDir.toString());
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();
            int exitCode = process.waitFor();
            if (exitCode != 0) {
                String output = new String(process.getInputStream().readAllBytes(), StandardCharsets.UTF_8);
                return "Error en la exploracion: fallo al clonar repositorio. Salida: " + output;
            }

            StringBuilder context = new StringBuilder();
            context.append("ESTRUCTURA DEL PROYECTO:\n");
            context.append(buildStructure(tempDir)).append("\n");
            context.append(buildCriticalContent(tempDir));

            if (context.toString().isBlank()) {
                return "Repositorio vacio o sin archivos Python.";
            }
            return context.toString();
        } catch (Exception ex) {
            return "Error en la exploracion: " + ex.getMessage();
        } finally {
            if (tempDir != null) {
                deleteDirectory(tempDir);
            }
        }
    }

    String buildStructure(Path root) throws IOException {
        List<String> lines = new ArrayList<>();
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isDirectory)
                    .filter(path -> !isExcluded(path))
                    .limit(MAX_STRUCTURE_LINES)
                    .forEach(path -> {
                        int level = root.relativize(path).getNameCount();
                        lines.add("    ".repeat(level) + path.getFileName() + "/");
                    });
        }
        return lines.stream().collect(Collectors.joining("\n"));
    }

    String buildCriticalContent(Path root) throws IOException {
        StringBuilder out = new StringBuilder();
        int[] totalChars = {0};
        try (Stream<Path> walk = Files.walk(root)) {
            walk.filter(Files::isRegularFile)
                    .filter(path -> !isExcluded(path))
                    .filter(this::isCriticalOrPythonFile)
                    .forEach(path -> {
                        if (totalChars[0] >= MAX_TOTAL_CHARS) {
                            return;
                        }
                        out.append("\n--- CONTENIDO DE: ").append(path.getFileName()).append(" ---\n");
                        try {
                            if (isBinaryFile(path)) {
                                out.append("[archivo binario omitido]");
                                return;
                            }
                            String content = readFileWithFallback(path);
                            int remainingBudget = MAX_TOTAL_CHARS - totalChars[0];
                            int limit = Math.min(Math.min(MAX_CHARS_PER_FILE, content.length()), remainingBudget);
                            out.append(content, 0, limit);
                            totalChars[0] += limit;
                        } catch (Exception ignored) {
                            out.append("No se pudo leer el archivo.");
                        }
                    });
        }
        return out.toString();
    }

    private boolean isCriticalOrPythonFile(Path path) {
        String fileName = path.getFileName().toString();
        return CRITICAL_FILES.contains(fileName) || fileName.endsWith(".py");
    }

    boolean isExcluded(Path path) {
        for (Path part : path) {
            if (EXCLUDED_DIRS.contains(part.toString())) {
                return true;
            }
        }
        return false;
    }

    private String readFileWithFallback(Path path) throws IOException {
        try {
            return Files.readString(path, StandardCharsets.UTF_8);
        } catch (CharacterCodingException ex) {
            return Files.readString(path, StandardCharsets.ISO_8859_1);
        }
    }

    boolean isBinaryFile(Path path) {
        try (InputStream input = Files.newInputStream(path)) {
            byte[] buffer = input.readNBytes(BINARY_SAMPLE_BYTES);
            if (buffer.length == 0) {
                return false;
            }
            int nonTextBytes = 0;
            for (byte current : buffer) {
                int value = current & 0xFF;
                if (value == 0) {
                    return true;
                }
                if ((value < 9 || (value > 13 && value < 32)) && value != 27) {
                    nonTextBytes++;
                }
            }
            double ratio = (double) nonTextBytes / buffer.length;
            return ratio > 0.30d;
        } catch (Exception ex) {
            return true;
        }
    }

    private void deleteDirectory(Path root) {
        try {
            Files.walkFileTree(root, new SimpleFileVisitor<>() {
                @Override
                public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) throws IOException {
                    try {
                        Files.setAttribute(file, "dos:readonly", false);
                    } catch (Exception ignored) {
                        // Not all filesystems support DOS attributes.
                    }
                    Files.deleteIfExists(file);
                    return FileVisitResult.CONTINUE;
                }

                @Override
                public FileVisitResult postVisitDirectory(Path dir, IOException exc) throws IOException {
                    Files.deleteIfExists(dir);
                    return FileVisitResult.CONTINUE;
                }
            });
        } catch (Exception ignored) {
        }
    }
}
