package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ActivityApplication;
import com.club.entity.ActivityResult;
import com.club.service.ActivityApplicationService;
import com.club.service.ActivityResultService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/activity")
public class ActivityController {

    @Resource
    private ActivityApplicationService activityApplicationService;
    @Resource
    private ActivityResultService activityResultService;

    @PostMapping("/add")
    public Result<Void> receiveStudentRequest(@RequestBody ActivityApplication application, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "member");
        if (perm != null) return perm;
        application.setApplyTime(LocalDateTime.now());
        // Auto-fill clubId and memberName from session
        application.setClubId(PermissionUtil.getCurrentUserClubId(request));
        Object user = PermissionUtil.getCurrentUser(request);
        if (user instanceof com.club.entity.ClubMember) {
            application.setMemberName(((com.club.entity.ClubMember) user).getMemberName());
        }
        return activityApplicationService.save(application) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/admin")
    public Result<PageResult<ActivityApplication>> getRequestsForAdmin(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        Page<ActivityApplication> page = activityApplicationService.lambdaQuery()
                .eq(ActivityApplication::getClubId, clubId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/my")
    public Result<PageResult<ActivityApplication>> getMyRequests(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        Object user = PermissionUtil.getCurrentUser(request);
        String memberName = "";
        if (user instanceof com.club.entity.ClubMember) {
            memberName = ((com.club.entity.ClubMember) user).getMemberName();
        }
        Page<ActivityApplication> page = activityApplicationService.lambdaQuery()
                .eq(ActivityApplication::getClubId, clubId)
                .eq(ActivityApplication::getMemberName, memberName)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/{applicationId}")
    public Result<ActivityApplication> getApplicationDetail(@PathVariable Integer applicationId) {
        ActivityApplication app = activityApplicationService.getById(applicationId);
        return Result.success(app);
    }

    @DeleteMapping("/{applicationId}")
    public Result<Void> deleteApplication(@PathVariable Integer applicationId, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        Result<Void> perm = PermissionUtil.requireRole(identity, "member", "clubAdmin");
        if (perm != null) return perm;
        ActivityApplication app = activityApplicationService.getById(applicationId);
        if (app == null) return Result.fail("申请不存在");
        // clubAdmin can delete any app in their club; member can only delete their own club's apps
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        if (!app.getClubId().equals(clubId)) return Result.forbidden("无权删除其他社团的申请");
        activityApplicationService.removeById(applicationId);
        return Result.success();
    }

    @PostMapping("/result")
    public Result<Void> submitActivityResult(@RequestBody ActivityResult result, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin");
        if (perm != null) return perm;
        result.setFinishTime(LocalDateTime.now());
        return activityResultService.save(result) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/result")
    public Result<PageResult<ActivityResult>> getResultsForAdmin(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        // Get all application IDs for this club, then find results for those applications
        List<ActivityApplication> applications = activityApplicationService.lambdaQuery()
                .eq(ActivityApplication::getClubId, clubId).list();
        List<Integer> applicationIds = new java.util.ArrayList<>();
        for (ActivityApplication app : applications) {
            applicationIds.add(app.getApplicationId());
        }
        Page<ActivityResult> page;
        if (applicationIds.isEmpty()) {
            page = new Page<>(current, size, 0);
        } else {
            page = activityResultService.lambdaQuery()
                    .in(ActivityResult::getApplicationId, applicationIds)
                    .page(new Page<>(current, size));
        }
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PutMapping("/update")
    public Result<Void> updateApplication(@RequestBody ActivityApplication application, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin");
        if (perm != null) return perm;
        return activityApplicationService.updateById(application) ? Result.success() : Result.fail("更新失败");
    }
}
