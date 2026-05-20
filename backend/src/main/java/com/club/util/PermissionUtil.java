package com.club.util;

import com.club.common.Result;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * Utility for role-based permission checks.
 * All controllers use session for identity; this class centralizes the logic.
 */
public class PermissionUtil {

    public static String getIdentity(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute("Identity");
    }

    public static Object getCurrentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return session.getAttribute("User");
    }

    public static String getCurrentUserClubId(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        return (String) session.getAttribute("ClubId");
    }

    public static String getCurrentUserId(HttpServletRequest request) {
        Object user = getCurrentUser(request);
        if (user == null) return null;
        // All user entities have getId() via Lombok @Data
        if (user instanceof com.club.entity.ClubMember) {
            return ((com.club.entity.ClubMember) user).getMemberId();
        } else if (user instanceof com.club.entity.ClubAdmin) {
            return ((com.club.entity.ClubAdmin) user).getAdminId();
        } else if (user instanceof com.club.entity.Advisor) {
            return ((com.club.entity.Advisor) user).getAdvisorId();
        } else if (user instanceof com.club.entity.Admin) {
            return ((com.club.entity.Admin) user).getAdminId();
        }
        return null;
    }

    public static Result<Void> requireRole(String identity, String... roles) {
        for (String role : roles) {
            if (role.equals(identity)) {
                return null; // permitted
            }
        }
        return Result.forbidden("无权操作");
    }

    public static boolean hasRole(String identity, String... roles) {
        for (String role : roles) {
            if (role.equals(identity)) {
                return true;
            }
        }
        return false;
    }
}
