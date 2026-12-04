package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalFileSupportTest {

    @TempDir
    Path tempDir;

    @Test
    void readsFileInsideDirectory() throws IOException {
        Files.write(tempDir.resolve("cover.txt"), "hello".getBytes(StandardCharsets.UTF_8));

        byte[] content = LocalFileSupport.readUnderDirectory(tempDir, "cover.txt");

        assertThat(content).isEqualTo("hello".getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void returnsNullForMissingFile() {
        assertThat(LocalFileSupport.readUnderDirectory(tempDir, "missing.txt")).isNull();
    }

    @Test
    void returnsNullForDirectory() throws IOException {
        Files.createDirectory(tempDir.resolve("sub"));

        assertThat(LocalFileSupport.readUnderDirectory(tempDir, "sub")).isNull();
    }

    @Test
    void rejectsTraversalAndInvalidInput() {
        assertThat(LocalFileSupport.resolveUnderDirectory(tempDir, "../escape.txt")).isNull();
        assertThat(LocalFileSupport.resolveUnderDirectory(tempDir, "a/../../escape.txt")).isNull();
        assertThat(LocalFileSupport.resolveUnderDirectory(tempDir, "")).isNull();
        assertThat(LocalFileSupport.resolveUnderDirectory(tempDir, null)).isNull();
        assertThat(LocalFileSupport.resolveUnderDirectory(null, "a.txt")).isNull();
    }

    @Test
    void resolvesNormalizedPathUnderDirectory() {
        Path resolved = LocalFileSupport.resolveUnderDirectory(tempDir, "song/demo.mp3");

        assertThat(resolved).isNotNull();
        assertThat(resolved.startsWith(tempDir.toAbsolutePath().normalize())).isTrue();
        assertThat(resolved.getFileName().toString()).isEqualTo("demo.mp3");
    }
}
