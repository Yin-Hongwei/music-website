package com.yin.music.model.response;

import java.util.Date;

import lombok.Data;

/**
 * 生成历史条目（在线播放地址为 /ai-audio/xxx.wav）。
 */
@Data
public class AiHistoryResponse {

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
    private String status;
    private String error;
    private String audioUrl;
    /** none / pending / approved / rejected */
    private String reviewStatus;
    private Date createTime;
}
