package com.yin.music.model.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

@TableName("ai_music_history")
@Data
public class AiMusicHistory {

    @TableId(type = IdType.AUTO)
    private Integer id;

    private Integer userId;

    /** 本服务侧任务 id（UUID），与音频文件名一致 */
    private String taskId;

    /** 用户原始风格提示（不含音色标签） */
    private String prompt;
    private String lyrics;
    private Integer durationSeconds;
    private String vocalLanguage;
    private Boolean instrumental;
    private String genre;
    private String vocalGender;
    private String vocalTimbre;
    /** queued / running / succeeded / failed */
    private String status;
    private String error;
    private String audioUrl;
    /** none / pending / approved / rejected / offline —— 广场发布审核状态 */
    private String reviewStatus;
    private String reviewNote;
    private Date reviewTime;

    @TableField(fill = FieldFill.INSERT)
    private Date createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
