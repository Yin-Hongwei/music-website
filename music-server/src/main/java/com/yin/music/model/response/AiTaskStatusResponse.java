package com.yin.music.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 任务状态：queued / running / succeeded / failed。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiTaskStatusResponse {

    private String taskId;
    private String status;
    /** 0~100 */
    private Integer progress;
    private String stage;
    /** 生成完成后可播放的相对地址，如 /ai-audio/xxx.wav */
    private String audioUrl;
    private String error;
}
