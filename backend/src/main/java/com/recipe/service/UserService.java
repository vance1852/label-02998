package com.recipe.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.recipe.common.BusinessException;
import com.recipe.common.PageResult;
import com.recipe.entity.Follow;
import com.recipe.entity.Recipe;
import com.recipe.entity.User;
import com.recipe.mapper.FollowMapper;
import com.recipe.mapper.RecipeMapper;
import com.recipe.mapper.UserMapper;
import com.recipe.util.UserContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserMapper userMapper;
    private final FollowMapper followMapper;
    private final RecipeMapper recipeMapper;

    public User getProfile(Long userId) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        
        // 统计菜谱数
        Long recipeCount = recipeMapper.selectCount(
            new LambdaQueryWrapper<Recipe>().eq(Recipe::getUserId, userId).eq(Recipe::getStatus, 1)
        );
        user.setRecipeCount(recipeCount != null ? recipeCount.intValue() : 0);
        
        // 统计粉丝数
        Long followerCount = followMapper.selectCount(
            new LambdaQueryWrapper<Follow>().eq(Follow::getFollowingId, userId)
        );
        user.setFollowerCount(followerCount != null ? followerCount.intValue() : 0);
        
        // 统计关注数
        Long followingCount = followMapper.selectCount(
            new LambdaQueryWrapper<Follow>().eq(Follow::getFollowerId, userId)
        );
        user.setFollowingCount(followingCount != null ? followingCount.intValue() : 0);
        
        // 是否已关注
        Long currentUserId = UserContext.getUserId();
        if (currentUserId != null && !currentUserId.equals(userId)) {
            user.setIsFollowed(followMapper.selectCount(
                new LambdaQueryWrapper<Follow>()
                    .eq(Follow::getFollowerId, currentUserId)
                    .eq(Follow::getFollowingId, userId)
            ) > 0);
        }
        
        return user;
    }

    public User updateProfile(User user) {
        Long userId = UserContext.getUserId();
        User existUser = userMapper.selectById(userId);
        if (existUser == null) {
            throw new BusinessException("用户不存在");
        }
        
        existUser.setNickname(user.getNickname());
        existUser.setAvatar(user.getAvatar());
        existUser.setBio(user.getBio());
        existUser.setEmail(user.getEmail());
        existUser.setPhone(user.getPhone());
        userMapper.updateById(existUser);
        
        log.info("用户更新资料: userId={}", userId);
        return existUser;
    }

    public void follow(Long followingId) {
        Long followerId = UserContext.getUserId();
        if (followerId.equals(followingId)) {
            throw new BusinessException("不能关注自己");
        }
        
        Follow exist = followMapper.selectOne(
            new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId)
        );
        if (exist != null) {
            throw new BusinessException("已关注该用户");
        }
        
        Follow follow = new Follow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        followMapper.insert(follow);
        
        log.info("用户关注: {} -> {}", followerId, followingId);
    }

    public void unfollow(Long followingId) {
        Long followerId = UserContext.getUserId();
        followMapper.delete(
            new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, followerId)
                .eq(Follow::getFollowingId, followingId)
        );
        log.info("用户取消关注: {} -> {}", followerId, followingId);
    }

    public PageResult<User> getFollowers(int page, int size) {
        Long userId = UserContext.getUserId();
        Page<Follow> followPage = followMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Follow>().eq(Follow::getFollowingId, userId)
        );
        
        Page<User> userPage = new Page<>(page, size);
        userPage.setTotal(followPage.getTotal());
        userPage.setRecords(followPage.getRecords().stream()
            .map(f -> userMapper.selectById(f.getFollowerId()))
            .toList());
        
        return PageResult.of(userPage);
    }

    public PageResult<User> getFollowing(int page, int size) {
        Long userId = UserContext.getUserId();
        Page<Follow> followPage = followMapper.selectPage(
            new Page<>(page, size),
            new LambdaQueryWrapper<Follow>().eq(Follow::getFollowerId, userId)
        );
        
        Page<User> userPage = new Page<>(page, size);
        userPage.setTotal(followPage.getTotal());
        userPage.setRecords(followPage.getRecords().stream()
            .map(f -> userMapper.selectById(f.getFollowingId()))
            .toList());
        
        return PageResult.of(userPage);
    }
}
