package com.example.navigation3.security;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * 后台用户管理Service
 * Created by macro on 2018/4/26.
 */
public interface UmsAdminLoadUserService {
    /**
     * 获取用户信息
     */
    UserDetails loadUserByUsername(String username);
}
