package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

class SafeFilenamesTest {

    @Test
    void uniqueImageKeepsAllowedExtension() {
        String name = SafeFilenames.uniqueImage("photo.JPG", null);

        assertThat(name).matches("\\d+\\.jpg");
    }

    @Test
    void uniqueAudioLowercasesExtension() {
        String name = SafeFilenames.uniqueAudio("track.MP3", null);

        assertThat(name).matches("\\d+\\.mp3");
    }

    @Test
    void uniqueRejectsDisallowedExtension() {
        assertThatThrownBy(() -> SafeFilenames.uniqueImage("page.html", null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SafeFilenames.uniqueAudio("cover.png", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uniqueRejectsPathTraversalName() {
        assertThatThrownBy(() -> SafeFilenames.uniqueImage("a..b.png", null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void uniqueStripsDirectoryPrefix() {
        String name = SafeFilenames.uniqueImage("../upload/photo.png", null);

        assertThat(name).matches("\\d+\\.png");
    }

    @Test
    void requireAllowedAcceptsValidImage() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "cover.png", "image/png", new byte[] {1, 2, 3});

        SafeFilenames.requireAllowed(file, SafeFilenames.Kind.IMAGE);
    }

    @Test
    void requireAllowedAcceptsOctetStream() {
        MockMultipartFile file = new MockMultipartFile(
                "file", "song.mp3", "application/octet-stream", new byte[] {1});

        SafeFilenames.requireAllowed(file, SafeFilenames.Kind.AUDIO);
    }

    @Test
    void requireAllowedRejectsEmptyFile() {
        MockMultipartFile empty = new MockMultipartFile(
                "file", "cover.png", "image/png", new byte[0]);

        assertThatThrownBy(() -> SafeFilenames.requireAllowed(empty, SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("请上传文件");
        assertThatThrownBy(() -> SafeFilenames.requireAllowed((org.springframework.web.multipart.MultipartFile) null,
                SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requireAllowedRejectsBlockedContentType() {
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("cover.png", "text/html;charset=UTF-8",
                SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("不支持的文件类型");
    }

    @Test
    void requireAllowedRejectsAudioExtensionForImageKind() {
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("song.mp3", "audio/mpeg",
                SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void requireAllowedRejectsMismatchedContentType() {
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("cover.png", "text/plain",
                SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("仅支持图片文件");
    }

    @Test
    void requireAllowedStripsDirectoryPrefix() {
        SafeFilenames.requireAllowed("upload/2026/cover.webp", null, SafeFilenames.Kind.IMAGE);
    }

    @Test
    void requireAllowedRejectsMissingOrTooLongExtension() {
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("cover", null, SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("cover.abcdefghi", null, SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SafeFilenames.requireAllowed("", null, SafeFilenames.Kind.IMAGE))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
