package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ClubMember;
import com.club.entity.ClubAdmin;
import com.club.entity.Advisor;
import com.club.entity.Admin;
import com.club.service.ClubMemberService;
import com.club.service.ClubAdminService;
import com.club.service.AdvisorService;
import com.club.service.AdminService;
import com.club.util.PermissionUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/user")
public class UserController {

    @Resource
    private ClubMemberService clubMemberService;
    @Resource
    private ClubAdminService clubAdminService;
    @Resource
    private AdvisorService advisorService;
    @Resource
    private AdminService adminService;
    @Resource
    private PasswordEncoder passwordEncoder;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody ClubMember member, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        if (member.getClubId() == null || member.getClubId().isEmpty()) {
            return Result.fail("必须指定所属社团");
        }
        if (member.getPassword() != null) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        }
        return clubMemberService.save(member) ? Result.success() : Result.fail("添加失败");
    }

    @PostMapping("/addClubAdmin")
    public Result<Void> addClubAdmin(@RequestBody ClubAdmin clubAdmin, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        if (clubAdmin.getClubId() == null || clubAdmin.getClubId().isEmpty()) {
            return Result.fail("必须指定所属社团");
        }
        if (clubAdmin.getPassword() != null) {
            clubAdmin.setPassword(passwordEncoder.encode(clubAdmin.getPassword()));
        }
        return clubAdminService.save(clubAdmin) ? Result.success() : Result.fail("添加失败");
    }

    @PostMapping("/addAdvisor")
    public Result<Void> addAdvisor(@RequestBody Advisor advisor, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        if (advisor.getClubId() == null || advisor.getClubId().isEmpty()) {
            return Result.fail("必须指定所属社团");
        }
        if (advisor.getPassword() != null) {
            advisor.setPassword(passwordEncoder.encode(advisor.getPassword()));
        }
        return advisorService.save(advisor) ? Result.success() : Result.fail("添加失败");
    }

    @PostMapping("/addAdmin")
    public Result<Void> addAdmin(@RequestBody Admin admin, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        if (admin.getPassword() != null) {
            admin.setPassword(passwordEncoder.encode(admin.getPassword()));
        }
        return adminService.save(admin) ? Result.success() : Result.fail("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody ClubMember member, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        // If password is being updated, encode it (skip if already BCrypt-encoded, length > 50)
        if (member.getPassword() != null && member.getPassword().length() < 50) {
            member.setPassword(passwordEncoder.encode(member.getPassword()));
        }
        return clubMemberService.updateById(member) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/member/{id}")
    public Result<Void> deleteMember(@PathVariable String id, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        return clubMemberService.removeById(id) ? Result.success() : Result.fail("删除失败");
    }

    @DeleteMapping("/clubAdmin/{id}")
    public Result<Void> deleteClubAdmin(@PathVariable String id, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        return clubAdminService.removeById(id) ? Result.success() : Result.fail("删除失败");
    }

    @DeleteMapping("/advisor/{id}")
    public Result<Void> deleteAdvisor(@PathVariable String id, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (perm != null) return perm;
        return advisorService.removeById(id) ? Result.success() : Result.fail("删除失败");
    }

    @GetMapping("/members")
    public Result<PageResult<ClubMember>> listMembers(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        Page<ClubMember> page = clubMemberService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/clubAdmins")
    public Result<PageResult<ClubAdmin>> listClubAdmins(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        Page<ClubAdmin> page = clubAdminService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/advisors")
    public Result<PageResult<Advisor>> listAdvisors(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        Page<Advisor> page = advisorService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/admins")
    public Result<PageResult<Admin>> listAdmins(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "admin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        Page<Admin> page = adminService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }
}
