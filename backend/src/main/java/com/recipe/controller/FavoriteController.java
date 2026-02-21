package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.entity.Recipe;
import com.recipe.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @PostMapping("/{recipeId}")
    @OperLog(module = "收藏", action = "收藏菜谱")
    public Result<Void> favorite(@PathVariable Long recipeId) {
        favoriteService.favorite(recipeId);
        return Result.success();
    }

    @DeleteMapping("/{recipeId}")
    @OperLog(module = "收藏", action = "取消收藏")
    public Result<Void> unfavorite(@PathVariable Long recipeId) {
        favoriteService.unfavorite(recipeId);
        return Result.success();
    }

    @GetMapping("/list")
    public Result<PageResult<Recipe>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "12") int size) {
        return Result.success(favoriteService.list(page, size));
    }
}
