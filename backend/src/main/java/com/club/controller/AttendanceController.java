package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.AttendanceRecord;
import com.club.entity.ClubMember;
import com.club.service.AttendanceRecordService;
import com.club.service.ClubMemberService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/attendance")
public class AttendanceController {

    @Resource
    private AttendanceRecordService attendanceRecordService;
    @Resource
    private ClubMemberService clubMemberService;

    @PostMapping("/add")
    public Result<Void> receiveAdminRecord(@RequestBody AttendanceRecord record, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        if (PermissionUtil.hasRole(identity, "member")) {
            return Result.forbidden("学生无权添加考勤记录");
        }
        String recorder = PermissionUtil.getCurrentUserId(request);
        record.setRecorder(recorder);
        record.setAttendanceTime(LocalDateTime.now());
        return attendanceRecordService.save(record) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/member/{memberId}")
    public Result<PageResult<AttendanceRecord>> getRecordsForMember(
            @PathVariable String memberId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<AttendanceRecord> page = attendanceRecordService.lambdaQuery()
                .eq(AttendanceRecord::getMemberId, memberId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/advisor")
    public Result<PageResult<AttendanceRecord>> getRecordsForAdvisor(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        List<ClubMember> members = clubMemberService.lambdaQuery()
                .eq(ClubMember::getClubId, clubId).list();
        List<String> memberIds = new ArrayList<>();
        for (ClubMember m : members) {
            memberIds.add(m.getMemberId());
        }
        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<AttendanceRecord> qw =
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        if (!memberIds.isEmpty()) {
            qw.in("member_id", memberIds);
        }
        Page<AttendanceRecord> page = attendanceRecordService.page(new Page<>(current, size), qw);
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PutMapping("/update")
    public Result<Void> updateRecord(@RequestBody AttendanceRecord record, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        if (PermissionUtil.hasRole(identity, "member")) {
            return Result.forbidden("学生无权修改考勤记录");
        }
        return attendanceRecordService.updateById(record) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/{recordId}")
    public Result<Void> deleteRecord(@PathVariable Integer recordId, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin");
        if (perm != null) return perm;
        attendanceRecordService.removeById(recordId);
        return Result.success();
    }
}
