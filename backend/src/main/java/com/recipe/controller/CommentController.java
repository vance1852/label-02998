package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.dto.CommentDTO;
import com.recipe.entity.Comment;
import com.recipe.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/comment")
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;

    @GetMapping("/recipe/{recipeId}")
    public Result<PageResult<Comment>> listByRecipe(
            @PathVariable Long recipeId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(commentService.listByRecipe(recipeId, page, size));
    }

    @PostMapping
    @OperLog(module = "评论", action = "发表评论")
    public Result<Comment> create(@Valid @RequestBody CommentDTO dto) {
        return Result.success(commentService.create(dto));
    }

    @DeleteMapping("/{id}")
    @OperLog(module = "评论", action = "删除评论")
    public Result<Void> delete(@PathVariable Long id) {
        commentService.delete(id);
        return Result.success();
    }
}
