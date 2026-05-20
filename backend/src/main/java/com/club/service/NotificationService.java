package com.club.service;

import com.club.entity.Announcement;
import com.club.service.AnnouncementService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Notification service that creates announcements when approval statuses change.
 * Decoupled from controllers so it can be reused across different approval flows.
 */
@Slf4j
@Service
public class NotificationService {

    @Resource
    private AnnouncementService announcementService;

    /**
     * Create a notification announcement when registration status changes.
     */
    public void notifyRegistrationStatus(String memberName, String activityName, String clubName, String status) {
        try {
            Announcement announcement = new Announcement();
            announcement.setTitle("活动报名结果通知 - " + activityName);
            announcement.setAnnouncementType("activity");
            announcement.setImportance("medium");
            announcement.setContent(String.format(
                    "成员 %s 报名活动「%s」（%s）的状态已更新为: %s",
                    memberName, activityName, clubName,
                    "approved".equals(status) ? "已通过" : "已拒绝"
            ));
            announcement.setAuthor("system");
            announcement.setReleaseTime(LocalDateTime.now());
            announcementService.save(announcement);
            log.info("Notification sent for registration: {} - {}", activityName, status);
        } catch (Exception e) {
            log.error("Failed to send registration notification for {}: {}", activityName, e.getMessage());
        }
    }

    /**
     * Create a notification announcement when venue approval status changes.
     */
    public void notifyVenueApproval(String memberName, String targetVenue, String targetDate, String state) {
        try {
            Announcement announcement = new Announcement();
            announcement.setTitle("场地审批通知 - " + memberName);
            announcement.setAnnouncementType("notice");
            announcement.setImportance("medium");
            announcement.setContent(String.format(
                    "成员 %s 提交的场地变更申请（目标场地: %s, 日期: %s）状态已更新为: %s",
                    memberName, targetVenue, targetDate,
                    "approved".equals(state) ? "已通过" : "已拒绝"
            ));
            announcement.setAuthor("system");
            announcement.setReleaseTime(LocalDateTime.now());
            announcementService.save(announcement);
            log.info("Notification sent for venue approval: {} - {}", memberName, state);
        } catch (Exception e) {
            log.error("Failed to send venue notification for {}: {}", memberName, e.getMessage());
        }
    }
}
