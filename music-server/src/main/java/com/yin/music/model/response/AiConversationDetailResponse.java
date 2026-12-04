package com.yin.music.model.response;

import lombok.Data;

/** 单个会话详情：payload 为前端 messages 数组 JSON。 */
@Data
public class AiConversationDetailResponse {

    private String title;
    private String payload;
}
