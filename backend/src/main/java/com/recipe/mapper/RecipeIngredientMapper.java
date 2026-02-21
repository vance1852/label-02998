package com.recipe.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.recipe.entity.RecipeIngredient;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface RecipeIngredientMapper extends BaseMapper<RecipeIngredient> {
}
