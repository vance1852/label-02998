package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.Result;
import com.recipe.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/rating")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping("/{recipeId}/{score}")
    @OperLog(module = "评分", action = "菜谱评分")
    public Result<Void> rate(@PathVariable Long recipeId, @PathVariable Integer score) {
        ratingService.rate(recipeId, score);
        return Result.success();
    }

    @GetMapping("/{recipeId}")
    public Result<Integer> getUserRating(@PathVariable Long recipeId) {
        return Result.success(ratingService.getUserRating(recipeId));
    }
}
