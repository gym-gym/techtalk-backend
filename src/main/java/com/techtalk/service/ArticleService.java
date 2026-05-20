package com.techtalk.service;

import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.ArticleDTO;
import com.techtalk.vo.ArticleListVO;
import com.techtalk.vo.ArticleVO;

public interface ArticleService {

    /** 发布/保存文章 */
    Result<Long> createArticle(ArticleDTO dto, Long userId);

    /** 编辑文章 */
    Result<Void> updateArticle(Long articleId, ArticleDTO dto, Long userId);

    /** 删除文章 */
    Result<Void> deleteArticle(Long articleId, Long userId);

    /** 文章详情，currentUserId 可选，用于判断点赞/收藏状态 */
    Result<ArticleVO> getArticleById(Long articleId, Long currentUserId);

    /** 分页查询文章列表，currentUserId 可选，用于判断点赞状态 */
    Result<PageResult<ArticleListVO>> pageArticles(int page, int pageSize, Integer categoryId, String keyword, Long currentUserId);
}
