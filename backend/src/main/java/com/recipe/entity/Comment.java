package com.recipe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long recipeId;
    private String content;
    private String image;
    private LocalDateTime createdAt;
    
    @TableField(exist = false)
    private User user;
    @TableField(exist = false)
    private String recipeTitle;
}
