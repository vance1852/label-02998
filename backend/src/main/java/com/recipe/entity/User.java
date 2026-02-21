package com.recipe.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user")
public class User {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String username;
    @JsonIgnore
    private String password;
    private String nickname;
    private String avatar;
    private String email;
    private String phone;
    private String bio;
    private Integer role; // 0普通用户 1管理员
    private Integer status; // 0禁用 1正常
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    @TableField(exist = false)
    private Integer recipeCount;
    @TableField(exist = false)
    private Integer followerCount;
    @TableField(exist = false)
    private Integer followingCount;
    @TableField(exist = false)
    private Boolean isFollowed;
}
