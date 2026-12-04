package com.yin.music.model.response;

import java.util.Date;

import lombok.Data;

/** 对话历史列表项（不含 payload）。 */
@Data
public class AiConversationSummaryResponse {

    private Integer id;
    private String title;
    private Date updateTime;
}
