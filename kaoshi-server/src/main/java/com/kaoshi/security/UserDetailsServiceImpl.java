package com.kaoshi.security;

import com.kaoshi.entity.SysUser;
import com.kaoshi.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private SysUserService userService;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        SysUser user = userService.getByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("用户不存在: " + username);
        }
        Set<String> permissions = userService.getUserPermissions(user.getId());
        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String permission : permissions) {
            if (permission != null && !permission.isEmpty()) {
                authorities.add(new SimpleGrantedAuthority(permission));
            }
        }
        return new LoginUser(user.getId(), user.getUsername(), user.getPassword(), authorities, user.getRoleIds());
    }
}
