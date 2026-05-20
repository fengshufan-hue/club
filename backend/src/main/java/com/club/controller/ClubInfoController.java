package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ClubInfo;
import com.club.service.ClubInfoService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/clubInfo")
public class ClubInfoController {

    @Resource
    private ClubInfoService clubInfoService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody ClubInfo clubInfo, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        clubInfo.setCurrentCapacity(0);
        clubInfo.setEstablishDate(LocalDateTime.now());
        return clubInfoService.save(clubInfo) ? Result.success() : Result.fail("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody ClubInfo clubInfo, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        return clubInfoService.updateById(clubInfo) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable String id, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        return clubInfoService.removeById(id) ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/list")
    public Result<PageResult<ClubInfo>> list(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin", "advisor", "member", "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        Page<ClubInfo> page = clubInfoService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/{id}")
    public Result<ClubInfo> getById(@PathVariable String id, HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin", "advisor", "member", "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        return Result.success(clubInfoService.getById(id));
    }
}
