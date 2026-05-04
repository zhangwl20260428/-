package com.kaoshi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoshi.common.PageResult;
import com.kaoshi.common.Result;
import com.kaoshi.entity.SysUser;
import com.kaoshi.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/user")
public class SysUserController {

    @Autowired
    private SysUserService userService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<PageResult<SysUser>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer status) {
        Page<SysUser> page = new Page<>(current, size);
        PageResult<SysUser> result = userService.pageUser(page, username, status);
        return Result.success(result);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:query')")
    public Result<SysUser> getById(@PathVariable Long id) {
        SysUser user = userService.getById(id);
        if (user != null) {
            user.setPassword(null);
            user.setRoleIds(userService.getById(id).getRoleIds());
        }
        return Result.success(user);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:user:add')")
    public Result<Void> add(@RequestBody SysUser user) {
        if (user.getPassword() == null) {
            user.setPassword("123456");
        }
        userService.addUser(user);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> update(@RequestBody SysUser user) {
        user.setPassword(null);
        userService.updateUser(user);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:user:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    @PutMapping("/resetPwd")
    @PreAuthorize("hasAuthority('system:user:edit')")
    public Result<Void> resetPwd(@RequestBody Map<String, Object> params) {
        Long id = Long.valueOf(params.get("id").toString());
        String password = (String) params.get("password");
        if (password == null) {
            password = "123456";
        }
        userService.resetPassword(id, password);
        return Result.success();
    }

    @PutMapping("/assignRoles")
    @PreAuthorize("hasAuthority('system:user:role')")
    public Result<Void> assignRoles(@RequestBody Map<String, Object> params) {
        Long userId = Long.valueOf(params.get("userId").toString());
        @SuppressWarnings("unchecked")
        java.util.List<Long> roleIds = (java.util.List<Long>) params.get("roleIds");
        userService.assignRoles(userId, roleIds.toArray(new Long[0]));
        return Result.success();
    }
}
