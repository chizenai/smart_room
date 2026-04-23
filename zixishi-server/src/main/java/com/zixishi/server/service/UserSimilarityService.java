package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.UserSimilarity;

import java.util.List;

public interface UserSimilarityService extends IService<UserSimilarity> {

    /**
     * 计算两个用户之间的相似度
     * @param userId1 用户1ID
     * @param userId2 用户2ID
     * @return 相似度（0-1）
     */
    double calculateSimilarity(Long userId1, Long userId2);

    /**
     * 获取相似用户列表
     * @param userId 用户ID
     * @param threshold 相似度阈值
     * @param limit 返回数量限制
     * @return 相似用户列表
     */
    List<UserSimilarity> getSimilarUsers(Long userId, double threshold, int limit);

    /**
     * 计算并保存用户相似度矩阵（批量）
     * @param userId 用户ID
     */
    void calculateAndSaveSimilarities(Long userId);

    /**
     * 基于协同过滤获取推荐座位ID
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的座位ID列表
     */
    List<Long> getCollaborativeRecommendSeats(Long userId, int limit);
}
