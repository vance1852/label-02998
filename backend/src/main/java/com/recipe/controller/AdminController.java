package com.recipe.controller;

import com.recipe.annotation.OperLog;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.common.Result;
import com.recipe.entity.Category;
import com.recipe.entity.Comment;
import com.recipe.entity.OperationLog;
import com.recipe.entity.Recipe;
import com.recipe.entity.User;
import com.recipe.service.AdminService;
import com.recipe.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    private void checkAdmin() {
        Integer role = UserContext.getRole();
        if (role == null || role != 1) {
            throw new BusinessException(403, "无管理员权限");
        }
    }

    @GetMapping("/user/list")
    public Result<PageResult<User>> userList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        return Result.success(adminService.userList(page, size, keyword));
    }

    @PutMapping("/user/{id}/status")
    @OperLog(module = "用户管理", action = "更新状态")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        checkAdmin();
        adminService.updateUserStatus(id, status);
        return Result.success();
    }

    @GetMapping("/recipe/list")
    public Result<PageResult<Recipe>> recipeList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) String sortBy,
            @RequestParam(required = false) String sortOrder) {
        checkAdmin();
        return Result.success(adminService.recipeList(page, size, keyword, status, sortBy, sortOrder));
    }

    @PutMapping("/recipe/{id}/status")
    @OperLog(module = "菜谱管理", action = "审核")
    public Result<Void> updateRecipeStatus(@PathVariable Long id, @RequestParam Integer status) {
        checkAdmin();
        adminService.updateRecipeStatus(id, status);
        return Result.success();
    }

    @GetMapping("/category/list")
    public Result<PageResult<Category>> categoryList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        checkAdmin();
        return Result.success(adminService.categoryList(page, size));
    }

    @PostMapping("/category")
    @OperLog(module = "分类管理", action = "创建")
    public Result<Category> createCategory(@RequestBody Category category) {
        checkAdmin();
        return Result.success(adminService.createCategory(category));
    }

    @PutMapping("/category/{id}")
    @OperLog(module = "分类管理", action = "更新")
    public Result<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        checkAdmin();
        return Result.success(adminService.updateCategory(id, category));
    }

    @DeleteMapping("/category/{id}")
    @OperLog(module = "分类管理", action = "删除")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        checkAdmin();
        adminService.deleteCategory(id);
        return Result.success();
    }

    @GetMapping("/log/list")
    public Result<PageResult<OperationLog>> logList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size) {
        checkAdmin();
        return Result.success(adminService.logList(page, size));
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        checkAdmin();
        return Result.success(adminService.getStats());
    }

    @GetMapping("/comment/list")
    public Result<PageResult<Comment>> commentList(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String keyword) {
        checkAdmin();
        return Result.success(adminService.commentList(page, size, keyword));
    }

    @DeleteMapping("/comment/{id}")
    @OperLog(module = "评论管理", action = "删除评论")
    public Result<Void> deleteComment(@PathVariable Long id) {
        checkAdmin();
        adminService.deleteComment(id);
        return Result.success();
    }
}
