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

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RatingService {

    private final RatingMapper ratingMapper;
    private final RecipeMapper recipeMapper;

    public void rate(Long recipeId, Integer score) {
        Long userId = UserContext.getUserId();
        
        if (score < 1 || score > 5) {
            throw new BusinessException("评分必须在1-5星之间");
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
            int oldScore = exist.getScore();
            exist.setScore(score);
            ratingMapper.updateById(exist);
            
            updateRecipeRating(recipeId, oldScore, score, false);
            log.info("更新评分: userId={}, recipeId={}, oldScore={}, newScore={}", userId, recipeId, oldScore, score);
        } else {
            Rating rating = new Rating();
            rating.setUserId(userId);
            rating.setRecipeId(recipeId);
            rating.setScore(score);
            ratingMapper.insert(rating);
            
            updateRecipeRating(recipeId, null, score, true);
            log.info("提交评分: userId={}, recipeId={}, score={}", userId, recipeId, score);
        }
    }

    private void updateRecipeRating(Long recipeId, Integer oldScore, Integer newScore, boolean isNew) {
        Recipe recipe = recipeMapper.selectById(recipeId);
        
        int totalScore;
        int count;
        
        if (isNew) {
            count = recipe.getRatingCount() + 1;
            totalScore = recipe.getRatingAvg().multiply(new BigDecimal(recipe.getRatingCount())).intValue() + newScore;
        } else {
            count = recipe.getRatingCount();
            totalScore = recipe.getRatingAvg().multiply(new BigDecimal(recipe.getRatingCount())).intValue() - oldScore + newScore;
        }
        
        BigDecimal avg = count > 0 ? new BigDecimal(totalScore).divide(new BigDecimal(count), 2, RoundingMode.HALF_UP) : BigDecimal.ZERO;
        
        recipe.setRatingAvg(avg);
        recipe.setRatingCount(count);
        recipeMapper.updateById(recipe);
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
