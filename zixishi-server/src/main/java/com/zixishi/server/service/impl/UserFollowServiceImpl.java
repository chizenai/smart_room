package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.UserFollow;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.UserFollowMapper;
import com.zixishi.server.service.UserFollowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserFollowServiceImpl extends ServiceImpl<UserFollowMapper, UserFollow> implements UserFollowService {

    private final UserFollowMapper userFollowMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean follow(Long followerId, Long followingId) {
        if (followerId.equals(followingId)) {
            throw new BusinessException("CANNOT_FOLLOW_SELF", "不能关注自己");
        }
        
        UserFollow existingFollow = userFollowMapper.selectOne(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId)
        );
        
        if (existingFollow != null) {
            throw new BusinessException("ALREADY_FOLLOWING", "已经关注该用户");
        }
        
        UserFollow follow = new UserFollow();
        follow.setFollowerId(followerId);
        follow.setFollowingId(followingId);
        follow.setIsMutual(0);
        follow.setCreateTime(LocalDateTime.now());
        
        userFollowMapper.insert(follow);
        
        UserFollow reverseFollow = userFollowMapper.selectOne(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followingId)
                .eq(UserFollow::getFollowingId, followerId)
        );
        
        if (reverseFollow != null) {
            follow.setIsMutual(1);
            reverseFollow.setIsMutual(1);
            userFollowMapper.updateById(follow);
            userFollowMapper.updateById(reverseFollow);
        }
        
        log.info("用户关注：关注者ID={}, 被关注者ID={}", followerId, followingId);
        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unfollow(Long followerId, Long followingId) {
        UserFollow follow = userFollowMapper.selectOne(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId)
        );
        
        if (follow == null) {
            throw new BusinessException("NOT_FOLLOWING", "未关注该用户");
        }
        
        userFollowMapper.deleteById(follow.getId());
        
        if (follow.getIsMutual() == 1) {
            UserFollow reverseFollow = userFollowMapper.selectOne(
                new LambdaQueryWrapper<UserFollow>()
                    .eq(UserFollow::getFollowerId, followingId)
                    .eq(UserFollow::getFollowingId, followerId)
            );
            if (reverseFollow != null) {
                reverseFollow.setIsMutual(0);
                userFollowMapper.updateById(reverseFollow);
            }
        }
        
        log.info("取消关注：关注者ID={}, 被关注者ID={}", followerId, followingId);
        return true;
    }

    @Override
    public List<Map<String, Object>> getFollowingList(Long studentId, Integer page, Integer size) {
        Page<UserFollow> pageParam = new Page<>(page, size);
        List<UserFollow> followings = userFollowMapper.selectPage(pageParam,
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, studentId)
                .orderByDesc(UserFollow::getCreateTime)
        ).getRecords();
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserFollow follow : followings) {
            Map<String, Object> item = new HashMap<>();
            item.put("followingId", follow.getFollowingId());
            item.put("isMutual", follow.getIsMutual());
            item.put("followTime", follow.getCreateTime());
            result.add(item);
        }
        
        return result;
    }

    @Override
    public List<Map<String, Object>> getFollowersList(Long studentId, Integer page, Integer size) {
        Page<UserFollow> pageParam = new Page<>(page, size);
        List<UserFollow> followers = userFollowMapper.selectPage(pageParam,
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowingId, studentId)
                .orderByDesc(UserFollow::getCreateTime)
        ).getRecords();
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (UserFollow follow : followers) {
            Map<String, Object> item = new HashMap<>();
            item.put("followerId", follow.getFollowerId());
            item.put("isMutual", follow.getIsMutual());
            item.put("followTime", follow.getCreateTime());
            result.add(item);
        }
        
        return result;
    }

    @Override
    public Map<String, Object> getFollowStatistics(Long studentId) {
        Long followingCount = userFollowMapper.selectCount(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, studentId)
        );
        
        Long followerCount = userFollowMapper.selectCount(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowingId, studentId)
        );
        
        Long mutualCount = userFollowMapper.selectCount(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, studentId)
                .eq(UserFollow::getIsMutual, 1)
        );
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("followingCount", followingCount);
        stats.put("followerCount", followerCount);
        stats.put("mutualCount", mutualCount);
        
        return stats;
    }

    @Override
    public boolean isFollowing(Long followerId, Long followingId) {
        UserFollow follow = userFollowMapper.selectOne(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, followerId)
                .eq(UserFollow::getFollowingId, followingId)
        );
        return follow != null;
    }

    @Override
    public List<Long> getFollowingIds(Long studentId) {
        List<UserFollow> followings = userFollowMapper.selectList(
            new LambdaQueryWrapper<UserFollow>()
                .eq(UserFollow::getFollowerId, studentId)
                .select(UserFollow::getFollowingId)
        );
        
        List<Long> ids = new ArrayList<>();
        for (UserFollow follow : followings) {
            ids.add(follow.getFollowingId());
        }
        return ids;
    }
}
