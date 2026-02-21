package com.recipe.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.util.List;

@Data
public class RecipeDTO {
    private Long id;
    
    @NotBlank(message = "菜谱标题不能为空")
    private String title;
    
    @NotNull(message = "请选择分类")
    private Long categoryId;
    
    private String coverImage;
    private String description;
    private String difficulty;
    private Integer cookTime;
    
    private List<StepDTO> steps;
    private List<IngredientDTO> ingredients;
    
    @Data
    public static class StepDTO {
        private Integer stepNumber;
        private String description;
        private String image;
    }
    
    @Data
    public static class IngredientDTO {
        private String name;
        private String amount;
    }
}
