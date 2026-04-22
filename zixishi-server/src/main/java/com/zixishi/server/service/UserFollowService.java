package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.UserFollow;
import java.util.List;
import java.util.Map;

public interface UserFollowService extends IService<UserFollow> {
    
    boolean follow(Long followerId, Long followingId);
    
    boolean unfollow(Long followerId, Long followingId);
    
    List<Map<String, Object>> getFollowingList(Long studentId, Integer page, Integer size);
    
    List<Map<String, Object>> getFollowersList(Long studentId, Integer page, Integer size);
    
    Map<String, Object> getFollowStatistics(Long studentId);
    
    boolean isFollowing(Long followerId, Long followingId);
    
    List<Long> getFollowingIds(Long studentId);
}
