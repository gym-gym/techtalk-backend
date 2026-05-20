package com.techtalk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techtalk.common.ActionType;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.entity.*;
import com.techtalk.exception.BusinessException;
import com.techtalk.mapper.*;
import com.techtalk.service.FavoriteService;
import com.techtalk.vo.ArticleListVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final UserActionMapper userActionMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final TagMapper tagMapper;
    private final ArticleTagMapper articleTagMapper;

    @Override
    @Transactional
    public Result<Void> toggleFavorite(Long articleId, Long userId) {
        if (articleMapper.selectById(articleId) == null) {
            throw new BusinessException(404, "文章不存在");
        }

        UserAction existing = userActionMapper.selectOne(new LambdaQueryWrapper<UserAction>()
                .eq(UserAction::getUserId, userId)
                .eq(UserAction::getTargetId, articleId)
                .eq(UserAction::getTargetType, ActionType.ARTICLE_FAVORITE));

        if (existing != null) {
            userActionMapper.deleteById(existing.getId());
            log.info("取消收藏, articleId: {}, userId: {}", articleId, userId);
            return Result.success("已取消收藏", null);
        } else {
            UserAction action = new UserAction();
            action.setUserId(userId);
            action.setTargetId(articleId);
            action.setTargetType(ActionType.ARTICLE_FAVORITE);
            userActionMapper.insert(action);
            log.info("收藏成功, articleId: {}, userId: {}", articleId, userId);
            return Result.success("收藏成功", null);
        }
    }

    @Override
    public Result<PageResult<ArticleListVO>> getUserFavorites(int page, int pageSize, Long userId) {
        // 分页查询用户收藏记录
        IPage<UserAction> actionPage = userActionMapper.selectPage(
                new Page<>(page, pageSize),
                new LambdaQueryWrapper<UserAction>()
                        .eq(UserAction::getUserId, userId)
                        .eq(UserAction::getTargetType, ActionType.ARTICLE_FAVORITE)
                        .orderByDesc(UserAction::getCreatedAt)
        );

        List<UserAction> actions = actionPage.getRecords();
        if (actions.isEmpty()) {
            return Result.success(new PageResult<>(Collections.emptyList(), 0, page, pageSize, 0));
        }

        // 收集文章ID
        List<Long> articleIds = actions.stream().map(UserAction::getTargetId).collect(Collectors.toList());

        // 批量加载文章
        List<Article> articles = articleMapper.selectBatchIds(articleIds);
        Map<Long, Article> articleMap = articles.stream()
                .collect(Collectors.toMap(Article::getId, a -> a));

        // 按收藏时间排序
        List<Article> sortedArticles = articleIds.stream()
                .map(articleMap::get)
                .filter(Objects::nonNull)
                .collect(Collectors.toList());

        // 批量加载关联数据
        Set<Long> userIds = sortedArticles.stream().map(Article::getUserId).collect(Collectors.toSet());
        Set<Integer> categoryIds = sortedArticles.stream()
                .map(Article::getCategoryId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Integer, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, c -> c));

        List<ArticleListVO> records = sortedArticles.stream().map(a -> {
            User author = userMap.get(a.getUserId());
            Category cat = categoryMap.get(a.getCategoryId());
            List<String> tags = getArticleTags(a.getId());
            return ArticleListVO.builder()
                    .id(a.getId()).userId(a.getUserId())
                    .username(author != null ? author.getUsername() : null)
                    .title(a.getTitle()).summary(a.getSummary())
                    .categoryId(a.getCategoryId())
                    .categoryName(cat != null ? cat.getName() : null)
                    .tags(tags).viewCount(a.getViewCount())
                    .likeCount(a.getLikeCount()).commentCount(a.getCommentCount())
                    .isTop(a.getIsTop()).createdAt(a.getCreatedAt())
                    .build();
        }).collect(Collectors.toList());

        return Result.success(new PageResult<>(
                records, actionPage.getTotal(), actionPage.getCurrent(), actionPage.getSize(), actionPage.getPages()));
    }

    private List<String> getArticleTags(Long articleId) {
        List<ArticleTag> ats = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId));
        if (ats.isEmpty()) return Collections.emptyList();
        Set<Integer> tagIds = ats.stream().map(ArticleTag::getTagId).collect(Collectors.toSet());
        return tagMapper.selectBatchIds(tagIds).stream().map(Tag::getName).collect(Collectors.toList());
    }
}
