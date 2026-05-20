package com.techtalk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_comment")
public class Comment {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long articleId;

    private Long userId;

    /** 父评论ID，0表示一级评论 */
    private Long parentId;

    /** 回复的目标评论ID */
    private Long replyToId;

    /** 回复的目标用户ID */
    private Long replyToUid;

    private String content;

    private Integer likeCount;

    /** 0正常 1删除 */
    private Integer status;

    private LocalDateTime createdAt;
}
