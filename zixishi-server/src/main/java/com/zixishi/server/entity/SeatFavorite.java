package com.zixishi.server.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("seat_favorite")
public class SeatFavorite {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long seatId;
    private Long roomId;
    private LocalDateTime createTime;
}
