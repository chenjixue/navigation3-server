package com.example.navigation3.admin.service;

import org.springframework.security.core.userdetails.UserDetails;

/**
 * 后台用户管理Service
 * Created by macro on 2018/4/26.
 */
public interface UmsAdminService {

    /**
     * 获取用户信息
     */
    UserDetails loadUserByUsername(String username);
}
