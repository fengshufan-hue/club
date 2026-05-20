package com.club;

import com.club.common.PageResult;
import com.club.common.Result;
import com.club.util.PermissionUtil;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PermissionUtilTests {

    @Test
    void testRequireRoleAllowed() {
        Result<Void> result = PermissionUtil.requireRole("admin", "admin");
        assertNull(result);
    }

    @Test
    void testRequireRoleDenied() {
        Result<Void> result = PermissionUtil.requireRole("member", "admin");
        assertNotNull(result);
        assertEquals(403, result.getCode());
    }

    @Test
    void testRequireRoleMultipleAllowed() {
        Result<Void> result = PermissionUtil.requireRole("clubAdmin", "admin", "clubAdmin");
        assertNull(result);
    }

    @Test
    void testRequireRoleMultipleDenied() {
        Result<Void> result = PermissionUtil.requireRole("advisor", "admin", "clubAdmin");
        assertNotNull(result);
        assertEquals(403, result.getCode());
    }

    @Test
    void testRequireRoleNullIdentity() {
        Result<Void> result = PermissionUtil.requireRole(null, "admin");
        assertNotNull(result);
        assertEquals(403, result.getCode());
    }

    @Test
    void testHasRoleTrue() {
        assertTrue(PermissionUtil.hasRole("member", "member", "clubAdmin"));
    }

    @Test
    void testHasRoleFalse() {
        assertFalse(PermissionUtil.hasRole("advisor", "member", "clubAdmin"));
    }

    @Test
    void testResultConstants() {
        assertEquals(200, Result.SUCCESS);
        assertEquals(400, Result.FAIL);
        assertEquals(401, Result.UNAUTHORIZED);
        assertEquals(403, Result.FORBIDDEN);
    }

    @Test
    void testPageResultCreation() {
        java.util.List<String> records = java.util.List.of("a", "b");
        PageResult<String> page = PageResult.of(1, 10, 2, records);
        assertEquals(1, page.getCurrent());
        assertEquals(10, page.getSize());
        assertEquals(2, page.getTotal());
        assertEquals(2, page.getRecords().size());
    }
}
