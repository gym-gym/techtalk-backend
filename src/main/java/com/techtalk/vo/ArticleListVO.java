package com.techtalk.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 文章列表视图（不含正文内容，减少传输量）
 */
@Data
@Builder
public class ArticleListVO {

    private Long id;
    private Long userId;
    private String username;
    private String title;
    private String summary;
    private Integer categoryId;
    private String categoryName;
    private List<String> tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer isTop;
    private LocalDateTime createdAt;

    /** 当前登录用户是否已点赞 */
    private Boolean isLiked;
}
