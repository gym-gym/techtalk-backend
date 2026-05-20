package com.techtalk.vo;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class CommentVO {

    private Long id;
    private Long articleId;
    private Long userId;
    private String username;
    private String avatarUrl;
    private String content;
    private Long parentId;
    private Long replyToId;
    private Long replyToUid;
    private String replyToUsername;
    private Integer likeCount;
    private LocalDateTime createdAt;

    /** 子评论（回复列表） */
    private List<CommentVO> children;

    /** 子评论总数，仅一级评论有此字段 */
    private Integer replyCount;
}
