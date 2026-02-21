package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.dto.CommentDTO;
import com.recipe.entity.Comment;
import com.recipe.entity.Recipe;
import com.recipe.mapper.CommentMapper;
import com.recipe.mapper.RecipeMapper;
import com.recipe.mapper.UserMapper;
import com.recipe.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentMapper commentMapper;
    private final RecipeMapper recipeMapper;
    private final UserMapper userMapper;

    public PageResult<Comment> listByRecipe(Long recipeId, int page, int size) {
        Page<Comment> pageResult = commentMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Comment>()
                .eq(Comment::getRecipeId, recipeId)
                .orderByDesc(Comment::getCreatedAt)
        );
        
        pageResult.getRecords().forEach(c -> c.setUser(userMapper.selectById(c.getUserId())));
        return PageResult.of(pageResult);
    }

    public Comment create(CommentDTO dto) {
        Long userId = UserContext.getUserId();
        
        Recipe recipe = recipeMapper.selectById(dto.getRecipeId());
        if (recipe == null) {
            throw new BusinessException("菜谱不存在");
        }
        
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setRecipeId(dto.getRecipeId());
        comment.setContent(dto.getContent());
        comment.setImage(dto.getImage());
        commentMapper.insert(comment);
        
        comment.setUser(userMapper.selectById(userId));
        
        log.info("发表评论: userId={}, recipeId={}", userId, dto.getRecipeId());
        return comment;
    }

    public void delete(Long id) {
        Long userId = UserContext.getUserId();
        Comment comment = commentMapper.selectById(id);
        
        if (comment == null) {
            throw new BusinessException("评论不存在");
        }
        Integer role = UserContext.getRole();
        if (!comment.getUserId().equals(userId) && (role == null || role != 1)) {
            throw new BusinessException("无权删除此评论");
        }
        
        commentMapper.deleteById(id);
        log.info("删除评论: userId={}, commentId={}", userId, id);
    }
}
