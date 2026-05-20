package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ClubInfo;
import com.club.entity.MemberAssignment;
import com.club.service.ClubInfoService;
import com.club.service.MemberAssignmentService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/clubMgmt")
public class ClubMgmtController {

    @Resource
    private MemberAssignmentService memberAssignmentService;
    @Resource
    private ClubInfoService clubInfoService;

    @PostMapping("/assign")
    public Result<Void> receiveAssignment(@RequestBody MemberAssignment assignment, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "advisor");
        if (perm != null) return perm;
        assignment.setJoinTime(LocalDateTime.now());
        return memberAssignmentService.save(assignment) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/member/{memberId}")
    public Result<MemberAssignment> getClubInfoForMember(@PathVariable String memberId) {
        MemberAssignment assignment = memberAssignmentService.lambdaQuery()
                .eq(MemberAssignment::getMemberId, memberId)
                .one();
        if (assignment == null) {
            return Result.fail("未找到社团信息");
        }
        ClubInfo club = clubInfoService.getById(assignment.getClubId());
        if (club != null) {
            assignment.setClubName(club.getClubName());
        }
        return Result.success(assignment);
    }

    @GetMapping("/club/{clubId}")
    public Result<PageResult<MemberAssignment>> getClubMembers(
            @PathVariable String clubId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<MemberAssignment> page = memberAssignmentService.lambdaQuery()
                .eq(MemberAssignment::getClubId, clubId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/club/my")
    public Result<PageResult<MemberAssignment>> getMyClubMembers(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        Result<Void> permCheck = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "advisor", "clubAdmin");
        if (permCheck != null) {
            return Result.forbidden("无权操作");
        }
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        Page<MemberAssignment> page = memberAssignmentService.lambdaQuery()
                .eq(MemberAssignment::getClubId, clubId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PutMapping("/update")
    public Result<Void> updateAssignment(@RequestBody MemberAssignment assignment, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "advisor");
        if (perm != null) return perm;
        return memberAssignmentService.updateById(assignment) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/{assignmentId}")
    public Result<Void> deleteAssignment(@PathVariable String assignmentId, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "advisor");
        if (perm != null) return perm;
        MemberAssignment assignment = memberAssignmentService.getById(assignmentId);
        if (assignment == null) {
            return Result.fail("记录不存在");
        }
        assignment.setLeaveTime(LocalDateTime.now());
        memberAssignmentService.updateById(assignment);
        return Result.success();
    }
}
