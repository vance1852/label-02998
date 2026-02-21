package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.dto.RecipeDTO;
import com.recipe.entity.Recipe;
import com.recipe.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/recipe")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    @GetMapping("/list")
    public Result<PageResult<Recipe>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        return Result.success(recipeService.list(page, size, categoryId, keyword));
    }

    @GetMapping("/{id}")
    public Result<Recipe> getById(@PathVariable Long id) {
        return Result.success(recipeService.getById(id));
    }

    @PostMapping
    @OperLog(module = "菜谱", action = "创建")
    public Result<Recipe> create(@Valid @RequestBody RecipeDTO dto) {
        return Result.success(recipeService.create(dto));
    }

    @PutMapping("/{id}")
    @OperLog(module = "菜谱", action = "更新")
    public Result<Recipe> update(@PathVariable Long id, @Valid @RequestBody RecipeDTO dto) {
        return Result.success(recipeService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    @OperLog(module = "菜谱", action = "删除")
    public Result<Void> delete(@PathVariable Long id) {
        recipeService.delete(id);
        return Result.success();
    }

    @GetMapping("/hot")
    public Result<PageResult<Recipe>> hot(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(recipeService.getHotRecipes(page, size));
    }

    @GetMapping("/search")
    public Result<PageResult<Recipe>> search(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(recipeService.list(page, size, null, keyword));
    }

    @GetMapping("/user/{userId}")
    public Result<PageResult<Recipe>> userRecipes(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(recipeService.getUserRecipes(userId, page, size));
    }
}
