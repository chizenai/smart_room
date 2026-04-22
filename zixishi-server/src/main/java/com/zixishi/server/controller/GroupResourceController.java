package com.zixishi.server.controller;

import com.zixishi.server.common.R;
import com.zixishi.server.entity.GroupResource;
import com.zixishi.server.service.GroupResourceService;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/group-resource")
public class GroupResourceController {

    @Resource
    private GroupResourceService groupResourceService;

    @PostMapping
    public R<GroupResource> uploadResource(@RequestBody GroupResource resource, @RequestParam Long studentId) {
        GroupResource uploadedResource = groupResourceService.uploadResource(resource, studentId);
        return R.ok(uploadedResource);
    }

    @GetMapping("/list/{groupId}")
    public R<List<GroupResource>> getGroupResources(
            @PathVariable Long groupId,
            @RequestParam(required = false) String resourceType,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<GroupResource> resources = groupResourceService.getGroupResources(groupId, resourceType, page, size);
        return R.ok(resources);
    }

    @DeleteMapping("/{resourceId}")
    public R<Boolean> deleteResource(@PathVariable Long resourceId, @RequestParam Long operatorId) {
        boolean success = groupResourceService.deleteResource(resourceId, operatorId);
        return R.ok(success);
    }

    @PostMapping("/download/{resourceId}")
    public R<Boolean> downloadResource(@PathVariable Long resourceId) {
        boolean success = groupResourceService.downloadResource(resourceId);
        return R.ok(success);
    }
}
