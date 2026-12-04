package com.yin.music.model.request;

import java.util.List;

import lombok.Data;

/**
 * 流式对话请求（对话历史由前端维护，逐轮追加）。
 */
@Data
public class AiChatRequest {

    private List<Message> messages;

    /** 目标演唱语言（zh/en/yue/ko/ja/instrumental），决定歌词语言 */
    private String vocalLanguage;

    /** 曲风标签（英文），用于风格提示 */
    private String genre;

    @Data
    public static class Message {
        /** system | user | assistant */
        private String role;
        private String content;
    }
}
