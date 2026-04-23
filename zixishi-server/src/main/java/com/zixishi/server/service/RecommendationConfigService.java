package com.zixishi.server.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.zixishi.server.entity.RecommendationConfig;

import java.util.List;
import java.util.Map;

public interface RecommendationConfigService extends IService<RecommendationConfig> {

    /**
     * 获取配置值
     * @param key 配置键
     * @return 配置值
     */
    String getConfigValue(String key);

    /**
     * 获取Double类型的配置值
     * @param key 配置键
     * @param defaultValue 默认值
     * @return Double值
     */
    double getDoubleConfig(String key, double defaultValue);

    /**
     * 获取Integer类型的配置值
     * @param key 配置键
     * @param defaultValue 默认值
     * @return Integer值
     */
    int getIntConfig(String key, int defaultValue);

    /**
     * 获取所有活跃的配置
     * @return 配置列表
     */
    List<RecommendationConfig> getAllActiveConfigs();

    /**
     * 获取推荐算法权重配置
     * @return 权重Map
     */
    Map<String, Double> getAlgorithmWeights();

    /**
     * 获取特征权重配置
     * @return 特征权重Map
     */
    Map<String, Double> getFeatureWeights();

    /**
     * 更新配置值
     * @param key 配置键
     * @param value 配置值
     * @return 是否成功
     */
    boolean updateConfigValue(String key, String value);
}
