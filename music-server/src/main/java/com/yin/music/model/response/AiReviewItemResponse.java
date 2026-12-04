package com.yin.music.model.response;

import java.util.Date;

import lombok.Data;

/**
 * 管理端 AI 音乐审核条目。
 */
@Data
public class AiReviewItemResponse {

    private Integer id;
    private String taskId;
    private String prompt;
    private String lyrics;
    private Integer durationSeconds;
    private String vocalLanguage;
    private Boolean instrumental;
    private String genre;
    private String vocalGender;
    private String vocalTimbre;
    private String audioUrl;
    private String status;
    private String reviewStatus;
    private String reviewNote;
    private Date reviewTime;
    private String authorName;
    private Date createTime;
}
