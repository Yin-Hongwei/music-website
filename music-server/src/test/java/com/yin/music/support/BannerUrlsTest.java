package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class BannerUrlsTest {

    @Test
    void nullOrBlankBecomesEmpty() {
        assertThat(BannerUrls.normalizeOrThrow(null)).isEmpty();
        assertThat(BannerUrls.normalizeOrThrow("   ")).isEmpty();
    }

    @Test
    void trimsAndKeepsSiteRelativePath() {
        assertThat(BannerUrls.normalizeOrThrow("  /song/1  ")).isEqualTo("/song/1");
    }

    @Test
    void acceptsHttpAndHttps() {
        assertThat(BannerUrls.normalizeOrThrow("https://example.com/a")).isEqualTo("https://example.com/a");
        assertThat(BannerUrls.normalizeOrThrow("HTTP://example.com")).isEqualTo("HTTP://example.com");
    }

    @Test
    void rejectsProtocolRelativeUrl() {
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("//evil.com"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("非法链接");
    }

    @Test
    void rejectsBackslashAndNullByte() {
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("/ok\\..\\evil"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("/a\0b"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsSchemeHiddenInRelativePath() {
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("/redirect://evil.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsUnsupportedScheme() {
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("javascript:alert(1)"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> BannerUrls.normalizeOrThrow("ftp://example.com"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void isSafeReflectsValidation() {
        assertThat(BannerUrls.isSafe("/home")).isTrue();
        assertThat(BannerUrls.isSafe("https://example.com")).isTrue();
        assertThat(BannerUrls.isSafe("//evil.com")).isFalse();
        assertThat(BannerUrls.isSafe(null)).isTrue();
    }
}
