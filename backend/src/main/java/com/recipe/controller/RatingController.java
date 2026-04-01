package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.Result;
import com.recipe.entity.Rating;
import com.recipe.service.RatingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/rating")
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    @PostMapping
    @OperLog(module = "评分", action = "评分菜谱")
    public Result<Void> rate(@RequestBody Map<String, Object> params) {
        Long recipeId = Long.valueOf(params.get("recipeId").toString());
        Integer score = Integer.valueOf(params.get("score").toString());
        ratingService.rate(recipeId, score);
        return Result.success();
    }

    @GetMapping("/{recipeId}")
    public Result<Rating> getUserRating(@PathVariable Long recipeId) {
        return Result.success(ratingService.getUserRating(recipeId));
    }
}
