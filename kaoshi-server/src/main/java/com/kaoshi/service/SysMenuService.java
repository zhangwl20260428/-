package com.kaoshi.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.kaoshi.entity.SysMenu;

import java.util.List;

public interface SysMenuService extends IService<SysMenu> {

    List<SysMenu> listMenusByUserId(Long userId);

    List<SysMenu> listAllMenus();

    List<SysMenu> buildMenuTree(List<SysMenu> menus);

    boolean addMenu(SysMenu menu);

    boolean updateMenu(SysMenu menu);

    boolean deleteMenu(Long id);

    List<SysMenu> listWithChildren();
}
