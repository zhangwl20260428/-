package com.kaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.common.PageResult;
import com.kaoshi.entity.SysRole;
import com.kaoshi.entity.SysUser;
import com.kaoshi.entity.SysUserRole;
import com.kaoshi.mapper.SysRoleMapper;
import com.kaoshi.mapper.SysUserMapper;
import com.kaoshi.mapper.SysUserRoleMapper;
import com.kaoshi.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserRoleMapper userRoleMapper;

    @Autowired
    private SysRoleMapper roleMapper;

    @Override
    public SysUser getByUsername(String username) {
        SysUser user = this.getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username));
        if (user != null) {
            List<Long> roleIds = baseMapper.selectRoleIdsByUserId(user.getId());
            user.setRoleIds(roleIds);
            List<SysRole> roles = roleMapper.selectRolesByUserId(user.getId());
            user.setRoles(roles);
        }
        return user;
    }

    @Override
    public PageResult<SysUser> pageUser(Page<SysUser> page, String username, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(username)) {
            wrapper.like(SysUser::getUsername, username);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> resultPage = this.page(page, wrapper);
        List<SysUser> records = resultPage.getRecords();
        for (SysUser user : records) {
            user.setRoleIds(baseMapper.selectRoleIdsByUserId(user.getId()));
        }
        return new PageResult<>(records, resultPage.getTotal(), resultPage.getSize(), resultPage.getCurrent());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addUser(SysUser user) {
        if (getByUsername(user.getUsername()) != null) {
            throw new RuntimeException("用户名已存在");
        }
        user.setPassword(user.getPassword());
        user.setStatus(user.getStatus() == null ? 1 : user.getStatus());
        boolean success = this.save(user);
        if (success && user.getRoleIds() != null && !user.getRoleIds().isEmpty()) {
            assignRoles(user.getId(), user.getRoleIds().toArray(new Long[0]));
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateUser(SysUser user) {
        SysUser existing = this.getById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }
        if (!existing.getUsername().equals(user.getUsername())) {
            SysUser other = getByUsername(user.getUsername());
            if (other != null && !other.getId().equals(user.getId())) {
                throw new RuntimeException("用户名已存在");
            }
        }
        boolean success = this.updateById(user);
        if (success && user.getRoleIds() != null) {
            assignRoles(user.getId(), user.getRoleIds().toArray(new Long[0]));
        }
        return success;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteUser(Long id) {
        if (id == 1) {
            throw new RuntimeException("超级管理员不能删除");
        }
        userRoleMapper.deleteByUserId(id);
        return this.removeById(id);
    }

    @Override
    public boolean resetPassword(Long id, String password) {
        SysUser user = this.getById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        user.setPassword(password);
        return this.updateById(user);
    }

    @Override
    public Set<String> getUserPermissions(Long userId) {
        List<String> permissions = baseMapper.selectPermissionsByUserId(userId);
        return new HashSet<>(permissions);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignRoles(Long userId, Long[] roleIds) {
        userRoleMapper.deleteByUserId(userId);
        if (roleIds != null && roleIds.length > 0) {
            userRoleMapper.insertUserRole(userId, Arrays.asList(roleIds));
        }
        return true;
    }
}
