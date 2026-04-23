package com.zixishi.server.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.zixishi.server.entity.RecommendationConfig;
import com.zixishi.server.mapper.RecommendationConfigMapper;
import com.zixishi.server.service.RecommendationConfigService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendationConfigServiceImpl extends ServiceImpl<RecommendationConfigMapper, RecommendationConfig> implements RecommendationConfigService {

    private final RecommendationConfigMapper recommendationConfigMapper;

    // 默认配置值
    private static final Map<String, String> DEFAULT_CONFIGS = new HashMap<>();
    
    static {
        DEFAULT_CONFIGS.put("collaborative.weight", "0.4");
        DEFAULT_CONFIGS.put("content.weight", "0.3");
        DEFAULT_CONFIGS.put("rule.weight", "0.3");
        DEFAULT_CONFIGS.put("similarity.threshold", "0.5");
        DEFAULT_CONFIGS.put("recommend.count", "5");
        DEFAULT_CONFIGS.put("time_preference.weight", "0.2");
        DEFAULT_CONFIGS.put("review.weight", "0.15");
        DEFAULT_CONFIGS.put("companion.weight", "0.1");
        DEFAULT_CONFIGS.put("feature.socket.weight", "0.15");
        DEFAULT_CONFIGS.put("feature.window.weight", "0.15");
        DEFAULT_CONFIGS.put("feature.area.weight", "0.1");
    }

    @Override
    public String getConfigValue(String key) {
        RecommendationConfig config = recommendationConfigMapper.findByKey(key);
        if (config != null && config.getConfigValue() != null) {
            return config.getConfigValue();
        }
        return DEFAULT_CONFIGS.get(key);
    }

    @Override
    public double getDoubleConfig(String key, double defaultValue) {
        String value = getConfigValue(key);
        if (value != null) {
            try {
                return Double.parseDouble(value);
            } catch (NumberFormatException e) {
                log.warn("配置值转换失败: key={}, value={}", key, value);
            }
        }
        return defaultValue;
    }

    @Override
    public int getIntConfig(String key, int defaultValue) {
        String value = getConfigValue(key);
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                log.warn("配置值转换失败: key={}, value={}", key, value);
            }
        }
        return defaultValue;
    }

    @Override
    public List<RecommendationConfig> getAllActiveConfigs() {
        return recommendationConfigMapper.findActiveConfigs();
    }

    @Override
    public Map<String, Double> getAlgorithmWeights() {
        Map<String, Double> weights = new HashMap<>();
        
        // 协同过滤权重
        weights.put("collaborative", getDoubleConfig("collaborative.weight", 0.4));
        
        // 内容推荐权重
        weights.put("content", getDoubleConfig("content.weight", 0.3));
        
        // 规则推荐权重
        weights.put("rule", getDoubleConfig("rule.weight", 0.3));
        
        // 归一化（确保总和为1）
        double total = weights.values().stream().mapToDouble(Double::doubleValue).sum();
        if (total > 0 && total != 1.0) {
            for (Map.Entry<String, Double> entry : weights.entrySet()) {
                entry.setValue(entry.getValue() / total);
            }
        }
        
        return weights;
    }

    @Override
    public Map<String, Double> getFeatureWeights() {
        Map<String, Double> weights = new HashMap<>();
        
        // 插座特征权重
        weights.put("socket", getDoubleConfig("feature.socket.weight", 0.15));
        
        // 靠窗特征权重
        weights.put("window", getDoubleConfig("feature.window.weight", 0.15));
        
        // 区域特征权重
        weights.put("area", getDoubleConfig("feature.area.weight", 0.1));
        
        // 时间偏好权重
        weights.put("timePreference", getDoubleConfig("time_preference.weight", 0.2));
        
        // 历史评价权重
        weights.put("review", getDoubleConfig("review.weight", 0.15));
        
        // 同行人员权重
        weights.put("companion", getDoubleConfig("companion.weight", 0.1));
        
        return weights;
    }

    @Override
    public boolean updateConfigValue(String key, String value) {
        RecommendationConfig existing = recommendationConfigMapper.findByKey(key);
        
        if (existing != null) {
            existing.setConfigValue(value);
            return this.updateById(existing);
        } else {
            // 创建新配置
            RecommendationConfig newConfig = new RecommendationConfig();
            newConfig.setConfigKey(key);
            newConfig.setConfigValue(value);
            newConfig.setConfigName(key);
            newConfig.setConfigType("PARAMETER");
            newConfig.setIsActive(1);
            return this.save(newConfig);
        }
    }
}
