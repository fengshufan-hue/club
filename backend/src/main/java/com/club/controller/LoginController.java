package com.club.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.club.common.PageResult;
import com.club.common.Result;
import com.club.entity.*;
import com.club.service.*;
import com.club.util.PermissionUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;
import java.util.*;

@RestController
@RequestMapping("/login")
public class LoginController {

    @Resource
    private ClubMemberService clubMemberService;
    @Resource
    private ClubAdminService clubAdminService;
    @Resource
    private AdvisorService advisorService;
    @Resource
    private AdminService adminService;
    @Resource
    private ClubInfoService clubInfoService;
    @Resource
    private PasswordEncoder passwordEncoder;

    @PostMapping
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> loginData, HttpServletRequest request) {
        String username = loginData.get("username");
        String password = loginData.get("password");
        String role = loginData.get("role");

        if (username == null || password == null || role == null) {
            return Result.fail("缺少登录参数");
        }

        Object user = null;
        switch (role) {
            case "member": {
                ClubMember member = clubMemberService.lambdaQuery()
                        .eq(ClubMember::getMemberId, username).one();
                if (member != null && passwordEncoder.matches(password, member.getPassword())) {
                    user = member;
                }
                break;
            }
            case "clubAdmin": {
                ClubAdmin clubAdmin = clubAdminService.lambdaQuery()
                        .eq(ClubAdmin::getAdminId, username).one();
                if (clubAdmin != null && passwordEncoder.matches(password, clubAdmin.getPassword())) {
                    user = clubAdmin;
                }
                break;
            }
            case "advisor": {
                Advisor advisor = advisorService.lambdaQuery()
                        .eq(Advisor::getAdvisorId, username).one();
                if (advisor != null && passwordEncoder.matches(password, advisor.getPassword())) {
                    user = advisor;
                }
                break;
            }
            case "admin": {
                Admin admin = adminService.lambdaQuery()
                        .eq(Admin::getAdminId, username).one();
                if (admin != null && passwordEncoder.matches(password, admin.getPassword())) {
                    user = admin;
                }
                break;
            }
            default:
                return Result.fail("未知角色");
        }

        if (user != null) {
            HttpSession session = request.getSession();
            session.setAttribute("User", user);
            session.setAttribute("Identity", role);
            // Store clubId for auto-scoping queries
            if (user instanceof ClubMember) {
                session.setAttribute("ClubId", ((ClubMember) user).getClubId());
            } else if (user instanceof ClubAdmin) {
                session.setAttribute("ClubId", ((ClubAdmin) user).getClubId());
            } else if (user instanceof Advisor) {
                session.setAttribute("ClubId", ((Advisor) user).getClubId());
            }
            Map<String, Object> data = new HashMap<>();
            data.put("role", role);
            data.put("user", user);
            // Add clubName for display
            String cid = (String) session.getAttribute("ClubId");
            if (cid != null) {
                ClubInfo club = clubInfoService.getById(cid);
                data.put("clubName", club != null ? club.getClubName() : cid);
            }
            return Result.success(data);
        }
        return Result.fail(Result.UNAUTHORIZED, "账号或密码错误");
    }

    @PostMapping("/logout")
    public Result<Void> logout(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        return Result.success();
    }

    @GetMapping("/info")
    public Result<Object> getInfo(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) {
            return Result.unauthorized("未登录");
        }
        Object user = session.getAttribute("User");
        String identity = (String) session.getAttribute("Identity");
        if (user == null) {
            return Result.unauthorized("未登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("role", identity);
        data.put("user", user);
        return Result.success(data);
    }

    @GetMapping("/testAccounts")
    public Result<List<Map<String, Object>>> getTestAccounts() {
        List<Map<String, Object>> accounts = new ArrayList<>();

        List<ClubMember> members = clubMemberService.list();
        for (ClubMember m : members) {
            Map<String, Object> acc = new HashMap<>();
            acc.put("role", "member");
            acc.put("roleName", "社团成员");
            acc.put("username", m.getMemberId());
            acc.put("password", "123456");
            acc.put("name", m.getMemberName());
            acc.put("phone", m.getPhoneNum());
            acc.put("email", m.getEmail());
            acc.put("age", m.getAge());
            acc.put("gender", m.getGender() ? "男" : "女");
            accounts.add(acc);
        }

        List<ClubAdmin> admins = clubAdminService.list();
        for (ClubAdmin a : admins) {
            Map<String, Object> acc = new HashMap<>();
            acc.put("role", "clubAdmin");
            acc.put("roleName", "社团管理员");
            acc.put("username", a.getAdminId());
            acc.put("password", "123456");
            acc.put("name", a.getAdminName());
            acc.put("phone", a.getPhoneNum());
            acc.put("email", a.getEmail());
            acc.put("clubTypeId", a.getClubTypeId());
            accounts.add(acc);
        }

        List<Advisor> advisors = advisorService.list();
        for (Advisor a : advisors) {
            Map<String, Object> acc = new HashMap<>();
            acc.put("role", "advisor");
            acc.put("roleName", "指导老师");
            acc.put("username", a.getAdvisorId());
            acc.put("password", "123456");
            acc.put("name", a.getAdvisorName());
            acc.put("phone", a.getPhoneNum());
            acc.put("email", a.getEmail());
            acc.put("department", a.getDepartment());
            accounts.add(acc);
        }

        List<Admin> sysAdmins = adminService.list();
        for (Admin a : sysAdmins) {
            Map<String, Object> acc = new HashMap<>();
            acc.put("role", "admin");
            acc.put("roleName", "系统管理员");
            acc.put("username", a.getAdminId());
            acc.put("password", "123456");
            acc.put("name", a.getAdminName());
            accounts.add(acc);
        }

        return Result.success(accounts);
    }

    @PutMapping("/info")
    public Result<Void> editInfo(@RequestBody Map<String, Object> info, HttpServletRequest request) {
        String identity = PermissionUtil.getIdentity(request);
        if (identity == null) {
            return Result.unauthorized("未登录");
        }
        // FIX: Use session userId instead of request body to prevent privilege escalation
        String userId = PermissionUtil.getCurrentUserId(request);
        switch (identity) {
            case "member": {
                ClubMember m = clubMemberService.getById(userId);
                if (m == null) return Result.fail("用户不存在");
                if (info.get("memberName") != null) m.setMemberName((String) info.get("memberName"));
                if (info.get("phoneNum") != null) m.setPhoneNum((String) info.get("phoneNum"));
                if (info.get("email") != null) m.setEmail((String) info.get("email"));
                if (info.get("password") != null) {
                    m.setPassword(passwordEncoder.encode((String) info.get("password")));
                }
                clubMemberService.updateById(m);
                // Update session
                request.getSession().setAttribute("User", clubMemberService.getById(userId));
                break;
            }
            case "clubAdmin": {
                ClubAdmin ca = clubAdminService.getById(userId);
                if (ca == null) return Result.fail("用户不存在");
                if (info.get("adminName") != null) ca.setAdminName((String) info.get("adminName"));
                if (info.get("phoneNum") != null) ca.setPhoneNum((String) info.get("phoneNum"));
                if (info.get("email") != null) ca.setEmail((String) info.get("email"));
                if (info.get("password") != null) {
                    ca.setPassword(passwordEncoder.encode((String) info.get("password")));
                }
                clubAdminService.updateById(ca);
                request.getSession().setAttribute("User", clubAdminService.getById(userId));
                break;
            }
            case "advisor": {
                Advisor adv = advisorService.getById(userId);
                if (adv == null) return Result.fail("用户不存在");
                if (info.get("advisorName") != null) adv.setAdvisorName((String) info.get("advisorName"));
                if (info.get("phoneNum") != null) adv.setPhoneNum((String) info.get("phoneNum"));
                if (info.get("email") != null) adv.setEmail((String) info.get("email"));
                if (info.get("password") != null) {
                    adv.setPassword(passwordEncoder.encode((String) info.get("password")));
                }
                advisorService.updateById(adv);
                request.getSession().setAttribute("User", advisorService.getById(userId));
                break;
            }
            case "admin": {
                Admin a = adminService.getById(userId);
                if (a == null) return Result.fail("用户不存在");
                if (info.get("adminName") != null) a.setAdminName((String) info.get("adminName"));
                if (info.get("phoneNum") != null) a.setPhoneNum((String) info.get("phoneNum"));
                if (info.get("email") != null) a.setEmail((String) info.get("email"));
                if (info.get("password") != null) {
                    a.setPassword(passwordEncoder.encode((String) info.get("password")));
                }
                adminService.updateById(a);
                request.getSession().setAttribute("User", adminService.getById(userId));
                break;
            }
        }
        return Result.success();
    }
}
