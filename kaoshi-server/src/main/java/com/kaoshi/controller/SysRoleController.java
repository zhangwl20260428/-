package com.kaoshi.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.kaoshi.common.PageResult;
import com.kaoshi.common.Result;
import com.kaoshi.entity.SysRole;
import com.kaoshi.service.SysRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/role")
public class SysRoleController {

    @Autowired
    private SysRoleService roleService;

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<PageResult<SysRole>> list(
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String roleName,
            @RequestParam(required = false) Integer status) {
        Page<SysRole> page = new Page<>(current, size);
        PageResult<SysRole> result = roleService.pageRole(page, roleName, status);
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<SysRole>> listAll() {
        return Result.success(roleService.listAllRoles());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:query')")
    public Result<SysRole> getById(@PathVariable Long id) {
        SysRole role = roleService.getById(id);
        if (role != null) {
            role.setMenuIds(roleService.getMenuIdsByRoleId(id));
        }
        return Result.success(role);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:role:add')")
    public Result<Void> add(@RequestBody SysRole role) {
        roleService.addRole(role);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:role:edit')")
    public Result<Void> update(@RequestBody SysRole role) {
        roleService.updateRole(role);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:role:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        roleService.deleteRole(id);
        return Result.success();
    }

    @GetMapping("/menuIds/{roleId}")
    @PreAuthorize("hasAuthority('system:role:permission')")
    public Result<List<Long>> getMenuIdsByRoleId(@PathVariable Long roleId) {
        return Result.success(roleService.getMenuIdsByRoleId(roleId));
    }

    @PutMapping("/assignPermissions")
    @PreAuthorize("hasAuthority('system:role:permission')")
    public Result<Void> assignPermissions(@RequestBody Map<String, Object> params) {
        Long roleId = Long.valueOf(params.get("roleId").toString());
        @SuppressWarnings("unchecked")
        List<Long> menuIds = (List<Long>) params.get("menuIds");
        roleService.assignPermissions(roleId, menuIds.toArray(new Long[0]));
        return Result.success();
    }
}
