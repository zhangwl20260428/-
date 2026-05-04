package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.SysRole;

import java.util.List;

public interface SysRoleService extends IService<SysRole> {

    PageResult<SysRole> pageRole(Page<SysRole> page, String roleName, Integer status);

    List<SysRole> listAllRoles();

    boolean addRole(SysRole role);

    boolean updateRole(SysRole role);

    boolean deleteRole(Long id);

    List<Long> getMenuIdsByRoleId(Long roleId);

    boolean assignPermissions(Long roleId, Long[] menuIds);
}
