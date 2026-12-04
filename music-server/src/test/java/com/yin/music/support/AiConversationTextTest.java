package com.yin.music.support;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class AiConversationTextTest {

    @Test
    void derivesTitleFromFirstUserLine() {
        String payload = "[{\"role\":\"system\",\"content\":\"忽略\"},"
                + "{\"role\":\"user\",\"content\":\"\\n  写一首关于夏天的歌  \\n第二行\"}]";

        assertThat(AiConversationText.deriveTitle(payload)).isEqualTo("写一首关于夏天的歌");
    }

    @Test
    void ignoresAssistantOnlyPayload() {
        String payload = "[{\"role\":\"assistant\",\"content\":\"【歌词】\\n春风\"}]";

        assertThat(AiConversationText.deriveTitle(payload)).isEqualTo("新对话");
    }

    @Test
    void fallsBackToDefaultForBrokenPayload() {
        assertThat(AiConversationText.deriveTitle("not-json")).isEqualTo("新对话");
        assertThat(AiConversationText.deriveTitle("[]")).isEqualTo("新对话");
        assertThat(AiConversationText.deriveTitle(null)).isEqualTo("新对话");
    }

    @Test
    void truncatesLongTitle() {
        String payload = "[{\"role\":\"user\",\"content\":"
                + "\"一二三四五六七八九十一二三四五六七八九十一二三四五六七八九十\"}]";

        assertThat(AiConversationText.deriveTitle(payload)).hasSize(24);
    }

    @Test
    void truncatesAtCodePointBoundaryWithoutSplittingEmoji() {
        // 23 个汉字后紧跟 emoji：旧实现按 UTF-16 截断会在 index 24 处留下孤立高位代理
        String payload = "[{\"role\":\"user\",\"content\":"
                + "\"一二三四五六七八九十一二三四五六七八九十一二三😀继续写歌词\"}]";

        String title = AiConversationText.deriveTitle(payload);

        assertThat(title.codePointCount(0, title.length())).isLessThanOrEqualTo(24);
        assertThat(title).endsWith("😀");
        assertThat(Character.isHighSurrogate(title.charAt(title.length() - 1))).isFalse();
    }

    @Test
    void normalizesRename() {
        assertThat(AiConversationText.normalizeTitle("想法\n第二行")).isEqualTo("想法 第二行");
        assertThat(AiConversationText.normalizeTitle("   ")).isNull();
        assertThat(AiConversationText.normalizeTitle(null)).isNull();
    }
}
