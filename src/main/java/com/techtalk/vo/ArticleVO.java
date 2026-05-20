package com.techtalk.vo;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class ArticleVO {

    private Long id;
    private Long userId;
    private String username;
    private String title;
    private String summary;
    private String content;
    private String contentHtml;
    private Integer categoryId;
    private String categoryName;
    private List<String> tags;
    private Integer viewCount;
    private Integer likeCount;
    private Integer commentCount;
    private Integer status;
    private Integer isTop;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 当前登录用户是否已点赞 */
    private Boolean isLiked;

    /** 当前登录用户是否已收藏 */
    private Boolean isFavorited;
}
