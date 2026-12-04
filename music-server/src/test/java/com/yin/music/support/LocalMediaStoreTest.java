package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.yin.music.config.MediaProperties;

class LocalMediaStoreTest {

    @TempDir
    Path mediaRoot;

    private LocalMediaStore store;

    @BeforeEach
    void setUp() {
        MediaProperties properties = new MediaProperties();
        properties.setRoot(mediaRoot.toString());
        store = new LocalMediaStore(properties);
    }

    @Test
    void readsSongFileInsideSongDirectory() throws IOException {
        Path songDir = mediaRoot.resolve("song");
        Files.createDirectories(songDir);
        Files.write(songDir.resolve("demo.mp3"), "audio".getBytes(StandardCharsets.UTF_8));

        assertThat(store.readSong("demo.mp3")).isEqualTo("audio".getBytes(StandardCharsets.UTF_8));
        assertThat(store.resolveSong("demo.mp3")).isNotNull();
    }

    @Test
    void rejectsTraversalOutsideDirectory() throws IOException {
        Files.write(mediaRoot.resolve("secret.txt"), "secret".getBytes(StandardCharsets.UTF_8));

        assertThat(store.readSong("../secret.txt")).isNull();
        assertThat(store.resolveSong("../secret.txt")).isNull();
        assertThat(store.readImg("avatorImages", "../../secret.txt")).isNull();
    }

    @Test
    void returnsNullWhenFileMissing() {
        assertThat(store.readSong("missing.mp3")).isNull();
        assertThat(store.resolveSong("missing.mp3")).isNull();
    }

    @Test
    void readsImageUnderSubDirectory() throws IOException {
        Path imgDir = mediaRoot.resolve("img").resolve("avatorImages");
        Files.createDirectories(imgDir);
        Files.write(imgDir.resolve("user.jpg"), new byte[] {1, 2});

        assertThat(store.readImg("avatorImages", "user.jpg")).containsExactly(1, 2);
    }
}
