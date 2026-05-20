package com.techtalk.service;

import com.techtalk.common.PageResult;
import com.techtalk.common.Result;
import com.techtalk.vo.ArticleListVO;

public interface FavoriteService {

    /** 收藏/取消收藏文章 */
    Result<Void> toggleFavorite(Long articleId, Long userId);

    /** 获取用户收藏列表 */
    Result<PageResult<ArticleListVO>> getUserFavorites(int page, int pageSize, Long userId);
}
