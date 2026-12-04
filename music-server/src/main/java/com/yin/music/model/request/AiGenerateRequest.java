package com.yin.music.model.request;

import lombok.Data;

/**
 * 提交音乐生成任务。
 */
@Data
public class AiGenerateRequest {

    /** 风格描述（英文提示效果更好，中文也可） */
    private String prompt;
    /** 歌词，支持 [verse] / [chorus] 段落标签 */
    private String lyrics;
    /** 目标时长（秒），服务端限制在 10~120 */
    private Integer durationSeconds;
    /** 演唱语言（zh/en/yue/ko/ja 等），默认 zh */
    private String vocalLanguage;
    /** 纯音乐（无人声），为 true 时忽略歌词与人声参数 */
    private Boolean instrumental;
    /** 曲风标签（英文，如 folk / rock） */
    private String genre;
    /** 人声性别：female / male，空则不限 */
    private String vocalGender;
    /** 音色标签（英文，如 breathy / raspy），空则仅用性别 */
    private String vocalTimbre;
    private Integer bpm;
}
