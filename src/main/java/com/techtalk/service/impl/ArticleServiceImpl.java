package com.techtalk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techtalk.common.ActionType;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.ArticleDTO;
import com.techtalk.entity.*;
import com.techtalk.exception.BusinessException;
import com.techtalk.mapper.*;
import com.techtalk.service.ArticleService;
import com.techtalk.vo.ArticleListVO;
import com.techtalk.vo.ArticleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ArticleServiceImpl implements ArticleService {

    private final ArticleMapper articleMapper;
    private final ArticleTagMapper articleTagMapper;
    private final TagMapper tagMapper;
    private final CategoryMapper categoryMapper;
    private final UserMapper userMapper;
    private final UserActionMapper userActionMapper;

    @Override
    @Transactional
    public Result<Long> createArticle(ArticleDTO dto, Long userId) {
        Article article = new Article();
        article.setUserId(userId);
        article.setTitle(dto.getTitle());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCategoryId(dto.getCategoryId());
        article.setStatus(dto.getStatus() != null ? dto.getStatus() : 1);
        article.setViewCount(0);
        article.setLikeCount(0);
        article.setCommentCount(0);
        articleMapper.insert(article);

        // 保存标签关联
        saveArticleTags(article.getId(), dto.getTagIds());

        log.info("文章发布成功, id: {}, userId: {}", article.getId(), userId);
        return Result.success("发布成功", article.getId());
    }

    @Override
    @Transactional
    public Result<Void> updateArticle(Long articleId, ArticleDTO dto, Long userId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能编辑自己的文章");
        }

        article.setTitle(dto.getTitle());
        article.setSummary(dto.getSummary());
        article.setContent(dto.getContent());
        article.setCategoryId(dto.getCategoryId());
        if (dto.getStatus() != null) {
            article.setStatus(dto.getStatus());
        }
        articleMapper.updateById(article);

        // 更新标签：先删后增
        articleTagMapper.delete(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId)
        );
        saveArticleTags(articleId, dto.getTagIds());

        log.info("文章更新成功, id: {}", articleId);
        return Result.success("更新成功", null);
    }

    @Override
    @Transactional
    public Result<Void> deleteArticle(Long articleId, Long userId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }
        if (!article.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的文章");
        }

        articleMapper.deleteById(articleId);
        articleTagMapper.delete(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId)
        );

        log.info("文章删除成功, id: {}", articleId);
        return Result.success("删除成功", null);
    }

    @Override
    public Result<ArticleVO> getArticleById(Long articleId, Long currentUserId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }

        // 增加浏览量
        article.setViewCount(article.getViewCount() + 1);
        articleMapper.updateById(article);

        // 加载关联信息
        User author = userMapper.selectById(article.getUserId());
        Category category = article.getCategoryId() != null
                ? categoryMapper.selectById(article.getCategoryId()) : null;
        List<String> tags = getArticleTags(articleId);

        // 查询当前用户的互动状态
        Boolean isLiked = currentUserId != null && isLiked(articleId, currentUserId, ActionType.ARTICLE_LIKE);
        Boolean isFavorited = currentUserId != null && isLiked(articleId, currentUserId, ActionType.ARTICLE_FAVORITE);

        return Result.success(toArticleVO(article, author, category, tags, isLiked, isFavorited));
    }

    @Override
    public Result<PageResult<ArticleListVO>> pageArticles(int page, int pageSize, Integer categoryId, String keyword, Long currentUserId) {
        LambdaQueryWrapper<Article> wrapper = new LambdaQueryWrapper<Article>()
                .eq(Article::getStatus, 1)  // 只查已发布的
                .orderByDesc(Article::getIsTop)
                .orderByDesc(Article::getCreatedAt);

        if (categoryId != null) {
            wrapper.eq(Article::getCategoryId, categoryId);
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.and(w -> w.like(Article::getTitle, keyword).or().like(Article::getSummary, keyword));
        }

        IPage<Article> iPage = articleMapper.selectPage(new Page<>(page, pageSize), wrapper);

        List<Article> articles = iPage.getRecords();
        if (articles.isEmpty()) {
            PageResult<ArticleListVO> emptyResult = new PageResult<>(
                    Collections.emptyList(), 0, page, pageSize, 0);
            return Result.success(emptyResult);
        }

        // 批量加载关联数据
        Set<Long> userIds = articles.stream().map(Article::getUserId).collect(Collectors.toSet());
        Set<Integer> categoryIds = articles.stream()
                .map(Article::getCategoryId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> articleIds = articles.stream().map(Article::getId).collect(Collectors.toSet());

        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));
        Map<Integer, Category> categoryMap = categoryMapper.selectBatchIds(categoryIds).stream()
                .collect(Collectors.toMap(Category::getId, c -> c));
        Map<Long, List<String>> tagMap = batchGetArticleTags(articleIds);

        List<ArticleListVO> records = articles.stream().map(a -> {
            User author = userMap.get(a.getUserId());
            Category cat = categoryMap.get(a.getCategoryId());
            List<String> tags = tagMap.getOrDefault(a.getId(), Collections.emptyList());
            Boolean liked = currentUserId != null && isLiked(a.getId(), currentUserId, ActionType.ARTICLE_LIKE);
            return toArticleListVO(a, author, cat, tags, liked);
        }).collect(Collectors.toList());

        return Result.success(new PageResult<>(
                records, iPage.getTotal(), iPage.getCurrent(), iPage.getSize(), iPage.getPages()
        ));
    }

    // ==================== 私有方法 ====================

    /** 保存文章标签关联 */
    private void saveArticleTags(Long articleId, List<Integer> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) return;
        for (Integer tagId : tagIds) {
            ArticleTag at = new ArticleTag();
            at.setArticleId(articleId);
            at.setTagId(tagId);
            articleTagMapper.insert(at);
        }
    }

    /** 获取单篇文章的标签名列表 */
    private List<String> getArticleTags(Long articleId) {
        List<ArticleTag> ats = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().eq(ArticleTag::getArticleId, articleId)
        );
        if (ats.isEmpty()) return Collections.emptyList();
        Set<Integer> tagIds = ats.stream().map(ArticleTag::getTagId).collect(Collectors.toSet());
        return tagMapper.selectBatchIds(tagIds).stream()
                .map(Tag::getName)
                .collect(Collectors.toList());
    }

    /** 批量获取文章标签映射 */
    private Map<Long, List<String>> batchGetArticleTags(Set<Long> articleIds) {
        List<ArticleTag> ats = articleTagMapper.selectList(
                new LambdaQueryWrapper<ArticleTag>().in(ArticleTag::getArticleId, articleIds)
        );
        if (ats.isEmpty()) return Collections.emptyMap();

        Set<Integer> allTagIds = ats.stream().map(ArticleTag::getTagId).collect(Collectors.toSet());
        Map<Integer, String> tagMap = tagMapper.selectBatchIds(allTagIds).stream()
                .collect(Collectors.toMap(Tag::getId, Tag::getName));

        Map<Long, List<String>> result = new HashMap<>();
        for (ArticleTag at : ats) {
            String tagName = tagMap.get(at.getTagId());
            if (tagName != null) {
                result.computeIfAbsent(at.getArticleId(), k -> new ArrayList<>()).add(tagName);
            }
        }
        return result;
    }

    /** 转换为详情 VO */
    private ArticleVO toArticleVO(Article a, User author, Category category, List<String> tags,
                                   Boolean isLiked, Boolean isFavorited) {
        return ArticleVO.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .username(author != null ? author.getUsername() : null)
                .title(a.getTitle())
                .summary(a.getSummary())
                .content(a.getContent())
                .contentHtml(a.getContentHtml())
                .categoryId(a.getCategoryId())
                .categoryName(category != null ? category.getName() : null)
                .tags(tags)
                .viewCount(a.getViewCount())
                .likeCount(a.getLikeCount())
                .commentCount(a.getCommentCount())
                .status(a.getStatus())
                .isTop(a.getIsTop())
                .createdAt(a.getCreatedAt())
                .updatedAt(a.getUpdatedAt())
                .isLiked(isLiked)
                .isFavorited(isFavorited)
                .build();
    }

    /** 转换为列表 VO（不含正文） */
    private ArticleListVO toArticleListVO(Article a, User author, Category category, List<String> tags,
                                           Boolean isLiked) {
        return ArticleListVO.builder()
                .id(a.getId())
                .userId(a.getUserId())
                .username(author != null ? author.getUsername() : null)
                .title(a.getTitle())
                .summary(a.getSummary())
                .categoryId(a.getCategoryId())
                .categoryName(category != null ? category.getName() : null)
                .tags(tags)
                .viewCount(a.getViewCount())
                .likeCount(a.getLikeCount())
                .commentCount(a.getCommentCount())
                .isTop(a.getIsTop())
                .createdAt(a.getCreatedAt())
                .isLiked(isLiked)
                .build();
    }

    /** 检查用户是否对某个目标有点赞/收藏行为 */
    private boolean isLiked(Long targetId, Long userId, int actionType) {
        return userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                .eq(UserAction::getUserId, userId)
                .eq(UserAction::getTargetId, targetId)
                .eq(UserAction::getTargetType, actionType)) > 0;
    }
}
