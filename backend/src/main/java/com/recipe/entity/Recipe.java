package com.recipe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("recipe")
public class Recipe {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long categoryId;
    private String title;
    private String coverImage;
    private String description;
    private String difficulty;
    private Integer cookTime;
    private Integer viewCount;
    private Integer favoriteCount;
    private java.math.BigDecimal avgRating;
    private Integer ratingCount;
    private Integer status; // 0下架 1正常 2待审核
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private User author;
    @TableField(exist = false)
    private Category category;
    @TableField(exist = false)
    private List<RecipeStep> steps;
    @TableField(exist = false)
    private List<RecipeIngredient> ingredients;
    @TableField(exist = false)
    private Boolean isFavorited;
    @TableField(exist = false)
    private Integer commentCount;
    @TableField(exist = false)
    private Integer userRating;
}
