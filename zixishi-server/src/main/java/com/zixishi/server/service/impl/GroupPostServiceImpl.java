package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.GroupPost;
import com.zixishi.server.entity.GroupPostComment;
import com.zixishi.server.entity.GroupPostLike;
import com.zixishi.server.entity.StudyGroup;
import com.zixishi.server.entity.StudyGroupMember;
import com.zixishi.server.exception.BusinessException;
import com.zixishi.server.mapper.GroupPostCommentMapper;
import com.zixishi.server.mapper.GroupPostLikeMapper;
import com.zixishi.server.mapper.GroupPostMapper;
import com.zixishi.server.mapper.StudyGroupMapper;
import com.zixishi.server.mapper.StudyGroupMemberMapper;
import com.zixishi.server.service.GroupPostService;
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
public class GroupPostServiceImpl extends ServiceImpl<GroupPostMapper, GroupPost> implements GroupPostService {

    private final GroupPostMapper groupPostMapper;
    private final GroupPostLikeMapper groupPostLikeMapper;
    private final GroupPostCommentMapper groupPostCommentMapper;
    private final StudyGroupMapper studyGroupMapper;
    private final StudyGroupMemberMapper studyGroupMemberMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupPost createPost(GroupPost post, Long studentId) {
        if (!isGroupMember(post.getGroupId(), studentId)) {
            throw new BusinessException("NOT_MEMBER", "只有小组成员才能发布动态");
        }
        
        post.setStudentId(studentId);
        post.setLikeCount(0);
        post.setCommentCount(0);
        post.setIsVisible(1);
        if (post.getIsTop() == null) {
            post.setIsTop(0);
        }
        post.setCreateTime(LocalDateTime.now());
        post.setUpdateTime(LocalDateTime.now());
        
        groupPostMapper.insert(post);
        
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, post.getGroupId())
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member != null) {
            member.setTotalPosts(member.getTotalPosts() + 1);
            member.setUpdateTime(LocalDateTime.now());
            studyGroupMemberMapper.updateById(member);
        }
        
        StudyGroup group = studyGroupMapper.selectById(post.getGroupId());
        if (group != null) {
            group.setTotalPosts(group.getTotalPosts() + 1);
            group.setUpdateTime(LocalDateTime.now());
            studyGroupMapper.updateById(group);
        }
        
        log.info("发布小组动态：小组ID={}, 学生ID={}", post.getGroupId(), studentId);
        return post;
    }

    @Override
    public List<GroupPost> getGroupPosts(Long groupId, Integer page, Integer size) {
        Page<GroupPost> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GroupPost> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GroupPost::getGroupId, groupId)
               .eq(GroupPost::getIsVisible, 1)
               .orderByDesc(GroupPost::getIsTop)
               .orderByDesc(GroupPost::getCreateTime);
        
        return groupPostMapper.selectPage(pageParam, wrapper).getRecords();
    }

    @Override
    public GroupPost getPostDetail(Long postId) {
        GroupPost post = groupPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        return post;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updatePost(Long postId, GroupPost post, Long operatorId) {
        GroupPost existingPost = groupPostMapper.selectById(postId);
        if (existingPost == null || existingPost.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!existingPost.getStudentId().equals(operatorId) && 
            !hasGroupPermission(existingPost.getGroupId(), operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限修改该动态");
        }
        
        if (post.getContent() != null) {
            existingPost.setContent(post.getContent());
        }
        if (post.getImages() != null) {
            existingPost.setImages(post.getImages());
        }
        if (post.getStudyMinutes() != null) {
            existingPost.setStudyMinutes(post.getStudyMinutes());
        }
        if (post.getStudyContent() != null) {
            existingPost.setStudyContent(post.getStudyContent());
        }
        existingPost.setUpdateTime(LocalDateTime.now());
        
        log.info("更新小组动态：动态ID={}, 操作人ID={}", postId, operatorId);
        return groupPostMapper.updateById(existingPost) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deletePost(Long postId, Long operatorId) {
        GroupPost post = groupPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!post.getStudentId().equals(operatorId) && 
            !hasGroupPermission(post.getGroupId(), operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限删除该动态");
        }
        
        post.setIsVisible(0);
        post.setUpdateTime(LocalDateTime.now());
        
        log.info("删除小组动态：动态ID={}, 操作人ID={}", postId, operatorId);
        return groupPostMapper.updateById(post) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean toggleLike(Long postId, Long studentId) {
        GroupPost post = groupPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        GroupPostLike existingLike = groupPostLikeMapper.selectOne(
            new LambdaQueryWrapper<GroupPostLike>()
                .eq(GroupPostLike::getPostId, postId)
                .eq(GroupPostLike::getStudentId, studentId)
        );
        
        if (existingLike != null) {
            groupPostLikeMapper.deleteById(existingLike.getId());
            
            post.setLikeCount(Math.max(0, post.getLikeCount() - 1));
            post.setUpdateTime(LocalDateTime.now());
            groupPostMapper.updateById(post);
            
            return false;
        } else {
            GroupPostLike like = new GroupPostLike();
            like.setPostId(postId);
            like.setStudentId(studentId);
            like.setCreateTime(LocalDateTime.now());
            groupPostLikeMapper.insert(like);
            
            post.setLikeCount(post.getLikeCount() + 1);
            post.setUpdateTime(LocalDateTime.now());
            groupPostMapper.updateById(post);
            
            return true;
        }
    }

    @Override
    public Map<String, Object> getPostWithComments(Long postId, Integer commentPage, Integer commentSize) {
        GroupPost post = getPostDetail(postId);
        
        Page<GroupPostComment> pageParam = new Page<>(commentPage, commentSize);
        List<GroupPostComment> comments = groupPostCommentMapper.selectPage(pageParam,
            new LambdaQueryWrapper<GroupPostComment>()
                .eq(GroupPostComment::getPostId, postId)
                .eq(GroupPostComment::getIsVisible, 1)
                .orderByAsc(GroupPostComment::getCreateTime)
        ).getRecords();
        
        Map<String, Object> result = new HashMap<>();
        result.put("post", post);
        result.put("comments", comments);
        result.put("totalComments", pageParam.getTotal());
        
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setTopPost(Long postId, Long operatorId, boolean isTop) {
        GroupPost post = groupPostMapper.selectById(postId);
        if (post == null || post.getIsVisible() == 0) {
            throw new BusinessException("POST_NOT_FOUND", "动态不存在或已删除");
        }
        
        if (!hasGroupPermission(post.getGroupId(), operatorId, "CREATOR", "ADMIN")) {
            throw new BusinessException("NO_PERMISSION", "无权限置顶该动态");
        }
        
        post.setIsTop(isTop ? 1 : 0);
        post.setUpdateTime(LocalDateTime.now());
        
        log.info("{}小组动态：动态ID={}, 操作人ID={}", isTop ? "置顶" : "取消置顶", postId, operatorId);
        return groupPostMapper.updateById(post) > 0;
    }

    private boolean isGroupMember(Long groupId, Long studentId) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        return member != null;
    }

    private boolean hasGroupPermission(Long groupId, Long studentId, String... allowedRoles) {
        StudyGroupMember member = studyGroupMemberMapper.selectOne(
            new LambdaQueryWrapper<StudyGroupMember>()
                .eq(StudyGroupMember::getGroupId, groupId)
                .eq(StudyGroupMember::getStudentId, studentId)
                .eq(StudyGroupMember::getIsActive, 1)
        );
        
        if (member == null) {
            return false;
        }
        
        for (String role : allowedRoles) {
            if (role.equals(member.getRole())) {
                return true;
            }
        }
        return false;
    }
}
