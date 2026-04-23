package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.SeatFeature;

import java.util.List;
import java.util.Map;

public interface SeatFeatureService extends IService<SeatFeature> {

    /**
     * 获取座位的所有特征
     * @param seatId 座位ID
     * @return 特征列表
     */
    List<SeatFeature> getSeatFeatures(Long seatId);

    /**
     * 获取座位的特征向量（用于内容推荐）
     * @param seatId 座位ID
     * @return 特征向量Map
     */
    Map<String, Object> getSeatFeatureVector(Long seatId);

    /**
     * 计算两个座位之间的相似度（基于内容特征）
     * @param seatId1 座位1ID
     * @param seatId2 座位2ID
     * @return 相似度（0-1）
     */
    double calculateSeatSimilarity(Long seatId1, Long seatId2);

    /**
     * 基于内容推荐获取相似座位
     * @param seatId 参考座位ID
     * @param limit 推荐数量
     * @return 相似座位ID列表
     */
    List<Long> getSimilarSeats(Long seatId, int limit);

    /**
     * 基于用户偏好和座位特征获取推荐
     * @param userId 用户ID
     * @param limit 推荐数量
     * @return 推荐的座位ID列表
     */
    List<Long> getContentBasedRecommendSeats(Long userId, int limit);

    /**
     * 初始化所有座位的特征
     */
    void initializeAllSeatFeatures();
}
