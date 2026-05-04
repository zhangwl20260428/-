package com.kaoshi.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.kaoshi.entity.SysMenu;
import com.kaoshi.mapper.SysMenuMapper;
import com.kaoshi.service.SysMenuService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Override
    public List<SysMenu> listMenusByUserId(Long userId) {
        List<SysMenu> menus = baseMapper.selectMenusByUserId(userId);
        return buildMenuTree(menus);
    }

    @Override
    public List<SysMenu> listAllMenus() {
        List<SysMenu> menus = this.list(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getSort));
        return buildMenuTree(menus);
    }

    @Override
    public List<SysMenu> buildMenuTree(List<SysMenu> menus) {
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        Map<Long, List<SysMenu>> menuMap = menus.stream()
                .collect(Collectors.groupingBy(SysMenu::getParentId));
        List<SysMenu> rootMenus = menuMap.getOrDefault(0L, new ArrayList<>());
        for (SysMenu menu : menus) {
            List<SysMenu> children = menuMap.get(menu.getId());
            menu.setChildren(children);
        }
        return rootMenus.stream()
                .sorted((m1, m2) -> {
                    int sort1 = m1.getSort() == null ? 0 : m1.getSort();
                    int sort2 = m2.getSort() == null ? 0 : m2.getSort();
                    return sort1 - sort2;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean addMenu(SysMenu menu) {
        if (menu.getParentId() == null) {
            menu.setParentId(0L);
        }
        return this.save(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateMenu(SysMenu menu) {
        if (menu.getId().equals(menu.getParentId())) {
            throw new RuntimeException("上级菜单不能是自己");
        }
        return this.updateById(menu);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteMenu(Long id) {
        List<SysMenu> children = this.list(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getParentId, id));
        if (!children.isEmpty()) {
            throw new RuntimeException("存在子菜单，不能删除");
        }
        return this.removeById(id);
    }

    @Override
    public List<SysMenu> listWithChildren() {
        List<SysMenu> allMenus = this.list(new LambdaQueryWrapper<SysMenu>()
                .orderByAsc(SysMenu::getParentId)
                .orderByAsc(SysMenu::getSort));
        return buildMenuTree(allMenus);
    }
}
