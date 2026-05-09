package com.onboarding.springai.tools;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

class RepoExplorationToolTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldExcludeHeavyDirectoriesFromStructure() throws IOException {
        RepoExplorationTool tool = new RepoExplorationTool();
        Files.createDirectories(tempDir.resolve("src"));
        Files.createDirectories(tempDir.resolve("node_modules").resolve("pkg"));

        String structure = tool.buildStructure(tempDir);

        assertThat(structure).contains("src/");
        assertThat(structure).doesNotContain("node_modules/");
    }

    @Test
    void shouldDetectBinaryFiles() throws IOException {
        RepoExplorationTool tool = new RepoExplorationTool();
        Path binaryFile = tempDir.resolve("data.py");
        Path textFile = tempDir.resolve("main.py");

        Files.write(binaryFile, new byte[]{0, 1, 2, 3, 4, 5, 6});
        Files.writeString(textFile, "print('ok')", StandardCharsets.UTF_8);

        assertThat(tool.isBinaryFile(binaryFile)).isTrue();
        assertThat(tool.isBinaryFile(textFile)).isFalse();
    }

    @Test
    void shouldLimitReadSizeAndSkipExcludedDirectories() throws IOException {
        RepoExplorationTool tool = new RepoExplorationTool();
        Files.writeString(tempDir.resolve("main.py"), "a".repeat(4000), StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("app.py"), "b".repeat(4000), StandardCharsets.UTF_8);
        Files.writeString(tempDir.resolve("requirements.txt"), "x".repeat(4000), StandardCharsets.UTF_8);
        Files.createDirectories(tempDir.resolve("venv"));
        Files.writeString(tempDir.resolve("venv").resolve("ignored.py"), "print('ignore')", StandardCharsets.UTF_8);

        String content = tool.buildCriticalContent(tempDir);

        assertThat(content).contains("CONTENIDO DE: main.py");
        assertThat(content).contains("CONTENIDO DE: app.py");
        assertThat(content).doesNotContain("ignored.py");
        assertThat(content.length()).isLessThan(17_000);
    }
}
