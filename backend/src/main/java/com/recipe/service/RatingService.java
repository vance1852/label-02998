package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recipe.common.BusinessException;
import com.recipe.entity.Rating;
import com.recipe.entity.Recipe;
import com.recipe.mapper.RatingMapper;
import com.recipe.mapper.RecipeMapper;
import com.recipe.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingMapper ratingMapper;
    private final RecipeMapper recipeMapper;

    @Transactional
    public void rate(Long recipeId, Integer score) {
        Long userId = UserContext.getUserId();

        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        Recipe recipe = recipeMapper.selectById(recipeId);
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }

        Rating exist = ratingMapper.selectOne(
            new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getRecipeId, recipeId)
        );

        if (exist != null) {
            exist.setScore(score);
            ratingMapper.updateById(exist);
            log.info("更新评分: userId={}, recipeId={}, score={}", userId, recipeId, score);
        } else {
            Rating rating = new Rating();
            rating.setUserId(userId);
            rating.setRecipeId(recipeId);
            rating.setScore(score);
            ratingMapper.insert(rating);
            log.info("新增评分: userId={}, recipeId={}, score={}", userId, recipeId, score);
        }

        updateRecipeRating(recipeId);
    }

    public Rating getUserRating(Long recipeId) {
        Long userId = UserContext.getUserId();
        return ratingMapper.selectOne(
            new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getRecipeId, recipeId)
        );
    }

    private void updateRecipeRating(Long recipeId) {
        List<Rating> ratings = ratingMapper.selectList(
            new LambdaQueryWrapper<Rating>().eq(Rating::getRecipeId, recipeId)
        );

        Recipe recipe = recipeMapper.selectById(recipeId);
        if (recipe == null) return;

        int count = ratings.size();
        BigDecimal avgRating = BigDecimal.ZERO;

        if (count > 0) {
            int totalScore = ratings.stream().mapToInt(Rating::getScore).sum();
            avgRating = BigDecimal.valueOf(totalScore)
                .divide(BigDecimal.valueOf(count), 2, RoundingMode.HALF_UP);
        }

        recipe.setRatingCount(count);
        recipe.setAvgRating(avgRating);
        recipeMapper.updateById(recipe);
    }
}
