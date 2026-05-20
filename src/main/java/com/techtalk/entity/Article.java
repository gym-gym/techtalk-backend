package com.techtalk.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("t_article")
public class Article {

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private String title;

    private String summary;

    private String content;

    private String contentHtml;

    private Integer categoryId;

    private Integer viewCount;

    private Integer likeCount;

    private Integer commentCount;

    /** 0草稿 1已发布 */
    private Integer status;

    /** 0否 1置顶 */
    private Integer isTop;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
