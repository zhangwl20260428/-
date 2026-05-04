package com.kaoshi.controller;

import com.kaoshi.common.Result;
import com.kaoshi.entity.SysMenu;
import com.kaoshi.security.LoginUser;
import com.kaoshi.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService menuService;

    @GetMapping("/user")
    public Result<List<SysMenu>> getUserMenus() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof LoginUser) {
            LoginUser loginUser = (LoginUser) authentication.getPrincipal();
            List<SysMenu> menus = menuService.listMenusByUserId(loginUser.getUserId());
            return Result.success(menus);
        }
        return Result.success();
    }

    @GetMapping("/list")
    @PreAuthorize("hasAuthority('system:menu:query')")
    public Result<List<SysMenu>> list() {
        return Result.success(menuService.listWithChildren());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('system:menu:query')")
    public Result<SysMenu> getById(@PathVariable Long id) {
        return Result.success(menuService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('system:menu:add')")
    public Result<Void> add(@RequestBody SysMenu menu) {
        menuService.addMenu(menu);
        return Result.success();
    }

    @PutMapping
    @PreAuthorize("hasAuthority('system:menu:edit')")
    public Result<Void> update(@RequestBody SysMenu menu) {
        menuService.updateMenu(menu);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('system:menu:delete')")
    public Result<Void> delete(@PathVariable Long id) {
        menuService.deleteMenu(id);
        return Result.success();
    }

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('system:menu:query')")
    public Result<List<SysMenu>> tree() {
        return Result.success(menuService.listAllMenus());
    }
}
