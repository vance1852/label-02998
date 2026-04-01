package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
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

@Slf4j
@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingMapper ratingMapper;
    private final RecipeMapper recipeMapper;

    @Transactional
    public void submitRating(Long recipeId, Integer score) {
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在1-5星之间");
        }
        
        Long userId = UserContext.getUserId();
        
        Recipe recipe = recipeMapper.selectById(recipeId);
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        
        Rating existRating = ratingMapper.selectOne(
            new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getRecipeId, recipeId)
        );
        
        if (existRating != null) {
            int oldScore = existRating.getScore();
            existRating.setScore(score);
            ratingMapper.updateById(existRating);
            
            updateRecipeRating(recipeId, recipe, oldScore, score, false);
            log.info("修改评分: userId={}, recipeId={}, oldScore={}, newScore={}", userId, recipeId, oldScore, score);
        } else {
            Rating rating = new Rating();
            rating.setUserId(userId);
            rating.setRecipeId(recipeId);
            rating.setScore(score);
            ratingMapper.insert(rating);
            
            updateRecipeRating(recipeId, recipe, null, score, true);
            log.info("提交评分: userId={}, recipeId={}, score={}", userId, recipeId, score);
        }
    }

    private void updateRecipeRating(Long recipeId, Recipe recipe, Integer oldScore, Integer newScore, boolean isNew) {
        Double currentAvg = recipe.getRatingAvg();
        Integer currentCount = recipe.getRatingCount();
        
        if (currentAvg == null) currentAvg = 0.0;
        if (currentCount == null) currentCount = 0;
        
        double totalScore = currentAvg * currentCount;
        
        if (isNew) {
            currentCount++;
            totalScore += newScore;
        } else {
            totalScore = totalScore - oldScore + newScore;
        }
        
        double newAvg = currentCount > 0 ? totalScore / currentCount : 0.0;
        
        recipeMapper.update(null,
            new LambdaUpdateWrapper<Recipe>()
                .eq(Recipe::getId, recipeId)
                .set(Recipe::getRatingAvg, Math.round(newAvg * 10.0) / 10.0)
                .set(Recipe::getRatingCount, currentCount)
        );
    }

    public Integer getUserRating(Long recipeId) {
        Long userId = UserContext.getUserId();
        if (userId == null) {
            return null;
        }
        
        Rating rating = ratingMapper.selectOne(
            new LambdaQueryWrapper<Rating>()
                .eq(Rating::getUserId, userId)
                .eq(Rating::getRecipeId, recipeId)
        );
        
        return rating != null ? rating.getScore() : null;
    }
}
