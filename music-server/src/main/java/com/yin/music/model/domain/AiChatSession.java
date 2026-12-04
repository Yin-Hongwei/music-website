package com.yin.music.model.domain;

import java.util.Date;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

import lombok.Data;

/**
 * 旧版单会话快照，仅用于迁移到 ai_chat_conversation。
 */
@TableName("ai_chat_session")
@Data
public class AiChatSession {

    @TableId(value = "user_id", type = IdType.INPUT)
    private Integer userId;

    private String payload;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private Date updateTime;
}
