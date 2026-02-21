package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.recipe.entity.Category;
import com.recipe.entity.Recipe;
import com.recipe.mapper.CategoryMapper;
import com.recipe.mapper.RecipeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryMapper categoryMapper;
    private final RecipeMapper recipeMapper;

    public List<Category> list() {
        List<Category> categories = categoryMapper.selectList(
            new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSortOrder)
        );
        
        categories.forEach(c -> {
            Long count = recipeMapper.selectCount(
                new LambdaQueryWrapper<Recipe>()
                    .eq(Recipe::getCategoryId, c.getId())
                    .eq(Recipe::getStatus, 1)
            );
            c.setRecipeCount(count != null ? count.intValue() : 0);
        });
        
        return categories;
    }
}
