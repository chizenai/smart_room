package com.zixishi.server.controller;

import com.zixishi.server.common.JwtUtils;
import com.zixishi.server.common.R;
import com.zixishi.server.dto.AdminLoginRequest;
import com.zixishi.server.dto.StudentLoginRequest;
import com.zixishi.server.entity.Admin;
import com.zixishi.server.entity.Student;
import com.zixishi.server.service.AdminService;
import com.zixishi.server.service.StudentService;
import com.zixishi.server.vo.LoginUserVO;
import jakarta.annotation.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private static final Logger logger = LoggerFactory.getLogger(AuthController.class);

    @Resource
    private StudentService studentService;

    @Resource
    private AdminService adminService;

    @Resource
    private JwtUtils jwtUtils;
    
    @Resource
    private PasswordEncoder passwordEncoder;

    @PostMapping("/student/login")
    public R<Map<String, Object>> studentLogin(@RequestBody StudentLoginRequest request) {
        logger.info("Student login request: studentNo={}, password={}", request.getStudentNo(), request.getPassword());
        try {
            Student student = studentService.lambdaQuery()
                    .eq(Student::getStudentNo, request.getStudentNo())
                    .one();
            logger.info("Found student: {}", student);
            if (student == null) {
                logger.info("Student not found");
                return R.error("学号或密码错误");
            }
            boolean passwordMatch = request.getPassword().equals(student.getPassword());
            logger.info("Password match: {}", passwordMatch);
            if (!passwordMatch) {
                logger.info("Password mismatch");
                return R.error("学号或密码错误");
            }
            if (student.getStatus() != null && student.getStatus() == 0) {
                return R.error("账号已被禁用，请联系管理员");
            }
            LoginUserVO vo = new LoginUserVO();
            vo.setId(student.getId());
            vo.setName(student.getName());
            vo.setAvatarUrl(student.getAvatarUrl());
            vo.setRole("student");
            vo.setUserType("STUDENT");
            vo.setStudentNo(student.getStudentNo());
            
            // 生成 JWT 令牌
            String token = jwtUtils.generateToken(student.getId(), "STUDENT", "student");
            
            Map<String, Object> result = new HashMap<>();
            result.put("userInfo", vo);
            result.put("token", token);
            
            return R.ok(result);
        } catch (Exception e) {
            logger.error("Login error: {}", e.getMessage(), e);
            return R.error("登录失败：" + e.getMessage());
        }
    }

    @PostMapping("/admin/login")
    public R<Map<String, Object>> adminLogin(@RequestBody AdminLoginRequest request) {
        logger.info("Admin login request: username={}", request.getUsername());
        try {
            Admin admin = adminService.lambdaQuery()
                    .eq(Admin::getUsername, request.getUsername())
                    .one();
            logger.info("Found admin: {}", admin);
            if (admin == null) {
                logger.info("Admin not found");
                return R.error("用户名或密码错误");
            }
            
            boolean passwordMatch = false;
            try {
                passwordMatch = passwordEncoder.matches(request.getPassword(), admin.getPassword());
            } catch (Exception e) {
                logger.warn("BCrypt password match failed, trying plain text comparison: {}", e.getMessage());
                passwordMatch = request.getPassword().equals(admin.getPassword());
            }
            
            logger.info("Password match: {}", passwordMatch);
            if (!passwordMatch) {
                logger.info("Password mismatch");
                return R.error("用户名或密码错误");
            }
            if (admin.getStatus() != null && admin.getStatus() == 0) {
                return R.error("管理员账号已被禁用");
            }
            LoginUserVO vo = new LoginUserVO();
            vo.setId(admin.getId());
            vo.setName(admin.getName());
            vo.setAvatarUrl(admin.getAvatarUrl());
            vo.setRole(admin.getRole());
            vo.setUserType("ADMIN");
            vo.setUsername(admin.getUsername());
            
            String token = jwtUtils.generateToken(admin.getId(), "ADMIN", admin.getRole());
            
            Map<String, Object> result = new HashMap<>();
            result.put("userInfo", vo);
            result.put("token", token);
            
            return R.ok(result);
        } catch (Exception e) {
            logger.error("Admin login error: {}", e.getMessage(), e);
            return R.error("登录失败：" + e.getMessage());
        }
    }
}
