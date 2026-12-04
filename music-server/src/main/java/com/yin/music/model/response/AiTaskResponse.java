package com.yin.music.model.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 创建任务后的句柄。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AiTaskResponse {

    private String taskId;
}
