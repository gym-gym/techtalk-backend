package com.techtalk.service;

import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.CommentDTO;
import com.techtalk.vo.CommentVO;

public interface CommentService {

    /** 发表评论/回复 */
    Result<Void> createComment(CommentDTO dto, Long userId);

    /** 分页获取文章评论（树形结构） */
    Result<PageResult<CommentVO>> getCommentsByArticle(Long articleId, int page, int pageSize);

    /** 删除评论 */
    Result<Void> deleteComment(Long commentId, Long userId);
}
