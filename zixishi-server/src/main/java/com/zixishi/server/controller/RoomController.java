package com.zixishi.server.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.zixishi.server.annotation.RequiresPermission;
import com.zixishi.server.common.R;
import com.zixishi.server.entity.Room;
import com.zixishi.server.service.RoomService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room")
public class RoomController {

    @Resource
    private RoomService roomService;

    @GetMapping("/list")
    public R<List<Room>> getRoomList() {
        List<Room> roomList = roomService.list();
        return R.ok(roomList);
    }

    @GetMapping("/page")
    @RequiresPermission("room:view")
    public R<Page<Room>> getRoomPage(@RequestParam Integer pageNum, @RequestParam Integer pageSize) {
        Page<Room> page = new Page<>(pageNum, pageSize);
        roomService.page(page);
        return R.ok(page);
    }

    @GetMapping("/{id}")
    public R<Room> getRoomById(@PathVariable Long id) {
        Room room = roomService.getById(id);
        return R.ok(room);
    }

    @PostMapping
    @RequiresPermission("room:add")
    public R<Boolean> addRoom(@RequestBody Room room) {
        boolean success = roomService.save(room);
        return R.ok(success);
    }

    @PutMapping
    @RequiresPermission("room:edit")
    public R<Boolean> updateRoom(@RequestBody Room room) {
        boolean success = roomService.updateById(room);
        return R.ok(success);
    }

    @DeleteMapping("/{id}")
    @RequiresPermission("room:delete")
    public R<Boolean> deleteRoom(@PathVariable Long id) {
        boolean success = roomService.removeById(id);
        return R.ok(success);
    }

    @GetMapping("/search")
    public R<List<Room>> searchRoom(@RequestParam(required = false) String building, @RequestParam(required = false) Integer floor) {
        LambdaQueryWrapper<Room> queryWrapper = new LambdaQueryWrapper<>();
        if (building != null) {
            queryWrapper.eq(Room::getBuilding, building);
        }
        if (floor != null) {
            queryWrapper.eq(Room::getFloor, floor);
        }
        List<Room> roomList = roomService.list(queryWrapper);
        return R.ok(roomList);
    }
}