package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.SeatFavorite;
import com.zixishi.server.entity.Seat;
import com.zixishi.server.entity.Room;
import com.zixishi.server.service.SeatFavoriteService;
import com.zixishi.server.service.SeatService;
import com.zixishi.server.service.RoomService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;

@RestController
@RequestMapping("/api/favorite")
public class SeatFavoriteController {

    @Resource
    private SeatFavoriteService seatFavoriteService;
    
    @Resource
    private SeatService seatService;
    
    @Resource
    private RoomService roomService;

    // 收藏座位
    @PostMapping
    public R<Boolean> addFavorite(@RequestBody SeatFavorite favorite) {
        // 检查是否已收藏
        SeatFavorite existing = seatFavoriteService.lambdaQuery()
                .eq(SeatFavorite::getStudentId, favorite.getStudentId())
                .eq(SeatFavorite::getSeatId, favorite.getSeatId())
                .one();
        if (existing != null) {
            return R.error("该座位已收藏");
        }
        favorite.setCreateTime(LocalDateTime.now());
        boolean success = seatFavoriteService.save(favorite);
        return R.ok(success);
    }

    // 取消收藏
    @DeleteMapping("/{studentId}/{seatId}")
    public R<Boolean> removeFavorite(@PathVariable Long studentId, @PathVariable Long seatId) {
        boolean success = seatFavoriteService.lambdaUpdate()
                .eq(SeatFavorite::getStudentId, studentId)
                .eq(SeatFavorite::getSeatId, seatId)
                .remove();
        return R.ok(success);
    }

    // 获取学生的收藏列表（包含座位和自习室详情）
    @GetMapping("/student/{studentId}")
    public R<List<Map<String, Object>>> getFavoritesByStudentId(@PathVariable Long studentId) {
        List<SeatFavorite> favorites = seatFavoriteService.lambdaQuery()
                .eq(SeatFavorite::getStudentId, studentId)
                .orderByDesc(SeatFavorite::getCreateTime)
                .list();
        
        List<Map<String, Object>> result = new ArrayList<>();
        for (SeatFavorite fav : favorites) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", fav.getId());
            item.put("seatId", fav.getSeatId());
            item.put("roomId", fav.getRoomId());
            item.put("createTime", fav.getCreateTime());
            
            // 获取座位详情
            Seat seat = seatService.getById(fav.getSeatId());
            if (seat != null) {
                item.put("seatNo", seat.getSeatNo());
                item.put("rowNo", seat.getRowNo());
                item.put("colNo", seat.getColNo());
                item.put("hasSocket", seat.getHasSocket());
                item.put("isWindow", seat.getIsWindow());
            }
            
            // 获取自习室名称
            Room room = roomService.getById(fav.getRoomId());
            if (room != null) {
                item.put("roomName", room.getName());
            }
            
            result.add(item);
        }
        
        return R.ok(result);
    }

    // 检查是否已收藏
    @GetMapping("/check/{studentId}/{seatId}")
    public R<Boolean> checkFavorite(@PathVariable Long studentId, @PathVariable Long seatId) {
        long count = seatFavoriteService.lambdaQuery()
                .eq(SeatFavorite::getStudentId, studentId)
                .eq(SeatFavorite::getSeatId, seatId)
                .count();
        return R.ok(count > 0);
    }
}
