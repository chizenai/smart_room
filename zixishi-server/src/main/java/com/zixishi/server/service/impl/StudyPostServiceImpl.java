package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.StudyPost;
import com.zixishi.server.entity.StudyPostComment;
import com.zixishi.server.entity.StudyPostLike;
import com.zixishi.server.entity.StudyPostShare;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.StudyPostCommentMapper;
import com.zixishi.server.mapper.StudyPostLikeMapper;
import com.zixishi.server.mapper.StudyPostMapper;
import com.zixishi.server.mapper.StudyPostShareMapper;
import com.zixishi.server.service.StudyPostService;
import com.zixishi.server.service.UserFollowService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudyPostServiceImpl extends ServiceImpl<StudyPostMapper, StudyPost> implements StudyPostService {

    private final StudyPostMapper studyPostMapper;
    private final StudyPostLikeMapper studyPostLikeMapper;
    private final StudyPostCommentMapper studyPostCommentMapper;
    private final StudyPostShareMapper studyPostShareMapper;
    private final UserFollowService userFollowService;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyPost createPost(StudyPost post, Long studentId) {
        post.setStudentId(studentId);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setShareCount(0);
        post.setIsVisible(1);
        if (post.getIsTop() == null) {
            post.setIsTop(0);
        }
        if (post.getVisibility() == null) {
            post.setVisibility("PUBLIC");
        }
        if (post.getContentType() == null) {
            post.setContentType("TEXT");
        }
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        
        studyPostMapper.insert(post);
        
        log.info("发布学习动态：学生ID={}, 动态ID={}", studentId, post.getId());
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public StudyPost createCheckinPost(Long studentId, Integer studyMinutes, String studyContent, Long seatId, Long roomId) {
        StudyPost post = new StudyPost();
        post.setStudentId(studentId);
        post.setContentType("CHECKIN");
        post.setContent("打卡学习");
        post.setStudyMinutes(studyMinutes);
        post.setStudyContent(studyContent);
        post.setSeatId(seatId);
        post.setRoomId(roomId);
        return createPost(post, studentId);
    }

    @Override
    public List<StudyPost> getFollowingPosts(Long studentId, Integer page, Integer size) {
        List<Long> followingIds = userFollowService.getFollowingIds(studentId);
        if (followingIds.isEmpty()) {
            return List.of();
        }
        
        Page<StudyPost> pageParam = new Page<>(page, size);
        return studyPostMapper.selectPage(pageParam,
            new LambdaQueryWrapper<StudyPost>()
                .in(StudyPost::getStudentId, followingIds)
                .eq(StudyPost::getIsVisible, 1)
                .in(StudyPost::getVisibility, "PUBLIC", "FOLLOWERS")
                .orderByDesc(StudyPost::getCreateTime)
        ).getRecords();
    }

    @Override
    public List<StudyPost> getPublicPosts(Integer page, Integer size) {
        Page<StudyPost> pageParam = new Page<>(page, size);
        return studyPostMapper.selectPage(pageParam,
            new LambdaQueryWrapper<StudyPost>()
                .eq(StudyPost::getIsVisible, 1)
                .eq(StudyPost::getVisibility, "PUBLIC")
                .orderByDesc(StudyPost::getCreateTime)
        ).getRecords();
    }

    @Override
    public List<StudyPost> getMyPosts(Long studentId, Integer page, Integer size) {
        Page<StudyPost> pageParam = new Page<>(page, size);
        return studyPostMapper.selectPage(pageParam,
            new LambdaQueryWrapper<StudyPost>()
                .eq(StudyPost::getStudentId, studentId)
                .eq(StudyPost::getIsVisible, 1)
                .orderByDesc(StudyPost::getCreateTime)
        ).getRecords();
    }

    @Override
    public List<StudyPost> getUserPosts(Long userId, Long viewerId, Integer page, Integer size) {
        LambdaQueryWrapper<StudyPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPost::getStudentId, userId)
               .eq(StudyPost::getIsVisible, 1);
        
        if (userId.equals(viewerId)) {
        } else if (userFollowService.isFollowing(viewerId, userId)) {
            wrapper.in(StudyPost::getVisibility, "PUBLIC", "FOLLOWERS");
        } else {
            wrapper.eq(StudyPost::getVisibility, "PUBLIC");
        }
        
        wrapper.orderByDesc(StudyPost::getCreateTime);
        
        Page<StudyPost> pageParam = new Page<>(page, size);
        return studyPostMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    public StudyPost getPostDetail(Long postId, Long viewerId) {
        StudyPost post = studyPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!canViewPost(post, viewerId)) {
            throw new BusinessException("NO_PERMISSION", "无权限查看该动态");
        }
        
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePost(Long postId, StudyPost post, Long operatorId) {
        StudyPost existingPost = studyPostMapper.selectById(postId);
        if (existingPost == null || existingPost.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!existingPost.getStudentId().equals(operatorId)) {
            throw new BusinessException("NO_PERMISSION", "无权限修改该动态");
        }
        
        if (post.getContent() != null) {
            existingPost.setContent(post.getContent());
        }
        if (post.getImages() != null) {
            existingPost.setImages(post.getImages());
        }
        if (post.getVisibility() != null) {
            existingPost.setVisibility(post.getVisibility());
        }
        existingPost.setUpdateTime(LocalDateTime.now());
        
        log.info("更新学习动态：动态ID={}, 操作人ID={}", postId, operatorId);
        return studyPostMapper.updateById(existingPost) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePost(Long postId, Long operatorId) {
        StudyPost post = studyPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!post.getStudentId().equals(operatorId)) {
            throw new BusinessException("NO_PERMISSION", "无权限删除该动态");
        }
        
        post.setIsVisible(0);
        post.setUpdateTime(LocalDateTime.now());
        
        log.info("删除学习动态：动态ID={}, 操作人ID={}", postId, operatorId);
        return studyPostMapper.updateById(post) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleLike(Long postId, Long studentId) {
        StudyPost post = studyPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        StudyPostLike existingLike = studyPostLikeMapper.selectOne(
            new LambdaQueryWrapper<StudyPostLike>()
                .eq(StudyPostLike::getPostId, postId)
                .eq(StudyPostLike::getStudentId, studentId)
        );
        
        if (existingLike != null) {
            studyPostLikeMapper.deleteById(existingLike.getId());
            
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            post.setUpdateTime(LocalDateTime.now());
            studyPostMapper.updateById(post);
            
            return false;
        } else {
            StudyPostLike like = new StudyPostLike();
            like.setPostId(postId);
            like.setStudentId(studentId);
            like.setCreateTime(LocalDateTime.now());
            studyPostLikeMapper.insert(like);
            
            post.setLikeCount(post.getLikeCount() + 1);
            post.setUpdateTime(LocalDateTime.now());
            studyPostMapper.updateById(post);
            
            return true;
        }
    }

    @Override
    public Map<String, Object> getPostWithComments(Long postId, Long viewerId, Integer commentPage, Integer commentSize) {
        StudyPost post = getPostDetail(postId, viewerId);
        
        Page<StudyPostComment> pageParam = new Page<>(commentPage, commentSize);
        List<StudyPostComment> comments = studyPostCommentMapper.selectPage(pageParam,
            new LambdaQueryWrapper<StudyPostComment>()
                .eq(StudyPostComment::getPostId, postId)
                .eq(StudyPostComment::getIsVisible, 1)
                .orderByAsc(StudyPostComment::getCreateTime)
        ).getRecords();
        
        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        result.put("comments", comments);
        result.put("totalComments", pageParam.getTotal());
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean sharePost(Long originalPostId, Long sharerId, String shareContent) {
        StudyPost originalPost = studyPostMapper.selectById(originalPostId);
        if (originalPost == null || originalPost.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        StudyPost newPost = new StudyPost();
        newPost.setStudentId(sharerId);
        newPost.setContent(shareContent);
        newPost.setContentType("SHARE");
        newPost.setLikeCount(0);
        newPost.setCommentCount(0);
        newPost.setShareCount(0);
        newPost.setIsVisible(1);
        newPost.setIsTop(0);
        newPost.setVisibility("PUBLIC");
        newPost.setCreateTime(LocalDateTime.now());
        newPost.setUpdateTime(LocalDateTime.now());
        
        studyPostMapper.insert(newPost);
        
        StudyPostShare share = new StudyPostShare();
        share.setOriginalPostId(originalPostId);
        share.setSharerId(sharerId);
        share.setShareContent(shareContent);
        share.setCreateTime(LocalDateTime.now());
        studyPostShareMapper.insert(share);
        
        originalPost.setShareCount(originalPost.getShareCount() + 1);
        originalPost.setUpdateTime(LocalDateTime.now());
        studyPostMapper.updateById(originalPost);
        
        log.info("分享动态：原动态ID={}, 分享人ID={}", originalPostId, sharerId);
        return true;
    }

    @Override
    public Map<String, Object> getPostStatistics(Long studentId) {
        Long postCount = studyPostMapper.selectCount(
            new LambdaQueryWrapper<StudyPost>()
                .eq(StudyPost::getStudentId, studentId)
                .eq(StudyPost::getIsVisible, 1)
        );
        
        List<StudyPost> posts = studyPostMapper.selectList(
            new LambdaQueryWrapper<StudyPost>()
                .eq(StudyPost::getStudentId, studentId)
                .eq(StudyPost::getIsVisible, 1)
        );
        
        int totalLikes = 0;
        int totalComments = 0;
        int totalShares = 0;
        
        for (StudyPost post : posts) {
            if (post.getLikeCount() != null) {
                totalLikes += post.getLikeCount();
            }
            if (post.getCommentCount() != null) {
                totalComments += post.getCommentCount();
            }
            if (post.getShareCount() != null) {
                totalShares += post.getShareCount();
            }
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("postCount", postCount);
        stats.put("totalLikes", totalLikes);
        stats.put("totalComments", totalComments);
        stats.put("totalShares", totalShares);
        
        return stats;
    }

    private boolean canViewPost(StudyPost post, Long viewerId) {
        if (post.getStudentId().equals(viewerId)) {
            return true;
        }
        
        String visibility = post.getVisibility();
        if ("PUBLIC".equals(visibility)) {
            return true;
        } else if ("FOLLOWERS".equals(visibility)) {
            return userFollowService.isFollowing(viewerId, post.getStudentId());
        }
        
        return false;
    }
}
