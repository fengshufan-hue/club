package com.club;

import com.club.entity.*;
import com.club.service.*;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import javax.annotation.Resource;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class ClubApplicationTests {

    @Resource
    private PasswordEncoder passwordEncoder;

    @Resource
    private ClubMemberService clubMemberService;

    @Resource
    private ClubAdminService clubAdminService;

    @Resource
    private AdvisorService advisorService;

    @Resource
    private AdminService adminService;

    @Resource
    private ClubTypeService clubTypeService;

    @Resource
    private ClubInfoService clubInfoService;

    @Test
    void contextLoads() {
        // Verify Spring context loads successfully
        assertNotNull(passwordEncoder);
        assertNotNull(clubMemberService);
        assertNotNull(clubAdminService);
        assertNotNull(advisorService);
        assertNotNull(adminService);
    }

    @Test
    void testPasswordEncoder() {
        String rawPassword = "123456";
        String encoded = passwordEncoder.encode(rawPassword);
        assertNotNull(encoded);
        assertTrue(passwordEncoder.matches(rawPassword, encoded));
        assertFalse(passwordEncoder.matches("wrong", encoded));
    }

    @Test
    void testClubMemberCRUD() {
        // Create
        ClubMember member = new ClubMember();
        member.setMemberId("TEST001");
        member.setPassword(passwordEncoder.encode("test123"));
        member.setMemberName("测试成员");
        member.setGender(true);
        member.setAge(20);
        member.setPhoneNum("13900000099");
        member.setEmail("test@school.edu.cn");
        member.setClubAdminId("CA001");
        member.setAdvisorId("ADV001");

        boolean saved = clubMemberService.save(member);
        assertTrue(saved);

        // Read
        ClubMember found = clubMemberService.getById("TEST001");
        assertNotNull(found);
        assertEquals("测试成员", found.getMemberName());
        assertTrue(passwordEncoder.matches("test123", found.getPassword()));

        // Update
        found.setMemberName("更新后的名称");
        boolean updated = clubMemberService.updateById(found);
        assertTrue(updated);

        ClubMember afterUpdate = clubMemberService.getById("TEST001");
        assertEquals("更新后的名称", afterUpdate.getMemberName());

        // Delete
        boolean deleted = clubMemberService.removeById("TEST001");
        assertTrue(deleted);

        ClubMember afterDelete = clubMemberService.getById("TEST001");
        assertNull(afterDelete);
    }

    @Test
    void testClubAdminCRUD() {
        ClubAdmin admin = new ClubAdmin();
        admin.setAdminId("TEST_CA");
        admin.setPassword(passwordEncoder.encode("test123"));
        admin.setAdminName("测试管理员");
        admin.setGender(true);
        admin.setAge(30);
        admin.setClubTypeId(1);
        admin.setPhoneNum("13900000098");
        admin.setEmail("testca@school.edu.cn");

        boolean saved = clubAdminService.save(admin);
        assertTrue(saved);

        ClubAdmin found = clubAdminService.getById("TEST_CA");
        assertNotNull(found);
        assertEquals("测试管理员", found.getAdminName());

        clubAdminService.removeById("TEST_CA");
        assertNull(clubAdminService.getById("TEST_CA"));
    }

    @Test
    void testClubTypeList() {
        java.util.List<ClubType> types = clubTypeService.list();
        assertNotNull(types);
        assertFalse(types.isEmpty());
        assertEquals(4, types.size());
    }

    @Test
    void testClubInfoCRUD() {
        ClubInfo club = new ClubInfo();
        club.setClubId("TEST_CLUB");
        club.setTypeId(1);
        club.setClubName("测试社团");
        club.setMaxCapacity(30);
        club.setCurrentCapacity(0);
        club.setEstablishDate(LocalDateTime.now());
        club.setDescription("测试用社团");

        boolean saved = clubInfoService.save(club);
        assertTrue(saved);

        ClubInfo found = clubInfoService.getById("TEST_CLUB");
        assertNotNull(found);
        assertEquals("测试社团", found.getClubName());

        clubInfoService.removeById("TEST_CLUB");
        assertNull(clubInfoService.getById("TEST_CLUB"));
    }
}
