package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ActivityRegistration;
import com.club.entity.ClubInfo;
import com.club.service.ActivityRegistrationService;
import com.club.service.ClubInfoService;
import com.club.service.NotificationService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/registration")
public class RegistrationController {

    @Resource
    private ActivityRegistrationService registrationService;
    @Resource
    private NotificationService notificationService;
    @Resource
    private ClubInfoService clubInfoService;

    @PostMapping("/add")
    public Result<Void> submitApplication(@RequestBody ActivityRegistration registration, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "member");
        if (perm != null) return perm;
        String memberId = PermissionUtil.getCurrentUserId(request);
        registration.setMemberId(memberId);
        registration.setRegisterTime(LocalDateTime.now());
        registration.setStatus("pending");
        // Auto-fill clubId and clubName from session
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        registration.setClubId(clubId);
        ClubInfo club = clubInfoService.getById(clubId);
        if (club != null) {
            registration.setClubName(club.getClubName());
        }
        return registrationService.save(registration) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/{registrationId}")
    public Result<ActivityRegistration> checkApplication(@PathVariable Integer registrationId) {
        ActivityRegistration reg = registrationService.getById(registrationId);
        return Result.success(reg);
    }

    @PutMapping("/status")
    public Result<Void> updateRegistrationStatus(@RequestBody ActivityRegistration registration, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin");
        if (perm != null) return perm;
        String reviewer = PermissionUtil.getCurrentUserId(request);
        String clubId = PermissionUtil.getCurrentUserClubId(request);

        // Verify the registration belongs to the current user's club
        ActivityRegistration existing = registrationService.getById(registration.getRegistrationId());
        if (existing == null) return Result.fail("报名记录不存在");
        if (!existing.getClubId().equals(clubId)) return Result.forbidden("无权操作其他社团的报名");

        ActivityRegistration update = new ActivityRegistration();
        update.setRegistrationId(registration.getRegistrationId());
        update.setStatus(registration.getStatus());
        update.setReviewer(reviewer);
        update.setReviewTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (registration.getReviewComment() != null) {
            update.setReviewComment(registration.getReviewComment());
        }

        boolean success = registrationService.updateById(update);

        // Send notification on status change
        if (success) {
            notificationService.notifyRegistrationStatus(
                    existing.getMemberName(),
                    existing.getActivityName(),
                    existing.getClubName(),
                    registration.getStatus()
            );
        }

        return success ? Result.success() : Result.fail("更新失败");
    }

    @GetMapping("/admin")
    public Result<PageResult<ActivityRegistration>> getRegistrationsForAdmin(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        Page<ActivityRegistration> page = registrationService.lambdaQuery()
                .eq(ActivityRegistration::getClubId, clubId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/member/{memberId}")
    public Result<PageResult<ActivityRegistration>> getMyRegistrations(
            @PathVariable String memberId,
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<ActivityRegistration> page = registrationService.lambdaQuery()
                .eq(ActivityRegistration::getMemberId, memberId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }
}
