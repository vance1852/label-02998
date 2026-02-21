package com.recipe.controller;

import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.entity.User;
import com.recipe.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/profile/{id}")
    public Result<User> getProfile(@PathVariable Long id) {
        return Result.success(userService.getProfile(id));
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestBody User user) {
        return Result.success(userService.updateProfile(user));
    }

    @PostMapping("/follow/{id}")
    public Result<Void> follow(@PathVariable Long id) {
        userService.follow(id);
        return Result.success();
    }

    @DeleteMapping("/follow/{id}")
    public Result<Void> unfollow(@PathVariable Long id) {
        userService.unfollow(id);
        return Result.success();
    }

    @GetMapping("/followers")
    public Result<PageResult<User>> getFollowers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(userService.getFollowers(page, size));
    }

    @GetMapping("/following")
    public Result<PageResult<User>> getFollowing(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(userService.getFollowing(page, size));
    }
}
