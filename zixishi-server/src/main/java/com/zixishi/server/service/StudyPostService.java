package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.StudyPost;
import java.util.List;
import java.util.Map;

public interface StudyPostService extends IService<StudyPost> {
    
    StudyPost createPost(StudyPost post, Long studentId);
    
    StudyPost createCheckinPost(Long studentId, Integer studyMinutes, String studyContent, Long seatId, Long roomId);
    
    List<StudyPost> getFollowingPosts(Long studentId, Integer page, Integer size);
    
    List<StudyPost> getPublicPosts(Integer page, Integer size);
    
    List<StudyPost> getMyPosts(Long studentId, Integer page, Integer size);
    
    List<StudyPost> getUserPosts(Long userId, Long viewerId, Integer page, Integer size);
    
    StudyPost getPostDetail(Long postId, Long viewerId);
    
    boolean updatePost(Long postId, StudyPost post, Long operatorId);
    
    boolean deletePost(Long postId, Long operatorId);
    
    boolean toggleLike(Long postId, Long studentId);
    
    Map<String, Object> getPostWithComments(Long postId, Long viewerId, Integer commentPage, Integer commentSize);
    
    boolean sharePost(Long originalPostId, Long sharerId, String shareContent);
    
    Map<String, Object> getPostStatistics(Long studentId);
}
