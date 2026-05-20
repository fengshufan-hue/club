package com.club.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ClubMember;
import com.club.entity.VenueApproval;
import com.club.service.ClubMemberService;
import com.club.service.NotificationService;
import com.club.service.VenueApprovalService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/venueApproval")
public class VenueApprovalController {

    @Resource
    private VenueApprovalService venueApprovalService;
    @Resource
    private ClubMemberService clubMemberService;
    @Resource
    private NotificationService notificationService;

    @PostMapping("/add")
    public Result<Void> receiveStudentApplication(@RequestBody VenueApproval application, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "member");
        if (perm != null) return perm;
        application.setState("pending_advisor");
        application.setApplyTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        // Auto-fill memberId and memberName from session
        application.setMemberId(PermissionUtil.getCurrentUserId(request));
        Object user = PermissionUtil.getCurrentUser(request);
        if (user instanceof com.club.entity.ClubMember) {
            application.setMemberName(((com.club.entity.ClubMember) user).getMemberName());
        }
        return venueApprovalService.save(application) ? Result.success() : Result.fail("添加失败");
    }

    @GetMapping("/advisor")
    public Result<PageResult<VenueApproval>> getApplicationForAdvisor(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        // Get member IDs belonging to this club
        List<ClubMember> members = clubMemberService.lambdaQuery()
                .eq(ClubMember::getClubId, clubId).list();
        List<String> memberIds = new ArrayList<>();
        for (ClubMember m : members) {
            memberIds.add(m.getMemberId());
        }
        QueryWrapper<VenueApproval> qw = new QueryWrapper<>();
        qw.eq("state", "pending_advisor");
        if (!memberIds.isEmpty()) {
            qw.in("member_id", memberIds);
        }
        Page<VenueApproval> page = venueApprovalService.page(new Page<>(current, size), qw);
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/member")
    public Result<PageResult<VenueApproval>> getMyVenueApprovals(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String memberId = PermissionUtil.getCurrentUserId(request);
        Page<VenueApproval> page = venueApprovalService.lambdaQuery()
                .eq(VenueApproval::getMemberId, memberId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/admin")
    public Result<PageResult<VenueApproval>> getApplicationForAdmin(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        QueryWrapper<VenueApproval> qw = new QueryWrapper<>();
        qw.eq("state", "pending_admin");
        Page<VenueApproval> page = venueApprovalService.page(new Page<>(current, size), qw);
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @PutMapping("/advisorReview")
    public Result<Void> submitAdvisorReview(@RequestBody VenueApproval approval, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "advisor");
        if (perm != null) return perm;
        String advisorId = PermissionUtil.getCurrentUserId(request);

        UpdateWrapper<VenueApproval> uw = new UpdateWrapper<>();
        uw.eq("approval_id", approval.getApprovalId());
        VenueApproval update = new VenueApproval();
        // Enforce state transition: advisor can only approve (→pending_admin) or reject (→rejected)
        String advisorState = approval.getState();
        if (!"pending_admin".equals(advisorState) && !"rejected".equals(advisorState)) {
            return Result.fail("无效的审核状态");
        }
        update.setState(advisorState);
        update.setAdvisorId(advisorId);
        update.setAdvisorReviewTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (approval.getAdvisorComment() != null) {
            update.setAdvisorComment(approval.getAdvisorComment());
        }

        boolean success = venueApprovalService.update(update, uw);

        // If advisor rejects, notify; if advisor approves, move to admin queue
        if (success && approval.getApprovalId() != null) {
            VenueApproval va = venueApprovalService.getById(approval.getApprovalId());
            if (va != null) {
                if ("rejected".equals(approval.getState())) {
                    notificationService.notifyVenueApproval(
                            va.getMemberName(), va.getTargetVenue(), va.getTargetDate(), "rejected");
                }
            }
        }

        return success ? Result.success() : Result.fail("审核失败");
    }

    @PutMapping("/adminReview")
    public Result<Void> submitAdminReview(@RequestBody VenueApproval approval, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin");
        if (perm != null) return perm;
        String adminId = PermissionUtil.getCurrentUserId(request);

        UpdateWrapper<VenueApproval> uw = new UpdateWrapper<>();
        uw.eq("approval_id", approval.getApprovalId());
        VenueApproval update = new VenueApproval();
        update.setState(approval.getState());
        update.setFinishTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        update.setAdminId(adminId);
        update.setAdminReviewTime(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        if (approval.getAdminComment() != null) {
            update.setAdminComment(approval.getAdminComment());
        }

        boolean success = venueApprovalService.update(update, uw);

        // If both parties approved, update member assignment and notify
        if (success && approval.getApprovalId() != null) {
            VenueApproval va = venueApprovalService.getById(approval.getApprovalId());
            if (va != null) {
                notificationService.notifyVenueApproval(
                        va.getMemberName(), va.getTargetVenue(), va.getTargetDate(), approval.getState());

                if ("approved".equals(approval.getState())) {
                    // Venue approval completed successfully; no additional member assignment update needed
                    // The member's club membership is managed separately via ClubMgmtController
                }
            }
        }

        return success ? Result.success() : Result.fail("审核失败");
    }

    @PutMapping("/update")
    public Result<Void> updateApplication(@RequestBody VenueApproval application, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "member");
        if (perm != null) return perm;
        return venueApprovalService.updateById(application) ? Result.success() : Result.fail("更新失败");
    }
}
