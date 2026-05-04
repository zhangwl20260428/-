package com.kaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.SysRole;
import com.kaoshi.mapper.SysRoleMapper;
import com.kaoshi.service.SysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;

@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    @Override
    public PageResult<SysRole> pageRole(Page<SysRole> page, String roleName, Integer status) {
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(roleName)) {
            wrapper.like(SysRole::getRoleName, roleName);
        }
        if (status != null) {
            wrapper.eq(SysRole::getStatus, status);
        }
        wrapper.orderByAsc(SysRole::getSort).orderByDesc(SysRole::getCreateTime);

        Page<SysRole> resultPage = this.page(page, wrapper);
        return new PageResult<>(resultPage.getRecords(), resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    public List<SysRole> listAllRoles() {
        return this.list(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getStatus, 1)
                .orderByAsc(SysRole::getSort));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addRole(SysRole role) {
        SysRole existing = this.getOne(new LambdaQueryWrapper<SysRole>()
                .eq(SysRole::getRoleCode, role.getRoleCode()));
        if (existing != null) {
            throw new RuntimeException("角色编码已存在");
        }
        return this.save(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateRole(SysRole role) {
        SysRole existing = this.getById(role.getId());
        if (existing == null) {
            throw new RuntimeException("角色不存在");
        }
        if (!existing.getRoleCode().equals(role.getRoleCode())) {
            SysRole other = this.getOne(new LambdaQueryWrapper<SysRole>()
                    .eq(SysRole::getRoleCode, role.getRoleCode()));
            if (other != null && !other.getId().equals(role.getId())) {
                throw new RuntimeException("角色编码已存在");
            }
        }
        return this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteRole(Long id) {
        if (id == 1) {
            throw new RuntimeException("超级管理员角色不能删除");
        }
        baseMapper.deleteRoleMenuByRoleId(id);
        return this.removeById(id);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        return baseMapper.selectMenuIdsByRoleId(roleId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignPermissions(Long roleId, Long[] menuIds) {
        baseMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && menuIds.length > 0) {
            baseMapper.insertRoleMenu(roleId, Arrays.asList(menuIds));
        }
        return true;
    }
}
