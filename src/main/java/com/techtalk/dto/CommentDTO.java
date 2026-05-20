package com.techtalk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CommentDTO {

    @NotNull(message = "文章ID不能为空")
    private Long articleId;

    @NotBlank(message = "评论内容不能为空")
    @Size(min = 1, max = 512, message = "评论内容不超过512字")
    private String content;

    /** 父评论ID，0 表示一级评论 */
    private Long parentId;

    /** 回复的目标评论ID */
    private Long replyToId;

    /** 回复的目标用户ID */
    private Long replyToUid;
}
