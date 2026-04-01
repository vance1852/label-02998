package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.dto.RecipeDTO;
import com.recipe.entity.*;
import com.recipe.mapper.*;
import com.recipe.util.UserContext;
import com.recipe.entity.Rating;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecipeService {

    private final RecipeMapper recipeMapper;
    private final RecipeStepMapper stepMapper;
    private final RecipeIngredientMapper ingredientMapper;
    private final UserMapper userMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;
    private final CommentMapper commentMapper;
    private final RatingMapper ratingMapper;

    public PageResult<Recipe> list(int page, int size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<Recipe>()
            .eq(Recipe::getStatus, 1)
            .eq(categoryId != null, Recipe::getCategoryId, categoryId)
            .like(StringUtils.hasText(keyword), Recipe::getTitle, keyword)
            .orderByDesc(Recipe::getCreatedAt);
        
        Page<Recipe> pageResult = recipeMapper.selectPage(new Page<>(page, size), wrapper);
        pageResult.getRecords().forEach(this::fillRecipeInfo);
        return PageResult.of(pageResult);
    }

    public Recipe getById(Long id) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null || recipe.getStatus() == 0) {
            throw new BusinessException("菜谱不存在");
        }
        
        // 增加浏览量
        recipe.setViewCount(recipe.getViewCount() + 1);
        recipeMapper.updateById(recipe);
        
        fillRecipeDetail(recipe);
        return recipe;
    }

    @Transactional
    public Recipe create(RecipeDTO dto) {
        Long userId = UserContext.getUserId();
        
        Recipe recipe = new Recipe();
        recipe.setUserId(userId);
        recipe.setCategoryId(dto.getCategoryId());
        recipe.setTitle(dto.getTitle());
        recipe.setCoverImage(dto.getCoverImage());
        recipe.setDescription(dto.getDescription());
        recipe.setDifficulty(dto.getDifficulty());
        recipe.setCookTime(dto.getCookTime());
        recipe.setStatus(1);
        recipeMapper.insert(recipe);
        
        saveStepsAndIngredients(recipe.getId(), dto);
        
        log.info("创建菜谱: userId={}, recipeId={}, title={}", userId, recipe.getId(), dto.getTitle());
        return recipe;
    }

    @Transactional
    public Recipe update(Long id, RecipeDTO dto) {
        Long userId = UserContext.getUserId();
        Recipe recipe = recipeMapper.selectById(id);
        
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        Integer role = UserContext.getRole();
        if (!recipe.getUserId().equals(userId) && (role == null || role != 1)) {
            throw new BusinessException("无权修改此菜谱");
        }
        
        recipe.setCategoryId(dto.getCategoryId());
        recipe.setTitle(dto.getTitle());
        recipe.setCoverImage(dto.getCoverImage());
        recipe.setDescription(dto.getDescription());
        recipe.setDifficulty(dto.getDifficulty());
        recipe.setCookTime(dto.getCookTime());
        recipeMapper.updateById(recipe);
        
        // 删除旧的步骤和食材
        stepMapper.delete(new LambdaQueryWrapper<RecipeStep>().eq(RecipeStep::getRecipeId, id));
        ingredientMapper.delete(new LambdaQueryWrapper<RecipeIngredient>().eq(RecipeIngredient::getRecipeId, id));
        
        saveStepsAndIngredients(id, dto);
        
        log.info("更新菜谱: userId={}, recipeId={}", userId, id);
        return recipe;
    }

    @Transactional
    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        Recipe recipe = recipeMapper.selectById(id);
        
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        Integer role = UserContext.getRole();
        if (!recipe.getUserId().equals(userId) && (role == null || role != 1)) {
            throw new BusinessException("无权删除此菜谱");
        }
        
        recipeMapper.deleteById(id);
        stepMapper.delete(new LambdaQueryWrapper<RecipeStep>().eq(RecipeStep::getRecipeId, id));
        ingredientMapper.delete(new LambdaQueryWrapper<RecipeIngredient>().eq(RecipeIngredient::getRecipeId, id));
        
        log.info("删除菜谱: userId={}, recipeId={}", userId, id);
    }

    public PageResult<Recipe> getHotRecipes(int page, int size) {
        Page<Recipe> pageResult = recipeMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Recipe>()
                .eq(Recipe::getStatus, 1)
                .orderByDesc(Recipe::getFavoriteCount)
        );
        pageResult.getRecords().forEach(this::fillRecipeInfo);
        return PageResult.of(pageResult);
    }

    public PageResult<Recipe> getUserRecipes(Long userId, int page, int size) {
        Page<Recipe> pageResult = recipeMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Recipe>()
                .eq(Recipe::getUserId, userId)
                .eq(Recipe::getStatus, 1)
                .orderByDesc(Recipe::getCreatedAt)
        );
        pageResult.getRecords().forEach(this::fillRecipeInfo);
        return PageResult.of(pageResult);
    }

    private void saveStepsAndIngredients(Long recipeId, RecipeDTO dto) {
        if (dto.getSteps() != null) {
            for (int i = 0; i < dto.getSteps().size(); i++) {
                RecipeDTO.StepDTO stepDto = dto.getSteps().get(i);
                RecipeStep step = new RecipeStep();
                step.setRecipeId(recipeId);
                step.setStepNumber(i + 1);
                step.setDescription(stepDto.getDescription());
                step.setImage(stepDto.getImage());
                stepMapper.insert(step);
            }
        }
        
        if (dto.getIngredients() != null) {
            for (RecipeDTO.IngredientDTO ingDto : dto.getIngredients()) {
                RecipeIngredient ingredient = new RecipeIngredient();
                ingredient.setRecipeId(recipeId);
                ingredient.setName(ingDto.getName());
                ingredient.setAmount(ingDto.getAmount());
                ingredientMapper.insert(ingredient);
            }
        }
    }

    private void fillRecipeInfo(Recipe recipe) {
        recipe.setAuthor(userMapper.selectById(recipe.getUserId()));
        recipe.setCategory(categoryMapper.selectById(recipe.getCategoryId()));
    }

    private void fillRecipeDetail(Recipe recipe) {
        fillRecipeInfo(recipe);
        
        recipe.setSteps(stepMapper.selectList(
            new LambdaQueryWrapper<RecipeStep>()
                .eq(RecipeStep::getRecipeId, recipe.getId())
                .orderByAsc(RecipeStep::getStepNumber)
        ));
        
        recipe.setIngredients(ingredientMapper.selectList(
            new LambdaQueryWrapper<RecipeIngredient>().eq(RecipeIngredient::getRecipeId, recipe.getId())
        ));
        
        Long commentCount = commentMapper.selectCount(
            new LambdaQueryWrapper<Comment>().eq(Comment::getRecipeId, recipe.getId())
        );
        recipe.setCommentCount(commentCount != null ? commentCount.intValue() : 0);
        
        Long userId = UserContext.getUserId();
        if (userId != null) {
            recipe.setIsFavorited(favoriteMapper.selectCount(
                new LambdaQueryWrapper<Favorite>()
                    .eq(Favorite::getUserId, userId)
                    .eq(Favorite::getRecipeId, recipe.getId())
            ) > 0);
            
            Rating userRating = ratingMapper.selectOne(
                new LambdaQueryWrapper<Rating>()
                    .eq(Rating::getUserId, userId)
                    .eq(Rating::getRecipeId, recipe.getId())
            );
            recipe.setUserRating(userRating != null ? userRating.getScore() : null);
        }
    }
}
