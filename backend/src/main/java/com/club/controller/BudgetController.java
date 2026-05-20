package com.club.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.ActivityBudget;
import com.club.entity.ClubInfo;
import com.club.service.ActivityBudgetService;
import com.club.service.ClubInfoService;
import com.club.util.PermissionUtil;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;

@RestController
@RequestMapping("/budget")
public class BudgetController {

    @Resource
    private ActivityBudgetService budgetService;
    @Resource
    private ClubInfoService clubInfoService;

    @PostMapping("/add")
    public Result<Void> add(@RequestBody ActivityBudget budget, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        Result<Void> perm = PermissionUtil.requireRole(identity, "clubAdmin", "admin");
        if (perm != null) return perm;
        String recorder = PermissionUtil.getCurrentUserId(request);
        budget.setRecorder(recorder);
        budget.setRecordTime(LocalDateTime.now());
        // Auto-fill clubId and clubName from session
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        budget.setClubId(clubId);
        ClubInfo club = clubInfoService.getById(clubId);
        if (club != null) {
            budget.setClubName(club.getClubName());
        }
        // Auto-calculate remaining budget
        if (budget.getTotalBudget() != null && budget.getUsedAmount() != null) {
            budget.setRemaining(budget.getTotalBudget().subtract(budget.getUsedAmount()));
        }
        return budgetService.save(budget) ? Result.success() : Result.fail("添加失败");
    }

    @PutMapping("/update")
    public Result<Void> update(@RequestBody ActivityBudget budget, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin", "admin");
        if (perm != null) return perm;
        return budgetService.updateById(budget) ? Result.success() : Result.fail("更新失败");
    }

    @DeleteMapping("/{budgetId}")
    public Result<Void> delete(@PathVariable Integer budgetId, HttpServletRequest request) {
        Result<Void> perm = PermissionUtil.requireRole(PermissionUtil.getIdentity(request), "clubAdmin", "admin");
        if (perm != null) return perm;
        budgetService.removeById(budgetId);
        return Result.success();
    }

    @GetMapping("/my")
    public Result<PageResult<ActivityBudget>> listForMember(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size,
            HttpServletRequest request) {
        String clubId = PermissionUtil.getCurrentUserClubId(request);
        Page<ActivityBudget> page = budgetService.lambdaQuery()
                .eq(ActivityBudget::getClubId, clubId)
                .page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }

    @GetMapping("/admin")
    public Result<PageResult<ActivityBudget>> listForAdmin(
            @RequestParam(defaultValue = "1") long current,
            @RequestParam(defaultValue = "10") long size) {
        Page<ActivityBudget> page = budgetService.page(new Page<>(current, size));
        return Result.success(PageResult.of(page.getCurrent(), page.getSize(), page.getTotal(), page.getRecords()));
    }
}
