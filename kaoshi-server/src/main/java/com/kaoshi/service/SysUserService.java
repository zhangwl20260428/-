package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.SysUser;

import java.util.Set;

public interface SysUserService extends IService<SysUser> {

    SysUser getByUsername(String username);

    PageResult<SysUser> pageUser(Page<SysUser> page, String username, Integer status);

    boolean addUser(SysUser user);

    boolean updateUser(SysUser user);

    boolean deleteUser(Long id);

    boolean resetPassword(Long id, String password);

    Set<String> getUserPermissions(Long userId);

    boolean assignRoles(Long userId, Long[] roleIds);
}
