package com.yin.music.support;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;

/** 会话标题：从 messages JSON 提取首条用户消息，或归一化用户重命名。 */
public final class AiConversationText {

    public static final String DEFAULT_TITLE = "新对话";
    public static final int TITLE_PREVIEW_CHARS = 24;
    public static final int TITLE_MAX_CHARS = 30;

    private static final JsonMapper JSON = JsonMapper.builder()
            .enable(JsonReadFeature.ALLOW_UNESCAPED_CONTROL_CHARS)
            .build();

    private AiConversationText() {
    }

    public static String deriveTitle(String payload) {
        String line = firstUserLine(payload);
        return line.isEmpty() ? DEFAULT_TITLE : clip(line, TITLE_PREVIEW_CHARS);
    }

    /** 空标题返回 null，表示调用方无需修改。 */
    public static String normalizeTitle(String title) {
        if (title == null) {
            return null;
        }
        String clean = title.replaceAll("[\\r\\n]+", " ").trim();
        return clean.isEmpty() ? null : clip(clean, TITLE_MAX_CHARS);
    }

    private static String firstUserLine(String payload) {
        if (payload == null || payload.trim().isEmpty()) {
            return "";
        }
        try {
            JsonNode root = JSON.readTree(payload);
            if (root == null || !root.isArray()) {
                return "";
            }
            for (JsonNode node : root) {
                if (!"user".equals(node.path("role").asText())) {
                    continue;
                }
                for (String line : node.path("content").asText("").split("\\r?\\n")) {
                    String trimmed = line.trim();
                    if (!trimmed.isEmpty()) {
                        return trimmed;
                    }
                }
            }
        } catch (Exception ignored) {
            // 损坏的 payload 用默认标题
        }
        return "";
    }

    private static String clip(String value, int max) {
        // 按码点截断，避免在 emoji 等增补平面字符处切开代理对
        return value.codePointCount(0, value.length()) <= max
                ? value
                : value.substring(0, value.offsetByCodePoints(0, max));
    }
}
