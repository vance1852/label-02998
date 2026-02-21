package com.recipe.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;
import java.util.List;

@Data
public class RecipeDTO {
    private Long id;

    @NotBlank(message = "菜谱标题不能为空")
    @Size(max = 50, message = "标题最多50个字符")
    private String title;

    @NotNull(message = "请选择分类")
    private Long categoryId;

    private String coverImage;

    @Size(max = 500, message = "简介最多500个字符")
    private String description;

    private String difficulty;
    private Integer cookTime;

    @NotEmpty(message = "请至少添加一个步骤")
    @Valid
    private List<StepDTO> steps;

    @NotEmpty(message = "请至少添加一个食材")
    @Valid
    private List<IngredientDTO> ingredients;

    @Data
    public static class StepDTO {
        private Integer stepNumber;

        @NotBlank(message = "步骤描述不能为空")
        @Size(max = 500, message = "步骤描述最多500个字符")
        private String description;

        private String image;
    }

    @Data
    public static class IngredientDTO {
        @NotBlank(message = "食材名称不能为空")
        @Size(max = 30, message = "食材名称最多30个字符")
        private String name;

        @Size(max = 30, message = "用量最多30个字符")
        private String amount;
    }
}
