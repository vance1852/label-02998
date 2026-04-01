package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.entity.*;
import com.recipe.mapper.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserMapper userMapper;
    private final RecipeMapper recipeMapper;
    private final CategoryMapper categoryMapper;
    private final OperationLogMapper logMapper;
    private final CommentMapper commentMapper;

    public PageResult<User> userList(int page, int size, String keyword) {
        Page<User> pageResult = userMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<User>()
                .like(StringUtils.hasText(keyword), User::getUsername, keyword)
                .or()
                .like(StringUtils.hasText(keyword), User::getNickname, keyword)
                .orderByDesc(User::getCreatedAt)
        );
        return PageResult.of(pageResult);
    }

    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getRole() == 1) {
            throw new BusinessException("管理员账号不能被禁用");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        log.info("更新用户状态: userId={}, status={}", id, status);
    }

    public PageResult<Recipe> recipeList(int page, int size, String keyword, Integer status, String sortBy, String sortOrder) {
        LambdaQueryWrapper<Recipe> wrapper = new LambdaQueryWrapper<Recipe>()
            .like(StringUtils.hasText(keyword), Recipe::getTitle, keyword)
            .eq(status != null, Recipe::getStatus, status);
        
        if ("rating".equals(sortBy)) {
            if ("asc".equals(sortOrder)) {
                wrapper.orderByAsc(Recipe::getRatingAvg);
            } else {
                wrapper.orderByDesc(Recipe::getRatingAvg);
            }
        } else {
            wrapper.orderByDesc(Recipe::getCreatedAt);
        }
        
        Page<Recipe> pageResult = recipeMapper.selectPage(new Page<>(page, size), wrapper);
        
        pageResult.getRecords().forEach(r -> {
            r.setAuthor(userMapper.selectById(r.getUserId()));
            r.setCategory(categoryMapper.selectById(r.getCategoryId()));
        });
        
        return PageResult.of(pageResult);
    }

    public void updateRecipeStatus(Long id, Integer status) {
        Recipe recipe = recipeMapper.selectById(id);
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        recipe.setStatus(status);
        recipeMapper.updateById(recipe);
        log.info("更新菜谱状态: recipeId={}, status={}", id, status);
    }

    public PageResult<Category> categoryList(int page, int size) {
        Page<Category> pageResult = categoryMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Category>().orderByAsc(Category::getSortOrder)
        );
        
        pageResult.getRecords().forEach(c -> {
            Long count = recipeMapper.selectCount(
                new LambdaQueryWrapper<Recipe>().eq(Recipe::getCategoryId, c.getId())
            );
            c.setRecipeCount(count != null ? count.intValue() : 0);
        });
        
        return PageResult.of(pageResult);
    }

    public Category createCategory(Category category) {
        categoryMapper.insert(category);
        log.info("创建分类: {}", category.getName());
        return category;
    }

    public Category updateCategory(Long id, Category category) {
        Category exist = categoryMapper.selectById(id);
        if (exist == null) {
            throw new BusinessException("分类不存在");
        }
        exist.setName(category.getName());
        exist.setIcon(category.getIcon());
        exist.setSortOrder(category.getSortOrder());
        exist.setStatus(category.getStatus());
        categoryMapper.updateById(exist);
        log.info("更新分类: id={}, name={}", id, category.getName());
        return exist;
    }

    public void deleteCategory(Long id) {
        long count = recipeMapper.selectCount(
            new LambdaQueryWrapper<Recipe>().eq(Recipe::getCategoryId, id)
        );
        if (count > 0) {
            throw new BusinessException("该分类下有菜谱，无法删除");
        }
        categoryMapper.deleteById(id);
        log.info("删除分类: id={}", id);
    }

    public PageResult<OperationLog> logList(int page, int size) {
        Page<OperationLog> pageResult = logMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<OperationLog>().orderByDesc(OperationLog::getCreatedAt)
        );
        return PageResult.of(pageResult);
    }

    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("userCount", userMapper.selectCount(null));
        stats.put("recipeCount", recipeMapper.selectCount(
            new LambdaQueryWrapper<Recipe>().eq(Recipe::getStatus, 1)
        ));
        stats.put("categoryCount", categoryMapper.selectCount(
            new LambdaQueryWrapper<Category>().eq(Category::getStatus, 1)
        ));
        stats.put("commentCount", commentMapper.selectCount(null));
        return stats;
    }

    public PageResult<Comment> commentList(int page, int size, String keyword) {
        Page<Comment> pageResult = commentMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Comment>()
                .like(StringUtils.hasText(keyword), Comment::getContent, keyword)
                .orderByDesc(Comment::getCreatedAt)
        );
        pageResult.getRecords().forEach(c -> {
            c.setUser(userMapper.selectById(c.getUserId()));
            Recipe r = recipeMapper.selectById(c.getRecipeId());
            if (r != null) {
                c.setRecipeTitle(r.getTitle());
            }
        });
        return PageResult.of(pageResult);
    }

    public void deleteComment(Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        commentMapper.deleteById(id);
        log.info("管理员删除评论: commentId={}", id);
    }
}
