package com.techtalk.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.util.List;

@Data
public class ArticleDTO {

    @NotBlank(message = "标题不能为空")
    @Size(min = 1, max = 128, message = "标题长度为1-128位")
    private String title;

    @Size(max = 256, message = "摘要不超过256字")
    private String summary;

    @NotBlank(message = "内容不能为空")
    private String content;

    private Integer categoryId;

    private List<Integer> tagIds;

    /** 0草稿 1发布 */
    private Integer status;
}
