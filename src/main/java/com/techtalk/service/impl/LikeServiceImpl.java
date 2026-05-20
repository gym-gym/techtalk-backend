package com.techtalk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.techtalk.common.ActionType;
import com.techtalk.common.Result;
import com.techtalk.entity.Article;
import com.techtalk.entity.Comment;
import com.techtalk.entity.UserAction;
import com.techtalk.exception.BusinessException;
import com.techtalk.mapper.ArticleMapper;
import com.techtalk.mapper.CommentMapper;
import com.techtalk.mapper.UserActionMapper;
import com.techtalk.service.LikeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class LikeServiceImpl implements LikeService {

    private static final String LIKE_COUNT_KEY = "like:count:%s:%d";    // like:count:{type}:{targetId}
    private static final String LIKE_USER_KEY = "like:user:%s:%d";      // like:user:{type}:{targetId}

    private final UserActionMapper userActionMapper;
    private final ArticleMapper articleMapper;
    private final CommentMapper commentMapper;
    private final RedisTemplate<String, Object> redisTemplate;

    @Override
    @Transactional
    public Result<Integer> toggleArticleLike(Long articleId, Long userId) {
        Article article = articleMapper.selectById(articleId);
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }

        boolean liked = isArticleLikedByUser(articleId, userId);
        if (liked) {
            // 取消点赞
            userActionMapper.delete(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getUserId, userId)
                    .eq(UserAction::getTargetId, articleId)
                    .eq(UserAction::getTargetType, ActionType.ARTICLE_LIKE));
            redisTemplate.opsForSet().remove(userKey("article", articleId), userId.toString());
            article.setLikeCount(Math.max(0, article.getLikeCount() - 1));
            articleMapper.updateById(article);
            redisTemplate.opsForValue().set(countKey("article", articleId), article.getLikeCount());
            return Result.success("已取消点赞", article.getLikeCount());
        } else {
            // 点赞
            UserAction action = new UserAction();
            action.setUserId(userId);
            action.setTargetId(articleId);
            action.setTargetType(ActionType.ARTICLE_LIKE);
            userActionMapper.insert(action);
            redisTemplate.opsForSet().add(userKey("article", articleId), userId.toString());
            article.setLikeCount(article.getLikeCount() + 1);
            articleMapper.updateById(article);
            redisTemplate.opsForValue().set(countKey("article", articleId), article.getLikeCount());
            return Result.success("点赞成功", article.getLikeCount());
        }
    }

    @Override
    @Transactional
    public Result<Integer> toggleCommentLike(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }

        boolean liked = isCommentLikedByUser(commentId, userId);
        if (liked) {
            // 取消点赞
            userActionMapper.delete(new LambdaQueryWrapper<UserAction>()
                    .eq(UserAction::getUserId, userId)
                    .eq(UserAction::getTargetId, commentId)
                    .eq(UserAction::getTargetType, ActionType.COMMENT_LIKE));
            redisTemplate.opsForSet().remove(userKey("comment", commentId), userId.toString());
            comment.setLikeCount(Math.max(0, comment.getLikeCount() - 1));
            commentMapper.updateById(comment);
            redisTemplate.opsForValue().set(countKey("comment", commentId), comment.getLikeCount());
            return Result.success("已取消点赞", comment.getLikeCount());
        } else {
            // 点赞
            UserAction action = new UserAction();
            action.setUserId(userId);
            action.setTargetId(commentId);
            action.setTargetType(ActionType.COMMENT_LIKE);
            userActionMapper.insert(action);
            redisTemplate.opsForSet().add(userKey("comment", commentId), userId.toString());
            comment.setLikeCount(comment.getLikeCount() + 1);
            commentMapper.updateById(comment);
            redisTemplate.opsForValue().set(countKey("comment", commentId), comment.getLikeCount());
            return Result.success("点赞成功", comment.getLikeCount());
        }
    }

    @Override
    public boolean isArticleLikedByUser(Long articleId, Long userId) {
        String key = userKey("article", articleId);
        // 先查 Redis
        Boolean isMember = redisTemplate.opsForSet().isMember(key, userId.toString());
        if (Boolean.TRUE.equals(isMember)) return true;

        // Redis 未命中，查数据库并回种缓存
        Long count = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                .eq(UserAction::getUserId, userId)
                .eq(UserAction::getTargetId, articleId)
                .eq(UserAction::getTargetType, ActionType.ARTICLE_LIKE));
        if (count > 0) {
            redisTemplate.opsForSet().add(key, userId.toString());
            return true;
        }
        return false;
    }

    @Override
    public boolean isCommentLikedByUser(Long commentId, Long userId) {
        String key = userKey("comment", commentId);
        Boolean isMember = redisTemplate.opsForSet().isMember(key, userId.toString());
        if (Boolean.TRUE.equals(isMember)) return true;

        Long count = userActionMapper.selectCount(new LambdaQueryWrapper<UserAction>()
                .eq(UserAction::getUserId, userId)
                .eq(UserAction::getTargetId, commentId)
                .eq(UserAction::getTargetType, ActionType.COMMENT_LIKE));
        if (count > 0) {
            redisTemplate.opsForSet().add(key, userId.toString());
            return true;
        }
        return false;
    }

    // ==================== 私有方法 ====================

    private String countKey(String type, Long targetId) {
        return String.format(LIKE_COUNT_KEY, type, targetId);
    }

    private String userKey(String type, Long targetId) {
        return String.format(LIKE_USER_KEY, type, targetId);
    }
}
