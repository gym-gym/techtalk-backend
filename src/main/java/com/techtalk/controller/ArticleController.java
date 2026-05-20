package com.techtalk.controller;

import com.techtalk.annotation.CurrentUser;
import com.techtalk.annotation.OperationLog;
import com.techtalk.annotation.RateLimit;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.ArticleDTO;
import com.techtalk.service.ArticleService;
import com.techtalk.utils.JwtUtils;
import com.techtalk.vo.ArticleListVO;
import com.techtalk.vo.ArticleVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "文章模块")
@SecurityRequirement(name = "Bearer")
@RestController
@RequestMapping("/api/articles")
@RequiredArgsConstructor
public class ArticleController {

    private final ArticleService articleService;
    private final JwtUtils jwtUtils;

    @OperationLog("发布文章")
    @Operation(summary = "发布文章")
    @PostMapping
    public Result<Long> create(@Valid @RequestBody ArticleDTO dto, @CurrentUser Long userId) {
        return articleService.createArticle(dto, userId);
    }

    @OperationLog("编辑文章")
    @Operation(summary = "编辑文章")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id,
                               @Valid @RequestBody ArticleDTO dto,
                               @CurrentUser Long userId) {
        return articleService.updateArticle(id, dto, userId);
    }

    @OperationLog("删除文章")
    @Operation(summary = "删除文章")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @CurrentUser Long userId) {
        return articleService.deleteArticle(id, userId);
    }

    @Operation(summary = "文章详情")
    @GetMapping("/{id}")
    public Result<ArticleVO> detail(@PathVariable Long id, HttpServletRequest request) {
        return articleService.getArticleById(id, tryGetUserId(request));
    }

    @Operation(summary = "文章分页列表")
    @GetMapping("/page")
    public Result<PageResult<ArticleListVO>> page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") int pageSize,
            @Parameter(description = "分类ID") @RequestParam(required = false) Integer categoryId,
            @Parameter(description = "搜索关键词") @RequestParam(required = false) String keyword,
            HttpServletRequest request) {
        return articleService.pageArticles(page, pageSize, categoryId, keyword, tryGetUserId(request));
    }

    /** 尝试从请求头解析用户ID，未登录返回 null */
    private Long tryGetUserId(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
            if (jwtUtils.validateToken(token)) {
                return jwtUtils.getUserIdFromToken(token);
            }
        }
        return null;
    }
}
