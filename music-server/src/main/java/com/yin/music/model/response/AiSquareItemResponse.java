package com.yin.music.model.response;

import java.util.Date;

import lombok.Data;

/**
 * AI 广场条目（审核通过后公开）。
 */
@Data
public class AiSquareItemResponse {

    private Integer id;
    private String prompt;
    private String lyrics;
    private Integer durationSeconds;
    private String vocalLanguage;
    private Boolean instrumental;
    private String genre;
    private String vocalGender;
    private String vocalTimbre;
    private String audioUrl;
    private String authorName;
    private Date reviewTime;
}
