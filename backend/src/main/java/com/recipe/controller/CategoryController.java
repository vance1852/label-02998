package com.recipe.controller;

import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.entity.Category;
import com.recipe.entity.Recipe;
import com.recipe.service.CategoryService;
import com.recipe.service.RecipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/category")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final RecipeService recipeService;

    @GetMapping("/list")
    public Result<List<Category>> list() {
        return Result.success(categoryService.list());
    }

    @GetMapping("/{id}/recipes")
    public Result<PageResult<Recipe>> recipes(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(recipeService.list(page, size, id, null));
    }
}
