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

    @PostMapping("/{recipeId}")
    @OperLog(module = "评分", action = "提交评分")
    public Result<Void> submitRating(
            @PathVariable Long recipeId,
            @RequestParam Integer score) {
        ratingService.submitRating(recipeId, score);
        return Result.success();
    }

    @GetMapping("/{recipeId}/my")
    public Result<Integer> getUserRating(@PathVariable Long recipeId) {
        return Result.success(ratingService.getUserRating(recipeId));
    }
}
