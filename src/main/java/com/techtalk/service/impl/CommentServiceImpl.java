package com.techtalk.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.dto.CommentDTO;
import com.techtalk.entity.Article;
import com.techtalk.entity.Comment;
import com.techtalk.entity.User;
import com.techtalk.exception.BusinessException;
import com.techtalk.mapper.ArticleMapper;
import com.techtalk.mapper.CommentMapper;
import com.techtalk.mapper.UserMapper;
import com.techtalk.service.CommentService;
import com.techtalk.vo.CommentVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final ArticleMapper articleMapper;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public Result<Void> createComment(CommentDTO dto, Long userId) {
        // 验证文章存在
        Article article = articleMapper.selectById(dto.getArticleId());
        if (article == null) {
            throw new BusinessException(404, "文章不存在");
        }

        Comment comment = new Comment();
        comment.setArticleId(dto.getArticleId());
        comment.setUserId(userId);
        comment.setContent(dto.getContent());

        if (dto.getParentId() != null) {
            comment.setParentId(dto.getParentId());
            // 验证父评论存在
            Comment parent = commentMapper.selectById(dto.getParentId());
            if (parent == null) {
                throw new BusinessException(404, "父评论不存在");
            }
            comment.setReplyToId(dto.getReplyToId() != null ? dto.getReplyToId() : dto.getParentId());
            comment.setReplyToUid(dto.getReplyToUid());
        }

        commentMapper.insert(comment);

        // 更新文章评论数
        article.setCommentCount(article.getCommentCount() + 1);
        articleMapper.updateById(article);

        log.info("评论发布成功, articleId: {}, userId: {}", dto.getArticleId(), userId);
        return Result.success("评论成功", null);
    }

    @Override
    public Result<PageResult<CommentVO>> getCommentsByArticle(Long articleId, int page, int pageSize) {
        // 分页查询一级评论（parent_id = 0）
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
                .eq(Comment::getArticleId, articleId)
                .eq(Comment::getParentId, 0L)
                .orderByDesc(Comment::getCreatedAt);

        IPage<Comment> iPage = commentMapper.selectPage(new Page<>(page, pageSize), wrapper);
        List<Comment> firstComments = iPage.getRecords();

        if (firstComments.isEmpty()) {
            return Result.success(new PageResult<>(
                    Collections.emptyList(), 0, page, pageSize, 0));
        }

        // 收集一级评论ID
        Set<Long> parentIds = firstComments.stream().map(Comment::getId).collect(Collectors.toSet());

        // 查询所有子回复
        List<Comment> allReplies = commentMapper.selectList(
                new LambdaQueryWrapper<Comment>()
                        .in(Comment::getParentId, parentIds)
                        .orderByAsc(Comment::getCreatedAt)
        );

        // 批量加载用户信息
        Set<Long> userIds = new HashSet<>();
        firstComments.forEach(c -> userIds.add(c.getUserId()));
        allReplies.forEach(c -> {
            userIds.add(c.getUserId());
            if (c.getReplyToUid() != null) userIds.add(c.getReplyToUid());
        });
        Map<Long, User> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(User::getId, u -> u));

        // 按 parent_id 分组子回复
        Map<Long, List<Comment>> replyGroup = allReplies.stream()
                .collect(Collectors.groupingBy(Comment::getParentId));

        // 组装树形结构
        List<CommentVO> records = firstComments.stream()
                .map(c -> toCommentVO(c, userMap, replyGroup))
                .collect(Collectors.toList());

        return Result.success(new PageResult<>(
                records, iPage.getTotal(), iPage.getCurrent(), iPage.getSize(), iPage.getPages()));
    }

    @Override
    @Transactional
    public Result<Void> deleteComment(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new BusinessException(404, "评论不存在");
        }
        if (!comment.getUserId().equals(userId)) {
            throw new BusinessException(403, "只能删除自己的评论");
        }

        // 检查是否有子回复
        Long replyCount = commentMapper.selectCount(
                new LambdaQueryWrapper<Comment>().eq(Comment::getParentId, commentId)
        );

        if (replyCount > 0) {
            // 有子回复：标记为删除状态
            comment.setStatus(1);
            commentMapper.updateById(comment);
        } else {
            // 无子回复：直接删除
            commentMapper.deleteById(commentId);
        }

        // 更新文章评论数
        Article article = articleMapper.selectById(comment.getArticleId());
        if (article != null && article.getCommentCount() > 0) {
            article.setCommentCount(article.getCommentCount() - 1);
            articleMapper.updateById(article);
        }

        log.info("评论删除成功, id: {}", commentId);
        return Result.success("删除成功", null);
    }

    // ==================== 私有方法 ====================

    private CommentVO toCommentVO(Comment c, Map<Long, User> userMap,
                                   Map<Long, List<Comment>> replyGroup) {
        User user = userMap.get(c.getUserId());
        String replyToUsername = c.getReplyToUid() != null && userMap.containsKey(c.getReplyToUid())
                ? userMap.get(c.getReplyToUid()).getUsername() : null;

        // 已删除的评论
        String content = c.getStatus() == 1 ? "该评论已被删除" : c.getContent();

        // 构建子回复列表
        List<CommentVO> children = Collections.emptyList();
        List<Comment> replies = replyGroup.get(c.getId());
        if (replies != null && !replies.isEmpty()) {
            children = replies.stream()
                    .map(r -> toCommentVO(r, userMap, Collections.emptyMap()))  // 子回复不再嵌套
                    .collect(Collectors.toList());
        }

        return CommentVO.builder()
                .id(c.getId())
                .articleId(c.getArticleId())
                .userId(c.getUserId())
                .username(user != null ? user.getUsername() : null)
                .avatarUrl(user != null ? user.getAvatarUrl() : null)
                .content(content)
                .parentId(c.getParentId())
                .replyToId(c.getReplyToId())
                .replyToUid(c.getReplyToUid())
                .replyToUsername(replyToUsername)
                .likeCount(c.getLikeCount())
                .createdAt(c.getCreatedAt())
                .children(children.isEmpty() ? null : children)
                .replyCount(replies != null ? replies.size() : 0)
                .build();
    }
}
