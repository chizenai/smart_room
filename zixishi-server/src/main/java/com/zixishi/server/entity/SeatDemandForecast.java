package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("seat_demand_forecast")
public class SeatDemandForecast {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String forecastType;

    private Long targetId;

    private LocalDate forecastDate;

    private Integer forecastHour;

    private Integer dayOfWeek;

    private Integer isWeekend;

    private Integer isHoliday;

    private Double predictedDemand;

    private Double predictedUsageRate;

    private Double confidenceScore;

    private String forecastModel;

    private Integer historicalDataPoints;

    private String trendDirection;

    private String seasonalPattern;

    private String externalFactors;

    private LocalDateTime generateTime;

    private Double actualDemand;

    private Double predictionError;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
