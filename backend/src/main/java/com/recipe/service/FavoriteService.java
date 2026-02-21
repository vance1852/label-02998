package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.entity.Favorite;
import com.recipe.entity.Recipe;
import com.recipe.mapper.FavoriteMapper;
import com.recipe.mapper.RecipeMapper;
import com.recipe.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteService {

    private final FavoriteMapper favoriteMapper;
    private final RecipeMapper recipeMapper;

    public void favorite(Long recipeId) {
        Long userId = UserContext.getUserId();
        
        Recipe recipe = recipeMapper.selectById(recipeId);
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        
        Favorite exist = favoriteMapper.selectOne(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecipeId, recipeId)
        );
        if (exist != null) {
            throw new BusinessException("已收藏该菜谱");
        }
        
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setRecipeId(recipeId);
        favoriteMapper.insert(favorite);
        
        // 更新收藏数
        recipe.setFavoriteCount(recipe.getFavoriteCount() + 1);
        recipeMapper.updateById(recipe);
        
        log.info("收藏菜谱: userId={}, recipeId={}", userId, recipeId);
    }

    public void unfavorite(Long recipeId) {
        Long userId = UserContext.getUserId();
        
        int deleted = favoriteMapper.delete(
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .eq(Favorite::getRecipeId, recipeId)
        );
        
        if (deleted > 0) {
            Recipe recipe = recipeMapper.selectById(recipeId);
            if (recipe != null && recipe.getFavoriteCount() > 0) {
                recipe.setFavoriteCount(recipe.getFavoriteCount() - 1);
                recipeMapper.updateById(recipe);
            }
        }
        
        log.info("取消收藏: userId={}, recipeId={}", userId, recipeId);
    }

    public PageResult<Recipe> list(int page, int size) {
        Long userId = UserContext.getUserId();
        
        Page<Favorite> favPage = favoriteMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, userId)
                .orderByDesc(Favorite::getCreatedAt)
        );
        
        Page<Recipe> recipePage = new Page<>(page, size);
        recipePage.setTotal(favPage.getTotal());
        recipePage.setRecords(favPage.getRecords().stream()
            .map(f -> recipeMapper.selectById(f.getRecipeId()))
            .filter(r -> r != null && r.getStatus() == 1)
            .toList());
        
        return PageResult.of(recipePage);
    }
}
