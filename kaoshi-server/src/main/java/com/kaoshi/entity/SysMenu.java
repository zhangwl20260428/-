package com.kaoshi.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.kaoshi.common.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_menu")
public class SysMenu extends BaseEntity {

    private Long parentId;
    private String menuName;
    private String path;
    private String component;
    private String permission;
    private Integer menuType;
    private String icon;
    private Integer sort;
    private Integer visible;

    @TableField(exist = false)
    private List<SysMenu> children;
}
