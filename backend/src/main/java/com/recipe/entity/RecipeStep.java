package com.recipe.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("recipe_step")
public class RecipeStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long recipeId;
    private Integer stepNumber;
    private String description;
    private String image;
}
