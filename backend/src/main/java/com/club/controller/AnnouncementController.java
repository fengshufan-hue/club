package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.Announcement;
import com.club.service.AnnouncementService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Resource
    private AnnouncementService announcementService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody Announcement announcement, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        Result<Void> perm = PermissionUtil.requireRole(identity, "clubAdmin", "admin");
        if (perm != null) return perm;
        String author = PermissionUtil.getCurrentUserId(request);
        announcement.setAuthor(author);
        announcement.setReleaseTime(LocalDateTime.now());
        return announcementService.save(announcement) ? Result.success() : Result.fail("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody Announcement announcement, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        Result<Void> perm = PermissionUtil.requireRole(identity, "clubAdmin", "admin");
        if (perm != null) return perm;
        return announcementService.updateById(announcement) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Integer id, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        Result<Void> perm = PermissionUtil.requireRole(identity, "clubAdmin", "admin");
        if (perm != null) return perm;
        return announcementService.removeById(id) ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/list")
    public Result<PageResult<Announcement>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<Announcement> page = announcementService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<Announcement> getById(@PathVariable Integer id) {
        return Result.success(announcementService.getById(id));
    }
}
