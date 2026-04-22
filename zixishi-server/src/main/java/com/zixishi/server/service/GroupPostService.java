package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.GroupPost;
import java.util.List;
import java.util.Map;

public interface GroupPostService extends IService<GroupPost> {
    
    GroupPost createPost(GroupPost post, Long studentId);
    
    List<GroupPost> getGroupPosts(Long groupId, Integer page, Integer size);
    
    GroupPost getPostDetail(Long postId);
    
    boolean updatePost(Long postId, GroupPost post, Long operatorId);
    
    boolean deletePost(Long postId, Long operatorId);
    
    boolean toggleLike(Long postId, Long studentId);
    
    Map<String, Object> getPostWithComments(Long postId, Integer commentPage, Integer commentSize);
    
    boolean setTopPost(Long postId, Long operatorId, boolean isTop);
}
