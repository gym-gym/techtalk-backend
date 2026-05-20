package com.techtalk.service;

import com.techtalk.common.Result;

public interface LikeService {

    /** 点赞/取消点赞文章 */
    Result<Integer> toggleArticleLike(Long articleId, Long userId);

    /** 点赞/取消点赞评论 */
    Result<Integer> toggleCommentLike(Long commentId, Long userId);

    /** 检查用户是否已点赞文章 */
    boolean isArticleLikedByUser(Long articleId, Long userId);

    /** 检查用户是否已点赞评论 */
    boolean isCommentLikedByUser(Long commentId, Long userId);
}
