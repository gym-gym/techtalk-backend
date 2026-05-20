package com.techtalk.controller;

import com.techtalk.annotation.CurrentUser;
import com.techtalk.annotation.OperationLog;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.service.FavoriteService;
import com.techtalk.service.LikeService;
import com.techtalk.vo.ArticleListVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "互动模块")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class InteractionController {

    private final LikeService likeService;
    private final FavoriteService favoriteService;

    @OperationLog("点赞/取消点赞文章")
    @Operation(summary = "点赞/取消点赞文章")
    @PostMapping("/articles/{id}/like")
    public Result<Integer> likeArticle(@PathVariable Long id, @CurrentUser Long userId) {
        return likeService.toggleArticleLike(id, userId);
    }

    @OperationLog("点赞/取消点赞评论")
    @Operation(summary = "点赞/取消点赞评论")
    @PostMapping("/comments/{id}/like")
    public Result<Integer> likeComment(@PathVariable Long id, @CurrentUser Long userId) {
        return likeService.toggleCommentLike(id, userId);
    }

    @OperationLog("收藏/取消收藏文章")
    @Operation(summary = "收藏/取消收藏文章")
    @PostMapping("/articles/{id}/favorite")
    public Result<Void> favoriteArticle(@PathVariable Long id, @CurrentUser Long userId) {
        return favoriteService.toggleFavorite(id, userId);
    }

    @Operation(summary = "获取收藏列表")
    @GetMapping("/users/me/favorites")
    public Result<PageResult<ArticleListVO>> myFavorites(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @CurrentUser Long userId) {
        return favoriteService.getUserFavorites(page, pageSize, userId);
    }
}
