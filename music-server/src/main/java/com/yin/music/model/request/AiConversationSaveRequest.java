package com.yin.music.model.request;

import lombok.Data;

/**
 * 会话保存/重命名：payload 为 messages 数组 JSON，title 用于重命名；
 * 两者可单独传。
 */
@Data
public class AiConversationSaveRequest {

    private String payload;
    private String title;
}
