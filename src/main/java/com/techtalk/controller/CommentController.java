package com.techtalk.controller;

import com.techtalk.annotation.CurrentUser;
import com.techtalk.annotation.OperationLog;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.CommentDTO;
import com.techtalk.service.CommentService;
import com.techtalk.vo.CommentVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "评论模块")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @OperationLog("发表评论")
    @Operation(summary = "发表评论")
    @PostMapping("/comments")
    public Result<Void> create(@Valid @RequestBody CommentDTO dto, @CurrentUser Long userId) {
        return commentService.createComment(dto, userId);
    }

    @Operation(summary = "获取文章评论列表")
    @GetMapping("/articles/{articleId}/comments")
    public Result<PageResult<CommentVO>> list(@PathVariable Long articleId,
                                              @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
                                              @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize) {
        return commentService.getCommentsByArticle(articleId, page, pageSize);
    }

    @OperationLog("删除评论")
    @Operation(summary = "删除评论")
    @DeleteMapping("/comments/{id}")
    public Result<Void> delete(@PathVariable Long id, @CurrentUser Long userId) {
        return commentService.deleteComment(id, userId);
    }
}
