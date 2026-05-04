package com.kaoshi.controller;

import com.kaoshi.common.Result;
import com.kaoshi.entity.SysUser;
import com.kaoshi.security.LoginUser;
import com.kaoshi.service.SysUserService;
import com.kaoshi.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private SysUserService userService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");

        if (username == null || password == null) {
            return Result.error("用户名或密码不能为空");
        }

        SysUser user = userService.getByUsername(username);
        if (user == null) {
            return Result.error("用户不存在");
        }

        if (!password.equals(user.getPassword())) {
            return Result.error("密码错误");
        }

        if (user.getStatus() != 1) {
            return Result.error("用户已被禁用");
        }

        String token = jwtUtil.generateToken(user.getId(), username);

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("userInfo", user);

        return Result.success("登录成功", result);
    }

    @GetMapping("/info")
    public Result<Map<String, Object>> getInfo() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUser)) {
            return Result.error(401, "未登录");
        }
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        SysUser user = userService.getById(loginUser.getUserId());

        Map<String, Object> result = new HashMap<>();
        result.put("userInfo", user);
        result.put("permissions", userService.getUserPermissions(loginUser.getUserId()));
        result.put("roles", loginUser.getRoleIds());

        return Result.success(result);
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        return Result.success();
    }
}
